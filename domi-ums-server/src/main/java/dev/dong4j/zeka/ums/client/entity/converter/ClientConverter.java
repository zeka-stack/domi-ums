package dev.dong4j.zeka.ums.client.entity.converter;

import dev.dong4j.zeka.kernel.common.mapstruct.ExtendConverter;
import dev.dong4j.zeka.ums.client.entity.dto.ClientDTO;
import dev.dong4j.zeka.ums.client.entity.form.ClientForm;
import dev.dong4j.zeka.ums.client.entity.po.Client;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Mappings;

/**
 * 客户端对象转换器.
 *
 * <p>grantTypes 在 PO 为逗号分隔字符串、DTO 为列表, 拆装逻辑由 Service 完成,
 * 转换器显式忽略避免类型不匹配告警.</p>
 *
 * @author dong4j
 * @version 1.0.0
 * @email "mailto:dong4j@gmail.com"
 * @since 1.0.0
 */
@Mapper(componentModel = "spring")
public interface ClientConverter extends ExtendConverter<ClientForm, ClientDTO, Client> {

    /**
     * 表单转 PO.
     *
     * @param form 客户端表单
     * @return 客户端 PO
     */
    @Override
    @Mappings({
        @Mapping(target = "clientSecret", ignore = true),
        @Mapping(target = "grantTypes", ignore = true),
        @Mapping(target = "status", ignore = true),
        @Mapping(target = "deleted", ignore = true),
        @Mapping(target = "createTime", ignore = true),
        @Mapping(target = "updateTime", ignore = true)
    })
    Client f2p(ClientForm form);

    /**
     * PO 转 DTO(grantTypes/status 由 Service 装配).
     *
     * @param po 客户端 PO
     * @return 客户端 DTO
     */
    @Override
    @Mappings({
        @Mapping(target = "grantTypes", ignore = true),
        @Mapping(target = "status", ignore = true)
    })
    ClientDTO p2d(Client po);

    /**
     * DTO 转 PO(反方向仅作占位: grantTypes/status 形态不同, 均由 Service 处理).
     *
     * @param dto 客户端 DTO
     * @return 客户端 PO(grantTypes/status 为 null, 调用方需自行补齐)
     */
    @Override
    @Mappings({
        @Mapping(target = "grantTypes", ignore = true),
        @Mapping(target = "status", ignore = true)
    })
    Client d2p(ClientDTO dto);

    /**
     * 废弃映射挡板: 该方向字段形态不同(status/grantTypes), 禁止 MapStruct 自动生成错误实现.
     *
     * @param dto 客户端 DTO
     * @return 恒抛异常
     */
    @Override
    @Deprecated
    default Client po(ClientDTO dto) {
        throw new UnsupportedOperationException("use d2p instead");
    }

    /**
     * 废弃映射挡板: 同 {@link #po(ClientDTO)}.
     *
     * @param po 客户端 PO
     * @return 恒抛异常
     */
    @Override
    @Deprecated
    default ClientDTO dto(Client po) {
        throw new UnsupportedOperationException("use p2d instead");
    }
}
