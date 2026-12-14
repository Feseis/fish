# logistics-server 接口契约

状态：有效（产出物，唯一对接标准）
用途：前后端对接依据。改接口前读；与其他文档冲突时以本文为准。
更新时间：2026-12-13

## 1 身份与调用方式

| 项 | 内容 |
| --- | --- |
| 模块目录 | `server8082-logistics` |
| 服务身份 | `logistics-server` |
| 端口 | 8082 |
| 直连调试地址 | `http://localhost:8082` |
| 网关 | 暂无，客户端直连 |
| 鉴权 | `/logistics/price/**`、`/logistics/item-categories`、`/logistics/cancel-reasons` 公开；`/logistics/address/**`、`/logistics/waybill/**`、`/logistics/staff/**`、`/logistics/phone/**`、`/logistics/ai/**` 需 `Authorization: Bearer <accessToken>`，由本服务转发到 auth `POST /auth/internal/verify` 换取账号；`/logistics/workbench/session/login`、`/logistics/workbench/session/refresh` 公开，其余 `/logistics/workbench/**` 需 Bearer 且手机号在管理员白名单内；`/logistics/internal/**` 需请求头 `X-Internal-Token`，值取 `FISH_INTERNAL_TOKEN`（默认 `fish-internal-dev`）；`/workbench/*.html` 与其他管理台页面一样需 `wb_refresh` Cookie，未登录跳登录页。派送任务员工端 `/logistics/staff/delivery-tasks/**` 与工作摘要 `/logistics/staff/work-summary` 沿用 Bearer 员工鉴权；派送任务工作台接口 `/logistics/workbench/**` 沿用管理员鉴权；寄付签收需额外提交收件码 |

## 2 接口列表

| 接口 | 方法 | 状态 | 说明 |
| --- | --- | --- | --- |
| `/logistics/price/quote` | POST | 已实现 | 运费试算，只试算不落库 |
| `/logistics/insurance/products` | GET | 已实现 | 可选运输保障套餐，公开接口 |
| `/logistics/insurance/quote` | POST | 已实现 | 运输保障试算，返回固定保费与保额 |
| `/logistics/item-categories` | GET | 已实现 | 物品类别字典，公开接口，不鉴权 |
| `/logistics/cancel-reasons` | GET | 已实现 | 取消原因字典，公开接口，不鉴权 |
| `/logistics/address/regeo` | GET | 已实现 | 逆地理编码，返回行政区与候选 POI，不落库 |
| `/logistics/address/search` | GET | 已实现 | 关键字搜索 POI，可按城市限定，不落库 |
| `/logistics/address/user` | GET | 已实现 | 当前账号地址簿 |
| `/logistics/address/user` | POST | 已实现 | 新增地址；撞唯一键复活软删行 |
| `/logistics/address/user/{id}` | PUT | 已实现 | 按 ID 更新地址 |
| `/logistics/address/user/{id}` | DELETE | 已实现 | 软删除地址 |
| `/logistics/phone/registered` | GET | 已实现 | 手机号短信可达性查询：是否在短信沙盒登记，需登录 |
| `/logistics/ai/orders/chat` | POST | 已实现 | 智能下单多轮对话：DeepSeek 只抽取字段，地址/类别/运费由后端接口校验；不创建运单 |
| `/logistics/waybill` | POST | 已实现 | 下单，返回运单号与金额快照；寄件人姓名/手机号绑定账号 |
| `/logistics/waybill/{id}` | GET | 已实现 | 运单详情，归属人/收件人/在职员工可见 |
| `/logistics/waybill` | GET | 已实现 | 当前账号运单列表，`scope` 区分寄件/收件，`page`/`size` 分页，`tab` 分类（all/unpaid/pickup/shipping/completed/afterSale/other），`keyword` 匹配运单号/收件人姓名/手机号 |
| `/logistics/waybill/{id}/cancel` | POST | 已实现 | 取消运单，用户与员工共用；未封单立即生效，封单/运输中为待生效 |
| `/logistics/waybill/{id}/exception` | POST | 已实现 | 标记异常，仅在职员工 |
| `/logistics/waybill/{id}/exception/resolve` | POST | 已实现 | 解除异常，仅在职员工 |
| `/logistics/waybill/{id}/trace` | GET | 已实现 | 轨迹列表，归属人/收件人/在职员工可见 |
| `/logistics/waybill/{id}/pickup/verify` | POST | 已实现 | 核验揽收：6 位发货码 + 身份证照片，`1 → 2`；默认随后自动到达入站 `2 → 10` |
| `/logistics/waybill/{id}/deliver` | POST | 已实现 | 签收，`4 → 5`，支持他人代收 |
| `/logistics/waybill/{id}/deliver/fail` | POST | 已实现 | 投递失败，状态不变 |
| `/logistics/waybill/{id}/return/sign` | POST | 已实现 | 退回签收，`biz 2→3`，仅寄件网点快递员 |
| `/logistics/claims` | POST | 已实现 | 用户申请理赔；需已支付且有丢失/破损异常；有保障按保额，无保障仅丢失按基础责任上限；索赔金额与价值证明必填 |
| `/logistics/claims` | GET | 已实现 | 我的理赔列表，`page`/`size` |
| `/logistics/claims/{id}` | GET | 已实现 | 我的理赔详情 |
| `/logistics/claims/{id}/cancel` | POST | 已实现 | 撤销待审核理赔 |
| `/logistics/waybill/{id}/deliver/start` | POST | 已实现 | 到件开始派送，`10 → 4`，仅本网点快递员 |
| `/logistics/handover` | POST | 已实现 | 创建交接单并生成清单（封单） |
| `/logistics/handover/{id}/load` | POST | 已实现 | 逐票装车，校验清单归属，`10 → 3` |
| `/logistics/handover/{id}/depart` | POST | 已实现 | 发车，`0 → 1`，要求清单全部装车 |
| `/logistics/handover/{id}/arrive` | POST | 已实现 | 到达，`1 → 2`，更新当前网点并按清单自动入站；不自动派送 |
| `/logistics/handover/{id}` | GET | 已实现 | 交接单详情与明细 |
| `/logistics/internal/outbox/dispatch` | POST | 已实现 | 内部接口：手动投递 `event_outbox` 到支付服务，忽略 `next_retry_at`，`limit` 默认 50、上限 100；`EventOutboxJob` 每 60 秒按到期时间自动投递 |
| `/logistics/internal/sites` | GET | 已实现 | 内部接口：全部网点列表，不过滤启用状态与类型 |
| `/logistics/internal/waybills/paid` | POST | 已实现 | 内部接口：支付成功回写运单 `pay_status` |
| `/logistics/internal/waybills/refund-done` | POST | 已实现 | 内部接口：退款完成回写 `pay_status=3`，重复调用幂等 |
| `/logistics/internal/waybills/collect-timeout` | POST | 已实现 | 内部接口：到付催付用尽登记异常（原因 8），已异常/已签收时跳过 |
| `/logistics/internal/outbox/{id}/retry` | POST | 已实现 | 内部接口：已放弃事件人工重投，重置 `retry_count` 与租约 |
| `/logistics/internal/waybills/{waybillNo}/site` | GET | 已实现 | 内部接口：查询运单当前所在网点，供入站脚本定位 |
| `/logistics/internal/site/waybills/inbound` | POST | 已实现 | 内部接口：网点扫描机批量入站，`2/3 → 10`；命中待生效取消时另置 `biz_status`（已取消/退回中） |
| `/logistics/internal/sites/{siteCode}/stored-waybills` | GET | 已实现 | 内部接口：网点暂存运单，按下一跳线路分组 |
| `/logistics/internal/handover-resources` | GET | 已实现 | 内部接口：可选司机与车辆 |
| `/logistics/internal/sites/{siteCode}/handovers` | POST | 已实现 | 内部接口：网点工作台批量建待发交接单 |
| `/logistics/internal/demo/locations/reset` | POST | 已实现 | 内部接口：工作台演示工具，空闲司机/车辆位置复位，`dryRun=true` 仅预览 |
| `/logistics/internal/staff-trainings` | POST | 已实现 | 内部接口：签发培训凭证，按账号 + 岗位唯一 |
| `/logistics/internal/staff/name-changed` | POST | 已实现 | 内部接口：姓名变更同步员工与培训记录 |
| `/logistics/staff/apply` | POST | 已实现 | 入职申请：用培训凭证换取员工身份，需登录 |
| `/logistics/staff/me` | GET | 已实现 | 当前账号在职员工信息；无记录返回 403 `STAFF_FORBIDDEN` |
| `/logistics/staff/waybills/pickup` | GET | 已实现 | 本网点待揽收列表，`page`/`size` 分页，`keyword` 匹配运单号/收件人姓名/手机号；仅营业网点快递员 |
| `/logistics/staff/waybills/pickup/all` | POST | 已实现 | 演示隐藏入口：一键揽收本网点全部待揽收，跳过发货码与照片；默认随后自动入站 |
| `/logistics/staff/waybills/delivery` | GET | 已实现 | 本网点派送任务（`10待派送` / `4派送中`），`page`/`size` 分页；仅营业网点快递员 |
| `/logistics/staff/delivery-tasks` | GET | 已实现 | 当前快递员待派送/派送中任务列表，含票数与签收/失败进度 |
| `/logistics/staff/delivery-tasks/{id}` | GET | 已实现 | 当前快递员派送任务详情与清单 |
| `/logistics/staff/delivery-tasks/{id}/start` | POST | 已实现 | 开始派送：任务 `0→1`，清单内 `10→4`，寄付票发收件码短信 |
| `/logistics/staff/delivery-tasks/{id}/finish` | POST | 已实现 | 结束派送：全部票已处理时任务 `1→2` |
| `/logistics/staff/delivery-tasks/{id}/batch-deliver` | POST | 已实现（演示） | 一键签收任务内所有未处理票并结束任务；`logistics.delivery.batch-all` 开启时可用 |
| `/logistics/staff/work-summary` | GET | 已实现 | 员工工作摘要：待揽收/派送任务/待退回签收/进行中交接单 |
| `/logistics/staff/handovers` | GET | 已实现 | 司机交接单列表，`scope=active`/`history`、`keyword`、`page`/`size` |
| `/logistics/staff/handovers/{id}` | GET | 已实现 | 司机交接单详情与清单 |
| `/logistics/workbench/session/login` | POST | 已实现 | 管理端登录，手机号需在管理员白名单；下发 `wb_refresh` Cookie |
| `/logistics/workbench/session/refresh` | POST | 已实现 | 管理端续期，读 `wb_refresh` 换新 accessToken |
| `/logistics/workbench/session/logout` | POST | 已实现 | 管理端退出，清 Cookie |
| `/logistics/workbench/session/me` | GET | 已实现 | 当前管理员手机号与姓名 |
| `/logistics/workbench/dashboard` | GET | 已实现 | 概览指标、网点汇总与最近交接单 |
| `/logistics/workbench/sites` | GET | 已实现 | 管理端网点列表 |
| `/logistics/workbench/sites/{siteCode}/stored-waybills` | GET | 已实现 | 管理端暂存运单，字段同 §19.1 |
| `/logistics/workbench/handover-resources` | GET | 已实现 | 管理端可选司机与车辆，字段同 §19.2 |
| `/logistics/workbench/sites/{siteCode}/handovers` | POST | 已实现 | 管理端批量建待发交接单，字段同 §19.3 |
| `/logistics/workbench/handovers` | GET | 已实现 | 管理端交接单筛选分页 |
| `/logistics/workbench/handovers/{handoverId}` | GET | 已实现 | 管理端交接单详情与冻结清单 |
| `/logistics/workbench/sites/{siteCode}/delivery-couriers` | GET | 已实现 | 管理端本站在职快递员候选 |
| `/logistics/workbench/sites/{siteCode}/delivery-plan` | GET | 已实现 | 管理端派送任务自动规划预览，只读不落库 |
| `/logistics/workbench/sites/{siteCode}/delivery-tasks` | GET/POST | 已实现 | 管理端派送任务分页列表 / 按当前候选自动生成任务 |
| `/logistics/workbench/delivery-tasks/{deliveryTaskId}` | GET | 已实现 | 管理端派送任务详情与清单 |
| `/logistics/workbench/delivery-tasks/{deliveryTaskId}/void` | POST | 已实现 | 管理端作废待派送任务，原因写审计日志 |
| `/logistics/workbench/staff` | GET | 已实现 | 管理端员工列表，支持网点/角色/在职/关键字筛选 |
| `/logistics/workbench/staff/{staffId}` | PUT | 已实现 | 管理端调整员工角色与归属网点 |
| `/logistics/workbench/staff/{staffId}/enabled` | POST | 已实现 | 管理端办理离职/复职 |
| `/logistics/workbench/staff/trainings` | POST | 已实现 | 管理端发培训凭证 |
| `/logistics/workbench/accounts` | GET | 已实现 | 管理端账号总览，只读分页；转调 auth 内部接口 |
| `/logistics/workbench/vehicles` | GET/POST | 已实现 | 管理端车辆列表/新增 |
| `/logistics/workbench/vehicles/{vehicleId}` | PUT | 已实现 | 管理端编辑车辆 |
| `/logistics/workbench/vehicles/{vehicleId}/status` | POST | 已实现 | 管理端切换车辆状态 |
| `/logistics/workbench/lines` | GET/POST | 已实现 | 管理端线路列表/新增 |
| `/logistics/workbench/lines/{lineId}` | PUT | 已实现 | 管理端编辑线路 |
| `/logistics/workbench/lines/{lineId}/enabled` | POST | 已实现 | 管理端启停线路 |
| `/logistics/workbench/routes` | GET/POST | 已实现 | 管理端路由列表/新增 |
| `/logistics/workbench/routes/{routeId}` | PUT | 已实现 | 管理端编辑路由 |
| `/logistics/workbench/routes/{routeId}/enabled` | POST | 已实现 | 管理端启停路由 |
| `/logistics/workbench/price-rules` | GET/POST | 已实现 | 管理端运费规则列表/新增 |
| `/logistics/workbench/price-rules/{id}/enabled` | POST | 已实现 | 管理端启停运费规则 |
| `/logistics/workbench/insurance-products` | GET/POST | 已实现 | 管理端保障套餐列表/新增 |
| `/logistics/workbench/insurance-products/{id}` | PUT | 已实现 | 管理端编辑保障套餐 |
| `/logistics/workbench/insurance-products/{id}/enabled` | POST | 已实现 | 管理端启停保障套餐 |
| `/logistics/workbench/dicts/{type}` | GET/POST | 已实现 | 管理端字典列表/新增；type 为 item-category/cancel-reason/exception-reason/return-reason |
| `/logistics/workbench/dicts/{type}/{id}` | PUT | 已实现 | 管理端字典改名 |
| `/logistics/workbench/dicts/{type}/{id}/enabled` | POST | 已实现 | 管理端启停字典项 |
| `/logistics/workbench/waybills` | GET | 已实现 | 管理端运单检索分页 |
| `/logistics/workbench/waybills/{waybillId}` | GET | 已实现 | 管理端运单详情 |
| `/logistics/workbench/waybills/{waybillId}/trace` | GET | 已实现 | 管理端运单轨迹 |
| `/logistics/workbench/waybills/{waybillId}/exception/resolve` | POST | 已实现 | 管理端解除异常 |
| `/logistics/workbench/waybills/{waybillId}/lost` | POST | 已实现 | 管理端登记丢件，写异常原因“丢失”与轨迹 |
| `/logistics/workbench/claims` | GET/POST | 已实现 | 管理端理赔列表/代录 |
| `/logistics/workbench/claims/precheck` | GET | 已实现 | 管理端代录预检：按运单号返回摘要、赔付来源与可理赔类型 |
| `/logistics/workbench/claims/{claimId}` | GET | 已实现 | 管理端理赔详情 |
| `/logistics/workbench/claims/{claimId}/approve` | POST | 已实现 | 审核通过并核定赔付金额 |
| `/logistics/workbench/claims/{claimId}/reject` | POST | 已实现 | 驳回理赔 |
| `/logistics/workbench/claims/{claimId}/payout` | POST | 已实现 | 赔付：调支付服务赔付单，理赔置已赔付、保障置已理赔 |
| `/logistics/workbench/claims/{claimId}/evidence/{index}` | GET | 已实现 | 查看理赔凭证图片；越界或缺失 404 |
| `/logistics/workbench/audit-logs` | GET | 已实现 | 管理端审计日志分页 |
| `/logistics/workbench/handovers/{handoverId}/void` | POST | 已实现 | 管理端作废待发且未装车的交接单 |

## 3 运费与运输保障试算

### 3.1 运费

`POST /logistics/price/quote`

入参：

| 字段 | 类型 | 必填 | 说明 |
| --- | --- | --- | --- |
| `senderAdcode` | String | 是 | 寄件地区划码，6 位数字 |
| `receiverAdcode` | String | 是 | 收件地区划码，6 位数字 |
| `itemWeight` | Number | 是 | 计费重量 kg，> 0，最多 3 位小数 |

出参：

| 字段 | 类型 | 说明 |
| --- | --- | --- |
| `freightRelationId` | Integer | `1同城 2省内 3跨省` |
| `priceRuleId` | Long | 本次使用的运费规则 |
| `freightAmount` | Number | 运费，2 位小数 |
| `totalAmount` | Number | 等于运费；保障费单独试算 |

错误码：`INVALID_PARAM` 400、`PRICE_RULE_MISSING` 422。

示例：

```json
// 请求
{"senderAdcode":"330106","receiverAdcode":"330108","itemWeight":2.3}
// 响应
{"freightRelationId":1,"priceRuleId":1,"freightAmount":14.00,"totalAmount":14.00}
```

### 3.2 运输保障

`GET /logistics/insurance/products` 返回启用中的套餐数组：

```json
[{"insuranceProductId":1,"productName":"基础保障","coverageAmount":1000.00,"premiumAmount":3.00}]
```

`POST /logistics/insurance/quote`

| 字段 | 类型 | 必填 | 说明 |
| --- | --- | --- | --- |
| `insuranceProductId` | Long | 是 | 套餐 ID |

出参：`insuranceProductId`、`productName`、`coverageAmount`、`premiumAmount`。

错误码：`INVALID_PARAM` 400、`INSURANCE_PRODUCT_MISSING` 422（套餐不存在或已停用）。

### 3.3 理赔

用户申请：`POST /logistics/claims`

| 字段 | 类型 | 必填 | 说明 |
| --- | --- | --- | --- |
| `waybillId` | String | 是 | 运单 ID |
| `claimType` | Integer | 是 | `1丢失 2破损 3短少` |
| `lossAmount` | Number | 是 | 索赔金额（按实际损失申报），> 0 |
| `claimReason` | String | 是 | 理赔说明，≤255 |
| `evidencePhotos` | Array | 是 | Base64 JPEG 价值证明，1–3 张；缺失返回 400 |

前置条件：运单已支付/无需支付、业务正常、已登记丢失或破损异常、无进行中或已赔付理赔。

申请口径对齐顺丰：用户填「索赔金额」+ 理赔说明，并至少上传 1 张价值证明；页面只展示赔付规则，不展示、不预填本单上限；最终赔付按 `min(索赔金额, 赔付上限)` 核定。

赔付来源：
- 有生效运输保障：`coverageSource=1`，赔付上限为保额，允许丢失/破损/短少。
- 无运输保障：`coverageSource=2`，仅允许「丢失」，赔付上限为 `min(运费 × 7, 1000 元)`。
- 保障单存在但非生效状态：拒绝理赔。

管理端代录前可调 `GET /logistics/workbench/claims/precheck?waybillNo=FF...` 预检，返回 `waybillId`、`eligible`、`message`、`coverageSource`、`coverageLimit`、`allowedClaimTypes` 与运单摘要。

登记丢件成功后，logistics 调 sms-server 给寄件人发送 `LOST_NOTICE` 短信；短信失败只记日志，不影响丢件登记与后续理赔。

理赔短信（均发寄件人，事务提交后发送）：申请提交成功发 `CLAIM_SUBMITTED_NOTICE`（运单号、理赔单号）；管理端审核通过发 `CLAIM_APPROVED_NOTICE`（运单号、核定赔付金额）；驳回发 `CLAIM_REJECTED_NOTICE`（运单号、驳回原因）；赔付成功发 `CLAIM_PAID_NOTICE`（运单号、赔付金额、赔付单号）。赔付短信只在理赔单首次置为已赔付时发送，重复调用赔付接口不重发；短信失败只记日志，不影响理赔状态与赔付结果。

状态：`0待审核 → 1待赔付 → 2已赔付`，另有 `3已驳回`、`4已撤销`。管理端审核通过时，核定金额不得超过 `min(索赔金额, 赔付上限)`。

赔付：管理端 `POST /logistics/workbench/claims/{claimId}/payout`，调用支付服务 `POST /payment/internal/claim-payout`；成功后理赔单置 `2已赔付` 并记录赔付单号，存在保障单时置 `3已理赔`。赔付按理赔单号幂等，重复调用返回同一赔付单。

错误码：`CLAIM_NOT_FOUND` 404、`CLAIM_STATUS_INVALID` 409、`CLAIM_DUPLICATED` 409、`CLAIM_NOT_ELIGIBLE` 422、`PAYMENT_UNAVAILABLE` 502。

失败响应为 RFC 9457 `ProblemDetail`，额外带 `code` 与 `timestamp`。

## 4 逆地理编码

`GET /logistics/address/regeo?lng={lng}&lat={lat}`，需 `Authorization: Bearer`。调用高德 `v3/geocode/regeo`（`extensions=all`、半径 1000m、按距离排序），只返回不落库。

| 字段 | 类型 | 说明 |
| --- | --- | --- |
| `formattedAddress` | String | 高德格式化地址 |
| `province` / `city` / `district` | String | 行政区；直辖市 `city` 用 `province` 填充 |
| `adcode` | String | 6 位行政区划码 |
| `pois` | Array | 候选锚点，最多约 30 条，按距离升序 |

`pois[]`：

| 字段 | 说明 |
| --- | --- |
| `poiId` | 高德 POI ID，作 `geo_address` 缓存键 |
| `poiName` | POI 名称 |
| `address` | POI 地址描述 |
| `lng` / `lat` | POI 自身坐标，GCJ-02 |
| `adcode` / `province` / `city` / `district` | 取自定位点的 `addressComponent`，高德 POI 本身不返回行政区 |

坐标超出中国范围（经度 73–136、纬度 3–54）返回 400 `INVALID_PARAM`；高德不可用返回 502 `AMAP_UNAVAILABLE`。

### 4.1 关键字搜索

`GET /logistics/address/search?keyword={keyword}&city={city}`，需 `Authorization: Bearer`。

调用高德 `v3/place/text`（`offset=20`、`page=1`、`extensions=all`）；`city` 非空时附加 `citylimit=true` 限定城市。返回 `pois[]` 结构与 §4 一致，`adcode` 与省市区取自 POI 自身。必须用 `extensions=all`：`base` 模式下 POI 的 `adcode` 返回空数组，结果会被后端全部丢弃。

`keyword` 为空或超过 32 字返回 400 `INVALID_PARAM`；高德不可用返回 502 `AMAP_UNAVAILABLE`。每次调用消耗 1 次高德 Web 服务配额，客户端只在用户点击搜索时请求。App 默认不传 `city`，按全国范围搜索，保证跨城寄件可查；`city` 保留给需要限定城市的调用方。

## 5 地址簿

`GET /logistics/address/user` → 当前账号未删除的地址列表，按 `created_at` 倒序。

`POST /logistics/address/user` 入参：

| 字段 | 必填 | 说明 |
| --- | --- | --- |
| `poiId` | 是 | 高德 POI ID |
| `poiName` | 否 | POI 名称 |
| `adcode` | 是 | 6 位行政区划码 |
| `province` / `city` / `district` | 否 | 行政区名称；`city` 为空时用 `province` 填充 |
| `lng` / `lat` | 是 | POI 坐标，GCJ-02 |
| `contactName` | 是 | 联系人，≤32 |
| `contactPhone` | 是 | 手机号 |
| `detailAddr` | 是 | 详细门牌，≤200 |
| `tag` | 否 | 家/公司/学校，≤16 |

返回 201 与地址条目。同一账号下 `(poiId, detailAddr, contactName, contactPhone)` 完全相同的未删除条目返回 409 `ADDRESS_DUPLICATED`；命中已软删条目则复活并返回原 `userAddressId`。

`PUT /logistics/address/user/{id}`：入参同新增，按 ID 更新；不属于当前账号或已删除返回 404 `ADDRESS_NOT_FOUND`。

`DELETE /logistics/address/user/{id}`：软删除，置 `deleted_at`；重复删除返回 404。

错误码：`UNAUTHORIZED` 401、`ADDRESS_NOT_FOUND` 404、`ADDRESS_DUPLICATED` 409、`AMAP_UNAVAILABLE` 502、`AUTH_UNAVAILABLE` 502。

## 6 下单

`POST /logistics/waybill`，需 `Authorization: Bearer`。

```json
{
  "sender":   {"name":"张三","phone":"13606666666","adcode":"330106","province":"浙江省",
               "city":"杭州市","district":"西湖区","detailAddr":"3 幢 501",
               "poiId":"B0FFFTRUN4","poiName":"黄龙国际中心","lng":120.127984,"lat":30.275405},
  "receiver": {"name":"李四","phone":"13900000000","adcode":"350203","province":"福建省",
               "city":"厦门市","district":"思明区","detailAddr":"2 号楼 801",
               "poiId":"B025003000","poiName":"厦门国贸大厦","lng":118.119205,"lat":24.475567},
  "itemName":"文件","itemCategoryId":1,"itemWeight":1.0,"insuranceProductId":2,
  "payMethod":1,"remark":"易碎"
}
```

| 字段 | 必填 | 说明 |
| --- | --- | --- |
| `sender` / `receiver` | 是 | 地址快照，字段同上；`adcode` 必须 6 位，`poiId` 必填 |
| `itemName` | 是 | ≤64 |
| `itemCategoryId` | 否 | 物品类别码 |
| `itemWeight` | 是 | kg，> 0，3 位小数 |
| `insuranceProductId` | 否 | 运输保障套餐；为空表示不购买 |
| `payMethod` | 是 | `1寄付 2到付` |
| `payChannel` | 否 | `1模拟支付 2支付宝沙箱`，缺省 `1`；`payMethod=1` 建支付单时透传 |
| `remark` | 否 | ≤255 |

成功返回 201：

```json
{"waybillId":"...","waybillNo":"FF261109000001","status":1,"freightRelationId":3,
 "priceRuleId":3,"freightAmount":12.00,
 "insurance":{"insuranceProductId":2,"productName":"标准保障","coverageAmount":3000.00,
              "premiumAmount":8.00,"status":1},
 "totalAmount":20.00,"createdAt":"2026-11-09T16:20:00"}
```

运单号规则 `FF + yyMMdd + 6 位日序号`，由数据库 `biz_seq` 表生成。

寄件人姓名与手机号绑定当前登录账号：服务端取 auth 内部校验返回的 `realName → nickname → 请求姓名`，手机号取账号手机号写入快照；请求里的寄件人姓名/手机号只作账号资料为空时的兜底。

`payMethod=1`（寄付）时，本事务内同步调 payment `POST /payment/internal/orders` 建支付单；调用失败整笔回滚，返回 502 `PAYMENT_UNAVAILABLE`。`payMethod=2`（到付）下单不建单，等运单进入 `4派送中` 再建；到付当前暂不支持（App 入口未开放，见待办）。

错误码：`DELIVERY_AREA_UNCOVERED` 422（寄件或收件 adcode 无营业网点覆盖）、`PRICE_RULE_MISSING` 422、`INSURANCE_PRODUCT_MISSING` 422。

运单创建时同时写入支付状态快照 `pay_status`：寄付为 `0未支付`，到付为 `2无需支付`。支付成功后由 payment 通过内部接口回写为 `1已支付`，物流侧不实时查询支付服务。

## 7 运单查询

`GET /logistics/waybill/{waybillId}` 返回详情，`GET /logistics/waybill?page=1&size=10` 返回当前账号列表（我寄的 + 我收的），按 `created_at` 倒序。`size` 上限 50。`keyword` 可选，匹配运单号、收件人姓名或收件人手机号（模糊匹配），与 `tab` 叠加生效。

列表条件：`auth_account_id = 当前账号 OR receiver_phone = 账号手机号`；收件人按完整手机号匹配。

`scope` 可选，默认 `all`，未知值返回 400 `INVALID_PARAM`：

| scope | 附加条件 | 说明 |
| --- | --- | --- |
| `all` | 无 | 我寄的 + 我收的 |
| `sent` | `auth_account_id = 当前账号` | 只看当前账号下单的运单（App 底部「订单」） |
| `received` | `receiver_phone = 账号手机号` | 只看当前账号作为收件人的运单（App「我收的」） |

App「我收的」复用同一组 `tab`，但不展示 `unpaid`（收件方无需支付）。

`tab` 可选，默认 `all`；未知值返回 400 `INVALID_PARAM`：

| tab | 附加条件 | 说明 |
| --- | --- | --- |
| `all` | 无 | 我寄的 + 我收的 |
| `unpaid` | `status=1 AND pay_status=0 AND biz_status=0 AND exception_status=0 AND auth_account_id=当前账号 AND created_at > now-30min` | 只看自己下的、仍在 30 分钟支付窗口内的未支付单 |
| `pickup` | `status=1 AND biz_status=0 AND exception_status=0 AND pay_status IN (1,2)` | 已支付/无需支付的待揽收 |
| `shipping` | `status IN (2,3,4,10) AND biz_status=0 AND exception_status=0` | 已揽收、运输中、派送中、已入站 |
| `completed` | `status=5 AND biz_status=0 AND exception_status=0` | 已签收 |
| `afterSale` | `biz_status IN (1,2,3) OR exception_status=1` | 售后：已取消、退回中、已退回、异常 |
| `other` | 不属于上述任一 tab；另含下单账号自己超过 30 分钟、仍未支付的运单 | 历史与未知状态，以及「支付确认中」的 30～35 分钟缓冲单 |

运单状态拆成四个维度，接口同时返回：

| 字段 | 取值 | 含义 |
| --- | --- | --- |
| `status` | `1待揽收 2已揽收 3运输中 10已入站 4派送中 5已签收` | 只表示运输阶段，不再出现 `6/7/8/9` |
| `bizStatus` | `0正常 1已取消 2退回中 3已退回` | 业务分支 |
| `exceptionStatus` | `0正常 1异常` | 独立异常标记，不影响 `status` |
| `routeDirection` | `1正向 2退回` | 路由按收件还是寄件 adcode 规划 |

详情与列表共用 `WaybillDetailRespVO`，含 `status`、`statusName`（显示名，优先级 `异常 > 已取消/退回中/已退回 > 支付确认中 > 待支付 > 运输阶段`；`status=1` 且 `pay_status=0` 时，30 分钟内显示「待支付」，超过 30 分钟显示「支付确认中」）、`transportStatusName`（纯运输阶段名）、`bizStatus`、`bizStatusName`、`exceptionStatus`、`exceptionReasonId`（`5破损 10丢失`，无异常或列表侧为 `null`）、`routeDirection`、`payStatus`（`0未支付 1已支付 2无需支付`）、`owner`（`true` 当前账号是下单账号，`false` 为收件人视角）、`cancelPending`（`true` 表示取消已受理但尚未生效）、`payable`（`true` 表示仍在 30 分钟支付窗口内且可支付，由后端按服务器时间计算）、`claimable`（当前账号是否可申请理赔）、`claimCoverageSource`（`1运输保障 2基础承运责任 0不可理赔`）与 `claimCoverageLimit`（赔付上限，不可理赔时为 `null`）。

`pickupCode`：6 位发货码，仅详情接口对归属人返回；收件人、列表与员工侧返回 `null`。未支付时为 `null`，支付成功后生成且不再变化。

`receiverCode`：6 位收件码，寄付支付成功时生成，唯一且不复用发货码，重派不变化。仅详情接口返回：寄件人（归属人）始终可见；收件人仅在运单 `status IN (10已入站, 4派送中)` 时可见；列表与员工侧恒为 `null`，避免快递员自证。到付运单为 `null`。V7 迁移前的历史寄付单可能为 `null`，可用 `.ai\脚本\补发历史收件码.ps1` 为活跃单补齐。

可见范围：运单归属人、收件手机号匹配的账号、在职员工；其他情况或运单不存在返回 404 `WAYBILL_NOT_FOUND`。

## 8 取消运单

`POST /logistics/waybill/{id}/cancel`，用户与员工共用同一接口，按调用者身份区分 `operator_type`。

```json
{"cancelReasonId":1,"cancelRemark":"不想要了"}
```

分流规则：`status` 不变，只改业务维度。

| 当前状态 | `biz_status` / `route_direction` | 附带动作 |
| --- | --- | --- |
| 1 待揽收 | `biz=1` | 立即生效；用户发起时调 auth 占位审核；写支付终止事件 |
| 2 已揽收 | `biz=1` | 立即生效；不退款、不写支付事件 |
| 10 已入站、未封单、寄件网点 | `biz=1` | 立即生效 |
| 10 已入站、未封单、其他网点 | `biz=2`、`direction=2` | 立即生效；写退回单 |
| 10 已入站、已封单 | 不变 | 待生效，`cancelPending=true`；交接单不动，货照常运输 |
| 3 运输中 | 不变 | 待生效；下一站入站后生效 |
| `exception_status=1` | — | 409 `WAYBILL_STATUS_INVALID`：异常挂起时不允许取消 |
| 4 派送中、5 已签收、`biz_status≠0` | — | 409 `WAYBILL_STATUS_INVALID` |

同一事务内还写：`waybill_cancel`、`approval(status=2)`、目标退回时的 `waybill_return`、`waybill_trace(action=8)`。状态变化统一经状态机 `CANCEL` / `CANCEL_EFFECT` 事件落库。

**支付**：只有取消前实际处于 `1待揽收` 的取消写 `event_outbox(event_type=3 业务终止, biz_type=2)`，由支付服务关单或退款；`2已揽收` 及以后不退款、不写支付事件。

**待生效**：`waybill_cancel.status=1`，`cancelled_at=NULL`。下一站入站时**先完成入站（`3→10`），再执行 `CANCEL_EFFECT`**：寄件网点置 `biz=1`；其他网点置 `biz=2`、`direction=2` 并写退回单；写轨迹与取消单 `status=2已生效`，不写支付事件。入站时 `status=5` 或 `biz_status≠0` 则取消单置 `3已失效`。

**支付超时**：寄付单创建 30 分钟后离开「待支付」，进入「其他」并显示「支付确认中」；35 分钟仍未支付时，支付服务关闭支付单并投递 `payment_outbox(event_type=4)`，物流调 `POST /logistics/internal/waybills/payment-timeout` 执行系统取消：`biz=1`、原因「支付超时未支付」、写取消记录与轨迹，不发支付终止事件。已支付或已取消的运单直接跳过。

返回（立即生效）：

```json
{"waybillId":"...","waybillNo":"FF...","status":1,"bizStatus":1,"cancelPending":false}
```

返回（待生效）：

```json
{"waybillId":"...","waybillNo":"FF...","status":10,"bizStatus":0,"cancelPending":true}
```

错误码：`WAYBILL_STATUS_INVALID` 409、`AUDIT_UNAVAILABLE` 502（占位审核不可用，整笔不写库）。

## 9 异常标记与解除

`POST /logistics/waybill/{id}/exception`

```json
{"exceptionReasonId":4,"exceptionRemark":"电话空号"}
```

允许标记范围（收紧）：`biz_status=0`、`exception_status=0`、`status IN (1,2,10)`，且无进行中交接单、无待生效取消。写入 `waybill_exception` 与轨迹动作码 7，运单置 `exception_status=1`，`status` 不变。退回中、异常中不允许再次标记。仅在职员工，否则 403 `STAFF_FORBIDDEN`。

`POST /logistics/waybill/{id}/exception/resolve`：要求 `exception_status=1`，置回 `0`，回写最近一条未解除异常的 `resolved_at` 与轨迹动作码 13，`status` 不变。仅在职员工。

## 10 轨迹查询

`GET /logistics/waybill/{id}/trace`，按 `occurred_at` 升序。

```json
[{"traceId":1,"actionId":8,"actionName":"取消","statusAfter":1,"bizStatusAfter":1,
  "operatorType":4,"operatorName":"张三","occurredAt":"2026-11-10T10:00:00",
  "siteCode":"XM-HL","siteName":"厦门湖里营业网点"}]
```

`actionId` 对应 `trace_action` 字典，`actionName` 由后端 join 返回。`siteCode/siteName` 为事件发生网点，旧轨迹或未写网点时为空。`bizStatusAfter` 为该动作后的业务分支，旧轨迹未记录时为 `null`；`statusAfter` 保留历史值。运单归属人、收件手机号匹配的账号或在职员工可见，否则 404。

## 11 核验揽收与签收

`POST /logistics/waybill/{id}/pickup/verify`，需员工 `Authorization: Bearer`。App 中由点击待揽收卡片打开弹窗，`id` 取自 `GET /logistics/staff/waybills/pickup`；弹窗内输入 6 位发货码并拍摄寄件人身份证。

```json
{"pickupCode":"042817","photoBase64":"/9j/4AAQSkZJRg..."}
```

`photoBase64` 为压缩后 JPEG 的 Base64；服务端解码后写入 `logistics.upload.pickup-photo-dir`（默认 `./data/pickup-photos`），并在 `waybill_pickup_evidence` 记录相对路径。照片只存档，不做识别。

处理规则（单事务、按运单行加锁）：

1. 调用者必须是在职、`staffRole=1` 且所属网点 `siteType=1`，否则 403 `STAFF_FORBIDDEN`。
2. 按 `id` 查运单，不存在返回 404 `WAYBILL_NOT_FOUND`。
3. 状态必须为 `1待揽收`，否则 409 `WAYBILL_STATUS_INVALID`。
4. `pay_status` 必须为 `1已支付`，否则 409 `PAYMENT_REQUIRED`。
5. `pickupCode` 必须与运单发货码一致，否则 422 `PICKUP_CODE_INVALID`。
6. 寄件 adcode 归属网点必须等于员工所属网点，否则 403 `STAFF_FORBIDDEN`。
7. `photoBase64` 必须为有效 Base64、JPEG 文件头且解码后不超过 3MB，否则 400 `INVALID_PARAM`。
8. 通过后先落盘、写 `waybill_pickup_evidence`（一单一记录），再 `1 → 2`，写 `picked_at` 与 `current_site_id`，轨迹动作码 1；任一步失败回滚并删除已写文件。
9. 揽收事务提交后，若 `logistics.pickup.auto-inbound-on-pickup=true`（默认），按揽收网点再调用一次到达入站：`2 → 10`，写轨迹动作码 14（操作者为系统、网点为揽收网点）。演示链路因此跳过装车、发车与运输；入站失败只记日志，不回滚揽收，可用系统工具补录。
10. 揽收事务提交后给寄件人发送 `PICKUP_NOTICE` 短信；发送失败只记日志，不影响揽收与自动入站。

返回 `{"waybillId":"...","waybillNo":"FF...","status":10}`；自动入站关闭或失败时返回 `status=2`。

发货码由支付成功回写时生成：6 位数字、一单一码、不变化、不过期；重复支付回调不换码。

`POST /logistics/waybill/{id}/deliver/start`

到件开始派送：运单须为 `10已入站`、当前网点等于员工网点、收件 adcode 由该网点覆盖；否则 403 `STAFF_FORBIDDEN` 或 422 `WAYBILL_STATUS_INVALID`。成功置 `4派送中`，写轨迹动作 4「派送中」，`logistics_site_id` 为当前网点。

`GET /logistics/staff/waybills/delivery?page=1&size=20`：返回本网点 `10待派送` 与 `4派送中` 的运单，按状态倒序（`10` 在前），仅营业网点快递员。

`POST /logistics/waybill/{id}/deliver`

```json
{"signType":2,"signName":"王五","signPhone":"13700000000","receiverCode":"482913"}
```

| signType | 含义 | 附加要求 |
| --- | --- | --- |
| 1 | 本人签收 | `signName`/`signPhone` 可空 |
| 2 | 他人代收 | 两者必填，否则 400 |

任务守卫：运单必须落在当前快递员 `status=1派送中` 的派送任务清单中（`delivery_task_item.active=1`），否则 409 `DELIVERY_TASK_STATUS_INVALID`。

收件码校验：寄付（`pay_method=1`）且已生成非空 `receiver_code` 时必须提交 `receiverCode` 并匹配，否则 422 `RECEIVER_CODE_INVALID`；错误提示带剩余可试次数。连续错误 5 次锁定 30 分钟，锁定期内返回 429 `RECEIVER_CODE_LOCKED`；签收成功后错误次数与锁定时间清零。到付运单不校验。错码在无锁快照阶段计数，计数事务提交后再锁运单复核，避免与运单 `FOR UPDATE` 行锁互相等待；错误次数由独立事务提交，不随签收事务回滚。运单已登记异常时拒绝签收。

`4 → 5`，写 `delivered_at`、`sign_type`、`sign_name`、`sign_phone`，轨迹动作码 6 或 11；同事务把清单行 `result=1`、`finished_at=now`。任务内所有清单项都已处理（签收/失败/异常跳过）时，任务自动置 `2已完成`、写 `completed_at`，并释放全部清单行 `active=NULL`。

签收事务提交成功后发送短信：寄件人固定一条 `SIGN_NOTICE`「已签收」；`signType=2` 他人代收时，再给收件人一条 `PROXY_SIGN_NOTICE`「由 {signName} 代收」。短信走 8084 `/sms/internal/send`，失败只记日志，不影响签收结果。

`POST /logistics/waybill/{id}/deliver/fail`：状态保持 4，只写轨迹动作码 5；同样要求运单在当前快递员的派送中任务里，成功后清单行 `result=2`、`finished_at=now`；若因此全部清单项都已处理（或仅剩异常票），任务同样自动完成。事务提交后给收件人发送 `DELIVERY_FAIL_NOTICE` 短信；退回派送（`biz_status=2`）发给寄件人。发送失败只记日志，不影响派送结果。

## 12 交接单

### 12.1 建单即封单

```text
POST /logistics/handover
{"transportLineId":"...","vehicleId":null,"driverStaffId":null,"direction":1}
```

`direction` 可选，`1` 正向（默认）、`2` 退回；退回单按寄件 adcode 取下一跳。

`from_site_id`/`to_site_id` 由线路带出，创建后 `status=0` 待发、`departed_at` 为 NULL。

创建时生成清单：取本站 `status=10已入站`、`biz_status=0`、`RouteResolver` 下一跳等于所选线路、且未被其他 `status in (0,1)` 交接单占用的运单，写入 `handover_item`，`loaded_at=NULL`。建单后新入站的包裹进入下一批。退回交接（`direction=2`，R7 实现）只取 `biz_status=2` 的运单。没有可装运单返回 409 `HANDOVER_STATUS_INVALID`。

响应：

```json
{"handoverId":"...","handoverNo":"HO...","transportLineId":"...",
 "fromSiteId":"...","toSiteId":"...","status":0,
 "items":[{"waybillId":"...","waybillNo":"FF...","loadedAt":null}]}
```

### 12.2 逐票装车

```text
POST /logistics/handover/{id}/load
{"waybillNo":"FF261116000001"}
```

校验：

1. 交接单为 `0待发`；
2. 运单必须在本单清单内，否则 409；
3. 已装过则幂等返回，不重复写轨迹；
4. 运单状态为 `10已入站`，`current_site_id` 等于交接单 `from_site_id`；
5. 方向匹配：正向交接单只装 `biz_status=0`，退回交接单只装 `biz_status=2`。

通过后写 `loaded_at`、运单 `10 → 3`、轨迹动作码 3「离开」，`logistics_site_id=from_site_id`。

### 12.3 发车与到达

`POST /logistics/handover/{id}/depart`：`0 → 1`，写 `departed_at`；清单存在未装车票时 409 并提示剩余票数。发车不写运单轨迹。

`POST /logistics/handover/{id}/arrive`：`1 → 2`，写 `arrived_at`；每票 `current_site_id` 更新为 `to_site_id`，轨迹动作码 2，`logistics_site_id=to_site_id`。同事务把该交接单的车辆、司机 `current_site_id` 更新为 `to_site_id`（空值跳过）。

到达事务提交后，按交接单清单自动调用入站：清单内已装车运单 `3运输中 → 10已入站`，写轨迹动作码 14；入站复用现有逐票事务，待生效取消与退回逻辑不变。入站部分失败只记录日志，不影响到达响应，失败票可用系统工具补录。自动入站由 `logistics.handover.auto-inbound-on-arrive` 控制，默认 `true`。

自动入站后，若 `logistics.handover.auto-reset-resources-on-arrive=true`（默认），把本单司机与车辆 `current_site_id` 复位为各自归属网点；仍被其他 `status in (0,1)` 交接单占用时跳过。该复位只用于演示，失败只记日志、不影响到达；关闭后可用系统工具手动复位。

到达接口幂等：交接单已是 `2已到达` 时返回详情并补跑一次自动入站，不再返回 409；`0待发` 仍返回 409。

全部接口要求在职员工，否则 403。

### 12.4 退回签收

`POST /logistics/waybill/{id}/return/sign`，需营业网点快递员。

运单必须 `biz_status=2`、`status=10`，且 `current_site_id` 为寄件 adcode 覆盖的网点；同时该运单必须落在当前快递员 `status=1` 的派送任务清单中，否则返回 409 `DELIVERY_TASK_STATUS_INVALID`。成功后 `biz_status=3`、`status` 保持 `10`，回写 `waybill_return.completed_at`，写轨迹动作码 10「退回签收」，并把清单行 `result` 置为 `1`。事务提交后给寄件人发送 `RETURN_SIGN_NOTICE` 短信；发送失败只记日志，不影响退回签收。

`GET /logistics/staff/handovers` 返回的交接单带 `direction`，`2` 表示退回交接。

### 12.5 派送任务

网点把本站待派送的正向运单与已到达寄件网点的退回运单，按目标区县分配给快递员，形成任务与清单；快递员在 App 上按任务开始、逐票签收/退回签收/失败、结束。退回签收不再单独成模式，统一在派送任务清单内完成。

数据模型：

- `delivery_task`：`delivery_task_no`（`DT+yyMMdd+6位`，`biz_seq` 新增 `DELIVERY_TASK`）、`site_id`、`courier_staff_id/courier_name/courier_phone`、`area_summary`、`status`（`0待派送 1派送中 2已完成 3已作废`）、`started_at`、`completed_at`、`created_by_name`。
- `delivery_task_item`：`delivery_task_id`、`waybill_id`、`sort_no`、`active`（`1占用 / NULL释放`）、`result`（`NULL未处理 / 1已签收 / 2投递失败 / 3异常跳过`）、`finished_at`。唯一键 `(waybill_id, active)` 保证一票最多被一张任务占用（NULL 可重复）。
- 清单项响应额外返回 `itemType`（`1正向 2退回`，由 `biz_status IN (2,3)` 派生）、`payMethod`（`1寄付 2到付`）与 `requiresReceiverCode`（仅 `biz_status=0` 的寄付票且已生成非空收件码时为 `true`）：App 仅在 `requiresReceiverCode=true` 时要求输入 6 位收件码；到付、历史无码运单与退回票不展示收件码输入。退回票的 `receiverName/receiverPhone/receiverAddress` 返回寄件人（目标人），字段名不变。到付签收仍以 §11 的规则为准。

候选：正向 `status IN (10已入站, 4派送中)`、`biz_status=0`、`exception_status=0`、`current_site_id=本站`、收件 adcode 由本站覆盖；退回 `status=10`、`biz_status=2`、`exception_status=0`、`current_site_id=本站`、寄件 adcode 由本站覆盖；两者均排除 `active=1` 清单占用与 `status=1` 待生效取消。

自动规划：

1. 候选按目标区县分组（退回取 `sender_district`，正向取 `receiver_district`），空区县归“其他”；组按票数降序。
2. 本站在职 `staff_role=1` 快递员按工号排序。
3. 每组分配给当前已分配票数最少的快递员；同一快递员的多个区县合并，`area_summary` 以 ` / ` 连接。
4. 每位快递员一张任务；单任务最多 100 票，超出按目标区县+目标地址顺序拆多张。
5. 清单 `sort_no` 按目标区县、目标地址、运单 ID 排序（退回取寄件区县与寄件详细地址）。
6. 无候选或无在职快递员返回 409 `DELIVERY_TASK_STATUS_INVALID`。

工作台接口：`GET /logistics/workbench/sites/{siteCode}/delivery-couriers`、`GET .../delivery-plan`（只读预览）、`POST .../delivery-tasks`（按当前候选自动生成，无需传分配）、`GET .../delivery-tasks?status=&keyword=&page=&size=`、`GET /logistics/workbench/delivery-tasks/{id}`、`POST /logistics/workbench/delivery-tasks/{id}/void`（仅 `status=0`，`reason` 不落任务表，只写 `workbench_audit_log(action=DELIVERY_TASK_VOID)` 并释放清单占用）。字段与响应见 §19.10。

员工接口：`GET /logistics/staff/delivery-tasks`（当前快递员 `status 0/1`，含 `totalItems/signedItems/failedItems`）、`GET /logistics/staff/delivery-tasks/{id}`、`POST .../{id}/start`、`POST .../{id}/finish`、`POST .../{id}/batch-deliver`（演示）。

开始：任务 `0→1`，写 `started_at`。逐票加锁校验 `current_site_id` 等于快递员网点；正向要求 `status IN (10,4)` 且收件 adcode 覆盖本站，退回要求 `status=10` 且寄件 adcode 覆盖本站。异常或待生效取消的票不再整单拒绝，直接标记 `result=3异常跳过`；其余不满足的票仍整单 409 并返回运单号。清单内正向 `status=10` 的票触发 `START_DELIVERY`（`10→4`），写轨迹动作码 4，到付票复用建到付单；正向 `status=4` 的重派票不重复迁移；退回票不迁移运输阶段，保持 `10`。提交后仅给 `biz_status=0` 的寄付票收件人发送 `RECEIVER_CODE` 短信，短信异步发送，失败只记日志。

签收/失败：复用 §11 的 `deliver` / `deliver/fail` 与 §12.4 的 `return/sign`，均增加任务守卫并回写清单 `result`。正向 `deliver` 要求 `status=4`、无异常且收件覆盖；退回 `return/sign` 要求 `biz_status=2`、`status=10` 且寄件覆盖；`deliver/fail` 按 `biz_status` 分支（正向 `4`、退回 `10`），轨迹 `statusAfter` 取运单实际状态。全部清单项都有结果时任务自动完成并释放占用。

结束：任务 `status=1` 且所有清单行已处理（`result` 非空，或关联运单 `exception_status=1`）时才允许 `1→2`，写 `completed_at` 并释放全部 `active`；已完成时幂等返回详情。正向失败票保持 `4派送中`、退回失败票保持 `10已入站`，供下次重新规划。

一键派送（演示）：`POST /logistics/staff/delivery-tasks/{id}/batch-deliver`。校验任务属于当前快递员且 `status=1`，逐票调用现有 `deliver`（正向，携带运单真实 `receiver_code`）或 `return/sign`（退回）；单票独立事务，单票失败不中断并返回失败明细；`exception_status=1` 的异常票标记 `result=3异常跳过` 并计入 `skipped`，不计失败。全部处理完后自动执行 `finish`。响应 `{deliveryTaskId,signed,skipped,failed,completed,failures[]}`。由 `logistics.delivery.batch-all` 控制，默认开启，生产可置 `false` 关闭。

占用保护：`status=0` 任务中的运单，取消、异常标记、登记丢件返回 409 `DELIVERY_TASK_STATUS_INVALID`，提示“请先作废派送任务”；`status=1` 时运单已是 4，沿用现有派送中规则。统计口径：概览与网点卡的 `deliveryCount`/`deliveryWaybills` 同时包含正向与退回候选，`returnSignCount`/`returnSignWaybills` 字段保留但前端不再展示。

## 13 内部网点与发证

### 13.1 网点列表

`GET /logistics/internal/sites`，返回全部网点，不过滤 `enabled` 与 `site_type`。

```json
[{"siteId":"...","siteCode":"HZ-XH","siteName":"杭州西湖营业网点","siteType":1,"enabled":1}]
```

### 13.2 签发培训凭证

`POST /logistics/internal/staff-trainings`

```json
{"phone":"13900000001","staffRole":1,"siteCode":"HZ-XH"}
```

| 字段 | 必填 | 说明 |
| --- | --- | --- |
| `phone` | 是 | 11 位手机号，用于在 auth 查账号 |
| `staffRole` | 是 | `1快递员 2客服 3司机`，无默认值 |
| `siteCode` | 是 | 网点编码，须存在 |

服务端规则：

1. 调 auth `GET /auth/internal/accounts/by-phone` 取账号与权威姓名
2. 姓名 `realName` 为空 → 422 `REAL_NAME_REQUIRED`
3. 同账号同岗位已有凭证 → 409 `VOUCHER_EXISTS`
4. 凭证码 12 位，字符集去掉 `0/O/1/I`，有效期 7 天
5. `issued_by_staff_name` 固定 `System`

成功后返回 201：

```json
{"staffTrainingId":"...","voucherCode":"A7K2M9QX3B5C","expireAt":"2026-11-19T15:30:00",
 "staffRole":1,"siteCode":"HZ-XH","siteName":"杭州西湖营业网点",
 "traineeName":"张三","traineeAccountId":"..."}
```

错误码：`INVALID_PARAM` 400、`ACCOUNT_NOT_FOUND` 404、`SITE_NOT_FOUND` 404、`REAL_NAME_REQUIRED` 422、`VOUCHER_EXISTS` 409、`AUTH_UNAVAILABLE` 502。

### 13.3 重新激活培训凭证

`POST /logistics/internal/staff-trainings/reactivate`

```json
{"phone":"13900000001","staffRole":1}
```

按手机号 + 岗位定位唯一凭证，重置凭证码与有效期 7 天；旧码立即失效，岗位与网点不变。成功返回 200，结构同 §13.2。

错误码：`ACCOUNT_NOT_FOUND` 404、`VOUCHER_NOT_FOUND` 404、`ALREADY_STAFF` 409、`VOUCHER_EXISTS` 409（新码连续冲突）。

## 14 员工入职

`POST /logistics/staff/apply`，需 `Authorization: Bearer`。

```json
{"voucherCode":"A7K2M9QX3B5C","applyRemark":"希望入职杭州西湖网点"}
```

| 字段 | 必填 | 说明 |
| --- | --- | --- |
| `voucherCode` | 是 | 12 位凭证码，大小写不敏感 |
| `applyRemark` | 否 | ≤255，写入 `staff_apply.apply_remark` |

服务端在同一事务内：

1. 账号已有员工记录 → 409 `ALREADY_STAFF`
2. 凭证不存在 → 404 `VOUCHER_NOT_FOUND`
3. 凭证不合格或 `voucher_expire_at <= now()` → 422 `VOUCHER_EXPIRED`
4. 凭证归属账号与当前账号不一致 → 403 `VOUCHER_ACCOUNT_MISMATCH`
5. 工号 `KD-` + 8 位全局流水
6. 写 `logistics_staff`、`staff_apply`、`approval(status=2)`
7. `staff_training.voucher_expire_at = now()`，使用即失效
8. 调 auth `POST /auth/internal/roles/grant` 授予 `role_id=2`，失败整笔回滚
9. 写 `event_outbox(target_service=1, event_type=1, auth_role_id=2, biz_type=3)`

成功返回 201：

```json
{"staffId":"...","staffNo":"KD-00000001","staffName":"杨浚铠","staffRole":1,
 "siteCode":"HZ-XH","siteName":"杭州西湖营业网点","appliedAt":"2026-11-12T16:10:00"}
```

错误码：`INVALID_PARAM` 400、`ALREADY_STAFF` 409、`VOUCHER_NOT_FOUND` 404、`VOUCHER_EXPIRED` 422、`VOUCHER_ACCOUNT_MISMATCH` 403、`AUTH_UNAVAILABLE` 502。

### 14.1 当前员工身份

`GET /logistics/staff/me`，需 `Authorization: Bearer`。

```json
{"staffId":"...","staffNo":"KD-00000001","staffName":"杨浚铠","staffRole":1,
 "siteId":"...","siteCode":"HZ-XH","siteName":"杭州西湖营业网点","siteType":1}
```

只返回 `enabled=1` 的员工；无记录返回 403 `STAFF_FORBIDDEN`。App 用它决定是否显示“物流”入口。

### 14.2 待揽收列表

`GET /logistics/staff/waybills/pickup?page=1&size=20`，需 `Authorization: Bearer`。

- 只对 `staffRole=1` 且 `siteType=1` 的在职员工开放。
- 按员工所属营业网点过滤：`waybill.sender_adcode` 经 `logistics_site_area` 映射到网点。
- 只返回 `status=1待揽收` 且 `pay_status IN (1已支付, 2无需支付)` 的运单，按创建时间升序。
- `keyword` 可选，模糊匹配运单号、收件人姓名或收件人手机号。
- 响应结构与 `GET /logistics/waybill` 列表一致；`pickupCode` 恒为 `null`。App 列表与核验弹窗均展示运单号；点击卡片打开核验弹窗，弹窗内输入发货码并拍摄身份证，照片 Base64 随核验请求提交。
- 非营业网点快递员返回 403 `STAFF_FORBIDDEN`。
- App 物流页只保留两个模式：揽收、派送任务；退回签收并入派送任务清单，不再单独成模式。

#### 14.2.1 一键揽收（演示隐藏入口）

`POST /logistics/staff/waybills/pickup/all`，需 `Authorization: Bearer`，无请求体。

- 仅 `staffRole=1` 且 `siteType=1` 的在职员工；按员工所属网点取 `status=1`、`pay_status IN (1,2)` 的全部待揽收，单次上限 200。
- 逐票独立事务：`1→2`、写 `picked_at` 与 `current_site_id`、轨迹动作 1；跳过发货码、身份证照片与 `waybill_pickup_evidence`，属演示专用。
- 每票提交后按 `logistics.pickup.auto-inbound-on-pickup` 自动入站，成功时状态为 `10`；单票失败不影响其余票。
- 返回 `{siteCode, siteName, pickedCount, failedCount, picked:[{waybillId, waybillNo, status}], failures:[{waybillNo, message}]}`。
- 由 `logistics.pickup.batch-all`（环境变量 `PICKUP_BATCH_ALL_ENABLED`，默认 `true`）控制，关闭后返回 403。

### 14.3 司机交接单

`GET /logistics/staff/handovers?scope=active&keyword=&page=1&size=20`，需 `Authorization: Bearer`，只对在职 `staffRole=3` 开放。

- `scope=active`（默认）：`status in (0待发, 1在途)`，按创建时间倒序。
- `scope=history`：`status in (2已到达, 3已作废)`，按 `arrived_at`、无到达时间时按 `created_at` 倒序。
- `keyword` 可选，模糊匹配交接单号、线路编码、起点/终点网点名称。
- `page`/`size` 为分页参数，`size` 上限 100；响应仍为数组，按分页切片返回。

```json
[{"handoverId":"...","handoverNo":"HO261116000001","lineCode":"ZL-XM-HL-ZZ",
  "fromSiteId":"...","fromSiteName":"厦门湖里营业网点",
  "toSiteId":"...","toSiteName":"厦门转运中心",
  "status":0,"statusName":"待发车","vehiclePlate":"闽D12345","driverName":"李明",
  "departedAt":null,"arrivedAt":null,"totalItems":1,"loadedItems":0,"items":[]}]
```

`GET /logistics/staff/handovers/{handoverId}` 返回详情，`items` 为清单：

```json
{"handoverId":"...","items":[
  {"waybillId":"...","waybillNo":"FF261116000001","loadedAt":null}]}
```

- 非司机返回 403 `STAFF_FORBIDDEN`。
- 交接单不属于当前司机返回 404 `HANDOVER_NOT_FOUND`。
- 详情不限制交接单状态，已到达（`2`）与已作废（`3`）的历史单也可查看。
- 装车、发车、到达复用 §12 的 `load` / `depart` / `arrive`。
- App 物流 tab：快递员（`staffRole=1` 且营业网点）进入揽收/派送任务页，共两个模式；退回签收并入派送任务清单。司机（`staffRole=3`）进入交接单页。

### 14.4 姓名变更同步

`POST /logistics/internal/staff/name-changed`，内部接口，当前不鉴权。

```json
{"accountId":"...","newName":"杨浚铠"}
```

- 按 `accountId` 更新 `logistics_staff.staff_name` 与全部 `staff_training.trainee_name`。
- 查不到员工或培训记录也返回 200，保证 Outbox 重复投递幂等。
- 不更新 `waybill_pickup_evidence.staff_name`、`issued_by_staff_name` 等历史快照。
- 由 auth 的 `auth_outbox(event_type=1)` 定时投递，失败按 3 次退避后置为已放弃。

### 14.5 工作摘要

`GET /logistics/staff/work-summary`，需 `Authorization: Bearer`。

```json
{"pickupCount":3,"deliveryTaskCount":2,"returnSignCount":1,"activeHandoverCount":0}
```

- `pickupCount`：本网点待揽收票数（与 §14.2 同口径），非营业网点快递员为 0。
- `deliveryTaskCount`：当前员工 `status in (0,1)` 的派送任务数。
- `returnSignCount`：本网点待退回签收票数（与 §12.4 退回签收同口径），非营业网点快递员为 0；退回签收已并入派送任务，App 不再单独展示该指标，字段保留兼容。
- `activeHandoverCount`：当前员工 `status in (0,1)` 的交接单数，司机以外岗位为 0。

## 15 内部支付回写

`POST /logistics/internal/waybills/paid`，内部接口，当前不鉴权。

```json
{"waybillId":"..."}
```

`UPDATE waybill SET pay_status = 1 WHERE waybill_id = ? AND pay_status = 0`，条件更新保证重复投递只生效一次。到付运单 `pay_status=2` 不受影响。

首次回写成功时同事务生成 6 位 `pickup_code` 与 6 位 `receiver_code`；重复投递不覆盖已有码。收件码唯一且不等于发货码；到付 `pay_status=2` 不进入本接口，不生成收件码。

核验揽收接口对 `pay_status=0` 的运单返回 409 `PAYMENT_REQUIRED`。

## 15.1 支付超时收口

`POST /logistics/internal/waybills/payment-timeout`，内部接口，当前不鉴权。
由支付服务 `payment_outbox(event_type=4)` 投递，重复投递幂等。

```json
{"waybillId":"..."}
```

- 只处理 `status=1`、`pay_status=0`、`biz_status=0`、`exception_status=0` 的运单。
- 成功：`biz_status=1`，写 `waybill_cancel`（原因 8「支付超时未支付」）、`approval` 占位与 `waybill_trace(action=8)`。
- 已支付、已取消、异常或非待揽收状态直接返回 200，不改数据。

## 16 物品类别字典

`GET /logistics/item-categories`，公开接口，不鉴权。

返回 `item_category` 中 `enabled=1` 的类别，按 ID 升序：

```json
[{"itemCategoryId":1,"categoryName":"文件证件"},
 {"itemCategoryId":2,"categoryName":"食品"}]
```

App 下单页进入时拉取并动态渲染选项；接口失败时允许不传 `itemCategoryId` 下单（未分类）。

## 17 取消原因字典

`GET /logistics/cancel-reasons`，公开接口，不鉴权。

返回 `cancel_reason` 中 `enabled=1` 的原因，按 ID 升序：

```json
[{"cancelReasonId":1,"reasonName":"用户主动取消（不需要了）"},
 {"cancelReasonId":2,"reasonName":"信息填写错误（地址/电话）"}]
```

App 取消运单时弹窗单选，提交 `cancelReasonId`。

## 18 网点机器入站

### 18.1 查询运单当前网点

`GET /logistics/internal/waybills/{waybillNo}/site`，内部接口，不鉴权。

```json
{"waybillNo":"FF261116000001","status":2,"statusName":"已揽收",
 "siteCode":"XM-HL","siteName":"厦门湖里营业网点","handlerPhone":"13803304779"}
```

- `handlerPhone` 为当前负责该票的交接单司机手机号：优先进行中交接单，其次最近一张已到达交接单；无交接单时为 `null`。

- `statusName` 与运单列表使用同一套状态名称；`status` 为空时返回空字符串，未知状态返回「未知」。
- 运单不存在 → 404 `WAYBILL_NOT_FOUND`。
- 未揽收、`current_site_id` 为空时 `siteCode/siteName` 返回 `null`。
- 已入站（`status=10`）照常返回当前网点。

### 18.2 批量入站

`POST /logistics/internal/site/waybills/inbound`，内部接口，不鉴权，供传送带扫码机或网点系统调用。

```json
{"siteCode":"XM-HL","occurredAt":"2026-11-16T17:30:00",
 "waybillNos":["FF261116000001"]}
```

- `siteCode` 必填，网点不存在 → 404 `SITE_NOT_FOUND`。
- `occurredAt` 可空，为空取当前时间。
- `waybillNos` 非空、自动去重、最多 100，否则 400 `INVALID_PARAM`。
- 逐票独立事务，单票失败不影响同批其他票。

单票规则：

| 当前状态 | 条件 | 结果 |
| --- | --- | --- |
| 2 已揽收 | 存在待生效取消 | 先 `2→10` 入站，再 `CANCEL_EFFECT`：寄件网点 `biz=1`；其他网点 `biz=2`、`direction=2` 并写退回单；取消单置已生效 |
| 2 已揽收 | 无待生效取消 | 置 `10已入站`，`current_site_id` 不变 |
| 3 运输中 | 存在待生效取消，且已到达本站 | 先 `3→10` 入站，再 `CANCEL_EFFECT`（同上）；写退回单与轨迹，取消单置已生效，不写支付事件 |
| 3 运输中 | 无待生效取消，且未装车 | 置 `10已入站`，`current_site_id` 不变 |
| 3 运输中 | 已装车且交接单待发/在途 | 拒绝 `WAYBILL_STATUS_INVALID`：尚未到达，不能入站 |
| 10 已入站 | 同网点，且无已装车未到达的交接单 | 返回 `already=true`，不写轨迹 |
| 其他 `status` 或 `biz_status≠0` | — | 拒绝 `WAYBILL_STATUS_INVALID` |
| 任意 | 单号不存在 | 拒绝 `WAYBILL_NOT_FOUND` |
| 任意 | 跨网点 | 拒绝 `WAYBILL_STATUS_INVALID` |

「已装车」指 `handover_item.loaded_at` 非空且交接单 `status in (0,1)`；只进入清单、尚未装车的票仍视为在网点，重复入站保持幂等。

揽收核验默认会在事务提交后自动入站，正常情况下不会在 `2已揽收` 停留；该状态仅出现在关闭 `logistics.pickup.auto-inbound-on-pickup`、自动入站失败或历史数据中，仍可按本节手工入站。

接受票写轨迹：动作 14「进入网点/转运中心」、`operator_type=1`、`operator_id=null`、`operator_name="系统"`、`logistics_site_id`=入站网点、`occurred_at`=请求时间。命中待生效取消时，额外写动作 8 取消；`accepted.status` 恒为 `10`，`accepted.bizStatus` 为 `1`（寄件网点取消）或 `2`（退回中）。

响应：

```json
{"siteCode":"XM-HL",
 "accepted":[{"waybillNo":"FF261116000001","waybillId":"...","status":10,"bizStatus":0,"already":false}],
 "rejected":[{"waybillNo":"FF000000000000","code":"WAYBILL_NOT_FOUND","message":"运单不存在"}]}
```

## 19 网点工作台

内部接口，当前不鉴权，仅限局域网演示；管理端页面地址 `http://localhost:8082/workbench/`。页面路由不带 `.html` 后缀：`/workbench/` 概览、`/workbench/login` 登录、`/workbench/operation` 网点作业、`/workbench/handovers` 交接单、`/workbench/tools` 系统工具、`/workbench/staff` 员工、`/workbench/vehicles` 车辆、`/workbench/lines` 线路与路由、`/workbench/pricing` 运费规则、`/workbench/insurance` 运输保障、`/workbench/dicts` 字典、`/workbench/waybills` 运单监管、`/workbench/claims` 理赔管理、`/workbench/audit` 审计日志；访问 `/workbench` 302 到 `/workbench/`。

### 19.1 暂存运单

`GET /logistics/internal/sites/{siteCode}/stored-waybills`

返回该网点 `status=10` 的运单，拆成三部分：

- `groups`：仍需下一跳的运单，按线路分组，每组带 `direction`（`1` 正向、`2` 退回）。正向装 `biz=0`、按收件 adcode 路由；退回装 `biz=2`、按寄件 adcode 路由。已封单票带交接单号，无线路票放 `unrouted`。
- `deliveryWaybills`：待生成派送任务的票，同时包含正向到件（收件 adcode 由本站覆盖）与退回票（`biz_status=2`、寄件 adcode 由本站覆盖）；每条带 `bizStatus`，不参与交接单。
- `unrouted`：无下一跳线路的运单。

退回票不再单独返回 `returnSignWaybills`，统一并入 `deliveryWaybills`。

每组带 `resourceSiteIds`，表示该线路可用的司机/车辆当前位置集合；当前只含线路起点网点。

```json
{"siteCode":"XM-HL","siteName":"厦门湖里营业网点",
 "groups":[{"transportLineId":"...","lineCode":"ZL-XM-HL-ZZ","direction":1,
   "toSiteId":"...","toSiteCode":"XM-ZZ","toSiteName":"厦门转运中心",
   "resourceSiteIds":["...XM-HL..."],
   "waybills":[{"waybillId":"...","waybillNo":"FF261116000001",
     "senderName":"屈志飞","senderCity":"厦门市","senderDistrict":"集美区",
     "senderDetailAddr":"...","receiverCity":"杭州市","receiverDistrict":"临平区",
     "itemName":"鼠标","itemWeight":0.05,"status":10,"bizStatus":0,
     "createdAt":"2026-11-16T11:20:00",
     "handoverId":null,"handoverNo":null,"loadedAt":null}]}],
 "deliveryWaybills":[],
 "unrouted":[]}
```

### 19.2 可选司机与车辆

`GET /logistics/internal/handover-resources`

```json
{"drivers":[{"staffId":"...","staffName":"李明","staffPhone":"13803304779",
  "siteId":"...","siteCode":"XM-ZZ","siteName":"厦门转运中心",
  "currentSiteId":"...","currentSiteCode":"XM-ZZ","currentSiteName":"厦门转运中心"}],
 "vehicles":[{"vehicleId":"...","plateNo":"闽D12345","vehicleType":2,
  "loadWeight":5000.000,"siteId":"...","siteCode":"XM-ZZ","siteName":"厦门转运中心",
  "currentSiteId":"...","currentSiteCode":"XM-ZZ","currentSiteName":"厦门转运中心"}]}
```

- 司机只返回在职 `staff_role=3`；车辆只返回 `status=1`。
- `siteId/siteCode/siteName` 是归属网点；`currentSiteId/currentSiteCode/currentSiteName` 是当前位置。
- 已进入 `status in (0,1)` 交接单的司机和车辆不再出现在候选列表。

候选当前位置按线路类型：

| 线路 | 方向 | 可用资源当前位置 |
| --- | --- | --- |
| 全部线路 | — | 线路起点网点 |

回程车（支线允许目的枢纽派车）能力已收窄，恢复条件见待办 `F-20`。

### 19.3 批量建待发交接单

`POST /logistics/internal/sites/{siteCode}/handovers`

```json
{"assignments":[
  {"transportLineId":"...","driverStaffId":"...","vehicleId":"...","direction":1}
]}
```

- 每条线路独立事务；线路起点必须是该网点，司机必须是在职司机，车辆必须启用。
- 司机/车辆当前位置必须在上表的候选网点内，且不能已在其他 `status in (0,1)` 交接单中。
- 同一线路同一方向只能提交一次。
- `direction` 可选，`1` 正向（默认）、`2` 退回。
- 只生成 `status=0待发` 交接单与冻结清单，**不装车、不发车**。
- 没有可装运单的线路返回失败结果，不影响其他线路。

```json
{"siteCode":"XM-HL","results":[
  {"transportLineId":"...","lineCode":"ZL-XM-HL-ZZ","handoverId":"...",
   "handoverNo":"HO...","waybillCount":1,"success":true,"message":null}]}
```

### 19.4 演示工具：司机车辆复位

`POST /logistics/internal/demo/locations/reset?dryRun=true`

- `dryRun=true` 只预览，不更新；`false` 执行更新。
- 司机范围：`staff_role=3` 全部人员，包含停用/离职；车辆范围：全部车辆。
- 只处理当前位置与归属网点不一致的资源；已在归属网点的不返回。
- 被 `handover.status in (0,1)` 占用的资源放入 `driversSkipped` / `vehiclesSkipped`，不更新。
- 执行时 UPDATE 自带 `NOT EXISTS` 条件，避免预览后新建交接单被误复位。

```json
{"dryRun":true,"driverResetCount":0,"vehicleResetCount":0,
 "driversToReset":[{"staffId":"...","staffNo":"KD-...","staffName":"王强",
   "staffPhone":"13292197692","siteCode":"HZ-ZZ","siteName":"杭州转运中心",
   "currentSiteCode":"XM-ZZ","currentSiteName":"厦门转运中心"}],
 "driversSkipped":[],"vehiclesToReset":[],"vehiclesSkipped":[]}
```

### 19.5 管理端登录与会话

管理端前缀 `/logistics/workbench/**`。`session/login` 与 `session/refresh` 公开；其余需 `Authorization: Bearer <accessToken>`，且令牌手机号在 `logistics.workbench.admin-phones` 白名单内，否则 403 `ADMIN_FORBIDDEN`。

`POST /logistics/workbench/session/login`

```json
{"phone":"13606666666","password":"..."}
```

成功返回：

```json
{"accessToken":"...","accessExpiresAt":"2026-12-03T11:00:00+08:00",
 "phone":"13606666666","realName":"屈志飞"}
```

同时 `Set-Cookie: wb_refresh=<token>; Path=/logistics/workbench; HttpOnly; SameSite=Lax; Max-Age=604800`。服务端先转调 auth 登录，再用 `/auth/internal/verify` 取完整手机号比对白名单。

`POST /logistics/workbench/session/refresh`：读取 `wb_refresh`，返回新的 `accessToken` 与 `accessExpiresAt`；auth 顺延 refresh 时同步刷新 Cookie。

`POST /logistics/workbench/session/logout`：清 Cookie 并通知 auth 注销。

`GET /logistics/workbench/session/me`

```json
{"phone":"13606666666","realName":"屈志飞"}
```

### 19.6 概览

`GET /logistics/workbench/dashboard?siteCode=`

`siteCode` 可选。不传或为空返回全网汇总；传启用网点编码时只统计该网点，网点不存在或已停用返回 404 `NOT_FOUND`。

```json
{"date":"2026-12-07",
 "metrics":{"todayInbound":0,"todayDeparted":0,"pendingHandovers":2,"transitHandovers":0,
   "storedWaybills":3,"deliveryWaybills":1,"returnSignWaybills":0,"exceptionWaybills":0,
   "claimPending":0,"claimWaitPayout":0,"claimPaidAmount":0,"activeInsurance":0,
   "pendingHandoverWaybills":2,"sealedHandoverWaybills":1},
 "sites":[{"siteCode":"XM-HL","siteName":"厦门湖里营业网点",
   "storedCount":3,"deliveryCount":0,"returnSignCount":0,
   "pendingHandoverCount":1,"transitHandoverCount":0,
   "pendingCount":2,"sealedCount":1}],
 "recentHandovers":[]}
```

口径（未传 `siteCode` 为全网，传入时按该网点）：

- 今日入站：轨迹动作 2，`occurred_at >= 今天`；单网点按 `waybill_trace.logistics_site_id`。
- 今日发车：`handover.departed_at >= 今天`；单网点按 `from_site_id`。
- 待发/在途交接单：`status=0/1`；单网点按 `from_site_id`。
- 暂存/待派送/待退回签收：与 §19.1 同源；暂存不含本站待派送；单网点按 `waybill.current_site_id`。`deliveryWaybills`/`deliveryCount` 同时包含正向到件与退回票（`status=10`、`biz_status=2`、寄件 adcode 由本站覆盖）；`returnSignWaybills`/`returnSignCount` 字段保留但前端不再展示。
- 暂存拆分：`pendingCount`/`pendingHandoverWaybills` 只算未进入活跃交接单（`status in (0,1)`）的票；`sealedCount`/`sealedHandoverWaybills` 只算已进入活跃交接单的票；`storedCount`/`storedWaybills` 仍为两者之和。
- 暂存与待交接包含正向和返途：正向 `status=10`、`biz_status=0`、`exception_status=0` 且收件 adcode 未被当前网点覆盖；返途 `status=10`、`biz_status=2` 且寄件 adcode 未被当前网点覆盖。已到寄件网点的返途票同时计入 `returnSignCount` 与 `deliveryCount`，进入派送任务候选，不进入交接。
- 异常运单：`exception_status=1`；单网点按 `current_site_id`。
- 理赔与保障：关联 `waybill`，单网点按 `waybill.current_site_id` 归属。
- `sites` 始终返回全部启用网点，供前端下拉；前端按选中网点过滤表格。

### 19.7 交接单监管

`GET /logistics/workbench/handovers?siteCode=&status=&direction=&keyword=&from=&to=&page=1&size=20`

- `status`：`0待发 1在途 2已到达`；`direction`：`1正向 2退回`；`keyword` 匹配单号/司机/车牌；`from`/`to` 为创建日期（`yyyy-MM-dd`）。
- `size` 上限 100。

```json
{"items":[{"handoverId":"...","handoverNo":"HO261201000001","lineCode":"ZL-XM-HL-ZZ",
  "direction":1,"fromSiteCode":"XM-HL","fromSiteName":"厦门湖里营业网点",
  "toSiteCode":"XM-ZZ","toSiteName":"厦门转运中心","driverName":"司机八号",
  "driverStaffId":"...","driverStaffNo":"KD-00000008","driverPhone":"138****0008",
  "driverSiteCode":"XM-HL","driverSiteName":"厦门湖里营业网点",
  "driverCurrentSiteCode":"XM-ZZ","driverCurrentSiteName":"厦门转运中心",
  "vehiclePlate":"闽D34567","status":0,"transitHours":2,"totalItems":1,"loadedItems":1,
  "createdAt":"2026-12-01T10:15:14","departedAt":null,"arrivedAt":null,
  "overdue":true,"overdueMinutes":1368}],
 "total":25,"page":1,"size":20}
```

超时：`status=0` 且创建超过 `pending-timeout-hours`（默认 2h）；`status=1` 且发车超过线路 `transit_hours`。超时返回 `overdue=true` 与超时分钟数。

`GET /logistics/workbench/handovers/{handoverId}`：在列表字段基础上追加 `items`，每项为 `{waybillId,waybillNo,loadedAt,loaded}`。列表与详情均返回司机基本信息字段（`driverStaffId`、`driverStaffNo`、`driverPhone`、归属与当前网点），供工作台点击司机姓名查看；历史单司机已删除时这些字段为空。

### 19.8 管理端网点作业

以下接口字段与 §19.1-§19.3 一致，仅前缀改为 `/logistics/workbench` 并需要管理员鉴权：

- `GET /logistics/workbench/sites`
- `GET /logistics/workbench/sites/{siteCode}/stored-waybills`
- `GET /logistics/workbench/handover-resources`
- `POST /logistics/workbench/sites/{siteCode}/handovers`

建单成功写 `workbench_audit_log(action=HANDOVER_CREATE)`；旧 `/logistics/internal/**` 保持不鉴权，供脚本与演示工具调用。

### 19.9 管理端主数据、规则与监管

页面路由（无 `.html`）：`/workbench/accounts`、`/workbench/staff`、`/workbench/vehicles`、`/workbench/lines`、`/workbench/pricing`、`/workbench/dicts`、`/workbench/waybills`、`/workbench/audit`。

通用约定：

- 列表统一 `{items,total,page,size}`，`page` 从 1 开始，`size` 上限 100。
- 不做物理删除，只用 `enabled`/`status` 启停。
- 所有写操作写 `workbench_audit_log`；动作前缀为 `STAFF_*`、`VEHICLE_*`、`LINE_*`、`ROUTE_*`、`PRICE_RULE_*`、`INSURANCE_RULE_*`、`DICT_*`、`WAYBILL_EXCEPTION_RESOLVE`、`HANDOVER_VOID`。
- 网点管理（新增/编辑/停用、责任区、高德地址接入）仍延后，不在本组接口内。
- 运单详情 `GET /logistics/workbench/waybills/{waybillId}` 返回 `pickupCode`、`receiverCode`，仅管理员演示查看；列表 `GET /logistics/workbench/waybills` 不返回这两个字段，也不进入 App 或公开接口。

关键校验：

| 对象 | 规则 |
| --- | --- |
| 员工 | 角色 1/2/3，归属网点存在；离职 `enabled=0,left_at=NOW()`，复职清 `left_at` 并重置 `hired_at` |
| 车辆 | 车牌唯一、类型 1/2/3、载重>0、网点存在；有活跃交接单时禁止改归属 |
| 线路 | 编码唯一；支线一端营业网点一端转运中心，干线两端转运中心；时效>0；起终点不同 |
| 路由 | 前缀 2/4/6 位数字；线路存在且启用；线路起点=当前网点；同网点+前缀唯一 |
| 运费规则 | 同寄收关系只允许一条启用；新增/启用会停用同关系旧规则 |
| 保障套餐 | 套餐名唯一；保额、保费均 > 0；停用后不可下单选购，已投保运单按快照保留 |
| 理赔 | 仅已支付、业务正常且有丢失/破损异常的运单可申请；有保障允许丢失/破损/短少，无保障仅允许丢失；同运单同时只能有一张进行中或已赔付理赔；核定金额 ≤ `min(索赔金额, 赔付上限)`；有理赔时禁止取消/退回 |
| 保障退保 | 取消/退回生效时保障单由 `1保障中` 置 `2已退保`；已理赔的保障单不受影响 |
| 字典 | 名称非空且同类不重复；四类字典由 `type` 白名单映射 |
| 运单解除异常 | 必须存在未解除异常记录；轨迹动作 13，操作者记为管理员 |
| 交接单作废 | 仅 `status=0` 且无任何已装车票；置 `status=3 已作废`，不删行 |

`V24__handover_void.sql` 把 `handover.status` 扩展为 `0待发 1在途 2已到达 3已作废`；原有活跃查询均按 `status in (0,1)`，作废后自动释放司机、车辆与冻结运单。

### 19.10 管理端派送任务

`GET /logistics/workbench/sites/{siteCode}/delivery-couriers`

```json
[{"staffId":"...","staffNo":"KD-00000001","staffName":"李强","staffPhone":"13900000001"}]
```

`GET /logistics/workbench/sites/{siteCode}/delivery-plan`（只读预览，不落库、不占用运单）

```json
{"siteCode":"HZ-XH","totalItems":12,
 "tasks":[{"courierStaffId":"...","courierName":"李强","areaSummary":"西湖区 / 上城区",
   "itemCount":5,"waybills":[{"waybillId":"...","waybillNo":"FF...","itemType":1,"receiverDistrict":"西湖区"}]}]}
```

`POST /logistics/workbench/sites/{siteCode}/delivery-tasks`：按当前候选重新规划并落库，无需请求体；无候选或无在职快递员返回 409 `DELIVERY_TASK_STATUS_INVALID`；并发被其他任务占用时整笔回滚并返回 409。

```json
{"siteCode":"HZ-XH","results":[{"deliveryTaskId":"...","deliveryTaskNo":"DT261207000001",
  "courierName":"李强","itemCount":5,"success":true,"message":null}]}
```

`GET /logistics/workbench/sites/{siteCode}/delivery-tasks?status=&keyword=&page=1&size=10`：`status` 可选（0/1/2/3），`keyword` 匹配任务号/快递员/区县汇总，`size` 上限 100。

```json
{"items":[{"deliveryTaskId":"...","deliveryTaskNo":"DT261207000001","siteCode":"HZ-XH",
  "courierStaffId":"...","courierName":"李强","courierPhone":"13900000001",
  "areaSummary":"西湖区 / 上城区","status":1,"statusName":"派送中",
  "totalItems":5,"signedItems":2,"failedItems":1,
  "createdAt":"2026-12-07T09:00:00","startedAt":"2026-12-07T09:10:00","completedAt":null,
  "items":null}],
 "total":1,"page":1,"size":10}
```

`GET /logistics/workbench/delivery-tasks/{deliveryTaskId}`：在列表字段上追加 `items`，每项为 `{waybillId,waybillNo,sortNo,itemType,receiverName,receiverPhone,receiverAddress,itemName,itemWeight,payMethod,requiresReceiverCode,result,resultName,finishedAt}`；`itemType` 为 `1正向 2退回`，退回票的 `receiverName/receiverPhone/receiverAddress` 返回寄件人（目标人），`result` 为 `null待处理 / 1已签收 / 2投递失败`。

`POST /logistics/workbench/delivery-tasks/{deliveryTaskId}/void`

```json
{"reason":"快递员临时调班"}
```

仅 `status=0待派送` 可作废，置 `status=3已作废` 并释放清单占用，运单回到候选池；`reason` 写入 `workbench_audit_log(action=DELIVERY_TASK_VOID)`，不落任务表。

### 19.11 管理端账号总览

页面路由 `/workbench/accounts`，只读，不修改账号状态、不写审计。

`GET /logistics/workbench/accounts?page=1&size=20`

- 需管理员 Bearer；`page` 从 1 开始，`size` 默认 20、上限 100。
- 转调 auth `GET /auth/internal/accounts`，账号状态与姓名以 auth 为准。
- auth 不可用或返回异常时映射为 502 `AUTH_UNAVAILABLE`。

```json
{"items":[{"accountId":"...","phone":"13800000000","status":1,
  "realName":"张三","roles":["收寄用户","物流员工"],
  "createdAt":"2026-12-07T10:15:14"}],
 "total":128,"page":1,"size":20}
```

- `status`：1 正常 / 2 冻结 / 3 注销；`realName` 可为 `null`。
- `roles` 为角色名称数组，多角色按角色码升序；无角色为空数组，前端显示「—」。
- 前端在页面标题旁展示 `total`，列表按注册时间倒序。
- 本页只提供“系统内注册账号总数与明细”，冻结/解冻、注销、角色编辑、重置密码均不在本期范围。

## 20 手机号短信可达性

`GET /logistics/phone/registered?phone=13800138000`

用途：判断号码能否收到短信。注册账号的手机号必经验证码，无需查询；收件人可能是站外用户、只能靠短信通知，故下单前用它确认可达性。

入参：

| 字段 | 类型 | 必填 | 说明 |
| --- | --- | --- | --- |
| `phone` | String | 是 | 11 位中国大陆手机号 |

出参：

| 字段 | 类型 | 说明 |
| --- | --- | --- |
| `phone` | String | 归一化（trim 后）的手机号 |
| `registered` | Boolean | 是否已在短信沙盒登记 |

错误：

| HTTP | code | 场景 |
| --- | --- | --- |
| 400 | `INVALID_PARAM` | 手机号缺失或格式不正确 |
| 401 | `UNAUTHORIZED` | 未登录或令牌失效 |
| 502 | `SMS_UNAVAILABLE` | sms-server 不可用或返回异常 |

`registered=false` 仍返回 200，由调用方决定是否阻断。当前 APP 在「填写收件地址」页点确认时阻断并提示；寄件人页不调用。

## 22 内部接口鉴权与工作台工具代理（D-128）

### 22.1 内部接口鉴权

- 范围：`/logistics/internal/**` 全部接口。
- 请求头：`X-Internal-Token: <token>`，值取 `LOGISTICS_INTERNAL_TOKEN`，未配置时默认 `fish-internal-dev`。
- 缺失或错误返回 401，code `INTERNAL_TOKEN_INVALID`。
- 调用方：payment（支付回写、超时关单）、auth（姓名变更）已默认携带。

### 22.2 工作台工具代理

管理台系统工具不再直连内部接口，统一走以下接口（需管理员 Bearer）：

| 方法 | 路径 | 入参 | 说明 |
| --- | --- | --- | --- |
| GET | `/logistics/workbench/tools/waybill-site?waybillNo=` | 运单号 | 查询运单当前网点 |
| POST | `/logistics/workbench/tools/inbound` | `{waybillNo}` | 模拟网点入站 |
| POST | `/logistics/workbench/tools/training-voucher` | `{phone, staffRole, siteNo}` | 生成培训凭证 |
| POST | `/logistics/workbench/tools/reset-locations?dryRun=` | - | 复位空闲司机与车辆 |
| POST | `/logistics/workbench/tools/receiver-code/reset` | `{waybillNo}` | 重置该运单收件码错误次数与 30 分钟锁定；写审计 `TOOL_RECEIVER_CODE_RESET` |
| POST | `/logistics/workbench/tools/batch-orders` | `{count, route}` | 以当前管理员账号连续下单并模拟支付，`count` 1–30；`route` 可选：`LINPING` 临平线（默认，收件 330113 落 HZ-GS）/ `GONGSHU` 拱墅线（收件 330105 落 HZ-GS）/ `XIHU` 西湖线（收件 330106 落 HZ-XH） |

上述接口均写审计：`TOOL_INBOUND`、`TOOL_VOUCHER`、`TOOL_RESET`、`TOOL_BATCH_ORDER`。

`batch-orders` 返回 `{requested, successCount, items:[{index, waybillId, waybillNo, paymentNo, amount, payStatus}], failures:[{index, waybillNo, stage, message}]}`；单笔失败不回滚已成功的单。

### 22.3 交接单作废

`POST /logistics/workbench/handovers/{id}/void` 请求体新增必填 `reason`（1–100 字），原固定文案不再使用。

## 23 智能下单对话

`POST /logistics/ai/orders/chat`，需 `Authorization: Bearer`。无服务端会话：客户端每轮携带最近消息与当前草稿，服务端每轮重新校验；只做信息收集与校验，不创建运单、不支付。

### 23.1 入参

| 字段 | 类型 | 必填 | 说明 |
| --- | --- | --- | --- |
| `messages` | Array | 是 | 最近对话，最多 12 条；每条 `{role, content}`，role 仅 `user`/`assistant`，单条 ≤500 字 |
| `draft` | Object | 否 | 上一轮返回的草稿，客户端原样回传；服务端不信任，所有字段重新校验 |
| `selection` | Object | 否 | 用户点选候选；有值时本轮不调用 DeepSeek |

`draft.sender` / `draft.receiver`：`{contactName, contactPhone, addressText, poi}`；`poi` 为高德 POI `{poiId, poiName, adcode, province, city, district, address, lng, lat}`。`draft` 其余字段：`itemName`、`categoryId`、`categoryName`、`weightKg`、`remark`。

`selection`：地址候选 `{field:"sender"|"receiver", poiId}`；类别候选 `{field:"category", categoryId}`。

### 23.2 出参

| 字段 | 类型 | 说明 |
| --- | --- | --- |
| `assistantMessage` | String | 可直接展示的追问/校验结果/报价文案 |
| `draft` | Object | 合并后的草稿，含已验证 `poi` 与规范化类别 |
| `missing` | Array | 仍缺失字段的中文名 |
| `issues` | Array | 业务问题 `{field, code, message}` |
| `options` | Array | 候选 `{field, poiId, categoryId, label, address}` |
| `quote` | Object | 运费试算 `{freightAmount, totalAmount, relationId}`，未通过时为空 |
| `ready` | Boolean | `missing`/`issues` 为空且 `quote` 非空才为 true；App 据此显示「去确认下单」 |

### 23.3 校验规则

- DeepSeek 只抽取字段，不判断地址可送达、不计算运费；模型返回非法 JSON 时返回 `AI_PARSE_FAILED`。
- 地址：`poiId` 经高德 `v3/place/detail` 复核；仅地址文本时用 `v3/place/text` 搜索，0 结果追问补全，多结果返回 `options` 由用户点选，不自动取第一条。
- 手机号：`^1[3-9]\d{9}$`；重量：0.001–1000 kg；类别：`item_category` 启用项白名单。
- 运费：`PriceQuoteService` 试算，无规则/超区分别返回 `PRICE_RULE_MISSING`、`DELIVERY_AREA_UNCOVERED` 对应 issue。
- 限流：单账号每分钟 10 次；消息超过 12 条或单条超过 500 字返回 `AI_INPUT_TOO_LONG`。
- 密钥只在服务端 `DEEPSEEK_API_KEY`，不随响应下发；日志只记录账号与计数，不记录姓名/电话/地址。

错误码：`AI_UNAVAILABLE` 502（未配置密钥或上游异常）、`AI_PARSE_FAILED` 502、`AI_RATE_LIMITED` 429、`AI_INPUT_TOO_LONG` 400、`INVALID_PARAM` 400。

示例：

```json
// 请求
{"messages":[{"role":"user","content":"寄件人张三 13800138000 杭州市余杭区文一西路969号，收件人李四 13900139000 北京市海淀区中关村大街1号，寄文件2公斤"}],"draft":null,"selection":null}
// 响应（地址多候选）
{"assistantMessage":"地址存在多个候选，请点选最准确的一个。","draft":{"sender":{"contactName":"张三","contactPhone":"13800138000","addressText":"杭州市余杭区文一西路969号","poi":null},"receiver":{"contactName":"李四","contactPhone":"13900139000","addressText":"北京市海淀区中关村大街1号","poi":null}},"missing":[],"issues":[{"field":"sender","code":"ADDRESS_AMBIGUOUS","message":"寄件地址有多个候选，请点选最准确的一个"}],"options":[{"field":"sender","poiId":"B0FF...","categoryId":null,"label":"阿里巴巴西溪园区","address":"浙江省杭州市余杭区文一西路969号"}],"quote":null,"ready":false}
```

