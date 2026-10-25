package dev.dong4j.zeka.ums.role.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import dev.dong4j.zeka.kernel.common.enums.EnabledEnum;
import dev.dong4j.zeka.starter.mybatis.service.impl.BaseServiceImpl;
import dev.dong4j.zeka.ums.menu.dao.RoleMenuDao;
import dev.dong4j.zeka.ums.menu.entity.po.RoleMenu;
import dev.dong4j.zeka.ums.role.dao.RoleDao;
import dev.dong4j.zeka.ums.role.dao.UserRoleDao;
import dev.dong4j.zeka.ums.role.entity.converter.RoleConverter;
import dev.dong4j.zeka.ums.role.entity.dto.RoleDTO;
import dev.dong4j.zeka.ums.role.entity.form.RoleForm;
import dev.dong4j.zeka.ums.role.entity.po.Role;
import dev.dong4j.zeka.ums.role.entity.po.UserRole;
import dev.dong4j.zeka.ums.role.enums.RoleCodes;
import dev.dong4j.zeka.ums.role.service.RoleService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 角色管理服务实现.
 *
 * @author dong4j
 * @version 1.0.0
 * @email "mailto:dong4j@gmail.com"
 * @since 1.0.0
 */
@Service
@RequiredArgsConstructor
public class RoleServiceImpl extends BaseServiceImpl<RoleDao, Role> implements RoleService {

    /** 角色转换器 */
    private final RoleConverter converter;

    /** 用户角色关联数据访问 */
    private final UserRoleDao userRoleDao;

    /** 角色菜单关联数据访问 */
    private final RoleMenuDao roleMenuDao;

    /**
     * 查询全部角色(按 ID 升序).
     *
     * @return 角色列表
     */
    @Override
    public List<RoleDTO> listAll() {
        return this.converter.p2d(this.lambdaQuery().orderByAsc(Role::getId).list());
    }

    /**
     * 查询角色详情.
     *
     * @param id 角色 ID
     * @return 角色详情
     */
    @Override
    public RoleDTO detail(Long id) {
        Role role = this.getById(id);
        RoleCodes.ROLE_NOT_FOUND.notNull(role);
        return this.converter.p2d(role);
    }

    /**
     * 新增角色: roleKey 查重后落库, 可一并分配菜单.
     *
     * @param form 角色表单
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void create(RoleForm form) {
        RoleCodes.ROLE_KEY_EXISTS.isNull(this.getByRoleKey(form.getRoleKey()),
            "角色标识已存在: {}", form.getRoleKey());
        Role po = this.converter.f2p(form);
        po.setStatus(EnabledEnum.ON);
        this.save(po);
        if (form.getMenuIds() != null) {
            this.assignMenus(po.getId(), form.getMenuIds());
        }
    }

    /**
     * 更新角色基础信息(roleKey 不可变更), 可一并重分配菜单.
     *
     * @param id   角色 ID
     * @param form 角色表单
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void update(Long id, RoleForm form) {
        Role role = this.getById(id);
        RoleCodes.ROLE_NOT_FOUND.notNull(role);
        // roleKey 是 JWT 载荷的稳定标识, 创建后不可变更
        Role po = this.converter.f2p(form);
        po.setId(id);
        po.setRoleKey(null);
        this.updateById(po);
        if (form.getMenuIds() != null) {
            this.assignMenus(id, form.getMenuIds());
        }
    }

    /**
     * 删除角色(仍绑定用户时拒绝, 关联菜单级联清理).
     *
     * @param id 角色 ID
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void remove(Long id) {
        RoleCodes.ROLE_NOT_FOUND.notNull(this.getById(id));
        long bound = this.boundUserCount(id);
        RoleCodes.ROLE_IN_USE.isTrue(bound == 0, "角色仍绑定 {} 个用户", bound);
        // 关联菜单一并清理(物理删除)
        this.roleMenuDao.delete(new LambdaQueryWrapper<RoleMenu>().eq(RoleMenu::getRoleId, id));
        this.removeById(id);
    }

    /**
     * 启用/禁用角色(禁用前校验无用户绑定).
     *
     * @param id      角色 ID
     * @param enabled 目标状态
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void changeStatus(Long id, Boolean enabled) {
        RoleCodes.ROLE_NOT_FOUND.notNull(this.getById(id));
        // 禁用前校验无用户绑定, 防止存量用户继续持有失效角色语义
        if (Boolean.FALSE.equals(enabled)) {
            long bound = this.boundUserCount(id);
            RoleCodes.ROLE_IN_USE.isTrue(bound == 0, "角色仍绑定 {} 个用户", bound);
        }
        Role po = new Role().setId(id)
            .setStatus(Boolean.TRUE.equals(enabled) ? EnabledEnum.ON : EnabledEnum.OFF);
        this.updateById(po);
    }

    /**
     * 分配角色菜单(全删重建).
     *
     * @param id      角色 ID
     * @param menuIds 菜单 ID 列表
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void assignMenus(Long id, List<Long> menuIds) {
        RoleCodes.ROLE_NOT_FOUND.notNull(this.getById(id));
        this.roleMenuDao.delete(new LambdaQueryWrapper<RoleMenu>().eq(RoleMenu::getRoleId, id));
        if (menuIds == null || menuIds.isEmpty()) {
            return;
        }
        for (Long menuId : menuIds.stream().distinct().toList()) {
            this.roleMenuDao.insert(new RoleMenu().setRoleId(id).setMenuId(menuId));
        }
    }

    /**
     * 查询角色已分配菜单 ID.
     *
     * @param id 角色 ID
     * @return 菜单 ID 列表
     */
    @Override
    public List<Long> getRoleMenuIds(Long id) {
        return this.roleMenuDao
            .selectList(new LambdaQueryWrapper<RoleMenu>().eq(RoleMenu::getRoleId, id))
            .stream().map(RoleMenu::getMenuId).distinct().toList();
    }

    /**
     * 按 roleKey 查询角色.
     *
     * @param roleKey 角色标识
     * @return 角色, 不存在返回 null
     */
    private Role getByRoleKey(String roleKey) {
        return this.lambdaQuery().eq(Role::getRoleKey, roleKey).last("LIMIT 1").one();
    }

    /**
     * 统计绑定该角色的用户数.
     *
     * @param roleId 角色 ID
     * @return 绑定用户数
     */
    private long boundUserCount(Long roleId) {
        return this.userRoleDao
            .selectCount(new LambdaQueryWrapper<UserRole>().eq(UserRole::getRoleId, roleId));
    }
}
