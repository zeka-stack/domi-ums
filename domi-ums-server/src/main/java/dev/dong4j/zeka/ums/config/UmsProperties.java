package dev.dong4j.zeka.ums.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * 用户中心业务配置.
 *
 * @author dong4j
 * @version 1.0.0
 * @email "mailto:dong4j@gmail.com"
 * @since 1.0.0
 */
@Data
@Component
@ConfigurationProperties(prefix = UmsProperties.PREFIX)
public class UmsProperties {

    /** 配置前缀 */
    public static final String PREFIX = "zeka-stack.ums";

    /** 内部接口共享令牌(开发默认值, 生产必须覆盖) */
    public static final String DEFAULT_INTERNAL_TOKEN = "domi-ums-default-internal-token";

    /** 内部接口共享令牌, domi-auth 调用 /api/internal/** 时通过 X-Internal-Token 携带 */
    private String internalToken = DEFAULT_INTERNAL_TOKEN;
}
