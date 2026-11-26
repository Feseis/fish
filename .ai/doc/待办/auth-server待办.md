# auth-server 待办

状态：有效（产出物，唯一待办入口之一）
用途：认证服务未完成事项；接任务前读，完成即删。
更新时间：2026-11-26

编号：`S-` 安全、`F-` 功能、`E-` 工程、`L-` 长期。

## A 收尾必做

- [ ] `E-01` 端到端验收清单：17 个接口正常路径（以契约 §2 为准）+ 6 个错误码路径
      （`PWD_WRONG`、`SMS_WRONG`、`SMS_EXPIRED`、`NO_ACCOUNT`、`PHONE_EXISTS`、`RATE_LIMITED`）。
      当前 `src/test` 为空，只能手工验证。

## B 功能缺口

- [ ] `F-11` 头像上传：`auth_user_profile.avatar_url` 列已存在且只存 URL；
      存储位置、大小限制、格式校验未定。

- [ ] `F-12` 姓名变更同步：编辑 `real_name` 后写 `auth_outbox`（`event_type=1`），
      由 logistics 消费更新 `logistics_staff.staff_name` 与 `staff_training.trainee_name`；
      当前 `auth_outbox` 无生产者与消费者。

## C 工程与长期

- [ ] `E-05` 自动化测试脚手架：引入测试依赖并补关键路径用例。
      涉及依赖下载，执行前需用户授权。

- [ ] `L-01` 请求链路 ID 与 Actuator 指标：目前排障只能靠 `/auth/health` 与库表日志。

## 已移入搁置

鉴权与账号安全项已整体搁置，见 `搁置/搁置清单.md` `G-06`：
`F-09`、`S-01`、`S-02`、`E-04`、`F-03`、`F-04`、`F-05`、`F-01`、`F-07`、`F-10`。
