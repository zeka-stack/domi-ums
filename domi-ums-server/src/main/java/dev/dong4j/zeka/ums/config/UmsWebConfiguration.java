package dev.dong4j.zeka.ums.config;

import dev.dong4j.zeka.ums.internal.InternalTokenInterceptor;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * 用户中心 Web 配置: 注册内部接口令牌拦截器.
 *
 * @author dong4j
 * @version 1.0.0
 * @email "mailto:dong4j@gmail.com"
 * @since 1.0.0
 */
@Configuration
@RequiredArgsConstructor
public class UmsWebConfiguration implements WebMvcConfigurer {

    /** 用户中心配置 */
    private final UmsProperties umsProperties;

    /**
     * 注册内部接口令牌拦截器(仅拦 /api/internal/**).
     *
     * @param registry 拦截器注册器
     */
    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(new InternalTokenInterceptor(this.umsProperties))
            .addPathPatterns("/api/internal/**");
    }
}
