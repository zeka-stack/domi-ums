package dev.dong4j.zeka.ums.user.entity.form;

import dev.dong4j.zeka.kernel.auth.enums.UserType;
import dev.dong4j.zeka.kernel.common.base.BaseForm;
import dev.dong4j.zeka.kernel.validation.constraints.Phone;
import dev.dong4j.zeka.kernel.validation.group.CreateGroup;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

import java.io.Serial;
import java.util.List;

/**
 * 用户新增/更新表单.
 *
 * <p>username/password 仅 CreateGroup 必填; 更新时二者一律忽略,
 * 密码变更走独立的重置接口.</p>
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
@Schema(description = "用户表单")
public class UserForm extends BaseForm<Long> {

    @Serial
    private static final long serialVersionUID = 1L;

    /** 用户名 */
    @Schema(description = "用户名(创建后不可修改)")
    @NotBlank(groups = {CreateGroup.class}, message = "用户名不能为空")
    @Size(max = 64, message = "用户名最长 64 个字符")
    private String username;

    /** 初始密码 */
    @Schema(description = "初始密码(仅创建时使用, 6-32 位)")
    @NotBlank(groups = {CreateGroup.class}, message = "初始密码不能为空")
    @Size(min = 6, max = 32, message = "密码长度必须在 6-32 位之间")
    private String password;

    /** 昵称 */
    @Schema(description = "昵称")
    @Size(max = 64, message = "昵称最长 64 个字符")
    private String nickname;

    /** 邮箱 */
    @Schema(description = "邮箱")
    @Email(message = "邮箱格式不正确")
    @Size(max = 128, message = "邮箱最长 128 个字符")
    private String email;

    /** 手机号 */
    @Schema(description = "手机号")
    @Phone(message = "手机号格式不正确")
    private String mobile;

    /** 头像地址 */
    @Schema(description = "头像地址")
    @Size(max = 255, message = "头像地址最长 255 个字符")
    private String avatar;

    /** 用户类型(可选, 默认 SYSTEM) */
    @Schema(description = "用户类型, 默认 SYSTEM")
    private UserType userType;

    /** 备注 */
    @Schema(description = "备注")
    @Size(max = 255, message = "备注最长 255 个字符")
    private String remark;

    /** 角色 ID 列表(创建/更新时一并分配, 可空) */
    @Schema(description = "角色ID列表")
    private List<Long> roleIds;
}
