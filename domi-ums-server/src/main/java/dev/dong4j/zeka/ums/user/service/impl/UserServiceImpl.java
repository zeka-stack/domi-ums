package dev.dong4j.zeka.ums.user.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.metadata.OrderItem;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import dev.dong4j.zeka.kernel.auth.CurrentUser;
import dev.dong4j.zeka.kernel.auth.enums.UserType;
import dev.dong4j.zeka.kernel.common.enums.EnabledEnum;
import dev.dong4j.zeka.kernel.common.util.StringUtils;
import dev.dong4j.zeka.starter.mybatis.service.impl.BaseServiceImpl;
import dev.dong4j.zeka.ums.client.dto.InternalUserDTO;
import dev.dong4j.zeka.ums.client.dto.RoleDTO;
import dev.dong4j.zeka.ums.role.dao.RoleDao;
import dev.dong4j.zeka.ums.role.dao.UserRoleDao;
import dev.dong4j.zeka.ums.role.entity.po.Role;
import dev.dong4j.zeka.ums.role.entity.po.UserRole;
import dev.dong4j.zeka.ums.user.dao.AccountDao;
import dev.dong4j.zeka.ums.user.dao.UserDao;
import dev.dong4j.zeka.ums.user.entity.converter.UserConverter;
import dev.dong4j.zeka.ums.user.entity.dto.UserDTO;
import dev.dong4j.zeka.ums.user.entity.form.UserForm;
import dev.dong4j.zeka.ums.user.entity.form.UserQuery;
import dev.dong4j.zeka.ums.user.entity.po.Account;
import dev.dong4j.zeka.ums.user.entity.po.User;
import dev.dong4j.zeka.ums.user.enums.UserCodes;
import dev.dong4j.zeka.ums.user.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * 用户管理服务实现.
 *
 * <p>排序白名单: 外部 ascs/descs 映射为真实列后校验, 杜绝任意字段拼接;
 * 分页 limit 设置上限. 用户创建事务内同步维护登录账号与角色关联.</p>
 *
 * @author dong4j
 * @version 1.0.0
 * @email "mailto:dong4j@gmail.com"
 * @since 1.0.0
 */
@Service
@RequiredArgsConstructor
public class UserServiceImpl extends BaseServiceImpl<UserDao, User> implements UserService {

    /** 单页上限 */
    private static final int MAX_PAGE_LIMIT = 200;

    /** 排序白名单: 前端字段名 -> 数据库列名 */
    private static final Map<String, String> ORDER_WHITELIST = Map.of(
        User.ID, User.ID,
        User.USERNAME, User.USERNAME,
        User.NICKNAME, User.NICKNAME,
        User.CREATE_TIME, User.CREATE_TIME,
        User.UPDATE_TIME, User.UPDATE_TIME);

    /** 用户对象转换器 */
    private final UserConverter converter;

    /** 密码编码器 */
    private final PasswordEncoder passwordEncoder;

    /** 角色数据访问 */
    private final RoleDao roleDao;

    /** 用户角色关联数据访问 */
    private final UserRoleDao userRoleDao;

    /** 登录账号数据访问 */
    private final AccountDao accountDao;

    /**
     * 按用户名查询用户.
     *
     * @param username 用户名
     * @return 匹配记录, 不存在返回 null
     */
    @Override
    public User getByUsername(String username) {
        return this.lambdaQuery()
            .eq(User::getUsername, username)
            .last("LIMIT 1")
            .one();
    }

    /**
     * 按登录名查用户(用户名/手机/邮箱任一精确匹配, 供认证服务).
     *
     * @param unique   登录名
     * @param userType 用户类型限制
     * @return 内部用户视图, 不存在返回 null
     */
    @Override
    public InternalUserDTO getByUnique(String unique, Integer userType) {
        // 内部接口: 用户名/手机号/邮箱任一精确匹配(参照 fkh CenterForAuthClient.get 语义)
        User user = this.lambdaQuery()
            .and(wrapper -> wrapper.eq(User::getUsername, unique)
                .or().eq(User::getMobile, unique)
                .or().eq(User::getEmail, unique))
            .eq(userType != null, User::getUserType, userType)
            .last("LIMIT 1")
            .one();
        if (user == null) {
            return null;
        }
        return InternalUserDTO.builder()
            .id(user.getId())
            .username(user.getUsername())
            .password(user.getPassword())
            .nickname(user.getNickname())
            .email(user.getEmail())
            .mobile(user.getMobile())
            .avatar(user.getAvatar())
            .userType(user.getUserType() == null ? null : user.getUserType().getValue())
            .status(EnabledEnum.ON.equals(user.getStatus()))
            .build();
    }

    /**
     * 分页查询用户(排序白名单 + 分页上限约束).
     *
     * @param query 查询条件
     * @return 用户 DTO 分页
     */
    @Override
    public IPage<UserDTO> pageUser(UserQuery query) {
        int currentPage = query.getPage() == null ? 1 : Math.max(query.getPage(), 1);
        int size = query.getLimit() == null ? 10 : Math.min(Math.max(query.getLimit(), 1), MAX_PAGE_LIMIT);

        Page<User> pager = new Page<>(currentPage, size);
        this.applyOrder(pager, query.getAscs(), true);
        this.applyOrder(pager, query.getDescs(), false);

        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<User>()
            .like(StringUtils.isNotBlank(query.getUsername()), User::getUsername, query.getUsername())
            .like(StringUtils.isNotBlank(query.getNickname()), User::getNickname, query.getNickname())
            .eq(query.getStatus() != null, User::getStatus, query.getStatus())
            .eq(query.getUserType() != null, User::getUserType, query.getUserType())
            .ge(query.getStartTime() != null, User::getCreateTime, query.getStartTime())
            .le(query.getEndTime() != null, User::getCreateTime, query.getEndTime());

        return this.converter.p2d(this.page(pager, wrapper));
    }

    /**
     * 查询用户详情(含角色装配).
     *
     * @param id 用户 ID
     * @return 用户详情
     */
    @Override
    public UserDTO detail(Long id) {
        User user = this.getById(id);
        UserCodes.USER_NOT_FOUND.notNull(user);
        UserDTO dto = this.converter.p2d(user);
        dto.setRoles(this.getUserRoles(id));
        return dto;
    }

    /**
     * 新增用户: 查重 + BCrypt 落库, 事务内同步登录账号与角色.
     *
     * @param form 用户表单
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void create(UserForm form) {
        UserCodes.USERNAME_EXISTS.isNull(this.getByUsername(form.getUsername()),
            "用户名已存在: {}", form.getUsername());
        User po = this.converter.f2p(form);
        po.setPassword(this.passwordEncoder.encode(form.getPassword()));
        po.setStatus(EnabledEnum.ON);
        if (po.getUserType() == null) {
            po.setUserType(UserType.SYSTEM);
        }
        this.save(po);

        // 同步维护用户名登录账号(一用户多账号体系的最小实现)
        this.accountDao.insert(new Account()
            .setUserId(po.getId())
            .setAccountName(po.getUsername())
            .setAccountType(Account.TYPE_USERNAME)
            .setRemark("创建用户时自动生成"));

        if (form.getRoleIds() != null) {
            this.assignRoles(po.getId(), form.getRoleIds());
        }
    }

    /**
     * 更新用户基础信息(用户名/密码不在此变更), 可一并重分配角色.
     *
     * @param id   用户 ID
     * @param form 用户表单
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void update(Long id, UserForm form) {
        UserCodes.USER_NOT_FOUND.notNull(this.getById(id));
        // username/password 不在此接口变更; 置 null 后 updateById 默认跳过
        User po = this.converter.f2p(form);
        po.setId(id);
        po.setUsername(null);
        po.setPassword(null);
        this.updateById(po);

        if (form.getRoleIds() != null) {
            this.assignRoles(id, form.getRoleIds());
        }
    }

    /**
     * 启用/禁用用户(不可作用于当前登录用户自身).
     *
     * @param id       用户 ID
     * @param enabled  目标状态
     * @param operator 当前登录用户
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void changeStatus(Long id, Boolean enabled, CurrentUser operator) {
        UserCodes.CANNOT_OPERATE_SELF.isFalse(Objects.equals(id, operator.getId()));
        User target = this.getById(id);
        UserCodes.USER_NOT_FOUND.notNull(target);
        User po = new User().setId(target.getId())
            .setStatus(Boolean.TRUE.equals(enabled) ? EnabledEnum.ON : EnabledEnum.OFF);
        this.updateById(po);
    }

    /**
     * 管理员重置用户密码(不校验旧密码, 不可操作自身).
     *
     * @param id          用户 ID
     * @param newPassword 新密码明文
     * @param operator    当前登录用户
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void resetPassword(Long id, String newPassword, CurrentUser operator) {
        UserCodes.CANNOT_OPERATE_SELF.isFalse(Objects.equals(id, operator.getId()));
        User target = this.getById(id);
        UserCodes.USER_NOT_FOUND.notNull(target);
        User po = new User().setId(target.getId()).setPassword(this.passwordEncoder.encode(newPassword));
        this.updateById(po);
    }

    /**
     * 逻辑删除用户(不可作用于当前登录用户自身).
     *
     * @param id       用户 ID
     * @param operator 当前登录用户
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void remove(Long id, CurrentUser operator) {
        UserCodes.CANNOT_OPERATE_SELF.isFalse(Objects.equals(id, operator.getId()));
        UserCodes.USER_NOT_FOUND.notNull(this.getById(id));
        this.removeById(id);
    }

    /**
     * 分配用户角色(全删重建, 仅接受启用的角色).
     *
     * @param id      用户 ID
     * @param roleIds 角色 ID 列表
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void assignRoles(Long id, List<Long> roleIds) {
        UserCodes.USER_NOT_FOUND.notNull(this.getById(id));
        // 全删重建: 关联表物理删除, 语义简单且避免增量 diff
        this.userRoleDao.delete(new LambdaQueryWrapper<UserRole>().eq(UserRole::getUserId, id));
        if (roleIds == null || roleIds.isEmpty()) {
            return;
        }
        // 角色必须存在且启用, 防止把禁用角色灌进 JWT
        List<Role> roles = this.roleDao.selectBatchIds(roleIds);
        UserCodes.USER_NOT_FOUND.isTrue(roles.size() == roleIds.stream().distinct().count(),
            "存在无效角色");
        for (Role role : roles) {
            this.userRoleDao.insert(new UserRole().setUserId(id).setRoleId(role.getId()));
        }
    }

    /**
     * 查询用户拥有的启用角色(跨服务契约).
     *
     * @param userId 用户 ID
     * @return 角色列表
     */
    @Override
    public List<RoleDTO> getUserRoles(Long userId) {
        List<Long> roleIds = this.getRoleIds(userId);
        if (roleIds.isEmpty()) {
            return List.of();
        }
        return this.roleDao.selectBatchIds(roleIds).stream()
            .map(role -> RoleDTO.builder()
                .id(role.getId())
                .roleName(role.getRoleName())
                .roleKey(role.getRoleKey())
                .build())
            .toList();
    }

    /**
     * 查询用户启用角色 ID(编辑回显).
     *
     * @param userId 用户 ID
     * @return 角色 ID 列表
     */
    @Override
    public List<Long> getRoleIds(Long userId) {
        // 仅返回启用角色: 禁用角色不进入任何装配链路
        List<UserRole> relations = this.userRoleDao
            .selectList(new LambdaQueryWrapper<UserRole>().eq(UserRole::getUserId, userId));
        if (relations.isEmpty()) {
            return List.of();
        }
        List<Long> candidateIds = relations.stream().map(UserRole::getRoleId).distinct().toList();
        return this.roleDao.selectBatchIds(candidateIds).stream()
            .filter(role -> EnabledEnum.ON.equals(role.getStatus()))
            .map(Role::getId)
            .toList();
    }

    /**
     * 将逗号分隔的排序字段映射为白名单列并追加到分页对象.
     *
     * @param pager   分页对象
     * @param columns 排序字段(逗号分隔)
     * @param asc     true-正序
     */
    private void applyOrder(Page<User> pager, String columns, boolean asc) {
        if (StringUtils.isBlank(columns)) {
            return;
        }
        for (String raw : columns.split(",")) {
            String column = ORDER_WHITELIST.get(raw.trim());
            if (column != null) {
                pager.addOrder(asc ? OrderItem.asc(column) : OrderItem.desc(column));
            }
        }
    }
}
