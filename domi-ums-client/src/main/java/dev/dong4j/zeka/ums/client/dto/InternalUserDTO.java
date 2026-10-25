package dev.dong4j.zeka.ums.client.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serial;
import java.io.Serializable;

/**
 * 内部用户查询结果(仅供认证服务 domi-auth 使用).
 *
 * <p>包含 password 哈希供认证服务做密码比对, 因此该对象只在服务间内部链路传输,
 * 绝不作为任何对外 REST 接口的返回体.</p>
 *
 * @author dong4j
 * @version 1.0.0
 * @email "mailto:dong4j@gmail.com"
 * @since 1.0.0
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class InternalUserDTO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /** 用户 ID */
    private Long id;

    /** 用户名(登录名) */
    private String username;

    /** 密码(BCrypt 哈希, 仅内部链路) */
    private String password;

    /** 昵称 */
    private String nickname;

    /** 邮箱 */
    private String email;

    /** 手机号 */
    private String mobile;

    /** 头像地址 */
    private String avatar;

    /** 用户类型(kernel UserType 的 value) */
    private Integer userType;

    /** 状态: true-启用, false-禁用 */
    private Boolean status;
}
