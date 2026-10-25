package dev.dong4j.zeka.ums.client.service.impl;

import dev.dong4j.zeka.kernel.auth.enums.ClientType;
import dev.dong4j.zeka.kernel.common.enums.EnabledEnum;
import dev.dong4j.zeka.starter.mybatis.service.impl.BaseServiceImpl;
import dev.dong4j.zeka.ums.client.dao.ClientDao;
import dev.dong4j.zeka.ums.client.entity.converter.ClientConverter;
import dev.dong4j.zeka.ums.client.entity.dto.ClientDTO;
import dev.dong4j.zeka.ums.client.entity.form.ClientForm;
import dev.dong4j.zeka.ums.client.entity.po.Client;
import dev.dong4j.zeka.ums.client.enums.ClientCodes;
import dev.dong4j.zeka.ums.client.service.ClientService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Arrays;
import java.util.List;

/**
 * 客户端注册管理服务实现.
 *
 * <p>默认值对齐 fkh: access 2h / refresh 3h / grant_types=password,refresh_token.
 * grantTypes 在 PO 为逗号分隔串、DTO 为列表.</p>
 *
 * @author dong4j
 * @version 1.0.0
 * @email "mailto:dong4j@gmail.com"
 * @since 1.0.0
 */
@Service
@RequiredArgsConstructor
public class ClientServiceImpl extends BaseServiceImpl<ClientDao, Client> implements ClientService {

    /** 默认 access token 有效期(秒) */
    private static final int DEFAULT_ACCESS_VALIDITY = 7200;

    /** 默认 refresh token 有效期(秒) */
    private static final int DEFAULT_REFRESH_VALIDITY = 10800;

    /** 默认授权类型 */
    private static final String DEFAULT_GRANT_TYPES = "password,refresh_token";

    /** 客户端转换器 */
    private final ClientConverter converter;

    /**
     * 查询全部客户端(按 ID 升序).
     *
     * @return 客户端列表
     */
    @Override
    public List<ClientDTO> listAll() {
        return this.lambdaQuery().orderByAsc(Client::getId).list().stream()
            .map(this::toDTO)
            .toList();
    }

    /**
     * 查询客户端详情.
     *
     * @param id 主键 ID
     * @return 客户端详情
     */
    @Override
    public ClientDTO detail(Long id) {
        Client client = this.getById(id);
        ClientCodes.CLIENT_NOT_FOUND.notNull(client);
        return this.toDTO(client);
    }

    /**
     * 新增客户端(clientId 查重, 未填项使用默认值).
     *
     * @param form 客户端表单
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void create(ClientForm form) {
        ClientCodes.CLIENT_ID_EXISTS.isNull(this.getByClientId(form.getClientId()),
            "客户端标识已存在: {}", form.getClientId());
        Client po = this.converter.f2p(form);
        po.setGrantTypes(DEFAULT_GRANT_TYPES);
        if (po.getClientType() == null) {
            po.setClientType(ClientType.SAAS);
        }
        if (form.getAccessTokenValidity() != null) {
            po.setAccessTokenValidity(form.getAccessTokenValidity());
        } else {
            po.setAccessTokenValidity(DEFAULT_ACCESS_VALIDITY);
        }
        if (form.getRefreshTokenValidity() != null) {
            po.setRefreshTokenValidity(form.getRefreshTokenValidity());
        } else {
            po.setRefreshTokenValidity(DEFAULT_REFRESH_VALIDITY);
        }
        po.setStatus(EnabledEnum.ON);
        this.save(po);
    }

    /**
     * 更新客户端(clientId 不可变, 有效期可调).
     *
     * @param id   主键 ID
     * @param form 客户端表单
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void update(Long id, ClientForm form) {
        Client client = this.getById(id);
        ClientCodes.CLIENT_NOT_FOUND.notNull(client);
        // clientId 不可变; 有效期可调
        Client po = new Client()
            .setId(id)
            .setClientName(form.getClientName())
            .setClientType(form.getClientType())
            .setAccessTokenValidity(form.getAccessTokenValidity() == null
                ? client.getAccessTokenValidity() : form.getAccessTokenValidity())
            .setRefreshTokenValidity(form.getRefreshTokenValidity() == null
                ? client.getRefreshTokenValidity() : form.getRefreshTokenValidity())
            .setRemark(form.getRemark());
        this.updateById(po);
    }

    /**
     * 启用/禁用客户端.
     *
     * @param id      主键 ID
     * @param enabled 目标状态
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void changeStatus(Long id, Boolean enabled) {
        ClientCodes.CLIENT_NOT_FOUND.notNull(this.getById(id));
        Client po = new Client().setId(id)
            .setStatus(Boolean.TRUE.equals(enabled) ? EnabledEnum.ON : EnabledEnum.OFF);
        this.updateById(po);
    }

    /**
     * 逻辑删除客户端.
     *
     * @param id 主键 ID
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void remove(Long id) {
        ClientCodes.CLIENT_NOT_FOUND.notNull(this.getById(id));
        this.removeById(id);
    }

    /**
     * 按客户端标识查询启用客户端(跨服务契约).
     *
     * @param clientId 客户端标识
     * @return 客户端契约, 不存在/禁用返回 null
     */
    @Override
    public dev.dong4j.zeka.ums.client.dto.ClientDTO getEnabledByClientId(String clientId) {
        Client client = this.getByClientId(clientId);
        if (client == null || !EnabledEnum.ON.equals(client.getStatus())) {
            return null;
        }
        return dev.dong4j.zeka.ums.client.dto.ClientDTO.builder()
            .clientId(client.getClientId())
            .clientName(client.getClientName())
            .clientType(client.getClientType() == null ? null : client.getClientType().name())
            .grantTypes(this.splitGrantTypes(client.getGrantTypes()))
            .accessTokenValidity(client.getAccessTokenValidity())
            .refreshTokenValidity(client.getRefreshTokenValidity())
            .status(true)
            .build();
    }

    /**
     * 按客户端标识查询.
     *
     * @param clientId 客户端标识
     * @return 客户端 PO, 不存在返回 null
     */
    private Client getByClientId(String clientId) {
        return this.lambdaQuery().eq(Client::getClientId, clientId).last("LIMIT 1").one();
    }

    /**
     * PO 转管理 DTO(装配 grantTypes 列表与状态).
     *
     * @param client 客户端 PO
     * @return 管理 DTO
     */
    private ClientDTO toDTO(Client client) {
        ClientDTO dto = this.converter.p2d(client);
        dto.setGrantTypes(this.splitGrantTypes(client.getGrantTypes()));
        dto.setStatus(EnabledEnum.ON.equals(client.getStatus())
            ? EnabledEnum.ON : EnabledEnum.OFF);
        dto.setId(client.getId());
        dto.setRemark(client.getRemark());
        dto.setCreateTime(client.getCreateTime());
        dto.setUpdateTime(client.getUpdateTime());
        return dto;
    }

    /**
     * 逗号分隔授权类型拆列表.
     *
     * @param grantTypes 逗号分隔串
     * @return 列表(空安全)
     */
    private List<String> splitGrantTypes(String grantTypes) {
        if (grantTypes == null || grantTypes.isBlank()) {
            return List.of();
        }
        return Arrays.stream(grantTypes.split(",")).map(String::trim).filter(s -> !s.isEmpty()).toList();
    }
}
