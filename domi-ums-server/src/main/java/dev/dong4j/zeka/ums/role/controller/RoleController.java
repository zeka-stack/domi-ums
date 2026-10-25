package dev.dong4j.zeka.ums.role.controller;

import dev.dong4j.zeka.kernel.common.api.BaseCodes;
import dev.dong4j.zeka.kernel.validation.group.CreateGroup;
import dev.dong4j.zeka.kernel.validation.group.UpdateGroup;
import dev.dong4j.zeka.starter.rest.ServletController;
import dev.dong4j.zeka.starter.rest.annotation.RestControllerWrapper;
import dev.dong4j.zeka.starter.rest.annotation.TokenRequired;
import dev.dong4j.zeka.ums.role.entity.dto.RoleDTO;
import dev.dong4j.zeka.ums.role.entity.form.RoleForm;
import dev.dong4j.zeka.ums.role.service.RoleService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.groups.Default;
import lombok.RequiredArgsConstructor;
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
 * 角色管理接口.
 *
 * @author dong4j
 * @version 1.0.0
 * @email "mailto:dong4j@gmail.com"
 * @since 1.0.0
 */
@Tag(name = "角色管理接口")
@RequiredArgsConstructor
@RestControllerWrapper("/api/roles")
public class RoleController extends ServletController {

    /** 角色管理服务 */
    private final RoleService roleService;

    /**
     * 查询全部角色.
     *
     * @return 角色列表
     */
    @Operation(summary = "角色列表")
    @TokenRequired
    @GetMapping
    public List<RoleDTO> list() {
        return this.roleService.listAll();
    }

    /**
     * 查询角色详情.
     *
     * @param id 角色 ID
     * @return 角色详情
     */
    @Operation(summary = "角色详情")
    @TokenRequired
    @GetMapping("/{id}")
    public RoleDTO detail(@Parameter(description = "角色ID") @PathVariable Long id) {
        return this.roleService.detail(id);
    }

    /**
     * 新增角色.
     *
     * @param form 角色表单
     */
    @Operation(summary = "新增角色")
    @TokenRequired
    @PostMapping
    public void create(@Validated({Default.class, CreateGroup.class}) @RequestBody RoleForm form) {
        this.roleService.create(form);
    }

    /**
     * 更新角色.
     *
     * @param id   角色 ID
     * @param form 角色表单
     */
    @Operation(summary = "更新角色")
    @TokenRequired
    @PutMapping("/{id}")
    public void update(@Parameter(description = "角色ID") @PathVariable Long id,
                       @Validated({Default.class, UpdateGroup.class}) @RequestBody RoleForm form) {
        BaseCodes.PARAM_VERIFY_ERROR.isTrue(Objects.equals(id, form.getId()),
            "路径 ID 与表单 ID 不一致");
        this.roleService.update(id, form);
    }

    /**
     * 启用/禁用角色.
     *
     * @param id      角色 ID
     * @param enabled 目标状态
     */
    @Operation(summary = "启用/禁用角色")
    @TokenRequired
    @PutMapping("/{id}/status")
    public void changeStatus(@Parameter(description = "角色ID") @PathVariable Long id,
                             @RequestParam Boolean enabled) {
        this.roleService.changeStatus(id, enabled);
    }

    /**
     * 删除角色.
     *
     * @param id 角色 ID
     */
    @Operation(summary = "删除角色")
    @TokenRequired
    @DeleteMapping("/{id}")
    public void remove(@Parameter(description = "角色ID") @PathVariable Long id) {
        this.roleService.remove(id);
    }

    /**
     * 查询角色已分配菜单 ID.
     *
     * @param id 角色 ID
     * @return 菜单 ID 列表
     */
    @Operation(summary = "查询角色菜单ID")
    @TokenRequired
    @GetMapping("/{id}/menu-ids")
    public List<Long> getMenuIds(@Parameter(description = "角色ID") @PathVariable Long id) {
        return this.roleService.getRoleMenuIds(id);
    }

    /**
     * 分配角色菜单(全量覆盖).
     *
     * @param id      角色 ID
     * @param menuIds 菜单 ID 列表
     */
    @Operation(summary = "分配角色菜单")
    @TokenRequired
    @PutMapping("/{id}/menus")
    public void assignMenus(@Parameter(description = "角色ID") @PathVariable Long id,
                            @Validated @RequestBody MenuIdsBody menuIds) {
        this.roleService.assignMenus(id, menuIds.menuIds());
    }

    /**
     * 菜单 ID 列表请求体.
     */
    @io.swagger.v3.oas.annotations.media.Schema(description = "菜单ID列表")
    public record MenuIdsBody(
        @io.swagger.v3.oas.annotations.media.Schema(description = "菜单ID列表")
        List<Long> menuIds) {
    }
}
