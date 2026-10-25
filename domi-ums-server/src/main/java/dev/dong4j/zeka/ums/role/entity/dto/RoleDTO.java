package dev.dong4j.zeka.ums.role.entity.dto;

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

/**
 * 角色管理数据传输对象(管理端契约).
 *
 * <p>与跨服务精简契约 dev.dong4j.zeka.ums.client.dto.RoleDTO 字段重叠但独立声明,
 * 避免继承带来的 MapStruct 父类字段类型冲突.</p>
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
@Schema(description = "角色信息")
public class RoleDTO extends BaseDTO<Long> {

    @Serial
    private static final long serialVersionUID = 1L;

    /** 角色名 */
    @Schema(description = "角色名")
    private String roleName;

    /** 角色标识 */
    @Schema(description = "角色标识")
    private String roleKey;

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
