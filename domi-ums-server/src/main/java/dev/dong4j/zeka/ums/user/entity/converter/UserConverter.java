package dev.dong4j.zeka.ums.user.entity.converter;

import dev.dong4j.zeka.kernel.common.mapstruct.ExtendConverter;
import dev.dong4j.zeka.ums.user.entity.dto.UserDTO;
import dev.dong4j.zeka.ums.user.entity.form.UserForm;
import dev.dong4j.zeka.ums.user.entity.po.User;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Mappings;

/**
 * 用户对象转换器(MapStruct 实现).
 *
 * <p>f2p 忽略 password(经编码器写入)与 status 等服务端管理字段;
 * roles 由 Service 单独装配, 转换器不处理.</p>
 *
 * @author dong4j
 * @version 1.0.0
 * @email "mailto:dong4j@gmail.com"
 * @since 1.0.0
 */
@Mapper(componentModel = "spring")
public interface UserConverter extends ExtendConverter<UserForm, UserDTO, User> {

    /**
     * 表单转 PO.
     *
     * @param form 用户表单
     * @return 用户 PO(password/status 等由 Service 填充)
     */
    @Override
    @Mappings({
        @Mapping(target = "password", ignore = true),
        @Mapping(target = "status", ignore = true),
        @Mapping(target = "deleted", ignore = true),
        @Mapping(target = "createTime", ignore = true),
        @Mapping(target = "updateTime", ignore = true)
    })
    User f2p(UserForm form);

    /**
     * PO 转 DTO(password 不在契约中).
     *
     * @param po 用户 PO
     * @return 用户 DTO
     */
    @Override
    UserDTO p2d(User po);
}
