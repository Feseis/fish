# 支付服务接口契约

用途：物流服务与客户端对接依据。改接口前读；与其他文档冲突时以本文为准。
更新日期：2026-12-09

## 1 服务信息

| 项 | 值 |
| --- | --- |
| 模块目录 | `server8083-payment` |
| 服务身份 | `payment-server` |
| 端口 | 8083 |
| 直连调试地址 | `http://localhost:8083` |
| 鉴权 | `/payment/internal/**` 需请求头 `X-Internal-Token`，值取 `FISH_INTERNAL_TOKEN`（默认 `fish-internal-dev`）；`/payment/arrears` 暂不鉴权 |
| 出站调用 | 支付成功后回写 logistics，基址 `payment.logistics.base-url`，默认 `http://localhost:8082` |

## 2 接口列表

| 接口 | 方法 | 状态 | 说明 |
| --- | --- | --- | --- |
| `/payment/internal/orders` | POST | 已实现 | 内部接口：建支付单，按 `biz_type + biz_id` 幂等；仅物流调用 |
| `/payment/internal/biz-terminated` | POST | 已实现 | 内部接口：业务终止（取消/退回），关待支付单、已支付单建全额退款 |
| `/payment/internal/claim-payout` | POST | 已实现 | 内部接口：理赔赔付单，按理赔单号幂等；模拟渠道即时打款 |
| `/payment/orders/{id}` | GET | 已实现 | 支付单详情 |
| `/payment/orders?bizType=&bizId=` | GET | 已实现 | 按业务查未终结支付单 |
| `/payment/orders/{id}/mock-pay` | POST | 已实现 | 模拟支付成功，仅 `pay_channel=1` |
| `/payment/orders/{id}/sync` | POST | 已实现 | 支付宝主动查单，仅 `pay_channel=2` |
| `/payment/orders/{id}/app-pay` | POST | 已实现 | 返回支付宝 App 支付签名串 `orderStr` |
| `/payment/alipay/notify` | POST | 已实现 | 支付宝异步通知，验签后返回纯文本 `success` |
| `/payment/orders/{id}/close` | POST | 已实现 | 关闭未支付单 |
| `/payment/orders/{id}/switch-channel` | POST | 已实现 | 收银台切换支付渠道，关闭旧单并新建目标渠道单 |
| `/payment/internal/outbox/dispatch` | POST | 已实现 | 内部接口：手动投递 `payment_outbox`，忽略 `next_retry_at`，`limit` 固定 50 |
| `/payment/internal/outbox/{id}/retry` | POST | 已实现 | 内部接口：已放弃事件人工重投 |
| `/payment/arrears?phone=` | GET | 已实现 | 退回运费欠费列表，按寄件手机号查询，内部接口不鉴权 |
| `/payment/arrears/{paymentId}/settle` | POST | 已实现 | 欠费结清：`4→1`，有效期顺延 48 小时 |

`payment_outbox.event_type`：`3支付成功` 投递到 `POST /logistics/internal/waybills/paid`，把运单 `pay_status` 回写为 1；`2退款完成` 投递到 `POST /logistics/internal/waybills/refund-done`；`1到付超时` 投递到 `POST /logistics/internal/waybills/collect-timeout`。`mock-pay` 成功返回前会同步尝试投递一次，失败留待重试。投递器使用数据库租约认领事件，状态更新带 `status` 与 `locked_by` 条件，多实例不会重复改状态。同一业务只允许一条活跃支付单（`status IN (1,2,6)`，数据库唯一键兜底）；重复建单返回已有活跃单，不再新建。退款重试同样使用租约认领，终态失败会落 error 日志并告警。

`PaymentOutboxJob` 每 60 秒自动投递一次，只处理 `next_retry_at` 已到期的事件；间隔由 `payment.schedule.outbox-delay-ms` 控制。

## 3 建单

`POST /payment/internal/orders`

```json
{
  "bizType": 1,
  "bizId": "<waybillId>",
  "amount": 14.00,
  "payChannel": 1,
  "payMethod": 1,
  "payerAccountId": "<authAccountId>",
  "payerPhone": "13606666666"
}
```

| 字段 | 必填 | 说明 |
| --- | --- | --- |
| `bizType` | 是 | 全库统一词表：`1运单 5退回运费` |
| `bizId` | 是 | `bizType=1` 为 `waybill_id`，`bizType=5` 为 `waybill_return_id` |
| `amount` | 是 | > 0，2 位小数 |
| `payChannel` | 是 | `1模拟支付 2支付宝沙箱`；2 需 `ALIPAY_ENABLED=true` 且密钥齐全，否则 422 |
| `payMethod` | 是 | `1寄付`（用户支付窗口 30 分钟，支付单 35 分钟后关闭）`2到付`（48 小时有效） |
| `payerAccountId` | 否 | 空表示匿名付款，返回 `payToken` |
| `payerPhone` | 否 | 付款人手机号快照 |

幂等：同 `biz_type + biz_id` 下已存在 `status IN (1,2,6)` 的单，直接返回已有单，不新建。

成功返回 201：

```json
{"paymentId":"...","paymentNo":"P26111000000001","bizType":1,"bizId":"...",
 "amount":14.00,"payChannel":1,"status":1,"payToken":null,"qrCode":null,"payRemark":null,
 "expireAt":"2026-11-10T16:35:00","paidAt":null,"closedAt":null,
 "createdAt":"2026-11-10T16:00:00","payable":true}
```

`payable`：后端判定的可支付窗口。寄付单创建 30 分钟后为 `false`，此时 `qrCode` 也为 `null`；到付单在有效期内保持 `true`。

`paymentNo` 规则 `P + yyMMdd + 8 位日序号`，由 `biz_seq` 生成，纯字母数字，可直接作渠道 `out_trade_no`。

`payChannel=2` 时建单会同步调 `alipay.trade.precreate`，`qrCode` 返回二维码内容并落 `channel_pay_url`；precreate 失败整笔回滚，返回 502 `CHANNEL_ERROR`。

错误码：`INVALID_PARAM` 400、`PAYMENT_AMOUNT_INVALID` 422、`CHANNEL_NOT_SUPPORTED` 422、`CHANNEL_ERROR` 502。

## 4 模拟支付

`POST /payment/orders/{id}/mock-pay`

条件更新 `WHERE pay_channel=1 AND status IN (1,3,6)`，影响行数为 1 才算成功。成功后写 `paid_at` 与 `paid_biz_key = biz_type:biz_id`。

同业务已有别的成功单时，本单记为重复支付：状态仍置 2，但 `paid_biz_key` 留空、`pay_remark='重复支付，待人工退款'`。

错误码：`PAYMENT_NOT_FOUND` 404、`PAYMENT_STATUS_INVALID` 409、`PAYMENT_EXPIRED` 422（寄付单创建超过 30 分钟，不再受理新支付）、`CHANNEL_NOT_SUPPORTED` 422。

## 5 关闭

`POST /payment/orders/{id}/close`：`status IN (1,3) → 4`，写 `closed_at`、清 `pay_token` 与 `next_remind_at`。否则 409。

过期关闭由 `PaymentExpireJob` 逐单执行：寄付运单支付单关闭时，同一事务写 `payment_outbox(event_type=4 支付超时关闭)`，由 dispatch 投递物流收口；到付与退回运费单只关闭、不发该事件。

### 5.1 切换渠道

`POST /payment/orders/{id}/switch-channel`

```json
{"payChannel":2}
```

- 只允许 `status=1待支付` 且仍在 30 分钟用户支付窗口内的单。
- 旧单是支付宝渠道时先调 `alipay.trade.close`，防止旧二维码继续可用；关闭失败返回 502 `CHANNEL_ERROR`，不切换。
- 关闭旧单后按原 `bizType/bizId/amount/payMethod/付款人` 新建目标渠道支付单；支付宝渠道同步 precreate，返回新单（结构同建单响应）。
- 新旧切换在同一事务；新单创建失败则回滚，旧单保持待支付。
- 错误码：`PAYMENT_NOT_FOUND` 404、`PAYMENT_STATUS_INVALID` 409、`PAYMENT_EXPIRED` 422、`CHANNEL_NOT_SUPPORTED`/`CHANNEL_ERROR` 422/502。

## 6 支付宝沙箱

`POST /payment/orders/{id}/sync`：调 `alipay.trade.query`。`TRADE_SUCCESS` / `TRADE_FINISHED` 入账；`WAIT_BUYER_PAY`、`ACQ.TRADE_NOT_EXIST` 属正常中间态，原样返回当前状态。

寄付单 `precreate` 的 `timeout_express` 固定为 30 分钟；DB `expire_at` 为 35 分钟，用于接收 30 分钟前已发起支付的迟到回调。

### 6.1 App 支付

`POST /payment/orders/{id}/app-pay`，仅 `pay_channel=2`、`status=1`、30 分钟支付窗口内的单。

```json
{"orderStr":"app_id=...&biz_content=...&sign=..."}
```

- 服务端用 `alipay.trade.app.pay` 签名，`product_code=QUICK_MSECURITY_PAY`，私钥不出服务端。
- 客户端把 `orderStr` 交给支付宝 SDK，在沙箱环境拉起沙箱支付宝；支付结果回调后再调 `POST /payment/orders/{id}/sync` 入账。
- 二维码 `precreate` 保留：寄付端作为 SDK 拉起失败兜底，后续到付无账号收款继续复用。
- 错误码：`PAYMENT_NOT_FOUND` 404、`PAYMENT_STATUS_INVALID` 409、`PAYMENT_EXPIRED` 422、`CHANNEL_NOT_SUPPORTED` 422。

`POST /payment/alipay/notify`：公开接口，不要求登录，安全性完全依赖验签。

- 验签失败返回纯文本 `failure`
- 金额与本地不一致返回 `failure`
- 非成功状态返回 `success`（避免支付宝重试）
- 入账成功或重复通知都返回 `success`

入账三种结果：

| 情况 | 处理 |
| --- | --- |
| 正常 | `status=2`、写 `channel_trade_no`、`paid_biz_key=biz_type:biz_id` |
| 重复通知（同一 `channel_trade_no`） | 幂等返回，不重复入账 |
| 关闭后迟到支付 | `status=2`、写渠道流水、`pay_remark='关闭后迟到支付'`，不占 `paid_biz_key` |

模拟渠道的渠道字段统一写 `MOCK-T-{paymentNo}`，与沙箱保持同一数据形态；退款时同样写 `MOCK-R-{refundNo}`。

## 7 物流侧调用约定

寄付运单（`payMethod=1`）由 logistics 在下单事务内同步调 `POST /payment/internal/orders`，`payChannel` 取订单入参，未传默认 1。调用失败整笔下单回滚，返回 502 `PAYMENT_UNAVAILABLE`。

到付运单（`payMethod=2`）下单时不建支付单，等运单进入 `4派送中` 时由 logistics 建 `bizType=1, payMethod=2, payChannel=2`，48 小时有效，见 §9.1。

退回到达寄件网点并签收后，由 logistics 按原运费建 `bizType=5` 欠费单，见 §9.2。

反向通知：支付成功后 payment 在本地事务内写 `payment_outbox(event_type=3)`，由 dispatch 投递 `POST /logistics/internal/waybills/paid`，回写运单 `pay_status=1`。`mock-pay` 返回前同步尝试投递一次；失败由 `PaymentOutboxJob` 每 60 秒按 `next_retry_at` 重试，也可调用 `/payment/internal/outbox/dispatch` 立即补投。目标地址由 `payment.logistics.base-url` 配置。

支付成功入账事务提交后，给付款人（支付单 `payer_phone` 快照）发送 `PAY_SUCCESS_NOTICE` 短信（运费金额、支付单号）。仅首次入账成功发送；重复支付、重复回调与关闭后迟到支付不重发。发送失败只记日志，不影响入账与运单回写。

## 8 业务终止结算

`POST /payment/internal/biz-terminated`，由 logistics 投递 `event_outbox(event_type=3)` 时调用。

```json
{"waybillId":"...","bizType":2,"bizId":"<waybillCancelId>","eventOutboxId":12}
```

按 `waybillId` 取该运单下全部支付单，逐条分流：

| 支付单状态 | 处理 |
| --- | --- |
| 1 待支付 / 3 支付失败 | 关闭 `→ 4`，写 `closed_at` |
| 2 已支付 | 建 `refund(status=1)`；模拟渠道立即置 `2` 已退款并写 `payment_outbox(event_type=2)` |
| 4 已关闭 / 5 已退款 | 跳过 |

`refund_source`：`bizType=2`（运单取消）→ `1`；`bizType=1`（运单退回）→ `4`。退款单号 `R + yyMMdd + 8 位日序号`。

幂等：`refund.uk_payment` 唯一，事件重复投递不会再建退款单。

```json
{"closedCount":1,"refundCreatedCount":1,"skippedCount":0}
```

支付宝渠道调 `alipay.trade.refund`，成功后写 `channel_refund_no=ALIPAY-R-{refundNo}` 并写 `payment_outbox(event_type=2)`；失败保持 `status=1`，由 `RefundRetryJob` 每 5 分钟重试（渠道按 `out_request_no` 幂等）。模拟渠道写 `channel_refund_no=MOCK-R-{refundNo}`。

退款成功（模拟渠道即时退款，以及 `RefundRetryService` 重试成功）事务提交后，给付款人发送 `REFUND_DONE_NOTICE` 短信（退款金额、退款单号）；同一退款单只发一次，重复事件或重复投递不重发。发送失败只记日志，不影响退款状态。

## 8.1 理赔赔付

`POST /payment/internal/claim-payout`

| 字段 | 类型 | 必填 | 说明 |
| --- | --- | --- | --- |
| `claimId` | String | 是 | 理赔单 ID，幂等键 |
| `claimNo` | String | 否 | 理赔单号快照 |
| `waybillId` | String | 否 | 关联运单 |
| `amount` | Number | 是 | 赔付金额，> 0 |

出参：`payoutId`、`payoutNo`、`status`（1待打款 2已打款 3失败）、`paidAt`、`failReason`。

赔付单独立于退款，不受原支付金额限制。`payment_payout.uk_claim` 保证同一理赔只生成一张赔付单；模拟渠道即时置 `2已打款`，赔付单号 `CP + yyMMdd + 8 位日序号`。支付宝真实转账能力预留，当前不接入。

## 9 到付与欠费

内部接口均不鉴权，仅限局域网演示。

### 9.1 到付

- 运单进入 `4派送中` 后建 `bizType=1, payMethod=2, payChannel=2`，48 小时有效，`pay_token` 匿名。
- 首次催付在 8 小时后，之后每 8 小时一次，共 6 次，写 `payment_reminder(remind_type=1)`。
- 第 6 次后置 `status=6 已超时待介入`，写 `payment_outbox(event_type=1)` 报备。
- 催付目前只落提醒记录与日志，短信通道未接入。

### 9.2 退回运费欠费

- 退回签收后建 `bizType=5`，`bizId=waybill_return_id`，金额为原运费，48 小时后关闭。
- 关闭后第 1/3/7 天催收，写 `payment_reminder(remind_type=2, remind_no=1..3)`。
- 查询：`GET /payment/arrears?phone=` 返回 `status=4` 的退回运费单。
- 结清：`POST /payment/arrears/{paymentId}/settle`，`4→1`，有效期顺延 48 小时，不新建单。
- logistics 下单前按寄件手机号查询欠费，有则 409 `PAYMENT_REQUIRED`；查询失败 fail-open。

### 9.3 事件投递

`payment_outbox` 现在投递 `event_type=1 到付超时报备`、`2 退款完成`、`3 支付成功`、`4 支付超时关闭`。`event_type=4` 指向 `POST /logistics/internal/waybills/payment-timeout`，只对寄付运单生成。投递使用 MySQL 命名锁 `payment_outbox_dispatch` 做多实例互斥；`status=4已放弃` 事件通过 `/payment/internal/outbox/{id}/retry` 人工重投。

### 9.4 超时关单与退款重试（D-128）

- 新增 `POST /payment/internal/waybills/{waybillId}/timeout-close`：按 `biz_type=1` 关闭该运单下 `status IN (1,3)` 的支付单；寄付未支付时写 `payment_outbox(event_type=4)`；返回 `found/paid/closed`。
- logistics 的 `POST /logistics/internal/waybills/payment-timeout` 现在先调用上述接口：已支付则不再取消运单，未支付才执行超时取消，保证支付单与运单状态一致。
- 关闭后迟到支付、重复渠道支付：同一事务生成 `refund(status=1)` 并发 `ALERT_NOTICE`，不再把异常抛给渠道回调。
- `refund` 新增 `retry_count`（V7）；退款失败累计 3 次置 `status=3失败` 并发告警，不再无限重试。
