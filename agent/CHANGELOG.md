# agent-kit 更新日志

给已经接入模型的仓库快速判断：自己装的是哪一版、新版改了什么、升级要做什么。
真源在源仓库 `skill/CHANGELOG.md`；打包后同时位于产物根 `CHANGELOG.md` 与目标仓库 `agent/CHANGELOG.md`。

## 如何确认当前版本

1. 看 `<repo>/agent/CHANGELOG.md`（或 skill 产物的 `CHANGELOG.md`）最上面一条的日期；
2. 跑 `python agent/hook/selftest.py`，看用例数（当前 61/61）；
3. 产物源可用 `assets/SNAPSHOT.txt` 的逐文件哈希前 12 位核对；目标仓库用 `scripts/verify.py --target <repo>` 与 selftest 确认安装完整。

## 条目格式

每条按顺序写：日期、改了什么、升级既有项目要做什么、验证命令。只记录真实发生过的改动，不补造历史。

---

## 2026-12-17（产物去本机路径：SNAPSHOT 确定性化与个人信息扫描）

改了什么：
- `tools/package.py`：`write_snapshot` 不再把 `source`（本机绝对路径）与 `built`（本机时间）写入 `assets/SNAPSHOT.txt`，产物清单只保留文件数与逐文件哈希（相同源重打包结果一致）；源目录与时间改为打印在打包终端。
- `tools/ci.py`：新增「产物个人信息扫描」：SNAPSHOT 头部禁止盘符绝对路径与类 Unix 用户主目录；全部文本产物禁止 Windows 与类 Unix 的用户主目录路径，发现即校验失败。
- `skill/references/05-Trae权限兜底.md`：`resourceAuthorization.filesystem.readWrite` 示例里的真实本机路径改为 `<本机项目路径>`、`<用户目录>` 占位符，并注明替换方式。
- 文档：`README.md`、`skill/SKILL.md`、`skill/CHANGELOG.md` 关于 SNAPSHOT 含打包时间/源目录/built 的描述同步改为只含文件数与哈希。

升级既有项目：
1. 无需改目标仓库规则与资产；如需一致，同步 `agent/CHANGELOG.md`（或 `python scripts/install.py --target <repo> --only docs --force` 仅更新文档镜像不涉及规则）；
2. skill 产物源重新打包：`python tools/package.py --to ../agent-kit-skill`。

验证：
- `python tools/ci.py` 全过（含新增的个人信息扫描）；
- 产物内搜索本机用户名与用户目录路径应无命中。

---

## 2026-12-17（命令效果模型重构、文档 LF 与知识库双向校验）

改了什么：
- `agent/hook/cmd_policy.py`：能力模型新增 `state`；治理脚本（`ai_doc.py`、`mode.py`、`proc_guard.py`、`doctor.py`、`selftest.py`、`scripts/verify.py`、`scripts/check_knowledge.py`）改为按“子命令 + 参数实例”声明效果：解释器脚本路径只对白名单脚本作只读输入豁免，未知脚本与 `-c/-m` 维持全量 fail-closed；`ai_doc.py` 声明固定写面（`agent/docs/docs.db`、`docs.dump.sql`、`backup/`）与参数实例写面（`dump --out`、`export --out`），`--from-file/--in/--dir` 只作读输入，`check --verify` 归 `exec`；白名单脚本放行 `-h/--help`；只读动词写出口（`sort -o/--output`、`uniq <in> <out>`、`xxd in outfile`、`git --output`）按 `write` 处理；`sort` 入只读表；支持同命令 `VAR=字面量` 与 PowerShell `$var = 字面量` 常量传播；写/删目标含动态展开、通配或命令替换时标记 `unresolved_writes`；`sed` 的 `-f`/`w`/`W`/`e` 保守归 unknown。
- `agent/hook/_common.py`：受保护路径比较升级为 realpath + normcase（覆盖 `..`、反斜杠、盘符、大小写、8.3 短名、符号链接/junction）；`classify_tool` 支持动作语义，`Schedule` 仅放行 `action=get/list`，其余按写工具，动作缺失按未知处理。
- `agent/hook/gate.py`：新增 `R-STATE-WRITE`（所有模式拒 `mode.py set/reset`、`proc_guard check/record/clear`）与 `R-UNRESOLVED-TARGET`（`write` 段动态目标 fail-closed）；受保护判定只看声明或解析出的真实写/删目标，脚本路径不再误伤；plan 下控制流提示改为“不支持控制流，请拆成单条只读命令”；`ai_doc` 非 `--read-only` 只读子命令在 build 放行、plan 拒绝并保留 `--read-only` 提示。
- `agent/hook/fs_guard.py`：删除目标先判通配再展开变量，动态目标 fail-closed。
- `agent/docs/ai_doc.py`：新增 `write_text_lf` 统一 LF 写出，`dump_db`/`cmd_export` 使用（Windows 不再产生 CRLF）；`edit` 新增 `--after/--before` 指定新 section 插入位置（两段式重排避免主键冲突）；修复 `get/search/list/graph/new/edit/set/link/dump/import-md` 未关闭 SQLite 连接导致的 Windows 文件占用。
- `agent/docs/selftest_docs.py`：8 → 10 组，新增 LF 写出断言与 `edit --after/--before` 排序/锚点校验。
- `skill/scripts/check_knowledge.py`：新增反向校验（未被索引引用的主题文件/条目告警）、条目头 `验证依据：<路径>` 路径存在校验（失败退出码 1）、`验证日期：YYYY-MM-DD` 超期告警（默认 180 天，`--stale-days` 可调）。
- `agent/hook/selftest.py`：55 → 61 组，新增治理脚本只读动作/状态写、`ai_doc` 写面与 `--out` 越界/动态目标、只读动词写出口与常量传播、控制流提示与赋值/只读管道、`Schedule` action、受保护路径解析。
- 文档与模板：`AGENTS.md`、`AGENTS.md.template`、`example-AGENTS.md` 补 `selftest_docs`/`check_knowledge` 命令入口、禁改框架条款、场景入口“无匹配跳过”、长时进程收尾、`agent/docs` 结构变更先问；`agent/knowledge/README.md` 与 `_template/00-使用说明.md` 回流候选编号/收尾沉淀约定并补条目元数据说明；同步 `agent/hook/README.md`、`docs/使用说明书.md`、`skill/references/01-03-04`、`skill/SKILL.md`、`README.md`；源仓库 `docs.dump.sql` 与 `export/*.md` 已重生成为 LF。

升级既有项目：
1. 规则层：`python scripts/install.py --target <repo> --only hook --force --host none`（或手工同步 `agent/hook/{cmd_policy,_common,gate,fs_guard,selftest}.py`、`agent/hook/README.md` 与 `agent/CHANGELOG.md`）；先比对本地差异；新规则名 `R-STATE-WRITE`、`R-UNRESOLVED-TARGET` 需同步到团队排障说明；
2. 文档层：`--only docs --force` 同步 `agent/docs/{ai_doc.py,selftest_docs.py}`，然后跑一次 `ai_doc.py dump` 与 `ai_doc.py export`（CRLF→LF，提交 diff 会变大）；
3. 知识库：比对后同步 `agent/knowledge/README.md` 与 `_template/00-使用说明.md`（不要覆盖本地已有库条目）；条目按需补 `验证依据`/`验证日期`；
4. `AGENTS.md` 按模板补命令入口、禁改框架条款、场景入口说明、长时进程收尾与 `agent/docs` 结构先问；知识库章节补“先列候选编号/收尾沉淀/回写模板”；
5. 验证：`python agent/hook/selftest.py` 应为 61/61；`python agent/docs/selftest_docs.py` 应为 10/10；`python agent/docs/ai_doc.py check --verify`；`python scripts/check_knowledge.py --target .`（可带告警）；`python agent/hook/doctor.py`。

---

## 2026-12-17（末词 do 英文代词误判修复）

改了什么：
- `agent/hook/mode.py`：英文问句拦截不再把代词当作最后一个英文词，改为前缀出现疑问词/助动词才判 plan；修复 `swarm it。do`、`swarm it do`、`swarm it /do` 被误判 plan（`What should I do`、`How do I do` 仍为 plan）。
- `agent/hook/selftest.py`：第 35 个用例补 `swarm it。do` / `swarm it do` / `swarm it /do` 为 build、`How do I do` 为 plan（用例总数仍为 55）。

升级既有项目：
1. 同步 `agent/hook/mode.py` 与 `agent/CHANGELOG.md`（或 `python scripts/install.py --target <repo> --only hook --force`）；
2. 验证：`python agent/hook/selftest.py` 应为 55/55；`python agent/hook/mode.py classify "swarm it。do"` 应输出 `build`。

---

## 2026-12-17（ai_doc list 默认只列待办）

改了什么：
- `agent/docs/ai_doc.py`：`list --kind todo` 在未显式指定 `--status` 时默认只列状态为「待办」的条目，并在末尾汇总 `待办 N 条；搁置 M 条（仅计数，不列明细）`（已废弃/已删除不显示不计入）；显式 `--status` 仍可查其他状态且不输出汇总，`--kind` 其他类型与 `search` 行为不变；`--status` 帮助补默认说明。
- 文档：`docs/使用说明书.md` §5 补 `list --kind todo` 示例与默认/汇总说明；`AGENTS.md` 文档回归用例数 7 → 8。
- 回归：`selftest_docs.py` 新增第 8 个用例（默认只列待办、汇总搁置数量并排除已废弃/已删除、显式 `--status` 生效）。

升级既有项目：
1. 同步 `agent/docs/ai_doc.py`（或整体按 `scripts/install.py --only docs --force` 更新文档组件）与 `agent/CHANGELOG.md`；
2. 目标仓库 `AGENTS.md` 若写了文档回归用例数，同步为 8/8；
3. 验证：`python agent/docs/selftest_docs.py` 应为 8/8；`python agent/docs/ai_doc.py list --kind todo` 只列待办并汇总搁置数量；`python agent/docs/ai_doc.py check --verify`。

---

## 2026-12-17（命令判定重构收尾）

改了什么：
- `cmd_policy.py`：只读动词补 `diff/cmp/comm/uniq/cut/tr/nl/tac/rev/od/xxd/strings/sha256sum/md5sum/shasum`，修 plan 下 `diff` 读受保护路径被 `R-PLAN-PROTECTED` 误拒。
- `_common.py`：新增 `redact_cmd()`，`audit.jsonl` 的 `cmd` 摘要写入前脱敏（`token/password/secret/api-key` 等 `--x=v`/`--x v`、URL 查询参数、`Authorization`/`Bearer` 值 → `***`），再截断 200。
- `doctor.py`：进程段存在无法确认存活的登记时，提示用 `proc_guard.py check --read-only` 核对。
- `install.py`：新增 `--only hook[,docs,knowledge]`——只复制指定组件，跳过 hooks.json/.gitignore/AGENTS.md 与自检，避免升级时 `--force` 覆盖本地 `agent/knowledge` 与改 `.gitignore`；非法组件名报错退出码 2。
- 自测 53 → 55 组：新增只读动词与解析边界（引号内重定向、`2>nul`、heredoc fail-closed、环境变量赋值、PowerShell `-Command`、行内拼接）、audit 命令摘要脱敏。
- `install.py`：`copy_agent` 跳过 `__pycache__` 目录与 `*.pyc`，避免把产物目录里的运行缓存复制进目标仓库（全量与 `--only` 模式都生效）。
- 文档同步：`agent/hook/README.md`、`references/04`、`SKILL.md`、`使用说明书.md`（`--only` 用法与升级建议）。

升级既有项目：
1. 只更新规则层：`python scripts/install.py --target <repo> --only hook --force --host none`（不会动 hooks.json/.gitignore/AGENTS.md 与知识库）；或手工同步 `agent/hook/{cmd_policy,_common,doctor,selftest}.py`、`hook/README.md` 与 `agent/CHANGELOG.md`；
2. `AGENTS.md`、`.trae/hooks.json` 无需改动；
3. 验证：`python agent/hook/selftest.py` 应为 55/55；`python agent/hook/doctor.py`；`python agent/docs/ai_doc.py check --verify`。

---

## 2026-12-17（命令判定重构）

改了什么：
- 新增 `agent/hook/cmd_policy.py`：将 shell 命令按引号感知分段、剥离重定向与空设备、识别动词与子命令，输出每段能力（read / write / delete / exec / eval / unknown）；只读判定改为“动词 + 子命令 + 参数约束”，诊断脚本（`doctor`/`selftest`/`proc_guard check --read-only`/`ai_doc --read-only`/`scripts/verify.py`/`scripts/check_knowledge.py`）统一入表。
- `gate.py` 重写判定流程：受保护路径不再对整条命令做子串匹配，只读段永远放行，write/delete 只看真实写入/删除/移动目标，exec/eval/unknown 看路径参数（build 下 exec/eval 另有行内路径字样兜底）；修复 `.git`/`agent/hook` 字样误伤只读命令、`verify.py; doctor.py` 复合只读被 `R-PROTECTED` 误拒。所有拒绝 hint 统一附“被拒即停，不换写法/工具/语言重试”。
- `fs_guard.py` 按分段解析删除命令：只取删除动词所在分段的显式目标，剥离 `2>/dev/null` 与后续 `; ls dir`（修复复合命令被误判 `R-FS-DIR`）；允许一次点名多个具体文件；目录/通配/递归/受保护仍拒（规则名不变）。
- `_common.py`：受保护路径改为按解析后的绝对路径比较（`path_hit_protected` / `protected_guards`），`hits_protected` 只看事件路径字段；`audit.jsonl` 增加 `cmd`（命令摘要 ≤200 字符）。
- 删除红线措辞、模板/示例（“显式点名具体文件，可多个”）、收尾沉淀规则（遗留事项必须 `ai_doc new --kind todo`，不能只写回复）同步。
- 自测 48 → 53 组：新增受保护路径精确判定、任意执行设计拒绝、删除分段与多文件、audit 命令摘要、cd 目录跟踪/find -delete/行内拼接；调整复合命令与删除用例以匹配新语义。
- 规则名保持不变；plan/build 语义变化：plan 下 `python -c`/自定义脚本仍拒（提示属设计限制、需 `do` 进入 build）；build 下复合命令只有真实写受保护路径才拒。

升级既有项目：
1. 同步 `agent/hook/` 全部文件（尤其新增 `cmd_policy.py`、重写后的 `gate.py`/`fs_guard.py`/`_common.py`/`selftest.py`/`net_guard.py`/`README.md`）与 `agent/CHANGELOG.md`；先比对本地差异再覆盖；
2. 目标 `AGENTS.md`：删除红线措辞可改为“显式点名具体文件（可多个，禁目录/通配/递归）”，收尾规则补“未完成事项必须用 `ai_doc new --kind todo` 记录”；
3. 验证：`python agent/hook/selftest.py` 应为 53/53；`python agent/hook/doctor.py`；`python agent/docs/ai_doc.py check --verify`；`python scripts/check_knowledge.py --target .`。

---

## 2026-12-17

改了什么：
- 模板与示例：`AGENTS.md.template`、`example-AGENTS.md` 的「验证」补「任务收尾前知识沉淀判断」（触发信号、四类去向、无命中回复「无需沉淀」）与收尾回执行 `沉淀：…`；「知识库」补「先列 3–8 条候选编号再读条目」与「仅跨项目可复用原则才回写模板/references」。
- `references/03-文档资产.md` 增加「任务收尾与知识沉淀」：四类去向、审查结果不入库边界、`agent/docs` vs `agent/knowledge`、上下游回写边界、同步 `00-索引.md`、长任务/换会话/`new_context` 前沉淀、验证命令，并注明是流程约束而非 hook 可强制。
- `使用说明书.md`（§3.3 要点、新增 §4.6、§3.5 验收命令）、`SKILL.md`（§2 第 6 条动作规则、参考区）同步。
- `verify.py` 增加「AGENTS.md 含收尾/知识沉淀规则（建议）」提示项（只给建议、不判失败；校验项计数 17 → 18）。
- 新增 `scripts/check_knowledge.py`：强校验各正式库 `00-索引.md` 引用的 `*.md` 文件、`§N` 章节号、数字条目编号是否存在。
- 未改 `agent/hook/*`，未新增 hook 规则名。

升级既有项目：
1. 同步 `assets/agent/CHANGELOG.md` 到目标仓库 `agent/CHANGELOG.md`（脚本与 references 由 skill 产物提供，无需进目标仓库 `agent/`）；
2. 在目标仓库 `AGENTS.md`「验证」补收尾沉淀判断与回执两行（可参照模板；新增前先删/合并旧条目，保持 ≤100 行）；「知识库」把「按场景摘 3–8 条」改为「先列 3–8 条候选编号再读条目」；
3. 跑 `python scripts/check_knowledge.py --target <repo>`（若报失效则修正索引引用）；`python scripts/verify.py --target <repo>` 中若出现「建议补充」按第 2 步补齐；
4. 验证：`python agent/hook/selftest.py` 应仍为 48/48；`python agent/docs/ai_doc.py check --verify`；`python agent/hook/doctor.py`。

---

## 2026-12-16

改了什么：
- 规则层：网络红线对本机回环（`127.0.0.1`、`localhost`、`::1`）的 HTTP 客户端命令放行（仅 build 且非依赖安装；含 `@` 伪装与外网仍拒）；`proc_guard.py check --read-only` 只读检查（不写 `procs.json`）并加入 plan 只读白名单；`R-PLAN-SHELL` 命中 `ai_doc.py` 时提示改用 `--read-only`；`audit.jsonl` 增加 `session`（会话 id 哈希指纹）。
- 模板与文档：`AGENTS.md.template`、`example-AGENTS.md` 补 plan 下 `ai_doc.py --read-only` 用法、`doctor.py --stats` 与「被拒后不得换通道」措辞；`references/04` 补回环、`proc_guard` 只读排障项。
- 自测：46 → 48 组（新增回环放行/伪装拒绝、`proc_guard` 只读检查）。

升级既有项目：
1. 先比对本地 `agent/` 与新版 `assets/agent/` 差异（`使用说明书.md` §7.2），确认不会覆盖本地修复；
2. 覆盖安装：`python scripts/install.py --target <repo> --force`（或手工同步 `agent/` 下 `hook/{net_guard,proc_guard,gate,_common,selftest}.py`、`hook/README.md` 与 `CHANGELOG.md`）；
3. `AGENTS.md` 若仍写 `ai_doc.py search`，在「文档」章节补一句 plan 下用 `--read-only`；`doctor.py --stats` 可选补进命令表；
4. 验证：`python agent/hook/selftest.py` 应为 48/48；`python agent/hook/doctor.py`；`python agent/docs/ai_doc.py check --verify`。

---

## 2026-12-15 基线（此前已上线能力摘要）

按 `evaluation/report.md` 归档：
- 三层结构：hook 规则层 + `agent/docs` 资产层 + `AGENTS.md` 短索引；
- 授权语义：按 `session_id` 分槽，`do`/`/do` 只对当前会话下一轮生效，默认不按时间过期；
- 规则：删除红线、下载/依赖红线、受保护路径全模式只读、宿主工具覆盖矩阵；
- 文档资产：编号/锚点/verify/dump/export 闭环与 `selftest_docs.py` 7/7；
- 知识库骨架 `agent/knowledge/`、Trae `DeleteFile` 审批兜底、配对 pilot 与本地 `tools/ci.py`。
