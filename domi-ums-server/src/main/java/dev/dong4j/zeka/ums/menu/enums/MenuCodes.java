package dev.dong4j.zeka.ums.menu.enums;

import dev.dong4j.zeka.kernel.common.assertion.LowestExceptionAssert;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 菜单域业务错误码(44xx).
 *
 * @author dong4j
 * @version 1.0.0
 * @email "mailto:dong4j@gmail.com"
 * @since 1.0.0
 */
@Getter
@AllArgsConstructor
public enum MenuCodes implements LowestExceptionAssert {
    /** 菜单不存在 */
    MENU_NOT_FOUND(4400, "菜单不存在"),

    /** 不能删除存在子菜单的节点 */
    MENU_HAS_CHILDREN(4401, "存在子菜单, 不能删除"),

    /** 父级菜单类型不合法(按钮不能作为父级) */
    INVALID_PARENT_TYPE(4402, "父级不能是按钮类型");

    /** 业务错误码 */
    private final Integer code;

    /** 错误描述 */
    private final String message;
}
