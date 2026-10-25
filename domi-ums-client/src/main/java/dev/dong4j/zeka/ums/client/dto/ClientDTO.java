package dev.dong4j.zeka.ums.client.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serial;
import java.io.Serializable;
import java.util.List;

/**
 * 客户端注册信息(跨服务契约).
 *
 * <p>对应 domi_ums.sys_client, 供认证服务登录时校验客户端状态、授权类型与 Token 有效期.
 * 不包含 client_secret(校验留在用户中心内部完成).</p>
 *
 * @author dong4j
 * @version 1.0.0
 * @email "mailto:dong4j@gmail.com"
 * @since 1.0.0
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ClientDTO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /** 客户端标识 */
    private String clientId;

    /** 客户端名称 */
    private String clientName;

    /** 客户端类型(kernel ClientType 名, 如 SYSTEM) */
    private String clientType;

    /** 允许的授权类型(password/refresh_token) */
    private List<String> grantTypes;

    /** access token 有效期(秒) */
    private Integer accessTokenValidity;

    /** refresh token 有效期(秒) */
    private Integer refreshTokenValidity;

    /** 状态: true-启用, false-禁用 */
    private Boolean status;
}
