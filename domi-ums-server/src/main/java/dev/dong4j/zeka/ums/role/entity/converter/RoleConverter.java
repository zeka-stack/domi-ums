package dev.dong4j.zeka.ums.role.entity.converter;

import dev.dong4j.zeka.kernel.common.mapstruct.ExtendConverter;
import dev.dong4j.zeka.ums.role.entity.dto.RoleDTO;
import dev.dong4j.zeka.ums.role.entity.form.RoleForm;
import dev.dong4j.zeka.ums.role.entity.po.Role;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Mappings;

/**
 * 角色对象转换器(MapStruct 实现).
 *
 * @author dong4j
 * @version 1.0.0
 * @email "mailto:dong4j@gmail.com"
 * @since 1.0.0
 */
@Mapper(componentModel = "spring")
public interface RoleConverter extends ExtendConverter<RoleForm, RoleDTO, Role> {

    /**
     * 表单转 PO.
     *
     * @param form 角色表单
     * @return 角色 PO(status 等由 Service 填充)
     */
    @Override
    @Mappings({
        @Mapping(target = "status", ignore = true),
        @Mapping(target = "deleted", ignore = true),
        @Mapping(target = "createTime", ignore = true),
        @Mapping(target = "updateTime", ignore = true)
    })
    Role f2p(RoleForm form);

    /**
     * PO 转 DTO.
     *
     * @param po 角色 PO
     * @return 角色 DTO
     */
    @Override
    RoleDTO p2d(Role po);
}
