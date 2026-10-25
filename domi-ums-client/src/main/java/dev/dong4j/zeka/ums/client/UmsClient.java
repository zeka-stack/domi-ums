package dev.dong4j.zeka.ums.client;

import dev.dong4j.zeka.ums.client.dto.ClientDTO;
import dev.dong4j.zeka.ums.client.dto.InternalUserDTO;
import dev.dong4j.zeka.ums.client.dto.RoleDTO;

import java.util.List;

/**
 * 用户中心查询接口(供认证服务 domi-auth 回调使用).
 *
 * <p>对应 fkh 体系的 CenterForAuthClient(Dubbo), zeka 一期以 HTTP 实现,
 * 接口定义独立成包, 后续可平滑替换为 RPC 而不影响调用方.</p>
 *
 * @author dong4j
 * @version 1.0.0
 * @email "mailto:dong4j@gmail.com"
 * @since 1.0.0
 */
public interface UmsClient {

    /**
     * 按登录名查用户(用户名/手机号/邮箱模糊匹配, 精确语义由实现保证).
     *
     * @param unique   登录名(用户名/手机号/邮箱)
     * @param userType 用户类型(kernel UserType value), null 表示不限
     * @return 匹配的未删除用户, 不存在返回 null
     */
    InternalUserDTO getByUnique(String unique, Integer userType);

    /**
     * 查询用户拥有的启用角色.
     *
     * @param userId 用户 ID
     * @return 角色列表(无角色返回空列表)
     */
    List<RoleDTO> getUserRoles(Long userId);

    /**
     * 查询客户端注册信息.
     *
     * @param clientId 客户端标识
     * @return 客户端信息, 不存在或已禁用返回 null
     */
    ClientDTO getClient(String clientId);
}
