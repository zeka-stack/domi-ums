package dev.dong4j.zeka.ums.user.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import dev.dong4j.zeka.kernel.auth.CurrentUser;
import dev.dong4j.zeka.kernel.common.api.BaseCodes;
import dev.dong4j.zeka.kernel.validation.group.CreateGroup;
import dev.dong4j.zeka.kernel.validation.group.UpdateGroup;
import dev.dong4j.zeka.starter.rest.ServletController;
import dev.dong4j.zeka.starter.rest.annotation.RestControllerWrapper;
import dev.dong4j.zeka.starter.rest.annotation.TokenRequired;
import dev.dong4j.zeka.ums.client.dto.RoleDTO;
import dev.dong4j.zeka.ums.user.entity.dto.UserDTO;
import dev.dong4j.zeka.ums.user.entity.form.UserForm;
import dev.dong4j.zeka.ums.user.entity.form.UserQuery;
import dev.dong4j.zeka.ums.user.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import jakarta.validation.groups.Default;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;
import java.util.Objects;

/**
 * 用户管理接口(路径与响应结构与原 zeka-admin 兼容, 前端零改动切换数据源).
 *
 * @author dong4j
 * @version 1.0.0
 * @email "mailto:dong4j@gmail.com"
 * @since 1.0.0
 */
@Tag(name = "用户管理接口")
@RequiredArgsConstructor
@RestControllerWrapper("/api/users")
public class UserController extends ServletController {

    /** 用户管理服务 */
    private final UserService userService;

    /**
     * 分页查询用户.
     *
     * @param query 查询条件
     * @return 用户分页
     */
    @Operation(summary = "分页查询用户")
    @TokenRequired
    @GetMapping
    public IPage<UserDTO> page(@ParameterObject UserQuery query) {
        return this.userService.pageUser(query);
    }

    /**
     * 查询用户详情(含角色).
     *
     * @param id 用户 ID
     * @return 用户详情
     */
    @Operation(summary = "用户详情")
    @TokenRequired
    @GetMapping("/{id}")
    public UserDTO detail(@Parameter(description = "用户ID") @PathVariable Long id) {
        return this.userService.detail(id);
    }

    /**
     * 新增用户.
     *
     * @param form 用户表单
     */
    @Operation(summary = "新增用户")
    @TokenRequired
    @PostMapping
    public void create(@Validated({Default.class, CreateGroup.class}) @RequestBody UserForm form) {
        this.userService.create(form);
    }

    /**
     * 更新用户.
     *
     * @param id   用户 ID
     * @param form 用户表单
     */
    @Operation(summary = "更新用户")
    @TokenRequired
    @PutMapping("/{id}")
    public void update(@Parameter(description = "用户ID") @PathVariable Long id,
                       @Validated({Default.class, UpdateGroup.class}) @RequestBody UserForm form) {
        BaseCodes.PARAM_VERIFY_ERROR.isTrue(Objects.equals(id, form.getId()),
            "路径 ID 与表单 ID 不一致");
        this.userService.update(id, form);
    }

    /**
     * 启用/禁用用户.
     *
     * @param id          用户 ID
     * @param enabled     目标状态
     * @param currentUser 当前登录用户
     */
    @Operation(summary = "启用/禁用用户")
    @TokenRequired
    @PutMapping("/{id}/status")
    public void changeStatus(@Parameter(description = "用户ID") @PathVariable Long id,
                             @Parameter(description = "目标状态") @RequestParam Boolean enabled,
                             CurrentUser currentUser) {
        this.userService.changeStatus(id, enabled, currentUser);
    }

    /**
     * 管理员重置用户密码.
     *
     * @param id           用户 ID
     * @param password     新密码请求体
     * @param currentUser  当前登录用户
     */
    @Operation(summary = "重置用户密码")
    @TokenRequired
    @PutMapping("/{id}/password")
    public void resetPassword(@Parameter(description = "用户ID") @PathVariable Long id,
                              @Valid @RequestBody ResetPasswordBody password,
                              CurrentUser currentUser) {
        this.userService.resetPassword(id, password.password(), currentUser);
    }

    /**
     * 删除用户(逻辑删除).
     *
     * @param id          用户 ID
     * @param currentUser 当前登录用户
     */
    @Operation(summary = "删除用户")
    @TokenRequired
    @DeleteMapping("/{id}")
    public void remove(@Parameter(description = "用户ID") @PathVariable Long id,
                       CurrentUser currentUser) {
        this.userService.remove(id, currentUser);
    }

    /**
     * 查询用户角色.
     *
     * @param id 用户 ID
     * @return 角色列表
     */
    @Operation(summary = "查询用户角色")
    @TokenRequired
    @GetMapping("/{id}/roles")
    public List<RoleDTO> getUserRoles(@Parameter(description = "用户ID") @PathVariable Long id) {
        return this.userService.getUserRoles(id);
    }

    /**
     * 查询用户角色 ID(编辑回显).
     *
     * @param id 用户 ID
     * @return 角色 ID 列表
     */
    @Operation(summary = "查询用户角色ID")
    @TokenRequired
    @GetMapping("/{id}/role-ids")
    public List<Long> getRoleIds(@Parameter(description = "用户ID") @PathVariable Long id) {
        return this.userService.getRoleIds(id);
    }

    /**
     * 分配用户角色(全量覆盖).
     *
     * @param id       用户 ID
     * @param roleIds  角色 ID 列表
     */
    @Operation(summary = "分配用户角色")
    @TokenRequired
    @PutMapping("/{id}/roles")
    public void assignRoles(@Parameter(description = "用户ID") @PathVariable Long id,
                            @RequestBody RoleIdsBody roleIds) {
        this.userService.assignRoles(id, roleIds.roleIds());
    }

    /**
     * 重置密码请求体(密码放请求体避免进入 URL 日志).
     */
    @io.swagger.v3.oas.annotations.media.Schema(description = "重置密码请求")
    public record ResetPasswordBody(
        @io.swagger.v3.oas.annotations.media.Schema(description = "新密码(6-32位)")
        @NotBlank(message = "新密码不能为空")
        @Size(min = 6, max = 32, message = "密码长度必须在 6-32 位之间")
        String password) {
    }

    /**
     * 角色 ID 列表请求体.
     */
    @io.swagger.v3.oas.annotations.media.Schema(description = "角色ID列表")
    public record RoleIdsBody(
        @io.swagger.v3.oas.annotations.media.Schema(description = "角色ID列表")
        List<Long> roleIds) {
    }
}
