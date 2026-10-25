package dev.dong4j.zeka.ums.menu.entity.form;

import dev.dong4j.zeka.kernel.common.base.BaseForm;
import dev.dong4j.zeka.kernel.validation.group.CreateGroup;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

import java.io.Serial;

/**
 * 菜单新增/更新表单.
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
@Schema(description = "菜单表单")
public class MenuForm extends BaseForm<Long> {

    @Serial
    private static final long serialVersionUID = 1L;

    /** 父级菜单 ID */
    @Schema(description = "父级菜单ID(0-根)")
    @NotNull(groups = {CreateGroup.class}, message = "父级菜单不能为空")
    private Long parentId;

    /** 名称 */
    @Schema(description = "菜单/权限名称")
    @NotBlank(groups = {CreateGroup.class}, message = "名称不能为空")
    @Size(max = 64, message = "名称最长 64 个字符")
    private String menuName;

    /** 类型 */
    @Schema(description = "类型: 0-目录, 1-菜单, 2-按钮")
    @NotNull(groups = {CreateGroup.class}, message = "类型不能为空")
    @Min(value = 0, message = "类型取值 0-2")
    @Max(value = 2, message = "类型取值 0-2")
    private Integer menuType;

    /** 路由路径 */
    @Schema(description = "路由路径(目录/菜单)")
    @Size(max = 255, message = "路径最长 255 个字符")
    private String path;

    /** 权限标识 */
    @Schema(description = "权限标识(按钮)")
    @Size(max = 128, message = "权限标识最长 128 个字符")
    private String permission;

    /** 图标 */
    @Schema(description = "图标")
    @Size(max = 64, message = "图标最长 64 个字符")
    private String icon;

    /** 排序 */
    @Schema(description = "排序(小者在前)")
    private Integer sort;

    /** 备注 */
    @Schema(description = "备注")
    @Size(max = 255, message = "备注最长 255 个字符")
    private String remark;
}
