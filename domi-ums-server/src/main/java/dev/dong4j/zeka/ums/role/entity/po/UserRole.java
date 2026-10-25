package dev.dong4j.zeka.ums.role.entity.po;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import dev.dong4j.zeka.starter.mybatis.base.BaseWithTimePO;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

import java.io.Serial;

/**
 * 用户-角色关联持久化对象, 对应表 domi_ums.sys_user_role.
 *
 * <p>关联表使用物理删除(重新分配即全删重建), 不需要逻辑删除标记,
 * 因此继承 {@link BaseWithTimePO} 而非 BaseExtendPO.</p>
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
@TableName(UserRole.TABLE_NAME)
public class UserRole extends BaseWithTimePO<Long, UserRole> {

    @Serial
    private static final long serialVersionUID = 1L;

    /** 表名 */
    public static final String TABLE_NAME = "sys_user_role";

    /** 列常量: 用户 */
    public static final String USER_ID = "user_id";
    /** 列常量: 角色 */
    public static final String ROLE_ID = "role_id";

    /** 用户 ID */
    @TableField(value = USER_ID)
    private Long userId;

    /** 角色 ID */
    @TableField(value = ROLE_ID)
    private Long roleId;
}
