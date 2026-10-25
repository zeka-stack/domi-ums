package dev.dong4j.zeka.ums.role.enums;

import dev.dong4j.zeka.kernel.common.assertion.LowestExceptionAssert;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 角色域业务错误码(43xx).
 *
 * @author dong4j
 * @version 1.0.0
 * @email "mailto:dong4j@gmail.com"
 * @since 1.0.0
 */
@Getter
@AllArgsConstructor
public enum RoleCodes implements LowestExceptionAssert {
    /** 角色不存在 */
    ROLE_NOT_FOUND(4300, "角色不存在"),

    /** 角色标识已被占用 */
    ROLE_KEY_EXISTS(4301, "角色标识已存在"),

    /** 不能删除/禁用仍绑定用户的角色 */
    ROLE_IN_USE(4302, "角色仍绑定用户, 不能操作");

    /** 业务错误码 */
    private final Integer code;

    /** 错误描述 */
    private final String message;
}
