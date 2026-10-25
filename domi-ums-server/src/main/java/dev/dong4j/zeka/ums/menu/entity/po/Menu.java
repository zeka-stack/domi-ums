package dev.dong4j.zeka.ums.menu.entity.po;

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
 * 菜单持久化对象, 对应表 domi_ums.sys_menu.
 *
 * <p>目录/菜单/按钮三级树(menuType 0/1/2), 参照 fkh MenuType;
 * 按钮(permission)供后续 URL 级鉴权服务消费, 目录/菜单供前端动态路由.</p>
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
@TableName(value = Menu.TABLE_NAME, autoResultMap = true)
public class Menu extends BaseExtendPO<Long, Menu> {

    @Serial
    private static final long serialVersionUID = 1L;

    /** 表名 */
    public static final String TABLE_NAME = "sys_menu";

    /** 菜单类型: 目录 */
    public static final int TYPE_DIRECTORY = 0;
    /** 菜单类型: 菜单 */
    public static final int TYPE_MENU = 1;
    /** 菜单类型: 按钮 */
    public static final int TYPE_BUTTON = 2;

    /** 列常量: 父级 */
    public static final String PARENT_ID = "parent_id";
    /** 列常量: 名称 */
    public static final String MENU_NAME = "menu_name";
    /** 列常量: 类型 */
    public static final String MENU_TYPE = "menu_type";
    /** 列常量: 路径 */
    public static final String PATH = "path";
    /** 列常量: 权限标识 */
    public static final String PERMISSION = "permission";
    /** 列常量: 图标 */
    public static final String ICON = "icon";
    /** 列常量: 排序 */
    public static final String SORT = "sort";
    /** 列常量: 状态 */
    public static final String STATUS = "status";
    /** 列常量: 备注 */
    public static final String REMARK = "remark";

    /** 父级菜单 ID(0 表示根) */
    @TableField(value = PARENT_ID)
    private Long parentId;

    /** 菜单/权限名称 */
    @TableField(value = MENU_NAME)
    private String menuName;

    /** 类型: 0-目录, 1-菜单, 2-按钮 */
    @TableField(value = MENU_TYPE)
    private Integer menuType;

    /** 前端路由路径(目录/菜单) */
    @TableField(value = PATH)
    private String path;

    /** 权限标识(按钮级, 如 system:user:create) */
    @TableField(value = PERMISSION)
    private String permission;

    /** 图标 */
    @TableField(value = ICON)
    private String icon;

    /** 排序(小者在前) */
    @TableField(value = SORT)
    private Integer sort;

    /** 状态: 启用/禁用 */
    @TableField(value = STATUS)
    private EnabledEnum status;

    /** 备注 */
    @TableField(value = REMARK)
    private String remark;
}
