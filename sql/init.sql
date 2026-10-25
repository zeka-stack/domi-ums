-- ----------------------------------------------------------------------------
-- Domi UMS 用户中心初始化脚本
-- 数据库: domi_ums (MySQL 8, utf8mb4)
--
-- 设计参照 fkh v5-user 体系(platform_user/platform_account/sys_app_menu)的精简演进:
-- 1. id 自增(BasePO 未指定 IdType, 框架约定 AUTO_INCREMENT).
-- 2. deleted 逻辑删除: 0 未删除, 删除后写入记录 id(与 BaseExtendPO @TableLogic 一致).
-- 3. status 用 BIT(1) 对应 EnabledEnum(Boolean).
-- 4. 初始数据(管理员/默认角色/默认客户端)由应用启动时 UmsDataInitializer 写入
--    (BCrypt 哈希无法在 SQL 中预生成).
-- ----------------------------------------------------------------------------

CREATE DATABASE IF NOT EXISTS domi_ums DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE domi_ums;

-- 用户主表(多 UserType, 密码仅本中心持有)
CREATE TABLE IF NOT EXISTS sys_user
(
    id          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键(自增)',
    username    VARCHAR(64)  NOT NULL COMMENT '用户名(登录名, 创建后不可改)',
    password    VARCHAR(100) NOT NULL COMMENT '密码(BCrypt 哈希, 仅用户中心持有)',
    nickname    VARCHAR(64)  NOT NULL DEFAULT '' COMMENT '昵称(展示名)',
    email       VARCHAR(128) NOT NULL DEFAULT '' COMMENT '邮箱',
    mobile      VARCHAR(32)  NOT NULL DEFAULT '' COMMENT '手机号',
    avatar      VARCHAR(255) NOT NULL DEFAULT '' COMMENT '头像地址',
    user_type   INT          NOT NULL DEFAULT 6 COMMENT '用户类型: 对应 kernel UserType(6-系统管理员/10-租户/1-驾驶员 等)',
    status      BIT(1)       NOT NULL DEFAULT b'1' COMMENT '状态: 1-启用, 0-禁用',
    remark      VARCHAR(255) NOT NULL DEFAULT '' COMMENT '备注',
    create_time DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted     BIGINT       NOT NULL DEFAULT 0 COMMENT '逻辑删除: 0-未删除, 已删除写入记录id',
    PRIMARY KEY (id),
    KEY idx_username (username)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_unicode_ci COMMENT ='用户主表';

-- 登录账号表(一用户多账号: 用户名/手机/邮箱, 参照 fkh platform_account 精简)
CREATE TABLE IF NOT EXISTS sys_account
(
    id           BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    user_id      BIGINT       NOT NULL COMMENT '所属用户',
    account_name VARCHAR(128) NOT NULL COMMENT '登录名(用户名/手机号/邮箱)',
    account_type INT          NOT NULL DEFAULT 1 COMMENT '账号类型: 1-用户名, 2-手机号, 3-邮箱',
    remark       VARCHAR(255) NOT NULL DEFAULT '' COMMENT '备注',
    create_time  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted      BIGINT       NOT NULL DEFAULT 0 COMMENT '逻辑删除',
    PRIMARY KEY (id),
    KEY idx_account_name (account_name)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_unicode_ci COMMENT ='登录账号表';

-- 角色表
CREATE TABLE IF NOT EXISTS sys_role
(
    id          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    role_name   VARCHAR(64)  NOT NULL COMMENT '角色名',
    role_key    VARCHAR(64)  NOT NULL COMMENT '角色标识(JWT roles 中的 roleKey)',
    status      BIT(1)       NOT NULL DEFAULT b'1' COMMENT '状态: 1-启用, 0-禁用',
    remark      VARCHAR(255) NOT NULL DEFAULT '' COMMENT '备注',
    create_time DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted     BIGINT       NOT NULL DEFAULT 0 COMMENT '逻辑删除',
    PRIMARY KEY (id),
    KEY idx_role_key (role_key)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_unicode_ci COMMENT ='角色表';

-- 菜单表(目录/菜单/按钮三级, 参照 fkh MenuType)
CREATE TABLE IF NOT EXISTS sys_menu
(
    id          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    parent_id   BIGINT       NOT NULL DEFAULT 0 COMMENT '父级菜单(0-根)',
    menu_name   VARCHAR(64)  NOT NULL COMMENT '菜单/权限名称',
    menu_type   INT          NOT NULL DEFAULT 1 COMMENT '类型: 0-目录, 1-菜单, 2-按钮',
    path        VARCHAR(255) NOT NULL DEFAULT '' COMMENT '前端路由路径',
    permission  VARCHAR(128) NOT NULL DEFAULT '' COMMENT '权限标识(按钮级, 如 system:user:create)',
    icon        VARCHAR(64)  NOT NULL DEFAULT '' COMMENT '图标',
    sort        INT          NOT NULL DEFAULT 0 COMMENT '排序(小者在前)',
    status      BIT(1)       NOT NULL DEFAULT b'1' COMMENT '状态: 1-启用, 0-禁用',
    remark      VARCHAR(255) NOT NULL DEFAULT '' COMMENT '备注',
    create_time DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted     BIGINT       NOT NULL DEFAULT 0 COMMENT '逻辑删除',
    PRIMARY KEY (id),
    KEY idx_parent_id (parent_id)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_unicode_ci COMMENT ='菜单表';

-- 用户-角色关联
CREATE TABLE IF NOT EXISTS sys_user_role
(
    id          BIGINT   NOT NULL AUTO_INCREMENT COMMENT '主键',
    user_id     BIGINT   NOT NULL COMMENT '用户',
    role_id     BIGINT   NOT NULL COMMENT '角色',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted     BIGINT   NOT NULL DEFAULT 0 COMMENT '逻辑删除',
    PRIMARY KEY (id),
    KEY idx_user_id (user_id),
    KEY idx_role_id (role_id)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_unicode_ci COMMENT ='用户角色关联表';

-- 角色-菜单关联
CREATE TABLE IF NOT EXISTS sys_role_menu
(
    id          BIGINT   NOT NULL AUTO_INCREMENT COMMENT '主键',
    role_id     BIGINT   NOT NULL COMMENT '角色',
    menu_id     BIGINT   NOT NULL COMMENT '菜单',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted     BIGINT   NOT NULL DEFAULT 0 COMMENT '逻辑删除',
    PRIMARY KEY (id),
    KEY idx_role_id (role_id),
    KEY idx_menu_id (menu_id)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_unicode_ci COMMENT ='角色菜单关联表';

-- 客户端注册表(OAuth2 语义演进版, 参照 fkh oauth_client_details: additionalInformation 拆为显式列)
CREATE TABLE IF NOT EXISTS sys_client
(
    id                        BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    client_id                 VARCHAR(64)  NOT NULL COMMENT '客户端标识(各业务应用唯一)',
    client_name               VARCHAR(128) NOT NULL DEFAULT '' COMMENT '客户端名称',
    client_secret             VARCHAR(100) NOT NULL DEFAULT '' COMMENT '客户端密钥(BCrypt; 一期 trusted-client 模式不强制校验)',
    client_type               VARCHAR(32)  NOT NULL DEFAULT 'SYSTEM' COMMENT '客户端类型: 对应 kernel ClientType',
    grant_types               VARCHAR(128) NOT NULL DEFAULT 'password,refresh_token' COMMENT '授权类型(逗号分隔)',
    access_token_validity     INT          NOT NULL DEFAULT 7200 COMMENT 'access token 有效期(秒)',
    refresh_token_validity    INT          NOT NULL DEFAULT 10800 COMMENT 'refresh token 有效期(秒)',
    status                    BIT(1)       NOT NULL DEFAULT b'1' COMMENT '状态: 1-启用, 0-禁用',
    remark                    VARCHAR(255) NOT NULL DEFAULT '' COMMENT '备注',
    create_time               DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time               DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted                   BIGINT       NOT NULL DEFAULT 0 COMMENT '逻辑删除',
    PRIMARY KEY (id),
    UNIQUE KEY uk_client_id (client_id)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_unicode_ci COMMENT ='客户端注册表';
