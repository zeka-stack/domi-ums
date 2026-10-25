package dev.dong4j.zeka.ums.config;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import dev.dong4j.zeka.kernel.auth.enums.ClientType;
import dev.dong4j.zeka.kernel.auth.enums.UserType;
import dev.dong4j.zeka.kernel.common.enums.EnabledEnum;
import dev.dong4j.zeka.ums.client.dao.ClientDao;
import dev.dong4j.zeka.ums.client.entity.po.Client;
import dev.dong4j.zeka.ums.role.dao.RoleDao;
import dev.dong4j.zeka.ums.role.dao.UserRoleDao;
import dev.dong4j.zeka.ums.role.entity.po.Role;
import dev.dong4j.zeka.ums.role.entity.po.UserRole;
import dev.dong4j.zeka.ums.user.dao.AccountDao;
import dev.dong4j.zeka.ums.user.dao.UserDao;
import dev.dong4j.zeka.ums.user.entity.po.Account;
import dev.dong4j.zeka.ums.user.entity.po.User;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/**
 * 用户中心初始数据写入器.
 *
 * <p>BCrypt 哈希无法在 SQL 预生成, 首次启动(各表为空)时写入:
 * 默认管理员 admin/admin123 + ADMIN 角色 + 绑定 + 默认客户端 dashboard.
 * 各项独立幂等判断, 便于部分环境只补数据.</p>
 *
 * @author dong4j
 * @version 1.0.0
 * @email "mailto:dong4j@gmail.com"
 * @since 1.0.0
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class UmsDataInitializer implements ApplicationRunner {

    /** 默认管理员账号 */
    public static final String DEFAULT_ADMIN_USERNAME = "admin";

    /** 默认管理员初始密码 */
    public static final String DEFAULT_ADMIN_PASSWORD = "admin123";

    /** 默认超级角色标识 */
    public static final String DEFAULT_ROLE_KEY = "ADMIN";

    /** 默认客户端标识(后台管理前端) */
    public static final String DEFAULT_CLIENT_ID = "dashboard";

    /** 用户数据访问 */
    private final UserDao userDao;

    /** 角色数据访问 */
    private final RoleDao roleDao;

    /** 用户角色关联数据访问 */
    private final UserRoleDao userRoleDao;

    /** 客户端数据访问 */
    private final ClientDao clientDao;

    /** 登录账号数据访问 */
    private final AccountDao accountDao;

    /** 密码编码器 */
    private final PasswordEncoder passwordEncoder;

    /**
     * 按需写入初始数据.
     *
     * @param args 启动参数(未使用)
     */
    @Override
    public void run(ApplicationArguments args) {
        if (this.userDao.selectCount(null) == 0) {
            User admin = new User()
                .setUsername(DEFAULT_ADMIN_USERNAME)
                .setPassword(this.passwordEncoder.encode(DEFAULT_ADMIN_PASSWORD))
                .setNickname("系统管理员")
                .setEmail("admin@zeka.local")
                .setUserType(UserType.SYSTEM)
                .setStatus(EnabledEnum.ON)
                .setRemark("系统初始化的默认管理员账号");
            this.userDao.insert(admin);
            this.accountDao.insert(new Account()
                .setUserId(admin.getId())
                .setAccountName(admin.getUsername())
                .setAccountType(Account.TYPE_USERNAME)
                .setRemark("初始化自动生成"));
            log.warn("已初始化默认管理员: {} / {}, 请尽快修改密码", DEFAULT_ADMIN_USERNAME, DEFAULT_ADMIN_PASSWORD);

            Role adminRole = this.ensureRole();
            this.userRoleDao.insert(new UserRole().setUserId(admin.getId()).setRoleId(adminRole.getId()));
        }
        this.ensureRole();
        this.ensureClient();
    }

    /**
     * 确保 ADMIN 角色存在.
     *
     * @return ADMIN 角色
     */
    private Role ensureRole() {
        Role exist = this.roleDao.selectOne(new LambdaQueryWrapper<Role>()
            .eq(Role::getRoleKey, DEFAULT_ROLE_KEY).last("LIMIT 1"));
        if (exist != null) {
            return exist;
        }
        Role role = new Role()
            .setRoleName("超级管理员")
            .setRoleKey(DEFAULT_ROLE_KEY)
            .setStatus(EnabledEnum.ON)
            .setRemark("系统初始化的默认超级角色");
        this.roleDao.insert(role);
        return role;
    }

    /**
     * 确保 dashboard 客户端存在.
     */
    private void ensureClient() {
        Long count = this.clientDao.selectCount(new LambdaQueryWrapper<Client>()
            .eq(Client::getClientId, DEFAULT_CLIENT_ID));
        if (count != null && count > 0) {
            return;
        }
        this.clientDao.insert(new Client()
            .setClientId(DEFAULT_CLIENT_ID)
            .setClientName("后台管理前端")
            .setClientType(ClientType.SAAS)
            .setGrantTypes("password,refresh_token")
            .setAccessTokenValidity(7200)
            .setRefreshTokenValidity(10800)
            .setStatus(EnabledEnum.ON)
            .setRemark("系统初始化的默认客户端"));
    }
}
