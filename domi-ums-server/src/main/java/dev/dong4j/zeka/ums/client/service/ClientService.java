package dev.dong4j.zeka.ums.client.service;

import dev.dong4j.zeka.starter.mybatis.service.BaseService;
import dev.dong4j.zeka.ums.client.entity.dto.ClientDTO;
import dev.dong4j.zeka.ums.client.entity.form.ClientForm;
import dev.dong4j.zeka.ums.client.entity.po.Client;

import java.util.List;

/**
 * 客户端注册管理服务.
 *
 * @author dong4j
 * @version 1.0.0
 * @email "mailto:dong4j@gmail.com"
 * @since 1.0.0
 */
public interface ClientService extends BaseService<Client> {

    /**
     * 查询全部客户端(管理页).
     *
     * @return 客户端列表
     */
    List<ClientDTO> listAll();

    /**
     * 查询客户端详情.
     *
     * @param id 主键 ID
     * @return 客户端 DTO
     */
    ClientDTO detail(Long id);

    /**
     * 新增客户端(clientId 查重).
     *
     * @param form 客户端表单
     */
    void create(ClientForm form);

    /**
     * 更新客户端(clientId 不可变).
     *
     * @param id   主键 ID
     * @param form 客户端表单
     */
    void update(Long id, ClientForm form);

    /**
     * 启用/禁用客户端.
     *
     * @param id      主键 ID
     * @param enabled 目标状态
     */
    void changeStatus(Long id, Boolean enabled);

    /**
     * 删除客户端(逻辑删除).
     *
     * @param id 主键 ID
     */
    void remove(Long id);

    /**
     * 按客户端标识查询启用客户端(跨服务契约, 供认证服务).
     *
     * @param clientId 客户端标识
     * @return 客户端契约, 不存在或禁用返回 null
     */
    dev.dong4j.zeka.ums.client.dto.ClientDTO getEnabledByClientId(String clientId);
}
