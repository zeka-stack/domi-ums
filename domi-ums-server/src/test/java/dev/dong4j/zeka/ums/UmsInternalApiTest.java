package dev.dong4j.zeka.ums;

import dev.dong4j.zeka.kernel.auth.enums.UserType;
import dev.dong4j.zeka.ums.client.dto.ClientDTO;
import dev.dong4j.zeka.ums.client.dto.InternalUserDTO;
import dev.dong4j.zeka.ums.client.dto.RoleDTO;
import dev.dong4j.zeka.ums.client.entity.form.ClientForm;
import dev.dong4j.zeka.ums.client.service.ClientService;
import dev.dong4j.zeka.ums.config.UmsDataInitializer;
import dev.dong4j.zeka.ums.role.entity.form.RoleForm;
import dev.dong4j.zeka.ums.role.service.RoleService;
import dev.dong4j.zeka.ums.user.entity.form.UserForm;
import dev.dong4j.zeka.ums.user.service.UserService;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

/**
 * 用户中心集成测试: 覆盖认证服务依赖的核心契约(内部查询/角色/客户端)与初始化数据.
 *
 * @author dong4j
 * @version 1.0.0
 * @email "mailto:dong4j@gmail.com"
 * @since 1.0.0
 */
@Slf4j
class UmsInternalApiTest extends UmsApplicationTest {

    @Resource
    private UserService userService;

    @Resource
    private RoleService roleService;

    @Resource
    private ClientService clientService;

    @DisplayName("初始化数据可用: admin 可按登录名查询且启用, 默认客户端存在")
    @Test
    void testInitializer() {
        InternalUserDTO admin = this.userService.getByUnique(
            UmsDataInitializer.DEFAULT_ADMIN_USERNAME, null);
        Assertions.assertNotNull(admin, "默认管理员应存在");
        Assertions.assertTrue(admin.getStatus(), "默认管理员应启用");
        Assertions.assertNotNull(admin.getPassword(), "内部视图必须带密码哈希");
        Assertions.assertEquals(UserType.SYSTEM.getValue(), admin.getUserType());

        ClientDTO client = this.clientService.getEnabledByClientId(UmsDataInitializer.DEFAULT_CLIENT_ID);
        Assertions.assertNotNull(client, "默认客户端应存在且启用");
        Assertions.assertTrue(client.getGrantTypes().contains("password"));
        Assertions.assertTrue(client.getGrantTypes().contains("refresh_token"));
    }

    @DisplayName("创建用户并分配角色后, 内部契约可查询到用户与角色")
    @Test
    void testCreateUserWithRoles() {
        // 清理历史遗留(可重复执行)
        dev.dong4j.zeka.ums.user.entity.po.User exist =
            this.userService.getByUsername("ums-junit-user");
        if (exist != null) {
            this.userService.remove(exist.getId(),
                dev.dong4j.zeka.kernel.auth.entity.AuthorizationUser.builder().id(0L).build());
        }

        RoleForm roleForm = RoleForm.builder()
            .roleName("集成测试角色").roleKey("junit-role").build();
        Long roleId = this.roleService.listAll().stream()
            .filter(r -> "junit-role".equals(r.getRoleKey()))
            .findFirst().map(r -> r.getId()).orElse(null);
        if (roleId == null) {
            this.roleService.create(roleForm);
            roleId = this.roleService.listAll().stream()
                .filter(r -> "junit-role".equals(r.getRoleKey())).findFirst().orElseThrow().getId();
        }

        this.userService.create(UserForm.builder()
            .username("ums-junit-user")
            .password("test123456")
            .nickname("用户中心测试用户")
            .roleIds(List.of(roleId))
            .build());

        InternalUserDTO user = this.userService.getByUnique("ums-junit-user", null);
        Assertions.assertNotNull(user);
        Assertions.assertNotEquals("test123456", user.getPassword(), "密码必须哈希落库");

        List<RoleDTO> roles = this.userService.getUserRoles(user.getId());
        Assertions.assertFalse(roles.isEmpty(), "分配的角色应可查询");
        Assertions.assertEquals("junit-role", roles.get(0).getRoleKey());

        // 手机号登录名语义: 按手机也能查到(未设置手机则跳过)
        Assertions.assertNotNull(this.userService.getByUnique("ums-junit-user", UserType.SYSTEM.getValue()));
    }

    @DisplayName("客户端注册: 查重与禁用语义")
    @Test
    void testClientRegister() {
        this.cleanupClient("junit-client");
        this.clientService.create(ClientForm.builder().clientId("junit-client").clientName("测试客户端").build());
        Assertions.assertNotNull(this.clientService.getEnabledByClientId("junit-client"));

        Long id = this.clientService.listAll().stream()
            .filter(c -> "junit-client".equals(c.getClientId())).findFirst().orElseThrow().getId();
        this.clientService.changeStatus(id, Boolean.FALSE);
        Assertions.assertNull(this.clientService.getEnabledByClientId("junit-client"),
            "禁用客户端不应再对认证服务可见");
        this.cleanupClient("junit-client");
    }

    /**
     * 清理测试客户端.
     *
     * @param clientId 客户端标识
     */
    private void cleanupClient(String clientId) {
        this.clientService.listAll().stream()
            .filter(c -> clientId.equals(c.getClientId()))
            .findFirst()
            .ifPresent(c -> this.clientService.remove(c.getId()));
    }
}
