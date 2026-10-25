package dev.dong4j.zeka.ums.client;

import lombok.Data;

/**
 * 用户中心客户端配置(由调用方注册 {@link HttpUmsClient} 时传入).
 *
 * @author dong4j
 * @version 1.0.0
 * @email "mailto:dong4j@gmail.com"
 * @since 1.0.0
 */
@Data
public class UmsClientProperties {

    /** 用户中心基础地址, 如 http://localhost:8082 */
    private String baseUrl;

    /** 内部接口共享令牌, 与用户中心 zeka-stack.ums.internal-token 一致 */
    private String internalToken;

    /** 请求超时(毫秒) */
    private int timeoutMillis = 5000;
}
