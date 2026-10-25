package dev.dong4j.zeka.ums.client.enums;

import dev.dong4j.zeka.kernel.common.assertion.LowestExceptionAssert;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 客户端域业务错误码(45xx).
 *
 * @author dong4j
 * @version 1.0.0
 * @email "mailto:dong4j@gmail.com"
 * @since 1.0.0
 */
@Getter
@AllArgsConstructor
public enum ClientCodes implements LowestExceptionAssert {
    /** 客户端不存在 */
    CLIENT_NOT_FOUND(4500, "客户端不存在"),

    /** 客户端标识已被占用 */
    CLIENT_ID_EXISTS(4501, "客户端标识已存在");

    /** 业务错误码 */
    private final Integer code;

    /** 错误描述 */
    private final String message;
}
