package dev.dong4j.zeka.ums.user.entity.dto;

import dev.dong4j.zeka.kernel.auth.enums.UserType;
import dev.dong4j.zeka.kernel.common.base.BaseDTO;
import dev.dong4j.zeka.kernel.common.enums.EnabledEnum;
import dev.dong4j.zeka.ums.client.dto.RoleDTO;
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
 * 用户数据传输对象(对外契约, 不含密码).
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
@Schema(description = "用户信息")
public class UserDTO extends BaseDTO<Long> {

    @Serial
    private static final long serialVersionUID = 1L;

    /** 用户名 */
    @Schema(description = "用户名")
    private String username;

    /** 昵称 */
    @Schema(description = "昵称")
    private String nickname;

    /** 邮箱 */
    @Schema(description = "邮箱")
    private String email;

    /** 手机号 */
    @Schema(description = "手机号")
    private String mobile;

    /** 头像地址 */
    @Schema(description = "头像地址")
    private String avatar;

    /** 用户类型 */
    @Schema(description = "用户类型")
    private UserType userType;

    /** 状态: 启用/禁用 */
    @Schema(description = "状态")
    private EnabledEnum status;

    /** 备注 */
    @Schema(description = "备注")
    private String remark;

    /** 拥有的角色(详情接口返回) */
    @Schema(description = "角色列表")
    private List<RoleDTO> roles;

    /** 创建时间 */
    @Schema(description = "创建时间")
    private Date createTime;

    /** 更新时间 */
    @Schema(description = "更新时间")
    private Date updateTime;
}
