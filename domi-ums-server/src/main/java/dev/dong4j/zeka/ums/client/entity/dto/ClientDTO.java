package dev.dong4j.zeka.ums.client.entity.dto;

import dev.dong4j.zeka.kernel.auth.enums.ClientType;
import dev.dong4j.zeka.kernel.common.base.BaseDTO;
import dev.dong4j.zeka.kernel.common.enums.EnabledEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

import java.io.Serial;
import java.util.Date;
import java.util.List;

/**
 * 客户端管理数据传输对象(管理端契约, 不含 client_secret).
 *
 * <p>grantTypes 为列表形态(PO 为逗号分隔串, 拆装在 Service);
 * 与跨服务契约独立声明, 避免 MapStruct 类型冲突.</p>
 *
 * @author dong4j
 * @version 1.0.0
 * @email "mailto:dong4j@gmail.com"
 * @since 1.0.0
 */
@Data
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
@Schema(description = "客户端信息")
public class ClientDTO extends BaseDTO<Long> {

    @Serial
    private static final long serialVersionUID = 1L;

    /** 客户端标识 */
    @Schema(description = "客户端标识")
    private String clientId;

    /** 客户端名称 */
    @Schema(description = "客户端名称")
    private String clientName;

    /** 客户端类型 */
    @Schema(description = "客户端类型")
    private ClientType clientType;

    /** 允许的授权类型 */
    @Schema(description = "授权类型")
    private List<String> grantTypes;

    /** access token 有效期(秒) */
    @Schema(description = "access token 有效期(秒)")
    private Integer accessTokenValidity;

    /** refresh token 有效期(秒) */
    @Schema(description = "refresh token 有效期(秒)")
    private Integer refreshTokenValidity;

    /** 状态: 启用/禁用 */
    @Schema(description = "状态")
    private EnabledEnum status;

    /** 备注 */
    @Schema(description = "备注")
    private String remark;

    /** 创建时间 */
    @Schema(description = "创建时间")
    private Date createTime;

    /** 更新时间 */
    @Schema(description = "更新时间")
    private Date updateTime;
}
