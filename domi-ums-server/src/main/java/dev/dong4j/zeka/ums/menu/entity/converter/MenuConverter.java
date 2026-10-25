package dev.dong4j.zeka.ums.menu.entity.converter;

import dev.dong4j.zeka.kernel.common.mapstruct.ExtendConverter;
import dev.dong4j.zeka.ums.menu.entity.dto.MenuDTO;
import dev.dong4j.zeka.ums.menu.entity.form.MenuForm;
import dev.dong4j.zeka.ums.menu.entity.po.Menu;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Mappings;

/**
 * 菜单对象转换器(children/status 由 Service 装配).
 *
 * @author dong4j
 * @version 1.0.0
 * @email "mailto:dong4j@gmail.com"
 * @since 1.0.0
 */
@Mapper(componentModel = "spring")
public interface MenuConverter extends ExtendConverter<MenuForm, MenuDTO, Menu> {

    /**
     * 表单转 PO.
     *
     * @param form 菜单表单
     * @return 菜单 PO
     */
    @Override
    @Mappings({
        @Mapping(target = "status", ignore = true),
        @Mapping(target = "deleted", ignore = true),
        @Mapping(target = "createTime", ignore = true),
        @Mapping(target = "updateTime", ignore = true)
    })
    Menu f2p(MenuForm form);

    /**
     * PO 转 DTO(children/status 由 Service 装配).
     *
     * @param po 菜单 PO
     * @return 菜单 DTO
     */
    @Override
    @Mappings({
        @Mapping(target = "children", ignore = true),
        @Mapping(target = "status", ignore = true)
    })
    MenuDTO p2d(Menu po);

    /**
     * DTO 转 PO(反方向占位: status 形态不同, 由 Service 处理).
     *
     * @param dto 菜单 DTO
     * @return 菜单 PO(status 为 null, 调用方需自行补齐)
     */
    @Override
    @Mappings({
        @Mapping(target = "status", ignore = true)
    })
    Menu d2p(MenuDTO dto);

    /**
     * 废弃映射挡板: 该方向 status 形态不同, 禁止 MapStruct 自动生成错误实现.
     *
     * @param dto 菜单 DTO
     * @return 恒抛异常
     */
    @Override
    @Deprecated
    default Menu po(MenuDTO dto) {
        throw new UnsupportedOperationException("use d2p instead");
    }

    /**
     * 废弃映射挡板: 同 {@link #po(MenuDTO)}.
     *
     * @param po 菜单 PO
     * @return 恒抛异常
     */
    @Override
    @Deprecated
    default MenuDTO dto(Menu po) {
        throw new UnsupportedOperationException("use p2d instead");
    }
}
