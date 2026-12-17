# AGENTS.md

## 项目
fish（飞鱼速递）：快递系统毕业设计。Java 21 / Spring Boot 4.1.2 / MyBatis / Flyway / MySQL / Redis，Gradle 多模块（wrapper 8.14.3）；`app` 为 Android 客户端；环境变量从 `a_run_env/<服务>.env` 加载，`file:` 相对当前工作目录，启动 cwd 必须是仓库根。
- 服务端口：auth 8081、logistics 8082、payment 8083、sms 8084；数据库 `fish_auth`、`fish_logistics`、`fish_payment`、`fish_sms`。

## 命令
| 用途 | 命令 | 说明 |
|---|---|---|
| 编译 | `.\gradlew.bat build`（单模块 `:server8082-logistics:compileJava`） | 失败不得声称完成；模块名按需替换 |
| 运行服务 | `.\gradlew.bat :server8081-auth:bootRun` | 其余服务同法；cwd 需仓库根，结束关闭进程 |
| 规则层回归 | `py -3 agent/hook/selftest.py` | 改规则层后必跑（61/61） |
| 接线/审计 | `py -3 agent/hook/doctor.py` / `--stats` | 确认 hook 被宿主调用 / 放行拒绝统计 |
| 文档回归 | `py -3 agent/docs/selftest_docs.py` | 改文档工具或规则后必跑（10/10） |
| 文档校验 | `py -3 agent/docs/ai_doc.py check --verify` | 改文档资产后必跑 |
| 知识库校验 | `py -3 "C:/Users/Lenovo/Documents/Default Project/agent-kit-skill/scripts/check_knowledge.py" --target .` | 改知识库条目/索引后必跑 |

## 模块
| 路径 | 职责 |
|---|---|
| `server8081-auth` | 独立认证服务（8081，`fish_auth`）：账号、登录、会话、角色、用户资料 |
| `server8082-logistics` | 物流业务服务（8082，`fish_logistics`）：寄件、运输、派送、理赔 |
| `server8083-payment` | 支付服务（8083，`fish_payment`）：模拟/支付宝沙箱、结算、到付欠费 |
| `server8084-sms` | 短信服务（8084，`fish_sms`）：发送与模板，依赖 fish-pbox |
| `contract` | 跨端协议常量、枚举与纯数据；禁止 Spring/Android/Jackson/Jakarta 依赖 |
| `auth-api` / `payment-api` / `sms-api` | 服务间 DTO、路径常量与码值枚举；仅 compileOnly jakarta.validation-api |
| `app/` | Android 客户端（applicationId `me.feseis.fish`） |
| `common/` | 目录保留，已移出 `settings.gradle.kts`，不参与构建 |

## 非常规约定
- 成功响应直接返回 DTO；失败用 RFC 9457 `ProblemDetail`（`ErrorCode` 决定状态码），禁止重新引入 `Result` 壳。
- 对外接口不带 `internal`；服务间接口一律 `/xxx/internal/**`，统一校验 `X-Internal-Token`（默认 `fish-internal-dev`）。
- 业务包结构、命名、DB 词表、Redis 键与迁移规则见 `agent/docs` 规范（S-001~S-008）；跨端契约见 S-010~S-052。
- 永远不要修改 agent-kit 模型/框架本身（`agent/hook/*`、`agent/docs/ai_doc.py`、`selftest_docs.py`、`schema.sql`、模板等）；只能使用上游同步版本。发现框架缺陷记 `agent/docs` 待办等上游修复；项目侧只改 `agent/docs` 数据条目与 `agent/knowledge` 内容。

## 场景入口
> 触发条件 → 先读哪份文档或索引；没有匹配就跳过，不硬套。

| 触发 | 先读 |
|---|---|
| 改接口、错误码或跨服务调用 | `agent/docs` 契约条目（S-010~S-052）；先 `ai_doc.py --read-only search 契约` |
| 大幅改动或提交前审查（跨模块、公共 API、核心逻辑、并发/序列化/资源） | `agent/knowledge/effective-java/00-索引.md`（流程见 S-054） |
| 改模块、依赖、构建、配置、数据库迁移或回写与长时进程 | `agent/docs` 规范（S-001~S-008、S-053）与手册（M-001~M-038） |
| 论文写作、排版或进度核对 | `agent/knowledge/毕业论文/00-使用说明.md` 与 `00-索引.md` |
| 查项目事实、决策、待办、操作步骤 | `agent/docs`（`ai_doc.py --read-only search 关键词`） |

## 代码风格
类级 `@RequestMapping` 写完整前缀段，方法级只写相对段；失败抛 `XxxException.of(ErrorCode.XXX)` 由全局处理器转 `ProblemDetail`，不手拼错误响应。
```java
@PostMapping(AuthApiPaths.GRANT_ROLE_INTERNAL)
public RoleGrantRespDTO grant(@Valid @RequestBody RoleGrantReqDTO req) {
    if (accountMapper.findStatus(req.accountId()).isEmpty()) {
        throw AuthException.of(ErrorCode.ACCOUNT_NOT_FOUND);
    }
    int affected = accountMapper.grantRoleIfAbsent(req.accountId(), req.roleId());
    return new RoleGrantRespDTO(req.accountId(), req.roleId(), affected > 0);
}
```

## 验证
- 改代码：跑 `.\gradlew.bat build`（或对应模块编译），失败不得声称完成。
- 无有效自动化测试（`src/test` 仅默认 `ExampleUnitTest`）：验证 = 编译通过 + 可复现手工步骤，写明执行了什么、看到什么；记待办补测试。
- 改文档资产：跑 `py -3 agent/docs/ai_doc.py check --verify`（提交前同步 `dump`/`export`），不通过不得声称完成。
- 长时进程在任务结束或目的达成时关闭，关闭后复核并报告结果（细则见 S-053）。
- 任务收尾前先做知识沉淀判断（新决策/新约定、同一问题再次出现、流程或验证方式变化时必做）：项目事实/决策/规范→`agent/docs`（走 `ai_doc.py`，禁手写编号，改后 dump/export/check）；可复用经验/技法/踩坑→`agent/knowledge/<库>/` 并同步该库 `00-索引.md`；未完成事项→todo（必须用 `ai_doc.py new --kind todo` 记录，不能只写回复）；都没有则明确回复「无需沉淀」。
- 收尾回复末尾给一行回执：`沉淀：agent/docs D-001 / knowledge <库>#条目 / todo T-001 / 无需沉淀`。

## 边界
- ✅ 可做：改 `server*`、`*-api`、`contract`、`app` 源码与 `agent/knowledge` 条目并同步索引。
- ⚠️ 先问：改 `build.gradle.kts`/依赖、数据库表结构或 Flyway 迁移、跨模块公共接口/契约、`agent/docs` 结构、批量重构；删除、发布等不可逆动作先确认再执行。
- 🚫 不做：手改 `build/`、生成物、`.gradle/`、`.idea/`；提交密钥（`a_run_env/*.env`、`key.properties`、`keystore/`）与本地数据库/上传数据。

## 提交
- 不主动 `commit` / `push`；用户明确要求才提交。

## 文档
- 真源为 `agent/docs`，用 `ai_doc.py` 读写：`search 关键词`、`get D-001 --format md`、`new` 分配编号（禁止手写）、`edit` 改正文、`set --status` 改状态；类型与迁移映射见 S-009。
- plan 模式下必须加 `--read-only` 且写在子命令前：`ai_doc.py --read-only search 关键词`（`get/list/graph/check` 同理）；普通模式会建库/写库，只在 build 授权轮可用。
- 定型结论写回 `agent/docs`；提交前跑 `ai_doc.py dump` 与 `ai_doc.py export`。
- `docs.db` 不入库；换环境或删库后先 `ai_doc.py load --in agent/docs/docs.dump.sql` 重建。

## 知识库
- 通用/可复用原则库在 `agent/knowledge/<库名>/`；项目事实、决策、规范在 `agent/docs/`，两者不混放。
- 使用前先读该库的 `00-使用说明.md` 与 `00-索引.md`，先列出 3–8 条候选编号再读条目，不通读全量。
- 与项目规范冲突时项目规范优先；新增或修改条目必须同步更新该库的 `00-索引.md`；只有跨项目可复用原则才回写模板/references。

## 未覆盖情形
- 规则未覆盖、存在歧义或被拒时：先停下提问或给出方案，不得换写法绕过或自行扩大授权。换工具、换语言、包进脚本、改走 HTTP/urllib 重试同类操作都算绕过。
- 宿主未触发 hook 的删除工具（如 Trae 的 `DeleteFile`）不受保护：删除只走 Shell 显式点名具体文件（可多个，禁目录/通配/递归）；`DeferExecuteTool`/MCP/桌面浏览器等延迟工具有副作用前先确认；规则层说明见 `agent/hook/README.md`。
