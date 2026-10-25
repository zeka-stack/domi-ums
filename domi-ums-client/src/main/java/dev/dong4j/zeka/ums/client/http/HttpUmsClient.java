package dev.dong4j.zeka.ums.client.http;

import com.fasterxml.jackson.core.type.TypeReference;
import dev.dong4j.zeka.kernel.common.util.Jsons;
import dev.dong4j.zeka.ums.client.UmsClient;
import dev.dong4j.zeka.ums.client.UmsClientProperties;
import dev.dong4j.zeka.ums.client.dto.ClientDTO;
import dev.dong4j.zeka.ums.client.dto.InternalUserDTO;
import dev.dong4j.zeka.ums.client.dto.RoleDTO;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;

import java.io.IOException;
import java.io.Serial;
import java.io.Serializable;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * {@link UmsClient} 的默认 HTTP 实现(JDK HttpClient, 零额外依赖).
 *
 * <p>调用用户中心 /api/internal/** 内部接口, 请求头携带共享令牌 X-Internal-Token.
 * 响应解析使用本类自带的 SimpleResult 而非 kernel 的 Result 多态结构,
 * 规避跨服务 Jackson 多态反序列化对泛型 data 的丢失.
 * 查询类接口失败(如未找到)统一返回 null/空集合, 由认证层转换为业务语义.</p>
 *
 * @author dong4j
 * @version 1.0.0
 * @email "mailto:dong4j@gmail.com"
 * @since 1.0.0
 */
@Slf4j
public class HttpUmsClient implements UmsClient {

    /** 内部令牌请求头 */
    public static final String INTERNAL_TOKEN_HEADER = "X-Internal-Token";

    /** 用户中心基础地址配置键(供调用方装配时引用) */
    private final UmsClientProperties properties;

    /** HTTP 客户端(连接超时使用配置值) */
    private final HttpClient httpClient;

    public HttpUmsClient(UmsClientProperties properties) {
        this.properties = properties;
        this.httpClient = HttpClient.newBuilder()
            .connectTimeout(Duration.ofMillis(properties.getTimeoutMillis()))
            .build();
    }

    /**
     * 按登录名查用户.
     *
     * @param unique   登录名(用户名/手机号/邮箱)
     * @param userType 用户类型限制, null 不限
     * @return 匹配用户, 未找到返回 null
     */
    @Override
    public InternalUserDTO getByUnique(String unique, Integer userType) {
        Map<String, Object> body = new HashMap<>(4);
        body.put("unique", unique);
        body.put("userType", userType);
        SimpleResult<InternalUserDTO> result = this.post("/api/internal/users/get-by-unique", body,
            new TypeReference<>() {
            });
        if (result == null || !result.success || result.data == null) {
            return null;
        }
        // Zeka 响应包装可能把 null 序列化为空对象, 以业务键判空兜底
        return isBlank(result.data.getUsername()) ? null : result.data;
    }

    /**
     * 查询用户启用角色.
     *
     * @param userId 用户 ID
     * @return 角色列表(通信失败返回空列表)
     */
    @Override
    public List<RoleDTO> getUserRoles(Long userId) {
        SimpleResult<List<RoleDTO>> result = this.get("/api/internal/users/" + userId + "/roles",
            new TypeReference<>() {
            });
        return result == null || !result.success || result.data == null ? List.of() : result.data;
    }

    /**
     * 查询启用客户端.
     *
     * @param clientId 客户端标识
     * @return 客户端信息, 未找到/禁用/通信失败返回 null
     */
    @Override
    public ClientDTO getClient(String clientId) {
        SimpleResult<ClientDTO> result = this.get("/api/internal/clients/" + clientId,
            new TypeReference<>() {
            });
        if (result == null || !result.success || result.data == null) {
            return null;
        }
        // 同上: 空对象视为未找到
        return isBlank(result.data.getClientId()) ? null : result.data;
    }

    /**
     * GET 请求并解析统一响应结构.
     *
     * @param path 请求路径
     * @param type 响应泛型
     * @param <T>  数据类型
     * @return 响应结构, 通信失败返回 null
     */
    private <T> SimpleResult<T> get(String path, TypeReference<SimpleResult<T>> type) {
        return this.execute(HttpRequest.newBuilder()
            .uri(URI.create(this.properties.getBaseUrl() + path))
            .header(INTERNAL_TOKEN_HEADER, this.properties.getInternalToken())
            .GET()
            .build(), type);
    }

    /**
     * POST JSON 请求并解析统一响应结构.
     *
     * @param path 请求路径
     * @param body 请求体
     * @param type 响应泛型
     * @param <T>  数据类型
     * @return 响应结构, 通信失败返回 null
     */
    private <T> SimpleResult<T> post(String path, Object body, TypeReference<SimpleResult<T>> type) {
        return this.execute(HttpRequest.newBuilder()
            .uri(URI.create(this.properties.getBaseUrl() + path))
            .header(INTERNAL_TOKEN_HEADER, this.properties.getInternalToken())
            .header("Content-Type", "application/json")
            .POST(HttpRequest.BodyPublishers.ofString(Jsons.toJson(body)))
            .build(), type);
    }

    /**
     * 执行请求并反序列化.
     *
     * @param request 请求
     * @param type    响应泛型
     * @param <T>     数据类型
     * @return 响应结构, 通信失败返回 null 并记录日志
     */
    private <T> SimpleResult<T> execute(HttpRequest request, TypeReference<SimpleResult<T>> type) {
        try {
            HttpResponse<String> response =
                this.httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() != 200) {
                log.error("调用用户中心失败: {} -> {}", request.uri(), response.statusCode());
                return null;
            }
            return Jsons.getInstance().readValue(response.body(), type);
        } catch (IOException e) {
            log.error("调用用户中心异常: {} -> {}", request.uri(), e.getMessage());
            return null;
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            log.error("调用用户中心被中断: {}", request.uri());
            return null;
        }
    }

    /**
     * 原生判空(client 包不依赖 spring/kernel 工具, 保持最小依赖面).
     *
     * @param value 待判字符串
     * @return true 表示空白
     */
    private static boolean isBlank(String value) {
        return value == null || value.isBlank();
    }

    /**
     * 跨服务响应结构(对齐 Zeka Result 字段的最小集, 规避多态反序列化).
     */
    @Data
    public static class SimpleResult<T> implements Serializable {
        @Serial
        private static final long serialVersionUID = 1L;

        /** 状态码 */
        private Integer code;

        /** 是否成功 */
        private boolean success;

        /** 数据 */
        private T data;

        /** 消息 */
        private String message;
    }
}
