package dev.dong4j.zeka.ums.user.entity.po;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import dev.dong4j.zeka.kernel.auth.enums.UserType;
import dev.dong4j.zeka.kernel.common.enums.EnabledEnum;
import dev.dong4j.zeka.starter.mybatis.base.BaseExtendPO;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

import java.io.Serial;

/**
 * 用户持久化对象, 对应表 domi_ums.sys_user.
 *
 * <p>继承 {@link BaseExtendPO} 获得 id/逻辑删除/审计时间, 子类不重复定义.
 * user_type 与 kernel {@link UserType} 对应(多类型用户共用主表,
 * 参照 fkh platform_user 设计). password 仅本中心持有, 任何对外接口不外泄.</p>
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
@TableName(value = User.TABLE_NAME, autoResultMap = true)
public class User extends BaseExtendPO<Long, User> {

    @Serial
    private static final long serialVersionUID = 1L;

    /** 表名 */
    public static final String TABLE_NAME = "sys_user";

    /** 列常量: 用户名 */
    public static final String USERNAME = "username";
    /** 列常量: 密码 */
    public static final String PASSWORD = "password";
    /** 列常量: 昵称 */
    public static final String NICKNAME = "nickname";
    /** 列常量: 邮箱 */
    public static final String EMAIL = "email";
    /** 列常量: 手机号 */
    public static final String MOBILE = "mobile";
    /** 列常量: 头像 */
    public static final String AVATAR = "avatar";
    /** 列常量: 用户类型 */
    public static final String USER_TYPE = "user_type";
    /** 列常量: 状态 */
    public static final String STATUS = "status";
    /** 列常量: 备注 */
    public static final String REMARK = "remark";

    /** 用户名(登录名, 创建后不可修改) */
    @TableField(value = USERNAME)
    private String username;

    /** 密码(BCrypt 哈希, 不对外输出) */
    @TableField(value = PASSWORD)
    private String password;

    /** 昵称(展示名) */
    @TableField(value = NICKNAME)
    private String nickname;

    /** 邮箱 */
    @TableField(value = EMAIL)
    private String email;

    /** 手机号 */
    @TableField(value = MOBILE)
    private String mobile;

    /** 头像地址 */
    @TableField(value = AVATAR)
    private String avatar;

    /** 用户类型(多类型用户共用主表) */
    @TableField(value = USER_TYPE)
    private UserType userType;

    /** 状态: 启用/禁用 */
    @TableField(value = STATUS)
    private EnabledEnum status;

    /** 备注 */
    @TableField(value = REMARK)
    private String remark;
}
