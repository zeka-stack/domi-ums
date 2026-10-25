package dev.dong4j.zeka.ums.client.controller;

import dev.dong4j.zeka.kernel.common.api.BaseCodes;
import dev.dong4j.zeka.kernel.validation.group.CreateGroup;
import dev.dong4j.zeka.kernel.validation.group.UpdateGroup;
import dev.dong4j.zeka.starter.rest.ServletController;
import dev.dong4j.zeka.starter.rest.annotation.RestControllerWrapper;
import dev.dong4j.zeka.starter.rest.annotation.TokenRequired;
import dev.dong4j.zeka.ums.client.entity.dto.ClientDTO;
import dev.dong4j.zeka.ums.client.entity.form.ClientForm;
import dev.dong4j.zeka.ums.client.service.ClientService;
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
 * 客户端注册管理接口.
 *
 * @author dong4j
 * @version 1.0.0
 * @email "mailto:dong4j@gmail.com"
 * @since 1.0.0
 */
@Tag(name = "客户端管理接口")
@RequiredArgsConstructor
@RestControllerWrapper("/api/clients")
public class ClientController extends ServletController {

    /** 客户端管理服务 */
    private final ClientService clientService;

    /**
     * 查询全部客户端.
     *
     * @return 客户端列表
     */
    @Operation(summary = "客户端列表")
    @TokenRequired
    @GetMapping
    public List<ClientDTO> list() {
        return this.clientService.listAll();
    }

    /**
     * 查询客户端详情.
     *
     * @param id 主键 ID
     * @return 客户端详情
     */
    @Operation(summary = "客户端详情")
    @TokenRequired
    @GetMapping("/{id}")
    public ClientDTO detail(@Parameter(description = "主键ID") @PathVariable Long id) {
        return this.clientService.detail(id);
    }

    /**
     * 新增客户端.
     *
     * @param form 客户端表单
     */
    @Operation(summary = "新增客户端")
    @TokenRequired
    @PostMapping
    public void create(@Validated({Default.class, CreateGroup.class}) @RequestBody ClientForm form) {
        this.clientService.create(form);
    }

    /**
     * 更新客户端.
     *
     * @param id   主键 ID
     * @param form 客户端表单
     */
    @Operation(summary = "更新客户端")
    @TokenRequired
    @PutMapping("/{id}")
    public void update(@Parameter(description = "主键ID") @PathVariable Long id,
                       @Validated({Default.class, UpdateGroup.class}) @RequestBody ClientForm form) {
        BaseCodes.PARAM_VERIFY_ERROR.isTrue(Objects.equals(id, form.getId()),
            "路径 ID 与表单 ID 不一致");
        this.clientService.update(id, form);
    }

    /**
     * 启用/禁用客户端.
     *
     * @param id      主键 ID
     * @param enabled 目标状态
     */
    @Operation(summary = "启用/禁用客户端")
    @TokenRequired
    @PutMapping("/{id}/status")
    public void changeStatus(@Parameter(description = "主键ID") @PathVariable Long id,
                             @RequestParam Boolean enabled) {
        this.clientService.changeStatus(id, enabled);
    }

    /**
     * 删除客户端.
     *
     * @param id 主键 ID
     */
    @Operation(summary = "删除客户端")
    @TokenRequired
    @DeleteMapping("/{id}")
    public void remove(@Parameter(description = "主键ID") @PathVariable Long id) {
        this.clientService.remove(id);
    }
}
