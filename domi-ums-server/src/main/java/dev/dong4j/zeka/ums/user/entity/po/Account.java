package dev.dong4j.zeka.ums.user.entity.po;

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
 * 登录账号持久化对象, 对应表 domi_ums.sys_account.
 *
 * <p>参照 fkh platform_account: 一个用户可有多个登录账号(用户名/手机/邮箱),
 * 一期由用户创建流程自动维护用户名账号, 手机/邮箱登录作为后续扩展.</p>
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
@TableName(Account.TABLE_NAME)
public class Account extends BaseWithTimePO<Long, Account> {

    @Serial
    private static final long serialVersionUID = 1L;

    /** 表名 */
    public static final String TABLE_NAME = "sys_account";

    /** 账号类型: 用户名 */
    public static final int TYPE_USERNAME = 1;
    /** 账号类型: 手机号 */
    public static final int TYPE_MOBILE = 2;
    /** 账号类型: 邮箱 */
    public static final int TYPE_EMAIL = 3;

    /** 列常量: 所属用户 */
    public static final String USER_ID = "user_id";
    /** 列常量: 登录名 */
    public static final String ACCOUNT_NAME = "account_name";
    /** 列常量: 账号类型 */
    public static final String ACCOUNT_TYPE = "account_type";
    /** 列常量: 备注 */
    public static final String REMARK = "remark";

    /** 所属用户 ID */
    @TableField(value = USER_ID)
    private Long userId;

    /** 登录名 */
    @TableField(value = ACCOUNT_NAME)
    private String accountName;

    /** 账号类型: 1-用户名, 2-手机号, 3-邮箱 */
    @TableField(value = ACCOUNT_TYPE)
    private Integer accountType;

    /** 备注 */
    @TableField(value = REMARK)
    private String remark;
}
