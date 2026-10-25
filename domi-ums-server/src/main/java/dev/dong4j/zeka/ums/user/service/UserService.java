package dev.dong4j.zeka.ums.user.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import dev.dong4j.zeka.kernel.auth.CurrentUser;
import dev.dong4j.zeka.ums.client.dto.InternalUserDTO;
import dev.dong4j.zeka.ums.client.dto.RoleDTO;
import dev.dong4j.zeka.ums.user.entity.dto.UserDTO;
import dev.dong4j.zeka.ums.user.entity.form.UserForm;
import dev.dong4j.zeka.ums.user.entity.form.UserQuery;
import dev.dong4j.zeka.ums.user.entity.po.User;
import dev.dong4j.zeka.starter.mybatis.service.BaseService;

import java.util.List;

/**
 * 用户管理服务(用户中心的主数据服务).
 *
 * <p>在通用 CRUD 之上封装: 用户名唯一、密码仅经编码器写入、角色分配、
 * 管理操作不可作用于当前登录用户自身等业务约束.</p>
 *
 * @author dong4j
 * @version 1.0.0
 * @email "mailto:dong4j@gmail.com"
 * @since 1.0.0
 */
public interface UserService extends BaseService<User> {

    /**
     * 按用户名查询用户.
     *
     * @param username 用户名
     * @return 匹配的第一条未删除记录, 不存在返回 null
     */
    User getByUsername(String username);

    /**
     * 按登录名查用户(用户名/手机号/邮箱精确匹配, 供认证服务内部接口使用).
     *
     * @param unique   登录名
     * @param userType 用户类型限制, null 不限
     * @return 内部用户视图(含密码哈希, 仅服务间链路), 不存在返回 null
     */
    InternalUserDTO getByUnique(String unique, Integer userType);

    /**
     * 分页查询用户.
     *
     * @param query 查询条件
     * @return 用户 DTO 分页
     */
    IPage<UserDTO> pageUser(UserQuery query);

    /**
     * 查询用户详情(含角色).
     *
     * @param id 用户 ID
     * @return 用户详情
     */
    UserDTO detail(Long id);

    /**
     * 新增用户(密码 BCrypt 落库, 同步登录账号与角色).
     *
     * @param form 用户表单
     */
    void create(UserForm form);

    /**
     * 更新用户基础信息(不含用户名与密码).
     *
     * @param id   用户 ID
     * @param form 用户表单
     */
    void update(Long id, UserForm form);

    /**
     * 启用/禁用用户.
     *
     * @param id       用户 ID
     * @param enabled  目标状态
     * @param operator 当前登录用户
     */
    void changeStatus(Long id, Boolean enabled, CurrentUser operator);

    /**
     * 管理员重置用户密码.
     *
     * @param id          用户 ID
     * @param newPassword 新密码明文
     * @param operator    当前登录用户
     */
    void resetPassword(Long id, String newPassword, CurrentUser operator);

    /**
     * 删除用户(逻辑删除).
     *
     * @param id       用户 ID
     * @param operator 当前登录用户
     */
    void remove(Long id, CurrentUser operator);

    /**
     * 分配用户角色(全量覆盖).
     *
     * @param id      用户 ID
     * @param roleIds 角色 ID 列表(空列表表示清空)
     */
    void assignRoles(Long id, List<Long> roleIds);

    /**
     * 查询用户拥有的启用角色(跨服务契约).
     *
     * @param userId 用户 ID
     * @return 角色列表
     */
    List<RoleDTO> getUserRoles(Long userId);

    /**
     * 查询用户角色 ID 列表(编辑回显).
     *
     * @param userId 用户 ID
     * @return 角色 ID 列表
     */
    List<Long> getRoleIds(Long userId);
}
