package dev.dong4j.zeka.ums.menu.entity.po;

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
 * 角色-菜单关联持久化对象, 对应表 domi_ums.sys_role_menu.
 *
 * <p>关联表使用物理删除(重新分配即全删重建).</p>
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
@TableName(RoleMenu.TABLE_NAME)
public class RoleMenu extends BaseWithTimePO<Long, RoleMenu> {

    @Serial
    private static final long serialVersionUID = 1L;

    /** 表名 */
    public static final String TABLE_NAME = "sys_role_menu";

    /** 列常量: 角色 */
    public static final String ROLE_ID = "role_id";
    /** 列常量: 菜单 */
    public static final String MENU_ID = "menu_id";

    /** 角色 ID */
    @TableField(value = ROLE_ID)
    private Long roleId;

    /** 菜单 ID */
    @TableField(value = MENU_ID)
    private Long menuId;
}
