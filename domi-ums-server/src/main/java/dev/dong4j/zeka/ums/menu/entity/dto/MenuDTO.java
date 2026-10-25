package dev.dong4j.zeka.ums.menu.entity.dto;

import dev.dong4j.zeka.kernel.common.base.BaseDTO;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

import java.io.Serial;
import java.util.List;

/**
 * 菜单数据传输对象(树形结构, children 递归).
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
@Schema(description = "菜单信息")
public class MenuDTO extends BaseDTO<Long> {

    @Serial
    private static final long serialVersionUID = 1L;

    /** 父级菜单 ID */
    @Schema(description = "父级菜单ID(0-根)")
    private Long parentId;

    /** 菜单/权限名称 */
    @Schema(description = "名称")
    private String menuName;

    /** 类型: 0-目录, 1-菜单, 2-按钮 */
    @Schema(description = "类型")
    private Integer menuType;

    /** 前端路由路径 */
    @Schema(description = "路由路径")
    private String path;

    /** 权限标识 */
    @Schema(description = "权限标识")
    private String permission;

    /** 图标 */
    @Schema(description = "图标")
    private String icon;

    /** 排序 */
    @Schema(description = "排序")
    private Integer sort;

    /** 状态: true-启用 */
    @Schema(description = "状态")
    private Boolean status;

    /** 子节点 */
    @Schema(description = "子菜单")
    private List<MenuDTO> children;
}
