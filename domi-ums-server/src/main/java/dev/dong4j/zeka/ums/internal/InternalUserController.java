package dev.dong4j.zeka.ums.internal;

import dev.dong4j.zeka.starter.rest.ServletController;
import dev.dong4j.zeka.starter.rest.annotation.RestControllerWrapper;
import dev.dong4j.zeka.ums.client.dto.ClientDTO;
import dev.dong4j.zeka.ums.client.dto.InternalUserDTO;
import dev.dong4j.zeka.ums.client.dto.RoleDTO;
import dev.dong4j.zeka.ums.client.service.ClientService;
import dev.dong4j.zeka.ums.user.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.List;

/**
 * 用户中心内部接口(仅供认证服务 domi-auth 回调).
 *
 * <p>由 {@link InternalTokenInterceptor} 校验 X-Internal-Token,
 * InternalUserDTO 含密码哈希, 绝不暴露给外部网关. 生产环境应叠加网络隔离.</p>
 *
 * @author dong4j
 * @version 1.0.0
 * @email "mailto:dong4j@gmail.com"
 * @since 1.0.0
 */
@Tag(name = "用户中心内部接口")
@RequiredArgsConstructor
@RestControllerWrapper("/api/internal")
public class InternalUserController extends ServletController {

    /** 用户管理服务 */
    private final UserService userService;

    /** 客户端管理服务 */
    private final ClientService clientService;

    /**
     * 按登录名查用户(用户名/手机号/邮箱).
     *
     * @param body 查询条件
     * @return 内部用户视图(含密码哈希), 不存在返回 null
     */
    @Operation(summary = "按登录名查用户(内部)")
    @PostMapping("/users/get-by-unique")
    public InternalUserDTO getByUnique(@RequestBody UniqueQuery body) {
        return this.userService.getByUnique(body.unique(), body.userType());
    }

    /**
     * 查询用户启用角色.
     *
     * @param userId 用户 ID
     * @return 角色列表
     */
    @Operation(summary = "查询用户角色(内部)")
    @GetMapping("/users/{userId}/roles")
    public List<RoleDTO> getUserRoles(@Parameter(description = "用户ID") @PathVariable Long userId) {
        return this.userService.getUserRoles(userId);
    }

    /**
     * 查询启用客户端.
     *
     * @param clientId 客户端标识
     * @return 客户端契约, 不存在或禁用返回 null
     */
    @Operation(summary = "查询客户端(内部)")
    @GetMapping("/clients/{clientId}")
    public ClientDTO getClient(@Parameter(description = "客户端标识") @PathVariable String clientId) {
        return this.clientService.getEnabledByClientId(clientId);
    }

    /**
     * 按登录名查询条件.
     *
     * @param unique   登录名
     * @param userType 用户类型(kernel UserType value, 可空)
     */
    public record UniqueQuery(String unique, Integer userType) {
    }
}
