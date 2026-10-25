package dev.dong4j.zeka.ums.client.entity.form;

import dev.dong4j.zeka.kernel.auth.enums.ClientType;
import dev.dong4j.zeka.kernel.common.base.BaseForm;
import dev.dong4j.zeka.kernel.validation.group.CreateGroup;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

import java.io.Serial;

/**
 * 客户端新增/更新表单.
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
@Schema(description = "客户端表单")
public class ClientForm extends BaseForm<Long> {

    @Serial
    private static final long serialVersionUID = 1L;

    /** 客户端标识 */
    @Schema(description = "客户端标识(创建后不可修改)")
    @NotBlank(groups = {CreateGroup.class}, message = "客户端标识不能为空")
    @Pattern(regexp = "^[a-z0-9-]{2,64}$", message = "客户端标识为小写字母/数字/中划线, 2-64 位")
    private String clientId;

    /** 客户端名称 */
    @Schema(description = "客户端名称")
    @Size(max = 128, message = "客户端名称最长 128 个字符")
    private String clientName;

    /** 客户端类型 */
    @Schema(description = "客户端类型")
    private ClientType clientType;

    /** access token 有效期(秒) */
    @Schema(description = "access token 有效期(秒)")
    @Min(value = 300, message = "access token 有效期至少 300 秒")
    @Max(value = 86400 * 30, message = "access token 有效期至多 30 天")
    private Integer accessTokenValidity;

    /** refresh token 有效期(秒) */
    @Schema(description = "refresh token 有效期(秒)")
    @Min(value = 600, message = "refresh token 有效期至少 600 秒")
    @Max(value = 86400 * 90, message = "refresh token 有效期至多 90 天")
    private Integer refreshTokenValidity;

    /** 备注 */
    @Schema(description = "备注")
    @Size(max = 255, message = "备注最长 255 个字符")
    private String remark;

    /** 状态(更新时使用) */
    @Schema(description = "状态")
    private Boolean enabled;
}
