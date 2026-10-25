package dev.dong4j.zeka.ums.role.entity.po;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import dev.dong4j.zeka.kernel.common.enums.EnabledEnum;
import dev.dong4j.zeka.starter.mybatis.base.BaseExtendPO;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

import java.io.Serial;

/**
 * 角色持久化对象, 对应表 domi_ums.sys_role.
 *
 * <p>role_key 进入 JWT 的 roles 载荷(AuthorizationRole.roleKey),
 * 是权限判断的稳定标识, 创建后不可修改.</p>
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
@TableName(value = Role.TABLE_NAME, autoResultMap = true)
public class Role extends BaseExtendPO<Long, Role> {

    @Serial
    private static final long serialVersionUID = 1L;

    /** 表名 */
    public static final String TABLE_NAME = "sys_role";

    /** 列常量: 角色名 */
    public static final String ROLE_NAME = "role_name";
    /** 列常量: 角色标识 */
    public static final String ROLE_KEY = "role_key";
    /** 列常量: 状态 */
    public static final String STATUS = "status";
    /** 列常量: 备注 */
    public static final String REMARK = "remark";

    /** 角色名(展示) */
    @TableField(value = ROLE_NAME)
    private String roleName;

    /** 角色标识(JWT 载荷, 创建后不可修改) */
    @TableField(value = ROLE_KEY)
    private String roleKey;

    /** 状态: 启用/禁用 */
    @TableField(value = STATUS)
    private EnabledEnum status;

    /** 备注 */
    @TableField(value = REMARK)
    private String remark;
}
