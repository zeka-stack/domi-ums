package dev.dong4j.zeka.ums.role.entity.form;

import dev.dong4j.zeka.kernel.common.base.BaseForm;
import dev.dong4j.zeka.kernel.validation.group.CreateGroup;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

import java.io.Serial;
import java.util.List;

/**
 * 角色新增/更新表单.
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
@Schema(description = "角色表单")
public class RoleForm extends BaseForm<Long> {

    @Serial
    private static final long serialVersionUID = 1L;

    /** 角色名 */
    @Schema(description = "角色名")
    @NotBlank(groups = {CreateGroup.class}, message = "角色名不能为空")
    @Size(max = 64, message = "角色名最长 64 个字符")
    private String roleName;

    /** 角色标识 */
    @Schema(description = "角色标识(字母/数字/下划线/中划线, 创建后不可修改)")
    @NotBlank(groups = {CreateGroup.class}, message = "角色标识不能为空")
    @Pattern(regexp = "^[A-Za-z0-9_-]{2,64}$", message = "角色标识只能包含字母/数字/下划线/中划线, 2-64 位")
    private String roleKey;

    /** 备注 */
    @Schema(description = "备注")
    @Size(max = 255, message = "备注最长 255 个字符")
    private String remark;

    /** 菜单 ID 列表(创建/更新时一并分配, 可空) */
    @Schema(description = "菜单ID列表")
    private List<Long> menuIds;
}
