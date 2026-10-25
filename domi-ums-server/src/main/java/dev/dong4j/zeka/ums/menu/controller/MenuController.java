package dev.dong4j.zeka.ums.menu.controller;

import dev.dong4j.zeka.kernel.common.api.BaseCodes;
import dev.dong4j.zeka.kernel.validation.group.CreateGroup;
import dev.dong4j.zeka.kernel.validation.group.UpdateGroup;
import dev.dong4j.zeka.starter.rest.ServletController;
import dev.dong4j.zeka.starter.rest.annotation.RestControllerWrapper;
import dev.dong4j.zeka.starter.rest.annotation.TokenRequired;
import dev.dong4j.zeka.ums.menu.entity.dto.MenuDTO;
import dev.dong4j.zeka.ums.menu.entity.form.MenuForm;
import dev.dong4j.zeka.ums.menu.service.MenuService;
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

import java.util.List;
import java.util.Objects;

/**
 * 菜单管理接口(树形).
 *
 * @author dong4j
 * @version 1.0.0
 * @email "mailto:dong4j@gmail.com"
 * @since 1.0.0
 */
@Tag(name = "菜单管理接口")
@RequiredArgsConstructor
@RestControllerWrapper("/api/menus")
public class MenuController extends ServletController {

    /** 菜单管理服务 */
    private final MenuService menuService;

    /**
     * 查询完整菜单树.
     *
     * @return 根节点列表
     */
    @Operation(summary = "菜单树")
    @TokenRequired
    @GetMapping
    public List<MenuDTO> tree() {
        return this.menuService.tree();
    }

    /**
     * 新增菜单.
     *
     * @param form 菜单表单
     */
    @Operation(summary = "新增菜单")
    @TokenRequired
    @PostMapping
    public void create(@Validated({Default.class, CreateGroup.class}) @RequestBody MenuForm form) {
        this.menuService.create(form);
    }

    /**
     * 更新菜单.
     *
     * @param id   菜单 ID
     * @param form 菜单表单
     */
    @Operation(summary = "更新菜单")
    @TokenRequired
    @PutMapping("/{id}")
    public void update(@Parameter(description = "菜单ID") @PathVariable Long id,
                       @Validated({Default.class, UpdateGroup.class}) @RequestBody MenuForm form) {
        BaseCodes.PARAM_VERIFY_ERROR.isTrue(Objects.equals(id, form.getId()),
            "路径 ID 与表单 ID 不一致");
        this.menuService.update(id, form);
    }

    /**
     * 删除菜单.
     *
     * @param id 菜单 ID
     */
    @Operation(summary = "删除菜单")
    @TokenRequired
    @DeleteMapping("/{id}")
    public void remove(@Parameter(description = "菜单ID") @PathVariable Long id) {
        this.menuService.remove(id);
    }
}
