# auth 接口契约

状态：有效（产出物，唯一对接标准）
用途：前后端对接依据。改接口前读；与其他文档冲突时以本文为准。
更新时间：2026-12-07

## 1 身份与调用方式

| 项 | 内容 |
| --- | --- |
| 模块目录 | `server8081-auth` |
| 服务身份 | `auth-server` |
| 端口 | 8081 |
| 直连调试地址 | `http://localhost:8081` |
| 令牌头 | `Authorization: Bearer <accessToken>`；常量定义在 `contract` 模块。`/auth/refresh` 可选携带，用于 refresh 过期时的自动续期 |
| 内部接口 | `/auth/internal/**` 需请求头 `X-Internal-Token`，值取 `FISH_INTERNAL_TOKEN`，未配置时默认 `fish-internal-dev` |
| 网关 | 暂无，客户端直连 |

## 2 接口列表

| 接口 | 方法 | 状态 | 说明 |
| --- | --- | --- | --- |
| `/auth/health` | GET | 已实现 | 数据库与 Redis 组件状态；全 UP 返回 200，任一 DOWN 返回 503 |
| `/auth/get-sms-code` | POST | 已实现 | 入参手机号，先校验号码已在短信沙盒登记，再生成验证码并调 sms-server 发送；60 秒内重复调用返回 `RATE_LIMITED` |
| `/auth/register` | POST | 已实现 | 手机号 + 验证码 + 密码注册，成功即自动登录，返回 201 与登录出参 |
| `/auth/login/password` | POST | 已实现 | 手机号 + 密码登录，签发短期令牌与 refresh |
| `/auth/login/sms` | POST | 已实现 | 手机号 + 验证码登录，签发短期令牌与 refresh |
| `/auth/refresh` | POST | 已实现 | 读 refresh cookie（可选带 Authorization），轮换 refresh 并签发新短期令牌；旧 refresh 60 秒宽限；会话绝对上限 30 天 |
| `/auth/logout` | POST | 已实现 | 结束会话并吊销请求携带的短期令牌，清 cookie；幂等 |
| `/auth/password/reset` | POST | 已实现 | 手机号 + 短信验证码重置密码；`pwd_version + 1` 使旧 refresh 失效 |
| `/auth/internal/audit/waybill-cancel` | POST | 已实现（占位） | 运单取消审核，当前固定返回 `approved=true`，不校验入参 |
| `/auth/internal/audit/staff-apply` | POST | 已实现（占位） | 员工入职审核，当前固定返回 `approved=true`，不校验入参 |
| `/auth/internal/verify` | POST | 已实现 | 内部接口：校验短期令牌，返回 `sessionId`、`accountId`、`roles`、`phone`、`realName`、`nickname`；供其他服务调用 |
| `/auth/internal/accounts/by-phone` | GET | 已实现 | 内部接口：按手机号查账号，返回 `accountId`、`phone`、`status`、`realName` |
| `/auth/internal/accounts` | POST | 已实现 | 内部接口：建账号（演示初始化），不校验验证码，幂等 |
| `/auth/internal/accounts` | GET | 已实现 | 内部接口：账号分页总览，按注册时间倒序；供工作台账号管理只读展示 |
| `/auth/internal/roles/grant` | POST | 已实现 | 内部接口：授予角色，幂等；入职流程同步调用 |
| `/auth/verify` | POST | 已实现 | 对外接口：校验短期令牌，返回 `sessionId`、`accountId`、`roles`；供 App 使用 |
| `/auth/profile` | GET | 已实现 | 当前账号资料，`phone` 脱敏并返回本人 `fullPhone`；账号由 access token 换取 |
| `/auth/profile` | PUT | 已实现 | 全量更新当前账号资料；空字段表示清空 |
| `/auth/profile/avatar` | POST | 已实现 | 上传头像（multipart，字段 `file`），返回更新后的资料 |
| `/auth/avatar/{文件名}` | GET | 已实现 | 头像静态资源，公开访问 |

`/auth/internal/verify` 与 `/auth/verify` 入参相同，令牌放在 `Authorization: Bearer <accessToken>`，与 `/auth/logout` 一致；
两者分开是为了让内部响应与对外响应各自演进。令牌无效或已登出返回 401 `TOKEN_EXPIRED`。该校验只读 Redis 与角色表，
不再复核账号状态与密码版本，冻结/改密的收敛点在 `/auth/refresh`。

内部校验额外返回完整 `phone`、`realName`、`nickname`，供物流绑定寄件人身份与按收件手机号放行；对外 `/auth/verify` 仍只返回
`sessionId`、`accountId`、`roles`，不暴露完整手机号。

规划中接口在实现前不得被前端按已完成对接。

### 2.1 重置密码

`POST /auth/password/reset`

```json
{"phone":"13606666666","code":"123456","newPassword":"abc123"}
```

| 字段 | 必填 | 说明 |
| --- | --- | --- |
| `phone` | 是 | 11 位手机号 |
| `code` | 是 | 6 位短信验证码，校验成功即核销 |
| `newPassword` | 是 | 非空，最多 64 位 |

成功返回 200 空体。验证码错误或过期返回 401 `SMS_WRONG` / `SMS_EXPIRED`；账号不存在返回 401 `NO_ACCOUNT`；冻结或注销返回 403 `FROZEN` / `CLOSED`。更新密码时 `pwd_version + 1`，旧 refresh 在续期时失效，当前 access 到期后失效。

### 2.2 令牌续期

| 令牌 | 有效期 | 说明 |
| --- | --- | --- |
| access | 24h | 存 Redis，业务请求放 `Authorization: Bearer <accessToken>` |
| refresh | 7d（滑动，绝对上限 30d） | 登录/注册下发 Cookie `refresh_token`，`Path=/auth`、`HttpOnly`；服务端只存哈希；轮换后旧值保留 60 秒宽限 |

`POST /auth/refresh`：

- 请求：`Cookie: refresh_token=<token>`，可选 `Authorization: Bearer <accessToken>`。
- refresh 未过期：轮换 refresh，签发新 access，并通过 `Set-Cookie` 返回新 refresh。
- refresh 已过期但 access 仍有效且属于同一会话：把 `auth_session.expire_at` 顺延 7 天（受 30 天绝对上限约束），轮换 refresh 并返回新 access 与 `Set-Cookie`。
- 轮换宽限：旧 refresh 的 SHA-256 映射写入 `auth:rt:grace:{sha256}`，TTL 60 秒，仅用于并发续期与 Cookie 回写延迟；从宽限映射命中的旧令牌不会再次延长宽限。
- access 无效、会话非活跃、账号冻结/注销、密码版本不一致：按现有错误码返回 401/403。
- 会话过期定时任务在 refresh 过期后保留一个 access 有效期（24h）的宽限期才落 `4 过期`，保证自动续期窗口存在。
- 响应仍统一带 `Cache-Control: no-store`。

### 2.3 账号资料

`GET /auth/profile`，需 `Authorization: Bearer <accessToken>`；不接受客户端传 `accountId`。

成功返回 200：

```json
{
  "accountId": "e80dcf76-1f68-4731-8c13-78b0c0d1dbdf",
  "phone": "158****0028",
  "fullPhone": "15800000028",
  "realName": "杨浚铠",
  "nickname": null,
  "avatarUrl": null,
  "gender": 1,
  "birthday": "1999-01-01",
  "email": null
}
```

| 字段 | 说明 |
| --- | --- |
| `phone` | 已脱敏，只读；用于展示 |
| `fullPhone` | 完整手机号，仅返回给账号本人；用于寄件地址绑定，不用于展示 |
| `realName` | `auth_user_profile.real_name`，权威姓名；申请员工前必须补齐 |
| `nickname` | App 展示用昵称，可为空 |
| `avatarUrl` | 头像相对地址 `/auth/avatar/{文件名}`；未上传时为 `null`，App 用认证服务主机补齐 |
| `gender` | 1男 2女；`null` 未填写 |
| `birthday` | `yyyy-MM-dd`；`null` 未填写 |
| `email` | 邮箱，只记录不验证 |

资料行缺失时按空字段返回，不返回 404。令牌无效或未携带返回 401 `TOKEN_EXPIRED`；账号不存在返回 404 `ACCOUNT_NOT_FOUND`。

`PUT /auth/profile`，请求体：

```json
{
  "realName": "杨浚铠",
  "nickname": "小鱼",
  "gender": 1,
  "birthday": "1999-01-01",
  "email": "fish@example.com"
}
```

| 字段 | 必填 | 说明 |
| --- | --- | --- |
| `realName` | 否 | ≤32；空表示清空 |
| `nickname` | 否 | ≤32；空表示清空 |
| `gender` | 否 | 1男 2女；`null`/缺省表示未填写 |
| `birthday` | 否 | `yyyy-MM-dd`；`null`/缺省表示清空；不得晚于今天 |
| `email` | 否 | ≤64，格式校验；空表示清空 |

全量覆盖：缺省或空串按清空处理。手机号与头像不在入参。成功返回 200 与更新后的资料（结构同 GET）；参数不合法返回 400 `INVALID_PARAM`；未带令牌或失效返回 401 `TOKEN_EXPIRED`。

真实姓名变化时在同一事务写 `auth_outbox(event_type=1)`，由定时任务投递到物流；清空姓名不发事件。

### 2.4 头像上传

`POST /auth/profile/avatar`，`multipart/form-data`，字段名 `file`，需 `Authorization: Bearer <accessToken>`。

- 单文件不超过 `auth.avatar.max-bytes`（默认 2MB）。
- 按文件头识别 JPG / PNG / WebP，其他格式返回 400 `INVALID_PARAM`，不信任客户端 Content-Type。
- 文件落到 `auth.avatar.dir`，文件名由服务端生成；`avatar_url` 存相对地址 `/auth/avatar/{文件名}`。
- 成功返回 200 与更新后的资料（结构同 GET）；重复上传会删除本服务上一次生成的文件。
- `GET /auth/avatar/{文件名}` 为公开静态资源，缺失返回 404。

### 2.5 账号总览（内部）

`GET /auth/internal/accounts?page=1&size=20`，需请求头 `X-Internal-Token`。只读，供工作台账号管理页展示系统内注册账号总数与明细。

| 参数 | 必填 | 说明 |
| --- | --- | --- |
| `page` | 否 | 从 1 开始，默认 1 |
| `size` | 否 | 默认 20，范围 1–100 |

```json
{"items":[{"accountId":"...","phone":"13800000000","status":1,
  "realName":"张三","roles":["收寄用户","物流员工"],
  "createdAt":"2026-12-07T10:15:14"}],
 "total":128,"page":1,"size":20}
```

- `items` 按 `auth_account.created_at` 倒序。
- `status`：1 正常 / 2 冻结 / 3 注销。
- `realName` 取自 `auth_user_profile.real_name`，资料缺失时为 `null`。
- `roles` 取自 `auth_role.role_name`，多角色按角色码升序；无角色返回空数组。
- 分页参数不合法返回 400 `INVALID_PARAM`。
- 该接口不返回密码、资料明细（昵称/头像/性别等）与登录日志，也不修改任何状态。

## 3 响应约定

成功：直接返回 DTO，HTTP 200。

```json
{"database": true, "redis": true}
```

失败：`Content-Type: application/problem+json`，HTTP 状态由错误码决定。

```json
{
  "title": "手机号或密码错误",
  "status": 401,
  "detail": "手机号或密码错误",
  "code": "PWD_WRONG",
  "timestamp": "2026-11-02T10:12:33+08:00"
}
```

字段说明：`code` 是前端判断依据；`detail` 给人看；`timestamp` 为服务端时间。

令牌响应（密码登录、验证码登录、注册自动登录、刷新）统一带 `Cache-Control: no-store`，禁止中间层缓存。

## 4 错误码

以 `me.feseis.fish.auth.exp.ErrorCode` 为准，不在文档内复制枚举，避免两处不一致。当前已定义：

`PWD_WRONG`、`SMS_WRONG`、`SMS_EXPIRED`、`NO_ACCOUNT`、`FROZEN`、`CLOSED`、`PHONE_EXISTS`、`TOKEN_EXPIRED`、`INVALID_PARAM`、`RATE_LIMITED`、`SMS_SEND_FAILED`、`NOT_FOUND`、`INTERNAL`。
