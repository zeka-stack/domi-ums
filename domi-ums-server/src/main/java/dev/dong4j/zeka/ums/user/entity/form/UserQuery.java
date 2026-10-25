package dev.dong4j.zeka.ums.user.entity.form;

import dev.dong4j.zeka.kernel.auth.enums.UserType;
import dev.dong4j.zeka.kernel.common.base.BaseQuery;
import dev.dong4j.zeka.kernel.common.enums.EnabledEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

import java.io.Serial;

/**
 * 用户分页查询条件(排序字段在 Service 层做白名单映射).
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
@Schema(description = "用户分页查询条件")
public class UserQuery extends BaseQuery<Long> {

    @Serial
    private static final long serialVersionUID = 1L;

    /** 用户名(模糊匹配) */
    @Schema(description = "用户名(模糊匹配)")
    private String username;

    /** 昵称(模糊匹配) */
    @Schema(description = "昵称(模糊匹配)")
    private String nickname;

    /** 状态精确匹配: ON-启用, OFF-禁用 */
    @Schema(description = "状态: ON-启用, OFF-禁用")
    private EnabledEnum status;

    /** 用户类型精确匹配 */
    @Schema(description = "用户类型")
    private UserType userType;
}
