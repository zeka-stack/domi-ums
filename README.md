---
published: 2026.10.25
---

# Domi UMS · 用户中心

Zeka Stack 统一认证体系中的**用户中心**：用户 / 登录账号 / 角色 / 菜单 / 客户端全部主数据的唯一持有方。认证服务（[domi-auth](../domi-auth)）登录时通过本服务的内部接口回调查询，自身不存储任何用户数据——数据主权与认证逻辑分离（对应 fkh 体系中 v5-user 的定位）。

## 模块

| 模块 | 说明 |
| --- | --- |
| `domi-ums-client` | 跨服务契约包：`InternalUserDTO`（含密码哈希，仅服务间链路）/ `RoleDTO` / `ClientDTO` + `UmsClient` 接口 + JDK HttpClient 默认实现，供 domi-auth 依赖；接口化设计，后续可平滑换 RPC |
| `domi-ums-server` | 用户中心服务（端口 **8082**，库 `domi_ums` 七张表） |

## 快速启动

```bash
# 1. MySQL(8.x), 已有容器则跳过
docker exec -i zeka-admin-mysql mysql -uroot -proot < sql/init.sql

# 2. 启动(依赖 domi-auth 的话先起本服务再起认证)
JAVA_HOME=$(/usr/libexec/java_home -v 21) ./mvnw spring-boot:run -pl domi-ums-server
```

首次启动自动初始化：默认管理员 **admin / admin123**、`ADMIN` 角色、`dashboard` 客户端（`UmsDataInitializer`，BCrypt 哈希无法 SQL 预生成）。

## 接口

**管理 REST**（已接入 domi-auth SDK 验签保护，路径与原 zeka-admin 兼容、前端零改动切换数据源）：

| 前缀 | 能力 |
| --- | --- |
| `/api/users` | 分页(用户名/昵称/状态/类型/时间段 + 排序白名单)、CRUD、启停、重置密码、角色分配 |
| `/api/roles` | 角色 CRUD（roleKey 进 JWT 载荷，创建后不可变）、菜单分配；绑定用户的角色禁用/删除被拒 |
| `/api/menus` | 目录/菜单/按钮三级树、CRUD（按钮不能作父级、有子节点不能删） |
| `/api/clients` | 客户端注册（fkh `oauth_client_details` 的显式列演进版）：授权类型 / Token 有效期按客户端粒度可配 |

**内部接口**（`/api/internal/**`，`X-Internal-Token` 共享令牌保护，仅供 domi-auth）：

- `POST /api/internal/users/get-by-unique`（用户名/手机/邮箱 + 类型过滤）
- `GET /api/internal/users/{id}/roles`
- `GET /api/internal/clients/{clientId}`

## 配置要点

```yaml
zeka-stack:
  auth:                      # 认证接入(dom-auth SDK): 验签密钥与 domi-auth 一致, 不配 client-id(信任域内任意有效客户端)
    signing-key: ...
  ums:
    internal-token: ...      # 内部接口共享令牌, 生产必须覆盖
```

## 测试

```bash
./mvnw test -pl domi-ums-server -Dmaven.test.skip=false -DskipTests=false
```

`UmsInternalApiTest` 3/3：初始化数据契约、用户创建+角色分配内部契约、客户端查重/禁用语义。
