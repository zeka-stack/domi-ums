package dev.dong4j.zeka.ums.user.enums;

import dev.dong4j.zeka.kernel.common.assertion.LowestExceptionAssert;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 用户域业务错误码(42xx).
 *
 * @author dong4j
 * @version 1.0.0
 * @email "mailto:dong4j@gmail.com"
 * @since 1.0.0
 */
@Getter
@AllArgsConstructor
public enum UserCodes implements LowestExceptionAssert {
    /** 用户不存在 */
    USER_NOT_FOUND(4200, "用户不存在"),

    /** 用户名已被占用 */
    USERNAME_EXISTS(4201, "用户名已存在"),

    /** 不允许对当前登录用户自身执行该管理操作 */
    CANNOT_OPERATE_SELF(4202, "不能对当前登录用户执行该操作"),

    /** 原密码错误 */
    OLD_PASSWORD_ERROR(4203, "原密码错误"),

    /** 用户名或密码错误(登录语义, 供认证服务映射) */
    USERNAME_OR_PASSWORD_ERROR(4204, "用户名或密码错误"),

    /** 用户已被禁用 */
    USER_DISABLED(4205, "用户已被禁用");

    /** 业务错误码 */
    private final Integer code;

    /** 错误描述 */
    private final String message;
}
