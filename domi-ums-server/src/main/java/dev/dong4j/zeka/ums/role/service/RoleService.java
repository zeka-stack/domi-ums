package dev.dong4j.zeka.ums.role.service;

import dev.dong4j.zeka.starter.mybatis.service.BaseService;
import dev.dong4j.zeka.ums.role.entity.dto.RoleDTO;
import dev.dong4j.zeka.ums.role.entity.form.RoleForm;
import dev.dong4j.zeka.ums.role.entity.po.Role;

import java.util.List;

/**
 * 角色管理服务.
 *
 * @author dong4j
 * @version 1.0.0
 * @email "mailto:dong4j@gmail.com"
 * @since 1.0.0
 */
public interface RoleService extends BaseService<Role> {

    /**
     * 查询角色列表(含禁用, 管理页展示).
     *
     * @return 全部角色
     */
    List<RoleDTO> listAll();

    /**
     * 查询角色详情(含已分配菜单 ID).
     *
     * @param id 角色 ID
     * @return 角色 DTO(roles 字段复用 menuIds 语义, 见实现)
     */
    RoleDTO detail(Long id);

    /**
     * 新增角色(roleKey 查重, 可一并分配菜单).
     *
     * @param form 角色表单
     */
    void create(RoleForm form);

    /**
     * 更新角色基础信息(roleKey 不可变).
     *
     * @param id   角色 ID
     * @param form 角色表单
     */
    void update(Long id, RoleForm form);

    /**
     * 删除角色(仍绑定用户时拒绝).
     *
     * @param id 角色 ID
     */
    void remove(Long id);

    /**
     * 启用/禁用角色(仍绑定用户时禁用拒绝).
     *
     * @param id      角色 ID
     * @param enabled 目标状态
     */
    void changeStatus(Long id, Boolean enabled);

    /**
     * 分配角色菜单(全量覆盖).
     *
     * @param id      角色 ID
     * @param menuIds 菜单 ID 列表
     */
    void assignMenus(Long id, List<Long> menuIds);

    /**
     * 查询角色已分配菜单 ID.
     *
     * @param id 角色 ID
     * @return 菜单 ID 列表
     */
    List<Long> getRoleMenuIds(Long id);
}
