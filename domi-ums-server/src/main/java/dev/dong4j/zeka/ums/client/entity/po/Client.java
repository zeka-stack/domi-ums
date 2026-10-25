package dev.dong4j.zeka.ums.client.entity.po;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import dev.dong4j.zeka.kernel.auth.enums.ClientType;
import dev.dong4j.zeka.kernel.common.enums.EnabledEnum;
import dev.dong4j.zeka.starter.mybatis.base.BaseExtendPO;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

import java.io.Serial;

/**
 * 客户端注册持久化对象, 对应表 domi_ums.sys_client.
 *
 * <p>fkh oauth_client_details 的演进版: additionalInformation JSON 拆为
 * 显式列(client_type 等), Token 有效期按客户端粒度可配.</p>
 *
 * @author dong4j
 * @version 1.0.0
 * @email "mailto:dong4j@gmail.com"
 * @since 1.0.0
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = true)
@TableName(value = Client.TABLE_NAME, autoResultMap = true)
public class Client extends BaseExtendPO<Long, Client> {

    @Serial
    private static final long serialVersionUID = 1L;

    /** 表名 */
    public static final String TABLE_NAME = "sys_client";

    /** 列常量: 客户端标识 */
    public static final String CLIENT_ID = "client_id";
    /** 列常量: 客户端名称 */
    public static final String CLIENT_NAME = "client_name";
    /** 列常量: 客户端密钥 */
    public static final String CLIENT_SECRET = "client_secret";
    /** 列常量: 客户端类型 */
    public static final String CLIENT_TYPE = "client_type";
    /** 列常量: 授权类型 */
    public static final String GRANT_TYPES = "grant_types";
    /** 列常量: access 有效期 */
    public static final String ACCESS_TOKEN_VALIDITY = "access_token_validity";
    /** 列常量: refresh 有效期 */
    public static final String REFRESH_TOKEN_VALIDITY = "refresh_token_validity";
    /** 列常量: 状态 */
    public static final String STATUS = "status";
    /** 列常量: 备注 */
    public static final String REMARK = "remark";

    /** 客户端标识(业务应用唯一, 创建后不可修改) */
    @TableField(value = CLIENT_ID)
    private String clientId;

    /** 客户端名称 */
    @TableField(value = CLIENT_NAME)
    private String clientName;

    /** 客户端密钥(BCrypt; 一期 trusted-client 模式不强制校验) */
    @TableField(value = CLIENT_SECRET)
    private String clientSecret;

    /** 客户端类型(kernel ClientType) */
    @TableField(value = CLIENT_TYPE)
    private ClientType clientType;

    /** 允许的授权类型(逗号分隔, 如 password,refresh_token) */
    @TableField(value = GRANT_TYPES)
    private String grantTypes;

    /** access token 有效期(秒) */
    @TableField(value = ACCESS_TOKEN_VALIDITY)
    private Integer accessTokenValidity;

    /** refresh token 有效期(秒) */
    @TableField(value = REFRESH_TOKEN_VALIDITY)
    private Integer refreshTokenValidity;

    /** 状态: 启用/禁用 */
    @TableField(value = STATUS)
    private EnabledEnum status;

    /** 备注 */
    @TableField(value = REMARK)
    private String remark;
}
