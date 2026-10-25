package dev.dong4j.zeka.ums.menu.service.impl;

import dev.dong4j.zeka.kernel.common.enums.EnabledEnum;
import dev.dong4j.zeka.starter.mybatis.service.impl.BaseServiceImpl;
import dev.dong4j.zeka.ums.menu.dao.MenuDao;
import dev.dong4j.zeka.ums.menu.entity.converter.MenuConverter;
import dev.dong4j.zeka.ums.menu.entity.dto.MenuDTO;
import dev.dong4j.zeka.ums.menu.entity.form.MenuForm;
import dev.dong4j.zeka.ums.menu.entity.po.Menu;
import dev.dong4j.zeka.ums.menu.enums.MenuCodes;
import dev.dong4j.zeka.ums.menu.service.MenuService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 菜单管理服务实现.
 *
 * <p>树构建: 一次全量查询后按 parentId 内存分组递归, 避免递归查库.</p>
 *
 * @author dong4j
 * @version 1.0.0
 * @email "mailto:dong4j@gmail.com"
 * @since 1.0.0
 */
@Service
@RequiredArgsConstructor
public class MenuServiceImpl extends BaseServiceImpl<MenuDao, Menu> implements MenuService {

    /** 默认排序值 */
    private static final int DEFAULT_SORT = 0;

    /** 菜单转换器 */
    private final MenuConverter converter;

    /**
     * 查询完整菜单树(一次全量查询后内存分组递归构建).
     *
     * @return 根节点列表(按 sort 升序)
     */
    @Override
    public List<MenuDTO> tree() {
        List<Menu> menus = this.lambdaQuery().orderByAsc(Menu::getSort).orderByAsc(Menu::getId).list();
        if (menus.isEmpty()) {
            return List.of();
        }
        List<MenuDTO> nodes = menus.stream().map(this::toNode).toList();
        Map<Long, List<MenuDTO>> grouped = nodes.stream()
            .collect(Collectors.groupingBy(node -> node.getParentId() == null ? 0L : node.getParentId()));
        return this.buildChildren(grouped, 0L);
    }

    /**
     * 新增菜单(父级合法性校验).
     *
     * @param form 菜单表单
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void create(MenuForm form) {
        this.validateParent(form.getParentId(), form.getId());
        Menu po = this.converter.f2p(form);
        po.setStatus(EnabledEnum.ON);
        if (po.getSort() == null) {
            po.setSort(DEFAULT_SORT);
        }
        this.save(po);
    }

    /**
     * 更新菜单.
     *
     * @param id   菜单 ID
     * @param form 菜单表单
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void update(Long id, MenuForm form) {
        MenuCodes.MENU_NOT_FOUND.notNull(this.getById(id));
        this.validateParent(form.getParentId(), id);
        Menu po = this.converter.f2p(form);
        po.setId(id);
        this.updateById(po);
    }

    /**
     * 删除菜单(存在子节点时拒绝).
     *
     * @param id 菜单 ID
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void remove(Long id) {
        MenuCodes.MENU_NOT_FOUND.notNull(this.getById(id));
        MenuCodes.MENU_HAS_CHILDREN.isTrue(
            this.lambdaQuery().eq(Menu::getParentId, id).count() == 0,
            "存在子菜单, 不能删除");
        this.removeById(id);
    }

    /**
     * PO 转树节点(装配 status 布尔值).
     *
     * @param menu 菜单 PO
     * @return 树节点
     */
    private MenuDTO toNode(Menu menu) {
        MenuDTO node = this.converter.p2d(menu);
        node.setStatus(EnabledEnum.ON.equals(menu.getStatus()));
        return node;
    }

    /**
     * 递归装配子节点.
     *
     * @param grouped 按父级分组的节点
     * @param parent  父级 ID
     * @return 子节点列表(排序后)
     */
    private List<MenuDTO> buildChildren(Map<Long, List<MenuDTO>> grouped, Long parent) {
        List<MenuDTO> children = grouped.getOrDefault(parent, List.of());
        children.forEach(node -> node.setChildren(this.buildChildren(grouped, node.getId())));
        return children.stream()
            .sorted(Comparator.comparing(node -> node.getSort() == null ? DEFAULT_SORT : node.getSort()))
            .toList();
    }

    /**
     * 校验父级合法性: 父级须存在且不是按钮; 自引用拒绝.
     *
     * @param parentId 父级 ID
     * @param selfId   当前菜单 ID(新增时为 null)
     */
    private void validateParent(Long parentId, Long selfId) {
        if (parentId == null || parentId == 0L) {
            return;
        }
        MenuCodes.INVALID_PARENT_TYPE.isFalse(parentId.equals(selfId), "父级不能是自身");
        Menu parent = this.getById(parentId);
        MenuCodes.MENU_NOT_FOUND.notNull(parent);
        MenuCodes.INVALID_PARENT_TYPE.isFalse(Menu.TYPE_BUTTON == parent.getMenuType(),
            "父级不能是按钮类型");
    }
}
