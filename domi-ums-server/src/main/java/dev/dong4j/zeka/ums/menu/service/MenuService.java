package dev.dong4j.zeka.ums.menu.service;

import dev.dong4j.zeka.starter.mybatis.service.BaseService;
import dev.dong4j.zeka.ums.menu.entity.dto.MenuDTO;
import dev.dong4j.zeka.ums.menu.entity.form.MenuForm;
import dev.dong4j.zeka.ums.menu.entity.po.Menu;

import java.util.List;

/**
 * 菜单管理服务(树形).
 *
 * @author dong4j
 * @version 1.0.0
 * @email "mailto:dong4j@gmail.com"
 * @since 1.0.0
 */
public interface MenuService extends BaseService<Menu> {

    /**
     * 查询完整菜单树(含禁用, 管理页使用).
     *
     * @return 根节点列表(按 sort 升序)
     */
    List<MenuDTO> tree();

    /**
     * 新增菜单(父级校验: 按钮不能作为父级).
     *
     * @param form 菜单表单
     */
    void create(MenuForm form);

    /**
     * 更新菜单.
     *
     * @param id   菜单 ID
     * @param form 菜单表单
     */
    void update(Long id, MenuForm form);

    /**
     * 删除菜单(存在子节点时拒绝).
     *
     * @param id 菜单 ID
     */
    void remove(Long id);
}
