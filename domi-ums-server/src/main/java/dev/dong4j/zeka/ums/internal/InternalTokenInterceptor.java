package dev.dong4j.zeka.ums.internal;

import dev.dong4j.zeka.kernel.common.exception.LowestException;
import dev.dong4j.zeka.ums.client.http.HttpUmsClient;
import dev.dong4j.zeka.ums.config.UmsProperties;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.jetbrains.annotations.NotNull;
import org.springframework.web.servlet.HandlerInterceptor;

/**
 * 内部接口令牌拦截器.
 *
 * <p>对 /api/internal/** 校验共享令牌(请求头 X-Internal-Token 与
 * zeka-stack.ums.internal-token 比对), 不匹配直接拒绝.
 * 一期使用静态共享令牌, 后续可演进为签名/双向 TLS.</p>
 *
 * @author dong4j
 * @version 1.0.0
 * @email "mailto:dong4j@gmail.com"
 * @since 1.0.0
 */
@RequiredArgsConstructor
public class InternalTokenInterceptor implements HandlerInterceptor {

    /** 内部令牌错误码(46xx 区间) */
    public static final int INTERNAL_UNAUTHORIZED_CODE = 4600;

    /** 用户中心配置 */
    private final UmsProperties properties;

    /**
     * 校验内部令牌.
     *
     * @param request  请求
     * @param response 响应
     * @param handler  处理器
     * @return 恒为 true(失败抛异常)
     */
    @Override
    public boolean preHandle(@NotNull HttpServletRequest request,
                             @NotNull HttpServletResponse response,
                             @NotNull Object handler) {
        String token = request.getHeader(HttpUmsClient.INTERNAL_TOKEN_HEADER);
        if (token == null || token.isBlank() || !token.equals(this.properties.getInternalToken())) {
            throw new LowestException(INTERNAL_UNAUTHORIZED_CODE, "内部接口未授权");
        }
        return true;
    }
}
