-- agent docs dump (2026-12-17T19:05:51)
PRAGMA foreign_keys=OFF;
BEGIN TRANSACTION;
DROP TABLE IF EXISTS doc;
DROP TABLE IF EXISTS section;
DROP TABLE IF EXISTS link;
DROP TABLE IF EXISTS rev;
CREATE TABLE IF NOT EXISTS doc (
  id TEXT PRIMARY KEY,
  kind TEXT NOT NULL CHECK(kind IN ('decision','todo','spec','manual','draft','archive')),
  title TEXT NOT NULL,
  status TEXT NOT NULL CHECK(status IN ('生效','待办','搁置','已废弃','已删除')),
  seq INTEGER,
  created TEXT NOT NULL,
  updated TEXT NOT NULL,
  supersedes TEXT,
  deleted_at TEXT,
  anchor TEXT,
  verify TEXT
);
CREATE TABLE IF NOT EXISTS section (
  doc_id TEXT NOT NULL, seq INTEGER NOT NULL, kind TEXT NOT NULL,
  heading TEXT, body TEXT NOT NULL, PRIMARY KEY(doc_id, seq)
);
CREATE TABLE IF NOT EXISTS link (
  from_id TEXT NOT NULL, to_id TEXT NOT NULL,
  rel TEXT NOT NULL CHECK(rel IN ('cites','supersedes','blocks','part_of','implements')),
  PRIMARY KEY(from_id, to_id, rel)
);
CREATE TABLE IF NOT EXISTS rev (
  doc_id TEXT NOT NULL, rev INTEGER NOT NULL, ts TEXT NOT NULL,
  op TEXT NOT NULL, payload TEXT NOT NULL, PRIMARY KEY(doc_id, rev)
);
CREATE TABLE IF NOT EXISTS check_result (
  run_at TEXT NOT NULL, rule TEXT NOT NULL, target TEXT,
  ok INTEGER NOT NULL, detail TEXT
);
INSERT INTO doc(id,kind,title,status,seq,created,updated,supersedes,deleted_at,anchor,verify) VALUES('D-001','decision','失败响应使用 ProblemDetail，不引入 Result 壳','生效',1,'2026-12-17','2026-12-17',NULL,NULL,NULL,NULL);
INSERT INTO doc(id,kind,title,status,seq,created,updated,supersedes,deleted_at,anchor,verify) VALUES('D-002','decision','密码使用 BCrypt 哈希','生效',2,'2026-12-17','2026-12-17',NULL,NULL,NULL,NULL);
INSERT INTO doc(id,kind,title,status,seq,created,updated,supersedes,deleted_at,anchor,verify) VALUES('D-003','decision','手机号作为唯一登录标识','生效',3,'2026-12-17','2026-12-17',NULL,NULL,NULL,NULL);
INSERT INTO doc(id,kind,title,status,seq,created,updated,supersedes,deleted_at,anchor,verify) VALUES('D-004','decision','角色拆成关联表，永久授予','生效',4,'2026-12-17','2026-12-17',NULL,NULL,NULL,NULL);
INSERT INTO doc(id,kind,title,status,seq,created,updated,supersedes,deleted_at,anchor,verify) VALUES('D-005','decision','一次登录一行会话','生效',5,'2026-12-17','2026-12-17',NULL,NULL,NULL,NULL);
INSERT INTO doc(id,kind,title,status,seq,created,updated,supersedes,deleted_at,anchor,verify) VALUES('D-006','decision','refresh token 只存哈希','生效',6,'2026-12-17','2026-12-17',NULL,NULL,NULL,NULL);
INSERT INTO doc(id,kind,title,status,seq,created,updated,supersedes,deleted_at,anchor,verify) VALUES('D-007','decision','短期令牌放 Redis','生效',7,'2026-12-17','2026-12-17',NULL,NULL,NULL,NULL);
INSERT INTO doc(id,kind,title,status,seq,created,updated,supersedes,deleted_at,anchor,verify) VALUES('D-008','decision','环境变量由 spring.config.import 加载','生效',8,'2026-12-17','2026-12-17',NULL,NULL,NULL,NULL);
INSERT INTO doc(id,kind,title,status,seq,created,updated,supersedes,deleted_at,anchor,verify) VALUES('D-009','decision','异常包命名为 exp','生效',9,'2026-12-17','2026-12-17',NULL,NULL,NULL,NULL);
INSERT INTO doc(id,kind,title,status,seq,created,updated,supersedes,deleted_at,anchor,verify) VALUES('D-010','decision','会话设备信息暂不做','生效',10,'2026-12-17','2026-12-17',NULL,NULL,NULL,NULL);
INSERT INTO doc(id,kind,title,status,seq,created,updated,supersedes,deleted_at,anchor,verify) VALUES('D-011','decision','文档按职能分层','生效',11,'2026-12-17','2026-12-17',NULL,NULL,NULL,NULL);
INSERT INTO doc(id,kind,title,status,seq,created,updated,supersedes,deleted_at,anchor,verify) VALUES('D-012','decision','仓库忽略策略：env 不入库，.idea 共享','生效',12,'2026-12-17','2026-12-17',NULL,NULL,NULL,NULL);
INSERT INTO doc(id,kind,title,status,seq,created,updated,supersedes,deleted_at,anchor,verify) VALUES('D-013','decision','环境文件统一按仓库根解析','生效',13,'2026-12-17','2026-12-17',NULL,NULL,NULL,NULL);
INSERT INTO doc(id,kind,title,status,seq,created,updated,supersedes,deleted_at,anchor,verify) VALUES('D-014','decision','安卓登录页首版为纯前端占位','生效',14,'2026-12-17','2026-12-17',NULL,NULL,NULL,NULL);
INSERT INTO doc(id,kind,title,status,seq,created,updated,supersedes,deleted_at,anchor,verify) VALUES('D-015','decision','登录响应统一，短信错误码沿用库表词表','生效',15,'2026-12-17','2026-12-17',NULL,NULL,NULL,NULL);
INSERT INTO doc(id,kind,title,status,seq,created,updated,supersedes,deleted_at,anchor,verify) VALUES('D-016','decision','App 图标直接使用 fish-logo 原图','生效',16,'2026-12-17','2026-12-17',NULL,NULL,NULL,NULL);
INSERT INTO doc(id,kind,title,status,seq,created,updated,supersedes,deleted_at,anchor,verify) VALUES('D-017','decision','认证页采用浅色渐变 + 白色卡片，主题固定 Light','生效',17,'2026-12-17','2026-12-17',NULL,NULL,NULL,NULL);
INSERT INTO doc(id,kind,title,status,seq,created,updated,supersedes,deleted_at,anchor,verify) VALUES('D-018','decision','认证服务地址运行时可配，无默认值','生效',18,'2026-12-17','2026-12-17',NULL,NULL,NULL,NULL);
INSERT INTO doc(id,kind,title,status,seq,created,updated,supersedes,deleted_at,anchor,verify) VALUES('D-019','decision','待办按模块拆分，`待办.md` 只做索引','生效',19,'2026-12-17','2026-12-17',NULL,NULL,NULL,NULL);
INSERT INTO doc(id,kind,title,status,seq,created,updated,supersedes,deleted_at,anchor,verify) VALUES('D-020','decision','安卓 release 签名自建证书，密码不入库','生效',20,'2026-12-17','2026-12-17',NULL,NULL,NULL,NULL);
INSERT INTO doc(id,kind,title,status,seq,created,updated,supersedes,deleted_at,anchor,verify) VALUES('D-021','decision','寄收点按三层存储，坐标统一 GCJ-02，文本地址为权威','生效',21,'2026-12-17','2026-12-17',NULL,NULL,NULL,NULL);
INSERT INTO doc(id,kind,title,status,seq,created,updated,supersedes,deleted_at,anchor,verify) VALUES('D-022','decision','地址拆「地理缓存 + 用户地址簿」两张表，`poi_id` 作缓存键','生效',22,'2026-12-17','2026-12-17',NULL,NULL,NULL,NULL);
INSERT INTO doc(id,kind,title,status,seq,created,updated,supersedes,deleted_at,anchor,verify) VALUES('D-023','decision','地址两张表落地修正','生效',23,'2026-12-17','2026-12-17',NULL,NULL,NULL,NULL);
INSERT INTO doc(id,kind,title,status,seq,created,updated,supersedes,deleted_at,anchor,verify) VALUES('D-024','decision','支付终止：业务终止事件 + 复活原单','生效',24,'2026-12-17','2026-12-17',NULL,NULL,NULL,NULL);
INSERT INTO doc(id,kind,title,status,seq,created,updated,supersedes,deleted_at,anchor,verify) VALUES('D-025','decision','入职申请即审','生效',25,'2026-12-17','2026-12-17',NULL,NULL,NULL,NULL);
INSERT INTO doc(id,kind,title,status,seq,created,updated,supersedes,deleted_at,anchor,verify) VALUES('D-026','decision','撤并事务与退回交接单边界','生效',26,'2026-12-17','2026-12-17',NULL,NULL,NULL,NULL);
INSERT INTO doc(id,kind,title,status,seq,created,updated,supersedes,deleted_at,anchor,verify) VALUES('D-027','decision','运费试算接口口径','生效',27,'2026-12-17','2026-12-17',NULL,NULL,NULL,NULL);
INSERT INTO doc(id,kind,title,status,seq,created,updated,supersedes,deleted_at,anchor,verify) VALUES('D-028','decision','地址模块落地口径','生效',28,'2026-12-17','2026-12-17',NULL,NULL,NULL,NULL);
INSERT INTO doc(id,kind,title,status,seq,created,updated,supersedes,deleted_at,anchor,verify) VALUES('D-029','decision','对外单号统一由数据库序列表生成','生效',29,'2026-12-17','2026-12-17',NULL,NULL,NULL,NULL);
INSERT INTO doc(id,kind,title,status,seq,created,updated,supersedes,deleted_at,anchor,verify) VALUES('D-030','decision','交接单待发状态、运单网点快照与签收字段','生效',30,'2026-12-17','2026-12-17',NULL,NULL,NULL,NULL);
INSERT INTO doc(id,kind,title,status,seq,created,updated,supersedes,deleted_at,anchor,verify) VALUES('D-031','decision','支付建单与模拟支付口径（5-1）','生效',31,'2026-12-17','2026-12-17',NULL,NULL,NULL,NULL);
INSERT INTO doc(id,kind,title,status,seq,created,updated,supersedes,deleted_at,anchor,verify) VALUES('D-032','decision','支付宝沙箱接入与模拟渠道对齐（5-2）','生效',32,'2026-12-17','2026-12-17',NULL,NULL,NULL,NULL);
INSERT INTO doc(id,kind,title,status,seq,created,updated,supersedes,deleted_at,anchor,verify) VALUES('D-033','decision','service 包拆分 support 与 routing','生效',33,'2026-12-17','2026-12-17',NULL,NULL,NULL,NULL);
INSERT INTO doc(id,kind,title,status,seq,created,updated,supersedes,deleted_at,anchor,verify) VALUES('D-034','decision','短信发送收敛到 sms-server','生效',34,'2026-12-17','2026-12-17',NULL,NULL,NULL,NULL);
INSERT INTO doc(id,kind,title,status,seq,created,updated,supersedes,deleted_at,anchor,verify) VALUES('D-035','decision','跨服务 DTO 收进 xxx-api 模块，对外模型改 VO','生效',35,'2026-12-17','2026-12-17',NULL,NULL,NULL,NULL);
INSERT INTO doc(id,kind,title,status,seq,created,updated,supersedes,deleted_at,anchor,verify) VALUES('D-036','decision','业务终止事件走手动投递，退款在支付服务内闭环','生效',36,'2026-12-17','2026-12-17',NULL,NULL,NULL,NULL);
INSERT INTO doc(id,kind,title,status,seq,created,updated,supersedes,deleted_at,anchor,verify) VALUES('D-037','decision','当前阶段只做一条主闭环','生效',37,'2026-12-17','2026-12-17',NULL,NULL,NULL,NULL);
INSERT INTO doc(id,kind,title,status,seq,created,updated,supersedes,deleted_at,anchor,verify) VALUES('D-038','decision','员工数据由 App 注册产生，不使用 SQL 种子','生效',38,'2026-12-17','2026-12-17',NULL,NULL,NULL,NULL);
INSERT INTO doc(id,kind,title,status,seq,created,updated,supersedes,deleted_at,anchor,verify) VALUES('D-039','decision','培训凭证按岗位签发','生效',39,'2026-12-17','2026-12-17',NULL,NULL,NULL,NULL);
INSERT INTO doc(id,kind,title,status,seq,created,updated,supersedes,deleted_at,anchor,verify) VALUES('D-040','decision','姓名以 auth 为唯一权威','生效',40,'2026-12-17','2026-12-17',NULL,NULL,NULL,NULL);
INSERT INTO doc(id,kind,title,status,seq,created,updated,supersedes,deleted_at,anchor,verify) VALUES('D-041','decision','培训凭证不做核销，使用即失效','生效',41,'2026-12-17','2026-12-17',NULL,NULL,NULL,NULL);
INSERT INTO doc(id,kind,title,status,seq,created,updated,supersedes,deleted_at,anchor,verify) VALUES('D-042','decision','发验证码前校验手机号已在短信沙盒登记','生效',42,'2026-12-17','2026-12-17',NULL,NULL,NULL,NULL);
INSERT INTO doc(id,kind,title,status,seq,created,updated,supersedes,deleted_at,anchor,verify) VALUES('D-043','decision','密码只设上限，不设下限','生效',43,'2026-12-17','2026-12-17',NULL,NULL,NULL,NULL);
INSERT INTO doc(id,kind,title,status,seq,created,updated,supersedes,deleted_at,anchor,verify) VALUES('D-044','decision','入职同步授予角色，不依赖 outbox 投递','生效',44,'2026-12-17','2026-12-17',NULL,NULL,NULL,NULL);
INSERT INTO doc(id,kind,title,status,seq,created,updated,supersedes,deleted_at,anchor,verify) VALUES('D-045','decision','首页地图用高德 Android SDK 在线瓦片，包名以高德控制台为准','生效',45,'2026-12-17','2026-12-17',NULL,NULL,NULL,NULL);
INSERT INTO doc(id,kind,title,status,seq,created,updated,supersedes,deleted_at,anchor,verify) VALUES('D-046','decision','地址簿只保留单一「我的地址」列表，默认地址存本地','生效',46,'2026-12-17','2026-12-17',NULL,NULL,NULL,NULL);
INSERT INTO doc(id,kind,title,status,seq,created,updated,supersedes,deleted_at,anchor,verify) VALUES('D-047','decision','地址选择支持关键字搜索，默认限定当前城市','生效',47,'2026-12-17','2026-12-17',NULL,NULL,NULL,NULL);
INSERT INTO doc(id,kind,title,status,seq,created,updated,supersedes,deleted_at,anchor,verify) VALUES('D-048','decision','首页只负责选寄收地址，选齐后才出现寄件入口','生效',48,'2026-12-17','2026-12-17',NULL,NULL,NULL,NULL);
INSERT INTO doc(id,kind,title,status,seq,created,updated,supersedes,deleted_at,anchor,verify) VALUES('D-049','decision','首页地址走一次性填写页，不强制入地址簿','生效',49,'2026-12-17','2026-12-17',NULL,NULL,NULL,NULL);
INSERT INTO doc(id,kind,title,status,seq,created,updated,supersedes,deleted_at,anchor,verify) VALUES('D-050','decision','忘记密码走短信验证码重置，pwd_version 递增使旧 refresh 失效','生效',50,'2026-12-17','2026-12-17',NULL,NULL,NULL,NULL);
INSERT INTO doc(id,kind,title,status,seq,created,updated,supersedes,deleted_at,anchor,verify) VALUES('D-051','decision','地址关键字搜索不再限定当前城市','生效',51,'2026-12-17','2026-12-17',NULL,NULL,NULL,NULL);
INSERT INTO doc(id,kind,title,status,seq,created,updated,supersedes,deleted_at,anchor,verify) VALUES('D-052','decision','关键字搜索改用 extensions=all，base 模式 adcode 为空','生效',52,'2026-12-17','2026-12-17',NULL,NULL,NULL,NULL);
INSERT INTO doc(id,kind,title,status,seq,created,updated,supersedes,deleted_at,anchor,verify) VALUES('D-053','decision','下单页拆两轮：先表单 + 试算，下单与支付后置','生效',53,'2026-12-17','2026-12-17',NULL,NULL,NULL,NULL);
INSERT INTO doc(id,kind,title,status,seq,created,updated,supersedes,deleted_at,anchor,verify) VALUES('D-054','decision','冷启动自动恢复登录态，401 自动续期','生效',54,'2026-12-17','2026-12-17',NULL,NULL,NULL,NULL);
INSERT INTO doc(id,kind,title,status,seq,created,updated,supersedes,deleted_at,anchor,verify) VALUES('D-055','decision','App 包结构整改：根包只留 FishApp','生效',55,'2026-12-17','2026-12-17',NULL,NULL,NULL,NULL);
INSERT INTO doc(id,kind,title,status,seq,created,updated,supersedes,deleted_at,anchor,verify) VALUES('D-056','decision','运单支付状态快照，支付成功后主动通知物流','生效',56,'2026-12-17','2026-12-17',NULL,NULL,NULL,NULL);
INSERT INTO doc(id,kind,title,status,seq,created,updated,supersedes,deleted_at,anchor,verify) VALUES('D-057','decision','物品类别由后端字典接口提供','生效',57,'2026-12-17','2026-12-17',NULL,NULL,NULL,NULL);
INSERT INTO doc(id,kind,title,status,seq,created,updated,supersedes,deleted_at,anchor,verify) VALUES('D-058','decision','订单页复用运单详情响应，字典名称由后端下发','生效',58,'2026-12-17','2026-12-17',NULL,NULL,NULL,NULL);
INSERT INTO doc(id,kind,title,status,seq,created,updated,supersedes,deleted_at,anchor,verify) VALUES('D-059','decision','定时任务基建：四类时间驱动逻辑收口','生效',59,'2026-12-17','2026-12-17',NULL,NULL,NULL,NULL);
INSERT INTO doc(id,kind,title,status,seq,created,updated,supersedes,deleted_at,anchor,verify) VALUES('D-060','decision','Outbox 增加稳定事件 ID 与唯一约束','生效',60,'2026-12-17','2026-12-17',NULL,NULL,NULL,NULL);
INSERT INTO doc(id,kind,title,status,seq,created,updated,supersedes,deleted_at,anchor,verify) VALUES('D-061','decision','员工端入口以 logistics 员工记录为准','生效',61,'2026-12-17','2026-12-17',NULL,NULL,NULL,NULL);
INSERT INTO doc(id,kind,title,status,seq,created,updated,supersedes,deleted_at,anchor,verify) VALUES('D-062','decision','access 24h + 活跃会话自动续 7d，多账号本地令牌隔离','生效',62,'2026-12-17','2026-12-17',NULL,NULL,NULL,NULL);
INSERT INTO doc(id,kind,title,status,seq,created,updated,supersedes,deleted_at,anchor,verify) VALUES('D-063','decision','切号停留当前页，首页返回时重建','生效',63,'2026-12-17','2026-12-17',NULL,NULL,NULL,NULL);
INSERT INTO doc(id,kind,title,status,seq,created,updated,supersedes,deleted_at,anchor,verify) VALUES('D-064','decision','切号期间旧页面请求与账号绑定','生效',64,'2026-12-17','2026-12-17',NULL,NULL,NULL,NULL);
INSERT INTO doc(id,kind,title,status,seq,created,updated,supersedes,deleted_at,anchor,verify) VALUES('D-065','decision','访客优先：Home 唯一入口，登录按需触发','生效',65,'2026-12-17','2026-12-17',NULL,NULL,NULL,NULL);
INSERT INTO doc(id,kind,title,status,seq,created,updated,supersedes,deleted_at,anchor,verify) VALUES('D-066','decision','账号切换页显示职业标签','生效',66,'2026-12-17','2026-12-17',NULL,NULL,NULL,NULL);
INSERT INTO doc(id,kind,title,status,seq,created,updated,supersedes,deleted_at,anchor,verify) VALUES('D-067','decision','登录与切号成功后主动刷新岗位缓存','生效',67,'2026-12-17','2026-12-17',NULL,NULL,NULL,NULL);
INSERT INTO doc(id,kind,title,status,seq,created,updated,supersedes,deleted_at,anchor,verify) VALUES('D-068','decision','账号资料先做只读展示','生效',68,'2026-12-17','2026-12-17',NULL,NULL,NULL,NULL);
INSERT INTO doc(id,kind,title,status,seq,created,updated,supersedes,deleted_at,anchor,verify) VALUES('D-069','decision','添加账号页允许注册新账号','生效',69,'2026-12-17','2026-12-17',NULL,NULL,NULL,NULL);
INSERT INTO doc(id,kind,title,status,seq,created,updated,supersedes,deleted_at,anchor,verify) VALUES('D-070','decision','账号资料支持编辑','生效',70,'2026-12-17','2026-12-17',NULL,NULL,NULL,NULL);
INSERT INTO doc(id,kind,title,status,seq,created,updated,supersedes,deleted_at,anchor,verify) VALUES('D-071','decision','开题报告题目与交付形式','生效',71,'2026-12-17','2026-12-17',NULL,NULL,NULL,NULL);
INSERT INTO doc(id,kind,title,status,seq,created,updated,supersedes,deleted_at,anchor,verify) VALUES('D-072','decision','揽收改为「运单号 + 发货码」核验','生效',72,'2026-12-17','2026-12-17',NULL,NULL,NULL,NULL);
INSERT INTO doc(id,kind,title,status,seq,created,updated,supersedes,deleted_at,anchor,verify) VALUES('D-073','decision','网点机器入站与轨迹网点双写','生效',73,'2026-12-17','2026-12-17',NULL,NULL,NULL,NULL);
INSERT INTO doc(id,kind,title,status,seq,created,updated,supersedes,deleted_at,anchor,verify) VALUES('D-074','decision','交接单建单即封单','生效',74,'2026-12-17','2026-12-17',NULL,NULL,NULL,NULL);
INSERT INTO doc(id,kind,title,status,seq,created,updated,supersedes,deleted_at,anchor,verify) VALUES('D-075','decision','网点工作台：网页只封单','生效',75,'2026-12-17','2026-12-17',NULL,NULL,NULL,NULL);
INSERT INTO doc(id,kind,title,status,seq,created,updated,supersedes,deleted_at,anchor,verify) VALUES('D-076','decision','司机 App 交接单装车与角色自愈','生效',76,'2026-12-17','2026-12-17',NULL,NULL,NULL,NULL);
INSERT INTO doc(id,kind,title,status,seq,created,updated,supersedes,deleted_at,anchor,verify) VALUES('D-077','decision','账号切换行展示昵称与职业标签','生效',77,'2026-12-17','2026-12-17',NULL,NULL,NULL,NULL);
INSERT INTO doc(id,kind,title,status,seq,created,updated,supersedes,deleted_at,anchor,verify) VALUES('D-078','decision','车辆与司机按当前位置调度','生效',78,'2026-12-17','2026-12-17',NULL,NULL,NULL,NULL);
INSERT INTO doc(id,kind,title,status,seq,created,updated,supersedes,deleted_at,anchor,verify) VALUES('D-079','decision','脚本统一按 UTF-8 字节解码接口响应','生效',79,'2026-12-17','2026-12-17',NULL,NULL,NULL,NULL);
INSERT INTO doc(id,kind,title,status,seq,created,updated,supersedes,deleted_at,anchor,verify) VALUES('D-080','decision','轨迹网点只记录事件发生地','生效',80,'2026-12-17','2026-12-17',NULL,NULL,NULL,NULL);
INSERT INTO doc(id,kind,title,status,seq,created,updated,supersedes,deleted_at,anchor,verify) VALUES('D-081','decision','在途运单不能在出发网点重复入站','生效',81,'2026-12-17','2026-12-17',NULL,NULL,NULL,NULL);
INSERT INTO doc(id,kind,title,status,seq,created,updated,supersedes,deleted_at,anchor,verify) VALUES('D-082','decision','到件判定与待派送拆分','生效',82,'2026-12-17','2026-12-17',NULL,NULL,NULL,NULL);
INSERT INTO doc(id,kind,title,status,seq,created,updated,supersedes,deleted_at,anchor,verify) VALUES('D-083','decision','App 快递员工作台复用同一页承载揽收与派送','生效',83,'2026-12-17','2026-12-17',NULL,NULL,NULL,NULL);
INSERT INTO doc(id,kind,title,status,seq,created,updated,supersedes,deleted_at,anchor,verify) VALUES('D-084','decision','签收短信按角色分发','生效',84,'2026-12-17','2026-12-17',NULL,NULL,NULL,NULL);
INSERT INTO doc(id,kind,title,status,seq,created,updated,supersedes,deleted_at,anchor,verify) VALUES('D-085','decision','寄件人绑定账号与收件人可见','生效',85,'2026-12-17','2026-12-17',NULL,NULL,NULL,NULL);
INSERT INTO doc(id,kind,title,status,seq,created,updated,supersedes,deleted_at,anchor,verify) VALUES('D-086','decision','开题报告参考文献核实为真实文献，并清除模板段落自动编号','生效',86,'2026-12-17','2026-12-17',NULL,NULL,NULL,NULL);
INSERT INTO doc(id,kind,title,status,seq,created,updated,supersedes,deleted_at,anchor,verify) VALUES('D-087','decision','开题报告脚本在模板缺失时以现有成品为底稿','生效',87,'2026-12-17','2026-12-17',NULL,NULL,NULL,NULL);
INSERT INTO doc(id,kind,title,status,seq,created,updated,supersedes,deleted_at,anchor,verify) VALUES('D-088','decision','寄件地址页预填并锁定账号身份','生效',88,'2026-12-17','2026-12-17',NULL,NULL,NULL,NULL);
INSERT INTO doc(id,kind,title,status,seq,created,updated,supersedes,deleted_at,anchor,verify) VALUES('D-089','decision','揽收改为卡片点击核验，拍照取证暂占位','生效',89,'2026-12-17','2026-12-17',NULL,NULL,NULL,NULL);
INSERT INTO doc(id,kind,title,status,seq,created,updated,supersedes,deleted_at,anchor,verify) VALUES('D-090','decision','揽收身份证照片以 Base64 上传并落盘项目根目录','生效',90,'2026-12-17','2026-12-17',NULL,NULL,NULL,NULL);
INSERT INTO doc(id,kind,title,status,seq,created,updated,supersedes,deleted_at,anchor,verify) VALUES('D-091','decision','工作台只移植入站、复位、发证三个演示脚本','生效',91,'2026-12-17','2026-12-17',NULL,NULL,NULL,NULL);
INSERT INTO doc(id,kind,title,status,seq,created,updated,supersedes,deleted_at,anchor,verify) VALUES('D-092','decision','账号域先整合：登录页内嵌账号列表 + 独立账号中心','生效',92,'2026-12-17','2026-12-17',NULL,NULL,NULL,NULL);
INSERT INTO doc(id,kind,title,status,seq,created,updated,supersedes,deleted_at,anchor,verify) VALUES('D-093','decision','认证三页合并为 AuthActivity','生效',93,'2026-12-17','2026-12-17',NULL,NULL,NULL,NULL);
INSERT INTO doc(id,kind,title,status,seq,created,updated,supersedes,deleted_at,anchor,verify) VALUES('D-094','decision','设置页保留为账号中心单入口，齿轮回设置','生效',94,'2026-12-17','2026-12-17',NULL,NULL,NULL,NULL);
INSERT INTO doc(id,kind,title,status,seq,created,updated,supersedes,deleted_at,anchor,verify) VALUES('D-095','decision','订单页按六个分类服务端过滤','生效',95,'2026-12-17','2026-12-17',NULL,NULL,NULL,NULL);
INSERT INTO doc(id,kind,title,status,seq,created,updated,supersedes,deleted_at,anchor,verify) VALUES('D-096','decision','收件人手机号增加短信可达性校验，能力独立为 PhoneService / PhoneChecker','生效',96,'2026-12-17','2026-12-17',NULL,NULL,NULL,NULL);
INSERT INTO doc(id,kind,title,status,seq,created,updated,supersedes,deleted_at,anchor,verify) VALUES('D-097','decision','物流员工昵称统一为网点名','生效',97,'2026-12-17','2026-12-17',NULL,NULL,NULL,NULL);
INSERT INTO doc(id,kind,title,status,seq,created,updated,supersedes,deleted_at,anchor,verify) VALUES('D-098','decision','身份证核验先做客户端 1 秒 Mock','生效',98,'2026-12-17','2026-12-17',NULL,NULL,NULL,NULL);
INSERT INTO doc(id,kind,title,status,seq,created,updated,supersedes,deleted_at,anchor,verify) VALUES('D-099','decision','交接单候选资源收紧为只取线路起点网点','生效',99,'2026-12-17','2026-12-17',NULL,NULL,NULL,NULL);
INSERT INTO doc(id,kind,title,status,seq,created,updated,supersedes,deleted_at,anchor,verify) VALUES('D-100','decision','网点入站定位接口返回状态名称','生效',100,'2026-12-17','2026-12-17',NULL,NULL,NULL,NULL);
INSERT INTO doc(id,kind,title,status,seq,created,updated,supersedes,deleted_at,anchor,verify) VALUES('D-101','decision','工作台重建列表时保留已选司机与车辆','生效',101,'2026-12-17','2026-12-17',NULL,NULL,NULL,NULL);
INSERT INTO doc(id,kind,title,status,seq,created,updated,supersedes,deleted_at,anchor,verify) VALUES('D-102','decision','账号中心账号列表改为动态行，尾行添加账号','生效',102,'2026-12-17','2026-12-17',NULL,NULL,NULL,NULL);
INSERT INTO doc(id,kind,title,status,seq,created,updated,supersedes,deleted_at,anchor,verify) VALUES('D-103','decision','添加账号成功后自动切换为当前账号','生效',103,'2026-12-17','2026-12-17',NULL,NULL,NULL,NULL);
INSERT INTO doc(id,kind,title,status,seq,created,updated,supersedes,deleted_at,anchor,verify) VALUES('D-104','decision','驿站运营移出项目范围','生效',104,'2026-12-17','2026-12-17',NULL,NULL,NULL,NULL);
INSERT INTO doc(id,kind,title,status,seq,created,updated,supersedes,deleted_at,anchor,verify) VALUES('D-105','decision','取消改为两阶段，已揽收后不退款','生效',105,'2026-12-17','2026-12-17',NULL,NULL,NULL,NULL);
INSERT INTO doc(id,kind,title,status,seq,created,updated,supersedes,deleted_at,anchor,verify) VALUES('D-106','decision','运单状态拆四维，由状态机表驱动','生效',106,'2026-12-17','2026-12-17',NULL,NULL,NULL,NULL);
INSERT INTO doc(id,kind,title,status,seq,created,updated,supersedes,deleted_at,anchor,verify) VALUES('D-107','decision','运单生命周期剩余项搁置','生效',107,'2026-12-17','2026-12-17',NULL,NULL,NULL,NULL);
INSERT INTO doc(id,kind,title,status,seq,created,updated,supersedes,deleted_at,anchor,verify) VALUES('D-108','decision','安全加固与鉴权整体搁置','生效',108,'2026-12-17','2026-12-17',NULL,NULL,NULL,NULL);
INSERT INTO doc(id,kind,title,status,seq,created,updated,supersedes,deleted_at,anchor,verify) VALUES('D-109','decision','待支付进入显示名，不改运输状态','生效',109,'2026-12-17','2026-12-17',NULL,NULL,NULL,NULL);
INSERT INTO doc(id,kind,title,status,seq,created,updated,supersedes,deleted_at,anchor,verify) VALUES('D-110','decision','App 接入支付宝沙箱支付','生效',110,'2026-12-17','2026-12-17',NULL,NULL,NULL,NULL);
INSERT INTO doc(id,kind,title,status,seq,created,updated,supersedes,deleted_at,anchor,verify) VALUES('D-111','decision','头像本地上传与相对 URL','生效',111,'2026-12-17','2026-12-17',NULL,NULL,NULL,NULL);
INSERT INTO doc(id,kind,title,status,seq,created,updated,supersedes,deleted_at,anchor,verify) VALUES('D-112','decision','姓名变更 Outbox 同步','生效',112,'2026-12-17','2026-12-17',NULL,NULL,NULL,NULL);
INSERT INTO doc(id,kind,title,status,seq,created,updated,supersedes,deleted_at,anchor,verify) VALUES('D-113','decision','支付超时采用 30/35 双时限与关闭事件','生效',113,'2026-12-17','2026-12-17',NULL,NULL,NULL,NULL);
INSERT INTO doc(id,kind,title,status,seq,created,updated,supersedes,deleted_at,anchor,verify) VALUES('D-114','decision','收银台支持切换支付渠道','生效',114,'2026-12-17','2026-12-17',NULL,NULL,NULL,NULL);
INSERT INTO doc(id,kind,title,status,seq,created,updated,supersedes,deleted_at,anchor,verify) VALUES('D-115','decision','支付渠道选择统一到收银台','生效',115,'2026-12-17','2026-12-17',NULL,NULL,NULL,NULL);
INSERT INTO doc(id,kind,title,status,seq,created,updated,supersedes,deleted_at,anchor,verify) VALUES('D-116','decision','寄付接入支付宝 App 支付，二维码保留给到付','生效',116,'2026-12-17','2026-12-17',NULL,NULL,NULL,NULL);
INSERT INTO doc(id,kind,title,status,seq,created,updated,supersedes,deleted_at,anchor,verify) VALUES('D-117','decision','网点工作台升级为平台级物流管理台','生效',117,'2026-12-17','2026-12-17',NULL,NULL,NULL,NULL);
INSERT INTO doc(id,kind,title,status,seq,created,updated,supersedes,deleted_at,anchor,verify) VALUES('D-118','decision','网点作业页重做与系统工具独立','生效',118,'2026-12-17','2026-12-17',NULL,NULL,NULL,NULL);
INSERT INTO doc(id,kind,title,status,seq,created,updated,supersedes,deleted_at,anchor,verify) VALUES('D-119','decision','管理台改为左侧导航壳层','生效',119,'2026-12-17','2026-12-17',NULL,NULL,NULL,NULL);
INSERT INTO doc(id,kind,title,status,seq,created,updated,supersedes,deleted_at,anchor,verify) VALUES('D-120','decision','管理台 B–D 轮：主数据、规则与运营监管','生效',120,'2026-12-17','2026-12-17',NULL,NULL,NULL,NULL);
INSERT INTO doc(id,kind,title,status,seq,created,updated,supersedes,deleted_at,anchor,verify) VALUES('D-121','decision','网点作业演示向优化','生效',121,'2026-12-17','2026-12-17',NULL,NULL,NULL,NULL);
INSERT INTO doc(id,kind,title,status,seq,created,updated,supersedes,deleted_at,anchor,verify) VALUES('D-122','decision','交接单到达后自动入站','生效',122,'2026-12-17','2026-12-17',NULL,NULL,NULL,NULL);
INSERT INTO doc(id,kind,title,status,seq,created,updated,supersedes,deleted_at,anchor,verify) VALUES('D-123','decision','Flyway 收口为 V1 baseline 并重建本地库','生效',123,'2026-12-17','2026-12-17',NULL,NULL,NULL,NULL);
INSERT INTO doc(id,kind,title,status,seq,created,updated,supersedes,deleted_at,anchor,verify) VALUES('D-124','decision','保价改为运输保障套餐','生效',124,'2026-12-17','2026-12-17',NULL,NULL,NULL,NULL);
INSERT INTO doc(id,kind,title,status,seq,created,updated,supersedes,deleted_at,anchor,verify) VALUES('D-125','decision','理赔申请与丢件登记','生效',125,'2026-12-17','2026-12-17',NULL,NULL,NULL,NULL);
INSERT INTO doc(id,kind,title,status,seq,created,updated,supersedes,deleted_at,anchor,verify) VALUES('D-126','decision','理赔赔付走支付服务独立赔付单','生效',126,'2026-12-17','2026-12-17',NULL,NULL,NULL,NULL);
INSERT INTO doc(id,kind,title,status,seq,created,updated,supersedes,deleted_at,anchor,verify) VALUES('D-127','decision','退保联动与工作台理赔补齐','生效',127,'2026-12-17','2026-12-17',NULL,NULL,NULL,NULL);
INSERT INTO doc(id,kind,title,status,seq,created,updated,supersedes,deleted_at,anchor,verify) VALUES('D-128','decision','安全与一致性收口（内部 token、XSS、refresh 轮换、取消退回、UI 令牌）','生效',128,'2026-12-17','2026-12-17',NULL,NULL,NULL,NULL);
INSERT INTO doc(id,kind,title,status,seq,created,updated,supersedes,deleted_at,anchor,verify) VALUES('D-129','decision','引入 Effective Java 知识库与编码后审查','生效',129,'2026-12-17','2026-12-17',NULL,NULL,NULL,NULL);
INSERT INTO doc(id,kind,title,status,seq,created,updated,supersedes,deleted_at,anchor,verify) VALUES('D-130','decision','全量质量收口：内部令牌、outbox 租约、会话轮换与建单补偿','生效',130,'2026-12-17','2026-12-17',NULL,NULL,NULL,NULL);
INSERT INTO doc(id,kind,title,status,seq,created,updated,supersedes,deleted_at,anchor,verify) VALUES('D-131','decision','第二轮收口：支付唯一键/退款租约、交接资源一致性与深层回归','生效',131,'2026-12-17','2026-12-17',NULL,NULL,NULL,NULL);
INSERT INTO doc(id,kind,title,status,seq,created,updated,supersedes,deleted_at,anchor,verify) VALUES('D-132','decision','司机端一键装车：客户端串行复用逐票接口','生效',132,'2026-12-17','2026-12-17',NULL,NULL,NULL,NULL);
INSERT INTO doc(id,kind,title,status,seq,created,updated,supersedes,deleted_at,anchor,verify) VALUES('D-133','decision','揽收后自动到达网点：事务提交后编排入站','生效',133,'2026-12-17','2026-12-17',NULL,NULL,NULL,NULL);
INSERT INTO doc(id,kind,title,status,seq,created,updated,supersedes,deleted_at,anchor,verify) VALUES('D-134','decision','网点作业详情移除左侧网点列表','生效',134,'2026-12-17','2026-12-17',NULL,NULL,NULL,NULL);
INSERT INTO doc(id,kind,title,status,seq,created,updated,supersedes,deleted_at,anchor,verify) VALUES('D-135','decision','网点详情页签化与交接单公共组件','生效',135,'2026-12-17','2026-12-17',NULL,NULL,NULL,NULL);
INSERT INTO doc(id,kind,title,status,seq,created,updated,supersedes,deleted_at,anchor,verify) VALUES('D-136','decision','网点暂存改为平铺货物表与一键封单','生效',136,'2026-12-17','2026-12-17',NULL,NULL,NULL,NULL);
INSERT INTO doc(id,kind,title,status,seq,created,updated,supersedes,deleted_at,anchor,verify) VALUES('D-137','decision','移除网点推荐徽标并拆分待交接/已封单统计','生效',137,'2026-12-17','2026-12-17',NULL,NULL,NULL,NULL);
INSERT INTO doc(id,kind,title,status,seq,created,updated,supersedes,deleted_at,anchor,verify) VALUES('D-138','decision','封单自动分配按司机归属网点筛选','生效',138,'2026-12-17','2026-12-17',NULL,NULL,NULL,NULL);
INSERT INTO doc(id,kind,title,status,seq,created,updated,supersedes,deleted_at,anchor,verify) VALUES('D-139','decision','到达后自动复位本单司机与车辆','生效',139,'2026-12-17','2026-12-17',NULL,NULL,NULL,NULL);
INSERT INTO doc(id,kind,title,status,seq,created,updated,supersedes,deleted_at,anchor,verify) VALUES('D-140','decision','交接单司机姓名可点击查看基本信息','生效',140,'2026-12-17','2026-12-17',NULL,NULL,NULL,NULL);
INSERT INTO doc(id,kind,title,status,seq,created,updated,supersedes,deleted_at,anchor,verify) VALUES('D-141','decision','网点派送任务与自动均衡规划','生效',141,'2026-12-17','2026-12-17',NULL,NULL,NULL,NULL);
INSERT INTO doc(id,kind,title,status,seq,created,updated,supersedes,deleted_at,anchor,verify) VALUES('D-142','decision','寄付运单收件码与签收核验','生效',142,'2026-12-17','2026-12-17',NULL,NULL,NULL,NULL);
INSERT INTO doc(id,kind,title,status,seq,created,updated,supersedes,deleted_at,anchor,verify) VALUES('D-143','decision','待交接统计统一包含返途','生效',143,'2026-12-17','2026-12-17',NULL,NULL,NULL,NULL);
INSERT INTO doc(id,kind,title,status,seq,created,updated,supersedes,deleted_at,anchor,verify) VALUES('D-144','decision','退回签收并入派送任务','生效',144,'2026-12-17','2026-12-17',NULL,NULL,NULL,NULL);
INSERT INTO doc(id,kind,title,status,seq,created,updated,supersedes,deleted_at,anchor,verify) VALUES('D-145','decision','工作台新增只读账号总览','生效',145,'2026-12-17','2026-12-17',NULL,NULL,NULL,NULL);
INSERT INTO doc(id,kind,title,status,seq,created,updated,supersedes,deleted_at,anchor,verify) VALUES('D-146','decision','账号切换以昵称为主，网点与身份降为附属信息','生效',146,'2026-12-17','2026-12-17',NULL,NULL,NULL,NULL);
INSERT INTO doc(id,kind,title,status,seq,created,updated,supersedes,deleted_at,anchor,verify) VALUES('D-147','decision','收件方镜像查询与历史收件码回填','生效',147,'2026-12-17','2026-12-17',NULL,NULL,NULL,NULL);
INSERT INTO doc(id,kind,title,status,seq,created,updated,supersedes,deleted_at,anchor,verify) VALUES('D-148','decision','派送任务改为「一键派送」演示入口','生效',148,'2026-12-17','2026-12-17',NULL,NULL,NULL,NULL);
INSERT INTO doc(id,kind,title,status,seq,created,updated,supersedes,deleted_at,anchor,verify) VALUES('D-149','decision','一键派送跳过异常票并在工作台任务详情显示手机号','生效',149,'2026-12-17','2026-12-17',NULL,NULL,NULL,NULL);
INSERT INTO doc(id,kind,title,status,seq,created,updated,supersedes,deleted_at,anchor,verify) VALUES('D-150','decision','管理端运单监管列表展示寄件码与收件码','生效',150,'2026-12-17','2026-12-17',NULL,NULL,NULL,NULL);
INSERT INTO doc(id,kind,title,status,seq,created,updated,supersedes,deleted_at,anchor,verify) VALUES('D-151','decision','寄件码与收件码改放运单详情','生效',151,'2026-12-17','2026-12-17',NULL,NULL,NULL,NULL);
INSERT INTO doc(id,kind,title,status,seq,created,updated,supersedes,deleted_at,anchor,verify) VALUES('D-152','decision','一键派送避免自动完成后重复结束','生效',152,'2026-12-17','2026-12-17',NULL,NULL,NULL,NULL);
INSERT INTO doc(id,kind,title,status,seq,created,updated,supersedes,deleted_at,anchor,verify) VALUES('D-153','decision','答辩演示 PPT：真实截图 + 临时依赖生成，不新增演示账号','生效',153,'2026-12-17','2026-12-17',NULL,NULL,NULL,NULL);
INSERT INTO doc(id,kind,title,status,seq,created,updated,supersedes,deleted_at,anchor,verify) VALUES('D-154','decision','派送流程集中修复：错码不再自锁、失败票不再卡死任务','生效',154,'2026-12-17','2026-12-17',NULL,NULL,NULL,NULL);
INSERT INTO doc(id,kind,title,status,seq,created,updated,supersedes,deleted_at,anchor,verify) VALUES('D-155','decision','毕业论文初稿改为「契约先行 + 分章并行」，Word 保存故障后改用 Word 兼容 HTML 输出','生效',155,'2026-12-17','2026-12-17',NULL,NULL,NULL,NULL);
INSERT INTO doc(id,kind,title,status,seq,created,updated,supersedes,deleted_at,anchor,verify) VALUES('D-156','decision','课程设计改走「零改动产出」路线','生效',156,'2026-12-17','2026-12-17',NULL,NULL,NULL,NULL);
INSERT INTO doc(id,kind,title,status,seq,created,updated,supersedes,deleted_at,anchor,verify) VALUES('D-157','decision','工作台批量下单并模拟支付','生效',157,'2026-12-17','2026-12-17',NULL,NULL,NULL,NULL);
INSERT INTO doc(id,kind,title,status,seq,created,updated,supersedes,deleted_at,anchor,verify) VALUES('D-158','decision','待揽收运单号展示与 5 连击一键揽收','生效',158,'2026-12-17','2026-12-17',NULL,NULL,NULL,NULL);
INSERT INTO doc(id,kind,title,status,seq,created,updated,supersedes,deleted_at,anchor,verify) VALUES('D-159','decision','概览保留 KPI 并增加网点筛选，删除快捷入口','生效',159,'2026-12-17','2026-12-17',NULL,NULL,NULL,NULL);
INSERT INTO doc(id,kind,title,status,seq,created,updated,supersedes,deleted_at,anchor,verify) VALUES('D-160','decision','无保障丢失按基础承运责任赔付','生效',160,'2026-12-17','2026-12-17',NULL,NULL,NULL,NULL);
INSERT INTO doc(id,kind,title,status,seq,created,updated,supersedes,deleted_at,anchor,verify) VALUES('D-161','decision','基础责任上限对齐顺丰并为 App 下发理赔上限','生效',161,'2026-12-17','2026-12-17',NULL,NULL,NULL,NULL);
INSERT INTO doc(id,kind,title,status,seq,created,updated,supersedes,deleted_at,anchor,verify) VALUES('D-162','decision','理赔交互照抄顺丰：索赔金额 + 必传价值证明','生效',162,'2026-12-17','2026-12-17',NULL,NULL,NULL,NULL);
INSERT INTO doc(id,kind,title,status,seq,created,updated,supersedes,deleted_at,anchor,verify) VALUES('D-163','decision','对齐 pbox v0.0.3：移除旧发送方字段并增加业务分组','生效',163,'2026-12-17','2026-12-17',NULL,NULL,NULL,NULL);
INSERT INTO doc(id,kind,title,status,seq,created,updated,supersedes,deleted_at,anchor,verify) VALUES('D-164','decision','补齐用户短信通知矩阵','生效',164,'2026-12-17','2026-12-17',NULL,NULL,NULL,NULL);
INSERT INTO doc(id,kind,title,status,seq,created,updated,supersedes,deleted_at,anchor,verify) VALUES('D-165','decision','智能下单：后端代理 DeepSeek，LLM 只抽取、业务结论由接口校验','生效',165,'2026-12-17','2026-12-17',NULL,NULL,NULL,NULL);
INSERT INTO doc(id,kind,title,status,seq,created,updated,supersedes,deleted_at,anchor,verify) VALUES('D-166','decision','文档模型迁移为 agent-kit（hook + agent/docs + agent/knowledge）','生效',166,'2026-12-17','2026-12-17',NULL,NULL,NULL,NULL);
INSERT INTO doc(id,kind,title,status,seq,created,updated,supersedes,deleted_at,anchor,verify) VALUES('D-167','decision','论文初稿统一题名与教师、补齐运营端截图并改为 OOXML 直出 docx','生效',167,'2026-12-17','2026-12-17',NULL,NULL,NULL,NULL);
INSERT INTO doc(id,kind,title,status,seq,created,updated,supersedes,deleted_at,anchor,verify) VALUES('M-001','manual','本地启动·1 前置','生效',1,'2026-12-17','2026-12-17',NULL,NULL,NULL,NULL);
INSERT INTO doc(id,kind,title,status,seq,created,updated,supersedes,deleted_at,anchor,verify) VALUES('M-002','manual','本地启动·2 建库','生效',2,'2026-12-17','2026-12-17',NULL,NULL,NULL,NULL);
INSERT INTO doc(id,kind,title,status,seq,created,updated,supersedes,deleted_at,anchor,verify) VALUES('M-003','manual','本地启动·3 环境变量','生效',3,'2026-12-17','2026-12-17',NULL,NULL,NULL,NULL);
INSERT INTO doc(id,kind,title,status,seq,created,updated,supersedes,deleted_at,anchor,verify) VALUES('M-004','manual','本地启动·4 启动','生效',4,'2026-12-17','2026-12-17',NULL,NULL,NULL,NULL);
INSERT INTO doc(id,kind,title,status,seq,created,updated,supersedes,deleted_at,anchor,verify) VALUES('M-005','manual','本地启动·5 验收','生效',5,'2026-12-17','2026-12-17',NULL,NULL,NULL,NULL);
INSERT INTO doc(id,kind,title,status,seq,created,updated,supersedes,deleted_at,anchor,verify) VALUES('M-006','manual','本地启动·5.1 跨服务事件手动投递','生效',6,'2026-12-17','2026-12-17',NULL,NULL,NULL,NULL);
INSERT INTO doc(id,kind,title,status,seq,created,updated,supersedes,deleted_at,anchor,verify) VALUES('M-007','manual','本地启动·5.2 生成员工培训证明','生效',7,'2026-12-17','2026-12-17',NULL,NULL,NULL,NULL);
INSERT INTO doc(id,kind,title,status,seq,created,updated,supersedes,deleted_at,anchor,verify) VALUES('M-008','manual','本地启动·5.3 员工核验揽收演示','生效',8,'2026-12-17','2026-12-17',NULL,NULL,NULL,NULL);
INSERT INTO doc(id,kind,title,status,seq,created,updated,supersedes,deleted_at,anchor,verify) VALUES('M-009','manual','本地启动·5.4 多账号与令牌续期','生效',9,'2026-12-17','2026-12-17',NULL,NULL,NULL,NULL);
INSERT INTO doc(id,kind,title,status,seq,created,updated,supersedes,deleted_at,anchor,verify) VALUES('M-010','manual','本地启动·5.5 模拟网点入站','生效',10,'2026-12-17','2026-12-17',NULL,NULL,NULL,NULL);
INSERT INTO doc(id,kind,title,status,seq,created,updated,supersedes,deleted_at,anchor,verify) VALUES('M-011','manual','本地启动·5.6 交接单装车与到达','生效',11,'2026-12-17','2026-12-17',NULL,NULL,NULL,NULL);
INSERT INTO doc(id,kind,title,status,seq,created,updated,supersedes,deleted_at,anchor,verify) VALUES('M-012','manual','本地启动·5.7 网点工作台网页','生效',12,'2026-12-17','2026-12-17',NULL,NULL,NULL,NULL);
INSERT INTO doc(id,kind,title,status,seq,created,updated,supersedes,deleted_at,anchor,verify) VALUES('M-013','manual','本地启动·5.8 司机 App 装车与到达','生效',13,'2026-12-17','2026-12-17',NULL,NULL,NULL,NULL);
INSERT INTO doc(id,kind,title,status,seq,created,updated,supersedes,deleted_at,anchor,verify) VALUES('M-014','manual','本地启动·5.9 初始化网点司机与货车','生效',14,'2026-12-17','2026-12-17',NULL,NULL,NULL,NULL);
INSERT INTO doc(id,kind,title,status,seq,created,updated,supersedes,deleted_at,anchor,verify) VALUES('M-015','manual','本地启动·5.10 测试后复位司机与车辆','生效',15,'2026-12-17','2026-12-17',NULL,NULL,NULL,NULL);
INSERT INTO doc(id,kind,title,status,seq,created,updated,supersedes,deleted_at,anchor,verify) VALUES('M-016','manual','本地启动·5.11 到件与开始派送','生效',16,'2026-12-17','2026-12-17',NULL,NULL,NULL,NULL);
INSERT INTO doc(id,kind,title,status,seq,created,updated,supersedes,deleted_at,anchor,verify) VALUES('M-017','manual','本地启动·5.12 寄件绑定与收件人可见','生效',17,'2026-12-17','2026-12-17',NULL,NULL,NULL,NULL);
INSERT INTO doc(id,kind,title,status,seq,created,updated,supersedes,deleted_at,anchor,verify) VALUES('M-018','manual','本地启动·5.13 订单分类筛选','生效',18,'2026-12-17','2026-12-17',NULL,NULL,NULL,NULL);
INSERT INTO doc(id,kind,title,status,seq,created,updated,supersedes,deleted_at,anchor,verify) VALUES('M-019','manual','本地启动·5.14 取消流程','生效',19,'2026-12-17','2026-12-17',NULL,NULL,NULL,NULL);
INSERT INTO doc(id,kind,title,status,seq,created,updated,supersedes,deleted_at,anchor,verify) VALUES('M-020','manual','本地启动·5.15 异常标记与解除','生效',20,'2026-12-17','2026-12-17',NULL,NULL,NULL,NULL);
INSERT INTO doc(id,kind,title,status,seq,created,updated,supersedes,deleted_at,anchor,verify) VALUES('M-021','manual','本地启动·5.16 退回流程','生效',21,'2026-12-17','2026-12-17',NULL,NULL,NULL,NULL);
INSERT INTO doc(id,kind,title,status,seq,created,updated,supersedes,deleted_at,anchor,verify) VALUES('M-022','manual','本地启动·5.17 支付宝沙箱支付','生效',22,'2026-12-17','2026-12-17',NULL,NULL,NULL,NULL);
INSERT INTO doc(id,kind,title,status,seq,created,updated,supersedes,deleted_at,anchor,verify) VALUES('M-023','manual','本地启动·5.18 头像上传','生效',23,'2026-12-17','2026-12-17',NULL,NULL,NULL,NULL);
INSERT INTO doc(id,kind,title,status,seq,created,updated,supersedes,deleted_at,anchor,verify) VALUES('M-024','manual','本地启动·5.19 姓名变更同步','生效',24,'2026-12-17','2026-12-17',NULL,NULL,NULL,NULL);
INSERT INTO doc(id,kind,title,status,seq,created,updated,supersedes,deleted_at,anchor,verify) VALUES('M-025','manual','本地启动·5.20 支付超时收口','生效',25,'2026-12-17','2026-12-17',NULL,NULL,NULL,NULL);
INSERT INTO doc(id,kind,title,status,seq,created,updated,supersedes,deleted_at,anchor,verify) VALUES('M-026','manual','本地启动·6 排障','生效',26,'2026-12-17','2026-12-17',NULL,NULL,NULL,NULL);
INSERT INTO doc(id,kind,title,status,seq,created,updated,supersedes,deleted_at,anchor,verify) VALUES('M-027','manual','本地启动·7 安卓签名构建','生效',27,'2026-12-17','2026-12-17',NULL,NULL,NULL,NULL);
INSERT INTO doc(id,kind,title,status,seq,created,updated,supersedes,deleted_at,anchor,verify) VALUES('M-028','manual','本地启动·8 高德地图','生效',28,'2026-12-17','2026-12-17',NULL,NULL,NULL,NULL);
INSERT INTO doc(id,kind,title,status,seq,created,updated,supersedes,deleted_at,anchor,verify) VALUES('M-029','manual','本地启动·9 新增网点覆盖','生效',29,'2026-12-17','2026-12-17',NULL,NULL,NULL,NULL);
INSERT INTO doc(id,kind,title,status,seq,created,updated,supersedes,deleted_at,anchor,verify) VALUES('M-030','manual','本地启动·10 Android 联调','生效',30,'2026-12-17','2026-12-17',NULL,NULL,NULL,NULL);
INSERT INTO doc(id,kind,title,status,seq,created,updated,supersedes,deleted_at,anchor,verify) VALUES('M-031','manual','本地启动·11 访客与按需登录','生效',31,'2026-12-17','2026-12-17',NULL,NULL,NULL,NULL);
INSERT INTO doc(id,kind,title,status,seq,created,updated,supersedes,deleted_at,anchor,verify) VALUES('M-032','manual','本地启动·12 运输保障','生效',32,'2026-12-17','2026-12-17',NULL,NULL,NULL,NULL);
INSERT INTO doc(id,kind,title,status,seq,created,updated,supersedes,deleted_at,anchor,verify) VALUES('M-033','manual','本地启动·13 理赔','生效',33,'2026-12-17','2026-12-17',NULL,NULL,NULL,NULL);
INSERT INTO doc(id,kind,title,status,seq,created,updated,supersedes,deleted_at,anchor,verify) VALUES('M-034','manual','本地启动·14 内部接口鉴权','生效',34,'2026-12-17','2026-12-17',NULL,NULL,NULL,NULL);
INSERT INTO doc(id,kind,title,status,seq,created,updated,supersedes,deleted_at,anchor,verify) VALUES('M-035','manual','本地启动·15 会话轮换与绝对上限','生效',35,'2026-12-17','2026-12-17',NULL,NULL,NULL,NULL);
INSERT INTO doc(id,kind,title,status,seq,created,updated,supersedes,deleted_at,anchor,verify) VALUES('M-036','manual','本地启动·16 答辩支付演示（沙箱 App 支付 + 主动查单）','生效',36,'2026-12-17','2026-12-17',NULL,NULL,NULL,NULL);
INSERT INTO doc(id,kind,title,status,seq,created,updated,supersedes,deleted_at,anchor,verify) VALUES('M-037','manual','本地启动·17 答辩截图与 PPT 生成','生效',37,'2026-12-17','2026-12-17',NULL,NULL,NULL,NULL);
INSERT INTO doc(id,kind,title,status,seq,created,updated,supersedes,deleted_at,anchor,verify) VALUES('M-038','manual','本地启动·18 批量完成网点待交接与待派送（演示）','生效',38,'2026-12-17','2026-12-17',NULL,NULL,NULL,NULL);
INSERT INTO doc(id,kind,title,status,seq,created,updated,supersedes,deleted_at,anchor,verify) VALUES('M-039','manual','演示账号·1 初始化方式','生效',39,'2026-12-17','2026-12-17',NULL,NULL,NULL,NULL);
INSERT INTO doc(id,kind,title,status,seq,created,updated,supersedes,deleted_at,anchor,verify) VALUES('M-040','manual','演示账号·2 账号列表','生效',40,'2026-12-17','2026-12-17',NULL,NULL,NULL,NULL);
INSERT INTO doc(id,kind,title,status,seq,created,updated,supersedes,deleted_at,anchor,verify) VALUES('M-041','manual','演示账号·2.1 已签发的培训凭证','生效',41,'2026-12-17','2026-12-17',NULL,NULL,NULL,NULL);
INSERT INTO doc(id,kind,title,status,seq,created,updated,supersedes,deleted_at,anchor,verify) VALUES('M-042','manual','演示账号·2.2 已入职员工','生效',42,'2026-12-17','2026-12-17',NULL,NULL,NULL,NULL);
INSERT INTO doc(id,kind,title,status,seq,created,updated,supersedes,deleted_at,anchor,verify) VALUES('M-043','manual','演示账号·3 与员工流程的关系','生效',43,'2026-12-17','2026-12-17',NULL,NULL,NULL,NULL);
INSERT INTO doc(id,kind,title,status,seq,created,updated,supersedes,deleted_at,anchor,verify) VALUES('M-044','manual','演示账号·4 批量补充账号与快递员（2026-12-09）','生效',44,'2026-12-17','2026-12-17',NULL,NULL,NULL,NULL);
INSERT INTO doc(id,kind,title,status,seq,created,updated,supersedes,deleted_at,anchor,verify) VALUES('R-001','draft','auth扩展草稿','搁置',1,'2026-12-17','2026-12-17',NULL,NULL,NULL,NULL);
INSERT INTO doc(id,kind,title,status,seq,created,updated,supersedes,deleted_at,anchor,verify) VALUES('R-002','draft','UI改造方案-20261203','搁置',2,'2026-12-17','2026-12-17',NULL,NULL,NULL,NULL);
INSERT INTO doc(id,kind,title,status,seq,created,updated,supersedes,deleted_at,anchor,verify) VALUES('R-003','draft','短信表草稿','搁置',3,'2026-12-17','2026-12-17',NULL,NULL,NULL,NULL);
INSERT INTO doc(id,kind,title,status,seq,created,updated,supersedes,deleted_at,anchor,verify) VALUES('R-004','draft','计费规则草稿','搁置',4,'2026-12-17','2026-12-17',NULL,NULL,NULL,NULL);
INSERT INTO doc(id,kind,title,status,seq,created,updated,supersedes,deleted_at,anchor,verify) VALUES('R-005','draft','论文自检报告','搁置',5,'2026-12-17','2026-12-17',NULL,NULL,NULL,NULL);
INSERT INTO doc(id,kind,title,status,seq,created,updated,supersedes,deleted_at,anchor,verify) VALUES('R-006','draft','前端交互调研','搁置',6,'2026-12-17','2026-12-17',NULL,NULL,NULL,NULL);
INSERT INTO doc(id,kind,title,status,seq,created,updated,supersedes,deleted_at,anchor,verify) VALUES('R-007','draft','物流人员表草稿','搁置',7,'2026-12-17','2026-12-17',NULL,NULL,NULL,NULL);
INSERT INTO doc(id,kind,title,status,seq,created,updated,supersedes,deleted_at,anchor,verify) VALUES('R-008','draft','系统验收测试报告-20261203','搁置',8,'2026-12-17','2026-12-17',NULL,NULL,NULL,NULL);
INSERT INTO doc(id,kind,title,status,seq,created,updated,supersedes,deleted_at,anchor,verify) VALUES('R-009','draft','业务合理性评估-20261203','搁置',9,'2026-12-17','2026-12-17',NULL,NULL,NULL,NULL);
INSERT INTO doc(id,kind,title,status,seq,created,updated,supersedes,deleted_at,anchor,verify) VALUES('R-010','draft','运单表草稿','搁置',10,'2026-12-17','2026-12-17',NULL,NULL,NULL,NULL);
INSERT INTO doc(id,kind,title,status,seq,created,updated,supersedes,deleted_at,anchor,verify) VALUES('R-011','draft','支付表草稿','搁置',11,'2026-12-17','2026-12-17',NULL,NULL,NULL,NULL);
INSERT INTO doc(id,kind,title,status,seq,created,updated,supersedes,deleted_at,anchor,verify) VALUES('R-012','draft','转运路由草稿','搁置',12,'2026-12-17','2026-12-17',NULL,NULL,NULL,NULL);
INSERT INTO doc(id,kind,title,status,seq,created,updated,supersedes,deleted_at,anchor,verify) VALUES('S-001','spec','项目规范·1 项目定位与模块','生效',1,'2026-12-17','2026-12-17',NULL,NULL,NULL,NULL);
INSERT INTO doc(id,kind,title,status,seq,created,updated,supersedes,deleted_at,anchor,verify) VALUES('S-002','spec','项目规范·2 技术栈','生效',2,'2026-12-17','2026-12-17',NULL,NULL,NULL,NULL);
INSERT INTO doc(id,kind,title,status,seq,created,updated,supersedes,deleted_at,anchor,verify) VALUES('S-003','spec','项目规范·3 认证模型','生效',3,'2026-12-17','2026-12-17',NULL,NULL,NULL,NULL);
INSERT INTO doc(id,kind,title,status,seq,created,updated,supersedes,deleted_at,anchor,verify) VALUES('S-004','spec','项目规范·4 接口风格','生效',4,'2026-12-17','2026-12-17',NULL,NULL,NULL,NULL);
INSERT INTO doc(id,kind,title,status,seq,created,updated,supersedes,deleted_at,anchor,verify) VALUES('S-005','spec','项目规范·5 路径与包结构','生效',5,'2026-12-17','2026-12-17',NULL,NULL,NULL,NULL);
INSERT INTO doc(id,kind,title,status,seq,created,updated,supersedes,deleted_at,anchor,verify) VALUES('S-006','spec','项目规范·6 配置与环境','生效',6,'2026-12-17','2026-12-17',NULL,NULL,NULL,NULL);
INSERT INTO doc(id,kind,title,status,seq,created,updated,supersedes,deleted_at,anchor,verify) VALUES('S-007','spec','项目规范·7 数据库与迁移','生效',7,'2026-12-17','2026-12-17',NULL,NULL,NULL,NULL);
INSERT INTO doc(id,kind,title,status,seq,created,updated,supersedes,deleted_at,anchor,verify) VALUES('S-008','spec','项目规范·8 Redis 键设计','生效',8,'2026-12-17','2026-12-17',NULL,NULL,NULL,NULL);
INSERT INTO doc(id,kind,title,status,seq,created,updated,supersedes,deleted_at,anchor,verify) VALUES('S-009','spec','文档地图与维护约定（含迁移映射）','生效',9,'2026-12-17','2026-12-17',NULL,NULL,NULL,NULL);
INSERT INTO doc(id,kind,title,status,seq,created,updated,supersedes,deleted_at,anchor,verify) VALUES('S-010','spec','auth接口契约·1 身份与调用方式','生效',10,'2026-12-17','2026-12-17',NULL,NULL,NULL,NULL);
INSERT INTO doc(id,kind,title,status,seq,created,updated,supersedes,deleted_at,anchor,verify) VALUES('S-011','spec','auth接口契约·2 接口列表','生效',11,'2026-12-17','2026-12-17',NULL,NULL,NULL,NULL);
INSERT INTO doc(id,kind,title,status,seq,created,updated,supersedes,deleted_at,anchor,verify) VALUES('S-012','spec','auth接口契约·3 响应约定','生效',12,'2026-12-17','2026-12-17',NULL,NULL,NULL,NULL);
INSERT INTO doc(id,kind,title,status,seq,created,updated,supersedes,deleted_at,anchor,verify) VALUES('S-013','spec','auth接口契约·4 错误码','生效',13,'2026-12-17','2026-12-17',NULL,NULL,NULL,NULL);
INSERT INTO doc(id,kind,title,status,seq,created,updated,supersedes,deleted_at,anchor,verify) VALUES('S-014','spec','logistics-server接口契约·1 身份与调用方式','生效',14,'2026-12-17','2026-12-17',NULL,NULL,NULL,NULL);
INSERT INTO doc(id,kind,title,status,seq,created,updated,supersedes,deleted_at,anchor,verify) VALUES('S-015','spec','logistics-server接口契约·2 接口列表','生效',15,'2026-12-17','2026-12-17',NULL,NULL,NULL,NULL);
INSERT INTO doc(id,kind,title,status,seq,created,updated,supersedes,deleted_at,anchor,verify) VALUES('S-016','spec','logistics-server接口契约·3 运费与运输保障试算','生效',16,'2026-12-17','2026-12-17',NULL,NULL,NULL,NULL);
INSERT INTO doc(id,kind,title,status,seq,created,updated,supersedes,deleted_at,anchor,verify) VALUES('S-017','spec','logistics-server接口契约·4 逆地理编码','生效',17,'2026-12-17','2026-12-17',NULL,NULL,NULL,NULL);
INSERT INTO doc(id,kind,title,status,seq,created,updated,supersedes,deleted_at,anchor,verify) VALUES('S-018','spec','logistics-server接口契约·5 地址簿','生效',18,'2026-12-17','2026-12-17',NULL,NULL,NULL,NULL);
INSERT INTO doc(id,kind,title,status,seq,created,updated,supersedes,deleted_at,anchor,verify) VALUES('S-019','spec','logistics-server接口契约·6 下单','生效',19,'2026-12-17','2026-12-17',NULL,NULL,NULL,NULL);
INSERT INTO doc(id,kind,title,status,seq,created,updated,supersedes,deleted_at,anchor,verify) VALUES('S-020','spec','logistics-server接口契约·7 运单查询','生效',20,'2026-12-17','2026-12-17',NULL,NULL,NULL,NULL);
INSERT INTO doc(id,kind,title,status,seq,created,updated,supersedes,deleted_at,anchor,verify) VALUES('S-021','spec','logistics-server接口契约·8 取消运单','生效',21,'2026-12-17','2026-12-17',NULL,NULL,NULL,NULL);
INSERT INTO doc(id,kind,title,status,seq,created,updated,supersedes,deleted_at,anchor,verify) VALUES('S-022','spec','logistics-server接口契约·9 异常标记与解除','生效',22,'2026-12-17','2026-12-17',NULL,NULL,NULL,NULL);
INSERT INTO doc(id,kind,title,status,seq,created,updated,supersedes,deleted_at,anchor,verify) VALUES('S-023','spec','logistics-server接口契约·10 轨迹查询','生效',23,'2026-12-17','2026-12-17',NULL,NULL,NULL,NULL);
INSERT INTO doc(id,kind,title,status,seq,created,updated,supersedes,deleted_at,anchor,verify) VALUES('S-024','spec','logistics-server接口契约·11 核验揽收与签收','生效',24,'2026-12-17','2026-12-17',NULL,NULL,NULL,NULL);
INSERT INTO doc(id,kind,title,status,seq,created,updated,supersedes,deleted_at,anchor,verify) VALUES('S-025','spec','logistics-server接口契约·12 交接单','生效',25,'2026-12-17','2026-12-17',NULL,NULL,NULL,NULL);
INSERT INTO doc(id,kind,title,status,seq,created,updated,supersedes,deleted_at,anchor,verify) VALUES('S-026','spec','logistics-server接口契约·13 内部网点与发证','生效',26,'2026-12-17','2026-12-17',NULL,NULL,NULL,NULL);
INSERT INTO doc(id,kind,title,status,seq,created,updated,supersedes,deleted_at,anchor,verify) VALUES('S-027','spec','logistics-server接口契约·14 员工入职','生效',27,'2026-12-17','2026-12-17',NULL,NULL,NULL,NULL);
INSERT INTO doc(id,kind,title,status,seq,created,updated,supersedes,deleted_at,anchor,verify) VALUES('S-028','spec','logistics-server接口契约·15 内部支付回写','生效',28,'2026-12-17','2026-12-17',NULL,NULL,NULL,NULL);
INSERT INTO doc(id,kind,title,status,seq,created,updated,supersedes,deleted_at,anchor,verify) VALUES('S-029','spec','logistics-server接口契约·15.1 支付超时收口','生效',29,'2026-12-17','2026-12-17',NULL,NULL,NULL,NULL);
INSERT INTO doc(id,kind,title,status,seq,created,updated,supersedes,deleted_at,anchor,verify) VALUES('S-030','spec','logistics-server接口契约·16 物品类别字典','生效',30,'2026-12-17','2026-12-17',NULL,NULL,NULL,NULL);
INSERT INTO doc(id,kind,title,status,seq,created,updated,supersedes,deleted_at,anchor,verify) VALUES('S-031','spec','logistics-server接口契约·17 取消原因字典','生效',31,'2026-12-17','2026-12-17',NULL,NULL,NULL,NULL);
INSERT INTO doc(id,kind,title,status,seq,created,updated,supersedes,deleted_at,anchor,verify) VALUES('S-032','spec','logistics-server接口契约·18 网点机器入站','生效',32,'2026-12-17','2026-12-17',NULL,NULL,NULL,NULL);
INSERT INTO doc(id,kind,title,status,seq,created,updated,supersedes,deleted_at,anchor,verify) VALUES('S-033','spec','logistics-server接口契约·19 网点工作台','生效',33,'2026-12-17','2026-12-17',NULL,NULL,NULL,NULL);
INSERT INTO doc(id,kind,title,status,seq,created,updated,supersedes,deleted_at,anchor,verify) VALUES('S-034','spec','logistics-server接口契约·20 手机号短信可达性','生效',34,'2026-12-17','2026-12-17',NULL,NULL,NULL,NULL);
INSERT INTO doc(id,kind,title,status,seq,created,updated,supersedes,deleted_at,anchor,verify) VALUES('S-035','spec','logistics-server接口契约·22 内部接口鉴权与工作台工具代理（D-128）','生效',35,'2026-12-17','2026-12-17',NULL,NULL,NULL,NULL);
INSERT INTO doc(id,kind,title,status,seq,created,updated,supersedes,deleted_at,anchor,verify) VALUES('S-036','spec','logistics-server接口契约·23 智能下单对话','生效',36,'2026-12-17','2026-12-17',NULL,NULL,NULL,NULL);
INSERT INTO doc(id,kind,title,status,seq,created,updated,supersedes,deleted_at,anchor,verify) VALUES('S-037','spec','payment-server接口契约·1 服务信息','生效',37,'2026-12-17','2026-12-17',NULL,NULL,NULL,NULL);
INSERT INTO doc(id,kind,title,status,seq,created,updated,supersedes,deleted_at,anchor,verify) VALUES('S-038','spec','payment-server接口契约·2 接口列表','生效',38,'2026-12-17','2026-12-17',NULL,NULL,NULL,NULL);
INSERT INTO doc(id,kind,title,status,seq,created,updated,supersedes,deleted_at,anchor,verify) VALUES('S-039','spec','payment-server接口契约·3 建单','生效',39,'2026-12-17','2026-12-17',NULL,NULL,NULL,NULL);
INSERT INTO doc(id,kind,title,status,seq,created,updated,supersedes,deleted_at,anchor,verify) VALUES('S-040','spec','payment-server接口契约·4 模拟支付','生效',40,'2026-12-17','2026-12-17',NULL,NULL,NULL,NULL);
INSERT INTO doc(id,kind,title,status,seq,created,updated,supersedes,deleted_at,anchor,verify) VALUES('S-041','spec','payment-server接口契约·5 关闭','生效',41,'2026-12-17','2026-12-17',NULL,NULL,NULL,NULL);
INSERT INTO doc(id,kind,title,status,seq,created,updated,supersedes,deleted_at,anchor,verify) VALUES('S-042','spec','payment-server接口契约·6 支付宝沙箱','生效',42,'2026-12-17','2026-12-17',NULL,NULL,NULL,NULL);
INSERT INTO doc(id,kind,title,status,seq,created,updated,supersedes,deleted_at,anchor,verify) VALUES('S-043','spec','payment-server接口契约·7 物流侧调用约定','生效',43,'2026-12-17','2026-12-17',NULL,NULL,NULL,NULL);
INSERT INTO doc(id,kind,title,status,seq,created,updated,supersedes,deleted_at,anchor,verify) VALUES('S-044','spec','payment-server接口契约·8 业务终止结算','生效',44,'2026-12-17','2026-12-17',NULL,NULL,NULL,NULL);
INSERT INTO doc(id,kind,title,status,seq,created,updated,supersedes,deleted_at,anchor,verify) VALUES('S-045','spec','payment-server接口契约·8.1 理赔赔付','生效',45,'2026-12-17','2026-12-17',NULL,NULL,NULL,NULL);
INSERT INTO doc(id,kind,title,status,seq,created,updated,supersedes,deleted_at,anchor,verify) VALUES('S-046','spec','payment-server接口契约·9 到付与欠费','生效',46,'2026-12-17','2026-12-17',NULL,NULL,NULL,NULL);
INSERT INTO doc(id,kind,title,status,seq,created,updated,supersedes,deleted_at,anchor,verify) VALUES('S-047','spec','sms-server接口契约·1 服务信息','生效',47,'2026-12-17','2026-12-17',NULL,NULL,NULL,NULL);
INSERT INTO doc(id,kind,title,status,seq,created,updated,supersedes,deleted_at,anchor,verify) VALUES('S-048','spec','sms-server接口契约·2 接口列表','生效',48,'2026-12-17','2026-12-17',NULL,NULL,NULL,NULL);
INSERT INTO doc(id,kind,title,status,seq,created,updated,supersedes,deleted_at,anchor,verify) VALUES('S-049','spec','sms-server接口契约·3 发送','生效',49,'2026-12-17','2026-12-17',NULL,NULL,NULL,NULL);
INSERT INTO doc(id,kind,title,status,seq,created,updated,supersedes,deleted_at,anchor,verify) VALUES('S-050','spec','sms-server接口契约·4 模板','生效',50,'2026-12-17','2026-12-17',NULL,NULL,NULL,NULL);
INSERT INTO doc(id,kind,title,status,seq,created,updated,supersedes,deleted_at,anchor,verify) VALUES('S-051','spec','sms-server接口契约·5 错误','生效',51,'2026-12-17','2026-12-17',NULL,NULL,NULL,NULL);
INSERT INTO doc(id,kind,title,status,seq,created,updated,supersedes,deleted_at,anchor,verify) VALUES('S-052','spec','sms-server接口契约·6 调用约定','生效',52,'2026-12-17','2026-12-17',NULL,NULL,NULL,NULL);
INSERT INTO doc(id,kind,title,status,seq,created,updated,supersedes,deleted_at,anchor,verify) VALUES('S-053','spec','改动回写与长时进程收尾','生效',53,'2026-12-17','2026-12-17',NULL,NULL,NULL,NULL);
INSERT INTO doc(id,kind,title,status,seq,created,updated,supersedes,deleted_at,anchor,verify) VALUES('S-054','spec','编码后审查流程（Effective Java）','生效',54,'2026-12-17','2026-12-17',NULL,NULL,NULL,NULL);
INSERT INTO doc(id,kind,title,status,seq,created,updated,supersedes,deleted_at,anchor,verify) VALUES('T-001','todo','app·F-04 我的页头部入口','待办',1,'2026-12-17','2026-12-17',NULL,NULL,NULL,NULL);
INSERT INTO doc(id,kind,title,status,seq,created,updated,supersedes,deleted_at,anchor,verify) VALUES('T-002','todo','app·F-07 地址录入增强','待办',2,'2026-12-17','2026-12-17',NULL,NULL,NULL,NULL);
INSERT INTO doc(id,kind,title,status,seq,created,updated,supersedes,deleted_at,anchor,verify) VALUES('T-003','todo','app·F-08 智能下单联调','待办',3,'2026-12-17','2026-12-17',NULL,NULL,NULL,NULL);
INSERT INTO doc(id,kind,title,status,seq,created,updated,supersedes,deleted_at,anchor,verify) VALUES('T-004','todo','app·E-15 清理未引用布局','待办',4,'2026-12-17','2026-12-17',NULL,NULL,NULL,NULL);
INSERT INTO doc(id,kind,title,status,seq,created,updated,supersedes,deleted_at,anchor,verify) VALUES('T-005','todo','auth-server·E-01 端到端验收清单','待办',5,'2026-12-17','2026-12-17',NULL,NULL,NULL,NULL);
INSERT INTO doc(id,kind,title,status,seq,created,updated,supersedes,deleted_at,anchor,verify) VALUES('T-006','todo','auth-server·E-05 自动化测试脚手架','待办',6,'2026-12-17','2026-12-17',NULL,NULL,NULL,NULL);
INSERT INTO doc(id,kind,title,status,seq,created,updated,supersedes,deleted_at,anchor,verify) VALUES('T-007','todo','auth-server·L-01 请求链路 ID 与 Actuator 指标','待办',7,'2026-12-17','2026-12-17',NULL,NULL,NULL,NULL);
INSERT INTO doc(id,kind,title,status,seq,created,updated,supersedes,deleted_at,anchor,verify) VALUES('T-008','todo','快递业务·F-15 到付催付与欠费处置（后端已完成）','待办',8,'2026-12-17','2026-12-17',NULL,NULL,NULL,NULL);
INSERT INTO doc(id,kind,title,status,seq,created,updated,supersedes,deleted_at,anchor,verify) VALUES('T-009','todo','快递业务·F-17 App 沙箱支付接入（已完成）','待办',9,'2026-12-17','2026-12-17',NULL,NULL,NULL,NULL);
INSERT INTO doc(id,kind,title,status,seq,created,updated,supersedes,deleted_at,anchor,verify) VALUES('T-010','todo','快递业务·E-09 Outbox 投递收尾','待办',10,'2026-12-17','2026-12-17',NULL,NULL,NULL,NULL);
INSERT INTO doc(id,kind,title,status,seq,created,updated,supersedes,deleted_at,anchor,verify) VALUES('T-011','todo','快递业务·E-10 支付宝退款渠道接入','待办',11,'2026-12-17','2026-12-17',NULL,NULL,NULL,NULL);
INSERT INTO doc(id,kind,title,status,seq,created,updated,supersedes,deleted_at,anchor,verify) VALUES('T-012','todo','快递业务·E-16 支付/客户端剩余权衡（本轮已修租约、告警、唯一键、切渠道、时钟等主项）','待办',12,'2026-12-17','2026-12-17',NULL,NULL,NULL,NULL);
INSERT INTO doc(id,kind,title,status,seq,created,updated,supersedes,deleted_at,anchor,verify) VALUES('T-013','todo','快递业务·E-12 App 多账号后续','待办',13,'2026-12-17','2026-12-17',NULL,NULL,NULL,NULL);
INSERT INTO doc(id,kind,title,status,seq,created,updated,supersedes,deleted_at,anchor,verify) VALUES('T-014','todo','快递业务·F-21 理赔后续','待办',14,'2026-12-17','2026-12-17',NULL,NULL,NULL,NULL);
INSERT INTO doc(id,kind,title,status,seq,created,updated,supersedes,deleted_at,anchor,verify) VALUES('T-015','todo','快递业务·E-13 访客优先后续','待办',15,'2026-12-17','2026-12-17',NULL,NULL,NULL,NULL);
INSERT INTO doc(id,kind,title,status,seq,created,updated,supersedes,deleted_at,anchor,verify) VALUES('T-016','todo','快递业务·[待裁决] approval.status=4 已撤回 的触发条件与操作权限','待办',16,'2026-12-17','2026-12-17',NULL,NULL,NULL,NULL);
INSERT INTO doc(id,kind,title,status,seq,created,updated,supersedes,deleted_at,anchor,verify) VALUES('T-017','todo','快递业务·[待裁决] 同一运单多次异常、多次退回是否限制次数','待办',17,'2026-12-17','2026-12-17',NULL,NULL,NULL,NULL);
INSERT INTO doc(id,kind,title,status,seq,created,updated,supersedes,deleted_at,anchor,verify) VALUES('T-018','todo','快递业务·[默认] 异常解除不建表，用动作码 13，按最近一条 waybill_except','待办',18,'2026-12-17','2026-12-17',NULL,NULL,NULL,NULL);
INSERT INTO doc(id,kind,title,status,seq,created,updated,supersedes,deleted_at,anchor,verify) VALUES('T-019','todo','快递业务·[默认] 改址流程未设计，需要时扩 biz_type','待办',19,'2026-12-17','2026-12-17',NULL,NULL,NULL,NULL);
INSERT INTO doc(id,kind,title,status,seq,created,updated,supersedes,deleted_at,anchor,verify) VALUES('T-020','todo','快递业务·[实现时定] apply_round 并发下的唯一键重试','待办',20,'2026-12-17','2026-12-17',NULL,NULL,NULL,NULL);
INSERT INTO doc(id,kind,title,status,seq,created,updated,supersedes,deleted_at,anchor,verify) VALUES('T-021','todo','快递业务·[默认] 到付超时介入复活原单','待办',21,'2026-12-17','2026-12-17',NULL,NULL,NULL,NULL);
INSERT INTO doc(id,kind,title,status,seq,created,updated,supersedes,deleted_at,anchor,verify) VALUES('T-022','todo','快递业务·[待裁决] 部分退款','待办',22,'2026-12-17','2026-12-17',NULL,NULL,NULL,NULL);
INSERT INTO doc(id,kind,title,status,seq,created,updated,supersedes,deleted_at,anchor,verify) VALUES('T-023','todo','快递业务·[待裁决] 退款失败补偿','待办',23,'2026-12-17','2026-12-17',NULL,NULL,NULL,NULL);
INSERT INTO doc(id,kind,title,status,seq,created,updated,supersedes,deleted_at,anchor,verify) VALUES('T-024','todo','快递业务·[待裁决] 关闭后迟到支付','待办',24,'2026-12-17','2026-12-17',NULL,NULL,NULL,NULL);
INSERT INTO doc(id,kind,title,status,seq,created,updated,supersedes,deleted_at,anchor,verify) VALUES('T-025','todo','快递业务·[待裁决] 多笔欠费的账户升级处置（冻结、人工追缴）','待办',25,'2026-12-17','2026-12-17',NULL,NULL,NULL,NULL);
INSERT INTO doc(id,kind,title,status,seq,created,updated,supersedes,deleted_at,anchor,verify) VALUES('T-026','todo','快递业务·[默认] 欠费硬拦截调用支付服务失败时 fail-open','待办',26,'2026-12-17','2026-12-17',NULL,NULL,NULL,NULL);
INSERT INTO doc(id,kind,title,status,seq,created,updated,supersedes,deleted_at,anchor,verify) VALUES('T-027','todo','快递业务·[实现时定] 欠费催收调度','待办',27,'2026-12-17','2026-12-17',NULL,NULL,NULL,NULL);
INSERT INTO doc(id,kind,title,status,seq,created,updated,supersedes,deleted_at,anchor,verify) VALUES('T-028','todo','快递业务·[实现时定] 渠道日终对账','待办',28,'2026-12-17','2026-12-17',NULL,NULL,NULL,NULL);
INSERT INTO doc(id,kind,title,status,seq,created,updated,supersedes,deleted_at,anchor,verify) VALUES('T-029','todo','快递业务·[待裁决] 离职日志表','待办',29,'2026-12-17','2026-12-17',NULL,NULL,NULL,NULL);
INSERT INTO doc(id,kind,title,status,seq,created,updated,supersedes,deleted_at,anchor,verify) VALUES('T-030','todo','快递业务·[待裁决] 岗位变更历史','待办',30,'2026-12-17','2026-12-17',NULL,NULL,NULL,NULL);
INSERT INTO doc(id,kind,title,status,seq,created,updated,supersedes,deleted_at,anchor,verify) VALUES('T-031','todo','快递业务·[默认] 入职申请即审','待办',31,'2026-12-17','2026-12-17',NULL,NULL,NULL,NULL);
INSERT INTO doc(id,kind,title,status,seq,created,updated,supersedes,deleted_at,anchor,verify) VALUES('T-032','todo','快递业务·[待裁决] 卡车司机就职渠道','待办',32,'2026-12-17','2026-12-17',NULL,NULL,NULL,NULL);
INSERT INTO doc(id,kind,title,status,seq,created,updated,supersedes,deleted_at,anchor,verify) VALUES('T-033','todo','快递业务·[待裁决] 培训记录录错、手机号变更的人工补救通道','待办',33,'2026-12-17','2026-12-17',NULL,NULL,NULL,NULL);
INSERT INTO doc(id,kind,title,status,seq,created,updated,supersedes,deleted_at,anchor,verify) VALUES('T-034','todo','快递业务·[待裁决] 偏远地区附加费、超重/超规格附加费','待办',34,'2026-12-17','2026-12-17',NULL,NULL,NULL,NULL);
INSERT INTO doc(id,kind,title,status,seq,created,updated,supersedes,deleted_at,anchor,verify) VALUES('T-035','todo','快递业务·[默认] 报价与下单之间不锁价，以落库结果为准','待办',35,'2026-12-17','2026-12-17',NULL,NULL,NULL,NULL);
INSERT INTO doc(id,kind,title,status,seq,created,updated,supersedes,deleted_at,anchor,verify) VALUES('T-036','todo','快递业务·[待裁决] 派送方式','待办',36,'2026-12-17','2026-12-17',NULL,NULL,NULL,NULL);
INSERT INTO doc(id,kind,title,status,seq,created,updated,supersedes,deleted_at,anchor,verify) VALUES('T-037','todo','快递业务·[待裁决] 班次','待办',37,'2026-12-17','2026-12-17',NULL,NULL,NULL,NULL);
INSERT INTO doc(id,kind,title,status,seq,created,updated,supersedes,deleted_at,anchor,verify) VALUES('T-038','todo','快递业务·[待裁决] 车辆调度、装载率、司机排班','待办',38,'2026-12-17','2026-12-17',NULL,NULL,NULL,NULL);
INSERT INTO doc(id,kind,title,status,seq,created,updated,supersedes,deleted_at,anchor,verify) VALUES('T-039','todo','快递业务·F-20 回程车调度恢复','待办',39,'2026-12-17','2026-12-17',NULL,NULL,NULL,NULL);
INSERT INTO doc(id,kind,title,status,seq,created,updated,supersedes,deleted_at,anchor,verify) VALUES('T-040','todo','快递业务·G-03 [默认] 撤并链超过 5 层或成环时转人工','待办',40,'2026-12-17','2026-12-17',NULL,NULL,NULL,NULL);
INSERT INTO doc(id,kind,title,status,seq,created,updated,supersedes,deleted_at,anchor,verify) VALUES('T-041','todo','快递业务·[默认] 中转时效只存标准值，不预估到达','待办',41,'2026-12-17','2026-12-17',NULL,NULL,NULL,NULL);
INSERT INTO doc(id,kind,title,status,seq,created,updated,supersedes,deleted_at,anchor,verify) VALUES('T-042','todo','快递业务·[待裁决] 同一手机号发送限流','待办',42,'2026-12-17','2026-12-17',NULL,NULL,NULL,NULL);
INSERT INTO doc(id,kind,title,status,seq,created,updated,supersedes,deleted_at,anchor,verify) VALUES('T-043','todo','快递业务·[待裁决] 长文案超过 VARCHAR(600) 的截断策略','待办',43,'2026-12-17','2026-12-17',NULL,NULL,NULL,NULL);
INSERT INTO doc(id,kind,title,status,seq,created,updated,supersedes,deleted_at,anchor,verify) VALUES('T-044','todo','快递业务·[待裁决] 渠道切换','待办',44,'2026-12-17','2026-12-17',NULL,NULL,NULL,NULL);
INSERT INTO doc(id,kind,title,status,seq,created,updated,supersedes,deleted_at,anchor,verify) VALUES('T-045','todo','快递业务·[待裁决] 网点管理','待办',45,'2026-12-17','2026-12-17',NULL,NULL,NULL,NULL);
INSERT INTO doc(id,kind,title,status,seq,created,updated,supersedes,deleted_at,anchor,verify) VALUES('T-046','todo','论文·核实指导教师姓名','已删除',46,'2026-12-17','2026-12-17',NULL,NULL,NULL,NULL);
INSERT INTO doc(id,kind,title,status,seq,created,updated,supersedes,deleted_at,anchor,verify) VALUES('T-047','todo','论文·修复 Word 保存','已删除',47,'2026-12-17','2026-12-17',NULL,NULL,NULL,NULL);
INSERT INTO doc(id,kind,title,status,seq,created,updated,supersedes,deleted_at,anchor,verify) VALUES('T-048','todo','论文·补运营端截图 3—5 张','已删除',48,'2026-12-17','2026-12-17',NULL,NULL,NULL,NULL);
INSERT INTO doc(id,kind,title,status,seq,created,updated,supersedes,deleted_at,anchor,verify) VALUES('T-049','todo','论文·确认图 3.1—3.5 的 SVG 在 Word 中是否正常显示','待办',49,'2026-12-17','2026-12-17',NULL,NULL,NULL,NULL);
INSERT INTO doc(id,kind,title,status,seq,created,updated,supersedes,deleted_at,anchor,verify) VALUES('T-050','todo','论文·目检 12 张 App 截图在 A4 版式下的缩放比例，必要时改为双图并','待办',50,'2026-12-17','2026-12-17',NULL,NULL,NULL,NULL);
INSERT INTO doc(id,kind,title,status,seq,created,updated,supersedes,deleted_at,anchor,verify) VALUES('T-051','todo','论文·目录只列两级、页码前置罗马正文重编、每章另起页 —— 需在 Word 中','待办',51,'2026-12-17','2026-12-17',NULL,NULL,NULL,NULL);
INSERT INTO doc(id,kind,title,status,seq,created,updated,supersedes,deleted_at,anchor,verify) VALUES('T-052','todo','论文·摘要 293 字、英文摘要 141 实词，已达标但需导师确认字数口径','待办',52,'2026-12-17','2026-12-17',NULL,NULL,NULL,NULL);
INSERT INTO doc(id,kind,title,status,seq,created,updated,supersedes,deleted_at,anchor,verify) VALUES('T-053','todo','论文·结论 640 汉字，若导师要求严格 600 字需再压 40 字','待办',53,'2026-12-17','2026-12-17',NULL,NULL,NULL,NULL);
INSERT INTO doc(id,kind,title,status,seq,created,updated,supersedes,deleted_at,anchor,verify) VALUES('T-054','todo','论文·表 5.2 为 12 行合并用例，若学院要求一行一编号需回退为 20 行','待办',54,'2026-12-17','2026-12-17',NULL,NULL,NULL,NULL);
INSERT INTO doc(id,kind,title,status,seq,created,updated,supersedes,deleted_at,anchor,verify) VALUES('T-055','todo','论文·首次查重最迟 2027-03-04 前完成，为二次查重留 15 天缓冲','待办',55,'2026-12-17','2026-12-17',NULL,NULL,NULL,NULL);
INSERT INTO doc(id,kind,title,status,seq,created,updated,supersedes,deleted_at,anchor,verify) VALUES('T-056','todo','论文·AIGC 检测比例 ≤ 30%，正文章节需人工改写降比例','待办',56,'2026-12-17','2026-12-17',NULL,NULL,NULL,NULL);
INSERT INTO doc(id,kind,title,status,seq,created,updated,supersedes,deleted_at,anchor,verify) VALUES('T-057','todo','论文·资料袋 9 项归档（含光盘与 AIGC 检测报告），2027-05-05','待办',57,'2026-12-17','2026-12-17',NULL,NULL,NULL,NULL);
INSERT INTO doc(id,kind,title,status,seq,created,updated,supersedes,deleted_at,anchor,verify) VALUES('T-058','todo','课程设计·报告“总结与体会”当前为 AI 辅助草稿（955 字），提交前由本人结合','待办',58,'2026-12-17','2026-12-17',NULL,NULL,NULL,NULL);
INSERT INTO doc(id,kind,title,status,seq,created,updated,supersedes,deleted_at,anchor,verify) VALUES('T-059','todo','课程设计·交付物位于 C','待办',59,'2026-12-17','2026-12-17',NULL,NULL,NULL,NULL);
INSERT INTO doc(id,kind,title,status,seq,created,updated,supersedes,deleted_at,anchor,verify) VALUES('T-060','todo','闭环任务·C-04 员工侧流程驱动（客服工作台）','待办',60,'2026-12-17','2026-12-17',NULL,NULL,NULL,NULL);
INSERT INTO doc(id,kind,title,status,seq,created,updated,supersedes,deleted_at,anchor,verify) VALUES('T-061','todo','搁置·G-01 实名认证与身份证信息','搁置',61,'2026-12-17','2026-12-17',NULL,NULL,NULL,NULL);
INSERT INTO doc(id,kind,title,status,seq,created,updated,supersedes,deleted_at,anchor,verify) VALUES('T-062','todo','搁置·G-02 缓存策略优化','搁置',62,'2026-12-17','2026-12-17',NULL,NULL,NULL,NULL);
INSERT INTO doc(id,kind,title,status,seq,created,updated,supersedes,deleted_at,anchor,verify) VALUES('T-063','todo','搁置·G-03 路由撤并链校验','搁置',63,'2026-12-17','2026-12-17',NULL,NULL,NULL,NULL);
INSERT INTO doc(id,kind,title,status,seq,created,updated,supersedes,deleted_at,anchor,verify) VALUES('T-064','todo','搁置·G-04 驿站运营','搁置',64,'2026-12-17','2026-12-17',NULL,NULL,NULL,NULL);
INSERT INTO doc(id,kind,title,status,seq,created,updated,supersedes,deleted_at,anchor,verify) VALUES('T-065','todo','搁置·G-05 运单生命周期剩余项','搁置',65,'2026-12-17','2026-12-17',NULL,NULL,NULL,NULL);
INSERT INTO doc(id,kind,title,status,seq,created,updated,supersedes,deleted_at,anchor,verify) VALUES('T-066','todo','搁置·G-06 安全加固与鉴权','搁置',66,'2026-12-17','2026-12-17',NULL,NULL,NULL,NULL);
INSERT INTO doc(id,kind,title,status,seq,created,updated,supersedes,deleted_at,anchor,verify) VALUES('T-067','todo','启用 fish 的 Trae Hook 并清理旧文档目录','已删除',67,'2026-12-17','2026-12-17',NULL,NULL,NULL,NULL);
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-001',1,'背景','背景','接口失败时返回什么结构。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-001',2,'决策','决策','成功返回裸 DTO；失败返回 RFC 9457 `ProblemDetail`，HTTP 状态由 `ErrorCode` 决定，自定义属性挂 `code`、`timestamp`。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-001',3,'原因','原因','避免 HTTP 状态与 body 业务码重复表达；网关、日志、前端都能按标准结构直接识别。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-002',1,'背景','背景','密码如何存储。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-002',2,'决策','决策','`auth_password.password_hash` 存 BCrypt 哈希，`hash_algo` 记录算法。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-002',3,'原因','原因','不可逆、自带盐，库泄露后无法还原明文。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-003',1,'背景','背景','用账号名还是手机号登录。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-003',2,'决策','决策','`auth_account.phone` 唯一，登录只接受手机号。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-003',3,'原因','原因','减少一套账号命名规则，注册即验证手机号归属。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-004',1,'背景','背景','一个账号可以有多个角色，且后续可能扩展。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-004',2,'决策','决策','`auth_role` 字典 + `auth_account_role` 多对多，无有效期字段。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-004',3,'原因','原因','单列无法表达多角色；永久授予避免引入授权时效逻辑。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-005',1,'背景','背景','会话如何建模。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-005',2,'决策','决策','`auth_session` 每次登录插入一行，`session_id` 为服务端会话标识，记录 `pwd_version` 快照与过期时间。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-005',3,'原因','原因','多设备天然分离，可按会话单独失效，不必按账号整体踢下线。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-006',1,'背景','背景','长期令牌在库中怎么存。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-006',2,'决策','决策','只存 `SHA-256(refresh_token)`，原值仅发给客户端。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-006',3,'原因','原因','库泄露时无法直接冒用长期令牌；哈希不可逆且比 BCrypt 快，适合高频校验。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-007',1,'背景','背景','短期令牌校验如何做到低延迟。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-007',2,'决策','决策','短期令牌存 Redis 并设 TTL，到期后用 refresh 换新。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-007',3,'原因','原因','避免每次请求查库；TTL 天然实现无感续签。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-008',1,'背景','背景','`a_run_env/auth.env` 怎么进入 Spring 环境。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-008',2,'决策','决策','`spring.config.import: optional:file:../a_run_env/auth.env[.properties]`，用扩展名提示按 properties 解析。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-008',3,'原因','原因','Boot 不原生读取 `.env`；`KEY=VALUE` 语法与 properties 兼容，无需重命名或依赖 IDE 插件。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-009',1,'背景','背景','`@RestControllerAdvice` 与业务异常放哪个包。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-009',2,'决策','决策','`me.feseis.fish.auth.exp`。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-009',3,'原因','原因','项目所有者指定；功能上等价于 exception，不额外抽象。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-010',1,'背景','背景','是否需要区分登录设备。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-010',2,'决策','决策','当前 `auth_session` 不存 `client_type`、`device_id`、`device_name`。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-010',3,'原因','原因','先收敛认证主链路；后续需要「在线设备列表」「按设备踢下线」时再补，见待办 `F-01`。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-011',1,'背景','背景','项目文档如何组织才能控制上下文用量。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-011',2,'决策','决策','`规范/`、`决策日志/`、`待办/`、`搁置/`、`接口契约/`、`操作手册/`、`草稿/`、`建库/` 分层；每份文件头部标注状态、用途、更新时间；AGENTS.md 只放文档地图。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-011',3,'原因','原因','一个文件只回答一个问题，AI 按需加载；单点事实避免同一结论散落多处。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-012',1,'背景','背景','首次推送 GitHub 前，哪些本地文件应排除、哪些应保留。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-012',2,'决策','决策','`a_run_env/*.env` 忽略，只提交模板 `a_run_env_example/auth.env`；`.idea/` 不全量忽略，`runConfigurations/`、`gradle.xml`、`vcs.xml` 等团队配置入库，本机文件由 `.idea/.gitignore` 排除；安卓构建产物由 `app/.gitignore` 的 `/build` 兜底，另补 `app/.cxx/`、`app/release/`。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-012',3,'原因','原因','env 含数据库密码，推送后需轮换，提前拦住成本最低；`.idea` 共享配置体积小、能让成员开箱即用，而 `workspace.xml` 之类天然易冲突。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-013',1,'背景','背景','`spring.config.import: optional:file:../a_run_env/auth.env[.properties]` 在 IDE 直接运行时找不到文件，`optional:` 静默跳过，启动报 `AUTH_DB_URL` 占位符未解析（`Driver com.mysql.cj.jdbc.Driver claims to not accept jdbcUrl, ${AUTH_DB_URL}`）。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-013',2,'决策','决策','以仓库根为唯一约定 cwd。`application.yml` 改为 `optional:file:./a_run_env/auth.env[.properties]`；`auth-server8081/build.gradle.kts` 的 `bootRun` 固定 `workingDir = rootProject.projectDir`；IDE 运行配置 Working directory 设为 `$PROJECT_DIR$`。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-013',3,'原因','原因','`file:` 相对路径按进程 cwd 解析，原写法只在本机 cwd 恰为模块目录时成立；统一到仓库根后 Gradle 与 IDE 两种启动方式行为一致。曾被放弃的方案：保留 `../` 并要求 cwd 为模块目录（IDE 默认值不可控），以及写成绝对路径（不可移植）。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-014',1,'背景','背景','登录接口未实现时，安卓端登录页如何落地。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-014',2,'决策','决策','启动页 `MainActivity` 仅保留空白背景与一个「去登录」按钮，显式跳转 `LoginActivity`；登录页用 `MaterialButtonToggleGroup` 提供密码/验证码两种模式，只做本地校验并 Toast 提示，不发起网络请求。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-014',3,'原因','原因','`/auth/login` 仍规划中，先固定页面结构与入口；后续把本地校验替换为真实请求即可，不返工页面。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-015',1,'背景','背景','密码登录与验证码登录是否各自定义响应体、短信失败如何编码。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-015',2,'决策','决策','两种登录共用 `LoginResponse`，`bean/dto/login` 只保留 `LoginOnPasswordRequest`、`LoginOnPhoneOnlyRequest`、`LoginResponse` 三个文件；新增错误码 `SMS_WRONG`、`SMS_EXPIRED`；发送验证码时未注册手机号复用 `NO_ACCOUNT`，不自动建号，由前端引导注册。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-015',3,'原因','原因','响应字段完全一致，双份 DTO 只会带来维护分叉；两个短信错误码与 `auth_login_log.fail_reason` 既有注释词表一致，无需迁移脚本；不自动建号避免未完成注册流程就产生脏账号。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-016',1,'背景','背景','`fish-logo.png`（1254×1254、RGB 无 alpha、白底）如何做成启动器图标，是否裁掉白边、是否按图形本体对齐。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-016',2,'决策','决策','不裁图，整张原图保留白边；自适应图标前景按 108dp 画布的 70%（75.6dp）居中贴入，白底与图标背景同色（`#FFFFFF`），按 mdpi~xxxhdpi 预烘焙 108/162/216/324/432 px 位图；不做非白像素外接框对齐，直接用整图几何中心。旧版图标（API < 26）覆盖原 webp：方形铺满、圆形按整图加圆形蒙版。移除 `<monochrome>` 层。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-016',3,'原因','原因','原图图形本体实测只占高度 62.7%（宽 95.6%），按 70% 画布后本体约 47.4dp×72.3dp，符合安全区高度要求；`<monochrome>` 需要单色 alpha 蒙版，白底位图会渲染成实心方块，去掉后 Android 13 主题图标回退为原彩色图标。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-017',1,'背景','背景','登录页视觉单薄、缺少注册入口，且 DayNight 主题在深色模式下会让白卡片上的输入框文字不可读。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-017',2,'决策','决策','登录/注册/首页统一为 `bg_auth_background` 渐变（`fish_bg_top`→`fish_bg_bottom`）+ 圆角 24dp 白色 `MaterialCardView`；新增 `RegisterActivity`（手机号、验证码、密码、确认密码，注册成功自动登录跳首页）；`Base.Theme.Fish` 在 `values/` 与 `values-night/` 都改为 `Theme.Material3.Light.NoActionBar`；文案颜色改用显式色值 `fish_text_primary` / `fish_text_secondary`。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-017',3,'原因','原因','页面主色为浅色品牌底，只有固定 Light 才能保证输入框与文字对比度；注册与登录共用同一视觉骨架，减少后续维护分歧。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-018',1,'背景','背景','开发调试阶段后端跑在局域网另一台机器上，写死 `BuildConfig` 基址每次换网络都要重新编译。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-018',2,'决策','决策','地址存 `SharedPreferences`（`fish_prefs` / `auth_base_url`），**不设默认值**，必须由用户在首页「连接局域网」手动填写；`HttpAuthApi` 每次请求实时读取，保存即生效；首页调试面板只在 `BuildConfig.DEBUG` 显示。网络层不引第三方库，用 `HttpURLConnection` + `org.json`，refresh 令牌交给 `CookieManager`。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-018',3,'原因','原因','地址未配置时统一返回 `ENDPOINT_MISSING`，避免误连到旧地址；不新增 OkHttp 依赖，减少构建期下载与离线风险。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-019',1,'背景','背景','认证服务与客户端的未完成事项混在一个文件里，检索和收尾容易漏项。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-019',2,'决策','决策','已迁移为 `agent/docs` 待办条目（T-001~T-060）：原按模块拆分的条目保留在 T-001~T-060，原编号体系 `S-/F-/E-/L-` 全局连续、不按文件重置；待办索引见 S-009。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-019',3,'原因','原因','按模块读待办可减少上下文；索引层保证「唯一待办入口」不变，仍符合文档地图约定。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-020',1,'背景','背景','release 包如何签名，高德所需的两个 SHA1 从哪来。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-020',2,'决策','决策','仓库根生成 `keystore/fish-release.jks`（PKCS12、RSA 2048、alias `fish`、有效期 10000 天）；密码写 `key.properties`，`.gitignore` 排除 `keystore/` 与 `key.properties`；`app/build.gradle.kts` 配置阶段读取并挂到 `release`，文件缺失时回退 debug 签名。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-020',3,'原因','原因','release 不能沿用公开密码的 debug 证书；私钥与密码分离且都不入库，避免泄露；条件挂载保证没有密钥的机器仍能构建。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-021',1,'背景','背景','寄件表单的寄出点与送达点如何落库，一个「地址」由哪些维度描述。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-021',2,'决策','决策','- 一个地址拆三层：语义层 `province`/`city`/`district`/`detail_addr`/联系人电话；几何层 `lng`/`lat`；实体层 `adcode`/`poi_id`/`poi_name`。
- 坐标系全程统一高德 GCJ-02，不混入 WGS-84 或 BD-09，字段注释显式标注坐标系；高德 `location` 语义为「经度,纬度」，经度在前。
- 坐标拆 `lng`/`lat` 两列存 `DECIMAL(10,6)`，不用 `FLOAT`/`DOUBLE`、不用拼接字符串、不用 MySQL `POINT`/`GEOMETRY`。
- 权威顺序：`detail_addr` 为 `NOT NULL`，是唯一可送达依据；`lng`/`lat` 业务上允许为空，只用于打点、算距离与网点分区。
- 冲突以用户最终确认为准：地图拖拽后的坐标覆盖 POI 自带坐标；手输详细地址优先于 POI 标准地址。
- 运单内联 `sender_*`/`receiver_*` 快照，不存 `address_id` 外键；用户地址簿另设 `user_address` 供表单选择。
- 服务端提交时用坐标反查 `adcode` 与前端传值比对，不一致以反查结果覆盖并回写省市区文本。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-021',3,'原因','原因','快递员实际按「小区 + 楼栋 + 门牌 + 电话」送达，文本地址才是最可靠的送达依据，坐标只能辅助；POI 提供稳定地点身份，可防手误与坐标漂移；运单是历史凭证，用户改地址簿或高德 POI 变更都不得改写已下单地址；跨坐标系混存会造成几百米级偏移；`POINT`/`GEOMETRY` 在 `SRID 4326` 下语义为 WGS-84，与 GCJ-02 概念冲突且需额外 TypeHandler。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-022',1,'背景','背景','寄出点与送达点如何落库；同一栋楼不同门牌会产生大量重复行；重复解析地址会反复消耗高德 Web 服务配额。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-022',2,'决策','决策','- 一个地址拆三层：行政区（`province`/`city`/`district`/`adcode`）、锚点（`poi_id`/`poi_name`）、门牌（`detail_addr`）。
- 录入链路固定为「定位反查省市区 → 选附近 POI → 填门牌」，**POI 必选**，因此坐标必然存在；不存在「纯文本地理编码」录入路径。
- 拆两张表：`geo_address` 全局共享地理缓存；`user_address` 用户地址簿。
- 缓存键 `poi_id`，`NOT NULL` 且唯一；命中即不再调用高德。命中判定不需要联网，这是缓存能被复用的前提。
- `detail_addr` 属用户语义，只存 `user_address`；同一 POI 下不同楼层/门牌只多一行用户条目，不污染缓存。
- 主键命名规则：主键 = 表名 + `_id`，跨表引用用全名。即 `geo_address_id`、`user_address_id`；弃用 `address_id`、`addr_id` 这类模糊命名。
- `user_address` 唯一键 `(account_id, geo_address_id, detail_addr, contact_name, contact_phone)`。`contact_name` 参与唯一键，允许同一地址使用不同收件人称谓。
- 软删除 + 复活：`deleted_at` 不参与唯一键；插入撞键后回查，若命中已软删行则更新全部业务字段并置空 `deleted_at`，`created_at` 保留原值。
- 默认地址不落库，由 App 端本地记录（按账号映射 `user_address_id`）。
- 坐标系统一 GCJ-02，`lng`/`lat` 拆 `DECIMAL(10,6)` 两列；入库坐标为 **POI 自身坐标**（`pois[].location`），不是用户定位点。
- 直辖市与省直辖县高德 `city` 返回空，入库时以 `province` 填充。
- 运单内联地址快照，不存 `geo_address_id`；缓存行更新不得改写历史订单。
- `geo_address` 永不物理清理，避免 `user_address.geo_address_id` 悬空。
- 并发不安全部交给唯一索引裁决；具体用 upsert 还是「先查后写 + 兜底异常」留到编码阶段定。
- 调用时序：首次录入（`regeo` + `extensions=all`，从返回 `pois` 中选点）**1 次**；`pois` 里没有目标时 fallback 周边/关键字搜索再 +1；再次选中同一 `poi_id` **0 次**；下单 **0 次**。
- `geo_address` 只存业务必需字段，不保存高德原始响应：保留 `raw_json` 只会带来列膨胀且无查询价值。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-022',3,'建表语句','建表语句','```sql
CREATE TABLE geo_address (
  geo_address_id CHAR(36)      NOT NULL COMMENT ''地理缓存主键 UUID'',
  poi_id         VARCHAR(64)   NOT NULL COMMENT ''高德 POI ID，缓存键'',
  poi_name       VARCHAR(128)  NULL     COMMENT ''POI 名称，如「XX小区」'',
  adcode         CHAR(6)       NULL     COMMENT ''高德行政区划码'',
  province       VARCHAR(32)   NULL,
  city           VARCHAR(32)   NULL     COMMENT ''直辖市/省直辖县高德返回空，入库时以 province 填充'',
  district       VARCHAR(32)   NULL,
  lng            DECIMAL(10,6) NOT NULL COMMENT ''GCJ-02 经度，取自 POI 坐标'',
  lat            DECIMAL(10,6) NOT NULL COMMENT ''GCJ-02 纬度，取自 POI 坐标'',
  created_at     DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at     DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (geo_address_id),
  UNIQUE KEY uk_poi (poi_id),
  KEY idx_adcode (adcode)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 ROW_FORMAT=DYNAMIC COMMENT=''地址地理缓存'';

CREATE TABLE user_address (
  user_address_id CHAR(36)     NOT NULL COMMENT ''用户地址条目 UUID'',
  account_id      CHAR(36)     NOT NULL,
  geo_address_id  CHAR(36)     NOT NULL COMMENT ''→ geo_address.geo_address_id'',
  contact_name    VARCHAR(32)  NOT NULL,
  contact_phone   VARCHAR(20)  NOT NULL,
  detail_addr     VARCHAR(200) NOT NULL COMMENT ''栋/单元/楼层/门牌'',
  tag             VARCHAR(16)  NULL     COMMENT ''家/公司/学校，仅展示'',
  created_at      DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at      DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  deleted_at      DATETIME     NULL     COMMENT ''软删除；复活时置空'',
  PRIMARY KEY (user_address_id),
  UNIQUE KEY uk_account_recipient (account_id, geo_address_id, detail_addr, contact_name, contact_phone),
  KEY idx_geo (geo_address_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 ROW_FORMAT=DYNAMIC COMMENT=''用户地址簿'';
```');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-022',4,'原因','原因','- 快递按「小区 + 楼栋 + 门牌 + 电话」送达，文本门牌是唯一可靠送达依据，坐标只用于打点、算距离与网点分区。
- 同楼不同楼层、同地址不同收件人的差异全部落在用户维度，缓存层只保留地理事实，重复行从「用户数 × 条目数」降到「唯一 POI 数」。
- 缓存键必须是不调 API 就能判定命中的稳定标识，`poi_id` 满足；文本地址不满足，同一地点写法各异。
- `regeo` 传 `extensions=all` 会同时返回 `addressComponent` 与 `pois`，一次调用即可拿到省市区与候选锚点，常规录入只花 1 次配额。
- 默认地址属客户端偏好，落库会引入跨端同步与「多默认」互斥逻辑，收益低于成本。
- `geo_address` 一旦清理就会让引用悬空，而其量级极小，直接定为不清理。
- 唯一键包含 `contact_name` 与 `contact_phone`，使「同一地址、不同收件人」成为不同条目，符合快递实际投递对象语义；代价是改名等于新条目，因此编辑必须走按 `user_address_id` 的更新接口，不得复用新增接口。
- 高德服务条款对长期存储有限制，只存业务必需字段可减少该风险面；商用前需再评估授权。

与 D-021 的关系：替代 D-021 中的 `user_address` 单表结构（原表内联 `adcode`/`poi_id`/`lng`/`lat`）；D-021 其余结论（文本权威、GCJ-02、运单内联快照、服务端反查 adcode）继续有效。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-023',1,'背景','背景','D-022 的建表语句没有显式 collation，`user_address.account_id` 未按新命名规则改名，`geo_address.adcode` 允许 NULL；而运单的 `sender_adcode` / `receiver_adcode` 是计费与揽派反查的硬前置。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-023',2,'决策','决策','- `geo_address.adcode` 改为 `CHAR(6) NOT NULL`；高德反查未返回 adcode 时拒绝缓存与下单。
- `geo_address`、`user_address` 所有字符列显式 `COLLATE utf8mb4_general_ci`，表尾补 `ROW_FORMAT=DYNAMIC`。
- `user_address.account_id` 改名 `auth_account_id`，`uk_account_recipient` 同步改列名。
- `waybill.sender_adcode`、`waybill.receiver_adcode` 改为 `CHAR(6) NOT NULL`；`waybill.pay_method` 改为 `TINYINT UNSIGNED NOT NULL`。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-023',3,'原因','原因','跨表 join 避免 1267；跨表引用必须用全名；计费链路不允许 adcode 为空；支付单建单时机依赖 `pay_method`，不允许下单时未选。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-024',1,'背景','背景','运单取消或退回时，未支付的寄付单与到付单没有关闭通道；到付超时介入与欠费结清若新建支付单，旧单会永远停在 `6` / `4`，欠费硬拦截永不解除；退回场景的 `event_outbox.biz_type` 没有合法值。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-024',2,'决策','决策','- `event_outbox.event_type=3` 由「创建退款」改为「业务终止（关单+退款）」。运单进入 `6已取消` 或 `8退回中` 时同一事务写入：取消场景 `biz_type=2 + waybill_cancel_id`，退回场景 `biz_type=1 + waybill_id`，两者都填 `waybill_id`。
- 支付服务消费：按 `waybill_id` 查 `biz_type=1` 的支付单；`status IN (1,3,6)` 置 `4已关闭`；`status=2` 建全额退款；无支付单直接成功。
- `refund_source` 由事件 `biz_type` 映射：`2 → 1运单取消`，`1 → 4运单退回`。
- 到付超时人工介入走 `6→1`，欠费结清走 `4→1`，均复活原单，不新建支付单。
- 支付成功撞 `uk_paid_biz` 时，本单不写 `paid_biz_key`，置 `status=2`、备注「重复支付，待人工退款」。
- 欠费催收用 `payment_reminder.remind_type=2` 留痕，第 1/3/7 天发送，以 `payment.closed_at` 为基准。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-024',3,'原因','原因','补齐关单通道，避免用户为已终止业务付款；复活原单消除欠费死锁与迟到回调撞唯一键；单一事件同时覆盖取消与退回。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-025',1,'背景','背景','人员草稿一方面写「申请提交后系统同步核验，无人工待审窗口」，另一方面在审核事务里再次 INSERT `approval`，会撞 `uk_biz`。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-025',2,'决策','决策','申请提交即审核，一个事务内完成：校验凭证与账号 → 原子核销 `staff_training.voucher_used_at` → INSERT `staff_apply` → INSERT `approval(status=2, audit_operator_type=1)` → INSERT/UPDATE `logistics_staff` → INSERT `event_outbox`。任一环节失败整笔回滚，凭证保持未使用。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-025',3,'含义','含义','不产生待审状态，不设驳回回滚；一个凭证最多对应一条成功申请单；`approval.status` 实际只出现 2，保留 1/3/4 为通用表结构与未来人工复核留位。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-025',4,'原因','原因','消除重复写入 `approval`，与已裁决口径一致。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-026',1,'背景','背景','撤并只迁移 `logistics_site_area`，下级网点、员工、车辆会悬挂在停用网点；`direction=2` 的端点校验与撤并解引用冲突；在途退回在货未到达时用「最后已完成段」取起点，会选错网点。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-026',2,'决策','决策','- 撤并只允许同 `site_type` 之间进行。一个事务内：旧网点置停用、写 `logistics_site_merge`、迁移 `logistics_site_area`（仅 `site_type=1`）、迁移下级 `parent_logistics_site_id`、迁移 `logistics_staff.logistics_site_id` 与 `vehicle.logistics_site_id`。
- `direction=2` 只强制 `transport_line_id` 存在；起终点允许是撤并解引用后的新网点，未撤并时仍等于线路端点。
- 在途退回：发起时只写 `waybill_return`、置 `8`、写动作码 9；若存在正向在途段，第一张退回交接单延迟到该段到达并置 `status=2` 后创建。
- 每条 `route_rule.current_site_id` 必须等于对应 `transport_line.origin_site_id`。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-026',3,'原因','原因','消除悬挂引用、必失败的校验与错误的退回起点；保证规则给出的下一跳从当前网点出发。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-027',1,'背景','背景','计费规则的表结构已定，但接口行为、错误码与数值舍入在草稿里没有落地口径。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-027',2,'决策','决策','- 接口 `POST /logistics/price/quote`，放物流服务；只试算不落库，下单时再调一次并以落库结果为准。
- 寄收关系由 adcode 前缀判定：前 2 位不同为跨省；前 2 位相同且属于 `11/12/31/50` 为同城；前 4 位相同为同城；其余为省内。判定在代码中完成，不落表。
- 计费重量不做体积重，按续重单位向上取整：`units = ceil((weight - first_weight) / extra_unit)`。
- 金额统一 `BigDecimal` + `ROUND_HALF_UP` 保留 2 位；保价费取 `max(申报价值 × 费率, 最低保价费)`。
- 未申报保价时 `insuredFee=0.00`、`insuranceRuleId=null`；申报保价但无启用规则返回 500 `INSURANCE_RULE_MISSING`。
- 申报价值超过规则 `max_declared_value`（非 NULL 时）返回 422 `INSURANCE_LIMIT_EXCEEDED`。
- 错误响应沿用 RFC 9457 `ProblemDetail`，挂 `code` 与 `timestamp`，不引入统一壳。
- 报价接口暂不鉴权，物流服务鉴权方案统一在运单接口前定。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-027',3,'原因','原因','先把最小独立的业务纵切跑通，用它固定物流服务的 `controller / service / mapper / dto / exp` 骨架，后续地址、运单、路由复用同一套结构。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-028',1,'背景','背景','D-022 只定了表结构与录入流程，没有定接口形态、POI 归属行政区怎么取、令牌如何校验。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-028',2,'决策','决策','- 接口放物流服务：`GET /logistics/address/regeo`、`GET/POST /logistics/address/user`、`PUT/DELETE /logistics/address/user/{id}`。
- `regeo` 走高德 `v3/geocode/regeo`，`extensions=all`、半径 1000m、`sortrule=distance`，只返回不落库。
- 高德 POI 对象不返回 `adcode`/`pname`/`cityname`/`adname`，行政区一律取定位点的 `addressComponent`。语义正确：用户选的是自己位置附近的锚点，归属行政区由自己的定位决定。
- `regeo` 的 `adcode` 为空时返回 404 `ADDRESS_NOT_FOUND`，不落库。
- 地址簿鉴权：物流服务把 `Authorization: Bearer` 转发到 auth `POST /auth/verify` 换取 `accountId`，不在本地解析令牌；auth 返回 4xx 映射 401 `UNAUTHORIZED`，连不通映射 502 `AUTH_UNAVAILABLE`。
- 新增地址先按 `poi_id` 命中 `geo_address`，命中则刷新地理字段并复用，未命中才插入；并发撞 `uk_poi` 时回查已有行。
- 地址簿撞 `uk_account_recipient`：未删除行返回 409 `ADDRESS_DUPLICATED`；已软删行原地复活，`deleted_at` 置空、`tag` 覆盖、`created_at` 保留。
- 编辑地址换了 POI 时，同步把 `user_address.geo_address_id` 指向新缓存行。
- 高德 Key 走 `AMAP_WEB_KEY`，只落 `a_run_env/logistics.env`，`a_run_env_example` 只放占位符。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-028',3,'实测','实测','Key 为 Web 服务类型时，`regeo`（`extensions=all`）在 1000m 半径下返回 30 条 POI，字段为 `id/name/type/tel/direction/distance/location/address/poiweight/businessarea`，无行政区字段。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-028',4,'补充','补充','`place/text`（关键字搜索）返回的 POI 同样**不含** `adcode`，只有 `adname`（区名）、`cityname`、`pname`。因此新增任何「POI 搜索」类数据来源（如驿站批量导入）时，必须对选中 POI 的坐标再调一次 `regeo`，用 `addressComponent.adcode` 补齐后才能写 `geo_address`。`adcode` 不可用区名替代：区名全国重名，且计费按前 2/4 位判定、网点反查按 `adcode` 唯一键匹配。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-028',5,'原因','原因','把 POI 行政区缺失、令牌校验、软删复活三个容易在实现期临时拍板的点固定下来，避免后续运单空运单地址时口径不一致。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-029',1,'背景','背景','运单号、交接单号、支付单号、退款单号都是「前缀 + yyMMdd + 定长日序号」，草稿只定了格式，没定生成方式。实现期容易因为「Redis INCR 更简单」临时决定。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-029',2,'决策','决策','- 所有对外单号由数据库序列表生成，不用 Redis。
- 每个服务在自己的库里建同构的 `biz_seq` 表，主键 `(biz, seq_date)`：物流库存 `WAYBILL`、`HANDOVER`，支付库存 `PAYMENT`、`REFUND`。
- 取号在业务事务内执行两条语句：

```sql
INSERT INTO biz_seq (biz, seq_date, current_seq) VALUES (?, ?, LAST_INSERT_ID(1))
ON DUPLICATE KEY UPDATE current_seq = LAST_INSERT_ID(current_seq + 1);
SELECT LAST_INSERT_ID();
```

- 日期按 `Asia/Shanghai` 取值，不依赖 JVM 默认时区。
- 唯一索引 `uk_waybill_no` 等作为最后兜底，撞键重试最多 3 次。
- 序号超过格式位数上限直接抛错，不静默扩位。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-029',3,'原因','原因','单号是不可重建的业务事实，必须与业务数据同库同事务。Redis 在本项目只承担短期令牌与可重建缓存（项目规范 §2、D-007），未强制持久化，重启或掉电会造成重号、跳号，而唯一索引只能报错、无法恢复序号。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-030',1,'背景','背景','V1 的 `handover.departed_at` 为 `NOT NULL`、`status` 只有在途/已到达，无法支持「先扫码装车、后发车」；运单不存当前网点，装车时校验「下一跳线路」需要反推历史交接记录；运单没有任何签收人字段，他人代收无处登记。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-030',2,'决策','决策','- `handover.departed_at` 改可空，`status` 增加 `0待发`。交接单创建后为待发，装车可分批提交并幂等跳过，发车时写 `departed_at` 并置 1。
- `waybill` 增加 `current_site_id`：揽收时写寄件 adcode 归属网点，交接单到达时更新为 `to_site_id`。装车校验直接比较该快照，不再反推。
- `waybill` 增加 `sign_type`、`sign_name`、`sign_phone`：本人签收可空，他人代收必填姓名与手机号。驿站取件的取件人信息将来落 `station_parcel`，不占这三个字段。
- 放开 `2已揽收 → 4派送中`，用于揽收网点同时是派送网点的同城件。
- 交接单由在职员工创建，`from_site_id`/`to_site_id` 由线路带出，调用方不选线路。装车时由 `RouteResolver` 算出运单下一跳，与交接单线路不一致则拒绝。
- 交接单创建权限暂不区分调度与网点管理员，`logistics_staff.staff_role` 现有词表没有对应角色，先用「任意在职员工」，角色扩展另行处理。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-030',3,'原因','原因','真实场站是调度排班次、现场逐件扫码、司机核验任务后发车，司机不选线路。原表结构只支持「已发车」的交接单，与装车顺序冲突；运单网点快照把每次装车的校验从多次历史查询降为一次字段比较；签收人信息是派送员的法定义务，必须有落点。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-030',4,'迁移','迁移','V6。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-031',1,'背景','背景','原决策日志未单列问题；决策、原因与影响见下。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-031',2,'决策','决策','- 支付单号 `P + yyMMdd + 8 位日序号`，payment 库自建 `biz_seq`，`biz` 取 `PAYMENT`、`REFUND`。
- 建单按 `biz_type + biz_id` 幂等，`status IN (1,2,6)` 视为未终结，命中直接返回已有单。
- 寄付（`payMethod=1`）由 logistics 下单事务内同步调 `POST /payment/orders`，失败整笔回滚。
- 到付（`payMethod=2`）下单不建单，等运单进入 `4派送中` 再建，属 5-3。
- 当前只接模拟渠道（`pay_channel=1`），支付宝沙箱留到 5-2。
- 模拟支付用条件更新 `WHERE pay_channel=1 AND status IN (1,3,6)` 抢唯一赢家；同业务已有成功单时，本单记重复支付，不写 `paid_biz_key`。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-031',3,'原因','原因','`payment_no` 注释已声明可直接作渠道 `out_trade_no`，无需另加列；寄付必须与运单同生共死，否则会出现无法支付也无法揽收的孤儿运单；重复支付不能覆盖 `paid_biz_key`，否则唯一键会把正常回调打成异常。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-031',4,'迁移','迁移','payment V2。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-032',1,'背景','背景','原决策日志未单列问题；决策、原因与影响见下。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-032',2,'决策','决策','- 不引官方 SDK，移植 `cloudman` 项目的极简客户端：JDK `HttpClient` + `SHA256withRSA` 手写签名，只覆盖 `alipay.trade.precreate`、`alipay.trade.query`、异步通知验签。
- 三条签名规则原样保留：请求签名包含 `sign_type` 且用原始值；同步响应验签用业务节点原始文本；异步通知验签剔除 `sign` 与 `sign_type`。
- `payment_no` 直接作 `out_trade_no`，不新增渠道商户订单号列。
- `payment` 增加 `channel_pay_url` 存 precreate 的 `qr_code`（V3）。
- 支付渠道由订单入参 `payChannel` 决定，不做全局开关；logistics 下单透传，不传默认 1。
- 模拟渠道的渠道字段统一写 `MOCK-T-{paymentNo}`，退款写 `MOCK-R-{refundNo}`，保证与沙箱同一数据形态。
- 入账三态：正常、重复通知幂等、关闭后迟到支付（置 2、记 `pay_remark`、不占 `paid_biz_key`）。
- 异步通知公开无鉴权，安全性完全依赖验签；返回纯文本 `success`，金额与本地不一致返回 `failure`。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-032',3,'原因','原因','官方 SDK 会带入 fastjson 与 httpclient4，与 Spring Boot 4 的 Jackson 3 并存增加依赖面；模拟渠道是沙箱不可用时的降级备份，必须与沙箱共享同一套字段与状态机，只在渠道适配层分叉。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-032',4,'迁移','迁移','payment V3。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-033',1,'背景','背景','原决策日志未单列问题；决策、原因与影响见下。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-033',2,'决策','决策','`service` 只留以 `Service` 结尾的业务编排类；无状态复用件（单号生成、状态/权限守卫、费用关系推导）移到 `support`；路由子域（`RouteResolver`、`RoutingSnapshot`、`RoutingValidator`、`RoutingValidationRunner`）整体移到 `routing`。判定规则写入规范 §5，新增子域包先改规范表。`RoutingValidationRunner` 增加 `logistics.routing.validate-on-startup` 开关，默认 `true`。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-033',3,'原因','原因','`service` 包曾混入 9 个非 Service 类，违反规范 §5「service 只做业务编排」，导致按包名无法判断职责。方案 A 比「全部平铺到 service」更能体现子域边界，也比「每个类单独建包」更轻。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-033',4,'影响','影响','logistics 新增 `support`（5 类）、`routing`（4 类）；payment 新增 `support`（1 类）；7 个 Service 的 import 已同步。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-034',1,'背景','背景','原决策日志未单列问题；决策、原因与影响见下。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-034',2,'决策','决策','`server8084-sms` 提供唯一发送接口 `POST /sms/send`；auth 删除 `sender` 包（`SmsSender`、`PboxSmsSender`），改由 `client/SmsClient` 调短信服务。模板以 `SmsTemplate` 枚举进代码，共 5 个：`LOGIN_CODE`、`PAY_REMIND`、`PAY_REMIND_FINAL`、`ARREARS_REMIND`、`ARRIVAL_NOTICE`。幂等键 `request_id` 由调用方生成，先查后发，重放返回首次结果；发送失败也返回 HTTP 200 + `result=2`，由调用方检查。落库前脱敏：验证码替换 `******`，支付链接只留 `scheme://host` 与末段短码。pbox 凭证只留在 `sms.env`。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-034',3,'原因','原因','短信是各服务共用的基础设施，凭证、重试、脱敏、幂等应由一处承担；auth 直连 pbox 会让每个新调用方重复实现一遍。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-034',4,'影响','影响','auth 新增 `client/SmsClient`，`AuthProperties.Sms` 去掉 `Pbox` 加 `baseUrl`，`AuthBeanConfig` 的 `pboxRestClient` 改名 `smsRestClient`；`auth.env` 删 3 个 `PBOX_*`、加 `SMS_SERVICE_URL`。sms 新增 13 个类，无新迁移（`sms_record` 已足够）。契约见 `sms-server接口契约.md`。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-035',1,'背景','背景','原决策日志未单列问题；决策、原因与影响见下。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-035',2,'决策','决策','新增 `auth-api`、`payment-api`、`sms-api` 三个纯 Java 模块，放服务间 DTO、路径常量与码值；服务模块的对外模型从 `dto` 改名为 `vo`，统一后缀 `ReqVO` / `RespVO`。服务间接口统一 `/xxx/internal/**`：`/auth/internal/verify`、`/payment/internal/orders`、`/sms/internal/send`；对外 `/auth/verify` 保留给 App。高德返回结构改放 `client/model/amap`，由 `AddressService` 映射成 `RegeoRespVO`。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-035',3,'原因','原因','此前同一份 DTO 同时服务 App 和内部调用，`PaymentCreateRequest` 是最典型的一例；内部加字段会污染外部契约。按 yudao-cloud 的模块 API 模式拆分后，双方编译期使用同一份类，同时外部与内部契约互不影响。`contract` 继续只放 Android 也依赖的跨端常量。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-035',4,'影响','影响','logistics 17 个类、auth 7 个类、payment 1 个类改名为 VO；删除 6 个 client 内镜像 record；新增 3 个 `xxx-api` 模块与 10 个类；3 个服务增加对 api 模块的依赖；4 份接口契约同步路径。无数据库迁移。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-036',1,'背景','背景','原决策日志未单列问题；决策、原因与影响见下。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-036',2,'决策','决策','logistics 的 `event_outbox` 投递不接定时任务，先暴露 `POST /logistics/internal/outbox/dispatch` 手动触发。`OutboxDispatchService` 按 `target_service=3` 拉取 `status IN (1,3)` 的事件，逐条调 payment `POST /payment/internal/biz-terminated`；成功置 2，失败按 `retry_count` 置 3 待重试，满 3 次置 4 已放弃并记 `last_error`。payment 侧按 `waybill_id` 取该运单全部支付单：待支付/支付失败关单，已支付建全额退款；模拟渠道即时退款成功并写 `payment_outbox(event_type=2)`，支付宝渠道只建 `refund(status=1)` 待退款。`refund_source`：运单取消 → 1，运单退回 → 4。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-036',3,'原因','原因','定时任务需要退避、告警与放弃事件的处理口径，先用手动接口打通链路，避免把未定策略固化进代码；退款判定放在支付服务内，物流侧只负责产生「业务终止」这一事实，不关心支付单状态。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-036',4,'影响','影响','payment-api 新增 `PaymentCreateRespDTO`、`BizTerminatedReqDTO`、`BizTerminatedRespDTO` 与 `BIZ_TERMINATED` 路径；payment 新增 `RefundMapper`、`PaymentOutboxMapper`、`PaymentSettlementService`，`PaymentMapper` 加 `findByBizAll`、`markRefunded`，`PaymentNoGenerator` 加 `nextRefundNo`（复用 `biz_seq` 的 `REFUND`）；logistics 新增 `OutboxDispatchService`、`InternalOutboxController`、`EventOutboxRow`，`EventOutboxMapper` 加 4 个状态流转方法，`PaymentClient` 加 `notifyBizTerminated`。定时任务与支付宝退款渠道分别记 `E-09`、`E-10`。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-037',1,'背景','背景','原决策日志未单列问题；决策、原因与影响见下。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-037',2,'决策','决策','本阶段只完成「App 下单并寄付 → 揽收 → 网点装车发车 → 转运中心 → 干线运输 → 派送网点 → 签收」这一条链路。到付与欠费、驿站完整运营、退回运输、路由撤并、实名认证移出本阶段，保留在待办。进度统一记在 `待办/闭环任务清单.md`。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-037',3,'原因','原因','闭环优先，先把能端到端演示的链路跑通，避免支付、驿站、退回多线并行导致每条都不完整。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-037',4,'影响','影响','`F-15` 标注闭环外；新增 `E-11`、`E-12`；新建 `闭环任务清单.md` 作为本阶段唯一进度视图。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-038',1,'背景','背景','原决策日志未单列问题；决策、原因与影响见下。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-038',2,'决策','决策','不在 Flyway 迁移里写死员工与员工账号。员工身份通过 App 的注册/入职入口真实产生。当前阶段该页面只做 UI，不接任何接口；后端入职接口随后单独一轮实现。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-038',3,'原因','原因','种子数据无法演示「账号注册 → 员工身份 → 在职」的真实业务；写死 BCrypt 哈希与固定账号也会污染迁移脚本。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-038',4,'影响','影响','`logistics_staff` 当前无数据，所有员工接口返回 403 `STAFF_FORBIDDEN`，员工侧流程在入职接口完成前只能等。`C-01` 只交付页面，`C-06` 才接真实后端。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-039',1,'背景','背景','原决策日志未单列问题；决策、原因与影响见下。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-039',2,'决策','决策','`staff_training` 新增 `staff_role`，`NOT NULL` 且不设默认值，由签发方显式指定。同一账号同一岗位只保留一条凭证，唯一键 `uk_account_role(trainee_auth_account_id, staff_role)`。入职申请的 `apply_staff_role` 必须与凭证的 `staff_role` 一致。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-039',3,'原因','原因','培训内容与岗位强相关，客服与快递员的培训不可互换；默认值会让签发出错时被静默归为快递员。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-039',4,'影响','影响','新增迁移 `V7__add_staff_training_role.sql`；发证接口入参必填 `staffRole`；入职接口核验时增加岗位一致性判断。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-040',1,'背景','背景','原决策日志未单列问题；决策、原因与影响见下。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-040',2,'决策','决策','`auth_user_profile.real_name` 是姓名的唯一可写入点。任何服务、脚本、接口都不得自行构造或覆盖姓名；业务表（`logistics_staff.staff_name`、`staff_training.trainee_name`）只存展示快照。发证接口不接收姓名参数，`real_name` 为空时拒绝发证，返回 422 `REAL_NAME_REQUIRED`。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-040',3,'原因','原因','姓名是多服务共用的身份信息，任一处可写会产生不一致；快照只解决展示与历史留痕，不承担权威职责。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-040',4,'影响','影响','`staff_training.trainee_name` 注释由「培训时登记」改为「发证时取自 auth」；发证脚本只输手机号，姓名由服务端从 auth 读取。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-041',1,'背景','背景','原决策日志未单列问题；决策、原因与影响见下。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-041',2,'决策','决策','删除 `staff_training.voucher_used_at`。凭证只有「有效 / 失效」两种状态：`voucher_expire_at > now()` 为有效；过期或入职成功后把 `voucher_expire_at` 置为当前时刻即失效。不设核销标记，不做审核。过期凭证的重新激活接口本轮不实现，记待办 `E-13`。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-041',3,'原因','原因','一个账号在凭证时效内不可能完成两次培训，核销标记属于冗余状态；用有效期表达生命周期更简单，也避免核销与审核两套状态并存。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-041',4,'影响','影响','`V7` 删除 `voucher_used_at` 并新增 `uk_account_role`；入职核验去掉「未核销」条件；发证接口对同账号同岗位已有凭证返回 409 `VOUCHER_EXISTS`。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-042',1,'背景','背景','原决策日志未单列问题；决策、原因与影响见下。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-042',2,'决策','决策','`SmsCodeService.sendCode` 第一步调 sms-server `GET /sms/internal/phones/exists`，`registered=false` 返回 422 `PHONE_UNREGISTERED`，不发码。sms-server 转发 pbox 的 `GET /sms/phones/exists`，不为 auth 单独开 pbox 配置。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-042',3,'原因','原因','pbox 是沙盒，未登记的号码收不到短信；提前拦截比发出去再失败更清晰，也符合 D-034「短信基础设施收敛到 sms-server」。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-042',4,'影响','影响','sms-api 新增 `PHONE_EXISTS` 路径与 `PhoneExistsRespDTO`；auth 新增错误码 `PHONE_UNREGISTERED`；注册流程的发码环节因此多一次内部调用。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-043',1,'背景','背景','原决策日志未单列问题；决策、原因与影响见下。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-043',2,'决策','决策','注册接口的密码校验从 `8~64` 改为 `max=64`，App 注册页同步去掉 8 位下限。登录接口本来就只限 64 位上限。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-043',3,'原因','原因','演示账号统一使用 `123456`，便于测试；下限只存在于注册一侧，去掉后前后端口径才一致。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-043',4,'影响','影响','`RegisterReqVO` 与 App 注册页同步修改。风险是弱密码，生产环境需恢复强度要求或增加复杂度校验。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-044',1,'背景','背景','原决策日志未单列问题；决策、原因与影响见下。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-044',2,'决策','决策','`POST /logistics/staff/apply` 在写员工、申请、审核的同一事务内，同步调 auth `POST /auth/internal/roles/grant` 授予 `role_id=2`；失败整笔回滚。`event_outbox` 仍写一条授予角色事件，仅作审计与后续补偿，不作为生效依据。重复提交先判员工身份返回 409，再校验凭证。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-044',3,'原因','原因','outbox 投递器还没实现，靠异步授予会让登录响应里的 `roles` 仍为 1，App 无法立即识别员工身份；auth 授予接口幂等，同步调用失败回滚不会出现「有员工记录但没有员工角色」。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-044',4,'影响','影响','auth-api 新增 `GRANT_ROLE_INTERNAL`、`RoleGrantReqDTO`、`RoleGrantRespDTO`；logistics 新增 `StaffApplyService`、`StaffController`、`staff_seq` 迁移（工号 `KD-` + 8 位）；`WebConfig` 增加 `/logistics/staff/**` 鉴权路径。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-045',1,'背景','背景','首页地图怎么接、Key 怎么放、手势与定位怎么处理。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-045',2,'决策','决策','- 依赖只用 `com.amap.api:3dmap:10.0.600`；该包已内置定位 SDK（`AMapLocationClient`），再引 `com.amap.api:location` 会产生重复类导致构建失败。
- `applicationId` 改为 `me.feseis.fish`，与高德控制台 PackageName 对齐；`namespace` 与 Java 包名仍为 `com.feseis.fish`，两者本就允许不同。
- Key 存根目录 `key.properties` 的 `amapKey`（不入库），经 `manifestPlaceholders` 注入 Manifest 的 `com.amap.api.v2.apikey`，不硬编码进仓库。
- 地图手势全部保留；手指从地图上按下时 `requestDisallowInterceptTouchEvent(true)`，避免外层 `ScrollView` 抢走拖动事件。
- 定位蓝点用 `AMapLocationClient` + `LocationSource`，首次定位成功相机居中一次，之后不跟随，避免与用户拖动打架。
- 地图与定位两个 SDK 的隐私合规声明集中在 `FishApp.onCreate()`，先于任何地图/定位对象创建。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-045',3,'原因','原因','地图 SDK 的瓦片由 App 内 SDK 直连高德，不消耗 Web 服务 API 配额；包名与 SHA1 是高德鉴权的硬条件；Key 不入库沿用 D-020 策略；禁用地图手势与用户预期不符；一次性居中比持续跟随更可控。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-045',4,'影响','影响','App 包名变更后旧安装包会并存且本地登录态不继承；换构建机需在高德控制台补该机 debug SHA1；地图空白时按「包名 → SHA1 → Key → 隐私合规初始化」顺序排查。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-046',1,'背景','背景','是否照搬顺丰的「我的地址 / 顺丰地址」双分组地址簿。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-046',2,'决策','决策','- 取消双分组，只保留「我的地址」一个列表，复用 `user_address` 现有结构与接口，后端零改动。
- 默认地址不落库，App 端 `SharedPreferences` 按 `auth_account_id` 记一个 `user_address_id`；删除默认项时同步清空。
- 录入链路沿用 D-022「定位 → regeo → 选附近 POI → 填门牌」，POI 必选。
- 智能识别与分机号本轮不做，记待办 `F-07`。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-046',3,'原因','原因','两个分组在表结构、唯一键与 CRUD 上完全同构，分组只增加一层没有业务收益的维度；默认地址属于设备偏好，放本地可避免后端为此加表或加列。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-046',4,'影响','影响','地址簿只调用 `/logistics/address/user` 与 `/logistics/address/regeo`，接口契约不变；后续下单页默认选中本地记录的默认地址。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-047',1,'背景','背景','地址录入只能定位后从附近 POI 中选，无法主动查找某个地点。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-047',2,'决策','决策','- 新增 `GET /logistics/address/search`，后端调高德 `v3/place/text`，`offset=20`。
- 客户端把当前定位城市一并传入，后端用 `citylimit=true` 限定；定位失败或尚未定位时不传城市。
- 只在点击「搜索」或键盘搜索键时请求，不做输入即搜，避免快速消耗高德 Web 服务配额。
- 「重新定位」恢复附近 POI 并清空关键字。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-047',3,'原因','原因','关键字搜索是 D-022 中预留的 fallback；限定城市可避免跨省同名地点干扰；手动触发保护个人 Key 的每日配额。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-047',4,'影响','影响','`AddressController` 新增 `/search`，契约 §4.1；App `PoiPickerActivity` 增加搜索框；`PoiPickerActivity` 与 `AddressBookActivity` 的 inset 监听改为在系统栏基础上叠加 20dp，修复边距被 `setPadding` 覆盖的问题。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-048',1,'背景','背景','首页收寄卡片如何承载下单前的地址选择。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-048',2,'决策','决策','- 首页寄、收两行只做地址选择：未选时显示「填写取件/收件地址」，已选后显示完整地址与联系人、手机号。
- 点行进入地址簿「选择模式」，点条目直接返回；「地址簿」胶囊进入原管理模式。
- 两行之间提供交换按钮，寄收对调。
- 寄、收都选好后，卡片下方才显示「填写寄件信息」按钮，点击进入下单页（本轮为占位页）。
- 所选地址存内存单例 `ShipmentDraftStore`，切 tab 重建 Fragment 后仍保留；进程被杀不保留。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-048',3,'原因','原因','首页定位是「选择收寄点」，物品与支付属于下一步，避免首页表单过重；草稿放单例是因为 `HomeActivity` 用 `replace` 换 Fragment，字段级状态会丢（F-06）。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-048',4,'影响','影响','`AddressBookActivity` 增加 `EXTRA_PICK_TARGET` 选择模式；`HomeFragment` 增加地址选点与条件按钮；新增 `ShipmentDraftStore`、`OrderCreateActivity` 占位页。`C-02b` 的首页入口部分完成。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-049',1,'背景','背景','首页点寄/收直接进地址簿，等于强制所有地址先入库，而实际存在大量一次性地址。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-049',2,'决策','决策','- 新增 `AddressEntryActivity`，点首页寄/收行进入：可手填门牌/姓名/电话，地址栏点击走 POI 选择或搜索，右侧「地址簿」仅作为可选回填入口。
- 默认只写入内存草稿 `ShipmentDraftStore`，不调用地址簿接口。
- 表单提供「保存到地址簿」开关，默认关闭；打开后才调 `POST /logistics/address/user`。
- 首页右侧「地址簿」胶囊保留，直接进地址簿选择模式，作为已存地址的快速路径。
- 已选地址再次点开进入同一填写页并回填，用于修改或更换。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-049',3,'原因','原因','一次性地址不应产生地址簿数据；把「填写」与「入库」解耦，同时保留常用地址的快速选择。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-049',4,'影响','影响','`HomeFragment` 行点击改为进入 `AddressEntryActivity`，胶囊进地址簿选择；新增 `AddressEntryActivity` 与布局。地址簿、后端接口均不改。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-050',1,'背景','背景','用户忘记密码时如何安全重置。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-050',2,'决策','决策','- 新增 `POST /auth/password/reset`（手机号 + 6 位验证码 + 新密码），复用 `SmsCodeService.verify`，验证码一次性。
- 校验账号存在且状态正常；密码 BCrypt 后写入，`pwd_version + 1`。
- 不主动吊销当前 access 令牌，靠短有效期自然过期；旧 refresh 在续期时因版本不一致失效。
- App 登录页密码模式下显示「忘记密码？」，进入 `ForgotPasswordActivity`，验证码倒计时与登录页一致。
- 新密码沿用 D-043：只设上限 64 位，不设下限。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-050',3,'原因','原因','短信验证码是账号归属的既有证明；`pwd_version` 是项目已有的会话收敛机制，不需要额外的全设备下线逻辑。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-050',4,'影响','影响','auth 契约新增接口；App 新增 `ForgotPasswordActivity` 与 `AuthApi.resetPassword`；`AccountMapper` 新增 `updatePassword`。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-051',1,'背景','背景','D-047 让 App 把定位城市传给后端并加 `citylimit=true`，人在厦门时搜不到杭州地址，跨城寄件被卡住。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-051',2,'决策','决策','- App 搜索只传关键字，不再传 `city`，按全国范围搜索。
- 后端 `city` 参数保留为可选，供需要限定城市的调用方使用；接口结构不变。
- 附近 POI 仍按当前定位展示，不受影响。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-051',3,'原因','原因','快递场景天然跨城，收件地址经常不在用户所在地；城市限定与业务语义冲突。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-051',4,'影响','影响','`PoiPickerActivity` 删除城市字段，搜索传空；契约 §4.1 补充「App 默认不传 city」。D-047 中「默认限定当前城市」的部分由本决定取代。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-052',1,'背景','背景','地址搜索对任意关键字都返回空列表，前端显示「没有找到相关地址」。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-052',2,'决策','决策','`AmapClient.searchPlaces` 的高德请求参数 `extensions` 由 `base` 改为 `all`。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-052',3,'原因','原因','实测高德 `v3/place/text` 在 `base` 模式下 POI 的 `adcode` 返回空数组，而解析层要求 `adcode` 非空，导致返回结果被整条丢弃；`all` 模式下 `adcode` 正常返回（如杭州西湖 `330106`）。城市参数不是原因。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-052',4,'影响','影响','契约 §4.1 更新；响应体略大，但只解析 id/name/location/adcode/省市区字段。改后需重启 logistics 生效。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-053',1,'背景','背景','C-02b 原计划一次做完试算、下单、支付，时间不足，且支付链路分支多，一次改动跨度过大。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-053',2,'决策','决策','- 本轮只实现寄件信息填写页与运费试算，调用 `POST /logistics/price/quote`，不调用下单接口。
- 固定寄付（`payMethod=1`）、模拟渠道（`payChannel=1`）的约定保留到下一轮实现。
- 试算只校验地址完整性、重量与申报价值格式；物品名称不阻断试算，因为试算接口不需要该字段。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-053',3,'原因','原因','试算接口独立且不落库，先交付表单与试算可独立验收，降低一次改动跨度过大的风险。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-053',4,'影响','影响','`LogisticsApi` 增加 `quote`，`OrderCreateActivity` 重写为表单 + 金额卡；下单、支付、运单号展示与清空草稿留待下一轮。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-054',1,'背景','背景','App 每次重启都要重新登录。`SessionStore` 只存内存，refresh 令牌由内存 `CookieManager` 托管，进程结束即丢失；`/auth/refresh` 从未被调用。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-054',2,'决策','决策','- 新增 `PersistentSessionStore`（`SharedPreferences`），只存 refresh 令牌与 `accountId/phone/roles`，不存 access。
- 登录/注册成功后从 `Set-Cookie` 提取 `refresh_token` 落盘；登出清除。
- 新增 `TokenRefresher`：同步 `POST /auth/refresh`，手动带 Cookie；并发 401 只刷一次（3 秒复用窗口）。
- 启动页检测到持久化 refresh 时静默恢复，成功直接进首页，失败留在启动页并提示。
- 认证与物流两套 HTTP 请求收到 401 时自动续期并重放一次。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-054',3,'原因','原因','refresh 有效期 7 天、access 2 小时，后端续期能力完整，客户端此前只缺持久化与调用点。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-054',4,'影响','影响','`FishApp` 初始化两个新单例；`MainActivity` 增加恢复流程；`HttpAuthApi` 与 `HttpLogisticsApi` 的请求执行拆出 `execute` 以支持重放。网络异常保留会话，只有 4xx 才清空。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-055',1,'背景','背景','`com.feseis.fish` 根包堆了 16 个 Activity/Fragment/Adapter；`ApiCallback`、`ApiResult`、`AuthError` 放在 `auth.model`，导致物流模块反向依赖认证模型包。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-055',2,'决策','决策','- 页面与适配器按功能移入 `ui/<功能>`：`launch`、`auth`、`main`、`home`、`orders`、`order`、`profile`、`address`、`staff`。
- `ApiCallback`、`ApiResult` 移到 `core/api`，`AuthError` 移到 `core/model`。
- 删除无入口的 `SessionActivity`；`activity_session.xml` 暂留，已去掉 `tools:context`。
- 四个 server 模块与三个 `xxx-api` 模块经核对已按层分包，不调整。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-055',3,'原因','原因','根包堆放使职责不可见；通用类型错位破坏依赖方向。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-055',4,'影响','影响','19 个类改 `package` 与 import；Manifest 11 处、布局 4 处 `tools:context` 改为全限定名。规范 §5 补充 App 包结构表。`activity_session.xml` 与 10 条 `session_*` 字符串随后一并删除。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-056',1,'背景','背景','物流与支付分库，运单创建后网点无法区分寄付运单是否已付款；实时联立查询会产生跨服务耦合与逐单查询开销。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-056',2,'决策','决策','- `waybill.pay_status` 快照：`0未支付 1已支付 2无需支付（到付）`，不进入主状态机。
- 寄付下单写 `0`，到付写 `2`；支付成功后 payment 写 `payment_outbox(event_type=3)`，投递到 logistics 内部接口，按 `WHERE pay_status=0` 幂等回写 `1`。
- 揽收校验：`pay_status=0` 返回 409 `PAYMENT_REQUIRED`；到付 `2` 直接放行。
- App 下单页提供寄付/到付选择，到付置灰；支付页模拟支付可用，沙箱支付占位。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-056',3,'原因','原因','支付状态与物流状态正交，用快照字段让网点只查本库；outbox 保证支付成功后的通知不丢，避免「钱付了、物流不知道」。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-056',4,'影响','影响','logistics 新增 V9 迁移与内部回写接口；payment 新增物流客户端、dispatch 接口与支付后同步投递；App 新增支付页。支付单过期关单与定时投递仍留在待办。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-057',1,'背景','背景','App 下单页需要选择物品类别，最初考虑硬编码 6 个字典值。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-057',2,'决策','决策','新增公开接口 `GET /logistics/item-categories`，返回 `item_category` 中启用的类别；App 进入下单页时拉取并用 ChipGroup 动态渲染，不硬编码。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-057',3,'原因','原因','字典表已经存在，硬编码会与数据库漂移；接口成本低。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-057',4,'影响','影响','App 下单页增加一次字典请求；加载失败时允许不传 `itemCategoryId`，落库为未分类。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-058',1,'背景','背景','订单列表与详情需要状态名、轨迹动作名、取消原因；若由 App 硬编码会与数据库漂移。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-058',2,'决策','决策','- `WaybillDetailRespVO` 增加 `statusName`、`payStatus`，列表与详情共用同一响应。
- 轨迹查询 join `trace_action`，`WaybillTraceRespVO` 增加 `actionName`。
- 新增公开接口 `GET /logistics/cancel-reasons`，App 取消时弹窗选择。
- 订单页每页 20 条滚动加载；详情页支持继续支付与取消，取消成功后原地刷新。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-058',3,'原因','原因','字典统一由后端提供，避免 App 维护多份码表。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-058',4,'影响','影响','logistics 契约 §1/§2/§7/§10/§17；App 新增订单列表与详情页。分页在新增订单后可能漂移，返回列表时重新加载第一页。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-059',1,'背景','背景','`payment.expire_at`、两张 outbox 的 `next_retry_at`、`auth_session.expire_at` 都只写不读；过期支付单仍可支付，投递失败只能手动补投，会话过期后库里仍是活跃状态。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-059',2,'决策','决策','- 三个服务各自在启动类加 `@EnableScheduling`，任务类放 `job` 包，只调 `service`，不直接调 mapper。
- 统一入口放在 Service：手动调用 `dispatch(limit)` 忽略 `next_retry_at`；定时调用 `dispatchDue(limit)` 只捞到期事件。Controller 与 Job 是并列调用方，Job 不通过 HTTP 调本服务。
- 四个任务：auth 会话过期落 `4`；payment 过期单落 `4`，且 `mock-pay` 在定时任务之前也主动拒绝过期单；payment / logistics outbox 按 `next_retry_at` 投递。
- 同 JVM 用 `ReentrantLock.tryLock()` 防止手动与定时并发；多实例不处理。
- 间隔写 `application.yml`，默认 60 秒，首次延迟 30 秒。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-059',3,'原因','原因','单机毕设不引入调度框架与分布式锁；把唯一实现放进 Service，避免定时任务走本服务 HTTP 带来的端口依赖、线程占用与鉴权负担。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-059',4,'影响','影响','新增 4 个 job 类；三份 `application.yml` 增加 `schedule` 段；待办 `E-14`、auth `F-06` 关闭，`E-09`、`E-11` 收窄。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-060',1,'背景','背景','`payment_outbox`、`event_outbox` 只有自增主键，没有事件级唯一约束；同一业务事件若被重复插入，会生成两条记录并重复投递，只能依赖消费方幂等兜底。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-060',2,'决策','决策','- 两张 outbox 增加 `event_id VARCHAR(128) NOT NULL` 与 `uk_event_id` 唯一键。
- 事件 ID 使用业务确定性键：`event_type:biz_type:biz_id:关联ID`，例如支付成功 `3:1:{waybillId}:{paymentId}`、取消 `3:2:{cancelId}:{waybillId}`。
- 插入使用 `ON DUPLICATE KEY UPDATE event_id = event_id`，重复事件静默忽略，不阻断业务事务。
- 历史行迁移时回填 `legacy:{自增ID}`，只保证唯一，不参与新业务去重。
- `auth_outbox` 暂无生产者与消费者，本轮不动。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-060',3,'原因','原因','消费方幂等只能保证业务不重复生效，不能阻止 outbox 自身膨胀与重复投递；数据库唯一约束是第二层保护，成本只有一列一索引。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-060',4,'影响','影响','payment `V4`、logistics `V11`；两库五处写入点改为传确定性 ID；对外接口无变化。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-061',1,'背景','背景','auth 的角色只有 `2物流员工`，不携带岗位与网点；仅凭角色显示员工入口，会把“有角色但无员工记录”或“已离职”的账号也放进来。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-061',2,'决策','决策','- App 先用 auth 角色 2 做预筛，再调 `GET /logistics/staff/me`；`staffRole=1` 且 `siteType=1` 才显示“物流”tab。
- 本轮工作台只做揽收：本网点 `status=1` 且已支付/无需支付的运单。
- 新入职成功后本地补角色 2，避免必须重新登录。
- 隐藏入口只是 UI；服务端仍按员工身份与网点归属校验。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-061',3,'原因','原因','auth 负责“是谁”，logistics 负责“是什么员工、在哪个网点”，入口必须以后者为准。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-061',4,'影响','影响','logistics 新增 `staff/me` 与待揽收列表；App 新增隐藏导航项与揽收页；V13 调整演示员工归属。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-062',1,'背景','背景','access 仅 2h，App 冷启动频繁续期；refresh 固定 7 天，活跃用户也必须每 7 天重新登录。多账号切换需要每个账号独立令牌，共用 Cookie 会串号，导致误登出或误续期别的账号。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-062',2,'决策','决策','- access TTL 2h → 24h；refresh 仍 7d。
- `/auth/refresh` 可选带 Authorization；refresh 过期但 access 仍有效且属于同一会话时，顺延 `auth_session.expire_at` 7 天，不轮换 refresh，`Set-Cookie` 重发同一令牌。
- 会话过期定时任务增加 24h 宽限期，只有 `expire_at < now - accessTtl` 才落 `4 过期`。
- App 新增 `AccountStore`，每个账号独立保存 access / refresh / 角色；切号直接用本地令牌，access 过期才按该账号 refresh；登录/注册激活账号，添加账号只入列表不切换；退出登录只移除当前账号；过期账号保留并提示“登录已过期，请重新登录”。
- App 的 refresh / logout 显式携带当前账号 Cookie，移除全局 CookieManager 依赖。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-062',3,'原因','原因','24h access 覆盖一天使用；自动续期让活跃用户不被 7 天硬性打断；续期不轮换可避免“新令牌未保存导致丢失续期能力”。多账号必须令牌隔离，否则 Cookie 串号会误操作其他账号的会话。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-062',4,'影响','影响','auth `application.yml`、`SessionService`、`SessionMapper`、`AuthController`、`SessionExpireJob`；App `AccountStore`、`TokenRefresher`、`HttpAuthApi`、登录/注册、设置页与账号切换页。接口契约 auth §1/§2/§2.2。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-063',1,'背景','背景','切号成功后立即跳回首页，用户无法连续切换多个测试账号；退出登录的本地清理绑定 SettingsActivity 回调，页面提前销毁时会漏删账号记录；冻结/注销也被统一显示为登录过期。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-063',2,'决策','决策','- 切号成功停留「账号切换」页，仅刷新当前账号打勾；HomeActivity 在 onResume 比对 SessionStore 与创建时的账号，发现变化后用 `NEW_TASK|CLEAR_TASK` 重建首页。
- 过期判断先于当前账号判断；点当前账号不关闭页面，当前账号过期仍能弹出重新登录。
- AccountStore 增加 `loginPhone`（登录时输入的完整手机号），仅用于过期后重新登录预填；列表继续展示脱敏手机号。
- 本地退出清理下沉到 `HttpAuthApi.logout`，无论接口成败都移除当前账号并清会话；SettingsActivity 在未登录时兜底回启动页。
- 过期原因区分 `TOKEN_EXPIRED` / `FROZEN` / `CLOSED`，列表与弹窗文案分流。
- 设置页标题居中、底部按钮整行白条、退出文字使用主色。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-063',3,'原因','原因','切号页是多账号测试的操作中枢，连续切换不应被页面跳转打断；本地退出与会话清理必须独立于页面生命周期。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-063',4,'影响','影响','App `AccountSwitchActivity`、`HomeActivity`、`AccountStore`、`TokenRefresher`、`HttpAuthApi`、`LoginActivity`、`RegisterActivity`、`SettingsActivity`、设置页布局；操作手册 §5.4。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-064',1,'背景','背景','从员工账号切到普通账号后，旧 HomeActivity 的 StaffPickupFragment 在 onResume 用新会话请求员工接口，服务端返回 403，用户看到“加载失败：需要员工权限”。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-064',2,'决策','决策','- StaffPickupFragment 记录创建时的 `accountId`；`onResume`、`onHiddenChanged`、加载与揽收回调都校验当前会话账号，不一致时不请求、不提示。
- 隐藏中的员工页不再随 Activity 的 onResume 自动加载，只在真正显示时加载。
- HomeActivity 的 `staff/me` 回调同样校验 `accountId`，旧账号的返回值不作用到新账号。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-064',3,'原因','原因','Fragment 生命周期比账号切换慢，旧页面必须按创建时账号隔离请求，否则会拿新账号的令牌访问员工接口。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-064',4,'影响','影响','App `StaffPickupFragment`、`HomeActivity`；操作手册 §5.4。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-065',1,'背景','背景','旧架构以 MainActivity 启动页为入口，登录页可能成为任务栈顶，重启 App 会直接回到登录页；连接服务入口也绑在启动页上，不符合“打开即用”的体验。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-065',2,'决策','决策','- `HomeActivity` 成为唯一 launcher；启动直接进首页，允许无会话访客态。
- 访客只可浏览首页地图；寄收地址、地址簿、下单、订单、员工入口全部按需登录。
- 统一 `LoginGate`：已登录继续；未配置服务地址先到「设置 → 连接服务」；未登录打开登录页，返回后首页按会话变化重建。
- 「我的」共用一套 UI；只有左上角头像+昵称在访客态显示“未登录/点击登录”，点击进登录。
- 连接服务迁到设置；设置顶部为账号资料、连接服务；访客隐藏账号切换与退出登录。
- 登录/注册改为 `setResult + finish`，不再自己跳首页；有本地会话时首页后台静默恢复，成功后重建。
- 退出登录清当前账号与会话后进入访客首页。
- 删除 `MainActivity` 与 `activity_main.xml`。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-065',3,'原因','原因','把启动与登录解耦，避免任务栈把用户锁在登录页；访客优先让未登录也能看到产品，账号相关操作再按需鉴权。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-065',4,'影响','影响','AndroidManifest launcher、`HomeActivity`、`ProfileFragment`、`SettingsActivity`、`LoginActivity`、`RegisterActivity`、`HomeFragment`、`OrdersFragment`、地址簿/下单/支付/员工页、`TokenRefresher`、`HttpAuthApi`、`LoginGate`、`ConnectServiceActivity`；操作手册 §10/§11。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-066',1,'背景','背景','账号切换列表只有脱敏手机号，无法区分普通用户与员工。逐账号调用 `GET /logistics/staff/me` 需要各自的 access 令牌，页面加载要处理多次续期，慢且易失败。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-066',2,'决策','决策','- `AccountStore.Account` 增加 `staffRole` 缓存（1快递员 2客服 3司机，0未知）。
- 当前账号拉取 `staff/me` 成功后写入；入职成功后用返回岗位写入。
- 账号切换页只读缓存：auth `roles` 不含 2 显示「普通」，含 2 按缓存显示具体岗位，未命中显示「物流人员」。
- 职业后缀 12sp 淡灰，追加在手机号后，不新增布局。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-066',3,'原因','原因','列表需要即时展示，不能为每个历史账号刷新令牌；岗位变化频率低，缓存延迟可接受。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-066',4,'影响','影响','`AccountStore`、`HomeActivity`、`StaffApplyActivity`、`AccountAdapter`、`colors.xml`、`strings.xml`；后端与接口契约不变。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-067',1,'背景','背景','岗位缓存原先只在 `HomeActivity` 恢复时写入。切号后停留在账号切换页，或「添加账号」登录不切换会话时，标签会一直显示「物流人员」，需要回到首页甚至重启才更新。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-067',2,'决策','决策','- 新增 `StaffRoleSync`：登录、注册、切号成功后主动调用一次 `staff/me`，成功即写 `AccountStore.staffRole`。
- `LogisticsApi` 增加显式 access 的重载，供「添加账号」不切换会话时使用；该路径不做当前会话的 401 重放。
- 切号页查询完成后重新加载列表，停留在当前页即可看到标签更新。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-067',3,'原因','原因','岗位只与账号相关，登录/切号是获取新鲜令牌的确定时机；比每次进页面逐账号刷新更简单，也不新增后端接口。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-067',4,'影响','影响','`LogisticsApi`、`HttpLogisticsApi`、`StaffRoleSync`、`LoginActivity`、`RegisterActivity`、`AccountSwitchActivity`；后端与接口契约不变。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-068',1,'背景','背景','`auth_user_profile` 已有昵称、真实姓名、性别、生日、邮箱等字段，但没有对外读取接口；设置里的「账号资料」只弹「暂未开放」。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-068',2,'决策','决策','- 新增 `GET /auth/profile`，账号由 access token 换取，不接受客户端传 `accountId`；手机号脱敏返回。
- App 新增只读账号资料页，展示昵称、真实姓名、性别、生日、邮箱；手机号与头像只读。
- 编辑接口 `PUT /auth/profile` 下一轮实现；头像上传、手机号变更不在本轮范围。
- 真实姓名变更跨服务同步仍缺 `auth_outbox` 生产者与消费者，记入待办 `F-12`。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-068',3,'原因','原因','先打通读链路，字段与鉴权口径定型后再做写入，避免一次改动同时引入编辑校验与跨服务同步。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-068',4,'影响','影响','auth 契约 §2/§2.3、`ProfileController`、`ProfileService`、`ProfileMapper`、`ProfileRespVO`、App `AccountProfileActivity`、`AuthApi`/`HttpAuthApi`、`SettingsActivity`、Manifest；不涉及数据库迁移。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-069',1,'背景','背景','原决策日志未单列问题；决策、原因与影响见下。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-069',2,'决策','决策','账号切换页进入的“添加账号”模式保留「立即注册」入口；注册请求带 `EXTRA_ADD_ACCOUNT=true`。
注册成功时只 `AccountStore.upsert` + 写入 `loginPhone`，不执行 `SessionStore.save` / `AccountStore.activate`，
保持当前账号不变；注册页返回后停留在账号切换页，列表刷新出新账号。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-069',3,'原因','原因','添加账号不应只能添加已有账号；但注册后自动切换会违背“添加账号不切换当前账号”的既定规则。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-069',4,'影响','影响','`LoginActivity.applyAddAccountMode`、`LoginActivity` 注册入口、`RegisterActivity` 成功分支；操作手册 §5.4。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-070',1,'背景','背景','原决策日志未单列问题；决策、原因与影响见下。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-070',2,'决策','决策','- `PUT /auth/profile` 全量覆盖 `realName / nickname / gender / birthday / email`；空值清空，手机号与头像不在入参。
- App 资料页增加查看/编辑切换；编辑态提供性别三选一、生日选择器与字段校验，保存后回到查看态。
- 「我的」头部：访客点击进入注册，已登录点击进入账号资料页；注册页「返回登录」回到登录页。
- 真实姓名只写 auth，物流员工快照同步仍留待办 `F-12`。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-070',3,'原因','原因','资料字段与鉴权口径已定型，编辑只需在同一控制器与服务内补写入；头部点击按登录态区分入口，避免已登录用户点不动。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-070',4,'影响','影响','auth 契约 §2/§2.3、`ProfileUpdateReqVO`、`ProfileService`、`ProfileMapper`、`ProfileController`；App `ProfileDraft`、`AuthApi`/`HttpAuthApi`、`AccountProfileActivity`、`activity_account_profile.xml`、`ProfileFragment`、`RegisterActivity`、`strings.xml`；不涉及数据库迁移。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-071',1,'背景','背景','原决策日志未单列问题；决策、原因与影响见下。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-071',2,'决策','决策','- 题目定为「基于Spring Cloud的快递物流综合运营管理系统的设计与实现」：突出微服务主线，不把 Android 写进题目。
- 交付 `.doc`，版式、字体（宋体小四、1.5 倍行距、无首行缩进）、页边距与 7 行 6 列表格结构照抄学院参考件。
- 正文源文件 `.ai/草稿/开题报告草稿.md`，由 `.ai/脚本/生成开题报告.ps1` 经 Word COM 套模板生成，改字只改 md 再重跑脚本。
- 参考文献 11 条全部可溯源（含 DOI 或刊期页），不凑数、不虚构。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-071',3,'原因','原因','学院只提供上一届已填写的参考件，没有空白模板；用「复制参考件 + 逐格替换」保版式最省事，也避免手工排版出错。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-071',4,'影响','影响','仓库根 `开题报告-飞鱼速递.doc`；`.ai/草稿/开题报告草稿.md`；`.ai/脚本/生成开题报告.ps1`；不涉及代码与数据库。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-072',1,'背景','背景','原流程揽收员在 App 工作台直接看到待揽收运单，点一下就完成揽收，没有任何凭证校验，无法证明「货与人对应」。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-072',2,'决策','决策','- 支付成功回写 `pay_status` 时同事务生成 6 位 `pickup_code`，一单一码、不变化、不过期；重复支付回调不换码。
- 删除 `POST /logistics/waybill/{id}/pickup`，新增 `POST /logistics/waybill/pickup/verify`，入参 `waybillNo + pickupCode`，只允许在职、快递员、营业网点员工操作。
- 核验顺序：状态 1 → 已支付 → 码一致 → 寄件网点归属一致；同事务 `1→2`、写 `current_site_id`、写轨迹动作 1。
- App 待揽收列表只展示上门地址，不展示运单号、不提供一件揽收；顶部「核验揽收」弹窗手动输入单号与码。
- 运单详情对归属人展示发货码，列表与员工侧返回 `null`。
- 到付暂不支持（App 入口保持置灰），记入待办 `F-15`。
- 旧运单数据全部清空，不做码回填；清理脚本 `.ai/脚本/清空运单数据.sql` 覆盖 logistics 与 payment 两库。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-072',3,'原因','原因','发货码是用户侧持有的凭证，单号是包裹侧标识，两者一致才算「取到正确的件」；演示项目用键盘输入替代扫码，不引入新硬件依赖。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-072',4,'影响','影响','`V14__add_waybill_pickup_code.sql`、`WaybillMapper`、`WaybillService.markPaid`、`WaybillLifecycleService.verifyPickup`、`WaybillPickupVerifyReqVO`、`ErrorCode.PICKUP_CODE_INVALID`、`WaybillController`；App `LogisticsApi`/`HttpLogisticsApi`、`Waybill`、`WaybillDetailActivity`、`StaffPickupFragment`、`StaffPickupAdapter`、`item_staff_pickup.xml`、`fragment_staff_pickup.xml`、`dialog_pickup_verify.xml`、`strings.xml`；logistics 契约 §2/§7/§11/§14.2/§15；操作手册 §5.3。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-073',1,'背景','背景','原决策日志未单列问题；决策、原因与影响见下。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-073',2,'决策','决策','- `waybill_trace` 增加 `logistics_site_id`，记录事件发生网点；`waybill.current_site_id` 继续作为当前状态读模型，两者在同一事务写入。
- 新增动作 14「进入网点/转运中心」，入站操作者为系统：`operator_type=1`、`operator_id=null`、`operator_name="系统"`。
- 入站由传送带扫码机/网点系统触发，走内部接口 `POST /logistics/internal/site/waybills/inbound`，不加员工鉴权；逐票独立事务，单票失败不影响同批，单批上限 100。
- 单票规则：`2/3` 且当前网点一致 → `10已入站`，`current_site_id` 不变；`10` 同网点幂等返回 `already=true`；跨网点与其他状态拒绝。
- 为脚本定位新增内部接口 `GET /logistics/internal/waybills/{waybillNo}/site`，返回当前网点编码与名称。
- 装车时写动作 3「离开」，`depart` 不补运单轨迹（方案 A）。
- 本轮只做入站链路；交接单、开始派送、取消/异常状态 10、App 轨迹展示、司机工作台留到下一轮。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-073',3,'原因','原因','当前位置是物理事实，用 `current_site_id` 支撑查询与加锁；历史位置由轨迹承载，便于按网点回溯。入站做成机器接口，避免揽收员误操作。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-073',4,'影响','影响','`V15__waybill_inbound_trace.sql`、`WaybillTraceRow`、`WaybillTraceMapper`、`WaybillTraceService`、`WaybillTraceRespVO`、`WaybillMapper`、`WaybillInboundReqVO`、`WaybillInboundRespVO`、`WaybillSiteRespVO`、`WaybillInboundService`、`WaybillInboundTxService`、`InternalSiteWaybillController`、`WaybillService.statusName`；契约 §2/§10/§18；脚本 `.ai/脚本/模拟网点入站.ps1`；操作手册 §5.5。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-074',1,'背景','背景','原决策日志未单列问题；决策、原因与影响见下。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-074',2,'决策','决策','- 创建交接单时生成清单：冻结本站 `status=10`、下一跳等于所选线路、且未被其他 `status in (0,1)` 交接单占用的运单，`handover_item.loaded_at` 为空表示待装车。
- 装车改为逐票 `waybillNo`，必须在本单清单内；重复输入幂等；`10→3`，轨迹动作 3 带交出网点。
- 发车要求清单全部装车，否则 409 并提示剩余票数；发车不写运单轨迹（方案 A）。
- 到达只更新 `current_site_id`，状态保持 `3运输中`，轨迹动作 2 带到达网点；删除自动 `3→4` 与动作 4。
- 建单后新入站包裹进入下一批，不混入已冻结清单。
- 网点工作台后续复用本模型：网页只封单并指定司机/车辆，司机仍在 App 逐票装车后发车。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-074',3,'原因','原因','清单在封单时冻结，装车与发车有明确边界，才能保证「无遗漏」；到达不自动派送，把派送决策留给收件网点。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-074',4,'影响','影响','`V16__handover_manifest.sql`、`HandoverMapper`、`HandoverItemRow`、`HandoverService`、`HandoverLoadReqVO`、`HandoverRespVO`、`WaybillMapper.listInboundBySite`；契约 §2/§12；待办 `F-18`。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-075',1,'背景','背景','原决策日志未单列问题；决策、原因与影响见下。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-075',2,'决策','决策','- 网点工作台做成独立静态网页，放在 logistics `static/workbench/`，由 8082 直接提供，同源免 CORS，不新增前端工程。
- 首屏列出全部网点；选中网点后展示 `status=10` 暂存运单，按下一跳线路分组，已封单票显示交接单号。
- 每条线路选择司机与车辆后点「立即交接」；只生成 `status=0待发` 交接单与冻结清单，不装车、不发车。
- 司机仍在 App 逐票输入运单号装车，清单全部装完后在 App 发车。
- 司机/车辆由网页显式选择，为后续系统自动派单预留同一建单接口。
- 建单逻辑抽成 `HandoverManifestService`，员工接口与工作台共用，避免两套封单规则。
- 工作台内部接口沿用 `/logistics/internal/**` 不鉴权，仅限局域网演示；需要时再补内部令牌。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-075',3,'原因','原因','封单与装车分离，网页负责“定这一趟车装哪些货”，司机负责“逐票核对并开车”，与线下流程一致。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-075',4,'影响','影响','`HandoverManifestService`、`HandoverService`、`SiteWorkbenchService`、`SiteHandoverTxService`、`InternalSiteWorkbenchController`、`StaffMapper`、`VehicleMapper`、新 VO `vo/workbench/*`、`static/workbench/index.html`；契约 §2/§19；操作手册 §5.7。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-076',1,'背景','背景','原决策日志未单列问题；决策、原因与影响见下。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-076',2,'决策','决策','- App 物流 tab 对两类员工开放：营业网点快递员（`staffRole=1` 且 `siteType=1`）进入揽收页；司机（`staffRole=3`）进入「我的交接单」页。
- 司机交接单列表只返回分配给自己的 `status in (0,1)` 单据，详情返回清单；不属于自己的单据 404。
- 司机在 App 逐票输入运单号装车，`10→3`；清单全部装车后发车；发车后可点到达。
- `StaffRoleSync` 不再因为缓存角色缺少物流员工就跳过；`staff/me` 成功后补写岗位与角色，App 无需强制重新登录即可识别后台新授予的岗位。
- 物流 tab 的可见性以 `staff/me` 结果为准，auth 角色只做预筛。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-076',3,'原因','原因','后台授予角色与本地缓存存在时间差；自愈可以避免演示时反复退出登录。司机与快递员共用物流 tab，但入口页面按岗位分流。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-076',4,'影响','影响','`StaffHandoverService`、`StaffController`、`HandoverMapper.listActiveByDriver/findActiveByDriver`、`StaffHandoverRespVO`；App `StaffHandoverFragment`、`StaffHandoverAdapter`、`StaffHandoverDetailActivity`、`StaffHandover`/`HandoverItem`、`LogisticsApi`/`HttpLogisticsApi`、`HomeActivity`、`StaffRoleSync`、`AccountStore.addRole`、布局与 strings；契约 §2/§14.3；操作手册 §5.8。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-077',1,'背景','背景','原决策日志未单列问题；决策、原因与影响见下。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-077',2,'决策','决策','- 账号切换行改为两行：第一行昵称 + 小号职业标签（快递员/司机/普通），第二行脱敏手机号；头像仍取手机号后两位。
- 昵称取 `auth_user_profile.nickname`；未设置时默认「飞鱼用户 + 手机尾号」。
- 账号快照新增 `nickname` 缓存；账号切换页对缺昵称的账号按各自 access token 调 `GET /auth/profile` 补齐，失败静默回退；资料页读取/保存后同步刷新缓存。
- JSON null 统一按空串解析，修复交接单未装车却显示「已装车」的问题。
- 司机交接单详情页不再内嵌清单，改为「查看详细清单」独立页面；发车后隐藏装车输入区。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-077',3,'原因','原因','账号行需要同时表达“人”和“岗位”，昵称优先、手机号兜底；清单信息较多，独立页面更清晰。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-077',4,'影响','影响','App `AccountStore`、`AccountAdapter`、`item_account_switch.xml`、`AccountSwitchActivity`、`AccountProfileActivity`、`AuthApi`/`HttpAuthApi`/`MockAuthApi`、`HttpLogisticsApi`、`StaffHandoverDetailActivity`、新增 `StaffHandoverManifestActivity` 与布局；操作手册 §5.8。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-078',1,'背景','背景','原决策日志未单列问题；决策、原因与影响见下。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-078',2,'决策','决策','- `vehicle` 与 `logistics_staff` 增加 `current_site_id`，初始化等于归属网点；V17 回填。
- `arrive` 成功时，同事务把该交接单的车辆、司机当前位置更新为 `to_site_id`；空值跳过，一单更新一次。
- 工作台候选资源按线路类型与方向过滤：
  - 干线：起点枢纽；
  - 支线（营业网点 → 枢纽）：起点营业网点或目的枢纽；
  - 支线（枢纽 → 营业网点）：起点枢纽。
- 暂存分组返回 `resourceSiteIds`；前端只展示当前位置在集合内的司机和车辆，默认取第一个。
- 已进入 `status in (0,1)` 交接单的司机/车辆不再出现在候选列表；建单时再次校验当前位置与占用，防止绕过页面。
- 员工建单接口对有司机/车辆的单同样走同一套校验。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-078',3,'原因','原因','车辆和司机的位置只能随运输行程变化，避免杭州司机被派到厦门发车、或已到杭州的车再次出现在厦门候选里。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-078',4,'影响','影响','`V17__add_resource_current_site.sql`、`StaffMapper`、`VehicleMapper`、`HandoverMapper`、`StaffOptionRow`、`VehicleOptionRow`、`HandoverResourceRule`、`HandoverResourceGuard`、`SiteWorkbenchService`、`SiteHandoverTxService`、`HandoverService.arrive`、`HandoverResourcesRespVO`、`SiteStoredWaybillsRespVO`、工作台 `index.html`；契约 §12.3/§19；操作手册 §5.7。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-079',1,'背景','背景','Windows PowerShell 5.1 的 `Invoke-RestMethod` 在响应头 `Content-Type: application/json` 未带 charset 时按 ISO-8859-1 解码，脚本打印的网点名与错误详情出现 `æ­å·ž...` 乱码。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-079',2,'决策','决策','`.ai/脚本` 下所有调用 HTTP 的脚本内联 `Invoke-Utf8Json` 与 `Get-HttpErrorBody`：用 `Invoke-WebRequest -UseBasicParsing` 取 `RawContentStream` 字节，按 UTF-8 解码后 `ConvertFrom-Json`；错误体优先从响应流按 UTF-8 读取。仅连 MySQL 的脚本不改。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-079',3,'原因','原因','服务端返回 `application/json` 不带 charset 符合 JSON 规范，问题在 PS 5.1 客户端回退编码；脚本自包含解码函数，升级到 PS 7 仍可用。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-080',1,'背景','背景','揽收、签收、投递失败、取消等轨迹是否要补 `logistics_site_id`。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-080',2,'决策','决策','只给物理发生在网点内的事件写网点（入站动作 14、装车离开动作 3、到达动作 2）；揽收、签收/代收、投递失败、异常、异常解除、取消保持 `null`。App 轨迹副标题显示「时间 网点 操作人」，网点为空时退回「时间 操作人」。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-080',3,'原因','原因','`logistics_site_id` 表示事件发生地，不是操作人归属网点；揽收与签收发生在收寄地址，写网点会与事实不符。接口契约 §10 已约定未写网点时为空。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-080',4,'影响','影响','App `WaybillTrace`、`HttpLogisticsApi.listTraces`、`WaybillDetailActivity.renderTraces`；待办 F-18。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-081',1,'背景','背景','发车后 `current_site_id` 仍停在出发网点，入站脚本可把在途运单再次置为 `10已入站`。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-081',2,'决策','决策','入站单票校验增加「已装车且交接单待发/在途」判断（`handover_item.loaded_at` 非空、`handover.status in (0,1)`），命中则拒绝；只进入清单、尚未装车的票不拦截，保持幂等。历史误写的 10:25 入站轨迹与运单状态已修复。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-081',3,'原因','原因','包裹装车离开网点后不在网点内，不能再次入站；`current_site_id` 在途期间保留最后已知位置，不能单独作为在站依据。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-081',4,'影响','影响','`HandoverMapper.countLoadedActiveItem`、`WaybillInboundTxService`；契约 §13；操作手册 §5.5。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-082',1,'背景','背景','运单到达目的营业网点后，工作台仍按下一跳把它当成待交接，收件地在目的地却会被送回转运中心。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-082',2,'决策','决策','以「`waybill.receiver_adcode` 是否由 `current_site_id` 在 `logistics_site_area` 覆盖」判到件。到件从 `listInboundBySite` 排除，进入 `listDeliveryBySite` 与工作台 `deliveryWaybills`；交接单清单因此不会冻结到件。新增 `POST /logistics/waybill/{id}/deliver/start`（`10 → 4`）和 `GET /logistics/staff/waybills/delivery`。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-082',3,'原因','原因','到件下一步是派送，不是继续干线/支线运输；`current_site_id` 已能表达位置，只在路由前做一次覆盖判断即可，不需要新增字段。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-082',4,'影响','影响','`WaybillMapper`、`SiteWorkbenchService`、`SiteStoredWaybillsRespVO`、`WaybillLifecycleService`、`WaybillController`、`StaffService`、`StaffController`、工作台 `index.html`；契约 §2/§11/§19.1；操作手册 §5.7/§5.11。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-083',1,'背景','背景','快递员既要揽收又要派送，是否另开页面；开始派送后任务从待派送列表消失，无法继续签收。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-083',2,'决策','决策','物流 tab 顶部用「待揽收 / 待派送」切换，同一 RecyclerView 切换适配器；派送列表同时返回 `10待派送` 与 `4派送中`，按状态展示「开始派送」或「签收 / 投递失败」。工作台仍只显示 `10`。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-083',3,'原因','原因','快递员岗位相同、入口一致，切换比多级页面更直接；把 `4` 一并返回才能在一次派送中完成签收，避免刷新后任务消失。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-083',4,'影响','影响','`WaybillMapper.listDeliveryBySitePaged`、App `StaffPickupFragment`、`StaffDeliveryAdapter`、`LogisticsApi`/`HttpLogisticsApi`、布局与 strings；契约 §2/§11；操作手册 §5.11。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-084',1,'背景','背景','签收后是否发短信、发给谁。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-084',2,'决策','决策','签收事务提交后发送：寄件人固定一条 `SIGN_NOTICE`「已签收」；收件人仅在 `signType=2他人代收` 时收到 `PROXY_SIGN_NOTICE`「由 {签收人} 代收」，本人签收不发给收件人。短信走 8084 `/sms/internal/send`，`sourceService=2`、`bizType=1`、`bizId=waybillId`；失败只记日志，不回滚签收。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-084',3,'原因','原因','寄件人关心妥投结果；收件人本人签收无需重复通知，只有被他人代收时才需要知情。短信是旁路通知，不能影响主流程。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-084',4,'影响','影响','`SmsTemplate`、`LogisticsSmsClient`、`LogisticsProperties`、`LogisticsBeanConfig`、`WaybillLifecycleService.deliver`、`application.yml`、`a_run_env_example/logistics.env`；短信契约 §4；物流契约 §11；操作手册 §3/§4/§5.11。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-085',1,'背景','背景','运单寄件手机号取的是地址里可随便填的假号；收件人登录后看不到别人寄给自己的包裹。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-085',2,'决策','决策','下单时寄件人姓名/手机号由 auth 内部校验返回的账号资料覆盖（`realName → nickname → 请求姓名`，手机号取账号手机号），请求值只作兜底。运单列表扩展为 `auth_account_id = 账号 OR receiver_phone = 账号手机号`；详情与轨迹对归属人、收件手机号匹配的账号、在职员工开放；详情新增 `owner`，App 仅对 `owner=true` 显示支付/取消，收件人不返回 `pickupCode`。`V18` 为 `receiver_phone` 增加普通非唯一索引。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-085',3,'原因','原因','面单寄件人身份应来自账号，避免假号；收件人只需用本人手机号登录即可查看包裹，但不能操作寄件人的支付/取消。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-085',4,'影响','影响','auth `VerifyRespDTO`/`AccountDetailRow`/`AccountMapper`/`InternalVerifyController`；logistics `AuthInterceptor`、`WaybillService`、`WaybillMapper`、`WaybillController`、`WaybillDetailRespVO`、`StaffService`、`V18`；App `OrderCreateActivity`、`Waybill`、`WaybillDetailActivity`、`strings.xml`；auth 契约 §2、物流契约 §6/§7/§10；操作手册 §5.12。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-086',1,'背景','背景','脚本生成的 .doc 中，第 3 节每个段落（含空行）前出现 `[1]`～`[7]` 之类编号，看似参考文献编号错乱；参考文献需要真实可查的文献。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-086',2,'决策','决策','3.3 参考文献改为 18 条经知网/维普/万方核实的真实文献：保留原 11 条中核实无误的条目，新增 7 条同方向中文期刊文献，并按期刊官网补齐潘婷婷条目的页码 51-53；`生成开题报告.ps1` 的 `Set-Cell` 在写入文本后调用 `ListFormat.RemoveNumbers()` 清除模板继承的 `[%1]` 段落编号。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-086',3,'原因','原因','`[n]` 来自模板单元格首段的自动编号样式，脚本写入的多段文本全部继承该样式，空段落也被编号，并非文献引用；3.3 的文献编号是纯文本，不受影响。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-086',4,'影响','影响','`.ai/草稿/开题报告草稿.md` §3.3；`.ai/脚本/生成开题报告.ps1` `Set-Cell`。模板 `（上一届的仅供参考）开题报告.doc` 当前不在工作区，重新生成 .doc 前需放回项目根目录。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-087',1,'背景','背景','模板 `（上一届的仅供参考）开题报告.doc` 已不在工作区，只有生成过的 `开题报告-飞鱼速递.doc`。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-087',2,'决策','决策','`生成开题报告.ps1` 的复制模板改为条件执行：模板存在则覆盖复制，模板不存在但成品存在则直接在成品上重填，两者都不存在才报错。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-087',3,'原因','原因','成品保留了模板版式，脚本会重新写入全部单元格内容，重填结果与模板一致，避免模板丢失阻塞生成。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-087',4,'影响','影响','`.ai/脚本/生成开题报告.ps1`。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-088',1,'背景','背景','后端已用账号姓名/手机号覆盖寄件快照，但通用地址页仍要求寄件人填写姓名与手机号，UI 与绑定规则不一致。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-088',2,'决策','决策','寄件模式下地址页调用 `GET /auth/profile`，姓名取 `realName → nickname`、手机号取新增的 `fullPhone`，预填后置灰；顶部提示「寄件人信息已绑定当前账号，仅需填写取件地址」。从地址簿选地址只回填地址与门牌，不覆盖已锁定字段。账号缺少姓名或完整手机号时，对应字段保持可编辑。`phone` 继续脱敏，`fullPhone` 仅返回账号本人。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-088',3,'原因','原因','登录返回的 `phone` 是脱敏值，无法通过 11 位校验，也无法保存地址；把完整手机号仅返回本人，既满足寄件绑定，又不改变其他展示的脱敏规则。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-088',4,'影响','影响','auth `ProfileRespVO`、`ProfileService`；App `UserProfile`、`HttpAuthApi`、`AddressEntryActivity`、`activity_address_entry.xml`、`strings.xml`；auth 契约 §2.3；操作手册 §5.12。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-089',1,'背景','背景','原揽收依赖员工手动输入运单号与发货码，而运单号已在待揽收列表中，重复录入且容易输错；身份证拍照取证尚未接入。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-089',2,'决策','决策','删除工作台顶部「核验揽收」按钮与弹窗运单号输入，改为点击待揽收卡片直接打开核验弹窗；弹窗展示寄件人姓名/手机号/地址，只输入 6 位发货码，按 `waybillId` 调用 `POST /logistics/waybill/{id}/pickup/verify`。弹窗内新增「身份证拍照」占位区，点击提示暂未接入；照片上传、落盘与取证表留到下一轮。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-089',3,'原因','原因','运单号从卡片上下文即可获得，去掉手输减少错误；拍照先占位，保证交互先行且不提前引入文件存储。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-089',4,'影响','影响','logistics `WaybillController`、`WaybillLifecycleService`、`WaybillPickupVerifyReqVO`；App `StaffPickupFragment`、`StaffPickupAdapter`、`dialog_pickup_verify.xml`、`fragment_staff_pickup.xml`、`LogisticsApi`、`HttpLogisticsApi`、`strings.xml`；物流契约 §2/§11/§14.2；待办 `F-19`。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-090',1,'背景','背景','拍摄系统需要把寄件人身份证照片随揽收请求留档，但现有链路是纯 JSON + HttpURLConnection，没有 multipart 客户端。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-090',2,'决策','决策','照片在 App 端采样到最长边 1280、JPEG 75 压缩后 Base64 随 `POST /logistics/waybill/{id}/pickup/verify` 提交；服务端校验非空、Base64、JPEG 文件头与 ≤3MB 后写入 `logistics.upload.pickup-photo-dir`（默认 `./data/pickup-photos`），`V19` 新增 `waybill_pickup_evidence` 记录运单、相对路径、揽收员；一单一条，不提供查看接口。照片目录加入 `.gitignore`，不映射静态资源。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-090',3,'原因','原因','复用现有 JSON 请求与 401 重放链路，避免引入 multipart 编码器与额外配置；照片压缩后体积可控，Base64 开销可接受。照片放项目根目录便于本地演示与排查，但不进 Git。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-090',4,'影响','影响','logistics `V19`、`LogisticsProperties`、`application.yml`、`PickupPhotoStorage`、`WaybillPickupEvidenceMapper`、`WaybillPickupVerifyReqVO`、`WaybillLifecycleService`；App `AndroidManifest.xml`、`res/xml/file_paths.xml`、`StaffPickupFragment`、`dialog_pickup_verify.xml`、`LogisticsApi`、`HttpLogisticsApi`、`strings.xml`；`.gitignore`；物流契约 §2/§11/§14.2；操作手册 §4/§5.3；待办 `F-19` 完成。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-091',1,'背景','背景','模拟网点入站、重置空闲司机与车辆位置、生成员工培训证明目前依赖 PowerShell/MySQL 脚本，网点后台无法手动完成。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-091',2,'决策','决策','在 `http://localhost:8082/workbench/` 增加「演示工具」页签，只移植上述三个脚本：入站与发证复用现有内部接口，复位新增 `POST /logistics/internal/demo/locations/reset`（`dryRun` 预览/执行）。初始化演示账号、初始化网点司机与货车、初始化演示车辆、补全账号资料、清空运单数据、生成开题报告均不进入工作台；脚本保留为命令行兜底。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-091',3,'原因','原因','入站与发证可直接复用现有接口，复位只缺一个受控更新接口；其余脚本涉及跨服务开户或破坏性数据操作，不适合放进无鉴权的局域网工作台。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-091',4,'影响','影响','logistics `InternalDemoController`、`DemoLocationService`、`DriverLocationRow`、`VehicleLocationRow`、`StaffMapper`、`VehicleMapper`、`DemoLocationResetRespVO`、`workbench/index.html`；物流契约 §2/§19.4；操作手册 §5.5/§5.7/§5.9/§5.10。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-092',1,'背景','背景','账号相关页面有 7 个 Activity，登录与选号是两个平行入口；访客点「我的」头像固定进注册页；登录、注册、切号各自复制 `SessionStore`/`AccountStore` 的调用顺序，切号还多一步草稿清理，已经出现不一致。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-092',2,'决策','决策','- 访客点「我的」用户区统一走 `LoginGate`：未配置服务先连接服务，否则进登录页；注册入口只保留在登录页底部。
- 登录页（非添加账号模式）在表单上方内嵌「已登录账号（N）」列表，复用 `AccountAdapter` 并隐藏「添加账号」行；点账号按 access→refresh 顺序切换，成功后关闭登录页，过期/冻结/注销弹原有提示。
- 新增 `AccountCenterActivity`：当前账号卡（进资料页）、已登录账号列表（切换/添加/重新登录）、连接服务、退出登录；「我的」已登录用户区与齿轮都进入此页。
- 新增 `AccountSessionManager` 统一 `applyLogin` / `applyAddAccount` / `switchTo`；新增 `AccountFormat` 统一昵称、岗位、头像文字与脱敏规则；新增 `AccountNicknameLoader` 供登录页与账号中心共用昵称刷新。
- 设置页与旧账号切换页不再有入口，暂留代码；第二步把登录/注册/重置密码合并为 `AuthActivity` 后再按用户明确点名删除旧 Activity。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-092',3,'原因','原因','不新增“选择器模式”分支，直接让登录页承担选号；账号中心承接原来设置页里的账号操作，先把页面职责从 7 个收敛到 4 个的目标走一半。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-092',4,'影响','影响','新增 `account/AccountFormat`、`account/AccountSessionManager`、`account/AccountNicknameLoader`、`ui/account/AccountCenterActivity`、`activity_account_center.xml`；修改 `LoginActivity`、`RegisterActivity`、`ProfileFragment`、`AccountAdapter`、`AccountSwitchActivity`、`activity_login.xml`、`fragment_profile.xml`、`AndroidManifest.xml`、`strings.xml`；后端与接口契约不变。第二步删除旧页面需用户明确点名，已记入 `app待办.md` `E-14`。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-093',1,'背景','背景','D-092 只整合了账号域，登录、注册、重置密码仍是三个 Activity，各自复制手机号校验、验证码倒计时、密码校验与错误提示；注册页和重置页还各自维护一套返回登录逻辑。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-093',2,'决策','决策','- 新增 `AuthActivity`，用同一页承载登录、注册、重置密码三态；复用 `activity_login.xml` 改造为统一认证布局，不新增页面。
- 登录态保留密码/验证码切换与本地已登录账号列表；注册态与重置态隐藏账号列表与登录方式切换，显示验证码、密码、确认密码。
- 底部入口按状态切换：登录态「立即注册」、注册态「返回登录」、重置态「返回登录」；系统返回键在非登录态先回登录态。
- 添加账号模式继续保留：账号列表隐藏，登录/注册成功只入列表不切换会话，结果返回调用方。
- 删除 `LoginActivity`、`RegisterActivity`、`ForgotPasswordActivity`、`AccountSwitchActivity`、`SettingsActivity` 五个 Activity 文件；`LoginGate`、`AccountCenterActivity`、Manifest 全部改指向 `AuthActivity`。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-093',3,'原因','原因','三页共用同一套手机号、验证码、密码与错误映射，合并后只有一条校验与提交链路；页面职责达到 D-092 定的 4 页目标。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-093',4,'影响','影响','新增 `ui/auth/AuthActivity`；改写 `activity_login.xml`；修改 `LoginGate`、`AccountCenterActivity`、`AndroidManifest.xml`、`strings.xml`；删除上述 5 个 Activity 文件；后端与接口契约不变。`activity_register.xml`、`activity_forgot_password.xml`、`activity_settings.xml`、`activity_account_switch.xml` 暂留为未引用布局。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-094',1,'背景','背景','D-092/D-093 为收敛账号页面把设置页吸收进账号中心，但「我的」需要一个固定设置入口，账号中心本身不应承担“设置”语义。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-094',2,'决策','决策','- 恢复极简 `SettingsActivity`，布局只有顶栏「设置」+ 一行「账号中心」。
- 「我的」齿轮进入设置页；头像保持不变：访客进登录页，已登录进账号中心。
- 设置页的「账号中心」：未登录走 `LoginGate`，已登录进 `AccountCenterActivity`；不额外做登录结果回调，沿用默认返回栈。
- 删除旧设置页里的账号资料、连接服务、账号切换、退出登录入口，这些能力继续由账号中心承载。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-094',3,'原因','原因','保留设置层级，同时不把账号切换、退出、连接服务重新拆回设置页；默认栈即可满足“账号中心返回设置”。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-094',4,'影响','影响','新增 `ui/settings/SettingsActivity`；改写 `activity_settings.xml`；修改 `ProfileFragment`、`fragment_profile.xml`、`AndroidManifest.xml`、`strings.xml`；操作手册 §5.4/§10/§11；`app待办.md` `E-15`/`F-04`。后端与接口契约不变。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-095',1,'背景','背景','订单页只有一个列表；需要「全部/待支付/待揽收/配送中/已完成/其他」，而现有 `status=1~10` 与 `pay_status=0/1/2` 需要映射；列表接口只有 `page`/`size`，客户端本地过滤会破坏分页与空态。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-095',2,'决策','决策','- 六类映射：`all` 全部；`unpaid` `status=1 AND pay_status=0 AND auth_account_id=当前账号`；`pickup` `status=1 AND pay_status IN (1,2)`；`shipping` `status IN (2,3,4,10)`；`completed` `status=5`；`other` `status IN (6,7,8,9)`。
- `GET /logistics/waybill` 增加 `tab`，默认 `all`，未知值 400；过滤条件在 SQL 的 `LIMIT/OFFSET` 之前，分页仍准确。
- 新增 `WaybillListTab` 枚举统一 `statuses`/`payStatuses`/`ownerOnly`；Mapper 用 MyBatis 动态 SQL 拼条件。
- App 订单页增加 `TabLayout`；切 tab 重置分页，用请求序号丢弃旧响应；访客隐藏 tab 条。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-095',3,'原因','原因','不新增“待接单/待取货”等业务状态，避免改动揽收与驿站链路；先用现有状态做六类，服务端过滤保证分页和空态正确。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-095',4,'影响','影响','新增 `enums/WaybillListTab`；修改 `WaybillController`、`WaybillService`、`WaybillMapper`；App `LogisticsApi`、`HttpLogisticsApi`、`OrdersFragment`、`fragment_orders.xml`、`strings.xml`；契约 §2/§7；操作手册 §5.13。无数据库迁移、无新增接口。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-096',1,'背景','背景','收件人可能是站外用户，没有 App 账号，签收通知只能靠短信；若号码未在短信沙盒登记，短信发不出去，而「填写收件地址」页当前只校验格式。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-096',2,'决策','决策','- 8082 新增通用接口 `GET /logistics/phone/registered?phone=`，内部走 sms-server `PHONE_EXISTS`；`registered=false` 返回 200，`SMS_UNAVAILABLE` 只在短信服务异常时返回。
- 后端能力收敛为 `PhoneService`，APP 收敛为 `PhoneChecker.check(api, phone, callback)`（格式 + 登记，未登记归 `PHONE_UNREGISTERED`），任何带手机号输入的业务可复用。
- 地址页仅在 `TARGET_RECEIVER` 时调用；未登记或查询失败均用输入框内联红字阻止提交。
- 寄件人手机号不查：注册必经短信验证码，必然已在沙盒登记（与 D-042 同源）。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-096',3,'原因','原因','不把校验绑死在地址模块；注册账号手机号天然健康，无需重复检查，只有站外收件人才有短信不可达风险。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-096',4,'影响','影响','新增 `SmsPhoneClient`、`PhoneService`、`PhoneController`、`PhoneRegisteredRespVO`、`ErrorCode.SMS_UNAVAILABLE`、`WebConfig` 增加 `/logistics/phone/**`；APP 新增 `PhoneChecker`、`AuthError.PHONE_UNREGISTERED`、`LogisticsApi.checkPhoneRegistered`；修改 `AddressEntryActivity`；契约 §1/§2/§20。无数据库迁移。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-097',1,'背景','背景','批量设置员工昵称脚本原来生成「网点名·姓名」，需要改为只保留网点名。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-097',2,'决策','决策','脚本直接写 `site_name` 作为昵称；App 账号切换行仍自动追加职位。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-097',3,'原因','原因','项目所有者要求；同网点同职位的昵称会重复，识别退化为手机号/职位。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-097',4,'影响','影响','修改 `.ai/脚本/批量设置员工昵称.ps1`；不改服务端与 App 代码，未执行脚本。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-098',1,'背景','背景','揽收核验需要演示「身份证信息验证」，但当前没有真实 OCR / 实名核验服务，照片只存档。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-098',2,'决策','决策','拍照成功后在照片卡片内显示「身份证信息核验中……」，固定 1 秒后切换为绿色「✓ 核验完成」+ 绿色描边；核验期间禁用「核验」按钮，未完成时点核验给出等待提示。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-098',3,'原因','原因','纯客户端 Mock，不引入接口与费用；交互上给寄件人身份核验一个可演示的完整状态。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-098',4,'影响','影响','修改 `dialog_pickup_verify.xml`、`StaffPickupFragment`、`strings.xml`、`colors.xml`，新增 `bg_pickup_verified.xml`；不改后端与接口契约。后续接真实识别时替换 `startPhotoCheckMock()`。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-099',1,'背景','背景','支线「营业网点 → 枢纽」允许起点或目的枢纽派车，工作台司机下拉会把目的枢纽的司机也算进来，与「只显示当前网点的司机」的预期不符。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-099',2,'决策','决策','`HandoverResourceRule.candidateSiteIds` 只返回 `origin_site_id`；司机与车辆共用该规则，工作台候选与建单校验同步收紧。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-099',3,'原因','原因','项目所有者要求按网点视角派车；回程车调度能力不删除，记入待办 `F-20`，需要时恢复支线分支。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-099',4,'影响','影响','修改 `HandoverResourceRule`；`index.html` 与 `HandoverResourceGuard` 无需改代码；契约 §19.2、操作手册 §5.7、待办 `F-20`；覆盖 D-078 中「支线允许目的枢纽派车」的部分。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-100',1,'背景','背景','工作台「模拟网点入站」查询只显示 `状态 3`，需要对照代码才知道是「运输中」。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-100',2,'决策','决策','`WaybillSiteRespVO` 增加 `statusName`，复用 `WaybillService.statusName`；工作台显示「状态 3 运输中」，名称缺失时退回数字。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-100',3,'原因','原因','状态名称只保留后端一份映射，页面不再自行翻译；内部脚本对新增字段无感。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-100',4,'影响','影响','修改 `WaybillSiteRespVO`、`WaybillInboundService`、`WaybillService`（`statusName` 改 `public static`）、工作台 `index.html`；契约 §18.1。无数据库迁移。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-101',1,'背景','背景','工作台每次刷新或重建分组会把司机下拉重置为候选第一个；用户选了李明，刷新后界面变回司机十一号，提交时按错误司机建单。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-101',2,'决策','决策','用 `state.selections` 按 `transportLineId` 保存选择；`renderDetail` 重建前收集、重建后优先恢复；恢复前检查 option 是否存在，不可用时回退并提示一次。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-101',3,'原因','原因','避免界面显示与提交值不一致；司机被占用时回退要显式告知，不能静默换人。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-101',4,'影响','影响','只改工作台 `index.html`；后端建单逻辑不变。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-102',1,'背景','背景','账号中心账号列表用 `RecyclerView` 放在 `MaterialCardView` 内，`wrap_content` 测量不可靠，末尾「添加账号」行没有渲染出来。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-102',2,'决策','决策','账号列表改为 `LinearLayout` 逐行 inflate `item_account_switch`，末尾固定 inflate `item_account_add`；绑定逻辑抽成 `AccountAdapter.bindAccountRow`，登录页仍用 RecyclerView 适配器。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-102',3,'原因','原因','保持账号列表与「添加账号」在同一张卡片内，不再新增第二张表单；动态行高度由外层 ScrollView 承担。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-102',4,'影响','影响','修改 `activity_account_center.xml`、`AccountCenterActivity`、`AccountAdapter`；登录页行为不变。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-103',1,'背景','背景','账号中心添加账号只入列表，当前会话不变，用户还要再点一次才能进入新账号。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-103',2,'决策','决策','`AccountSessionManager.applyAddAccount` 复用 `activate`，添加成功即切换；提示文案改为「账号已添加并切换」。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-103',3,'原因','原因','添加账号的意图就是使用它；切换规则与手动切号一致（同步旧会话、清寄件草稿、刷新岗位）。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-103',4,'影响','影响','修改 `AccountSessionManager`、`strings.xml`；登录页与账号中心其余逻辑不变。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-104',1,'背景','背景','待办中的驿站完整运营（原 `F-11`）是否继续推进。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-104',2,'决策','决策','不做驿站业务；`F-11` 移入搁置清单 `G-04`，驿站相关的状态与派送设计问题一并移出待办。`logistics_site.site_type=3` 与动作码 12「驿站签收」保留不用，不做迁移；派送保持仅上门。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-104',3,'原因','原因','项目所有者明确不做驿站。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-105',1,'背景','背景','封单后货物必须按交接单运走，用户取消不应把货从清单里摘出；同时已揽收后已消耗物流资源，取消不应退款。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-105',2,'决策','决策','- 取消分两阶段：未封单的 `1/2/10` 立即生效；`10已封单` 与 `3运输中` 只写 `waybill_cancel(status=1待生效)`，运单状态与交接单不变。
- 下一站入站时发现待生效取消，运单转 `8退回中`、写退回单（`status_before=10`）与轨迹，取消单置 `2已生效`；运单已进入 `5/6/8/9` 时置 `3已失效`。
- `4派送中` 拒绝取消。
- 只有取消前实际处于 `1待揽收`（含异常来源为 `1`）的取消写支付终止事件（关单/退款）；`2已揽收` 及以后不退款、不写支付事件。
- 不提供撤回取消申请。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-105',3,'原因','原因','封单代表运输承诺，取消是独立的业务线；已揽收后资源已消耗，不退款；到站拦截是唯一既能保证运输、又能安全转退回的时点。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-105',4,'影响','影响','`waybill_cancel` 增加 `status`/`invalid_reason`；`WaybillCancelService`、`WaybillInboundTxService`、运单详情 `cancelPending`、App 详情页、物流契约 §7/§8/§9/§18；新增 `V20`。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-106',1,'背景','背景','`waybill.status` 同时承载运输阶段、取消、异常、退回，`6/7/8/9` 互相覆盖，「退回中」无法继续表达运输阶段；迁移规则散落在各 Service 的 `if (status == ...)` 中，无法枚举校验。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-106',2,'决策','决策','- 拆四维：`status`（`1待揽收/2已揽收/3运输中/10已入站/4派送中/5已签收`，仅运输阶段）、`biz_status`（`0正常/1已取消/2退回中/3已退回`）、`exception_status`（`0正常/1异常`）、`route_direction`（`1正向/2退回`）。停用 `6/7/8/9`。
- 唯一口径：是否取消/退回看 `biz_status`；申请进度看 `waybill_cancel.status`；显示优先级 `异常 > 已取消/退回中/已退回 > 运输阶段`；待生效取消不写 `biz_status`，只写 `waybill_cancel.status=1` 与详情 `cancelPending=true`。
- 状态迁移物理化：`WaybillState`、`WaybillEvent`、`TransitionRule` 表、`WaybillStateMachine.fire`；唯一写入入口 `WaybillStateMapper.updateState`，按四字段条件更新；启动时 `WaybillTransitionTable.validate()` 校验。
- 入站顺序固定：先 `INBOUND`（`3→10`），再 `CANCEL_EFFECT`；装车按交接单方向守卫：正向只装 `biz=0`，退回只装 `biz=2`。
- 轨迹新增 `biz_status_after`，旧 `status_after` 保留不重写。
- 订单页新增「售后」tab：`biz_status IN (1,2,3) OR exception_status=1`；「其他」作历史与未知兜底。
- 异常标记收紧：`biz=0`、`exception=0`、`status IN (1,2,10)`、无进行中交接单、无待生效取消；标记不改 `status`。
- 退回到达不自动入站，按正常封单运输到下一站再入站；退回签收置 `biz=3`，`status` 保持 `10`。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-106',3,'原因','原因','退回是另一条路径，不应覆盖运输阶段；状态规则需要可枚举、可校验、单点写入。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-106',4,'影响','影响','新增 `V21`（字段、索引、回填）；`WaybillMapper`、`HandoverService`、`WaybillCancelService`、`WaybillExceptionService`、`WaybillService`、列表 tab、App 详情与订单页；契约 §7/§8/§9/§10/§18；R1–R8 任务表见待办。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-107',1,'背景','背景','`F-18` 剩余的工作台鉴权与系统自动派单是否继续推进。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-107',2,'决策','决策','整条移入搁置 `G-05`，不再推进；工作台与内部接口保持不鉴权，派单仍由人工选司机与车辆。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-107',3,'原因','原因','项目所有者明确暂停该项；核心运单链路、四维状态、取消/异常/退回已完成。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-107',4,'影响','影响','`F-18` 从快递业务待办删除。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-108',1,'背景','背景','鉴权、限流、会话吊销、账号安全等事项是否在本阶段推进。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-108',2,'决策','决策','全部移入搁置 `G-06`，本阶段不考虑鉴权；内部接口、支付接口、工作台按局域网演示处理，付费线（到付、欠费、退款、Outbox 重投）同样不引入令牌。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-108',3,'涉及','涉及','快递 `S-04`；auth `F-09`、`S-01`、`S-02`、`E-04`、`F-03`、`F-04`、`F-05`、`F-01`、`F-07`、`F-10`。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-108',4,'原因','原因','项目所有者决定本阶段不做安全加固。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-108',5,'影响','影响','契约中相关接口均标注「内部接口，不鉴权，仅限局域网演示」。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-109',1,'背景','背景','寄付件下单后 `status=1`、`pay_status=0`，订单卡片右上角主状态显示「待揽收」，与所在「待支付」tab 及左下角支付文案自相矛盾。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-109',2,'决策','决策','显示名优先级在 D-106 基础上插入「待支付」：`异常 > 已取消/退回中/已退回 > 待支付 > 运输阶段`；触发条件为 `status=1 且 pay_status=0`。`status`、`transportStatusName` 与内部接口不变；App 无需改动，列表与详情共用 `statusName`。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-109',3,'原因','原因','支付是独立维度，不进入运输状态机；只修正展示口径，避免把「待揽收」误读为可以去揽收。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-109',4,'影响','影响','`WaybillService.displayStatusName`、契约 §7、操作手册 §5.13。无数据库迁移，无接口字段变化。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-110',1,'背景','背景','`F-17` 曾写「支付页支付宝行已放开」，但代码实际是占位：收银台沙箱行 `alpha=0.4`、单选框禁用、文案「暂未开放」；下单页硬编码 `payChannel=1`，App 无法建出支付宝单；工程内没有二维码渲染能力。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-110',2,'决策','决策','- 下单页（寄付）新增「支付渠道」选择：模拟支付（默认）/ 支付宝沙箱，`payChannel` 随 `WaybillDraft` 落库。
- 渠道在创建支付单时固定，收银台只读不切换；点击渠道行提示「支付渠道由下单时选择」。
- 收银台按 `payChannel` 分流：模拟单走 `mock-pay`；支付宝单展示 ZXing 渲染的二维码，主按钮为「我已完成支付」，点击调 `sync` 主动查单。
- 新增 `app/build.gradle.kts` 依赖 `com.google.zxing:core:3.5.3`，仅用于编码不引入相机；新增 `QrCodeBitmap` 工具。
- 支付宝单二维码为空视为支付单失效：隐藏二维码、禁用按钮并提示重新下单。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-110',3,'原因','原因','同一业务只能有一张活跃支付单且不换渠道，渠道必须在下单时确定；`qr_code` 是字符串，不渲染成图片无法扫码。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-110',4,'影响','影响','`OrderCreateActivity`、`activity_order_create.xml`、`PaymentActivity`、`activity_payment.xml`、`strings.xml`、`app/build.gradle.kts`、新增 `QrCodeBitmap`；操作手册 §5.17；待办 `F-17`。无后端接口、数据库与契约变更。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-111',1,'背景','背景','`auth_user_profile.avatar_url` 只有字段没有上传能力，App 用手机号后两位文字占位。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-111',2,'决策','决策','- `POST /auth/profile/avatar` 上传，单文件上限 2MB，按文件头识别 JPG / PNG / WebP，不信任客户端 Content-Type。
- 落盘 `auth.avatar.dir`（默认 `./a_run_env/uploads/avatar`），文件名 UUID；`avatar_url` 只存相对地址 `/auth/avatar/{文件名}`。
- `GET /auth/avatar/**` 公开静态访问；重复上传删除本服务旧文件，历史外部 URL 不动。
- App 用系统照片选择器，压缩为 512×512 JPEG 后 multipart 上传；展示用轻量 `AvatarLoader`，不引入图片库。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-111',3,'原因','原因','单机部署本地磁盘足够；相对 URL 换 IP/端口不失效；不增加第三方依赖。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-111',4,'影响','影响','auth `ProfileController`、`ProfileService`、`ProfileMapper`、`AvatarService`、`WebConfig`、`AuthProperties`、`application.yml`；App `AuthApi`、`HttpAuthApi`、`AvatarLoader`、资料页/我的页/账号中心布局；契约 §2.3/§2.4；操作手册 §5.18。无数据库迁移。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-112',1,'背景','背景','`auth_outbox` 表已建但无生产者与消费者，修改真实姓名后物流员工与培训记录仍是旧名。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-112',2,'决策','决策','- `ProfileService.update` 在同一事务比较旧值，姓名变化且新值非空时写 `auth_outbox(event_type=1, target_service=2)`。
- 新增 `AuthOutboxDispatchService` 与 `AuthOutboxJob`，每 60 秒投递 `POST /logistics/internal/staff/name-changed`；失败按 1/2 分钟退避，3 次后置为已放弃。
- logistics 按账号更新 `logistics_staff.staff_name` 与全部 `staff_training.trainee_name`；查不到记录返回 200，保证重复投递幂等。
- 清空姓名不发事件；揽收取证、发证人等历史快照不更新。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-112',3,'原因','原因','跨库不能强一致，Outbox 保证最终一致；`staff_name` 为 NOT NULL，清空姓名无法同步，故跳过。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-112',4,'影响','影响','auth `AuthOutboxMapper`、`AuthOutboxRow`、`LogisticsClient`、`AuthProperties`、`application.yml`；logistics `InternalStaffController`、`StaffService`、`StaffMapper`、`StaffTrainingMapper`；双端契约；操作手册 §5.19。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-113',1,'背景','背景','支付单 30 分钟关闭后，运单仍停在「待支付」；点击去支付时又拿不到可用支付单。需要同时解决“关闭后状态不收口”和“关闭与支付成功的竞态”。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-113',2,'决策','决策','- 寄付用户支付窗口 30 分钟：`mockPay` 超过 30 分钟返回 `PAYMENT_EXPIRED`，支付宝 `timeout_express` 固定 30 分钟。
- 支付单有效期 35 分钟：多出的 5 分钟用于接收 30 分钟前已发起支付的迟到回调，避免一刀切。
- 30～35 分钟运单显示「支付确认中」，从「待支付」移到「其他」，`payable=false`。
- 35 分钟关闭支付单时，同一事务写 `payment_outbox(event_type=4)`；物流消费后系统取消运单，原因「支付超时未支付」。
- 已支付单不会被关闭，因此不会产生事件；物流消费时再按 `pay_status=0` 行锁复核。
- 不做物流侧未支付扫描任务，关闭事件是唯一收口来源。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-113',3,'原因','原因','关闭动作必须由支付侧以事务方式产生事实，物流才能可靠收口；5 分钟缓冲覆盖迟到回调，避免误取消已支付运单。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-113',4,'影响','影响','payment `PaymentService`、`PaymentMapper`、`PaymentOutboxMapper`、`PaymentOutboxDispatchService`、`LogisticsClient`、`PaymentRespVO`、`ErrorCode`、`V5`；logistics `WaybillMapper`、`WaybillService`、`WaybillListTab`、`WaybillCancelService`、`InternalWaybillController`、`WaybillDetailRespVO`、`V22`；App 运单与支付模型、详情页、收银台；契约、操作手册 §5.20。存量单需一次性调用收口接口。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-114',1,'背景','背景','支付渠道在下单建运单时固定，收银台点击「沙箱支付」只提示「渠道由下单时选择」，用户无法切换。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-114',2,'决策','决策','- payment 新增 `POST /payment/orders/{id}/switch-channel`，入参 `payChannel`。
- 仅待支付且仍在 30 分钟窗口内的单可切换；旧单为支付宝时先 `alipay.trade.close`，再关本地单并新建目标渠道单。
- 旧单关闭后不再出现在未终结列表；新单沿用原业务、金额、付款方式与付款人。
- 切换在同一事务内，新单创建失败回滚，旧单保持可用。
- App 收银台两行改为直接切换，成功后重新渲染二维码与按钮；切换期间禁用支付。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-114',3,'原因','原因','用户需要在付款前改渠道；旧渠道交易必须先关闭，否则同一笔业务可能被支付两次。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-114',4,'影响','影响','payment `PaymentController`、`PaymentService`、`AlipayClient`、`AlipayPaymentService`、`PaymentSwitchChannelReqVO`；App `PaymentApi`、`HttpPaymentApi`、`PaymentActivity`、strings；payment 契约 §2/§5.1。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-115',1,'背景','背景','下单页与收银台都能选渠道，下单页选择只决定第一张支付单，用户容易误以为渠道被固定。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-115',2,'决策','决策','- 下单页移除「支付渠道」选项，统一以 `payChannel=1` 建首张支付单。
- 渠道只在收银台选择/切换；切换沿用 D-114 的 `switch-channel` 接口。
- 收银台默认「模拟支付」，点「沙箱支付」后才切到支付宝并生成二维码。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-115',3,'原因','原因','渠道属于支付动作，不应在下单表单里重复出现；收银台切换已能覆盖付款前的所有场景。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-115',4,'影响','影响','App `OrderCreateActivity`、`activity_order_create.xml`、`strings.xml`；操作手册 §5.17；待办 `F-17`。无后端与数据库变更。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-116',1,'背景','背景','寄付收银台只能展示二维码，用户需要手动扫码；到付无账号的收件人又必须依赖二维码/链接。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-116',2,'决策','决策','- payment 新增 `POST /payment/orders/{id}/app-pay`，服务端用 `alipay.trade.app.pay` 签名返回 `orderStr`。
- App 引入支付宝 SDK 15.8.42，启动时 `EnvUtils.setEnv(SANDBOX)`；点「沙箱支付」后切渠道并直接拉起沙箱支付宝。
- SDK 回调 `9000` 后调 `sync` 入账；取消/失败保留二维码兜底。
- 二维码 `precreate`、`qr_code` 与收银台二维码组件全部保留，后续给到付无账号收件人发送二维码/支付链接，复用 `precreate + pay_token`。
- 详情页支付成功后「去支付」变「完成」，隐藏取消按钮，点完成关闭页面。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-116',3,'原因','原因','寄付用户有 App，直接拉起支付宝体验更好；到付收件人可能没有 App 账号，二维码/链接仍是必要通道。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-116',4,'影响','影响','payment `AlipayClient`、`AlipayPaymentService`、`PaymentService`、`PaymentController`、`AppPayRespVO`、契约 §2/§6.1；App `build.gradle.kts`、`FishApp`、`AndroidManifest`、`PaymentApi`、`HttpPaymentApi`、`PaymentActivity`、`WaybillDetailActivity`、strings；操作手册 §5.17；待办 `F-15`。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-117',1,'背景','背景','`/workbench/` 只有封单与演示工具两个页签，内部接口全部不鉴权，缺少登录、概览与交接单监管，无法作为物流管理员系统使用。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-117',2,'决策','决策','- 只做平台级管理员，不新增员工角色；复用现有 auth 账号，按手机号白名单 `logistics.workbench.admin-phones` 判定，默认唯一管理员 `13606666666`。
- 新增管理端前缀 `/logistics/workbench/**`：登录与续期公开，其余由 `WorkbenchAdminInterceptor` 校验 Bearer 并比对白名单；非白名单返回 403 `ADMIN_FORBIDDEN`。
- 登录由 logistics 代理调用 auth `/auth/login/password`，再调 `/auth/internal/verify` 取完整手机号比对；refresh 令牌重新种为 `wb_refresh`（Path=`/logistics/workbench`，HttpOnly，7 天）。
- 前端继续纯静态多页：`login.html`、概览 `index.html`、`operation.html`（原网点作业）、`handovers.html`；公共脚本 `assets/common.js` 负责 401 自动续期与重放。
- 对外地址不带 `.html` 后缀：`/workbench/login`、`/workbench/operation`、`/workbench/handovers`，`/workbench` 302 到 `/workbench/`；静态资源统一用绝对路径 `/workbench/assets/**`。
- 概览提供今日入站/发车、待发与在途交接单、暂存、待派送、待退回签收、异常指标；交接单页只读，待发超 2h、在途超线路时效标红。
- 原 `/logistics/internal/**` 保持不鉴权，继续供脚本与演示工具使用；网点 CRUD 与责任区维护延后，写入待办。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-117',3,'原因','原因','平台级单管理员最贴合当前毕设范围；白名单避免改角色模型与 App 登录逻辑；独立管理端前缀可加鉴权而不打断现有脚本。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-117',4,'影响','影响','logistics `WorkbenchProperties`、`WorkbenchAdminInterceptor`、`WorkbenchSessionController/Service`、`WorkbenchDashboardController/Service`、`WorkbenchHandoverController/Service`、`WorkbenchOperationController`、`WorkbenchQueryMapper`、`WorkbenchAuditMapper/Service`、`AuthClient`、`WebConfig`、`ErrorCode`、`V23__workbench_audit_log.sql`、`static/workbench/*`；契约 §1/§2/§19.5-19.8；操作手册 §5.7；待办「网点管理」。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-118',1,'背景','背景','`operation.html` 沿用旧演示页的自带 CSS，与概览、交接单两套风格；演示工具混在网点作业页签里，页面职责不清。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-118',2,'决策','决策','- 删除 `operation.html` 内联样式，统一引用 `assets/workbench.css`；顶栏统一为 `.brand + .nav`，导航固定为概览/网点作业/交接单/系统工具/退出。
- 网点列表增加 4 个汇总卡（总数、营业网点、转运中心、启用中）和编码/名称本地搜索。
- 网点详情增加待交接/已封单/待派送/待退回签收/无法交接汇总条与粘性操作条；线路分组、司机车辆选择、封单逻辑保持不变。
- 演示工具迁到独立 `tools.html`，路由 `/workbench/tools`；内部接口与功能不变，页面仍走管理员登录守卫。
- 共享样式补充 `.site-card`、`.summary-strip`、`.group-card`、`.tool-card`、`.alert`、`.toast` 等页面级类。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-118',3,'原因','原因','视觉与交互统一到同一套设计，同时保持封单行为与 `state.selections` 选择保留逻辑不变，避免影响既有操作。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-118',4,'影响','影响','`WorkbenchPageController`、`static/workbench/operation.html`、`tools.html`、`assets/workbench.css`、`index.html`、`handovers.html`；契约 §19；操作手册 §5.7。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-119',1,'背景','背景','顶部导航只有 4 个入口，后续要扩到运单监管、员工、车辆、线路、计费、字典、审计等十余个模块，横排会拥挤且无法分组。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-119',2,'决策','决策','- 新增 `assets/shell.js`：统一注入深色左侧导航、顶栏与内容区，按 `body[data-page]` 高亮当前项。
- 导航分组：概览、运营监管、基础数据、规则配置、系统；未上线模块显示「待上线」占位，不做死链。
- 现有概览、网点作业、交接单、系统工具迁移到新壳层，页面业务脚本不动。
- 移动端侧栏改为抽屉，顶栏出现菜单按钮，点击遮罩关闭。
- 网点管理继续延后，包括高德地址接入，不进入导航。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-119',3,'原因','原因','左侧导航是后台系统标准形态，分组后可持续扩展，且迁移成本集中在共享壳层。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-119',4,'影响','影响','`assets/shell.js`（新增）、`assets/workbench.css`、`index.html`、`operation.html`、`handovers.html`、`tools.html`；操作手册 §5.7；待办「网点管理」。无后端与数据库变更。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-120',1,'背景','背景','左侧导航已就位，但员工、车辆、线路路由、运费保价、字典、运单监管、审计日志和交接单作废仍缺接口与页面。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-120',2,'决策','决策','- 新增管理端 CRUD：员工（调岗/离职复职/发证）、车辆、线路与路由、运费规则、保价规则、四类字典；列表统一 `{items,total,page,size}`，不做物理删除。
- 新增运营监管：运单检索/详情/轨迹、管理员解除异常、审计日志分页。
- 交接单新增 `status=3 已作废`；仅待发且没有任何已装车票的交接单可作废，作废后释放司机、车辆与冻结运单，不删行。
- 所有写操作写 `workbench_audit_log`；管理员身份来自 `WorkbenchAdminInterceptor` 请求属性。
- 网点管理继续延后，包含高德地址接入，不在 B–D 范围。
- 静态资源引用统一加 `?v=20261203`，避免浏览器缓存旧 CSS/JS。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-120',3,'原因','原因','答辩演示需要完整后台，但网点地址与层级设计未定，先补齐不依赖网点新增的主数据、规则和监管能力。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-120',4,'影响','影响','`controller/workbench/*Admin*`、`service/workbench/admin/*`、`mapper/Workbench*Admin*`、`mapper/Workbench*Query*`、`vo/workbench/admin/*`、`static/workbench/{staff,vehicles,lines,pricing,dicts,waybills,audit}.html`、`handovers.html`、`index.html`、`assets/crud.js`、`V24__handover_void.sql`；契约 §2/§19.9；操作手册 §5.7。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-121',1,'背景','背景','网点作业功能完整，但演示时看不出哪个网点有活、详情缺少流程引导、交接无二次确认、结果只有文字，App 端操作后还要手动刷新。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-121',2,'决策','决策','- 网点列表合并 `/dashboard` 的网点统计，卡片显示待交接/待派送/在途数量，按工作量倒序，并给工作量最大的网点加「推荐」标记。
- 详情增加五步流程条（到站→分拣封单→司机装车→发车→到达）、更新时间与 5 秒自动刷新开关；自动刷新在页面隐藏、加载中、提交中或确认框打开时暂停。
- 「立即交接」前用统一确认框展示线路数与票数；结果改为卡片，展示交接单号、票数与失败原因，并提供「查看交接单」入口。
- 空网点改为引导态：返回网点或去系统工具模拟入站。
- 正向/退回分组加左侧色条，已封单行弱化。
- 静态资源版本号统一升到 `v=20261203b`，避免旧缓存。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-121',3,'原因','原因','答辩演示需要快速定位有货网点、看清作业阶段、避免误操作，并在交接成功后明确下一步。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-121',4,'影响','影响','`static/workbench/operation.html`、`assets/workbench.css`、各页面静态资源版本参数；操作手册 §5.7。无后端接口与数据库变更。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-122',1,'背景','背景','司机 App 点「到达」后只更新当前网点，运单仍是 `3运输中`，还要到系统工具手动模拟入站，演示流程被切成两段。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-122',2,'决策','决策','- 保留 `/logistics/handover/{id}/arrive` 对外契约不变；到达事务提交后，由 `HandoverArrivalService` 按交接单清单批量调用现有 `WaybillInboundService.inbound`，运单 `3 → 10`，复用待生效取消、退回与轨迹动作 14。
- 入站放在到达事务之后，避免持锁调用 `REQUIRES_NEW` 入站造成等待；入站失败只记日志，不影响到达响应。
- 到达改为幂等：已是 `2已到达` 时返回详情并补跑自动入站；`0待发` 仍 409。
- 自动入站由 `logistics.handover.auto-inbound-on-arrive` 控制，默认 `true`；关闭后恢复手动入站。
- App 不改；系统工具「模拟网点入站」保留为补录兜底。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-122',3,'原因','原因','交接单清单在封单时已冻结，整车到达后统一入站业务上成立；演示时少一次手工操作，同时保留关闭开关应对真实场景的逐票核对。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-122',4,'影响','影响','新增 `HandoverArrivalService`、`HandoverProperties`；修改 `HandoverController`、`HandoverService.arrive`、`application.yml`；契约 §2/§12.3；操作手册 §5.8。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-123',1,'背景','背景','logistics 的 V1–V24 迁移混有建表、加列、改状态与种子数据，历史难读；旧保价数据本身错误，没有保留价值。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-123',2,'决策','决策','- 从已到 V24 的 `fish_logistics` 导出结构，追加种子数据（网点、线路、路由、字典、运费规则等），生成唯一的 `db/baseline/V1__baseline.sql`。
- logistics 的 `spring.flyway.locations` 改为 `classpath:db/baseline`；旧 `db/migration` 24 个文件原样归档，不再扫描、不删除。
- 重建 `fish_logistics`、`fish_payment`、`fish_sms`；`fish_auth` 全库保留。
- 重建前导出 `logistics_staff`、`staff_training`、`staff_apply`、`vehicle`、`staff_seq`，重建后恢复并按最大工号校正 `staff_seq`。
- 运单、交接单、轨迹、审计、支付流水等业务数据全部丢弃；配置表与种子一致，重建不丢后台配置。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-123',3,'原因','原因','账号与人员档案要保留，业务历史是错误数据；单一 baseline 让迁移历史清晰，后续保障/理赔从 V2 开始。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-123',4,'影响','影响','`server8082-logistics/src/main/resources/application.yml`、`db/baseline/V1__baseline.sql`；操作手册 §2/§4。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-124',1,'背景','背景','保价与运费混在一次试算里，用户自由填写申报价值，既脱离运输计价，又无法约束乱报。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-124',2,'决策','决策','- 取消 `declaredValue`；运单只选保障套餐，套餐含固定保费与最高保额。
- 赔付口径改为 `min(核定损失, 套餐保额)`；购买阶段不再计算保价费。
- logistics V2 新建 `insurance_product`、`waybill_insurance`，删除 `waybill` 的申报价值/保价费/保价规则列和 `insurance_rule` 表。
- 运费试算只返回运费；保障试算独立为 `GET /logistics/insurance/products` 与 `POST /logistics/insurance/quote`。
- 下单金额 = 运费 + 保障保费；保障单保存套餐名、保额、保费快照。
- 管理端「运费与保价」拆为「运费规则」和「运输保障」两个页面；保障套餐支持新增、编辑、启停。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-124',3,'原因','原因','保额由套餐封顶，用户无法随口报高；运费与保障各自计价，后续理赔可直接按保额与核定损失计算。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-124',4,'影响','影响','`db/baseline/V2__insurance_product.sql`、`InsuranceService`、`InsuranceProductAdminService`、`WorkbenchInsuranceProductController`、`WaybillService`、`WaybillCreateReqVO`、`WaybillDetailRespVO`、`PriceQuoteService`、`static/workbench/{pricing,insurance}.html`、App 下单与运单详情；契约 §2/§3/§4/§19.9；操作手册 §12。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-125',1,'背景','背景','保障已经独立，但缺少从“运单丢失/破损”到“申请理赔”再到“管理端审核”的闭环；用户不能自助申请，管理端也没有理赔入口。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-125',2,'决策','决策','- logistics V3 新增 `claim` 表；异常原因新增“丢失”，轨迹新增“登记丢件”。
- 管理端运单监管新增“登记丢件”，写异常维度与轨迹，作为理赔前置条件。
- 用户可在 App 对“已支付、已投保、有丢失/破损异常”的运单发起理赔；管理端可代录。
- 理赔状态：`0待审核 → 1待赔付 → 2已赔付`，另有 `3已驳回`、`4已撤销`。
- 同一运单同时只允许一张进行中或已赔付理赔；有理赔时禁止取消。
- 管理端审核通过时核定金额不得超过 `min(损失金额, 保额)`；Round 2 不执行赔付，赔付在 Round 3 接入。
- 理赔凭证图片复用 Base64 落盘，最多 3 张，存 `data/claim-evidence`。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-125',3,'原因','原因','先打通申请与审核，赔付资金出口单独一轮实现，避免一次改动跨度过大。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-125',4,'影响','影响','`V3__claim.sql`、`ClaimService`、`WaybillLostService`、`ClaimController`、`WorkbenchClaimController`、`ClaimMapper`、`static/workbench/claims.html`、`waybills.html`、App `ClaimApplyActivity`、`WaybillDetailActivity`；契约 §2/§3.3/§19.9；操作手册 §13。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-126',1,'背景','背景','赔付金额通常大于原支付金额，原路退款受“一笔支付只能退一次且不能超过原金额”限制，无法覆盖保额理赔。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-126',2,'决策','决策','- 支付服务新增 `payment_payout` 与 `POST /payment/internal/claim-payout`，赔付单独立于退款。
- 按理赔单号幂等；模拟渠道即时置“已打款”，赔付单号 `CP + yyMMdd + 8 位日序号`。
- 物流侧赔付成功后理赔单 `1 → 2已赔付`，保障单 `1 → 3已理赔`；失败保持待赔付可重试。
- 管理端理赔详情增加“确认赔付”；审计记录赔付单号。
- App 增加“我的理赔”列表与撤销；理赔申请支持最多 3 张凭证照片。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-126',3,'原因','原因','真实赔付是资金流出，不应复用订单退款；独立赔付单既不受原支付金额限制，也保留幂等与审计轨迹。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-126',4,'影响','影响','`V6__claim_payout.sql`、`ClaimPayoutService`、`PaymentPayoutMapper`、`PaymentClient.payoutClaim`、`ClaimService.payout`、`WorkbenchClaimController`、`claims.html`、App `ClaimListActivity`、`ClaimApplyActivity`、`fragment_profile.xml`；支付契约 §2/§8.1；物流契约 §2/§3.3；操作手册 §13。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-127',1,'背景','背景','取消/退回只退款，保障单仍显示“保障中”；概览没有理赔指标，理赔凭证只能落盘看不到，运单详情也看不到关联理赔。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-127',2,'决策','决策','- 取消/退回生效时 `waybill_insurance` 由 `1保障中` 置 `2已退保`，只处理仍在保障中的保单。
- 概览增加待审核理赔、待赔付理赔、累计赔付金额、有效保障单四项指标，并加理赔/运单/保障/网点作业快捷入口。
- 理赔详情增加凭证查看接口，按相对路径读取，路径越界或文件缺失返回 404；前端凭 Bearer 拉取 blob 打开。
- 运单监管详情返回最新理赔摘要，展示理赔单号、状态、核定金额、赔付单号。
- 运单详情展示保障单状态：保障中/已退保/已理赔。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-127',3,'原因','原因','退款与保障状态必须一致，否则演示时会出现“已取消但仍在保障中”；工作台指标与凭证可见性直接影响答辩演示完整度。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-127',4,'影响','影响','`WaybillInsuranceMapper.markCancelled`、`WaybillCancelService`、`WorkbenchQueryMapper`、`WorkbenchDashboardService`、`WorkbenchDashboardRespVO`、`index.html`、`WorkbenchClaimController`、`ClaimEvidenceStorage`、`claims.html`、`WorkbenchWaybillDetailRespVO`、`WaybillAdminService`、`waybills.html`；物流契约 §2/§19.9；操作手册 §13。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-128',1,'背景','背景','原决策日志未单列问题；决策、原因与影响见下。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-128',2,'决策','决策','- 内部接口：`/logistics/internal/**` 增加共享 token `X-Internal-Token`，配置键 `logistics.internal-token`（默认 `fish-internal-dev`）；auth、payment 调用方默认带该头，脚本增加 `-InternalToken`。管理台工具页改走 `/logistics/workbench/tools/**` 代理并写审计。
- 管理台 XSS：`crud.js` 的抽屉标题与确认文案改 `textContent`，`formatTime` 统一转义；退出登录先续期再注销。
- 会话：refresh 轮换 + 绝对上限 30 天（auth V6），App 读取 `Set-Cookie` 持久化新 refresh。
- 物流权限：装车/发车/到达/签收收紧为司机/网点/归属校验；封单与资源占用加行锁。
- 取消：已揽收（status=2）取消改为生成退回单（biz=2、direction=2）；待生效取消超过 24 小时由定时任务置失效。
- 计费与理赔：logistics V4 用生成列唯一索引保证「同一寄收关系一条启用运费规则」「同一运单一条进行中/已赔付理赔」；payment V7 为退款增加 `retry_count`，3 次失败置终态并告警。
- UI：App 与管理台统一 `#2563EB` 蓝白令牌，新增 `dimens.xml` 与页面级视觉改造。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-128',3,'原因','原因','测试与审查发现内部接口可伪造状态、管理台可被存储型 XSS 接管、refresh 无限续期、已揽收取消成死件、运费与理赔可重复写入；UI 需要统一设计语言。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-128',4,'影响','影响','`WebConfig`、`InternalTokenInterceptor`、`WorkbenchPageController`、`WorkbenchToolsController`、`crud.js`、`common.js`、`SessionService`、`WaybillLifecycleService`、`HandoverService`、`WaybillCancelExpireJob`、`V4__pricing_and_claim_guard.sql`、`V7__refund_retry_count.sql`、`values/colors.xml`、`dimens.xml`、`workbench.css` 等。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-128',5,'验证','验证','全部模块编译通过；内部接口无 token 返回 401；工具页未登录 302；refresh 轮换后新 Cookie 可用；B-01 超时补偿后 `payment.status=4` 且有 outbox；status=2 取消生成 `waybill_return`。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-129',1,'背景','背景','代码审查依赖临时判断，缺少统一、可检索的 Java 原则库；审查口径与强度不稳定。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-129',2,'决策','决策','- 新增 `agent/knowledge/effective-java/`，收录《Effective Java》第 3 版 90 条，共 12 个章节文件 + 使用说明 + 索引。
- 索引按「改动类型」「代码信号」「章节」「强度」四维导航，审查入口固定为 `00-索引.md`。
- AGENTS.md 增加「编码后审查（Effective Java）」：大范围或复杂改动必须触发，其余默认触发，纯文档/配置/格式化不触发。
- 审查由只读子 agent 执行，按索引摘录 3–8 条，不要求通读 90 条；输出分「必须修复 / 建议权衡 / 合理例外」。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-129',3,'原因','原因','项目已进入跨模块改造阶段，状态机、结算、权限、会话等逻辑需要稳定的 Java 设计基线；知识库与项目规范分离，避免文档体系膨胀。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-129',4,'影响','影响','`AGENTS.md` 与 S-054、`agent/knowledge/effective-java/`；项目文档根为 `agent/docs/`，知识库不参与项目文档回写。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-130',1,'背景','背景','全量代码审查发现内部接口令牌可空值绕过、三处 outbox 多实例会重复投递、验证码与 refresh 存在并发重放、建单拆事务会留不可支付的孤儿运单、管理台页面每导航一次轮换两次 refresh 被踢回登录、App 令牌明文落盘。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-130',2,'决策','决策','- 四服务统一内部令牌：配置键 `FISH_INTERNAL_TOKEN`，请求头 `X-Internal-Token`，空配置拒绝，常量时间比较；所有服务间 RestClient 默认携带。
- 三处 outbox 统一数据库租约：auth V7、logistics V5、payment V8 增加 `locked_by/locked_until`，状态更新带 `status` 与 `locked_by` 条件；死信重投清零 `retry_count`。
- refresh 轮换：旧令牌 60 秒宽限只允许换新一次（Lua 取出即删），旧令牌登出同样关闭会话；接口契约 §2.2 按现有轮换实现对齐。
- 建单：本地短事务落库后事务外建支付单，失败补偿删除刚建运单与保障单；支付事件 1/2 真实投递 logistics `refund-done`/`collect-timeout`。
- 管理台页面鉴权由拦截器统一，轮换后的 refresh 写回 `wb_refresh` Cookie。
- App：令牌改 EncryptedSharedPreferences 并排除系统备份；金额改 BigDecimal；JSON null 统一为空串。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-130',3,'原因','原因','安全、资金与状态一致性优先；单实例演示也会被这些缺陷影响（如 GETDEL 兼容、管理台被踢、运单不可支付）。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-130',4,'影响','影响','`TokenService`、`SessionMapper`、`SmsCodeService`、`PaymentOutboxDispatchService`、`EventOutboxDispatchService`、`WaybillService`、`WorkbenchSessionService`、`PersistentSessionStore`、`V5/V6/V7/V8` 迁移与四服务 `application.yml`。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-130',5,'验证','验证','四模块与 App 编译通过；内部接口无令牌 401、正确令牌 200；refresh 轮换/宽限一次/再次 401、旧令牌登出后 401；管理台连续两次页面 200 且每次新 Cookie；App 下单 → 模拟支付 → 新运单显示已支付 ¥20.00；测试后四服务关闭、端口释放。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-131',1,'背景','背景','复审与深层回归发现交接候选按“当前位置”筛人、装车按“归属网点”校验，出现“建单成功但装车 403”；支付并发建单仍可能产生两条活跃单；退款重试与欠费催收缺租约/唯一键；告警在事务内发短信；outbox 认领混用时钟；App 加密存储降级文件与加密文件并存；ID/验证码格式化依赖默认 Locale。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-131',2,'决策','决策','- 交接候选司机改为按归属网点校验，与装车规则一致；车辆仍按当前位置校验。
- payment V9：`active_biz_key` 生成列唯一键、退款 `locked_by/locked_until` 租约、催收 `(payment_id,remind_type,remind_no)` 唯一键；并发建单冲突回查已有活跃单。
- outbox 认领统一数据库 `NOW()`；重复/迟到支付告警移到 afterCommit；切换渠道旧单关闭失败时关闭新单并返回冲突；理赔赔付单号冲突重试一次。
- App 加密存储在打开时合并并清理 fallback 明文文件；ID/验证码格式化统一 `Locale.ROOT`。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-131',3,'验证','验证','- 深层链路：`FF261204000006` 完成下单→支付→揽收→HZ-XH 入站→丢件→理赔→审核→赔付→解除异常；HZ-XH 交接/派送因两张 2026-12-03 遗留待发交接单占用全部司机车辆而阻塞，改用 `FF261204000009` 跑通 HZ-GS→HZ-ZZ→XM-ZZ→XM-SM→签收（status=5）。
- 支付宝：`payChannel=2` 建单与 precreate 返回二维码；伪造异步通知返回 failure 且状态不变；`ALIPAY_NOTIFY_URL` 为空，真实异步成功回调未覆盖。
- 并发：双实例 payment/logistics outbox 各只投递一次；并发建单两次返回同一 paymentNo；并发验证码 200/401；并发理赔 201/409 `CLAIM_DUPLICATED`；交接司机归属不匹配返回业务错误。
- 测试后执行司机/车辆复位（4 名司机、4 辆车），所有服务关闭，8081–8084/8092/8093 端口释放。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-131',4,'影响','影响','`HandoverResourceGuard`、`payment V9`、`PaymentService`、`RefundRetryService`、`PaymentRemindService`、`EncryptedPrefs`、各 NoGenerator；E-16 已收窄，测试数据按用户要求保留。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-132',1,'背景','背景','司机装车只能逐票输入运单号，清单票数多时操作慢，答辩演示不流畅。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-132',2,'决策','决策','App 交接单详情页新增「一键装车（剩余 N 票）」，确认后按清单顺序对未装车项串行调用现有 `POST /logistics/handover/{id}/load`；每票独立校验、幂等，失败不中断并在结束后汇总弹窗；不新增后端批量接口。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-132',3,'原因','原因','清单由服务端封单冻结，现有接口已具备逐票校验、幂等与轨迹写入；新增批量接口会引入部分失败语义与契约变更，当前清单规模收益不足。后续若单张清单票数显著增加，再评估批量接口。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-132',4,'影响','影响','`StaffHandoverDetailActivity`、`activity_staff_handover_detail.xml`、`strings.xml`；接口契约无变化。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-132',5,'验证','验证','App 编译通过；以司机账号按 App 的串行调用顺序对 `HO261204000007` 的 3 票执行装车请求，返回进度 3/3；`handover_item.loaded_at` 全部非空、运单 `status=3`、轨迹动作 3 共 3 条；重复请求不重复写轨迹。真机 UI 点击因设备未连接未覆盖。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-133',1,'背景','背景','揽收核验只把运单置为 `2已揽收`，还要到工作台「模拟网点入站」手动变 `10已入站`，工作台才能封交接单；演示链路被切成两段，与司机到达后自动入站的体验不一致。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-133',2,'决策','决策','新增 `PickupArrivalService` 作为编排层。`verifyPickup` 先调用原揽收事务完成 `1 → 2`（证据、照片、轨迹动作 1）并提交，随后在事务外按揽收网点调用 `WaybillInboundService.inbound(...)`，等价于自动执行一次到达入站：`2 → 10`、轨迹动作 14。自动入站失败只记日志，不回滚揽收，接口仍返回成功；成功时响应 `status=10`，失败或关闭开关时为 `2`。开关为 `logistics.pickup.auto-inbound-on-pickup`（`AUTO_INBOUND_ON_PICKUP`），默认开启。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-133',3,'原因','原因','与 D-122「交接单到达后自动入站」保持同一结构，先提交到达类事务再逐票入站，避免外层持锁时调用 `REQUIRES_NEW` 入站造成等待；演示时跳过装车、发车与运输，揽收完即可封单，同时保留开关与手工补录兜底。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-133',4,'影响','影响','`PickupArrivalService`、`PickupProperties`、`WaybillController`、`application.yml`；`WaybillLifecycleService` 不改；契约 §2/§11/§18、操作手册 §5.3/§5.5。揽收后取消因运单已在寄件网点 `10已入站`，走寄件网点直接取消，不再生成退回单。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-133',5,'验证','验证','物流服务编译通过。端到端：新单 `FF261207000003` 下单 → 模拟支付 → 快递员核验揽收，接口返回 `status=10`；库中 `status=10`、`current_site_id=HZ-XH`、`picked_at` 非空，轨迹动作 1 与 14 各一条，工作台 `HZ-XH` 暂存列表可查到该票。关闭开关后新单 `FF261207000004` 核验返回 `status=2`，轨迹动作 14 为 0。测试后 8081/8082/8083 已关闭并释放端口。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-134',1,'背景','背景','网点作业详情页用 `:has(#viewDetail:not(.hidden))` 把网点网格改造成 300px 左侧列表，与左上角「← 返回网点」重复，右侧线路卡和运单表格宽度被压缩。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-134',2,'决策','决策','删除该双栏 CSS 规则及 1100px 以下媒体查询，详情页只渲染右侧作业区；`#viewSites` 依靠既有 `.hidden` 隐藏。保留网点网格与推荐高亮样式，JS 与后端不变。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-134',3,'原因','原因','详情页的主要任务是选司机车辆并封单，左侧列表占宽且没有额外操作价值；返回按钮已能完成网点切换，删除后表格获得完整内容宽度。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-134',4,'影响','影响','`workbench.css`、`operation.html` 的样式版本号；其他工作台页面不受影响，规则均限定在 `body[data-page="operation"]`。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-134',5,'验证','验证','浏览器登录工作台进入网点作业，点击 XM-HL 后详情页无左侧「搜索网点」与网点列表，右侧作业区占满内容宽度；点「← 返回网点」后 6 个网点卡片恢复。运行中的 8082 直接读取 `build/resources/main` 下的新静态资源，无需重启。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-135',1,'背景','背景','网点封单后，本站产生的交接单只能在全局「交接单」页重新按网点筛选查看，上下文丢失；详情页顶部五步流程条与统计卡信息重复；交接单列表与详情渲染在交接单页内联，新增入口需要复制一份。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-135',2,'决策','决策','网点详情增加「网点暂存 / 交接单」两个页签；交接单页签复用 `GET /logistics/workbench/handovers?siteCode=` 与详情、作废接口，封单成功后自动切换；已封单徽标可跳转过滤。抽取 `assets/handover-view.js` 统一列表行、详情弹层与作废流程，交接单页与网点作业页共用；`WBCrud` 增加 `prompt` 输入框，作废必须填写 1–100 字原因。删除详情页五步流程条及其 CSS。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-135',3,'原因','原因','站点维度是网点作业的主要上下文，交接单必须原地可见；公共组件避免两处表格字段与状态映射漂移；作废原因是审计要求。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-135',4,'影响','影响','`operation.html`、`handovers.html`、`handover-view.js`、`crud.js`、`workbench.css`、操作手册 §5.7；接口契约不变。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-135',5,'验证','验证','浏览器进入 `XM-ZZ` 详情，五步流程条已消失；「交接单」页签显示 `HO261207000002`（0/31、待发），详情弹窗展示 31 条冻结清单，作废按钮弹出原因输入框并可取消；全局「交接单」页表格、详情、作废弹窗同样正常，控制台无 JS 错误。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-136',1,'背景','背景','网点暂存按线路分组卡展示，卡头、司机车辆下拉与「已全部封单」徽标占用空间；封单后还需要人工逐线路确认资源，且操作条另占一行，与「只关心有哪些货要封」的实际任务不符。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-136',2,'决策','决策','删除操作条与线路分组卡，网点暂存改为一张未封单货物表（运单号、寄件人、收件地、物品、下一跳、入站时间）；页面右上角只保留「封单」按钮。点击后前端按下一跳线路分组，每条线路自动取第一个可用司机/车辆（起点网点、未被活跃交接单占用、跨线路去重），确认框列出线路与资源后一次提交，每条线路生成一张交接单；成功后自动切到「交接单」页签。已封单货物不再显示在暂存表。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-136',3,'原因','原因','网点的核心动作是“把待发货物按线路封单”，线路分组头与逐线下拉把一次批量动作拆成多次人工选择；自动分配与统一确认更贴近批量封单，也减少演示操作步骤。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-136',4,'影响','影响','`operation.html`、`workbench.css`、操作手册 §5.7；接口契约不变。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-136',5,'验证','验证','浏览器在 `HZ-XH` 用两张测试运单验证：暂存为平铺两行、无分组卡与操作条；「封单（2）」确认框显示 `ZL-HZ-XH-ZZ`、2 票、司机五号/浙A56789；提交后生成 `HO261207000003`（0/2 待发）并自动切到「交接单」；暂存清空、封单置灰。测试运单、支付单、轨迹与交接单已删除；两张揽收照片保留待点名。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-137',1,'背景','背景','网点卡右上角「推荐」取第一个 `storedCount>0` 的网点，而 `storedCount` 包含已封单票；`XM-ZZ` 31 票全部封单后仍显示「待交接 31」并被标推荐，点进去暂存为空，推荐与实际可操作货物不一致。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-137',2,'决策','决策','删除「推荐」徽标及计算逻辑；概览接口新增 `pendingCount`/`sealedCount` 与 `pendingHandoverWaybills`/`sealedHandoverWaybills`，按是否存在 `status in (0,1)` 的 `handover_item` 拆分；`storedCount` 保留为两者之和。网点卡显示「待交接（未封单）」「已封单」「待派送」「在途」，概要 KPI 的待交接票改用 `pendingHandoverWaybills`。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-137',3,'原因','原因','推荐必须指向“现在有货可封单”的网点；已封单只是等待司机装车，不应计入待交接，也不应触发推荐。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-137',4,'影响','影响','`WorkbenchSiteSummaryRow`、`WorkbenchDashboardRespVO`、`WorkbenchQueryMapper`、`WorkbenchDashboardService`、`operation.html`、`workbench.css`；契约 §19.6 增字段。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-137',5,'验证','验证','临时实例 8092 验证：概览 `pendingHandoverWaybills=0`、`sealedHandoverWaybills=61`；`XM-ZZ pendingCount=0`、`sealedCount=31`；浏览器确认 6 个网点均无「推荐」，XM-ZZ 卡显示「待交接 0 / 已封单 31」，KPI 待交接票为 0。8092 已关闭并释放端口；运行中的 8082 仍是旧后端，需重启后生效。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-138',1,'背景','背景','自动分配司机时前端按 `currentSiteId` 过滤候选，后端按 `siteId` 归属网点校验；`XM-ZZ` 自动选中归属 `XM-HL`、当前位置 `XM-ZZ` 的司机七号，提交返回「司机归属网点不在可用网点」，封单失败。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-138',2,'决策','决策','`pickResource` 增加筛选字段参数，司机用 `siteId`、车辆用 `currentSiteId`；司机或车辆缺失时提示到具体线路，不再等后端报错。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-138',3,'原因','原因','司机可装车的交接单必须从归属网点出发（`HandoverService.load` 同样校验归属网点），前端筛选必须和后端一致；车辆仍按当前位置调度。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-138',4,'影响','影响','`operation.html`；接口不变。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-138',5,'验证','验证','浏览器在 8082 进入 `XM-ZZ`，点「封单（30）」，确认框显示「李明 / 闽D23456」，取消未提交。接口不变。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-139',1,'背景','背景','司机到达目的网点后 `current_site_id` 变为目的网点，但司机候选按归属网点、装车也按归属网点，导致司机无法在目的网点接单，也无法在原网点被选中；每次演示都要去系统工具执行一次复位。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-139',2,'决策','决策','到达编排在自动入站之后，定向把本单司机、车辆 `current_site_id` 复位为各自归属网点；仍被其他 `status in (0,1)` 交接单占用时跳过；失败只记日志，不影响到达。开关 `logistics.handover.auto-reset-resources-on-arrive`（`AUTO_RESET_RESOURCES_ON_ARRIVE`）默认开启，系统工具复位保留为兜底。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-139',3,'原因','原因','当前司机调度模型以归属网点为准，演示链路需要司机到站后马上能回原网点接下一单；定向复位不会影响其他空闲资源。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-139',4,'影响','影响','`HandoverProperties`、`HandoverArrivalService`、`StaffMapper`、`VehicleMapper`、`application.yml`；契约 §12.3、操作手册 §5.8/§5.10。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-139',5,'验证','验证','临时 8092 用 2 张测试运单跑「封单 → 一键装车 → 发车 → 到达」：交接单 `status=2`；司机与车辆 `current_site_id` 均自动回到 `HZ-XH` 归属网点；运单 `status=10`、位置 `HZ-ZZ`。测试数据已删除；两张揽收照片保留待点名。运行中的 8082 需重启后加载自动复位。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-140',1,'背景','背景','交接单表格只显示司机姓名文本，管理员想知道司机工号、手机号、归属网点或当前位置时，需要另开员工管理页搜索。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-140',2,'决策','决策','交接单列表与详情接口补充司机字段（`driverStaffId`、`driverStaffNo`、`driverPhone`、归属/当前网点）；公共组件 `handover-view.js` 把司机姓名渲染为按钮，点击用现有详情接口打开只读信息弹层，展示姓名、工号、手机号、归属网点、当前位置、岗位、交接单号与状态。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-140',3,'原因','原因','复用已有详情接口与弹层样式，不新增接口；字段只读展示，避免在工作台误改员工资料。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-140',4,'影响','影响','`WorkbenchQueryMapper`、`WorkbenchHandoverRow`、`WorkbenchHandoverItemVO`、`WorkbenchHandoverDetailRespVO`、`WorkbenchHandoverService`、`handover-view.js`、契约 §19.7、操作手册 §5.7。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-140',5,'验证','验证','临时 8092 浏览器在 `XM-ZZ` 交接单页签点击「李明」，弹层显示姓名、工号 `KD-00000006`、手机号 `13803304779`、归属网点 `XM-ZZ`、当前位置 `XM-ZZ`、岗位司机、交接单 `HO261207000006` 与状态；关闭正常。8092 已关闭并释放端口；8082 需重启后加载新字段。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-141',1,'背景','背景','到站包裹分散在各网点暂存区，快递员只能按单票逐个开始派送，无法批量领取、无法按区县分片，也无法在任务维度统计签收/失败进度。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-141',2,'决策','决策','新增 `delivery_task` / `delivery_task_item`。工作台按本站候选（`status IN (10,4)`、正常、收件 adcode 覆盖本站、无占用任务、无待生效取消）自动规划：按 `receiver_district` 分组并按票数降序，分配给当前已分配票数最少的在职快递员；同快递员合并区县、按 100 票拆任务，清单按区县+收件地址排序。任务 `0待派送 1派送中 2已完成 3已作废`；开始派送逐票 `10→4` 并写轨迹 4，结束要求全部票已处理。签收/失败复用现有接口并加任务守卫，清单行 `result` 为 `1已签收/2投递失败`。`(waybill_id, active)` 唯一键防一票多任务；待派送任务占用期间禁止取消、异常与丢件。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-141',3,'原因','原因','任务维度比单票维度更符合网点派件现场；自动均衡避免人工挑单，区县分组减少路线折返；复用状态机与签收接口，不新增运单状态。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-141',4,'影响','影响','`V7__delivery_task_and_receiver_code.sql`、`DeliveryTaskMapper`、`DeliveryTaskService`、`DeliveryTaskStaffService`、`DeliveryTaskGuard`、`DeliveryTaskNoGenerator`、工作台与员工端控制器、`WaybillLifecycleService`、`WaybillCancelService`、`WaybillExceptionService`、`WaybillLostService`；契约 §1/§2/§11/§12.5/§19.10、操作手册 §4。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-141',5,'验证','验证','`:server8082-logistics:compileJava` 通过；未启动服务，端到端待联调。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-142',1,'背景','背景','仅凭快递员操作即可签收，缺少收件人侧凭证，演示中无法体现“本人签收”的核验；发货码只用于揽收，不能复用。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-142',2,'决策','决策','寄付（`pay_method=1`）支付成功时生成 6 位 `receiver_code`，唯一、不复用发货码、不随重派变化；到付不生成。运单详情按角色返回：寄件人始终可见，收件人仅 `status IN (10,4)` 可见，员工侧与列表恒为 `null`。签收请求新增 `receiverCode`，寄付单必须匹配，错误 422 `RECEIVER_CODE_INVALID`；连续 5 次错误锁 30 分钟，429 `RECEIVER_CODE_LOCKED`，成功清零。错误计数用独立事务提交，避免签收回滚撤销。任务开始提交后向寄付票收件人发送 8084 短信模板 `RECEIVER_CODE`，失败只记日志。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-142',3,'原因','原因','收件码只发给收件人手机号，快递员无法自证；不复用发货码避免揽收凭证泄露后被用于签收；锁定机制限制暴力尝试。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-142',4,'影响','影响','`V7__delivery_task_and_receiver_code.sql`（`waybill.receiver_code` 等三列）、`WaybillMapper`、`WaybillService`、`WaybillDetailRespVO`、`WaybillDeliverReqVO`、`WaybillLifecycleService`、`ReceiverCodeGuard`、`LogisticsSmsClient`、8084 `SmsTemplate`；契约 §7/§11/§12.5/§15、操作手册 §4。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-142',5,'验证','验证','`:server8082-logistics:compileJava` 与 `:server8084-sms:compileJava` 通过；未启动服务，短信与签收核验待端到端联调。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-143',1,'背景','背景','网点卡的“待交接”只统计正向运单（`biz_status=0`），详情页汇总条把返途运单（`biz_status=2`）也算入，同一网点出现 30/31 两个数字。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-143',2,'决策','决策','暂存、待交接、已封单三类统计统一为：正向 `status=10`、`biz_status=0`、`exception_status=0` 且收件 adcode 未被当前网点覆盖；返途 `status=10`、`biz_status=2` 且寄件 adcode 未被当前网点覆盖。已到寄件网点的返途票仍只计入“待退回签收”，不进入交接。待交接与已封单再按是否存在 `status in (0,1)` 的交接单明细拆分。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-143',3,'原因','原因','返途票同样需要交接到下一站，网点卡与详情页必须同口径；否则调度员无法判断真实待交接量。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-143',4,'影响','影响','`WorkbenchQueryMapper` 的 `countStored`、`countPendingHandoverWaybills`、`countSealedHandoverWaybills` 与 `listSiteSummaries`；契约 §19.6 指标口径。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-143',5,'验证','验证','`:server8082-logistics:compileJava` 通过；重启 8082 后网点卡、概览 KPI、详情汇总条显示同一数字。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-144',1,'背景','背景','退回票到达寄件网点后，App 有一套独立的“待退回签收”模式与列表，工作台又有一套“待派送”任务规划；两套入口都要快递员操作，退回票无法进入派送任务的统一签收/失败/统计链路。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-144',2,'决策','决策','退回票（`status=10`、`biz_status=2`、寄件 adcode 由本站覆盖）纳入派送任务候选，与正向票一起按目标区县规划。清单项新增 `itemType`（`1` 正向 / `2` 退回），退回票的 `receiverName/receiverPhone/receiverAddress` 返回寄件人（目标人），`requiresReceiverCode` 恒为 `false`；`DeliveryPlanRespVO.Waybill` 增加 `itemType`，`receiverDistrict` 对退回票填寄件区县。任务开始只迁移正向 `10→4`，退回票保持 `status=10`；`return/sign` 复用派送任务守卫并回写清单 `result=1`，`deliver/fail` 按 `biz_status` 分支校验。暂存运单响应删除 `returnSignWaybills`，`deliveryWaybills` 同时包含正向与退回，`Waybill` 增加 `bizStatus`；概览与网点卡的 `deliveryCount` 包含退回，`returnSignCount` 保留字段但前端不再展示。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-144',3,'原因','原因','统一快递员待办入口与统计口径，避免退回票被两套列表重复或遗漏。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-144',4,'影响','影响','`DeliveryTaskMapper`、`DeliveryTaskItemDetailRow`、`DeliveryTaskVO`、`DeliveryPlanRespVO`、`DeliveryTaskService`、`DeliveryTaskStaffService`、`WaybillLifecycleService`、`WorkbenchQueryMapper`、`SiteStoredWaybillsRespVO`、`SiteWorkbenchService`；契约 §12.4/§12.5/§14.2/§14.3/§14.5/§19.1/§19.6/§19.10、操作手册 §5.16。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-144',5,'验证','验证','`:server8082-logistics:compileJava` 通过；未启动服务，退回票全链路待端到端联调。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-145',1,'背景','背景','工作台能看到员工、车辆、运单，但看不到 auth 里注册了多少账号，管理员无法快速确认系统账号规模。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-145',2,'决策','决策','在「基础数据」组、员工管理上方新增「账号管理」页（`/workbench/accounts`）。页面只读：显示账号总数 + 按注册时间倒序的分页列表（手机号、姓名、状态、注册时间）。数据链路为 logistics `GET /logistics/workbench/accounts` → auth `GET /auth/internal/accounts`，不在 logistics 复制账号表。不做冻结/解冻、注销、角色编辑、重置密码、员工绑定和审计写入。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-145',3,'原因','原因','当前需求只是“看见系统里有多少账号”，只读查询改动最小；账号状态与姓名以 auth 为唯一权威，代理查询避免跨库直连与同步表。冻结/注销仍按 G-06 搁置，不因本页重启。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-145',4,'影响','影响','`auth-api` 新增 `AccountAdminItemDTO`、`AccountAdminPageRespDTO`；auth 的 `AccountMapper`、`AccountAdminService`、`InternalAccountController`；logistics 的 `AuthClient`、`WorkbenchAccountController`、`WorkbenchAccountService`、`WorkbenchAccountVO`、`WorkbenchPageController`；`workbench/accounts.html`、`shell.js` 与各页 `shell.js` 版本号；契约 auth §2/§2.5、logistics §2/§19.9/§19.11、操作手册 §5.7。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-145',5,'验证','验证','`:auth-api:compileJava`、`:server8081-auth:compileJava`、`:server8082-logistics:compileJava` 离线编译通过；未启动服务，页面与 auth 联调待端到端验证。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-146',1,'背景','背景','员工昵称被批量写成网点名，App 账号切换列表主行显示「网点 + 身份」，无法一眼辨认账号是谁。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-146',2,'决策','决策','员工昵称恢复为员工姓名；账号列表主行只显示昵称，副行显示「手机号 · 网点 · 身份」。`AccountStore` 缓存 `siteName`，账号中心与已登录账号页按需拉 `staff/me` 补齐；不再把岗位拼进昵称。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-146',3,'原因','原因','切号首先要认人，网点与职位是上下文信息；昵称存网点名会让主行重复网点信息。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-146',4,'影响','影响','`.ai/脚本/批量设置员工昵称.ps1`、`AccountStore`、`StaffRoleSync`、`AccountNicknameLoader`、`AccountFormat`、`AccountAdapter`、`item_account_switch.xml`、`AccountCenterActivity`、`SavedAccountsActivity`；`演示账号.md` §4.1。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-146',5,'验证','验证','昵称脚本执行后 28 名员工 `nickname` 等于员工姓名；App 账号列表主行网名、副行手机号·网点·身份。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-147',1,'背景','背景','底部「订单」混放寄件与收件，收件方没有独立查询入口；V7 前的历史寄付单 `receiver_code` 为空，收件方看不到收件码，签收也不校验。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-147',2,'决策','决策','`GET /logistics/waybill` 增加 `scope=all/sent/received`；底部「订单」固定 `sent`；「我的」新增「我收的」入口，复用订单页的 tabs/搜索/分页，`scope=received` 且不显示待支付；历史活跃寄付单用脚本补发唯一 6 位收件码。收件码仍只在详情对收件人于 `status 10/4` 展示，并增加「请当面出示给快递员」提示。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-147',3,'原因','原因','寄件与收件是两条对称的查询路径，分开后语义清晰；历史单补码后才能让收件码核验对存量演示数据生效。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-147',4,'影响','影响','`WaybillController`、`WaybillService`、`WaybillMapper`、`OrdersFragment`、`LogisticsApi`/`HttpLogisticsApi`、`ReceivedOrdersActivity`、`fragment_profile.xml`、`ProfileFragment`、`WaybillDetailActivity`、`activity_waybill_detail.xml`、`strings.xml`、`.ai/脚本/补发历史收件码.ps1`；契约 §7、操作手册 §4。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-147',5,'验证','验证','补发 30 条，剩余 0；收件账号 18358167372 可在「我收的」查看 77 条收件；`status 4/10` 详情显示收件码与提示；logistics 与 App 编译通过。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-148',1,'背景','背景','派送中任务底部是「结束任务」，演示时必须逐票签收/失败后才能结束，30 票的清单操作成本过高。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-148',2,'决策','决策','App 派送中任务的底部按钮由「结束任务」改为「一键派送」；新增员工接口 `POST /logistics/staff/delivery-tasks/{id}/batch-deliver`，逐票复用现有 `deliver`（携带运单真实收件码）或 `return/sign`，单票独立事务，全部处理完后自动执行 `finish`。开关 `logistics.delivery.batch-all` 默认开启，生产可置 `false` 关闭；后端 `/finish` 保留。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-148',3,'原因','原因','演示需要快速把一张任务走完；复用现有签收/退回流程，保留轨迹、短信与任务清单回写，不新增绕过业务的状态变更。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-148',4,'影响','影响','`DeliveryTaskStaffService`、`StaffDeliveryTaskController`、`BatchDeliveryRespVO`、`DeliveryProperties`、`application.yml`、`StaffDeliveryTaskActivity`、`DeliveryTaskApi`/`HttpDeliveryTaskApi`/`LogisticsApi`/`HttpLogisticsApi`、`BatchDeliveryResult`、`strings.xml`；契约 §2/§12、操作手册 §5.11。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-148',5,'验证','验证','logistics 与 App 编译通过；待实机点击「一键派送」验证任务完成与失败明细。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-149',1,'背景','背景','一键派送把清单中的异常票当成签收失败，Toast 显示「失败 1」，但任务卡因 `countUnprocessed` 视异常为已处理而显示「失败 0」，口径不一致；工作台任务详情只看得到快递员姓名，查手机号要另开员工页。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-149',2,'决策','决策','`batchDeliver` 在签收前检查 `waybill.exception_status`，非 0 计入 `skipped` 并跳过，不再计 `failed`；响应增加 `skipped`，App Toast 显示「签收 X 票，跳过异常 Y 票，失败 Z 票」。工作台派送任务详情弹层在「快递员」后增加「手机号」，取已有 `courierPhone` 字段。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-149',3,'原因','原因','异常票本来就不可签收，任务结束口径已把它视为已处理；把它展示为失败会误导演示。手机号已在 `DeliveryTaskVO` 中返回，只缺前端展示。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-149',4,'影响','影响','`BatchDeliveryRespVO`、`DeliveryTaskStaffService`、`BatchDeliveryResult`、`HttpLogisticsApi`、`StaffDeliveryTaskActivity`、`strings.xml`、`delivery-task-view.js`、`operation.html` 版本号；契约 §12、操作手册 §5.11。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-149',5,'验证','验证','logistics 与 App 编译通过；待实机验证含异常票任务 Toast 显示「跳过异常 1、失败 0」，工作台详情显示快递员手机号。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-150',1,'背景','背景','演示时需要快速核对寄件码、收件码，但管理端运单列表不返回这两个字段，只能从数据库或 App 详情查。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-150',2,'决策','决策','`GET /logistics/workbench/waybills` 每行增加 `pickupCode`、`receiverCode`，管理端列表增加「寄件码」「收件码」两列；字段只对管理员会话开放，不进入 App 或公开接口。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-150',3,'原因','原因','管理端是唯一的全局监管视角，演示时按运单号直接看到两码最方便；仍沿用现有管理员 Bearer + 手机号白名单鉴权。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-150',4,'影响','影响','`WorkbenchWaybillRow`、`WorkbenchWaybillItemVO`、`WorkbenchWaybillQueryMapper`、`WaybillAdminService`、`waybills.html`；契约 §19.9。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-150',5,'验证','验证','logistics 编译通过；待启动 8082 后打开 `/workbench/waybills`，确认两列有值、无码历史单显示「—」。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-151',1,'背景','背景','D-150 把两码直接铺在运单监管列表，列数过多、信息密度低；演示时只需要点开某张运单核对两码。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-151',2,'决策','决策','撤销列表的「寄件码」「收件码」两列，列表接口不再返回这两个字段；改为在运单详情 `GET /logistics/workbench/waybills/{waybillId}` 返回 `pickupCode`、`receiverCode`，详情弹层「基础信息」顶部展示。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-151',3,'原因','原因','两码属于单票敏感/辅助信息，放在详情更合适，列表保持原来的 12 列宽度；仍只对管理员会话开放。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-151',4,'影响','影响','`WorkbenchWaybillRow`、`WorkbenchWaybillItemVO`、`WorkbenchWaybillQueryMapper`、`WaybillAdminService.list` 回退；`WorkbenchWaybillDetailRespVO`、`WaybillAdminService.detail`、`waybills.html` 详情弹层新增；契约 §19.9 改为详情返回。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-151',5,'验证','验证','logistics 编译通过；待启动 8082 后打开运单详情，确认寄件码、收件码有值，无码历史单显示「—」。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-152',1,'背景','背景','最后一票签收时 `markSigned` 会调用 `completeIfAllSigned` 自动完成任务并释放清单；`batchDeliver` 随后再调用 `finish`，因任务已是 `2已完成` 抛出「仅派送中任务可结束」，被计入 `failures`，导致每次一键派送都显示「失败 1」，但任务卡没有任何失败票。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-152',2,'决策','决策','循环结束后先重新加载任务状态；已是 `2已完成` 则直接 `completed=true` 并跳过 `finish`；仍是 `1派送中` 且无未处理票时才调用 `finish`；`finish` 抛错后再查一次状态，已完成视为成功，只有仍未完成才记真实失败。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-152',3,'影响','影响','`DeliveryTaskStaffService`；接口响应字段与 App 不变。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-152',4,'验证','验证','logistics 编译通过；待重启 8082 后，全签收任务 Toast 显示失败 0，含异常票任务显示跳过异常，真实失败才显示失败。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-153',1,'背景','背景','答辩 PPT 需要真实 App 与 PC 工作台截图，截图账号、素材来源与生成方式需要固定，避免后续重复采集或污染演示数据。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-153',2,'决策','决策','- 16 页 16:9，固定结构：封面 / 目录 / 背景 / 需求角色 / 架构 / 数据与状态机 / 关键技术两页 / 用户端三页 / 员工端 / 运营端 / 测试 / 亮点与不足 / 总结致谢。
- App 截图用真机 `1260×2800`，通过 `adb shell screencap` 采集；PC 工作台截图 `1600×900`；统一存 `答辩演示/截图/`，文件名带尺寸后缀。
- 演示账号用 `13606666666`（昵称「志飞」，实名屈志飞，管理员白名单）；库中不存在 `13606096938`，不新建账号，该号码只作为地址簿联系人出现。
- PPT 在 `%TEMP%/fish-defense-ppt` 用 pptxgenjs 生成，python-pptx + defusedxml 做布局校验；生成脚本与 node_modules 不进入仓库，最终文件放仓库根。
- 为让 App「待派送」页可用，已用缓存依赖离线重建 logistics bootJar；截图完成后关闭 8081–8084 临时服务。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-153',3,'原因','原因','真实截图可核验，比示意图更有说服力；不额外新建账号避免污染现有演示数据；工具链放在临时目录，保持仓库干净。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-153',4,'影响','影响','新增 `答辩演示-飞鱼速递.pptx` 与 `答辩演示/截图/*`；操作手册新增 §17 截图与生成步骤；无代码、接口或迁移改动。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-153',5,'验证','验证','`validate_layout.py` 返回 `Issues: 0`；PowerPoint 导出 16 页 PNG 目检无溢出、无空白页；PPT 可正常打开并含演讲备注。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-154',1,'背景','背景','App 派送流程反复出现“错收件码卡住/超时”“有失败票的任务结束不了”“一键派送时好时坏”“异常票状态前后不一致”。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-154',2,'决策','决策','- 收件码校验移到运单 `FOR UPDATE` 之前：先无锁读快照校验，错码由 `REQUIRES_NEW` 独立事务立即计数并返回剩余次数；加锁后再复核一次，避免校验到加锁之间码被改写。运单已登记异常时拒绝签收。
- 任务完成条件从“全部签收”改为“全部清单项都有结果”：`markSigned` / `markFailed` / `markSkipped` 都触发完成检查；完成前把仍未处理的异常票标记 `result=3异常跳过`。
- 开始派送遇到异常/待生效取消票不再整单拒绝，直接标记 `result=3` 后继续；一键派送同样标记并计入 `skipped`。
- 短信改为 `smsTaskExecutor` 线程池异步发送，开始/一键派送不再等待逐票短信；App 开始/一键派送读超时 60 秒，签收 30 秒。
- App 签收/失败/退回/开始/一键派送成功后统一从服务端刷新任务；所有票已处理但任务未完成时直接调用 `finish`。收件码输入去空格、全角转半角。
- 工作台新增「系统工具 → 重置收件码锁定」，按运单号清空错误次数与 30 分钟锁定，写审计 `TOOL_RECEIVER_CODE_RESET`。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-154',3,'原因','原因','错码计数事务与外层运单行锁争同一行会造成锁等待；失败票/异常票没有结果导致任务无法完成；同步短信把旁路通知放进了主请求链路，放大超时。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-154',4,'影响','影响','`WaybillLifecycleService`、`ReceiverCodeGuard`、`DeliveryTaskGuard`、`DeliveryTaskStaffService`、`DeliveryTaskService`、`DeliveryTaskMapper`、`LogisticsSmsClient`、`LogisticsBeanConfig`、`WorkbenchToolsController`、`tools.html`；App `StaffDeliveryTaskActivity`、`DeliveryTaskItem`、`DeliveryTaskItemAdapter`、`HttpLogisticsApi`、`strings.xml`；契约 §11/§12.5/§22.2、操作手册 §18.2。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-154',5,'验证','验证','`:server8082-logistics:compileJava`、`:app:compileDebugJavaWithJavac --offline` 通过；需重启 8082、重装 App 后按「错码 1 次 / 错 5 次 / 失败票收尾 / 异常票一键派送」四条路径复测。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-155',1,'背景','背景','需在 2026-12-20 前交毕业论文初稿（≥1 万字、5 章、含图表与参考文献），而 Word COM 在本机的保存动作全部挂起。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-155',2,'决策','决策','- 正文按指导老师模板定为 5 章（绪论 / 相关技术 / 需求分析与设计 / 系统实现 / 系统测试），开题报告承诺的「需求分析」「系统设计」合并为第 3 章两组节，结构不违约。
- 先落 `.ai/草稿/论文/00-共享契约.md`（术语、角色、章节配额、图表编号、占位语法、写作禁令），再按章并行产出，主控合并后统一校验编号与引文。
- 图 3.1—3.5 手写 SVG 矢量图；图 4.1—4.12 复用 `答辩演示/截图`；表 3.1—3.3、4.1、5.1—5.5 由各章写手产出可编辑 Markdown 表格。
- docx 生成：Word COM 的 `SaveAs2` 在本机对任意文档（含最小空文档）均无响应，非沙箱与内容问题；改用 Word 兼容 HTML 输出 `.doc`，由用户在 Word 中另存为 docx。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-155',3,'原因','原因','并行写手最容易在术语与编号上漂移，契约是其唯一公共口径；Word 保存故障在本次会话内无法修复，继续重试只会耗尽时间。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-155',4,'影响','影响','新增 `.ai/草稿/论文/`（共享契约、ch00—ch99 共 7 个分章文件、figs 下 5 张 SVG、论文初稿.md）、`.ai/脚本/生成论文.ps1`、`.ai/脚本/生成论文HTML.ps1`、根目录 `202341054027-屈志飞-毕业论文.doc`；未改动业务代码、接口与迁移。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-155',5,'验证','验证','正文汉字 17819；图占位 17 个（SVG 5 + 截图 12）与正文引用一一对应；表 9 张；参考文献 [1]—[18] 在正文全覆盖；「我们/笔者/第一章」命中 0；生成文档 h1 10 / h2 18 / h3 43 / img 17 / table 9 / 缺图 0。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-156',1,'背景','背景','需在 2026-12-17 17:00 前提交《云计算平台运维与管理【中软】》课程设计；本机 VBS/Hyper-V 强制运行导致 VMware 无法启动嵌套虚拟化虚拟机，三节点 OpenStack 无法落地，用户要求撤销系统改动、不再调整 BIOS/VBS。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-156',2,'决策','决策','放弃在本机真实部署 OpenStack，改为「零改动产出」：基于 openEuler 22.03-LTS-SP4 + OpenStack Train（课件项目 6~16）的三节点逻辑设计，交付课程设计报告 docx、资源规划表 xlsx 与运维资料包（Ansible/脚本/监控/备份/手册/演练记录）；配图统一渲染为终端/控制台风格示意图并在图注标注“示意渲染”；全部产出放 `C:\Users\Lenovo\Desktop\云计算平台运维与管理\产出\`。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-156',3,'原因','原因','单台宿主机内存 15.8 GB 且 VBS 无法关闭，真实部署不可行；截止时间临近，优先保证完整可提交的成果与可复现资料。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-156',4,'影响','影响','新增桌面 `产出\` 下报告 docx、01-资源规划表.xlsx、02/03/04/05/06 资料目录；未改动 fish 业务代码、接口、迁移与依赖；主机虚拟化相关注册表、BCD、Windows 功能已由用户重启前恢复原状。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-156',5,'验证','验证','报告 Word 打开并导出 PDF 32 页、15 张表、8 张图、总结 955 字；xlsx 11 个工作表 XML 解析通过；shell 脚本通过 bash -n，Grafana 面板 JSON 合法。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-157',1,'背景','背景','答辩演示需要连续 30 单，使用脚本或 App 手工下单并逐单模拟支付效率低；浏览器直接调用 8083 还会跨域。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-157',2,'决策','决策','工作台「系统工具」新增「批量下单并模拟支付」卡片与 `POST /logistics/workbench/tools/batch-orders`。以当前管理员账号、参考 `FF261207000001` 的地址与物品快照连续创建 1–30 单，每单创建后查询待支付的模拟渠道单并调用 `mock-pay`；单笔失败不中断，返回成功明细与失败阶段，并写一条 `TOOL_BATCH_ORDER` 审计。复用 `WaybillService.create` 与 `PaymentClient`，不新增 payment-api DTO。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-157',3,'原因','原因','后端执行避免跨域与账号令牌传递；复用现有下单与支付链路，金额、支付单和支付回写与正常下单保持一致。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-157',4,'影响','影响','`WorkbenchToolsController`、`DemoBatchOrderService`、`BatchOrderRespVO`、`PaymentClient`、`tools.html`；契约 §22.2、操作手册 §5.7。原独立 PowerShell 脚本方案取消。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-157',5,'验证','验证','物流服务编译通过。端到端：启动 8081/8082/8083，管理员 13606666666 登录工作台，先后调用 `batch-orders` 2 单与 28 单，均 `successCount` 等于请求数；新单 `FF261207000005`–`FF261207000034` 共 30 单在库中 `status=1`、`pay_status=1`，支付库对应 30 条 `status=2`；审计新增 2 条 `TOOL_BATCH_ORDER`；`/workbench/tools` 返回 200 且包含批量下单卡片。测试后 8081/8082/8083 已关闭并释放端口。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-158',1,'背景','背景','同一寄件地址会出现多张待揽收单，列表卡片与核验弹窗都不显示运单号，现场无法区分；答辩演示逐单输入发货码、拍摄身份证太慢。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-158',2,'决策','决策','待揽收卡片与「核验揽收」弹窗增加运单号。在「待揽收」标签上 2 秒内连续点 5 次触发隐藏入口，二次确认后调用 `POST /logistics/staff/waybills/pickup/all`，一次揽收本网点全部待揽收（上限 200）；逐票独立事务，提交后按开关自动到达入站。该入口跳过发货码、身份证照片与 `waybill_pickup_evidence`，由 `logistics.pickup.batch-all`（`PICKUP_BATCH_ALL_ENABLED`，默认 `true`）控制。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-158',3,'原因','原因','隐藏手势加二次确认避免误触；后端批量执行保证逐票状态机、轨迹与自动入站与正常核验一致；运单号是现场分辨同址多单的最小信息。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-158',4,'影响','影响','`BatchPickupService`、`BatchPickupRespVO`、`StaffController`、`PickupArrivalService`、`PickupProperties`、`application.yml`、`StaffPickupFragment`、`StaffPickupAdapter`、`item_staff_pickup.xml`、`dialog_pickup_verify.xml`、`BatchPickupResult`、`HttpLogisticsApi`、`LogisticsApi`、`strings.xml`；契约 §2/§14.2.1、操作手册 §5.3。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-158',5,'验证','验证','物流服务与 App 编译通过；待补端到端与真机验证结果。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-159',1,'背景','背景','概览 12 个 KPI 是全网汇总，与下方网点作业表部分重复；快捷入口与左侧导航重复；管理员想快速查看单网点数据时要跳到网点作业页。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-159',2,'决策','决策','删除「快捷入口」；保留 12 个 KPI，概览接口增加可选 `siteCode`，顶部网点下拉默认全网，选中后 KPI、网点作业表、最近交接单同步过滤。单网点口径：入站按轨迹网点，发车/交接按交出网点，运单类按当前网点，理赔与保障按关联运单当前网点；暂存口径改为排除本站待派送，使全网 KPI 等于各网点行之和。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-159',3,'原因','原因','概览同时承担全网态势与单网点速查；复用现有 dashboard 接口与网点汇总，避免新增页面和平行数据源。工作台仍仅管理员可访问，本次是查看筛选，不是网点账号隔离。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-159',4,'影响','影响','`WorkbenchDashboardController`、`WorkbenchDashboardService`、`WorkbenchQueryMapper`、`workbench/index.html`、`workbench.css`；契约 §19.6 与操作手册 §5.7 同步；未改动「系统工具」页面、控制器与脚本。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-159',5,'验证','验证','物流服务编译通过；`GET /dashboard` 全网返回 2 张暂存、6 个网点，`?siteCode=HZ-XH` 返回 1 张暂存，未知网点返回 404；浏览器登录工作台确认「快捷入口」消失、网点下拉 7 项，选择 HZ-XH 后网点表仅一行且提示「当前网点」。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-160',1,'背景','背景','无运输保障的运单丢失后，原实现直接拒绝理赔，用户没有任何补偿路径；登记丢件也没有任何通知。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-160',2,'决策','决策','无保障 + 丢失允许发起理赔，赔付上限 = `min(运费 × 3, 500 元)`；仅限「丢失」，破损/短少仍需运输保障。有保障维持保额逻辑。`claim.waybill_insurance_id` 改为可空，`coverage_amount` 存赔付上限快照；`ClaimVO` 增加 `coverageSource`（1 运输保障 / 2 基础承运责任）。管理端代录改为按运单号预检，复用同一套资格判断。登记丢件事务提交后给寄件人发送 `LOST_NOTICE` 短信。App 理赔入口、申请页、我的理赔列表和新增详情页同步完善：无保障丢失可申请，申请页只显示「丢失」；列表可进详情，支持撤销与重新申请。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-160',3,'原因','原因','现实承运人通常有基础限额责任，不能因为未购买增值保障就完全免责；复用现有理赔、审核与赔付链路，避免新增一套补偿流程。短信只发寄件人，因为寄件人是理赔申请人。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-160',4,'影响','影响','`V25__claim_base_liability.sql`、`ClaimService`、`ClaimVO`、`ClaimPrecheckRespVO`、`WorkbenchClaimController`、`ClaimMapper`、`WaybillDetailRespVO`、`WaybillService`、`WaybillLostService`、`LogisticsSmsClient`、`SmsTemplate`、App 理赔页面与模型、`workbench/claims.html`；契约 logistics §2/§3.3、sms §4、操作手册 §13。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-160',5,'验证','验证','后台 `:server8082-logistics:compileJava`、`:server8084-sms:compileJava` 离线编译通过；App `:app:compileDebugJavaWithJavac` 离线编译通过。未启动服务，端到端与短信下发待联调。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-161',1,'背景','背景','初版基础责任上限为运费×3、单票最高500元，比顺丰公开的未保价口径（7倍运费、最高1000元）保守；App 申请页只写“上限以审核为准”，用户不知道本单最多能赔多少。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-161',2,'决策','决策','基础责任上限改为 `min(运费 × 7, 1000 元)`。运单详情增加 `claimable`、`claimCoverageSource`、`claimCoverageLimit`，由后端用与理赔创建相同的资格判断统一计算并下发；App 申请页显示运单号、规则和本单上限，损失金额输入框带上限提示，提交前弹确认框；照片提示建议上传订单/付款/发票等价值证明。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-161',3,'原因','原因','对齐顺丰未保价的基础承运责任口径，并让用户在申请前知道赔付上限，减少提交后“填了很多却只赔几十元”的心理落差。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-161',4,'影响','影响','`ClaimService`、`ClaimCoverageInfo`、`WaybillDetailRespVO`、`WaybillService`、App `Waybill`/`ClaimApplyActivity`/`ClaimDetailActivity`；契约运单详情字段与 §3.3、操作手册 §13。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-161',5,'验证','验证','`:server8082-logistics:compileJava`、`:app:compileDebugJavaWithJavac` 通过；未启动服务，端到端待联调。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-162',1,'背景','背景','App 理赔申请页把「本单最高可赔 ¥X」直接放在索赔金额输入框下方，用户必然按上限填写，申报金额失去定损意义；凭证仍是选填，无法支撑核定。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-162',2,'决策','决策','照抄顺丰口径。用户填写「索赔金额」「理赔说明」，并至少上传 1 张价值证明（订单/付款/发票等）；页面只展示赔付规则（未保价运费 7 倍、单票最高 1000 元；保价按实际损失且不超过保价金额），不展示、不预填本单上限。管理端核定输入框默认空，核定上限为 `min(索赔金额, 赔付上限)`。服务端 `ClaimCreateReqVO.evidencePhotos` 加 `@NotEmpty`；工作台代录补 JPG 上传与 Base64 转换。新增 `db/baseline/V8__claim_base_liability.sql`，修正 `claim.waybill_insurance_id` 可空（原 V25 位于 `db/migration`，而 Flyway 只扫描 `db/baseline`，从未执行）。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-162',3,'原因','原因','顺丰同样要求填写索赔金额，但以价值证明和人工定损约束申报；最终赔付由审核核定，而不是让用户按页面提示的上限直接领取。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-162',4,'影响','影响','`ClaimCreateReqVO`、App `ClaimApplyActivity`/`strings.xml`、`workbench/claims.html`、`db/baseline/V8__claim_base_liability.sql`；契约 §2/§3.3、操作手册 §13。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-162',5,'验证','验证','`:server8082-logistics:compileJava`、`:app:assembleDebug` 通过；测试账号完成两条端到端：无保障丢失（运费 12，上限 84，索赔 88.88，核定 84）与有保障（保额 1000，索赔 500，核定 500），均完成审核与赔付；工作台核定框初始为空、超过上限被 400 拒绝；丢失短信 `LOST_NOTICE` 落库（沙盒 8080 未启动，投递失败只记日志）。测试数据已按本轮 ID 清理。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-163',1,'背景','背景','pbox `/sms/send-api` 已删除请求体 `senderPhone`、`messageType`，发送方改由 `apiCode` 反查；同时新增可选 `businessCode`/`businessName`。fish 的 `PboxClient` 仍按旧字段发送，虽然 pbox 默认忽略未知字段、暂时能成功，但已不符合契约，且 `sms.pbox.sender-phone` 配置失效。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-163',2,'决策','决策','`PboxClient` 请求改为 `apiCode / receiverPhone / content / businessCode / businessName`，删除 `senderPhone`、`messageType`；删除 `SmsProperties.Pbox.senderPhone` 与 `application.yml`、示例 env 中的 `PBOX_SENDER_PHONE`。`SmsTemplate.business()` 把模板映射为四组：`AUTH/认证`（登录验证码）、`LOGISTICS/物流`（签收、代收、收件码、到达、揽收、派送失败、退回签收、丢件）、`PAYMENT/支付`（到付催付、欠费、支付成功、退款、告警）、`CLAIM/理赔`（提交、通过、赔付、驳回）。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-163',3,'原因','原因','对齐 pbox 新契约，避免依赖未知字段被忽略；业务分组让 pbox App 按“飞鱼速递”的业务维度聚合消息。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-163',4,'影响','影响','`SmsTemplate`、`PboxClient`、`SmsService`、`SmsProperties`、`application.yml`、`a_run_env_example/sms.env`；sms 契约 §4、操作手册 §13.1。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-163',5,'验证','验证','编译 `:server8084-sms:compileJava` 通过；向 pbox 发送四组短信均 `result=1`。当前 pbox 运行库仍停在 V4，`business_code/business_name` 未落库；需重启 pbox 执行 V5 迁移后再复核标签。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-164',1,'背景','背景','此前只有登录验证码、到付提醒、签收、代收、丢失、收件码等少量短信，理赔提交/审核/赔付/驳回、揽收、派送失败、退回签收、支付成功、退款成功都没有用户通知，用户只能反复打开 App 刷新；资金与理赔结果尤其需要主动告知。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-164',2,'决策','决策','新增 9 个 `NOTICE` 模板并接入业务，覆盖范围如下：
- 理赔：`CLAIM_SUBMITTED_NOTICE`（提交）、`CLAIM_APPROVED_NOTICE`（审核通过）、`CLAIM_PAID_NOTICE`（赔付）、`CLAIM_REJECTED_NOTICE`（驳回），由 `ClaimService` 在事务提交后发给寄件人。
- 揽收：`PICKUP_NOTICE`，`WaybillLifecycleService.verifyPickup` 提交后发寄件人。
- 派送失败：`DELIVERY_FAIL_NOTICE`，`deliverFail` 提交后发收件人，退回派送发寄件人。
- 退回签收：`RETURN_SIGN_NOTICE`，`returnSign` 提交后发寄件人。
- 支付成功：`PAY_SUCCESS_NOTICE`，`PaymentPaidService.applyPaid` 与 `PaymentService.mockPay` 成功分支发付款人。
- 退款成功：`REFUND_DONE_NOTICE`，`PaymentSettlementService` 与 `RefundRetryService` 成功分支发付款人。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-164',3,'统一约定','统一约定','全部在业务事务提交后发送（`afterCommit`），回滚不发；手机号取业务快照（寄件人 `sender_phone`、收件人 `receiver_phone`、付款人 `payer_phone`），不跨服务现查账号；只在首次成功分支发送，已赔付、重复支付回调、重复退款事件不重发；短信失败只记日志，不影响业务结果。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-164',4,'原因','原因','短信是站外用户和低频用户的唯一触达方式，理赔与资金类结果必须主动告知；提交后发送避免事务回滚造成误发；业务快照手机号避免额外查询与跨服务依赖；首次成功分支发送保证重复回调与重试不重复打扰。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-164',5,'影响','影响','`SmsTemplate`、`LogisticsSmsClient`、`PaymentSmsClient`、`ClaimService`、`WaybillLifecycleService`、`PaymentPaidService`、`PaymentSettlementService`、`RefundRetryService`；契约 sms §4、logistics §3.3/§11/§12.4、payment §7/§8，操作手册 §13；待办 `F-21`。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-164',6,'验证','验证','`SmsTemplate` 已含 9 个模板并参与参数个数校验，各发送方法在 `afterCommit` 中调用；本轮未启动服务，实际下发结果以 `fish_sms.sms_record` 为准。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-165',1,'背景','背景','首页下单入口如何接入 DeepSeek，既让用户一句话/多轮补齐信息，又不把密钥交给 App，也不能让模型决定地址是否可送达与运费。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-165',2,'决策','决策','- App 首页只放一个「智能下单」入口，打开独立对话页；模型调用、密钥、提示词全部在 logistics-server。
- 无服务端会话：App 携带最近 12 条消息与当前草稿，每轮后端重新校验；不信任客户端草稿。
- `deepseek-chat` + `temperature=0` + `response_format=json_object`，只抽取寄收姓名/手机号/地址、物品、类别、重量、备注；模型输出非法 JSON 返回 `AI_PARSE_FAILED`。
- 地址必须经高德验证：`poiId` 用 `v3/place/detail` 复核，纯文本用 `v3/place/text`；0 结果追问，多结果返回候选由用户点选，不自动取第一条。
- 分类走 `item_category` 白名单，运费走 `PriceQuoteService`；齐全后返回 `ready=true`，App 跳现有下单页预填，不自动建单/支付。
- 单账号每分钟 10 次，消息 ≤12 条、单条 ≤500 字；密钥只从 `DEEPSEEK_API_KEY` 读取，日志不记录姓名/电话/地址。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-165',3,'原因','原因','模型擅长语言抽取但不适合做业务判定；地址与运费必须与真实业务一致。无服务端会话避免引入 Redis 会话与过期清理，演示与单机部署足够。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-165',4,'影响','影响','`DeepSeekProperties`、`DeepSeekClient`、`AiOrderChatService`、`AiOrderController`、`vo/ai/*`、`AmapClient.placeDetail`、`WebConfig`、`ErrorCode`、`application.yml`、`a_run_env_example/logistics.env`；App 新增 `SmartOrderActivity`、`Ai*` 模型、`LogisticsApi.aiOrderChat`、首页入口、`OrderCreateActivity` 预填；契约 §1/§2/§23、操作手册 §3.1、待办 `F-08`。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-165',5,'验证','验证','`:server8082-logistics:compileJava`、`:app:compileDebugJavaWithJavac --offline` 通过；DeepSeek 实际联调待 key 配置后进行。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-166',1,'背景','背景','旧模型为 AGENTS.md 0–9 节纯文本规则 + `.ai/doc` 单文件 Markdown（决策日志 165 条、规范 9 章、契约 4 份、手册 2 份、待办 6 份、草稿 23 份）+ `.ai/knowledge`；约束靠模型自觉执行，文档未拆条，无法逐条检索与校验。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-166',2,'决策','决策','- 安装 agent-kit 2026-12-17 版：`agent/hook/*`（PreToolUse + UserPromptSubmit）、`agent/docs/`（ai_doc.py + schema + selftest_docs）、`agent/knowledge/` 骨架、`.trae/hooks.json`、`.gitignore` 忽略规则；`AGENTS.md` 重写为 89 行短索引（项目/命令/模块/非常规约定/场景入口/代码风格/验证/边界/提交/文档/知识库/未覆盖情形）。
- `.ai/doc` 单文件拆为 `agent/docs` 条目：D-001~D-165（决策日志 165 条；9 条重号按出现顺序改为 D-157~D-165）、S-001~S-054（旧规范 1–8 章→S-001~S-008；S-009 文档地图与迁移映射；契约 43 章→S-010~S-052；S-053 回写与长时进程收尾；S-054 编码后审查流程）、M-001~M-044（本地启动 38 节 + 演示账号 6 节）、T-001~T-060 待办（59 条未勾选 + 闭环 C-04）、T-061~T-066 搁置、R-001~R-012 草稿。
- 附件与脚本：论文目录/svg、开题报告草稿、2 个 UI html 保留为 `.ai/草稿/` 文件资产（生成论文/开题报告脚本依赖，路径已同步）；`建库.sql` 迁至 `.ai/脚本/建库.sql`（`.idea/runConfigurations/__sql.xml` 同步）。
- 知识库：`.ai/knowledge/{effective-java,毕业论文}` 复制到 `agent/knowledge/`，毕业论文新增 `00-索引.md`，旧路径引用改为 `agent/docs` / `agent/knowledge`。
- 旧 `.ai/doc`、`.ai/knowledge` 暂留原处，待用户核对后手动删除；Trae Hooks 启用与权限配置由用户完成。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-166',3,'影响','影响','`AGENTS.md`、`agent/`（hook/docs/knowledge/CHANGELOG.md）、`.trae/hooks.json`、`.gitignore`、`.ai/脚本/生成论文.ps1`、`.ai/脚本/生成论文HTML.ps1`、`.ai/脚本/生成开题报告.ps1`、`.ai/脚本/建库.sql`、`.ai/草稿/`、`.idea/runConfigurations/__sql.xml`；未改业务代码、接口与数据库。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-166',4,'验证','验证','`py -3 agent/hook/selftest.py` 61/61；`py -3 agent/docs/selftest_docs.py` 10/10；`py -3 agent/docs/ai_doc.py check --verify` 343 篇 0 项不通过；`check_knowledge.py --target .` 全部通过（effective-java 1 条告警）；`verify.py --target .` 18/18 通过。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-167',1,'背景','背景','2026-12-17 用户要求统一论文题名与指导教师、补齐运营端截图，并提供真 docx 而非 Word 兼容 HTML 的 .doc；此前 Word COM 保存挂起导致只交了 .doc。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-167',2,'决策','决策','题名统一为「基于 Spring Cloud 的快递物流综合运营管理系统的设计与实现」；指导教师统一为朱圳鑫（开题报告草稿、共享契约、论文、致谢、开题报告 docx 同步）。启动 8081/8082 用管理员登录工作台，补拍线路与路由、运费规则、运输保障三页并重拍网点作业页，图 4.10—4.15 编入第 4 章。用 Node 直接写 OOXML 打包生成 docx（9 节、20 图、9 表、TOC 域、分节页眉、前置罗马与正文阿拉伯页码），不依赖 Word 保存；同一 PNG 渲染路径把 5 张 SVG 转成内嵌图片。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-167',3,'原因','原因','Word COM 在本机任何 SaveAs2 都挂起，但文档打开读取正常；直接拼 OOXML zip 可绕开保存故障并精确控制版式。题名、教师必须与选题表/中期表一致，运营端缺少配置页截图会使第 4.3 节无图可证。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-167',4,'影响','影响','新增 .ai/脚本/build-docx.mjs、.ai/脚本/build-kaiti-docx.mjs；论文产出.doc 被 202341054027-屈志飞-毕业论文.docx 取代（旧 doc 归档待用户确认删除）；答辩演示-飞鱼速递.pptx 与桌面 软件2391-202341054027-屈志飞.pptx 封面题名同步；新增桌面 1-开题报告-202341054027-屈志飞.docx；截图目录新增 pc_lines、pc_pricing、pc_insurance 并重拍 pc_operation。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('D-167',5,'验证','验证','docx Zip 条目 44 个、XML 解析错误 0；Word 只读打开成功：段落 721、表 9、InlineShapes 20、节 9；论文全文汉字 17980；图 4.1—4.15 与表 3.1—3.3、4.1、5.1—5.5 无跳缺；标题/教师旧写法全文命中 0（引用文献 [3] 除外）；截完服务停止，8081/8082 端口释放。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('M-001',1,'步骤','步骤','- JDK 21、MySQL 8、Redis。
- 在仓库根目录执行命令，使用自带 wrapper。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('M-002',1,'步骤','步骤','```powershell
mysql -u root -p < .ai\doc\建库\建库.sql
```

脚本创建四个业务库；表由各服务启动时由 Flyway 创建。logistics 已收口为 `db/baseline/V1__baseline.sql`，auth/payment/sms 仍使用 `db/migration`。

### 2.1 重建本地库（保留账号）

1. 备份四个库，并单独导出 `logistics_staff`、`staff_training`、`staff_apply`、`vehicle`、`staff_seq`。
2. 停 8082/8083/8084，`DROP DATABASE` 只删 `fish_logistics`、`fish_payment`、`fish_sms`。
3. 重新执行建库脚本，启动 8082/8083/8084 让 Flyway 建表。
4. 导入上述五张表，并按最大工号校正 `staff_seq`。
5. 校验员工、培训、车辆数量与迁移前一致；`fish_auth` 未删除，账号直接可用。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('M-003',1,'步骤','步骤','`a_run_env/auth.env` 不入库，首次拉代码后从模板复制并填真实值：

```powershell
Copy-Item a_run_env_example\auth.env a_run_env\auth.env
```

必须包含：

```text
AUTH_DB_URL=jdbc:mysql://localhost:3306/fish_auth?useUnicode=true&characterEncoding=utf8&serverTimezone=Asia/Shanghai
AUTH_DB_USERNAME=root
AUTH_DB_PASSWORD=******
REDIS_HOST=localhost
REDIS_PORT=6379
SMS_SERVICE_URL=http://localhost:8084
FISH_INTERNAL_TOKEN=fish-internal-dev
```

`FISH_INTERNAL_TOKEN` 是四个服务共享的内部令牌，`auth.env`、`logistics.env`、`payment.env`、`sms.env` 必须配置同一个值；未配置时默认 `fish-internal-dev`。

由 `spring.config.import: optional:file:./a_run_env/auth.env[.properties]` 读取，路径相对**仓库根**。`bootRun` 已在 `server8081-auth/build.gradle.kts` 固定 `workingDir = rootProject.projectDir`；IDE 直接运行时，运行配置的 Working directory 必须改成仓库根，否则 `optional:` 会静默跳过该文件，启动报 `AUTH_DB_URL` 占位符未解析。

物流签收短信读取 `a_run_env/logistics.env` 的 `SMS_SERVICE_URL`；未配置时默认 `http://localhost:8084`。

### 3.1 智能下单（DeepSeek）

- `a_run_env/logistics.env` 增加 `DEEPSEEK_API_KEY=sk-...`；可选 `DEEPSEEK_MODEL`（默认 `deepseek-chat`）、`DEEPSEEK_TIMEOUT_SECONDS`（默认 20）、`DEEPSEEK_BASE_URL`（默认 `https://api.deepseek.com`）。
- 密钥只存服务端，禁止写入 App、仓库或提交 Git；`a_run_env/*.env` 已被 `.gitignore` 忽略。
- 修改 env 后需重启 8082。未配置密钥时 `/logistics/ai/orders/chat` 返回 502 `AI_UNAVAILABLE`，其他功能不受影响。
- 使用路径：App 首页「智能下单」→ 多轮补齐信息 → 地址候选点选 → 运费试算通过后「去确认下单」→ 跳转现有下单页并预填物品信息，仍需手动提交与支付。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('M-004',1,'步骤','步骤','```powershell
.\gradlew :server8081-auth:bootRun
```

验证码发送依赖短信服务：先起 `.\gradlew :server8084-sms:bootRun`（8084）。短信服务再依赖 fish-pbox（默认 `http://localhost:8080`），pbox 未启动时发码返回 `SMS_SEND_FAILED`。物流签收短信同样依赖 8084；未启动时签收仍成功，只记短信失败日志。

各服务启动时由 Flyway 自动执行迁移，无需手工执行；logistics 只执行 `db/baseline`（历史 `db/migration` 已归档、不再扫描），auth/payment/sms 继续执行 `db/migration`。`payment V4`、`logistics V11` 为 outbox 事件 ID 迁移，`logistics V12` 为异常解除时间，`logistics V13` 为演示员工网点调整，`logistics V14` 为运单发货码，`logistics V15` 为轨迹网点与入站动作，`logistics V16` 为交接单清单，`logistics V17` 为车辆/员工当前位置，`logistics V19` 为揽收身份证照片取证表。本轮新增 `auth V7`、`logistics baseline V5/V6`、`payment V8/V9`：分别为三处 outbox 租约、运单退款状态注释、支付事件租约，以及支付活跃业务唯一键、退款租约与催收唯一键。`payment V9` 执行前若存在重复活跃支付单或重复催收记录会失败，先按迁移文件头注释自检清理。

`logistics baseline V7__delivery_task_and_receiver_code.sql` 新增 `delivery_task`、`delivery_task_item`，并给 `waybill` 增加 `receiver_code`（唯一键）、`receiver_code_fail_count`、`receiver_code_locked_until`。升级顺序：

1. 停 8082，启动 8082 让 Flyway 执行 V7；已有 `waybill` 数据全部为 `receiver_code=NULL`，唯一键允许重复 NULL，无需回填。
2. 8084 的 `SmsTemplate` 新增 `RECEIVER_CODE` 模板；模板写在枚举中，必须重启 8084 才生效。未重启时开始派送的收件码短信会被 8084 拒绝，8082 只记日志，不影响任务。
3. 8082 重启后派送任务接口与收件码核验生效；V7 只加表加列，不回改历史运单。
4. 历史活跃寄付单补收件码：执行 `.ai\脚本\补发历史收件码.ps1`，范围为 `status 1/2/3/4/10`、`biz_status=0`、`pay_method=1`、`pay_status=1` 且 `receiver_code IS NULL` 的运单；脚本生成唯一 6 位码，可重复执行。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('M-005',1,'步骤','步骤','```powershell
curl http://localhost:8081/auth/health
```

期望 `200` 且 body 为 `{"database":true,"redis":true}`。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('M-006',1,'步骤','步骤','取消运单后 `event_outbox` 会新增一条待投递事件。8082 与 8083 均已接入定时任务，每 60 秒按 `next_retry_at` 自动投递一次，正常无需人工干预。

定时任务间隔在各服务 `application.yml` 的 `schedule` 段配置，单位毫秒，首次执行延迟均为 `initial-delay-ms`：`logistics.schedule.outbox-delay-ms`、`payment.schedule.expire-delay-ms`、`payment.schedule.outbox-delay-ms`、`auth.schedule.session-expire-delay-ms`。

需要立即补投时手动调用：

```powershell
curl -X POST "http://localhost:8082/logistics/internal/outbox/dispatch?limit=50" `
  -H "X-Internal-Token: fish-internal-dev"
```

`delivered > 0` 表示已通知支付服务完成关单/退款；`retried` 表示支付服务不可用，稍后重复调用即可，投递幂等。

支付成功后会写 `payment_outbox(event_type=3)`，`mock-pay` 返回前会自动投递一次；失败由定时任务按 1/2 分钟退避重试。若运单 `pay_status` 仍是 `0`，可手动补投：

```powershell
curl -X POST "http://localhost:8083/payment/internal/outbox/dispatch" `
  -H "X-Internal-Token: fish-internal-dev"
```

支付侧投递失败最多重试 3 次，超过后置为已放弃，需要人工处理。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('M-007',1,'步骤','步骤','先启动 auth（8081）与 logistics（8082），再执行：

```powershell
.\.ai\脚本\生成员工培训证明.ps1
```

依次输入手机号、岗位（1快递员 2客服 3司机）、归属网点序号，脚本调用 `POST /logistics/internal/staff-trainings` 并打印凭证码。

前提：手机号已在 App 注册，且 `auth_user_profile.real_name` 非空，否则返回 422 `REAL_NAME_REQUIRED`。同一账号同一岗位已有凭证时返回 409 `VOUCHER_EXISTS`。

脚本只调接口，不读写数据库；自定义地址用 `-BaseUrl http://192.168.1.10:8082`。

凭证过期后用同一手机号与岗位重新激活，旧码立即失效：

```powershell
curl -X POST "http://localhost:8082/logistics/internal/staff-trainings/reactivate" -H "Content-Type: application/json" -d ''{"phone":"13900000001","staffRole":1}''
```

成功返回新的 `voucherCode` 与 `expireAt`；已是员工返回 409 `ALREADY_STAFF`。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('M-008',1,'步骤','步骤','V13 把现有 4 个员工分到 4 个营业网点：103 西湖、104 拱墅、105 思明、106 湖里；101、102 转运中心为空。

1. 普通账号下单（寄件地址选目标快递员所在网点的覆盖区），完成支付。
2. 打开订单详情，状态卡出现 6 位「发货码」；点运单号或发货码可直接复制到剪贴板。
3. 用该网点快递员账号登录 App，进入“物流”tab：每张卡片显示运单号与上门地址。
4. 点击待揽收卡片，弹窗显示运单号、寄件人信息；输入 6 位发货码，点「拍摄身份证」用系统相机拍摄，返回后可预览、可重拍。
5. 点「核验」：
   - 未拍照：提示“请先拍摄身份证照片”，弹窗不关闭；
   - 码错：提示“发货码不正确”，照片保留，可重试；
   - 码对：提示“揽收成功”，运单先 `1→2`，随后自动到达入站 `2→10`，列表移除，订单页轨迹新增“揽收”与“进入网点”。
6. 照片落盘到 `data/pickup-photos/yyyyMMdd/`，`waybill_pickup_evidence` 生成一条记录；该目录已在 `.gitignore`，可用 `PICKUP_PHOTO_DIR` 覆盖位置。
7. 同一运单再核验一次会被拒绝（状态不允许）。
8. 自动到达由 `logistics.pickup.auto-inbound-on-pickup` 控制（环境变量 `AUTO_INBOUND_ON_PICKUP`），默认开启；关闭后揽收停在 `2已揽收`，需按 §5.5 手动入站。入站失败只记日志，不影响揽收，可用 §5.5 补录。
9. 演示隐藏入口：在「待揽收」标签上 2 秒内连续点 5 次，弹确认框；确认后一键揽收本网点全部待揽收（上限 200），逐票 `1→2` 并默认自动入站 `2→10`。该入口跳过发货码、身份证照片与证据留档，由 `logistics.pickup.batch-all`（`PICKUP_BATCH_ALL_ENABLED`，默认 `true`）控制，演示后可置 `false`。

揽收后运单已在本网点，跨城件会直接出现在工作台「网点作业」的待交接清单，可直接封单，无需再手动模拟入站。

到付暂不支持（下单页入口未开放），演示只用寄付单。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('M-009',1,'步骤','步骤','App 每个账号独立保存 24h access 与 7d refresh。

- 账号入口：我的 → 点击头像进入账号中心；访客点头像进入登录页。
- 设置入口：我的 → 齿轮 → 设置；设置页只有「账号中心」一项，未登录时点击先登录，已登录进入账号中心。
- 登录、注册、重置密码在同一认证页内切换；注册/重置态按系统返回先回登录态。
- 登录页表单上方会列出本地已登录账号，点一下直接进入，不必再输密码。
- 账号中心：当前账号资料、已登录账号列表、添加账号、连接服务、退出登录。
- 添加账号只入列表，不切换当前账号。
- 点击账号直接切换：access 未过期用本地令牌；已过期先按该账号 refresh 续期。
- 续期失败按原因提示：过期显示“登录已过期，请重新登录”，冻结/注销分别提示；账号记录保留。
- 账号中心切换成功后停留在账号中心；从登录页选号成功后关闭登录页，返回首页时按新账号重建。
- “当前账号”以实时会话为准；会话已失效时列表不打勾。
- 从员工账号切到普通账号后，旧“物流”页不会用新账号请求员工接口，不会出现“需要员工权限”提示。
- 退出登录只移除当前账号，其他已保存账号保留；本地清理不依赖接口成败。

令牌有效期调整后必须**重启 8081** 才生效。验证自动续期（会改写会话过期时间，只对测试账号执行）：

1. 登录拿到 access 与 refresh。
2. 把该账号最近会话的过期时间改到过去：

   ```sql
   UPDATE auth_session
   SET status = 1, expire_at = DATE_SUB(NOW(), INTERVAL 1 MINUTE)
   WHERE auth_account_id = ''<accountId>''
   ORDER BY login_at DESC LIMIT 1;
   ```

3. 带 Cookie 与 `Authorization: Bearer <accessToken>` 调 `POST /auth/refresh`：
   期望 200、响应带 `Set-Cookie`，库中 `expire_at` 约为 7 天后。
4. 不带 Authorization 重复第 2、3 步：期望 401 `TOKEN_EXPIRED`。

注意：`auth_session` 的过期定时任务有 24h 宽限期；如果机器上还跑着旧版 8081，旧任务会按无宽限逻辑提前把会话落成过期，验证前先重启 8081。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('M-010',1,'步骤','步骤','工作台方式：打开 `http://localhost:8082/workbench/` →「演示工具」→「模拟网点入站」，效果与脚本一致；脚本保留为命令行兜底。

揽收核验默认已自动到达入站，本节只在关闭 `AUTO_INBOUND_ON_PICKUP`、自动入站失败或补录历史数据时使用。

先启动 8082，再执行：

```powershell
.\.ai\脚本\模拟网点入站.ps1
```

输入 `<-运单号` 回车，脚本先查运单当前网点，再调内部入站接口：

```text
<-FF261116000001
->已经入站 XM-HL 厦门湖里营业网点
```

- 运单须为 `2已揽收` 或 `3运输中`，且当前网点与查询结果一致。
- 已装车或已发车、尚未到达的运单不能入站，输出 `->失败：运单已装车或已发车，尚未到达，不能入站`。
- 已入站再输入一次，输出仍是「已经入站」，不重复写轨迹。
- 运单不存在、尚未揽收、跨网点会输出 `->失败：...`。
- 自定义地址：`-BaseUrl http://192.168.1.10:8082`；输入 `exit` 退出。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('M-011',1,'步骤','步骤','建单即生成清单，后续接口都需要员工 `Authorization: Bearer`：

1. 建单（封单）：
   ```powershell
   curl -X POST http://localhost:8082/logistics/handover `
     -H "Authorization: Bearer <staffToken>" -H "Content-Type: application/json" `
     -d ''{\"transportLineId\":\"33333333-3333-3333-3333-333333333307\"}''
   ```
   返回 `items` 即清单；没有可装运单返回 409。
2. 逐票装车：
   ```powershell
   curl -X POST http://localhost:8082/logistics/handover/<handoverId>/load `
     -H "Authorization: Bearer <staffToken>" -H "Content-Type: application/json" `
     -d ''{\"waybillNo\":\"FF261116000001\"}''
   ```
   不在清单、状态不是 10、跨网点都会被拒绝；重复输入幂等。
3. 发车：清单未全部装车会返回 409 并提示剩余票数。
4. 到达：只更新运单当前网点，状态保持 `3运输中`，不会自动派送。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('M-012',1,'步骤','步骤','先启动 8081 与 8082，浏览器打开：

```text
http://localhost:8082/workbench/
```

工作台地址不带 `.html` 后缀：概览 `/workbench/`、登录 `/workbench/login`、账号管理 `/workbench/accounts`、网点作业 `/workbench/operation`、交接单 `/workbench/handovers`、系统工具 `/workbench/tools`；访问 `/workbench` 会自动跳到 `/workbench/`。页面统一使用左侧分组导航，未上线模块显示「待上线」，移动端点击左上角菜单展开。

1. 未登录会跳到 `/workbench/login`；用管理员手机号 `13606666666` 和该账号密码登录。非白名单账号返回 403「仅管理员可访问」。
2. 登录后进入「概览」：今日入站/发车、待发与在途交接单、暂存、待派送、待退回签收、异常、理赔与保障指标。顶部「网点」下拉默认「全网汇总」；选择网点后指标、网点作业表和最近交接单只显示该网点。
3. 进入「网点作业」，选择网点（如 `XM-HL`）。
   - 「网点暂存」只显示一张未封单货物表：运单号、寄件人、收件地、物品、下一跳线路/终点、入站时间；已封单货物不再显示。收件地由本站覆盖的到件单独显示在「待派送」区。
   - 网点卡显示「待交接（未封单）」「已封单」「待派送」「在途」四个数，不再标「推荐」；已封单票指已进入待发/在途交接单的票。
   - 详情页顶部有两个页签：「网点暂存」和「交接单」。「交接单」列出本站产生的交接单，可按状态/关键字筛选、查看冻结清单与装车进度、作废待发且未装车的单；点击司机姓名可查看工号、手机号、归属网点与当前位置。
   - 详情页只显示右侧作业区，不再显示左侧网点列表；返回网点列表用左上角「← 返回网点」。
4. 点右上角「封单」：系统按下一跳线路自动分组，每条线路生成一张交接单；司机与车辆自动取候选中的第一个可用资源（只取线路起点网点、且未被其他活跃交接单占用），确认框会列出每条线路、票数、司机和车牌，确认后一次提交，不装车、不发车。
5. 封单成功后页面自动切到「交接单」页签，新单显示为待发；暂存表中的这些货物移除，重复封单不会重复建单。
6. 司机随后在 App 一键装车，全部装完后在 App 发车。
7. 「交接单」页可筛选、分页查看全部交接单；待发超过 2 小时、在途超过线路标准时效会标红，详情展示冻结清单与装车进度。
8. 「员工管理」页按网点/角色/在职筛选，支持调整岗位与归属网点、离职/复职、发培训凭证；新增员工仍走培训凭证 + App 入职。
9. 「账号管理」页位于「基础数据」组、员工管理上方，只读展示系统内注册账号总数与分页明细（手机号、姓名、用户角色、状态、注册时间）；数据来自 auth，auth 不可用时提示「认证服务不可用」，恢复后刷新即可，无本地写入、无需数据补偿。本页不提供冻结/注销。
10. 「车辆管理」页新增/编辑车辆、切换可用/维修/停用；有活跃交接单的车辆不允许改归属。
11. 「线路与路由」页维护线路和路由规则；启停或改线路会影响运单下一跳，操作前确认。
12. 「运费与保价」页新增规则即启用；同一寄收关系只保留一条启用运费规则，保价全局只保留一条启用规则。
13. 「字典维护」页维护物品类别、取消原因、异常原因、退回原因。
14. 「运单监管」页按运单号/手机号/状态/网点检索，查看详情与轨迹，异常运单可解除异常。
15. 「审计日志」页查看管理员登录与所有写操作；「交接单」页与网点详情「交接单」页签对待发且未装车的单可作废，需填写 1–100 字原因，状态变为「已作废」（`status=3`）。
16. 「系统工具」页提供模拟入站、生成培训凭证、司机车辆复位、批量下单并模拟支付（参考 `FF261207000001`，1–30 单）；这些入口需管理员登录态并写审计，只用于局域网演示。

管理员白名单通过 `logistics.workbench.admin-phones` 配置，默认 `13606666666`；access 过期时前端自动用 `wb_refresh` Cookie 续期。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('M-013',1,'步骤','步骤','1. 用李明账号 `13803304779`（密码 `123456`）登录；如果账号标签仍是「普通」，退出重登一次，或等首页 `staff/me` 自愈。
2. 底部「物流」tab 显示「我的交接单」，可见 `HO261116000001`，状态待发车、进度 0/1。
3. 进入详情，可点「一键装车（剩余 N 票）」并确认，一次装完清单；按钮显示「装车中 x/y」，部分失败会弹窗列出运单与原因，可再用输入框逐票补装。也可输入 `FF261116000001` 单独点「装车」：进度变 1/1，轨迹动作 3、site=XM-HL；清单在「查看详细清单」独立页。
4. 全部装车后「发车」可用；发车后状态变运输中，装车输入区隐藏。
5. 运输中可点「到达」：车辆、司机位置先变目的网点，交接单变 `2已到达`，运单写轨迹动作 2。
6. 到达成功后系统自动按清单入站：运单变 `10`、`current_site_id` 为目的网点，并写轨迹动作 14，无需再去系统工具手动入站。
7. 自动入站后默认再执行一次资源复位：本单司机、车辆 `current_site_id` 回到各自归属网点，可直接在原网点接下一单，无需手动点「司机车辆复位」。
8. 自动复位由 `logistics.handover.auto-reset-resources-on-arrive`（环境变量 `AUTO_RESET_RESOURCES_ON_ARRIVE`）控制，默认开启；关闭后资源停在目的网点，可用 §5.10 手动复位。自动入站失败只记日志，可在「系统工具 → 模拟网点入站」补录；恢复旧行为设置 `AUTO_INBOUND_ON_ARRIVE=false`。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('M-014',1,'步骤','步骤','前置：8081、8082 已启动，`logistics V17` 已应用。

```powershell
.\.ai\脚本\初始化网点司机与货车.ps1
```

- 走 `POST /auth/internal/accounts` 内部开户，不走短信验证码；统一密码 `123456`。
- 再走培训凭证 + 入职申请，把账号注册为对应网点司机。
- 直接写入演示货车，归属与当前位置均为对应网点。
- 目标：每个网点 2 名司机、2 辆货车；本次新增 10 名司机、8 辆车。
- 重复执行幂等：已有账号/员工/车辆不会重复创建。
- 已有车辆若已随运输移动，重跑脚本不会把 `current_site_id` 重置回归属网点。
- 该初始化未移植到工作台，仍使用上述脚本。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('M-015',1,'步骤','步骤','工作台方式：`http://localhost:8082/workbench/` →「演示工具」→「司机与车辆复位」，先预览再执行，判定规则与脚本一致。

脚本方式：

```powershell
.\.ai\脚本\重置空闲司机与车辆位置.ps1
.\.ai\脚本\重置空闲司机与车辆位置.ps1 -DryRun   # 只预览不更新
```

- 把没有 `status 0/1` 交接单占用的司机、车辆 `current_site_id` 重置回归属网点。
- 到达接口默认已自动复位本单资源，本工具用于关闭自动复位、历史残留或手工调整后的兜底。
- 包含停用/离职司机与停用车辆。
- 被 `待发` / `在途` 交接单占用的资源会跳过，并列出交接单号；先完成或处理该单再复位。
- 已到达（`status=2`）的交接单不占用资源，可以正常复位。
- 脚本直连 MySQL，不影响服务；重复执行幂等。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('M-016',1,'步骤','步骤','到件指 `status=10` 且收件 adcode 由当前网点覆盖的运单。它出现在工作台「待派送」区，不进入交接单。

接口步骤（快递员账号的 `Authorization: Bearer <staffToken>`）：

1. 查看本网点待派送：

   ```powershell
   curl "http://localhost:8082/logistics/staff/waybills/delivery?page=1&size=20" -H "Authorization: Bearer <staffToken>"
   ```

2. 开始派送：

   ```powershell
   curl -X POST "http://localhost:8082/logistics/waybill/<waybillId>/deliver/start" -H "Authorization: Bearer <staffToken>"
   ```

   成功后运单 `10 → 4`，轨迹新增「派送中」。

3. 签收或投递失败：复用已有 `/deliver`、`/deliver/fail` 接口。

App：物流 → 「待派送」；`10待派送` 显示「开始派送」，`4派送中` 显示「签收 / 投递失败」。签收支持本人签收与他人代收。待派送已不会进入交接单。派送中任务底部按钮为「一键派送」（演示入口），点击后自动签收剩余票并结束任务；清单里的异常票会跳过并计入「跳过异常」，不计失败。生产可通过 `DELIVERY_BATCH_ALL_ENABLED=false` 关闭。

签收成功后会发短信：寄件人收到「已签收」；他人代收时收件人再收到「由签收人代收」。短信服务 8084 未启动不影响签收，只记失败日志。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('M-017',1,'步骤','步骤','- 下单寄件人姓名/手机号绑定当前登录账号：服务端优先取 auth 的 `realName → nickname → 请求姓名`，手机号取账号手机号；App 下单页显示「姓名 + 脱敏手机号（账号绑定）」。
- 寄件地址页的姓名/手机号由账号资料预填并置灰，只允许填写取件地址；从地址簿选择地址只回填地址与门牌，不覆盖绑定身份。账号缺少姓名或完整手机号时，对应字段保持可编辑。
- 收件人用收件手机号登录后，「我的快递」会同时显示「我寄的」和「我收的」；收件人详情不显示支付/取消，也不返回发货码。
- 部署顺序：auth → logistics → App。auth 未更新时，物流会回退到请求里的寄件人信息，收件人可见也不生效。
- `logistics V18` 为 `receiver_phone` 普通索引，8082 启动时由 Flyway 自动执行。
- 演示单 `FF261116000001` 的寄件手机号已改为 `13606666666`，收件手机号仍为 `18358167372`；该收件手机号已有 auth 账号，可直接登录查看。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('M-018',1,'步骤','步骤','订单页顶部七个 tab，由服务端按 `tab` 过滤，分页仍准确：

| Tab | 条件 |
| --- | --- |
| 全部 | 无 |
| 待支付 | `status=1 AND pay_status=0 AND biz_status=0 AND exception_status=0`，且只看当前账号自己下的单 |
| 待揽收 | `status=1 AND biz_status=0 AND exception_status=0 AND pay_status IN (1,2)` |
| 配送中 | `status IN (2,3,4,10) AND biz_status=0 AND exception_status=0`，含已揽收、运输中、派送中、已入站 |
| 已完成 | `status=5 AND biz_status=0 AND exception_status=0` |
| 售后 | `biz_status IN (1,2,3) OR exception_status=1`，含已取消、退回中、已退回、异常 |
| 其他 | 不属于上述任一 tab，历史与未知状态兜底 |

- 待支付只显示自己下的单；收件人不会看到别人的待支付单。
- 列表与详情的主状态名由后端 `statusName` 下发：`status=1` 且 `pay_status=0` 时显示「待支付」，支付完成后变「待揽收」；异常、已取消/退回中/已退回优先于「待支付」。
- 快捷验证：`GET /logistics/waybill?page=1&size=20&tab=unpaid`，换 `tab` 看返回集合是否随分类变化。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('M-019',1,'步骤','步骤','`logistics V20` 为 `waybill_cancel` 增加 `status`（`1待生效 / 2已生效 / 3已失效`）；`V21` 为运单增加 `biz_status/exception_status/route_direction`、为轨迹增加 `biz_status_after`，并回填旧 `6/7/8/9`。两者均由 8082 启动时 Flyway 自动执行。

| 当前状态 | 结果 | 支付 |
| --- | --- | --- |
| `1待揽收` | 立即 `biz=1已取消`，`status` 不变 | 未支付关单；已支付退款 |
| `2已揽收` | 立即 `biz=1已取消`，`status` 不变 | 不退款、不发支付事件 |
| `10已入站`、未封单、寄件网点 | 立即 `biz=1` | 不退款 |
| `10已入站`、未封单、其他网点 | 立即 `biz=2退回中`、`direction=2` + 退回单 | 不退款 |
| `10已入站`、已封单 | 受理为待生效，交接单不动 | 不退款 |
| `3运输中` | 受理为待生效，下一站入站后生效 | 不退款 |
| `exception_status=1` | 409，异常挂起不允许取消 | — |
| `4派送中`、`5已签收`、`biz_status≠0` | 409 | — |

演示步骤：

1. 未封单的 `10` 在寄件网点取消 → App 详情立即变为「已取消」，`biz_status=1`，`status` 仍为 `10`。
2. 未封单的 `10` 在其他网点取消 → 详情变为「退回中」，`biz_status=2`、`route_direction=2`，`waybill_return` 新增一行。
3. 网点工作台封单后，App 取消 → 详情显示「取消处理中」，`status` 仍为 `10`、`biz_status=0`；装车、发车、到达不受影响。
4. 下一站执行模拟入站（§5.5）→ 先 `3→10`，再 `accepted.bizStatus=2`，取消单 `status=2`，退回单新增，支付单仍为已支付。
5. `4派送中` 点取消 → 409，App 不显示取消按钮。
6. SQL 核对：`waybill.status/biz_status/exception_status/route_direction`、`waybill_cancel.status/cancelled_at`、`waybill_return`、`waybill_trace.biz_status_after`、`event_outbox`。
7. 待生效取消若长期没有入站，会一直停在 `status=1`；当前需人工处理，无自动失效任务。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('M-020',1,'步骤','步骤','- 标记范围：`biz_status=0`、`exception_status=0`、`status IN (1,2,10)`，且无进行中交接单、无待生效取消；否则 409。
- 标记只把 `exception_status` 置 `1`，`status` 保持运输阶段；解除置回 `0` 并回写 `waybill_exception.resolved_at`。
- 异常挂起时取消返回 409；退回中不允许标记异常。
- SQL 核对：`waybill.exception_status`、`waybill_exception.resolved_at`、`waybill_trace.biz_status_after`。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('M-021',1,'步骤','步骤','退回是独立业务分支，不改运输阶段 `status`。

1. 取消生效后运单为 `biz_status=2`、`route_direction=2`（见 §5.14）。
2. 到下一站正常入站（§5.5）：先 `3→10`，再判定是否继续退回。
3. 工作台暂存出现 `direction=2` 的「退回」分组，按寄件 adcode 选下一跳；建单请求带 `"direction":2`。
4. 装车、发车、到达与正向一致；退回装车只装 `biz=2`。
5. 退回运单到达寄件网点后，工作台「暂存运单」的 `deliveryWaybills` 同时包含该退回票（`bizStatus=2`）；点「自动生成派送任务」后，快递员在 App 派送任务清单看到 `itemType=2` 的退回票，目标人显示寄件人。
6. 快递员在 App 开始任务：退回票保持 `status=10` 不迁移；点「退回签收」调 `POST /logistics/waybill/{id}/return/sign`，要求该票在当前快递员 `status=1` 的任务清单中。
7. 签收后 `biz_status=3`、`status` 仍为 `10`，`waybill_return.completed_at` 回写，清单 `result=1`；全部清单完成后任务自动完成。
8. SQL 核对：`waybill.biz_status/route_direction`、`waybill_return.completed_at`、`delivery_task_item.result`、`waybill_trace.biz_status_after`。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('M-022',1,'步骤','步骤','前置：`a_run_env/payment.env` 已配置 `ALIPAY_ENABLED=true`、`ALIPAY_APP_ID`、应用私钥与支付宝公钥；`ALIPAY_NOTIFY_URL` 留空时只走主动查单。

1. App 下单页不再选渠道；确认下单后进入收银台，默认是「模拟支付」。
2. 在收银台点「沙箱支付」，App 先调 `switch-channel`，再调 `POST /payment/orders/{id}/app-pay` 获取签名串，通过支付宝 SDK 直接拉起沙箱支付宝。
3. 支付完成后 SDK 回调，App 调 `POST /payment/orders/{id}/sync`；返回 `status=2` 即入账，详情页「去支付」变「完成」。
4. 若未安装沙箱支付宝、用户取消或 SDK 拉起失败，收银台保留二维码作为兜底。
5. 核对：`payment.status=2`、`channel_trade_no` 非空、运单 `pay_status=1`、`payment_outbox(event_type=3)` 已投递。
6. 退款：按 §5.14 取消一张已支付的寄付运单，`refund.status=2`、`channel_refund_no` 以 `ALIPAY-R-` 开头；失败由 `RefundRetryJob` 每 5 分钟重试。
7. 模拟渠道回归：在收银台点「模拟支付」切回，再点「立即支付」仍应立即到账。

说明：二维码能力保留，后续到付无账号收款会向收件人手机号发送二维码/支付链接。

注意：二维码由后端 `precreate` 返回内容、App 用 ZXing 本地渲染；司机端到付收款弹窗目前仍显示文本内容，扫码需另用二维码工具。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('M-023',1,'步骤','步骤','- 目录由 `auth.avatar.dir` 决定，默认 `./a_run_env/uploads/avatar`；单文件上限 `auth.avatar.max-bytes`（默认 2MB）。
- App 路径：我的 → 账号中心 → 账号资料 → 点头像 → 选择图片；App 先压缩为 512×512 JPEG 再上传。
- 接口：`POST /auth/profile/avatar`，multipart 字段名 `file`；成功后 `auth_user_profile.avatar_url` 为 `/auth/avatar/{文件名}`。
- 核对：浏览器打开 `http://<host>:8081/auth/avatar/{文件名}` 能看到图片；再次上传后旧文件被删除。
- 仅支持 JPG / PNG / WebP，按文件头判定；伪装扩展名返回 400 `INVALID_PARAM`。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('M-024',1,'步骤','步骤','1. 在 App 账号资料中修改真实姓名并保存。
2. auth 在同一事务写 `auth_outbox(target_service=2, event_type=1, old_value, new_value)`。
3. `AuthOutboxJob` 每 60 秒投递 `POST /logistics/internal/staff/name-changed`。
4. 核对：`logistics_staff.staff_name` 与 `staff_training.trainee_name` 已更新，`auth_outbox.status=2`。
5. 停掉 8082 可验证重试：`status=3` 且 `next_retry_at` 顺延，3 次失败后 `status=4`。
6. 清空真实姓名不发事件，物流保留旧姓名。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('M-025',1,'步骤','步骤','寄付单采用两段时限：

- 0～30 分钟：用户可以支付，出现在「待支付」；
- 30～35 分钟：停止受理新支付，主状态「支付确认中」，只出现在「其他」；
- 35 分钟仍未支付：支付服务关闭支付单并发事件，物流自动取消，进入「售后」。

核对步骤：

1. 下单后 30 分钟内：详情有支付按钮，`payable=true`。
2. 超过 30 分钟：详情按钮消失，`statusName=支付确认中`，列表从「待支付」移到「其他」。
3. 超过 35 分钟：`payment.status=4`、`payment_outbox(event_type=4)` 投递成功、运单 `biz_status=1`、取消原因「支付超时未支付」。
4. SQL 核对：`payment.pay_method`、`payment_outbox`、`waybill_cancel.cancel_reason_id=8`、`waybill_trace.action=8`。

存量单（上线前已关闭支付、但仍待支付的运单）不会追溯产生事件，需要对已知运单调用一次内部接口：

```text
curl -X POST http://localhost:8082/logistics/internal/waybills/payment-timeout \
  -H "Content-Type: application/json" \
  -d ''{"waybillId":"<waybillId>"}''
```

当前已知存量：`FF261130000001`，`waybillId=51c72a00-a51e-4251-b651-a1bb6667da0d`。

注意：payment 的 `V5` 迁移新增 `pay_method` 列，logistics 的 `V22` 迁移新增取消原因 8；两端都需重启一次由 Flyway 执行。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('M-026',1,'步骤','步骤','- 启动报占位符未解析（`Driver ... claims to not accept jdbcUrl, ${AUTH_DB_URL}`）→ `auth.env` 未被读到；先看进程 cwd 是否为仓库根，再检查文件位置与键名。
- 404 而非 problem+json → `GlobalExceptionHandler` 未生效或异常发生在 Filter。
- 日志出现 `No MyBatis mapper was found` → `mapper` 包为空，属预期，不影响启动。
- 启动报「状态迁移规则重复/含非法状态/来源与目标相同」→ `WaybillTransitionTable` 规则表非法，检查新增规则的四维取值。
- `/auth/health` 返回 503 → 看 body 里哪项为 `false`，分别检查 MySQL 与 Redis。
- 根构建同时配置 Android 模块 → 属预期，`app` 模块需要 Android SDK。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('M-027',1,'步骤','步骤','需要 `keystore/fish-release.jks` 与仓库根 `key.properties`（密码见该文件，两者均不入库）。缺失时 release 自动退回 debug 签名。

```powershell
.\gradlew.bat :app:assembleRelease
& "D:\Program\Android\build-tools\36.1.0\apksigner.bat" verify --print-certs app\build\outputs\apk\release\app-release.apk
```

验收：`apksigner` 打印的 `SHA-1 digest` 与 `keytool -list -v -keystore keystore\fish-release.jks -alias fish` 一致。

手机已装 debug 包时，直接安装 release 包会报 `INSTALL_FAILED_UPDATE_INCOMPATIBLE`，需先卸载再去装。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('M-028',1,'步骤','步骤','- Key 不入库：仓库根 `key.properties` 增加 `amapKey=<Android Key>`，构建时经 `manifestPlaceholders` 写入 Manifest；缺失时能打包，但地图不可用。
- 高德控制台 Key 的 PackageName 必须是 `me.feseis.fish`，并登记本机 debug 与 release 两枚 SHA1；换构建机要补新机器的 debug SHA1。
- 依赖只引 `com.amap.api:3dmap`，该包已内置定位 SDK（`AMapLocationClient`）；再引 `com.amap.api:location` 会重复类导致构建失败。
- 地图空白排查顺序：包名 → SHA1 → Key 是否注入 → `FishApp` 隐私合规调用是否早于地图创建。
- 地图瓦片由 App 内 SDK 直连高德，不消耗后端 Web 服务 API（regeo / POI）的每日配额。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('M-029',1,'步骤','步骤','下单校验读 `logistics_site_area`，路由读 `route_rule`。新增区县要同时补两类数据：

1. `logistics_site_area`：区县 adcode → 营业网点（`site_type=1`），一个区县只能归一个网点。
2. `route_rule`：目的转运中心 + 区县 adcode 前缀 → 到该网点的支线。寄件端不用加，营业网点会自动走到上级转运中心的支线。

示例见 `V10__add_linping_jimei_coverage.sql`：临平 `330113` 归杭州拱墅网点，集美 `350211` 归厦门湖里网点。Flyway 在 logistics 启动时自动执行，无需手动 SQL。

查当前覆盖：

```sql
SELECT a.adcode, s.site_code, s.site_name
FROM logistics_site_area a
JOIN logistics_site s ON s.logistics_site_id = a.logistics_site_id;
```');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('M-030',1,'步骤','步骤','- App 启动直接进首页；未登录为访客态。
- 服务地址入口：**我的 → 头像 → 账号中心 → 连接服务**，或 **我的 → 齿轮 → 设置 → 账号中心 → 连接服务**；未配置时，访客点登录会先进入连接服务页。只填主机地址，端口固定：auth 8081、logistics 8082、payment 8083。
- 模拟器：主机填 `10.0.2.2`，指向运行后端的电脑。
- 真机：主机填电脑 Wi-Fi IPv4；auth 启动日志会打印 `http://<ip>:8081`。
- Windows 防火墙需放行 8081~8083；后端默认监听全部网卡。
- 明文 HTTP 已由 `AndroidManifest.xml` 的 `usesCleartextTraffic="true"` 放开，仅调试用；上线改 HTTPS。
- 短信验证码还需启动 8084 与 fish-pbox。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('M-031',1,'步骤','步骤','- 访客可进首页看地图；寄收地址、地址簿、下单、订单、员工入口点击后才引导登录。
- 登录入口：**我的 → 左上角「未登录 / 点击登录」**；或 **我的 → 齿轮 → 设置 → 账号中心**。已登录显示昵称 + 脱敏手机号 + 岗位。
- 登录页上方会列出已保存账号，点击直接进入；底部「立即注册」切换为同页注册态。
- 账号中心「添加账号」进入同页的添加模式，也支持「立即注册」；注册成功只把新账号加入列表，不切换当前账号，返回账号中心。
- 订单 tab 访客显示“登录后查看订单”，物流 tab 访客隐藏。
- 未配置服务地址时，登录或需要账号的操作会先打开「连接服务」。
- 登录成功后回到发起登录的 tab；从登录页选号成功后同样回到首页；退出登录回访客首页，不再经过启动页。
- 有本地会话时首页会后台静默恢复，成功后自动切到已登录态。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('M-032',1,'步骤','步骤','1. 管理端 `/workbench/insurance` 维护套餐：名称、最高保额、固定保费；停用后用户不可选购。
2. App 下单页「运输保障（可选）」选择套餐或「不购买」，合计 = 运费 + 保费。
3. 下单后运单详情展示套餐名与保障费；保障单保存当时的套餐名、保额、保费快照。
4. 保障试算：`GET /logistics/insurance/products`、`POST /logistics/insurance/quote`。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('M-033',1,'步骤','步骤','1. 管理端 `/workbench/waybills` 对未签收运单点“登记丢件”，运单进入异常，轨迹记录“登记丢件”，并给寄件人发送 `LOST_NOTICE` 短信。短信失败只记日志，不影响丢件登记；可在 sms-server 的 `sms_record` 查看发送记录。
2. 用户 App 在运单详情点“申请理赔”，填写「索赔金额」与理赔说明，并至少上传 1 张价值证明（订单/付款/发票等）；无凭证不能提交。也可在 `/workbench/claims` 代录，代录同样必须上传 1–3 张 JPG 价值证明。管理端代录先输入运单号点“查询”，预检返回运单摘要、赔付来源、赔付上限与可理赔类型后再提交。
3. 有运输保障时按实际损失核定、最高不超过保价金额，可选丢失/破损/短少；无保障时仅支持“丢失”，按运费 7 倍、单票最高 1000 元核定，破损/短少仍需购买保障。App 申请页只展示赔付规则，不显示也不预填本单上限，避免用户直接照上限申报。
4. 管理端 `/workbench/claims` 审核：核定输入框默认空，最多为 `min(索赔金额, 赔付上限)`，由审核人按价值证明核定；驳回需填原因。详情显示赔付来源（运输保障/基础承运责任）与赔付上限。
5. 审核通过后在理赔详情点“确认赔付”，调用支付服务生成赔付单；成功后理赔单变“已赔付”，存在保障单时保障单变“已理赔”。
6. 赔付按理赔单号幂等；支付服务 `payment_payout` 记录赔付单号与打款时间。
7. 取消/退回生效时保障单自动置“已退保”；已理赔的保障单不受影响。
8. App「我的理赔」可点进理赔详情，查看金额、审核意见与时间；待审核可撤销，驳回/撤销后可重新申请。理赔提交、审核通过、赔付、驳回均会给寄件人发短信，见 §13.1。
9. 工作台概览展示理赔与保障指标；理赔详情可点“查看凭证”打开图片。
10. 本轮新增 baseline `V8__claim_base_liability.sql`（`claim.waybill_insurance_id` 可空，支持基础承运责任）。重启 8082 时 Flyway 自动执行；本轮已在当前库手工应用，重启时幂等执行。服务端 `evidencePhotos` 必填校验也需重启 8082 才加载。

### 13.1 短信通知矩阵

| 业务动作 | 模板码 | 接收人 | 参数 |
| --- | --- | --- | --- |
| 理赔提交 | `CLAIM_SUBMITTED_NOTICE` | 寄件人 | 运单号、理赔单号 |
| 理赔审核通过 | `CLAIM_APPROVED_NOTICE` | 寄件人 | 运单号、核定赔付金额 |
| 理赔赔付 | `CLAIM_PAID_NOTICE` | 寄件人 | 运单号、赔付金额、赔付单号 |
| 理赔驳回 | `CLAIM_REJECTED_NOTICE` | 寄件人 | 运单号、驳回原因 |
| 揽收核验 | `PICKUP_NOTICE` | 寄件人 | 运单号 |
| 派送失败 | `DELIVERY_FAIL_NOTICE` | 收件人；退回派送为寄件人 | 运单号 |
| 退回签收 | `RETURN_SIGN_NOTICE` | 寄件人 | 运单号 |
| 支付成功 | `PAY_SUCCESS_NOTICE` | 付款人 | 运费金额、支付单号 |
| 退款成功 | `REFUND_DONE_NOTICE` | 付款人 | 退款金额、退款单号 |

- 以上短信都在业务事务提交后发送（`afterCommit`），事务回滚不发；只在首次成功分支发送，重复支付回调、重复退款事件、重复赔付调用不重发。
- 短信失败只记日志，不影响揽收、派送、理赔、支付与退款结果；8084 未启动时业务照常成功。
- pbox 适配：特殊发送方由 `PBOX_API_CODE` 识别，请求体不再传 `senderPhone`/`messageType`；业务分组为 `AUTH/认证`、`LOGISTICS/物流`、`PAYMENT/支付`、`CLAIM/理赔`。pbox 需至少执行 V5 迁移（`business_code`、`business_name`），否则分组标签不会落库。
- 模板写在 `SmsTemplate` 枚举，新增或改文案必须重启 8084 才生效。
- 核对发送记录：

```sql
SELECT sms_record_id, template_code, target_phone, content, result, fail_reason, created_at
FROM fish_sms.sms_record
ORDER BY sms_record_id DESC
LIMIT 20;
```

`result=1` 成功、`2` 失败；失败时看 `fail_reason`，`target_phone` 为实际接收号。按模板排查可加 `WHERE template_code=''CLAIM_PAID_NOTICE''`。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('M-034',1,'步骤','步骤','- 所有服务的 `/xxx/internal/**` 请求必须带请求头 `X-Internal-Token`，值取 `FISH_INTERNAL_TOKEN`，未配置时默认 `fish-internal-dev`。
- `a_run_env/auth.env`、`logistics.env`、`payment.env`、`sms.env` 必须配置同一个值；改值后需重启 8081/8082/8083/8084。
- 服务间调用由各服务 RestClient 默认头自动携带；手工 curl 与脚本需显式传入。
- 手工 curl 调试示例：

```powershell
curl -X POST http://localhost:8082/logistics/internal/waybills/payment-timeout `
  -H "Content-Type: application/json" -H "X-Internal-Token: fish-internal-dev" `
  -d ''{"waybillId":"<id>"}''
```

- `.ai/脚本/` 下调用内部接口的脚本已支持 `-InternalToken`，默认值与上面一致。
- 管理台工具页不再直连内部接口，改走 `/logistics/workbench/tools/**`，需管理员登录并写审计。
- 直接访问 `/workbench/*.html` 与无后缀页面一样先校验 `wb_refresh` Cookie，未登录跳 `/workbench/login.html`。
- 退款完成与到付超时事件由 payment 投递到 `/logistics/internal/waybills/refund-done`、`/collect-timeout`；手工补投时除业务 JSON 外还需带 `X-Internal-Token`。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('M-035',1,'步骤','步骤','- 每次 `/auth/refresh` 成功会轮换 refresh token，并在 `Set-Cookie` 返回新值；旧值 60 秒宽限后失效。
- App 会解析 `Set-Cookie` 并写回本地账号与冷启动镜像；工作台由服务端转发 Cookie。
- 会话绝对上限 30 天（`auth_session.absolute_expire_at`），到期后必须重新登录。
- 旧版本 App 不保存轮换后的 refresh，升级后才能正常静默续期。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('M-036',1,'步骤','步骤','前提：`a_run_env/payment.env` 中 `ALIPAY_ENABLED=true`，`ALIPAY_APP_ID`、`ALIPAY_PRIVATE_KEY`、`ALIPAY_PUBLIC_KEY` 已配置；`ALIPAY_NOTIFY_URL` 为空是正常配置，本流程不依赖异步回调。

1. App 下单后进入收银台，点「沙箱支付」：后端 `POST /payment/orders/{paymentId}/app-pay` 返回签名订单串，App 用支付宝 SDK 拉起沙箱。
2. 付款完成回到 App：SDK 返回 `resultStatus=9000` 后自动调用 `POST /payment/orders/{paymentId}/sync` 主动查单入账。
3. 沙箱网关偶发 504 时，后端已自动重试一次；仍失败会提示渠道错误，点「立即支付/查询」再查一次即可。
4. 用户取消或未完成支付时，页面保留 precreate 二维码作为兜底；也可切「模拟支付」立即入账。
5. 答辩现场若支付宝网络不稳定，直接改用「模拟支付」完成主流程，不影响运单、交接、签收演示。

已实测：`app-pay` 返回 200 签名订单串；`sync` 未支付时返回 200 且状态保持待支付；`close` 正常关单；网关 504 会自动重试。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('M-037',1,'步骤','步骤','1. 手机连 USB 并确认 `adb devices` 显示设备；scrcpy 启动后可直接用同一 adb。
2. 启动 8081–8084，App「连接服务」填电脑局域网 IP（如 `http://192.168.1.9:8081`），登录演示账号 `13606666666 / 123456`。
3. 截图：`adb shell screencap -p /sdcard/s.png`，再 `adb pull /sdcard/s.png "答辩演示\截图\<名称>_1260x2800.png"`。
4. PC 工作台用管理员登录 `http://localhost:8082/workbench/`，浏览器窗口 1600×900 截图，文件名 `<名称>_1600x900.jpg`。
5. 生成：在临时目录 `npm install pptxgenjs`、`python -m pip install python-pptx defusedxml Pillow`，运行 `node build_deck.js` 输出根目录 `答辩演示-飞鱼速递.pptx`。
6. 校验：`python <pptx技能目录>/scripts/validate_layout.py 答辩演示-飞鱼速递.pptx`，要求 `Issues: 0`；再用 PowerPoint 逐页导出 PNG 目检。
7. 截图结束后关闭临时服务，复核 8081–8084 端口释放。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('M-038',1,'步骤','步骤','1. 管理员登录工作台，`GET /logistics/workbench/sites/{siteCode}/stored-waybills` 取未封单分组。
2. `GET /logistics/workbench/handover-resources` 按 `resourceSiteIds` 选同网点司机与车辆，`POST /logistics/workbench/sites/{siteCode}/handovers` 封单。
3. 用所选司机账号（密码 `123456`）逐票 `POST /logistics/handover/{id}/load`，再 `depart`、`arrive`；到达后自动入站并复位资源。
4. `POST /logistics/workbench/sites/{siteCode}/delivery-tasks` 生成派送任务；已有任务则查列表，不重复生成。
5. 取任务详情 `courierPhone` 登录快递员，`POST /logistics/staff/delivery-tasks/{id}/start` 后 `batch-deliver`；返回 `signed/skipped/failed`。
6. 复核 `stored-waybills` 未封单数与 `delivery-plan` 的 `totalItems` 均为 0。
7. 退回件会按路由产生下一站待交接，需继续处理时重复第 1–3 步，最后一站生成派送任务并退回签收。

### 18.1 封单资源数量

封单按「下一跳线路」逐条分配资源：每条线路各需一名**归属起点网点**的司机和一辆**当前位置在起点网点**的车辆，同批次不重复；缺任一项整批不提交。

- 示例：HZ-ZZ 同时有待封 `ZL-HZ-ZZ-GS`、`ZL-HZ-ZZ-XH`、`GX-HZ-XM` 三条线路，需要 3 名 HZ-ZZ 司机 + 3 辆 HZ-ZZ 车。
- 2026-12-13 补齐：司机 `张伟 / 17104743170 / KD-00000029`（内部发凭证后 App 入职，密码 `123456`）；车辆 `浙A78901`（工作台新增，归属与当前位置均为 HZ-ZZ）。
- 只补司机不补车，会继续报「没有当前位置在本网点的可用车辆」。

### 18.2 派送流程修复（2026-12-13）

- 失败票不再卡死任务：所有清单项都有结果（签收/投递失败/异常跳过）时任务自动完成；App 在所有票已处理但任务未完成时直接调用结束任务。
- 异常/待取消票在开始派送或一键派送时标记「异常跳过」（`result=3`），不再整单拒绝，也不会在已完成任务里留下待处理项。
- 收件码错码不再长时间挂起：校验在运单行锁之前完成，错码立即返回并提示剩余次数；连续 5 次锁定 30 分钟。
- 收件码锁定重置：工作台「系统工具 → 重置收件码锁定」，输入运单号即可清空错误次数与锁定。
- 短信改为线程池异步发送；App 开始/一键派送读超时 60 秒、签收 30 秒。
- 收件码输入自动去掉空格并把全角数字转半角。
- 生效需重启 8082 并重新安装 App。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('M-039',1,'步骤','步骤','```powershell
.\.ai\脚本\初始化演示账号.ps1
```

调用 `POST /auth/internal/accounts`，不经过短信验证码与密码复杂度校验；手机号已存在时幂等返回，可重复执行。

补全账号资料并注册司机（需 8081、8082 已启动）：

```powershell
.\.ai\脚本\补全账号资料并注册司机.ps1
```

脚本为全部演示账号补昵称/性别/生日/邮箱，并给 `13292197692`、`13803304779` 签发司机凭证、入职为 `3 司机`；可重复执行，已是员工时跳过。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('M-040',1,'步骤','步骤','统一密码：`123456`

| 手机号 | accountId | 姓名 | 计划归属网点 |
| --- | --- | --- | --- |
| 15837000028 | `e80dcf76-1f68-4731-8c13-78b0c0d1dbdf` | 杨浚铠 | `HZ-XH` 杭州西湖营业网点 |
| 13070606769 | `20adf20e-b0e0-496e-b012-cb3656f53a93` | 杨建国 | `HZ-ZZ` 杭州转运中心 |
| 16123395854 | `2e9121da-ee02-4c61-a400-6fd549233c45` | 陈圣浩 | `XM-ZZ` 厦门转运中心 |
| 18773448720 | `222106f2-acef-4c41-a209-0b2ccde5c97f` | 陈桂芬 | `XM-SM` 厦门思明营业网点 |
| 17401035107 | `98249298-7f24-4f04-bd63-ab8fbd47ee42` | — | 备用 |
| 19093910593 | `4cca61c6-7f15-4bca-bec8-0e8e941c894c` | — | 备用 |
| 16363841835 | `d03debec-8c1c-49fa-9f9b-adfc1745fe99` | — | 备用 |
| 14799249291 | `622bff59-07fb-4584-8474-1446e5075097` | — | 备用 |
| 15154442620 | `e4898f99-a371-497d-84c1-a2a13017fbe2` | — | 备用 |
| 13803304779 | `25710695-df0e-4116-a2a7-3ba7357c599d` | — | 备用 |
| 17104743170 | `45fffc2c-d14c-45f0-99f9-7599371676fb` | — | 备用 |
| 14775749437 | `aa328dc8-a0e1-4071-ab18-c53aba432a0a` | — | 备用 |
| 19599441540 | `8b525194-4e24-43dd-b20c-8e21348dafb7` | — | 备用 |
| 13292197692 | `9f137ccb-d33b-4e3f-b2bc-d851ccb21a2d` | — | 备用 |

初始化结果：14 个全部创建成功，`roles=[1]`，密码 `123456` 已实测可登录。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('M-041',1,'步骤','步骤','| 手机号 | 凭证码 | 归属网点 | 状态 |
| --- | --- | --- | --- |
| 15837000028 | `HDL23LKKUZVP` | `HZ-XH` | 已使用，工号 `KD-00000001` |
| 13070606769 | `W2EEMGCNK7U8` | `HZ-ZZ` | 已使用，工号 `KD-00000002` |
| 16123395854 | `M3U7BPML9YGN` | `XM-ZZ` | 已使用，工号 `KD-00000003` |
| 18773448720 | `B4QLAQZVNZ9Z` | `XM-SM` | 已使用，工号 `KD-00000004` |

有效期 7 天（至 2026-11-19）。凭证使用后立即失效，重复提交返回 409 `ALREADY_STAFF`。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('M-042',1,'步骤','步骤','| 工号 | 姓名 | 手机号 | 岗位 | 归属网点 |
| --- | --- | --- | --- | --- |
| `KD-00000001` | 杨浚铠 | 15837000028 | 1 快递员 | `HZ-XH` |
| `KD-00000002` | 杨建国 | 13070606769 | 1 快递员 | `HZ-ZZ` |
| `KD-00000003` | 陈圣浩 | 16123395854 | 1 快递员 | `XM-ZZ` |
| `KD-00000004` | 陈桂芬 | 18773448720 | 1 快递员 | `XM-SM` |

四个账号的 `roles` 均为 `[1,2]`，覆盖杭州揽收 → 杭州转运 → 厦门转运 → 厦门派送签收全链路。

前 4 个账号补了姓名，可直接发证；其余 10 个 `real_name` 为空，发证会返回 422 `REAL_NAME_REQUIRED`，需先补姓名。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('M-043',1,'步骤','步骤','```text
初始化账号（本脚本）
  → 脚本发证：生成员工培训证明.ps1
  → App「我的 → 成为员工」入职（接口待实现）
```

员工入职接口完成后，前 4 个账号按上表网点入职，即可覆盖「杭州揽收 → 杭州转运 → 厦门转运 → 厦门派送签收」全链路。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('M-044',1,'步骤','步骤','脚本：`.ai\脚本\批量注册账号并新增快递员.ps1`

- 63 个手机号全部注册成功：原有 26 个幂等返回，新增 37 个；新账号统一密码 `123456`，已存在账号密码不变。
- 给现有 4 名快递员所在网点各新增 3 名快递员，当前每网点 4 名在职快递员。
- 新快递员姓名为占位名「快递员01」…「快递员12」，后续可在账号资料中修改。

| 工号 | 姓名 | 手机号 | 归属网点 |
| --- | --- | --- | --- |
| `KD-00000017` | 快递员01 | 15232083340 | `HZ-XH` 杭州西湖营业网点 |
| `KD-00000018` | 快递员02 | 15548307876 | `HZ-XH` 杭州西湖营业网点 |
| `KD-00000019` | 快递员03 | 15615641606 | `HZ-XH` 杭州西湖营业网点 |
| `KD-00000020` | 快递员04 | 15668956331 | `HZ-GS` 杭州拱墅营业网点 |
| `KD-00000021` | 快递员05 | 15806389624 | `HZ-GS` 杭州拱墅营业网点 |
| `KD-00000022` | 快递员06 | 15826775180 | `HZ-GS` 杭州拱墅营业网点 |
| `KD-00000023` | 快递员07 | 17634001489 | `XM-HL` 厦门湖里营业网点 |
| `KD-00000024` | 快递员08 | 17652641055 | `XM-HL` 厦门湖里营业网点 |
| `KD-00000025` | 快递员09 | 17653285563 | `XM-HL` 厦门湖里营业网点 |
| `KD-00000026` | 快递员10 | 18056798175 | `XM-SM` 厦门思明营业网点 |
| `KD-00000027` | 快递员11 | 18128517396 | `XM-SM` 厦门思明营业网点 |
| `KD-00000028` | 快递员12 | 18674308569 | `XM-SM` 厦门思明营业网点 |

校验结果：`fish_auth.auth_account` 中 63 个号码全部存在；`HZ-XH / HZ-GS / XM-HL / XM-SM` 各 4 名在职快递员；12 个新账号角色均为 `收寄用户/物流员工`。

注：§2.2 旧表中的 `HZ-ZZ` / `XM-ZZ` 是历史计划归属，当前实际归属以本节和 `logistics_staff` 为准。

### 4.1 昵称规则

员工 `auth_user_profile.nickname` 统一为员工姓名（如「王强」「快递员01」），不再写网点名；App 账号切换列表主行显示昵称，副行显示「手机号 · 网点 · 身份」。昵称由 `.ai\脚本\批量设置员工昵称.ps1` 维护。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('R-001',1,'正文','正文','');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('R-001',2,'已裁决口径','已裁决口径','### 用户资料

- `auth_user_profile` 与 `auth_account` 1:1，`auth_account_id` 唯一；业务库只引用 `auth_account_id`，**不得引用 `auth_user_profile_id`**。
- 资料行在**注册时同事务插入**，字段全部为 NULL；不在首次填写时懒创建，避免并发 upsert 与「资料不存在」分支。
- `real_name` 是姓名权威；业务表当前态（`logistics_staff.staff_name`、`logistics_site.leader_name`）是它的副本，历史凭证（`waybill_trace.operator_name` 等）永不更新。
- 申请成为员工前必须 `real_name` 非空，由物流服务调内部资料接口校验，不信任客户端提交的姓名。
- `gender` 只定义真实枚举，未知交给 NULL，不用 0 表示未知。
- `email` 只记录，不验证，不要求唯一。
- `avatar_url` 只存 URL，头像上传能力后置，当前占位。
- **实名认证不做**：`verified` 字段删除，不再占位；整项进搁置 G-01。`real_name` 是用户自填值，不代表已核验身份。

### 角色

- 员工权限角色使用现有 `auth_role_id=2`，不新增 `4 员工`。
- `auth_role.role_name` 由「物流人员」改为「物流员工」，`role_id=2` 不变；所有引用只认码值，不认名称。
- 权限角色只回答「能不能进员工端、能不能执行物流作业」；岗位差异由 `logistics_staff.staff_role` 表达，两者不混用。
- 快递员、客服、司机统一持有 `2 物流员工`；驿站管理员是 `3`，保持独立。
- 授予/撤销接口幂等：授予时角色已存在返回 200，撤销时角色不存在返回 200，Outbox 重试永不失败。

### 跨库同步

- auth 侧新增 `auth_outbox`，用于把资料变更推送给业务库，避免业务快照永久滞后。
- 变更事件少，直接投递具体值，不做「发事件 + 业务回查」两段式。
- 事件类型：`1姓名变更`、`2手机号变更`；值用 `old_value`/`new_value` 通用列，与其他 Outbox 保持同一结构风格。
- 消费方按 `auth_account_id` 直接 UPDATE，重复投递无副作用，不需要消费位点表。
- 姓名变更需要同步两处：`logistics_staff.staff_name`，以及按 `logistics_staff_id` 同步 `logistics_site.leader_name`。
- 手机号变更同步 `logistics_staff.staff_phone`。

### 接口

- 用户侧：`GET /auth/profile`、`PUT /auth/profile`。
- 服务侧：`GET /auth/internal/profile/{authAccountId}`、`POST /auth/internal/roles/grant`、`DELETE /auth/internal/roles/revoke`。
- 内部接口鉴权机制未定，先保留 `/auth/internal/**` 前缀，鉴权放待办。
- 内部资料接口同时返回 `auth_account.status`，供物流服务在入职核验时判断账号是否可用。
- 手机号变更接口 `PUT /auth/phone` 属于规划中：改手机号需要旧凭证验证 + 新手机号验证码；未实现前 `auth_outbox.event_type=2` 不会被触发。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('R-001',3,'auth_user_profile','auth_user_profile','```sql
CREATE TABLE auth_user_profile (
  auth_user_profile_id CHAR(36)     NOT NULL COMMENT ''资料主键 UUID；业务侧不引用此 ID'',
  auth_account_id      CHAR(36)     NOT NULL COMMENT ''→ auth_account.auth_account_id，1:1'',
  real_name            VARCHAR(32)  NULL     COMMENT ''真实姓名；申请成为员工前必须补齐'',
  nickname             VARCHAR(32)  NULL     COMMENT ''昵称，App 展示用'',
  avatar_url           VARCHAR(255) NULL     COMMENT ''头像地址；上传能力后置，当前只存 URL'',
  gender               TINYINT UNSIGNED NULL COMMENT ''1男 2女；NULL 表示未填写'',
  birthday             DATE         NULL     COMMENT ''生日'',
  email                VARCHAR(64)  NULL     COMMENT ''邮箱，只记录不验证'',
  created_at           DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at           DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (auth_user_profile_id),
  UNIQUE KEY uk_auth_account (auth_account_id),
  CONSTRAINT fk_profile_account FOREIGN KEY (auth_account_id) REFERENCES auth_account (auth_account_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci
  ROW_FORMAT=DYNAMIC COMMENT=''用户基本信息表'';
```

只允许更新 `real_name`、`nickname`、`avatar_url`、`gender`、`birthday`、`email`；手机号在 `auth_account`，走独立接口。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('R-001',4,'auth_outbox','auth_outbox','```sql
CREATE TABLE auth_outbox (
  auth_outbox_id  BIGINT UNSIGNED  NOT NULL AUTO_INCREMENT COMMENT ''事件主键，自增'',
  target_service  TINYINT UNSIGNED NOT NULL COMMENT ''目标服务：2物流；服务码全库统一'',
  event_type      TINYINT UNSIGNED NOT NULL COMMENT ''本表独立事件词表：1姓名变更 2手机号变更；不与 event_outbox、payment_outbox 共用'',
  auth_account_id CHAR(36)         NOT NULL COMMENT ''主体账号 → auth_account.auth_account_id'',
  old_value       VARCHAR(64)      NULL     COMMENT ''变更前的值'',
  new_value       VARCHAR(64)      NULL     COMMENT ''变更后的值；空串表示清空'',
  status          TINYINT          NOT NULL DEFAULT 1 COMMENT ''1待投递 2已投递 3待重试 4已放弃'',
  retry_count     TINYINT UNSIGNED NOT NULL DEFAULT 0 COMMENT ''已重试次数'',
  next_retry_at   DATETIME         NULL     COMMENT ''下次重试时间；待投递为 NULL'',
  last_error      VARCHAR(255)     NULL     COMMENT ''最近一次失败原因'',
  created_at      DATETIME         NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at      DATETIME         NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (auth_outbox_id),
  KEY idx_status_next (status, next_retry_at),
  KEY idx_account (auth_account_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci
  ROW_FORMAT=DYNAMIC COMMENT=''认证服务事件投递表（Outbox）'';
```');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('R-001',5,'接口清单','接口清单','| 接口 | 方法 | 鉴权 | 说明 |
| --- | --- | --- | --- |
| `/auth/profile` | GET | 用户令牌 | 读自己的资料 |
| `/auth/profile` | PUT | 用户令牌 | 全量更新自己的资料 |
| `/auth/internal/profile/{authAccountId}` | GET | 待定（待办） | 返回资料与账号状态，供物流服务入职核验与姓名快照 |
| `/auth/internal/roles/grant` | POST | 待定（待办） | 授予角色，已存在返回 200 |
| `/auth/internal/roles/revoke` | DELETE | 待定（待办） | 撤销角色，不存在返回 200 |
| `/auth/phone` | PUT | 规划中 | 改手机号：旧凭证验证 + 新手机号验证码 |');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('R-001',6,'迁移计划','迁移计划','**V4：collation 统一（必须先做）**

1. 删除 5 个外键：`fk_ar_account`、`fk_ar_role`、`fk_pwd_account`、`fk_session_account`、`fk_log_account`。
2. 六张表逐张 `CONVERT TO CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci`。
3. 重建 5 个外键（同 V3 的约束名）。

**V5：结构**

1. 建 `auth_user_profile`（含 `fk_profile_account`）；此时两端已是 `general_ci`，外键可建。
2. 建 `auth_outbox`。
3. `UPDATE auth_role SET role_name=''物流员工'' WHERE auth_role_id=2;`
4. 回填存量账号资料行：

```sql
INSERT INTO auth_user_profile (auth_user_profile_id, auth_account_id)
SELECT UUID(), a.auth_account_id
FROM auth_account a
WHERE NOT EXISTS (
  SELECT 1 FROM auth_user_profile p WHERE p.auth_account_id = a.auth_account_id
);
```

5. 改 `RegisterService`：注册事务内第四条 INSERT，插入空资料行。

顺序不能颠倒：V1 建表时未显式写 `COLLATE`，`auth_account.auth_account_id` 默认是 `utf8mb4_0900_ai_ci`；若先建 `general_ci` 的外键，MySQL 8 报 3780。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('R-001',7,'未决事项','未决事项','统一见 `待办/auth-server待办.md` 的「设计未决」小节。本文件只保留已裁决口径与表结构。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('R-002',1,'正文','正文','');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('R-002',2,'1 结论','1 结论','当前界面「能用但潦草」的根因不是缺少组件，而是**缺少统一约束**：

- App 与管理台各用一套蓝色（App `#1677FF`，管理台 `#2563EB`），不像一个产品。
- 圆角、间距、字号随手取值：管理台圆角出现 9/10/14/16，间距出现 13/14/18。
- 状态表达靠彩色文字或实心色块，运单页状态多时互相打架。
- 空态、加载态、错误提示没有统一形态。
- 表单与详情页信息密度高，但缺少层级：标题、正文、辅助信息视觉权重接近。

方向：**清爽蓝白**。白底 + `#2563EB` 主色 + 12px 圆角卡片 + 1px 浅描边；彩色只留给状态与关键数字。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('R-002',3,'2 设计令牌（审核用）','2 设计令牌（审核用）','| 类别 | 取值 |
| --- | --- |
| 主色 | `#2563EB`（hover `#1D4ED8`，pressed `#1E40AF`） |
| 主色浅底 | `#EFF6FF` / 选中 `#DBEAFE` |
| 成功 / 警告 / 危险 | `#16A34A` / `#F59E0B` / `#EF4444`（文字分别用 700 档） |
| 退回 | `#6D28D9` + `#EDE9FE` |
| 文字 | 主 `#0F172A` / 次 `#475569` / 弱 `#64748B` |
| 描边 / 页面底 | `#E2E8F0` / App `#F5F7FA`、后台 `#F1F5F9` |
| 字号 | 金额 28/34，标题 20/26，区块 16/22，正文 14/22，说明 12/18，标签 11/14 |
| 间距 | 4 的倍数，常用 8/12/16/24；页面边距 App 16、后台 24 |
| 圆角 | 卡片 12，输入/按钮 10，标签 6 |
| 阴影 | L1 `0 1px 2px rgba(15,23,42,.06)`；L2 `0 4px 12px rgba(15,23,42,.08)` |

完整规范见 [UI设计规范.html](UI设计规范.html)，页面效果见 [UI原型-关键页面.html](UI原型-关键页面.html)。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('R-002',4,'3 全局改造（先做，影响所有页面）','3 全局改造（先做，影响所有页面）','| 项 | 现状 | 改法 | 涉及文件 |
| --- | --- | --- | --- |
| 色板统一 | App 与管理台两套蓝 | 统一为 `#2563EB` 体系，新增语义色 | `app/src/main/res/values/colors.xml`、`static/workbench/assets/workbench.css` |
| 字号与间距 | 散落硬编码 | 抽 `dimens.xml` 与 CSS 变量，禁止页面内写魔法数 | `values/dimens.xml`（新增）、`workbench.css` |
| 主题 | 默认 Material 主题 | 定义 `FishTheme` 的按钮、输入框、卡片默认样式 | `values/themes.xml`、`values/styles.xml` |
| 状态标签 | 各页自行拼色 | 统一 `status_tag` 样式与颜色映射 | `values/styles.xml`、`workbench.css` |
| 空态 | 文案各异，有的只有「暂无数据」 | 统一「图标 + 标题 + 说明 + 一个动作」 | 各 `activity_*.xml` / `fragment_*.xml` |
| 加载态 | 整页转圈 | 列表用骨架屏，按钮用内联 loading | 列表页与提交按钮 |');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('R-002',5,'4 App 逐页清单','4 App 逐页清单','| 页面 | 主要问题 | 改法 | 文件 |
| --- | --- | --- | --- |
| 首页 | 地图与表单割裂，寄件入口不够突出 | 顶部问候 + 白卡「寄/收」压住渐变下沿；进行中订单卡显示状态与运单号 | `fragment_home.xml` |
| 登录 | 表单平、层级弱；服务器入口与账号入口挤在一起 | 已改为「切换已登录账号」+ 常驻服务器入口；再规范输入框与主按钮高度 48 | `activity_login.xml` |
| 已登录账号 | 行内信息多，当前账号标识弱 | 头像色块 + 昵称/职业 + 手机号；当前账号打勾，过期置灰 | `activity_saved_accounts.xml`、`item_account_switch.xml` |
| 下单 | 字段堆叠，合计不突出 | 地址卡（中间交换）→ 物品卡 → 保障 chip → 底部固定结算条 | `activity_order_create.xml` |
| 收银台 | 渠道卡与金额层级弱 | 金额 28 号居中；渠道卡单选；主按钮固定底部 | `activity_payment.xml` |
| 订单列表 | Tab 与卡片层级平 | Tab 下划线加粗；卡片首行状态右对齐、运单号等宽 | `fragment_orders.xml`、`item_waybill.xml` |
| 运单详情 | 状态区与轨迹都偏平 | 顶部沉浸式状态区 + 四步进度；异常时换浅红条 | `activity_waybill_detail.xml`、`item_trace.xml` |
| 地址簿/编辑 | 表单朴素 | 统一输入框、默认标记、删除危险态 | `activity_address_book.xml`、`item_address.xml`、`activity_address_edit.xml` |
| 理赔申请/列表 | 类型选择与金额不突出 | 类型 chip、金额大字、凭证缩略图网格 | `activity_claim_apply.xml`、`activity_claim_list.xml` |
| 员工物流 | 三个入口平铺，任务无优先级 | 顶部 KPI + 扫码主按钮；任务按超时排序并显示倒计时 | `fragment_staff_pickup.xml`、`fragment_staff_handover.xml`、`item_staff_*` |
| 交接单详情 | 装车/发车按钮层级不清 | 进度条 + 主操作固定底部；到达后隐藏输入区 | `activity_staff_handover_detail.xml` |
| 我的 | 入口是网格，缺少分组 | 头部 + 数据摘要 + 分组列表（行高 56） | `fragment_profile.xml` |
| 账号中心 | 列表长，操作入口在底部难找 | 当前账号置顶；添加/连接服务/退出分组 | `activity_account_center.xml` |');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('R-002',6,'5 管理台逐页清单','5 管理台逐页清单','| 页面 | 主要问题 | 改法 | 文件 |
| --- | --- | --- | --- |
| 全局 | 圆角/间距/字号混用；表格密度偏高 | 收敛 token；表格 13px、行高 44、hover `#F8FAFC` | `workbench.css` |
| 登录 | 与后台视觉不统一 | 白卡居中、主色按钮、错误提示统一 | `login.html` |
| 概览 | 指标卡平铺 | Bento：主 KPI 2 列 + 趋势 8 列 + 待办 4 列 | `index.html` |
| 网点作业 | 信息密度过高 | 左网点列表 + 右线路卡片；推荐网点高亮 | `operation.html` |
| 交接单 | 筛选与表格挤 | 顶部筛选条 36 高；超时行标红 | `handovers.html` |
| 员工/车辆 | 表格与操作按钮拥挤 | 主操作按钮 32 高；危险操作二次确认 | `staff.html`、`vehicles.html` |
| 线路/运费/保障/字典 | 表单弹窗样式旧 | 统一弹窗宽度、字段间距、底部按钮 | `lines.html`、`pricing.html`、`insurance.html`、`dicts.html` |
| 运单监管/理赔 | 详情信息无分组 | 详情抽屉分组：基础/金额/轨迹/凭证 | `waybills.html`、`claims.html` |
| 审计日志 | 纯表格 | 增加动作类型标签与时间列等宽 | `audit.html` |
| 系统工具 | 卡片并列但说明弱 | 每张卡加一句风险说明与二次确认 | `tools.html` |');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('R-002',7,'6 实施顺序','6 实施顺序','1. **第一批（全局）**：色板、字号、间距、圆角、主题、状态标签。改完不重排页面也能立刻统一观感。
2. **第二批（高频页）**：首页、登录、下单、订单列表、运单详情、员工物流。
3. **第三批（管理台）**：概览、网点作业、交接单；再补其余页面。
4. 每批完成后编译 + 真机截图对照，逐页验收。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('R-002',8,'7 验收清单','7 验收清单','- [ ] App 与管理台主色一致，状态色映射一致。
- [ ] 所有卡片圆角 12、描边 1px；不再出现 9/14/16 混用。
- [ ] 正文对比度 ≥ 4.5:1；`#94A3B8` 不再用于正文。
- [ ] 运单号、金额、时间使用等宽数字。
- [ ] 空态均有下一步动作，不再出现裸「暂无数据」。
- [ ] 列表加载用骨架屏；提交按钮有 loading 态。
- [ ] 一屏最多一个实心主按钮。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('R-002',9,'8 风险与待确认','8 风险与待确认','- 是否引入统一字体文件（如思源黑体）会增加包体；默认先用系统字体。
- 首页地图占比是否压缩，需要产品确认。
- 管理台是否保留现有原生 HTML 技术栈，不引入前端框架。
- 本次只出草稿，不改代码；审核通过后再开实施轮。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('R-003',1,'正文','正文','');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('R-003',2,'已裁决口径','已裁决口径','- 短信服务独立微服务，库 `fish_sms`，所有微服务共用的基础设施。
- 服务间调用统一服务码：`1认证 2物流 3支付 4短信`；短信服务只做服务端，`source_service` 记录调用方。
- **文案进代码，不建模板表**：模板以枚举常量维护，改动必须发版并过代码评审，禁止在线修改。
- 渠道为 fish-pbox 的 `POST /sms/send-api`，`content` 为自由文本，由本服务渲染后传入。
- 幂等键 `request_id` 由调用方生成，重复请求撞唯一键时**返回已有记录的结果**（包括失败），不重复下发。失败后调用方要重试必须换新 `request_id`。
- 发送记录 append-only，只增不改。
- **敏感内容脱敏**：`LOGIN_CODE` 的验证码在落库前替换为 `******`；`PAY_REMIND` 的支付链接只保留域名与短码，不存完整 `pay_token`。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('R-003',3,'模板枚举','模板枚举','| 模板码 | messageType | 正文（含占位符） |
| --- | --- | --- |
| `LOGIN_CODE` | CODE | 验证码提醒：尊敬的用户，您正在使用验证码登录，验证码为 {1} |
| `PAY_REMIND` | NOTICE | 您的到付快件 {1} 应付 {2} 元，请在 {3} 前完成支付：{4} |
| `PAY_REMIND_FINAL` | NOTICE | 您的到付快件 {1} 应付 {2} 元，已逾期，请联系快递员处理 |
| `ARREARS_REMIND` | NOTICE | 您的快件 {1} 退回运费 {2} 元尚未支付，请及时结清：{3} |
| `ARRIVAL_NOTICE` | NOTICE | 您的快件 {1} 已到达 {2}，请及时领取 |

签名前缀 `【飞鱼速递】` 由代码统一拼接，不写入模板正文。

`PAY_REMIND_FINAL` 专用于第 6 次催付（第 48 小时）：此时 `expire_at` 已到，链接必然失效，因此不带链接。

`ARREARS_REMIND` 用于退回运费欠费的第 1/3/7 天催收，链接指向结清入口。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('R-003',4,'sms_record','sms_record','```sql
CREATE TABLE sms_record (
  sms_record_id   BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT ''发送记录主键，自增'',
  request_id      CHAR(36)        NOT NULL COMMENT ''调用方生成的幂等号，唯一'',
  template_code   VARCHAR(32)     NOT NULL COMMENT ''模板码，对应代码枚举，如 PAY_REMIND'',
  target_phone    VARCHAR(20)     NOT NULL COMMENT ''接收手机号'',
  content         VARCHAR(600)    NOT NULL COMMENT ''渲染后的完整文案（敏感内容已脱敏），发送时快照'',
  source_service  TINYINT UNSIGNED NOT NULL COMMENT ''调用方：1认证 2物流 3支付；服务码全库统一'',
  biz_type        TINYINT UNSIGNED NULL COMMENT ''业务类型，沿用全库统一词表；短信服务不解释'',
  biz_id          CHAR(36)        NULL     COMMENT ''调用方业务主键'',
  result          TINYINT UNSIGNED NOT NULL COMMENT ''1成功 2失败'',
  fail_reason     VARCHAR(128)    NULL     COMMENT ''失败原因，不含 apiCode'',
  created_at      DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT ''发送时间，即时发送无需另设 sent_at'',

  PRIMARY KEY (sms_record_id),
  UNIQUE KEY uk_request (request_id),
  KEY idx_phone_time (target_phone, created_at),
  KEY idx_biz (biz_type, biz_id),
  KEY idx_template_time (template_code, created_at),
  KEY idx_source_time (source_service, created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci
  ROW_FORMAT=DYNAMIC COMMENT=''短信发送记录表（append-only）'';
```');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('R-003',5,'设计说明','设计说明','- `template_code` 不是外键，只是码值，对应代码枚举 `SmsTemplate`；数据库不保存文案，避免线上被改。
- `content` 存渲染后的全文（敏感内容已脱敏），模板以后改版，历史记录仍能还原当时发了什么。
- `fail_reason` 只存业务可读原因，`apiCode` 等凭证类字段不入库、不入日志。
- `biz_type` 沿用全库统一词表，短信服务不解释，仅用于按业务反查；新业务先扩词表再使用，不另立同名列词表。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('R-003',6,'未决事项','未决事项','统一见 `待办/快递业务待办.md` 的「设计未决」小节。本文件只保留已裁决口径与表结构。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('R-004',1,'正文','正文','');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('R-004',2,'已裁决口径','已裁决口径','### 分区

- 只做三档寄收关系：`1同城 2省内 3跨省`，不建静态区域表。
- 「同城/省内」是寄出地与寄达地的相对关系，不是区县的固有属性；静态 `adcode → 价格区` 映射表达不了，强行做只能变成「寄出省 × 寄达省」矩阵，毕业设计无收益。
- 未来要加偏远地区差异时，另补 `remote_area` 与附加费规则，不改现有三张表。

### 重量

- **不做体积重**。所有快递件按小物件处理，`waybill.item_weight` 就是下单时用户填写的计费重量。
- 不引入长宽高、`chargeable_weight`。体积重整块的业务流程（揽收复核、多退少补）成本远高于收益。
- 计费重量按续重单位向上进位：不足一个 `extra_unit` 按一个计。

### 规则

- 规则只增不改：改价时停用旧行、插入新行，运单存当时的规则 ID，永远能还原费率。
- 同一 `freight_relation_id` 只允许一条 `enabled=1`，由应用层保证，数据库无法用普通唯一索引表达。
- 保价规则全局只有一条 `enabled=1`，全国统一费率，不分区。
- 金额统一 `ROUND_HALF_UP` 保留 2 位。

### 计费归属

- 计费接口放物流服务：`POST /logistics/price/quote`，下单时调用，返回三项金额与两个规则 ID。
- 运单只存金额快照与规则 ID，不存计算过程；规则 ID 是来源指针，不是过程。

### 默认值

- 保价费率 `0.0050`（0.5%），最低 1 元，最高申报价值不限。
- 示例运费：同城 首重 1kg / 8 元、续重 0.5kg / 2 元；省内 10 / 3；跨省 12 / 5。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('R-004',3,'寄收关系判定','寄收关系判定','`adcode` 前 2 位为省、前 4 位为市：

| 关系 | 判定 |
| --- | --- |
| 1 同城 | 前 4 位相同 |
| 1 同城（直辖市） | 前 2 位相同且属于 11/12/31/50 |
| 2 省内 | 前 2 位相同，前 4 位不同 |
| 3 跨省 | 前 2 位不同 |

省直辖县（如济源 419001）按省内处理。判定在代码中完成，不落表。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('R-004',4,'freight_relation','freight_relation','```sql
CREATE TABLE freight_relation (
  freight_relation_id TINYINT UNSIGNED NOT NULL COMMENT ''关系码，固定枚举，非自增'',
  relation_name       VARCHAR(32)      NOT NULL COMMENT ''关系名，如「同城」「省内」「跨省」'',
  PRIMARY KEY (freight_relation_id),
  UNIQUE KEY uk_relation_name (relation_name)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci
  ROW_FORMAT=DYNAMIC COMMENT=''寄收关系字典表'';
```

| 码 | 关系 |
| --- | --- |
| 1 | 同城 |
| 2 | 省内 |
| 3 | 跨省 |');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('R-004',5,'price_rule','price_rule','```sql
CREATE TABLE price_rule (
  price_rule_id       BIGINT UNSIGNED  NOT NULL AUTO_INCREMENT COMMENT ''规则主键，自增；改价新建一条，不 UPDATE 历史行'',
  freight_relation_id TINYINT UNSIGNED NOT NULL COMMENT ''→ freight_relation.freight_relation_id'',
  first_weight        DECIMAL(10,3)    NOT NULL COMMENT ''首重重量 kg，如 1.000'',
  first_price         DECIMAL(10,2)    NOT NULL COMMENT ''首重价格 元'',
  extra_unit          DECIMAL(10,3)    NOT NULL COMMENT ''续重单位 kg，如 0.500'',
  extra_price         DECIMAL(10,2)    NOT NULL COMMENT ''每续重单位价格 元'',
  enabled             TINYINT          NOT NULL DEFAULT 1 COMMENT ''1启用 0停用；同一关系只允许一条启用'',
  created_at          DATETIME         NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at          DATETIME         NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (price_rule_id),
  KEY idx_relation_enabled (freight_relation_id, enabled)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci
  ROW_FORMAT=DYNAMIC COMMENT=''运费规则表'';
```');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('R-004',6,'insurance_rule','insurance_rule','```sql
CREATE TABLE insurance_rule (
  insurance_rule_id  BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT ''规则主键，自增；改价新建一条'',
  rate               DECIMAL(6,4)    NOT NULL COMMENT ''保价费率，如 0.0050 表示 0.5%'',
  min_fee            DECIMAL(10,2)   NOT NULL COMMENT ''最低保价费 元'',
  max_declared_value DECIMAL(10,2)   NULL     COMMENT ''最高申报价值 元；NULL 表示不限'',
  enabled            TINYINT         NOT NULL DEFAULT 1 COMMENT ''1启用 0停用；全局只允许一条启用'',
  created_at         DATETIME         NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at         DATETIME         NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (insurance_rule_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci
  ROW_FORMAT=DYNAMIC COMMENT=''保价规则表'';
```');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('R-004',7,'计费流程','计费流程','```
① 校验 sender_adcode、receiver_adcode 非空
② 按前 2/4 位判定 freight_relation_id
③ 取该关系下 enabled=1 的 price_rule；没有则拒绝下单
④ 若 weight <= first_weight：freight = first_price
   否则：units = ceil((weight - first_weight) / extra_unit)
         freight = first_price + units * extra_price
⑤ declared_value > 0 时：
   insured = max(declared_value * rate, min_fee)，insurance_rule_id = 当前启用规则
   否则 insured = 0，insurance_rule_id = NULL
⑥ total = freight + insured，三项均 ROUND_HALF_UP 到分
⑦ 运单写入 freight_amount、insured_fee、total_amount、price_rule_id、insurance_rule_id
```');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('R-004',8,'算例','算例','同城规则：首重 1kg / 8 元，续重 0.5kg / 2 元。

| 重量 | 计算 | 运费 |
| --- | --- | --- |
| 0.8kg | 未超首重 | 8.00 |
| 1.0kg | 等于首重 | 8.00 |
| 1.2kg | 超 0.2kg，进位 1 个 0.5kg | 10.00 |
| 2.3kg | 超 1.3kg，进位 3 个 0.5kg | 14.00 |

保价 1000 元、费率 0.5%、最低 1 元：`max(5, 1) = 5.00`。总额 19.00。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('R-004',9,'接口','接口','`POST /logistics/price/quote`

```
入参：sender_adcode、receiver_adcode、item_weight、declared_value（可空）
出参：freight_relation_id、price_rule_id、insurance_rule_id、
      freight_amount、insured_fee、total_amount
```

接口只做试算，不落库；下单时再调用一次并以落库结果为准。两次调用之间规则可能改价，以下单时的结果为准。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('R-004',10,'未决事项','未决事项','统一见 `待办/快递业务待办.md` 的「设计未决」小节。本文件只保留已裁决口径与表结构。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('R-005',1,'正文','正文','');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('R-005',2,'1 交付物','1 交付物','| 文件 | 说明 |
| --- | --- |
| `.ai/草稿/论文/论文初稿.md` | 全文合并稿，706 行，**17819 个汉字** |
| `202341054027-屈志飞-毕业论文.doc` | Word 兼容 HTML 文稿，h1 10 / h2 18 / h3 43 / 图 17 / 表 9 |
| `.ai/草稿/论文/figs/*.svg` | 图 3.1—3.5 矢量图，5 张，XML 校验通过 |
| `.ai/草稿/论文/ch00—ch99` | 分章源文件，可单独修改后重新合并 |');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('R-005',3,'2 字数核对','2 字数核对','| 项 | 要求 | 实际 | 结论 |
| --- | --- | --- | --- |
| 全文 | 毕业设计 ≥ 1 万字 | 17819 汉字 | 通过 |
| 中文摘要 | ≤ 300 字、不分段 | 293 字、单段 | 通过 |
| 英文摘要 | ≤ 250 实词 | 141 实词 | 通过 |
| 关键词 | 3—6 个 | 中英各 5 个 | 通过 |
| 参考文献 | ≥ 15 篇 / 近 5 年 ≥ 10 / 英文 ≥ 2 | 18 / 15 / 5 | 通过 |
| 开题报告 | 1000—1500 字 | 约 4000 字 | 超上限，待导师确认是否卡字数 |');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('R-005',4,'3 结构完整性（8 项）','3 结构完整性（8 项）','| # | 检查项 | 结论 |
| --- | --- | --- |
| 1 | 封面信息与选题上报题目一致 | 待人工（封面由学院统一印发） |
| 2 | 诚信书已签署 | 待人工 |
| 3 | 中文摘要 ≤300 字、不分段、无引用、四要素齐全 | 通过 |
| 4 | 英文摘要与中文对应、全英文标点 | 通过 |
| 5 | 关键词中英文各 3—6 个且顺序对应 | 通过 |
| 6 | 目录只列两级、标题与正文一致、页码准确 | 目录需在 Word 中生成，标记待人工 |
| 7 | 正文含引言、各章、结论，每章另起页 | 通过（每章 1 级标题另起页） |
| 8 | 参考文献齐全、正文全部有引用 | 通过（[1]—[18] 全覆盖，20 处标注） |');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('R-005',5,'4 排版一致性（10 项）','4 排版一致性（10 项）','| # | 检查项 | 结论 |
| --- | --- | --- |
| 1 | 页边距与页眉页脚距离 | 已在样式中设定 上 2.5 / 下 2 / 左 3 / 右 2 cm，页眉 1.5、页脚 1.75，待 Word 中确认 |
| 2 | 三级标题字体字号 | 章 4 号黑体居中、节 4 号黑体左起、小节小 4 号黑体，已设定 |
| 3 | 章节编号用「第 1 章」 | 通过（全文无「第一章」） |
| 4 | 图题在下、表题在上，编号按章连续 | 通过（图 3.1—3.5、4.1—4.12；表 3.1—3.3、4.1、5.1—5.5，无跳缺） |
| 5 | 图文互相引用 | 通过（17 处「如图 X.X 所示」、9 处「如表 X.X 所示」） |
| 6 | 表格为可编辑表格，跨页拆续表 | 表格为 Word 表格，跨页拆分待人工 |
| 7 | 代码为文本且带上线框阴影 | 通过（6 处，灰色底纹 + 上下边框） |
| 8 | 公式编号右对齐 | 全文无公式，不适用 |
| 9 | 结论、致谢无插图无引用 | 通过 |
| 10 | 页码前置罗马、正文从 1 重编 | 待人工（Word 保存故障，当前 .doc 无页码） |');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('R-005',6,'5 内容质量（6 项）','5 内容质量（6 项）','| # | 检查项 | 结论 |
| --- | --- | --- |
| 1 | 第 2 章说明「为什么选它」而非罗列 | 通过（每项技术均给选型理由与替代方案对比） |
| 2 | 第 3 章 ER 图与库表一一对应 | 部分（ER 图覆盖 16 个核心实体，非 52 张全量，需在正文说明「受篇幅限制只列核心实体」） |
| 3 | 第 4 章按功能结构图逐模块展开，截图有说明 | 通过（16 个子节，12 张图，无图子节给出界面要素文字描述） |
| 4 | 第 5 章有测试环境、方法、用例与结果 | 通过（表 5.1—5.5，41 通过 / 0 失败 / 3 缺陷 / 5 阻塞） |
| 5 | 结论指出存在问题与改进方向 | 通过（三项不足：未压测、未验证多端并发、路径优化未展开） |
| 6 | 全文无「我们」「我」等口语化表述 | 通过（命中 0） |');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('R-005',7,'6 口径待确认','6 口径待确认','| # | 事项 | 说明 |
| --- | --- | --- |
| 1 | 指导教师姓名 | 开题报告「朱宁」、中期表「朱圳鑫」、选题表「朱圳鑫 / 郭剑平」三处不一致 |
| 2 | 表数口径 | 建表脚本 52 张，其中 `insurance_rule` 已被 baseline V2 删除，在线 51 张；文中沿用 52 张口径 |
| 3 | 运单状态取值 | 运输阶段仅 1/2/3/10/4/5，装车与发车由交接单状态与轨迹动作表达，未虚构状态码 |
| 4 | 图 3.5 ER 图范围 | 只画 16 个核心实体，建议答辩时口头说明 |');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('R-005',8,'7 下一步','7 下一步','见 `agent/docs 待办条目（T-001~T-060）论文待办.md`。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('R-006',1,'正文','正文','- 日期：2026-12-07
- 范围：工作台 `server8082-logistics/.../static/workbench/` 与 App `app/` 中派送/揽收相关页面
- 性质：一次性调研草稿，供后续 OPT-WEB / OPT-APP 使用；不修改业务代码
- 结论先行：两端功能闭环已经完整，问题集中在“信息说不清、状态看不出、失败当空态、操作找不到”，而不是缺功能。优先做低成本的一致性修复，不建议在毕设阶段引入地图、实时推送、真实 OCR 等重资产能力。

---');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('R-006',2,'1. 调研范围与来源列表','1. 调研范围与来源列表','### 1.1 已读前端文件

工作台：

- `server8082-logistics/src/main/resources/static/workbench/operation.html`
- `server8082-logistics/src/main/resources/static/workbench/assets/delivery-task-view.js`
- `server8082-logistics/src/main/resources/static/workbench/assets/mock-delivery.js`
- `server8082-logistics/src/main/resources/static/workbench/assets/workbench.css`

App：

- `app/src/main/res/layout/fragment_staff_pickup.xml`
- `app/src/main/res/layout/item_staff_pickup.xml`
- `app/src/main/res/layout/item_staff_delivery_task.xml`
- `app/src/main/res/layout/activity_staff_delivery_task.xml`
- `app/src/main/res/layout/item_delivery_task_item.xml`
- `app/src/main/res/layout/dialog_delivery_sign.xml`
- `app/src/main/res/layout/dialog_pickup_verify.xml`
- `app/src/main/res/layout/fragment_orders.xml`
- `app/src/main/res/layout/fragment_staff_handover.xml`
- `app/src/main/java/com/feseis/fish/ui/staff/StaffPickupFragment.java`
- `app/src/main/java/com/feseis/fish/ui/staff/StaffPickupAdapter.java`
- `app/src/main/java/com/feseis/fish/ui/staff/StaffDeliveryTaskAdapter.java`
- `app/src/main/java/com/feseis/fish/ui/staff/StaffDeliveryTaskActivity.java`
- `app/src/main/java/com/feseis/fish/ui/staff/DeliveryTaskItemAdapter.java`
- `app/src/main/res/values/colors.xml`、`dimens.xml`、`strings.xml`

### 1.2 来源列表（12 组，共 13 个页面，均于 2026-12-07 核验可访问）

| # | 来源 | URL | 本次用途 |
| --- | --- | --- | --- |
| S1 | Material Design 3 — Lists | https://m3.material.io/components/lists/guidelines | 列表可扫读、元素位置一致、主/次操作层级 |
| S2 | Material Design 3 — Cards | https://m3.material.io/components/cards/guidelines | 任务卡信息层级、整卡作为主操作区 |
| S3 | Material Design 3 — Badges | https://m3.material.io/components/badges/guidelines | 数量/状态徽标语义与可读性 |
| S4 | Material Design 3 — Progress indicators | https://m3.material.io/components/progress-indicators/guidelines | 确定/不确定进度的使用场景 |
| S5 | Material Design 3 — Bottom sheets | https://m3.material.io/components/bottom-sheets/guidelines | 移动端动作菜单与表单承载 |
| S6 | Material Design 3 — Designing: Structure | https://m3.material.io/foundations/designing/structure | 48dp 触控目标、层级、重要操作位置 |
| S7 | Material Design — Empty states / Errors | https://m1.material.io/patterns/empty-states.html；https://m1.material.io/patterns/errors.html | 空态与错误态区分、错误需给可执行动作 |
| S8 | MDN — Color contrast | https://developer.mozilla.org/en-US/docs/Web/Accessibility/Understanding_WCAG/Perceivable/Color_contrast | 正文 4.5:1、大字/图形 3:1 |
| S9 | Ant Design — 字体（中文） | https://ant.design/docs/spec/font-cn | 中文正文 14/22、字阶控制在 3–5 种 |
| S10 | DoorDash Dasher — How to Accept an Offer | https://help.doordash.com/en-us/dashers/article/how-to-accept-an-order | 司机端任务卡前置信息、批量 offer、明确接受动作 |
| S11 | Koder.ai — Logistics tracking web app | https://koder.ai/blog/create-logistics-web-app-track-deliveries-drivers-routes | 调度台“一眼可读”、异常面板、迟到风险、批量操作 |
| S12 | UX Patterns — Code confirmation | https://uxpatterns.dev/patterns/forms/code-confirmation | 验证码自动填充、数字键盘、48×48 触控框 |

---');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('R-006',3,'2. 当前前端的主要问题','2. 当前前端的主要问题','### 2.1 工作台（`operation.html` + `delivery-task-view.js` + `workbench.css`）

**P-W1 同一组数字在多处重复，层级被拉平。**
`renderSiteSummary()` 输出 4 个全局 KPI（`operation.html:301-323`），网点卡片再放 4 个徽标（`343-363`），进入详情后又有 5 项汇总条（`509-522`）、3 个页签徽标（`49-59`、`488-490`）、派送候选总数（`787-792`）。同一“待派送”概念在 KPI、网点卡、汇总条、候选总数、页签里各出现一次，用户需要自己判断哪个是准的。

**P-W2 派送任务用 9 列表格承载，窄屏只能横向滚动，进度只有“3/5”文本。**
表头 9 列（`delivery-task-view.js:22-26`），行内 8 个信息列 + 操作列（`35-55`）；进度只输出 `signedItems/totalItems` 文本（`29-33`），没有图形进度；表格 `font-size:13px`、行高 44px（`workbench.css:174-175`）。与 S1/S4 要求的“可扫读 + 进度可感知”有差距。

**P-W3 任务状态只有文字徽标，颜色语义弱且与 App 不一致。**
`statusBadge()` 对 0/1/2/3 分别用 `warn/ok/默认/灰`（`delivery-task-view.js:8-14`），但“已完成”使用默认灰底，和“未知”几乎同视觉；投递失败另用 `danger`（`16-20`）。App 端同一状态全部是蓝色（见 2.2 P-A4），两端对“待派送/派送中/已完成/已作废”没有共享的状态令牌。

**P-W4 5 秒自动刷新会全量重绘，容易吞焦点，且没有刷新中反馈。**
定时器每 5 秒调用 `loadDetail(true)` / 列表加载（`operation.html:977-1002`），渲染时直接重写 `innerHTML`（`451-474`、`554-605`）；只保护了 `INPUT/SELECT/TEXTAREA` 焦点（`664-667`），按钮、可展开区域、文本选择仍可能被重绘打断。页面上仅有“更新于 HH:mm:ss”（`427`），刷新瞬间没有加载提示。

**P-W5 加载失败、空数据、加载中三种状态混在同一块 `.empty` 样式里。**
`loadSites` 失败写“加载失败”（`284`），`loadDetail` 失败写表格空行（`430-431`），交接单/派送任务失败同样写空行（`648-649`、`834-835`）；加载中 tbody 是空白。失败没有“重试”按钮，用户只能再点顶部刷新。S7 明确要求错误态给出可执行动作，并与空态区分。

**P-W6 筛选交互不统一：网点搜索实时生效，交接单/派送任务必须点“查询”。**
`siteSearch` 绑定 `input` 实时过滤（`926`），交接单和派送任务要提交表单（`930-936`、`954-960`）；关键字框没有清除按钮，也没有回车提示。同一个页面两套心智模型。

**P-W7 关键小字对比度不足。**
按 WCAG 公式实测（S8）：

- `.muted` `#64748B` 在页面底 `#F1F5F9` 上 = **4.34:1**，低于正文 4.5:1；工作台多处 12–13px muted 文字直接落在页面底色上（`workbench.css:30`、`213`）。
- `.badge.danger` `#DC2626` 在 `#FEE2E2` 上 = **3.95:1**，低于 12px 文字所需的 4.5:1（`workbench.css:190`）。
- `.badge.warn` 4.51:1、`.badge.ok` 4.57:1 属于“刚过线”，字号再小或亮度变化就会失守。

**P-W8 派送候选区只告诉“哪个区县多少票”，不告诉“会怎么分、分给谁、是否均衡”。**
候选 chip 只渲染区县、首次/重派数量（`operation.html:768-809`）；真正的分配结果藏在“自动规划结果”弹层（`delivery-task-view.js:166-213`），且只列区县/票数/快递员，没有每人票数条、没有“重派/超时”风险提示。对照 S11，调度台应“一眼可读、异常前置”。

### 2.2 App（`StaffPickupFragment` + `StaffDeliveryTaskActivity` + 布局）

**P-A1 加载失败被渲染成“暂无数据”，快递员会误判为没有任务。**
`load()` 失败时执行 `renderEmpty()`（`StaffPickupFragment.java:664-692`，失败分支 `673-679`），`renderEmpty()` 根据模式显示“暂无待揽收/暂无待派送/暂无退回签收”（`694-712`）；派送和退回签收两条加载链路同样如此（`743-792`）。Toast 2 秒后消失，页面留下一个“没有任务”的假象。这是本轮最需要修的交互问题。

**P-A2 三个模式的计数初始为 0，未切换前显示的是假数字。**
`pickupCount/deliveryCount/returnCount` 初值 0（`82-84`），`updateModeLabels()` 把 0 直接写进按钮文案（`721-735`）；只有进入对应模式才加载真实数量（`743-792`）。首屏会显示“待派送 (0)”，与后端实际任务数不一致。

**P-A3 搜索只过滤“已加载到内存”的数据，跨页搜索会给出假“无结果”。**
`onSearchChanged()` 调 adapter 的本地 `filter()`（`714-719`）；`StaffPickupAdapter` 只遍历 `allItems`（已加载页，`StaffPickupAdapter.java:55-88`），派送 adapter 同理（`StaffDeliveryTaskAdapter.java:48-84`）。待揽收是分页 20 条 + 上拉加载（`StaffPickupFragment.java:65`、`164-177`），未加载页里的运单永远搜不到。

**P-A4 一键揽收藏在“待揽收”页签的 2 秒 5 连击里，既不可发现，又和切换模式冲突。**
`onPickupTabTapped()` 统计 2 秒内点击次数（`StaffPickupFragment.java:255-283`）。用户想把页签点回待揽收时，如果手速快，可能触发批量揽收确认框。S11 支持“批量操作”，但前提是入口可见、动作明确。

**P-A5 派送任务状态无颜色差异；清单结果文字对比度不足。**
任务卡状态 TextView 固定 `textColor="@color/fish_primary"`（`item_staff_delivery_task.xml:35-48`），适配器只设置文字（`StaffDeliveryTaskAdapter.java:96-110`），所以待派送/派送中/已完成/已作废都是同一个蓝色标签。清单结果文字用 `fish_success` `#16A34A` / `fish_error` `#EF4444`，背景是 `bg_status_tag` 的 `fish_primary_soft` `#EFF6FF`（`DeliveryTaskItemAdapter.java:75-87`、`drawable/bg_status_tag.xml`），实测 **3.03:1 / 3.46:1**，均低于 11sp 文字所需的 4.5:1。改 `fish_success_text` `#15803D` 后为 4.61:1，可过线。

**P-A6 清单行整卡可点，但没有“可操作”暗示；签收/失败入口藏在底部弹层，执行后也缺少下一步引导。**
清单行没有按钮、箭头或“待处理”操作区（`item_delivery_task_item.xml`），只在右上角放 11sp 结果标签；点击整卡后弹出 bottom sheet（`StaffDeliveryTaskActivity.java:276-314`）。签收成功后只刷新一行 + Toast（`386-401`），不会自动定位下一票，也不显示“还剩 N 票”。

**P-A7 签收/核验表单没有用上 OTP 的自动填充与键盘最佳实践，触控目标也偏小。**
两个验证码输入框只设了 `inputType="number"`、`maxLength=6`（`dialog_delivery_sign.xml:12-25`、`dialog_pickup_verify.xml:37-51`），没有 `autofillHints`、没有 `imeOptions=actionDone`、没有 helper text 说明 6 位；hint 只有“收件码（6 位数字）”（`strings.xml:296`）。返回键和模式切换按钮高度只有 40dp（`activity_staff_delivery_task.xml:16-24`、`fragment_staff_pickup.xml:19-47`），低于 M3 的 48dp 建议（S6）。

**P-A8 任务卡缺少时间与“先做哪单”的信息，详情页执行动作也没有过程反馈。**
任务卡只有任务号、状态、区县、快递员、票数、进度（`item_staff_delivery_task.xml:25-101`），没有创建/开始时间、待处理票数、失败票数、超时/重派提示。详情页底部按钮从“开始派送”切到“结束任务”（`StaffDeliveryTaskActivity.java:178-194`），点击后仅禁用按钮（`214-235`、`250-274`），没有“提交中…”或完成后的签收/失败汇总。

**P-A9 空态样式不统一，且中文小字偏小。**
订单页空态有图标 + 文案（`fragment_orders.xml:42-66`），人员揽收/交接空态只有一行灰字（`fragment_staff_pickup.xml:87-104`、`fragment_staff_handover.xml:14-29`），详情页清单空态也只有一行字（`activity_staff_delivery_task.xml:144-152`）。状态/结果标签普遍 11sp（`item_staff_delivery_task.xml:48`、`item_delivery_task_item.xml:56`、`item_staff_pickup.xml:38`），中文在 11sp 下辨识成本偏高。

---');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('R-006',4,'3. 优化建议（15 条）','3. 优化建议（15 条）','> 收益/成本均按“毕设当前阶段、现有代码结构”评估：高 = 一次改动明显改善、低 = 半天内可完成。

### 3.1 工作台

| # | 问题 | 建议 | 来源 | 影响页面/文件 | 收益/成本 |
| --- | --- | --- | --- | --- | --- |
| W1 | 加载中、失败、空数据共用 `.empty`，失败无重试 | 为网点列表、详情、交接单、派送任务分别提供三态：加载中显示 3–5 行骨架或“加载中…”；失败显示错误原因 + “重试”按钮；空数据才显示“暂无”。重试按钮复用现有 load 函数 | S7、S4 | `operation.html`（`loadSites/loadDetail/loadSiteHandovers/loadDeliveryTasks`，284、430-435、647-653、833-839） | 高/低 |
| W2 | KPI、网点徽标、汇总条、页签重复展示同一批数字 | 收敛为三级：全局 KPI 只留“网点总数/有货网点/待交接/待派送”；网点卡只留“待交接/待派送”两个徽标；详情页汇总条只显示当前页签相关的 3 项，其余数字并入页签徽标。删除重复的“已封单/在途”卡面徽标或降为页签内信息 | S1、S2、S11 | `operation.html:301-323`、`343-363`、`509-522`、`49-59`、`488-490` | 高/中 |
| W3 | 派送任务 9 列表格，进度只有文本 | 桌面保留表格但固定 6 列：任务号、区县、快递员、进度、状态、操作；创建/开始/完成时间移入详情；进度改为 60–80px 线性进度条 + “3/5”文本；状态按 待派送=warn、派送中=primary、已完成=success、已作废=gray 统一语义色 | S1、S2、S3、S4 | `delivery-task-view.js:22-55`、`workbench.css:174-175` | 高/中 |
| W4 | 5 秒全量重绘，吞焦点/选择态，无刷新反馈 | 自动刷新间隔调到 10–15 秒；只更新数字、状态和进度节点，不重写整段 `innerHTML`；刷新时在“更新于”旁显示不确定进度点或“刷新中…”；焦点保护扩展到 button、details、可编辑区域 | S4、S7 | `operation.html:977-1002`、`451-474`、`554-605` | 中/中 |
| W5 | 候选区只有区县与票数，规划结果不可预判 | 候选 chip 增加“预计 N 张任务 / 可分配 M 名快递员”；按票数降序；“重派”用 warning；规划弹层增加每人票数条与“最重/最轻”对比，并在确认按钮旁提示“共 N 票 / M 人”；超时或无人可派的线路用 danger 标记 | S11、S10 | `operation.html:768-809`、`850-885`；`delivery-task-view.js:166-213` | 高/中 |
| W6 | 网点搜索实时、其余筛选要提交，关键字无清除 | 统一为 250–300ms 防抖的输入即筛，或统一保留“查询”按钮但让网点搜索也走同一模式；关键字框加“清除”按钮，回车即查询；筛选条件变化后用一行文字说明当前过滤条件 | S11、S1 | `operation.html:926`、`930-936`、`954-960` | 中/低 |
| W7 | `.muted` 4.34:1、`.badge.danger` 3.95:1，12–13px 小字多 | 将页面级 muted 文字改用 `#475569`（白底 7.58:1）或把 `--muted` 调到 `#5B6B80` 以上；danger 徽标文字改用 `#B91C1C` 或加深底色；为 12px 以下文字规定专用色，不再直接复用 `--muted` | S8、S9 | `workbench.css:30`、`180-190`、`213` | 高/低 |

### 3.2 App

| # | 问题 | 建议 | 来源 | 影响页面/文件 | 收益/成本 |
| --- | --- | --- | --- | --- | --- |
| A1 | 加载失败显示成“暂无任务” | 引入 `LOADING / EMPTY / ERROR / CONTENT` 四态；失败时保留上次数据并在顶部显示错误条 + “重试”，无数据时才显示空态；空态文案区分“真的没有”和“加载失败” | S7 | `StaffPickupFragment.java:664-718`、`743-792`；`fragment_staff_pickup.xml:87-104` | 高/低 |
| A2 | 模式按钮计数初始为 0，未切换即显示假数字 | 首屏并发请求三种模式的轻量计数（或让列表接口返回 total），未加载时显示“—”而不是 0；切换模式后只更新对应计数；计数与列表空态保持一致 | S3、S10 | `StaffPickupFragment.java:82-84`、`721-735`、`743-792` | 高/中 |
| A3 | 搜索只过滤已加载页，跨页会假“无结果” | 二选一：搜索框文案明确“搜索已加载任务”；或把关键字传给服务端做全量搜索（待揽收分页场景优先）。本地过滤时在结果区提示“仅在已加载 N 条中搜索” | S1、S11 | `StaffPickupFragment.java:714-719`；`StaffPickupAdapter.java:55-88`；`StaffDeliveryTaskAdapter.java:48-84` | 高/中 |
| A4 | 一键揽收藏在 2 秒 5 连击里，易误触且不可发现 | 改为显式入口：列表右上角或模式栏旁的“一键揽收”按钮，点击后二次确认，执行中显示进度，完成显示“成功 N / 失败 M”结果页或可关闭的结果条；移除连击手势 | S5、S11 | `StaffPickupFragment.java:255-283`；`fragment_staff_pickup.xml` | 高/低 |
| A5 | 任务状态全部蓝色；清单结果文字对比度不足；11sp 中文偏小 | 为四种任务状态建立语义色/图标；清单结果改用 `fish_success_text` / `fish_error_text`（实测 4.61:1 过线）或改中性底；状态/结果标签字号提到 12sp，正文次要信息不小于 12sp | S3、S8、S9 | `item_staff_delivery_task.xml:35-48`；`item_delivery_task_item.xml:45-56`；`DeliveryTaskItemAdapter.java:75-87`；`colors.xml` | 高/低 |
| A6 | 清单行没有操作暗示；签收/失败入口藏在弹层；执行后无下一步 | 待处理行右侧增加“签收”文字按钮或 chevron，已处理行弱化；保留整卡点击；签收成功后自动滚动到下一票待处理项，并在顶部显示“剩余 N 票”；完成时展示签收/失败汇总，而不是只弹 Toast | S1、S4、S10 | `item_delivery_task_item.xml`；`StaffDeliveryTaskActivity.java:178-194`、`276-314`、`386-401` | 高/中 |
| A7 | 验证码输入无自动填充/键盘动作；返回键与模式按钮仅 40dp | 两个验证码框加 `android:autofillHints="smsOTPCode"`（或运行时 `setAutofillHints(View.AUTOFILL_HINT_SMS_OTP)`）、`imeOptions="actionDone"`，helper text 写明“6 位数字”；返回键 48×48dp，模式切换按钮高度 48dp，保持 8dp 间距 | S12、S6 | `dialog_delivery_sign.xml:12-25`；`dialog_pickup_verify.xml:37-51`；`activity_staff_delivery_task.xml:16-24`；`fragment_staff_pickup.xml:19-47` | 中/低 |
| A8 | 任务卡缺少时间/待处理/失败/超时信息，看不出先做哪单 | 卡片第二行增加“创建时间 / 开始时间”；票数拆成“待处理 N / 失败 M”；派送中且最早开始的排在前面，重派或超时用 warning 标记；详情页底部按钮点击后显示“提交中…”，完成后显示汇总 | S10、S11、S1 | `item_staff_delivery_task.xml:25-101`；`StaffDeliveryTaskAdapter.java:94-111`；`StaffDeliveryTaskActivity.java:214-274` | 高/中 |

---');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('R-006',5,'4. 优化优先级','4. 优化优先级','### 4.1 工作台

| 优先级 | 建议 | 理由 |
| --- | --- | --- |
| **P0** | W7、W1 | 对比度与“失败=空”是正确性问题：用户会把加载失败当成没有数据；改动集中在 CSS 和加载函数，成本最低 |
| **P1** | W2、W3、W5 | 直接决定调度员能否快速看懂“有多少、分给谁、做到哪”；改动集中在渲染函数，收益最高 |
| **P2** | W6、W4 | 交互一致性与刷新体验属于打磨项；W4 涉及局部更新，建议在 W3 稳定后再做 |

### 4.2 App

| 优先级 | 建议 | 理由 |
| --- | --- | --- |
| **P0** | A1、A2 | 两者都会让快递员看到错误事实（“没有任务”/“0 单”），影响出车决策，必须先修；A1 只改状态分支，A2 需要补计数来源 |
| **P1** | A5、A6、A3、A4 | 状态可读性、操作可发现性、搜索真实性和批量入口，直接影响一线使用效率；A5 成本极低，可并入 P0 一起做 |
| **P2** | A7、A8 | 表单与信息增强，价值高但不阻塞主流程；A8 需要后端补时间字段或前端已有字段确认后再做 |

### 4.3 两端共同项

- 建立一份共享状态语义表（待派送/派送中/已完成/已作废/已签收/投递失败），工作台与 App 使用同一组颜色与文案，避免“同状态不同色”。
- 建立一份共享空态/错误态组件规范：工作台用 `empty-state`，App 用统一 layout，至少包含“标题 + 说明 + 可选动作”。

---');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('R-006',6,'5. 适合与不适合当前毕业设计规模','5. 适合与不适合当前毕业设计规模','### 5.1 适合现在做（低成本、可演示、可写进论文）

- W1/W7/A1/A5：状态、对比度、空错态，属于“正确性 + 可达性”，改动小、答辩时容易讲清楚。
- W2/W3/W5/A2/A6：信息层级、进度可视、分配预览、操作闭环，能直接体现“调度台/司机端”的业务理解。
- W6/A3/A4/A7：筛选一致性、搜索范围说明、显式批量入口、验证码输入与触控尺寸，属于交互细节，工作量可控。
- 统一状态令牌与空态组件：适合作为“设计系统雏形”写进论文，但只做当前用到的 6–8 个状态，不铺大而全。

### 5.2 不建议当前做（投入大、与毕设规模不匹配）

- **地图选点、路线规划、实时导航、司机定位**：需要地图 SDK、定位权限、路径算法与配额，演示环境不稳定，且会稀释“业务闭环”主线。
- **WebSocket/FCM 实时推送、离线缓存与断网续传**：当前 5 秒轮询/下拉刷新已能演示；实时化会引入连接管理、重连、消息去重等大量非毕设重点。
- **真实 OCR 身份证核验、电子签名、拍照回执上传**：现在用 1 秒 Mock 核验即可表达流程；接第三方会带来密钥、费用、合规与失败重试问题。
- **拖拽排班、复杂运力预测、智能路径优化可视化**：算法与交互都重，答辩时难以讲清收益；保留“按区县 + 每人票数上限”的规则分配即可。
- **完整 WCAG 2.2 AA 认证、暗色模式、多语言、自定义插画库**：可以做对比度和触控尺寸的局部达标，但不建议做全量认证与主题体系。
- **大数据量虚拟滚动、服务端全文搜索、复杂图表看板**：毕设数据量小，当前分页 + 简单筛选足够；优先把状态和反馈做对。

### 5.3 建议的落地顺序

1. 先做 P0：W7 + W1 + A1 + A2（可与 A5 合并），一轮改完即可显著提升“可信度”。
2. 再做 P1 的 W2/W3/W5 与 A5/A6/A3/A4，形成“调度台看得懂、司机端点得到”的闭环。
3. 最后做 P2 的 W6/W4 与 A7/A8，作为体验打磨和论文中的“后续优化”章节。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('R-007',1,'正文','正文','');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('R-007',2,'已裁决口径','已裁决口径','### 身份与资料

- 一切认证走 auth：`auth_account`（身份）+ `auth_user_profile`（资料）+ `auth_account_role`（权限）。
- 员工必定来自已注册账号，`logistics_staff.auth_account_id` 唯一。
- `auth_user_profile` 与 `auth_account` 1:1，`auth_account_id` 唯一；业务库只引用 `auth_account_id`，**不得引用 `auth_user_profile_id`**。表结构见 `auth扩展草稿.md`。
- 姓名三层口径：`auth_user_profile.real_name` 为权威；业务表当前态（`logistics_staff.staff_name`、`logistics_site.leader_name`）由 auth 的 `auth_outbox` 变更事件同步；历史凭证（`waybill_trace.operator_name` 等）永不更新。
- 人名字段统一 `VARCHAR(32)`；操作主体名称（可能是人名或网点名）统一 `VARCHAR(64)`。
- 码值列统一 `TINYINT UNSIGNED`。

### 培训与凭证

- 快递员经手贵重物品，入职前必须由网点组织培训，培训合格才发凭证。
- 凭证核验绑定 `auth_account_id`，不绑手机号；手机号只作联系用途，换号不影响已发凭证。
- 凭证一次性、有有效期、可追溯发证人。
- 归属网点由培训记录决定，申请时不选网点，也不人工分配。
- **培训登记前置校验**：服务端先确认 `auth_account` 存在且 `status=1`，否则拒绝登记；因此流程固定为「注册 → 培训 → 凭证 → 申请」。
- **登记留痕**：`issued_by_staff_id` 记谁录入，`created_at` 记何时录入，构成「培训记录由谁在何时建立」的凭证。
- **核销留痕**：`voucher_used_at` 记何时被用掉；申请单侧 `staff_training_id` 反向引用，形成「一凭证对应一次有效申请」的追溯链。核销账号不单列——核验条件强制 `trainee_auth_account_id = 申请人`，存两份是恒等冗余。
- **核销即定案**：核销成功即视为审核通过，一个凭证最多对应一条成功申请单；核验或建单任一步失败，整笔事务回滚，凭证保持未使用。不设驳回路径，也不设 `staff_apply.staff_training_id` 唯一键。
- 完整链路可追溯：账号 → 培训记录（网点、发证人、时间）→ 凭证核销（时间、账号）→ 申请单 → 审核 → 员工记录。

### 入职与审核

- App 自助申请当前**只开放快递员**（揽收+派送）；客服与卡车司机走其他渠道，暂不开放。
- 申请提交后系统同步核验凭证，核验通过即写 `approval(status=2)`，无人工待审窗口；并在同一事务建员工记录。核验失败直接返回错误，不建任何记录。
- 审核人抽象为系统：`audit_operator_type=1`、`audit_operator_id=NULL`；以后若要人工复核，只把 `operator_type` 改成 2，结构不变。
- 审核指针单向：业务表不存 `approval_id`，从 `approval` 按 `(biz_type=3, biz_id=staff_apply_id)` 反查。
- 通过时按账存在性分两路：无员工记录则 INSERT 并生成工号；已有记录则复用原行，置 `enabled=1`、复位 `hired_at`、清空 `left_at`、更新网点与岗位，工号不变。
- 离职不删行，置 `enabled=0` 并写 `left_at`；离职与账号状态无关，员工仍是正常 App 用户。
- 离职时撤销 `auth_account_role` 的 `auth_role_id=2`（物流员工）。
- 权限与岗位分工：所有员工在 auth 侧统一持有 `2 物流员工` 权限角色，岗位差异只由 `staff_role` 表达；`auth_role` 的「物流员工」是权限角色，不等于 `staff_role=1快递员`。

### 工号

- 格式：`岗位前缀` + `-` + 8 位全局流水，如 `KD-00000001`。
- 前缀：`KD` 快递员、`KF` 客服、`SJ` 司机；全局统一流水，不按前缀分段。
- 唯一且不回收；转岗不换号，前缀退化为「入职岗位」标记，当前岗位永远看 `staff_role`。
- 工号不编码网点，网点归属由 `logistics_site_id` 表达。
- 审核通过时生成，不在申请时预分配。

### 跨库一致性

- 业务库为权威，对 auth 的授权/撤权、对支付服务的退款请求都通过 Outbox 异步投递，最终一致，非实时。
- Outbox 与业务写入在同一本地事务；投递必须幂等。
- `target_service` 使用全库统一服务码：1认证 2物流 3支付 4短信。
- 不做枚举镜像表；业务库需要的外部码值（如 `auth_role_id`）用 Java 常量表达。
- 反向同步：auth 侧的姓名、手机号变更通过 `auth_outbox` 推送到物流服务，消费时按 `auth_account_id` 直接 UPDATE `logistics_staff`；姓名变更再按 `logistics_staff_id` 同步 `logistics_site.leader_name`。事件结构见 `auth扩展草稿.md`。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('R-007',3,'logistics_staff','logistics_staff','```sql
CREATE TABLE logistics_staff (
  logistics_staff_id CHAR(36)    NOT NULL COMMENT ''人员主键 UUID；轨迹 operator_type=2 时作为 operator_id'',
  auth_account_id    CHAR(36)    NOT NULL COMMENT ''→ auth_account.auth_account_id；跨库只存值'',
  staff_no           VARCHAR(16) NOT NULL COMMENT ''工号：岗位前缀-8位全局流水，如 KD-00000001；唯一且不回收，转岗不改'',
  staff_name         VARCHAR(32) NOT NULL COMMENT ''姓名快照，入职时取自 auth_user_profile.real_name；由 auth_outbox 姓名变更事件同步'',
  staff_phone        VARCHAR(20) NOT NULL COMMENT ''手机号快照，入职时取自 auth_account.phone；由 auth_outbox 手机号变更事件同步'',
  staff_role         TINYINT UNSIGNED NOT NULL DEFAULT 1 COMMENT ''1快递员(揽收+派送) 2客服 3司机；当前实际只出现 1'',
  logistics_site_id  CHAR(36)    NOT NULL COMMENT ''归属网点 → logistics_site.logistics_site_id'',

  enabled    TINYINT  NOT NULL DEFAULT 1 COMMENT ''1在职 0离职；不删行，历史轨迹仍需渲染'',
  hired_at   DATETIME NOT NULL COMMENT ''当前雇佣段开始时间；重新入职时复位，历史见离职日志表'',
  left_at    DATETIME NULL     COMMENT ''离职时间；在职为 NULL，重新入职时清空'',

  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,

  PRIMARY KEY (logistics_staff_id),
  UNIQUE KEY uk_auth_account (auth_account_id),
  UNIQUE KEY uk_staff_no (staff_no),
  KEY idx_site_role (logistics_site_id, staff_role)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci
  ROW_FORMAT=DYNAMIC COMMENT=''物流人员表'';
```');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('R-007',4,'staff_training','staff_training','```sql
CREATE TABLE staff_training (
  staff_training_id       CHAR(36)    NOT NULL COMMENT ''培训记录主键 UUID'',
  staff_role              TINYINT UNSIGNED NOT NULL COMMENT ''凭证对应岗位：1快递员 2客服 3司机；无默认值，签发方必填'',
  logistics_site_id       CHAR(36)    NOT NULL COMMENT ''组织培训的网点 → logistics_site.logistics_site_id；也是入职后的归属网点'',
  trainee_auth_account_id CHAR(36)    NOT NULL COMMENT ''学员账号 → auth_account.auth_account_id；凭证核验依据'',
  trainee_name            VARCHAR(32) NOT NULL COMMENT ''姓名快照，发证时取自 auth_user_profile.real_name；由 auth_outbox 姓名变更事件同步'',
  trainee_phone           VARCHAR(20) NULL     COMMENT ''手机号快照，发证时取自 auth_account.phone'',

  trained_at              DATETIME    NOT NULL COMMENT ''培训完成时间'',
  result                  TINYINT UNSIGNED NOT NULL COMMENT ''1合格 2不合格'',
  voucher_code            VARCHAR(32) NULL     COMMENT ''培训凭证码，全局唯一；仅合格时生成，12 位字母数字'',
  voucher_expire_at       DATETIME    NULL     COMMENT ''凭证有效期；到期即失效，入职时置为当前时刻'',
  issued_by_staff_id      CHAR(36)    NULL     COMMENT ''发证人 → logistics_staff.logistics_staff_id；外部工具发证时为 NULL'',
  issued_by_staff_name    VARCHAR(32) NULL     COMMENT ''发证人姓名快照；外部工具发证时固定 System'',

  created_at              DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at              DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,

  PRIMARY KEY (staff_training_id),
  UNIQUE KEY uk_voucher (voucher_code),
  UNIQUE KEY uk_account_role (trainee_auth_account_id, staff_role),
  KEY idx_site_time (logistics_site_id, trained_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci
  ROW_FORMAT=DYNAMIC COMMENT=''网点培训与凭证表'';
```

核验条件：`voucher_code` 命中 + `voucher_expire_at > now()` + `trainee_auth_account_id = 申请人 auth_account_id` + `staff_role = apply_staff_role` + `result = 1`。不做核销：凭证只有「有效 / 失效」两种状态，入职成功后把 `voucher_expire_at` 置为当前时刻即失效。同一账号同一岗位只保留一条凭证，由 `uk_account_role` 保证；过期后重新激活的接口另行实现（见待办 `E-13`）。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('R-007',5,'staff_apply','staff_apply','```sql
CREATE TABLE staff_apply (
  staff_apply_id    CHAR(36)     NOT NULL COMMENT ''申请单主键 UUID'',
  auth_account_id    CHAR(36)     NOT NULL COMMENT ''申请人账号 → auth_account.auth_account_id'',
  staff_training_id CHAR(36)     NOT NULL COMMENT ''→ staff_training.staff_training_id；归属网点由培训记录决定'',
  apply_staff_role  TINYINT UNSIGNED NOT NULL DEFAULT 1 COMMENT ''申请岗位：当前只允许 1快递员(揽收+派送)；客服/司机预留'',
  apply_remark      VARCHAR(255) NULL     COMMENT ''申请人自述'',

  created_at        DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT ''申请时间'',
  updated_at        DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,

  PRIMARY KEY (staff_apply_id),
  KEY idx_account_time (auth_account_id, created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci
  ROW_FORMAT=DYNAMIC COMMENT=''员工入职申请表'';
```

审核关系不在此表存 `approval_id`，从 `approval` 侧按 `(biz_type=3, biz_id=staff_apply_id)` 反查。防重只靠凭证原子核销：同一凭证核销后不可再用，因此最多对应一条成功申请单。

核验、建单、建员工、写审核与事件在同一事务：校验有效期/归属账号/未核销/合格/账号 `status=1`/`real_name` 非空 → 原子核销凭证 → INSERT `staff_apply` → INSERT `approval(status=2)` → INSERT 或 UPDATE `logistics_staff` → INSERT `event_outbox`。任一环节失败整笔回滚，凭证保持未使用。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('R-007',6,'event_outbox','event_outbox','```sql
CREATE TABLE event_outbox (
  event_outbox_id BIGINT UNSIGNED  NOT NULL AUTO_INCREMENT COMMENT ''事件主键，自增'',
  target_service  TINYINT UNSIGNED NOT NULL COMMENT ''目标服务：1认证 3支付；服务码全库统一'',
  event_type      TINYINT UNSIGNED NOT NULL COMMENT ''本表独立事件词表：1授予角色 2撤销角色 3业务终止（关单+退款）；不与 payment_outbox 共用'',
  auth_account_id CHAR(36)         NULL     COMMENT ''目标账号 → auth_account.auth_account_id；仅 auth 事件填写'',
  auth_role_id    TINYINT UNSIGNED NULL     COMMENT ''目标角色码，对应 auth_role.auth_role_id；仅 auth 事件填写'',
  biz_type        TINYINT UNSIGNED NOT NULL COMMENT ''来源业务（全库统一词表）：1运单 2运单取消单 3员工入职申请单 4员工离职'',
  biz_id          CHAR(36)         NOT NULL COMMENT ''来源业务主键：biz_type=1 为 waybill_id，2 为 waybill_cancel_id，3 为 staff_apply_id，4 为 logistics_staff_id'',
  waybill_id      CHAR(36)         NULL     COMMENT ''关联运单 → waybill.waybill_id；业务终止事件（event_type=3）必填，供支付服务按 waybill_id 定位运单支付单'',
  status          TINYINT          NOT NULL DEFAULT 1 COMMENT ''1待投递 2已投递 3待重试 4已放弃'',
  retry_count     TINYINT UNSIGNED NOT NULL DEFAULT 0 COMMENT ''已重试次数'',
  next_retry_at   DATETIME         NULL     COMMENT ''下次重试时间；待投递为 NULL'',
  last_error      VARCHAR(255)     NULL     COMMENT ''最近一次失败原因'',
  created_at      DATETIME         NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at      DATETIME         NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (event_outbox_id),
  KEY idx_status_next (status, next_retry_at),
  KEY idx_biz (biz_type, biz_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci
  ROW_FORMAT=DYNAMIC COMMENT=''跨库事件投递表（Outbox）'';
```');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('R-007',7,'入职事务边界','入职事务边界','申请提交即审核，一个本地事务内：

```
① 校验员工身份：该账号已有 logistics_staff 记录 → 409 ALREADY_STAFF
② 校验凭证：voucher_code 命中、result=1、voucher_expire_at > now()、trainee_auth_account_id=申请人
③ 生成工号：staff_seq 取号，KD- + 8 位全局流水
④ INSERT logistics_staff（姓名/手机号取凭证快照，岗位与网点取凭证）
⑤ INSERT staff_apply（apply_staff_role = 凭证岗位）
⑥ INSERT approval (biz_type=3, biz_id=staff_apply_id, status=2, audit_operator_type=1, audited_at=now())
⑦ UPDATE staff_training SET voucher_expire_at=now()，使用即失效
⑧ 同步调 auth 授予 role_id=2，失败整笔回滚
⑨ INSERT event_outbox (target_service=1, event_type=1, auth_role_id=2, biz_type=3, biz_id=staff_apply_id)
COMMIT
```

任一环节失败整笔回滚。没有待审状态，也没有驳回回滚：`approval.status` 只会出现 2，保留 1/3/4 是为通用表结构与未来人工复核留位。

角色授予以同步调用为准，`event_outbox` 仅作审计与后续补偿；`⑨` 在投递器实现前不会被消费。

离职同理：`event_type=2`，语义为撤销角色；`biz_type=4`、`biz_id=logistics_staff_id`，`auth_account_id` 与 `auth_role_id` 照填。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('R-007',8,'未决事项','未决事项','统一见 `待办/快递业务待办.md` 与 `待办/auth-server待办.md` 的「设计未决」小节。本文件只保留已裁决口径与表结构。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('R-008',1,'正文','正文','');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('R-008',2,'1 环境','1 环境','| 项 | 值 |
| --- | --- |
| 后端 | auth 8081 / logistics 8082 / payment 8083 / sms 8084，全部启动成功 |
| 依赖 | MySQL 8.4、Redis、fish-pbox 8080 正常 |
| 手机 | `10AF8S3HBT004HB`，App 版本 1.0（含未提交的登录页改动） |
| 服务地址 | `http://192.168.1.7:8081`（App 内已更新） |
| 数据备份 | `a_run_env/backup/20261203_202116/all_fish.sql` |
| 进程 PID | 8081=32424、8082=3032、8083=38624、8084=39392 |');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('R-008',3,'2 结果汇总','2 结果汇总','| 结果 | 数量 |
| --- | --- |
| 通过 | 41 |
| 失败 | 0 |
| 部分通过 / 有缺陷 | 3 |
| 阻塞未测 | 5 |');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('R-008',4,'3 主链闭环（全部通过）','3 主链闭环（全部通过）','测试单：`FF261203000007`，寄件 330106 杭州西湖 → 收件 350203 厦门思明，标准保障 ¥8。

| 编号 | 用例 | 实际结果 | 证据 |
| --- | --- | --- | --- |
| M-01 | 登录页新布局 | 无内嵌账号列表；显示「服务器：192.168.1.7 · 点击修改」 | App 实测 |
| M-02 | 已登录账号页 | 列表、切换、过期提示「登录已过期，请重新登录」正常 | App 实测 |
| M-03 | 地址簿选择寄/收地址 | 两条地址正确回填，寄件人显示账号绑定 | App 实测 |
| M-04 | 运费试算 + 保障 | 运费 ¥12.00、保障费 ¥8.00 | App 实测 |
| M-05 | 合计金额 | ¥20.00，等于运费 + 保费 | App 实测 |
| M-06 | 确认下单 | 运单、保障单、支付单同时生成 | `waybill_insurance` 记录 |
| M-07 | 模拟支付 | `payment.status=2`、`pay_status=1`、渠道单号 `MOCK-T-*` | `payment` 表 |
| M-08 | 快递员待揽收列表 | 只显示上门地址，不显示运单号 | App 实测 |
| M-09 | 未拍照核验 | 弹窗不关闭，提示需先拍照 | App 实测 |
| M-10 | 错误发货码 | 弹窗不关闭，照片保留 | App 实测 |
| M-11 | 正确发货码 | 揽收成功，`status=2`，照片落盘，取证表新增 | `waybill_pickup_evidence` |
| M-12 | 工作台模拟入站 | 提示已入站 HZ-XH；重复提交提示已经入站 | 工作台页面 |
| M-13 | 工作台建交接单 | `HO261203000001`，运单封单 | 工作台页面 |
| M-14 | App 装车 | 进度 0/1 → 1/1 | App 实测 |
| M-15 | 发车 | 二次确认后 `HO...001` 变运输中 | App 实测 |
| M-16 | 到达 | `status=2已到达`，运单自动入站到 HZ-ZZ | DB 核对 |
| M-17 | 干线/支线交接 | `HO...002`、`HO...003` 装车/发车/到达成功 | 接口 + DB |
| M-18 | 开始派送 | `10 → 4派送中` | App 实测 |
| M-19 | 本人签收 | `status=5`、`sign_type=1`、`delivered_at` 写入 | DB 核对 |
| M-20 | 签收短信 | `SIGN_NOTICE` 发送给寄件人，内容含运单号 | `sms_record` |');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('R-008',5,'4 售后与资金（全部通过）','4 售后与资金（全部通过）','| 编号 | 用例 | 实际结果 | 证据 |
| --- | --- | --- | --- |
| P-01 | 已支付待揽收单取消 | `biz_status=1`，取消单 `status=2已生效` | `FF261203000009` |
| P-02 | 取消自动退款 | `refund.status=2`，渠道退款号 `MOCK-R-*`，金额 12.00 | `refund` 表 |
| P-03 | 登记丢件 | 运单异常，轨迹新增「登记丢件」 | 工作台页面 |
| P-04 | App 申请理赔 | `LP261203000006` 生成，状态待审核 | App 实测 |
| P-05 | 审核通过 | 核定 500.00（≤ min(损失 500, 保额 1000)） | 工作台页面 |
| P-06 | 确认赔付 | `CP26120300000002`，理赔单已赔付 | 工作台页面 |
| P-07 | 保障单状态 | 运单详情显示「基础保障 · 已理赔」 | 工作台页面 |
| P-08 | 异常解除 | 普通用户 403（需在职员工），快递员调用成功，`exception_status=0` | 接口 + DB |');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('R-008',6,'5 支付时限（通过）','5 支付时限（通过）','| 编号 | 用例 | 实际结果 | 证据 |
| --- | --- | --- | --- |
| T-01 | 0–30 分钟 | 待支付，`payable=true` | 接口 |
| T-02 | 30–35 分钟 | `statusName=支付确认中`，`payable=false` | 接口 + `FF...012` |
| T-03 | 35 分钟后自动关单 | `payment.status=4`、`closed_at` 写入、outbox `event_type=4` 已投递 | `FF...013` |
| T-04 | 物流侧自动取消 | `biz_status=1`、取消原因 `8 支付超时未支付` | DB 核对 |');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('R-008',7,'6 认证与安全（通过）','6 认证与安全（通过）','| 编号 | 用例 | 实际结果 | 证据 |
| --- | --- | --- | --- |
| A-01 | 密码登录 | 管理员与员工账号均成功 | 接口 |
| A-02 | access 过期后 refresh | 会话过期后仍返回新 access，有效期顺延 24h | 接口 + `auth_session` |
| A-03 | 短信验证码登录 | Redis 取码后登录成功 | 接口 |
| A-04 | 短信频率限制 | 60 秒内二次发送返回 429 | 接口 |
| A-05 | 头像上传 | 1×1 PNG 返回 200 并生成 URL | 接口 |
| A-06 | 伪装文件上传 | 文本文件返回 400 `INVALID_PARAM` | 接口 |
| A-07 | 管理台非白名单 | 员工账号登录管理台返回 403 | 接口 |');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('R-008',8,'7 PC 管理台（14 页通过）','7 PC 管理台（14 页通过）','| 页面 | 结果 | 关键数据 |
| --- | --- | --- |
| 登录 | 通过 | 登录后跳转概览 |
| 概览 | 通过 | 今日入站/发车、在途交接单、待审核/待赔付理赔等指标正常 |
| 系统工具 | 通过 | 模拟入站成功且幂等 |
| 网点作业 | 通过 | 建单 `HO261203000001`，票数 1/1 |
| 员工管理 | 通过 | 16 条员工记录 |
| 车辆管理 | 通过 | 13 条车辆记录 |
| 线路与路由 | 通过 | 线路 10 条、路由 8 条 |
| 运费规则 | 通过 | 3 条规则 |
| 运输保障 | 通过 | 3 个套餐 |
| 字典维护 | 通过 | 物品类别 7 条 |
| 交接单 | 通过 | 3 张交接单 |
| 运单监管 | 通过 | 登记丢件、详情与轨迹正常 |
| 理赔管理 | 通过 | 审核、赔付、凭证入口正常 |
| 审计日志 | 通过 | 17 条记录，含 HANDOVER_CREATE / WAYBILL_LOST / CLAIM_APPROVE / CLAIM_PAYOUT |');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('R-008',9,'8 缺陷清单','8 缺陷清单','| 编号 | 级别 | 问题 | 证据 | 建议 |
| --- | --- | --- | --- | --- |
| B-01 | 中 | 手工支付超时补偿接口只取消物流运单，不关闭支付单：运单 `biz_status=1`、原因 8，但 `payment.status` 仍为 1、`closed_at` 为空、无 outbox 事件 | `FF261203000010`、`FF261203000011` | 补偿接口应先调支付服务关单并写事件，或在物流侧生成对应的超时事件 |
| B-02 | 低 | 交接单创建未写车牌快照：`handover.vehicle_plate` 为 NULL，接口返回 `vehiclePlate=null`，页面靠关联查询显示 | `HO...001/002/003` | 建单时写入 `vehicle.plate_no` 快照，避免车辆改牌后历史失真 |
| B-03 | 低 | 未登录直接访问 `/workbench/` 返回 200 HTML，跳转登录由前端完成 | `GET /workbench/` | 服务端拦截未登录页面请求，返回 302 到登录页 |');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('R-008',10,'9 阻塞与未覆盖','9 阻塞与未覆盖','| 项 | 原因 |
| --- | --- |
| 注册新账号 | fish-pbox 未登记测试号码，`get-sms-code` 返回 422；验证码登录与频控已用已登记号码覆盖 |
| 退回全链路 | 无现成 `biz_status=2` 数据，未构造“取消 → 退回中 → 退回建单 → 退回签收” |
| 交接单作废 | 未单独构造待发交接单执行作废 |
| 支付宝沙箱支付 | 依赖手机安装沙箱支付宝；本轮只验证模拟支付与二维码兜底 |
| 投递失败分支 | 未执行 `deliver/fail` |');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('R-008',11,'10 新增测试数据','10 新增测试数据','- 运单：`FF261203000007`（已签收）、`008`（已理赔）、`009`（已取消并退款）、`010/011`（手工超时）、`012`（30–35 分钟窗口）、`013`（自动超时）
- 支付单：`P26120300000007` ~ `P26120300000013`
- 退款：`R26120300000002`
- 交接单：`HO261203000001/002/003`
- 理赔：`LP261203000006`；赔付：`CP26120300000002`
- 地址簿：新增 2 条（`aaaa...0001/0002`），已挂到测试账号
- 头像：`/auth/avatar/2b590d82017546998217423f0618b923.png`');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('R-008',12,'11 结论','11 结论','主链（下单 → 支付 → 揽收 → 三段运输 → 派送 → 签收）与售后（取消退款、丢件理赔赔付）均走通，PC 管理台 14 页数据正常。发现 3 个缺陷，其中 B-01 涉及资金与物流状态不一致，建议优先修复；其余为一致性与防护类问题。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('R-008',13,'12 Iteration 1 修复验证（2026-12-03 晚）','12 Iteration 1 修复验证（2026-12-03 晚）','| 项 | 结果 | 证据 |
| --- | --- | --- |
| 三端编译 | 通过 | auth/logistics/payment `compileJava`、`app:assembleDebug` 均 BUILD SUCCESSFUL |
| Flyway 迁移 | 通过 | auth V6、logistics V4、payment V7 均 success=1 |
| 内部接口 token | 通过 | 无 `X-Internal-Token` 调 payment-timeout 返回 401；带 token 正常 |
| 工具页守卫 | 通过 | `/workbench/` 返回 302 → `/workbench/login`；登录后 `/workbench/tools` 200 |
| refresh 轮换 | 通过 | refresh 200 且 Set-Cookie 变化；新 Cookie 再续期 200 |
| B-01 超时补偿 | 通过 | `FF261203000014`：payment.status=4、closed_at 写入、outbox event_type=4、运单 biz=1 原因 8 |
| status=2 取消转退回 | 通过 | `FF261203000015`：biz_status=2、route_direction=2、waybill_return 新增（status_before=2） |
| B-02 车牌快照 | 通过 | `HO261203000004`：`vehicle_plate=浙A56789` 已固化 |
| 管理台 UI 冒烟 | 通过 | 概览、网点作业、交接单、系统工具四页无遮挡、无 JS 报错 |
| App 装机验证 | 通过 | 首页/登录/我的/订单待支付空态/员工待揽收/交接单列表/交接单详情均已截图 |

B-02 已修复（交接单车牌快照）。S-01（XSS）、S-02（内部接口/工具页）已修复并关闭。U-01 仅剩员工物流与交接页截图，设备解锁后可补。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('R-009',1,'正文','正文','');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('R-009',2,'1 说明','1 说明','本轮由 6 个只读子代理分别审查运单主链、支付退款、认证与员工、取消退回异常、交接运输、计费保障理赔；管理台权限分片见第 8 节。结论只针对业务规则与代码实现，不包含 UI 问题。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('R-009',3,'2 分级统计','2 分级统计','| 级别 | 数量 | 主要分布 |
| --- | --- | --- |
| 严重 | 12 | 到付揽收阻断、签收越权、内部接口无鉴权、迟到支付、重复支付、催付收尾失效、丢件阶段缺失、待生效取消挂起 |
| 中等 | 24 | 并发先查后写、理赔去重、退款无上限、退保不退款、运费规则无唯一约束 |
| 建议 | 12 | 审计、幂等返回、试算覆盖、批次饥饿 |');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('R-009',4,'3 运单主链','3 运单主链','**结论**：四维状态机与条件更新方向正确，重复揽收/入站幂等；问题集中在权限与支付回写。

1. [严重] 到付永远无法揽收：`WaybillLifecycleService.java:90` 只放行 `pay_status=1`，到付下单写 2（`WaybillService.java:126-127`），与 D-056 冲突。
2. [严重] 签收/投递失败只校验在职，不校验岗位与网点：`WaybillLifecycleService.java:157-161、262-266`，任意在职员工可签收任意派送中运单。
3. [严重] 内部写接口无鉴权：`InternalWaybillController.java:14-34`、`InternalSiteWaybillController.java:16-30`，`WebConfig.java:20-25` 未拦截。
4. [严重] `markPaid` 不回看业务状态：`WaybillService.java:159-174` 仅按 `pay_status=0`，与超时取消并发时会把已取消单写成已支付。
5. [严重] 运输中/派送中无法登记丢件：`WaybillLostService.java:51-55` 放行 3/4，但 `WaybillTransitionTable.java:43-45` 无对应异常规则。
6. [中等] 已揽收取消成死件：`WaybillCancelService.java:214-229` 置 `biz=1` 而 `status=2`，入站与装车都只处理 `biz=0`。
7. [中等] 待生效取消可永久挂起：`WaybillInboundTxService.java:58-64` 对 `status=10` 直接返回，不执行 `applyPending`。
8. [中等] 封单不复检异常状态：`HandoverManifestService.java:109-119`。
9. [中等] 员工取消无网点限制：`WaybillCancelService.java:87-102`。
10. [中等] 下单无幂等且外呼在事务内：`WaybillCreateReqVO.java:19-58`、`WaybillService.java:132-141`。
11. [中等] 支付回写丢失无补偿：`OutboxDispatchService.java:70-74` 三次失败即放弃。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('R-009',5,'4 支付与退款','4 支付与退款','**结论**：条件更新、唯一键、outbox、两段时限骨架正确；资金一致性有 3 个硬问题。

1. [严重] 关闭后迟到支付不退款、不告警：`PaymentPaidService.java:57-59`、`PaymentService.java:221-229`。
2. [严重] 第二笔真实支付撞唯一键抛异常、本地不记账：`PaymentPaidService.java:43-50`、`PaymentMapper.java:65-71`。
3. [严重] 第 6 次催付收尾永不生效：`PaymentRemindService.java:57-75` 与 `PaymentMapper.java:109-112` 计数条件矛盾。
4. [严重] `status=6` 与欠费链路割裂：`PaymentMapper.java:87-88、115-124`。
5. [中等] 退款失败无限重试、无终态、无人工入口：`RefundRetryService.java:31-47`。
6. [中等] 建单幂等只靠查询：`PaymentService.java:66-94`，V1 仅 `uk_paid_biz`。
7. [中等] 到付无账号收款链路缺失：`PaymentRemindService.java:126-130` 只有假链接。
8. [中等] 公开/内部接口无鉴权：`PaymentController.java:42-71`、`PaymentArrearsController.java:20-33`。
9. [中等] 渠道 HTTP 调用在事务内：`PaymentService.java:96-100、138-140`。
10. [中等] 赔付无金额校验、并发幂等不足：`ClaimPayoutService.java:41-63`。
11. [中等] 到付 `toResponse` 忽略 `expire_at`：`PaymentService.java:329-335`。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('R-009',6,'5 认证与员工','5 认证与员工','**结论**：令牌分离、验证码先核销、凭证加锁方向正确；回收面不足。

1. [严重] refresh 不轮换且无绝对上限：`SessionService.java:70-73、107-116`。
2. [严重] 登出/冻结不回收已发 access：`SessionService.java:163-180`、`TokenService.java:80-85`。
3. [严重] `/auth/internal/**` 与姓名回调无鉴权：`InternalRoleController.java:24-30`、`InternalAccountController.java:37-40`。
4. [中等] 验证码无错误次数上限：`SmsCodeService.java:55-65`。
5. [中等] 发码无日配额/IP 限流：`SmsCodeService.java:35-52`。
6. [中等] 发码先判 `phoneExists` 可枚举：`SmsCodeService.java:36-38`。
7. [中等] 注册/重置无最小强度、登录无失败锁定：`RegisterReqVO.java:20-22`、`AuthService.java:45-56`。
8. [中等] 员工角色授予在事务提交前：`StaffApplyService.java:111-116`。
9. [中等] 改名事件早于入职会丢失：`ProfileService.java:64-67`。
10. [中等] outbox 3 次失败放弃、无重放：`AuthOutboxDispatchService.java:49-56`。
11. [建议] 注册会话硬编码 `pwdVersion=0`：`RegisterService.java:55`。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('R-009',7,'6 取消、退回、异常、丢件','6 取消、退回、异常、丢件','**结论**：两阶段取消与退回链路基本闭合，但「取消—丢件—理赔」存在硬缺口。

1. [严重] 运输中/派送中无法登记丢件（同 §3.5）。
2. [严重] 待生效取消无收敛出口：`WaybillCancelService.java:199-201` + `WaybillInboundTxService.java:59-64`。
3. [严重] 丢件登记缺交接单/待取消校验：`WaybillLostService.java:44-55`，已封单票被置异常会导致整单无法发车。
4. [中等] 建单复核未查 `exception_status`：`HandoverManifestService.java:109-116`。
5. [中等] 理赔并发可重复：`ClaimService.java:215、234`，无唯一约束。
6. [中等] 理赔/取消竞态：`ClaimService.java:60、189` 读运单不加锁。
7. [中等] `status=2` 取消即终止、无实物退回：`WaybillCancelService.java:231`。
8. [中等] 「丢失」异常可被随意解除：`WaybillExceptionService.java:81-91`。
9. [建议] 员工取消/异常越站且无审计：`WaybillCancelService.java:87-91`。
10. [建议] 取消「已失效」分支不可达：`WaybillCancelService.java:160-164`。
11. [建议] 退回签收回写全部未完成记录：`WaybillReturnMapper.java:25-29`。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('R-009',8,'7 交接与运输','7 交接与运输','**结论**：封单冻结、逐票装车、发车、到达自动入站与决策一致；权限与并发是主要风险。

1. [严重] 装车/发车/到达未校验归属：`HandoverService.java:81、130、150` 仅 `requireOnDuty`。
2. [严重] 并发封单可能重复冻结同一运单：`HandoverManifestService.java:95-120`、`HandoverMapper.java:79-81`。
3. [中等] 司机/车辆占用无锁：`HandoverResourceGuard.java:41-44、56-59`。
4. [中等] 员工建单不校验线路起点、忽略 `direction`：`HandoverService.java:62-77`。
5. [中等] 发车不复核司机/车辆有效性：`HandoverService.java:128-146`。
6. [中等] 到达无网点校验，自动入站失败只记日志：`HandoverService.java:149-183`。
7. [中等] 签收/投递失败缺岗位与网点校验：`WaybillLifecycleService.java:156-176、262-272`。
8. [中等] 冻结清单无纠错出口：`HandoverService.java:136-140` + `HandoverAdminService.java:25-27`。
9. [建议] 装车未复核线路有效性：`HandoverService.java:97-102`。
10. [建议] 作废单残留影响：`HandoverMapper.java:130-144`。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('R-009',9,'8 计费、保障、理赔','8 计费、保障、理赔','**结论**：快照、审核上限、赔付幂等已实现；退保与保费未联动，到付可未收保费先赔。

1. [严重] 到付未收保费即可理赔：`ClaimService.java:195-198` + `WaybillService.java:126-140`。
2. [中等] 短少不可理赔且类型与原因不校验：`ClaimService.java:205-208`、V3 仅补「丢失」。
3. [中等] 无理赔时间窗、保障无到期：`WaybillInsuranceMapper.java:26-33`。
4. [中等] 运费规则唯一启用缺 DB 约束：`PricingAdminService.java:32-53`、`PricingMapper.java:11-13`。
5. [中等] 赔付幂等不校验金额/单号：`ClaimPayoutService.java:41-48`。
6. [中等] 退保时机与退款/退回脱节：`WaybillCancelService.java:37、185、229`。
7. [中等] 理赔去重先查后插：`ClaimService.java:215-217`。
8. [建议] 审核通过非幂等：`ClaimService.java:137-147`。
9. [建议] 套餐无保费<保额校验：`InsuranceProductAdminService.java:79-92`。
10. [建议] 试算不校验网点覆盖：`PriceQuoteService.java:25-33`。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('R-009',10,'9 管理台权限与审计','9 管理台权限与审计','**结论**：白名单、统一拦截器、主要写操作审计与交接单前端二次确认已覆盖；但边界仍是「演示态」，存在可利用的存储型 XSS。

1. [严重] 内部接口全量无鉴权且能改资金/状态：`WebConfig.java:19-31` 未覆盖 internal；`InternalWaybillController.java:27-35`、`InternalSiteWaybillController.java:27-35`、`InternalSiteWorkbenchController.java:35-40`、`InternalStaffController.java:22-25`。局域网内任意客户端可伪造支付成功、取消运单、办理入站、建交接单、改员工姓名。
2. [严重] 系统工具页没有真正的登录守卫：`WorkbenchPageController.java:37-40` 无鉴权转发；`tools.html:90-94` 直连 internal，`361-365` 仅登录后才加载网点。未登录即可入站、发培训凭证、复位资源。
3. [严重] 存储型 XSS 可窃取 token 接管后台：`crud.js:63` 用 `innerHTML` 拼 message；`staff.html:244` 插入 `staffName`（源自 auth `realName`）；`vehicles.html:287`、`lines.html:382/433` 同类；`common.js:7` token 存 `sessionStorage`。用户可控姓名可触发脚本读取 token。
4. [中等] 退出登录在 access 过期时失效：`common.js:133-143` 不先续期；`WorkbenchSessionService.java:62-67` 依赖拦截器，Cookie 7 天。
5. [中等] 审计非事务内写入、无防篡改：`WorkbenchAuditService.java:19-33` 异常仅 warn；V1 审计表无哈希/只追加约束。
6. [中等] 复位资源无审计、无范围限制：`DemoLocationService.java:25-58` 全库空闲资源批量改位。
7. [中等] 危险操作仅前端 confirm：改线路 `lines.html:339-377`、调岗 `staff.html:221-230`、离职 `StaffAdminService.java:59-70`、车辆停用 `VehicleAdminService.java:84-91`，直调 API 可绕过。
8. [中等] 交接单作废原因写死：`WorkbenchHandoverAdminController.java:33-34` 缺省「管理员手动作废」。
9. [建议] 理赔凭证读取无审计，审核与赔付可同一人：`WorkbenchClaimController.java:51-65、78-99`。
10. [建议] Cookie 默认非 Secure、白名单仅手机号：`application.yml:36-37`、`WorkbenchProperties.java:29-31`。

已实测通过：非白名单账号登录管理台返回 403；白名单登录、续期 Cookie、14 个页面数据加载均正常；审计页可见 `HANDOVER_CREATE`、`WAYBILL_LOST`、`CLAIM_APPROVE`、`CLAIM_PAYOUT`。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('R-009',11,'10 横向共性问题','10 横向共性问题','1. **权限口径过宽**：多处只校验「在职员工」，未校验岗位、网点、单据归属；集中在签收、交接、取消、异常。
2. **先查后写**：封单、资源占用、理赔去重、建支付单都是先查询再插入，缺少行锁或唯一约束。
3. **内部接口无鉴权**：auth、logistics、payment 的 `/internal/**` 均可直接调用，演示可接受，上线前必须收口。
4. **补偿缺失**：outbox 放弃后无重放入口；自动入站失败只记日志；退款失败无终态。
5. **状态与资金脱节**：迟到支付、重复支付、退保不退款、已揽收取消不退款，都会造成账实不一致。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('R-009',12,'11 建议处理顺序','11 建议处理顺序','**P0（先修）**
- 到付揽收放行（`pay_status IN (1,2)`）。
- 签收/交接/取消补岗位与网点校验。
- 迟到支付与重复支付落退款/告警。
- 催付第 6 次收尾条件修正。
- 运输/派送中丢件的状态规则补齐。

**P1（随后）**
- 待生效取消收敛与超时失效。
- 封单/资源/理赔并发加锁或唯一约束。
- 退款重试上限与人工入口。
- 运费规则唯一启用加 DB 约束。
- 退保与保费退款联动（需产品裁决）。

**P2（工程收尾）**
- `/internal/**` 鉴权与网段限制。
- outbox 重放与告警。
- 试算复用覆盖校验、审核幂等、审计补全。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('R-009',13,'12 需要产品裁决','12 需要产品裁决','1. 到付本阶段是否支持；支持则保费何时收。
2. 已揽收取消后货物如何退回，是否补退回单。
3. 取消/退回时保障保费是否退，退保在取消生效还是退回完成。
4. 运输/派送中丢件是否纳入理赔；理赔时间窗取多少天。
5. 是否支持「短少」理赔及类型与异常原因的映射。
6. 装车/发车/到达/签收是否限定本单司机与派送网点快递员。
7. 冻结清单个别票无法装车时的纠错方式：移出清单还是允许部分发车。
8. 会话绝对上限（如 30 天）与 refresh 是否轮换。
9. 内部接口的部署边界：仅回环、内网 token，还是继续无鉴权演示。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('R-009',14,'13 Iteration 1 修复状态（2026-12-03 晚）','13 Iteration 1 修复状态（2026-12-03 晚）','已修复并验证：内部接口 token（§9.1）、工具页守卫（§9.2）、存储型 XSS（§9.3）、B-01 手工超时联动关单（§4）、催付第 6 次（§4.3）、退款重试终态（§4.5）、到付揽收（§3.1）、签收/投递权限（§3.2）、交接归属与封单并发（§7）、待生效取消收敛（§6.2）、已揽收取消转退回（§6.7）、运费与理赔唯一约束（§8.4）、退保联动（§8.6）。
本轮采用默认口径：到付支持、迟到/重复支付自动退款、退款 3 次失败终态、已揽收取消走退回、丢件允许 3/4 状态、员工权限收紧、会话 30 天上限 + refresh 轮换。

仍开放：理赔时间窗、短少理赔、审核与赔付双人分离、内部接口部署边界等需产品裁决项；B-02 已修复。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('R-010',1,'正文','正文','');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('R-010',2,'已裁决口径','已裁决口径','### 运单主表

- 一票一件：物品信息内联在 `waybill`，不拆 `waybill_item`。
- 状态用 `waybill.status` 单列枚举，历史变化交给轨迹表。
- `waybill_no` 规则：`FF` + `yyMMdd` + 6 位日序号，如 `FF251105000042`，长度 14，`VARCHAR(20)` 有余量。
- `item_category` 独立字典表，`waybill` 内联 `item_category_id`；`item_category` 是可选字典，保留 `enabled`。
- `auth_account_id` 跨库只存值，不建外键。
- 金额只存下单时算定的结果快照，不存计算过程。
- `delivered_at` 只写状态 5 的正常签收；退回签收不写此字段，退回时间见 `waybill_return.completed_at`。
- 取消原因与取消时间不落 `waybill`，移交取消业务表。
- 运单地址**内联快照**，不存 `geo_address_id`：运单是历史凭证，POI 名称或坐标变更不得改写已下单内容；`user_address` 与 `logistics_site` 才引用 `geo_address`。
- 金额快照口径：`waybill.total_amount` 是下单时算定的唯一金额来源；支付单的 `amount` 直接取该值，不重新计算。
- 计费依据见 `计费规则草稿.md`：按寄收 `adcode` 判定同城/省内/跨省，取对应 `price_rule` 与 `insurance_rule`；运单存金额与两个规则 ID，不存计算过程。
- `sender_adcode` / `receiver_adcode` 是计费与网点反查的前置字段，下单时必须非空；POI 必选保证了它们可从 `geo_address` 带入。

### 轨迹

- 五要素：which order / who / when / what / result，分别由 `waybill_id`、`operator_*`、`occurred_at`、`trace_action_id`、`status_after` 承担。
- `who` 用 `operator_type` + `operator_id` + `operator_name` 快照表达，不建统一操作员表；`operator_type` 枚举 `1系统 2物流人员 3网点 4用户`，系统事件 `operator_id=NULL`。
- 系统事件定义：由时间到期或阈值触发、无人按下按钮的状态变更。
- 轨迹只回答「发生了什么」，原因由取消/异常等业务表承载；轨迹不设自由文本与备注。
- 发生地点不单独存字段：网点事件用 `operator_id` 关联，物流人员事件用运单寄收地址，系统事件无地点。
- 「下单」不作轨迹首条，运单创建即起点；「退回」纳入动作与状态枚举。
- `trace_action` 是事实字典，不设 `enabled`。
- 主键遵循「表名 + `_id`」，日志表用 `BIGINT UNSIGNED` 自增，业务表用 `CHAR(36)` UUID。
- 名称类字段长度：人名统一 `VARCHAR(32)`；操作主体（可能是人名或网点名）统一 `VARCHAR(64)`。
- 码值列统一 `TINYINT UNSIGNED`，状态列统一 `TINYINT`。

### 取消与审核

- 一条运单可多轮申请取消，每轮一条 `waybill_cancel` 记录，`apply_round` 从 1 递增。
- 唯一键 `(waybill_id, apply_round)`；并发下取 `MAX(apply_round)+1`，撞键由唯一索引兜底重试。
- 「同一运单最多一条 `cancelled_at` 非空」由应用层保证，数据库无法用普通唯一索引表达。
- 取消申请只允许在状态 `1待揽收 / 2已揽收 / 3运输中 / 7异常` 发起；`4派送中` 走拒收或退回，终态不可发起。
- 取消原因用字典 `cancel_reason` + 可空备注；`cancel_reason` 是可选字典，保留 `enabled`。
- `approval` 为通用审核表，用 `biz_type` + `biz_id` 多态关联业务记录，无数据库外键，一致性由应用层保证。
- **审核指针单向**：只有 `approval.biz_type + biz_id`，业务表不存 `approval_id`；反查靠 `uk_biz (biz_type, biz_id)` 唯一索引点查。避免双向指针漂移。
- `biz_type` 使用全库统一词表：`1运单 2运单取消单 3员工入职申请单 4员工离职 5退回运费`。`approval` 只取 2 或 3。
- `biz_type=2` 时 `biz_id` 指向 `waybill_cancel.waybill_cancel_id`；`biz_type=3` 时指向 `staff_apply.staff_apply_id`；`biz_type=4` 时指向 `logistics_staff.logistics_staff_id`，仅 Outbox 使用；`biz_type=5` 时指向 `waybill_return.waybill_return_id`，仅支付单使用。
- `approval.status`：`1待审核 2通过 3驳回 4已撤回`。
- `waybill_cancel.operator_*` 与 `approval.apply_operator_*`、`cancel_remark` 与 `apply_remark` 分别为「执行事实」与「申请事实」，两者都保留，同一事务写入。
- 时间字段只保留一种语义：`created_at` 即「申请/发起/标记」时间，不再另设 `applied_at`、`initiated_at` 等恒等列。仅当业务时间可与入库时间分离时（如 `cancelled_at`、`completed_at`、`picked_at`、`delivered_at`）才单独设列。唯一例外是 `waybill_trace`：轨迹允许离线补录，`occurred_at` 记业务发生时间，`created_at` 记入库时间。
- 审核通过时同一事务内：按 `status_before` 计算目标状态（1/2 或异常来源 1/2 → 6；3 或异常来源 3/4/8 → 8），执行 `UPDATE waybill SET status=? WHERE waybill_id=? AND status=status_before`，影响行数为 1 才更新 `approval.status`、写 `waybill_cancel.cancelled_at`、写取消轨迹，并在进入 6/8 时写业务终止事件；影响行数为 0 说明申请后运单状态已变，整笔回滚，`approval` 置驳回并记「状态已变更」。
- 取消与货物位置联动：`1待揽收 / 2已揽收` 取消直接置 6；`3运输中` 取消不置 6，改为置 `8退回中` 并同一事务写一条 `waybill_return`（`return_reason=7 运单取消退回`），退款照常触发，退回签收后进 9。`7异常` 取消按最近一条 `waybill_exception.status_before` 分流：来源是 1/2 则置 6，来源是 3/4/8 则走 8。
- 运单进入 `6已取消` 或 `8退回中` 时，同一事务写一条 `event_outbox`（`event_type=3 业务终止`）：取消场景 `biz_type=2 + biz_id=waybill_cancel_id`，退回场景 `biz_type=1 + biz_id=waybill_id`，两种都填 `waybill_id`。支付服务据此关闭该运单下未支付的支付单，或对已支付单建全额退款。

### 异常与退回

- 轨迹只回答「发生了什么」，异常与退回的**原因**分别由 `waybill_exception`、`waybill_return` 承载。
- 异常与退回各自配一张可选字典：`exception_reason`、`return_reason`，均保留 `enabled`。
- 两张业务表都存 `operator_*` 三件套快照与 `status_before`，口径与 `waybill_cancel` 一致。
- 异常默认由现场人员标记；**允许系统标记的唯一场景**是到付超时报备（48 小时未支付），此时 `operator_type=1`、`operator_id=NULL`。
- 到付超时报备的完整动作在同一事务内：写 `waybill_exception`（原因码 8 到付超时未付）→ 运单置 `7 异常` → 写一条动作码 7 的轨迹。
- 退回发起前状态限 `3运输中 / 4派送中 / 7异常`；其中 `3运输中` 只由取消联动写入，不单独允许人工发起。退回签收时间落 `waybill_return.completed_at`，不再从轨迹反推。
- 退回运费由寄出者二次付费，`biz_type=5 + waybill_return_id` 独立建支付单；未支付不阻塞退回运输，细则见 `支付表草稿.md`。
- 从 `7异常` 跳出时必须结合该运单最近一条 `waybill_exception.status_before` 判定：来源是 1/2 只允许回 6（取消）或 3；来源是 3/4 允许回 3/4 或走 8；来源是 8 只允许回 8 或走 9。异常解除写动作码 13。
- 签收方式拆动作码而非加字段：`6本人签收 / 11他人代收 / 12驿站签收`，三者结果状态均为 5。

### 网点

- 网点、转运中心、驿站共一张 `logistics_site`，用 `site_type` 区分：`1营业网点 2转运中心 3驿站/自提点`。
- 层级用 `parent_logistics_site_id`：转运中心为 NULL，营业网点指向转运中心，驿站指向营业网点，形成「1 转运中心 : N 网点」。
- 地址复用 `geo_address`，本表只存 `detail_addr`，与 `user_address` 同构；建网点必须先有 `geo_address` 行。
- 不设营业时间字段，不冗余省市区/`adcode`/坐标列。
- `site_code` 唯一且不回收，停用后仍占用编码。
- 停用不删行，置 `enabled=0`；历史轨迹仍需渲染。
- `logistics_staff_id` 指向物流人员表 `logistics_staff`，待数据回填；`leader_name` 是**当前负责人姓名副本**，用于业务表独立展示，变更负责人时两列同一次写入。
- 姓名三层口径：auth 的 `auth_user_profile.real_name` 为权威；业务表当前态（`logistics_staff.staff_name`、`logistics_site.leader_name`）随改名更新；历史凭证（`waybill_trace.operator_name` 等）永不更新。
- `logistics_site_area` 只登记 `site_type=1` 营业网点；驿站是点状覆盖（按坐标算距离），转运中心无覆盖概念，二者都不进该表。
- 关系定为 1:N：一个营业网点覆盖多个区县，一个区县只归属一个营业网点，`adcode` 单列唯一；当前不做大城市分片。
- `waybill` 不加快照网点字段：实际作业网点已由轨迹 `operator_type=3` 留痕，归属网点属可推导的配置事实。
- 主键与跨表引用按 D-022 用全名：`logistics_site_id`、`logistics_site_area_id`、`logistics_staff_id`。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('R-010',3,'waybill','waybill','```sql
CREATE TABLE waybill (
  waybill_id   CHAR(36)    NOT NULL COMMENT ''运单主键，UUID'',
  waybill_no   VARCHAR(20) NOT NULL COMMENT ''对外单号：FF+yyMMdd+6位日序号，如 FF251105000042'',
  auth_account_id   CHAR(36)    NOT NULL COMMENT ''下单账号 → auth_account.auth_account_id；跨库只存值，不建外键'',

  -- ===== 寄件人快照（不引用 user_address，防历史被改写）=====
  sender_name         VARCHAR(32)   NOT NULL COMMENT ''寄件人姓名'',
  sender_phone        VARCHAR(20)   NOT NULL COMMENT ''寄件人手机号'',
  sender_province     VARCHAR(32)   NOT NULL COMMENT ''省'',
  sender_city         VARCHAR(32)   NOT NULL COMMENT ''市；直辖市以省填充'',
  sender_district     VARCHAR(32)   NOT NULL COMMENT ''区/县'',
  sender_detail_addr  VARCHAR(200)  NOT NULL COMMENT ''详细门牌，唯一可送达依据'',
  sender_adcode       CHAR(6)       NOT NULL COMMENT ''行政区划码；由 geo_address 带入，下单时必须非空'',
  sender_poi_id       VARCHAR(64)   NOT NULL COMMENT ''高德 POI ID；D-022 规定 POI 必选，故非空'',
  sender_poi_name     VARCHAR(128)  NULL     COMMENT ''POI 名称，辅助'',
  sender_lng          DECIMAL(10,6) NOT NULL COMMENT ''GCJ-02 经度；POI 必选故非空'',
  sender_lat          DECIMAL(10,6) NOT NULL COMMENT ''GCJ-02 纬度；POI 必选故非空'',

  -- ===== 收件人快照 =====
  receiver_name         VARCHAR(32)   NOT NULL COMMENT ''收件人姓名'',
  receiver_phone        VARCHAR(20)   NOT NULL COMMENT ''收件人手机号'',
  receiver_province     VARCHAR(32)   NOT NULL COMMENT ''省'',
  receiver_city         VARCHAR(32)   NOT NULL COMMENT ''市；直辖市以省填充'',
  receiver_district     VARCHAR(32)   NOT NULL COMMENT ''区/县'',
  receiver_detail_addr  VARCHAR(200)  NOT NULL COMMENT ''详细门牌，唯一可送达依据'',
  receiver_adcode       CHAR(6)       NOT NULL COMMENT ''行政区划码；由 geo_address 带入，下单时必须非空'',
  receiver_poi_id       VARCHAR(64)   NOT NULL COMMENT ''高德 POI ID；D-022 规定 POI 必选，故非空'',
  receiver_poi_name     VARCHAR(128)  NULL     COMMENT ''POI 名称，辅助'',
  receiver_lng          DECIMAL(10,6) NOT NULL COMMENT ''GCJ-02 经度；POI 必选故非空'',
  receiver_lat          DECIMAL(10,6) NOT NULL COMMENT ''GCJ-02 纬度；POI 必选故非空'',

  -- ===== 物品（一票一件，直接内联）=====
  item_name         VARCHAR(64)      NOT NULL COMMENT ''物品名称，用户填写'',
  item_category_id  TINYINT UNSIGNED NULL     COMMENT ''→ item_category.item_category_id；NULL 表示未分类'',
  item_weight       DECIMAL(10,3)    NOT NULL COMMENT ''下单时用户填写的计费重量 kg；不做体积重'',
  declared_value    DECIMAL(10,2)    NULL     COMMENT ''申报价值，用户可选填；NULL 表示未申报，不参与保价'',

  -- ===== 金额（下单时算定的快照，不存计算过程）=====
  freight_amount    DECIMAL(10,2)  NOT NULL DEFAULT 0.00 COMMENT ''运费'',
  insured_fee       DECIMAL(10,2)  NOT NULL DEFAULT 0.00 COMMENT ''保价费，未申报时为 0'',
  total_amount      DECIMAL(10,2)  NOT NULL DEFAULT 0.00 COMMENT ''应付总额 = 运费 + 保价费'',
  price_rule_id     BIGINT UNSIGNED NULL    COMMENT ''下单时使用的运费规则 → price_rule.price_rule_id；便于追溯费率'',
  insurance_rule_id BIGINT UNSIGNED NULL    COMMENT ''下单时使用的保价规则 → insurance_rule.insurance_rule_id；未申报保价时为 NULL'',
  pay_method        TINYINT UNSIGNED NOT NULL COMMENT ''1寄付 2到付；下单必选，决定支付单建单时机'',

  -- ===== 状态（单列枚举，历史交给轨迹表）=====
  status  TINYINT NOT NULL DEFAULT 1 COMMENT ''1待揽收 2已揽收 3运输中 4派送中 5已签收 6已取消 7异常 8退回中 9已退回'',

  -- ===== 时间节点（中间节点由轨迹表推导；取消时间见取消表）=====
  picked_at     DATETIME NULL COMMENT ''揽收时间'',
  delivered_at  DATETIME NULL COMMENT ''正常签收时间（状态5）；退回签收不写此字段，退回时间见 waybill_return.completed_at'',
  created_at    DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT ''下单时间'',
  updated_at    DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,

  remark  VARCHAR(255) NULL COMMENT ''用户备注'',

  PRIMARY KEY (waybill_id),
  UNIQUE KEY uk_waybill_no (waybill_no),
  KEY idx_account_time (auth_account_id, created_at),
  KEY idx_status_time (status, created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci
  ROW_FORMAT=DYNAMIC COMMENT=''运单主表'';
```');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('R-010',4,'item_category','item_category','```sql
CREATE TABLE item_category (
  item_category_id  TINYINT UNSIGNED NOT NULL COMMENT ''类别码，固定枚举，非自增'',
  category_name     VARCHAR(32)      NOT NULL COMMENT ''类别中文名，如文件/食品/数码'',
  enabled           TINYINT          NOT NULL DEFAULT 1 COMMENT ''1启用 0停用；App 下拉只取启用项'',
  PRIMARY KEY (item_category_id),
  UNIQUE KEY uk_category_name (category_name)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci
  ROW_FORMAT=DYNAMIC COMMENT=''物品类别字典表'';
```');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('R-010',5,'trace_action','trace_action','```sql
CREATE TABLE trace_action (
  trace_action_id  TINYINT UNSIGNED NOT NULL COMMENT ''动作码，固定枚举，非自增'',
  action_name      VARCHAR(32)      NOT NULL COMMENT ''动作名，如揽收/到达/派送/本人签收'',
  PRIMARY KEY (trace_action_id),
  UNIQUE KEY uk_action_name (action_name)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci
  ROW_FORMAT=DYNAMIC COMMENT=''轨迹动作字典表'';
```

动作码与结果状态对应：

| 码 | 动作 | 结果状态 |
| --- | --- | --- |
| 1 | 揽收 | 2 已揽收 |
| 2 | 到达网点/转运中心 | 3 运输中 |
| 3 | 离开网点/转运中心 | 3 运输中 |
| 4 | 派送中 | 4 派送中 |
| 5 | 投递失败 | 4 不变 |
| 6 | 本人签收 | 5 已签收 |
| 7 | 异常 | 7 异常 |
| 8 | 取消 | 6 已取消 |
| 9 | 退回 | 8 退回中 |
| 10 | 退回签收 | 9 已退回 |
| 11 | 他人代收 | 5 已签收 |
| 12 | 驿站签收 | 5 已签收 |
| 13 | 异常解除 | 恢复到异常前状态，实际值由 `status_after` 记录 |

码值 11、12 为追加，码值 13 为异常解除追加，历史码值不重编号。动作 2、3（到达/离开）的结果状态取决于运单所处阶段：正常运输时为 3，`8退回中` 的返程过站时仍为 8。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('R-010',6,'waybill_trace','waybill_trace','```sql
CREATE TABLE waybill_trace (
  waybill_trace_id  BIGINT UNSIGNED  NOT NULL AUTO_INCREMENT COMMENT ''轨迹主键，自增'',
  waybill_id        CHAR(36)         NOT NULL COMMENT ''→ waybill.waybill_id'',
  operator_type     TINYINT UNSIGNED NOT NULL COMMENT ''1系统 2物流人员 3网点 4用户'',
  operator_id       CHAR(36)         NULL     COMMENT ''操作主体ID；系统事件为 NULL'',
  operator_name     VARCHAR(64)      NULL     COMMENT ''操作者名称快照；系统事件为 NULL'',
  trace_action_id   TINYINT UNSIGNED NOT NULL COMMENT ''→ trace_action.trace_action_id，表达「在做什么」'',
  status_after      TINYINT          NOT NULL COMMENT ''事件后运单状态；未改变状态的事件填当前状态'',
  occurred_at       DATETIME         NOT NULL COMMENT ''业务发生时间'',
  created_at        DATETIME         NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT ''入库时间'',
  PRIMARY KEY (waybill_trace_id),
  KEY idx_waybill_time (waybill_id, occurred_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci
  ROW_FORMAT=DYNAMIC COMMENT=''运单轨迹表（append-only）'';
```');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('R-010',7,'cancel_reason','cancel_reason','```sql
CREATE TABLE cancel_reason (
  cancel_reason_id  TINYINT UNSIGNED NOT NULL COMMENT ''原因码，固定枚举，非自增'',
  reason_name       VARCHAR(32)      NOT NULL COMMENT ''原因名，如「信息填写错误」'',
  enabled           TINYINT          NOT NULL DEFAULT 1 COMMENT ''1启用 0停用；取消页只展示启用项'',
  PRIMARY KEY (cancel_reason_id),
  UNIQUE KEY uk_reason_name (reason_name)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci
  ROW_FORMAT=DYNAMIC COMMENT=''取消原因字典表'';
```

| 码 | 原因 | 典型发起方 |
| --- | --- | --- |
| 1 | 用户主动取消（不需要了） | 用户 |
| 2 | 信息填写错误（地址/电话） | 用户 |
| 3 | 重复下单 | 用户 |
| 4 | 超时未揽收 | 系统 |
| 5 | 违禁品/非法物品 | 网点 |
| 6 | 超区无法揽收 | 网点 |
| 7 | 其他 | 全部 |

原「超时未支付」已删除：寄付单未支付时快递员不会揽收，由「超时未揽收」统一兜底。原「收件人拒收」已删除：拒收只发生在 `4派送中`，取消流程不允许在该状态发起，语义由 `return_reason` 码 1 承载。码值已重排，本表尚未落库，无历史包袱。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('R-010',8,'waybill_cancel','waybill_cancel','```sql
CREATE TABLE waybill_cancel (
  waybill_cancel_id  CHAR(36)         NOT NULL COMMENT ''取消记录主键，UUID；每轮申请一条'',
  waybill_id         CHAR(36)         NOT NULL COMMENT ''→ waybill.waybill_id'',
  apply_round        TINYINT UNSIGNED NOT NULL DEFAULT 1 COMMENT ''申请轮次，从 1 起；驳回或撤回后再次申请递增'',
  cancel_reason_id   TINYINT UNSIGNED NOT NULL COMMENT ''→ cancel_reason.cancel_reason_id'',
  cancel_remark      VARCHAR(255)     NULL     COMMENT ''补充说明'',

  operator_type      TINYINT UNSIGNED NOT NULL COMMENT ''发起方：1系统 2物流人员 3网点 4用户'',
  operator_id        CHAR(36)         NULL     COMMENT ''发起方ID；系统事件为 NULL'',
  operator_name      VARCHAR(64)      NULL     COMMENT ''发起方名称快照'',

  status_before      TINYINT          NOT NULL COMMENT ''取消前运单状态，仅允许 1待揽收/2已揽收/3运输中/7异常'',

  cancelled_at       DATETIME         NULL     COMMENT ''生效时间；待审核、驳回或撤回时保持 NULL'',
  created_at         DATETIME         NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT ''申请即入库'',
  updated_at         DATETIME         NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,

  PRIMARY KEY (waybill_cancel_id),
  UNIQUE KEY uk_waybill_round (waybill_id, apply_round),
  KEY idx_reason_time (cancel_reason_id, created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci
  ROW_FORMAT=DYNAMIC COMMENT=''运单取消记录表'';
```

审核关系不在此表存 `approval_id`，从 `approval` 侧按 `(biz_type=2, biz_id=waybill_cancel_id)` 反查。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('R-010',9,'exception_reason','exception_reason','```sql
CREATE TABLE exception_reason (
  exception_reason_id TINYINT UNSIGNED NOT NULL COMMENT ''异常原因码，固定枚举，非自增'',
  reason_name         VARCHAR(32)      NOT NULL COMMENT ''原因名，如「违禁品」「超区」「空头物流」'',
  enabled             TINYINT          NOT NULL DEFAULT 1 COMMENT ''1启用 0停用；后台只展示启用项'',
  PRIMARY KEY (exception_reason_id),
  UNIQUE KEY uk_reason_name (reason_name)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci
  ROW_FORMAT=DYNAMIC COMMENT=''异常原因字典表'';
```

| 码 | 原因 | 典型标记方 |
| --- | --- | --- |
| 1 | 违禁品/非法物品 | 网点 |
| 2 | 超区无法派送 | 网点 |
| 3 | 地址不详 | 物流人员 |
| 4 | 联系不上收件人 | 物流人员 |
| 5 | 包装破损 | 物流人员 |
| 6 | 重量异常 | 网点 |
| 7 | 长期无人受理（空头物流） | 网点 |
| 8 | 到付超时未付 | 系统 |
| 9 | 其他 | 全部 |');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('R-010',10,'waybill_exception','waybill_exception','```sql
CREATE TABLE waybill_exception (
  waybill_exception_id CHAR(36)         NOT NULL COMMENT ''异常记录主键 UUID'',
  waybill_id           CHAR(36)         NOT NULL COMMENT ''→ waybill.waybill_id'',
  exception_reason_id  TINYINT UNSIGNED NOT NULL COMMENT ''→ exception_reason.exception_reason_id'',
  exception_remark     VARCHAR(255)     NULL     COMMENT ''补充说明'',

  operator_type        TINYINT UNSIGNED NOT NULL COMMENT ''标记方：1系统 2物流人员 3网点 4用户；系统仅用于到付超时报备'',
  operator_id          CHAR(36)         NULL     COMMENT ''标记方ID'',
  operator_name        VARCHAR(64)      NULL     COMMENT ''标记方名称快照'',

  status_before        TINYINT          NOT NULL COMMENT ''标记前运单状态'',
  created_at           DATETIME         NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT ''发生即入库'',
  updated_at           DATETIME         NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,

  PRIMARY KEY (waybill_exception_id),
  KEY idx_waybill_time (waybill_id, created_at),
  KEY idx_reason_time (exception_reason_id, created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci
  ROW_FORMAT=DYNAMIC COMMENT=''运单异常记录表'';
```');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('R-010',11,'return_reason','return_reason','```sql
CREATE TABLE return_reason (
  return_reason_id TINYINT UNSIGNED NOT NULL COMMENT ''退回原因码，固定枚举，非自增'',
  reason_name      VARCHAR(32)      NOT NULL COMMENT ''原因名，如「收件人拒收」「地址不详」'',
  enabled          TINYINT          NOT NULL DEFAULT 1 COMMENT ''1启用 0停用；后台只展示启用项'',
  PRIMARY KEY (return_reason_id),
  UNIQUE KEY uk_reason_name (reason_name)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci
  ROW_FORMAT=DYNAMIC COMMENT=''退回原因字典表'';
```

| 码 | 原因 | 典型发起方 |
| --- | --- | --- |
| 1 | 收件人拒收 | 用户 |
| 2 | 地址不详无法投递 | 物流人员 |
| 3 | 多次投递失败 | 物流人员 |
| 4 | 到付拒付 | 物流人员 |
| 5 | 违禁品退回 | 网点 |
| 6 | 其他 | 全部 |
| 7 | 运单取消退回 | 系统 |');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('R-010',12,'waybill_return','waybill_return','```sql
CREATE TABLE waybill_return (
  waybill_return_id CHAR(36)         NOT NULL COMMENT ''退回记录主键 UUID'',
  waybill_id        CHAR(36)         NOT NULL COMMENT ''→ waybill.waybill_id'',
  return_reason_id  TINYINT UNSIGNED NOT NULL COMMENT ''→ return_reason.return_reason_id'',
  return_remark     VARCHAR(255)     NULL     COMMENT ''补充说明'',

  operator_type     TINYINT UNSIGNED NOT NULL COMMENT ''发起方：2物流人员 3网点 4用户'',
  operator_id       CHAR(36)         NULL     COMMENT ''发起方ID'',
  operator_name     VARCHAR(64)      NULL     COMMENT ''发起方名称快照'',

  status_before     TINYINT          NOT NULL COMMENT ''发起前运单状态，仅允许 3运输中/4派送中/7异常；3 只由取消联动写入'',
  completed_at      DATETIME         NULL     COMMENT ''退回签收时间，对应状态 9；未签收为 NULL'',
  created_at        DATETIME         NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT ''发起即入库'',
  updated_at        DATETIME         NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,

  PRIMARY KEY (waybill_return_id),
  KEY idx_waybill_time (waybill_id, created_at),
  KEY idx_reason_time (return_reason_id, created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci
  ROW_FORMAT=DYNAMIC COMMENT=''运单退回记录表'';
```');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('R-010',13,'approval','approval','```sql
CREATE TABLE approval (
  approval_id          CHAR(36)    NOT NULL COMMENT ''审核记录主键，UUID'',
  biz_type             TINYINT UNSIGNED NOT NULL COMMENT ''业务类型（全库统一词表）：2运单取消单 3员工入职申请单'',
  biz_id               CHAR(36)    NOT NULL COMMENT ''业务记录主键：biz_type=2 时为 waybill_cancel.waybill_cancel_id；biz_type=3 时为 staff_apply.staff_apply_id'',
  status               TINYINT     NOT NULL DEFAULT 1 COMMENT ''1待审核 2通过 3驳回 4已撤回'',

  apply_operator_type  TINYINT UNSIGNED NOT NULL COMMENT ''申请人类型：1系统 2物流人员 3网点 4用户'',
  apply_operator_id    CHAR(36)    NULL     COMMENT ''申请人ID；系统事件为 NULL'',
  apply_operator_name  VARCHAR(64) NULL     COMMENT ''申请人名称快照'',
  apply_remark         VARCHAR(255) NULL    COMMENT ''申请说明'',

  audit_operator_type  TINYINT UNSIGNED NULL COMMENT ''审核人类型，同申请人词表'',
  audit_operator_id    CHAR(36)    NULL     COMMENT ''审核人ID'',
  audit_operator_name  VARCHAR(64) NULL     COMMENT ''审核人名称快照；系统审核时为 NULL'',
  audit_remark         VARCHAR(255) NULL    COMMENT ''审核意见，驳回时填原因'',

  audited_at           DATETIME    NULL     COMMENT ''审核完成时间；待审核为 NULL'',
  created_at           DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT ''申请即入库'',
  updated_at           DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,

  PRIMARY KEY (approval_id),
  UNIQUE KEY uk_biz (biz_type, biz_id),
  KEY idx_status_time (status, created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci
  ROW_FORMAT=DYNAMIC COMMENT=''通用审核记录表'';
```');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('R-010',14,'logistics_site','logistics_site','```sql
CREATE TABLE logistics_site (
  logistics_site_id        CHAR(36)     NOT NULL COMMENT ''网点主键，UUID；轨迹 operator_type=3 时作为 operator_id'',
  site_code                VARCHAR(20)  NOT NULL COMMENT ''对外网点编码，如 HZ-XH-01；唯一且不回收，停用后仍占用'',
  site_name                VARCHAR(64)  NOT NULL COMMENT ''网点名称；轨迹 operator_name 的取值来源'',
  site_type                TINYINT UNSIGNED NOT NULL COMMENT ''1营业网点(揽收+派送) 2转运中心 3驿站/自提点'',
  parent_logistics_site_id CHAR(36)     NULL     COMMENT ''上级网点 → logistics_site.logistics_site_id；转运中心为 NULL，营业网点指向转运中心，驿站指向营业网点'',

  -- ===== 营业地址：复用地理缓存，本表只存门牌 =====
  geo_address_id           CHAR(36)     NOT NULL COMMENT ''→ geo_address.geo_address_id；省市区/adcode/坐标由缓存提供'',
  detail_addr              VARCHAR(200) NOT NULL COMMENT ''营业场所门牌，网点唯一可送达依据'',

  contact_phone            VARCHAR(20)  NULL COMMENT ''对外联系电话'',
  leader_name              VARCHAR(32)  NULL COMMENT ''当前负责人姓名；与 logistics_staff_id 在变更负责人时同一次写入'',
  logistics_staff_id       CHAR(36)     NULL COMMENT ''负责人 → logistics_staff.logistics_staff_id；待数据回填'',

  enabled    TINYINT  NOT NULL DEFAULT 1 COMMENT ''1启用 0停用；不删行，历史轨迹仍需渲染'',
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,

  PRIMARY KEY (logistics_site_id),
  UNIQUE KEY uk_site_code (site_code),
  KEY idx_type (site_type),
  KEY idx_parent (parent_logistics_site_id),
  KEY idx_geo (geo_address_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci
  ROW_FORMAT=DYNAMIC COMMENT=''物流网点表（营业网点/转运中心/驿站）'';
```

层级约束由应用层校验（数据库只保证引用存在）：

| `site_type` | `parent_logistics_site_id` |
| --- | --- |
| 2 转运中心 | 必须 NULL |
| 1 营业网点 | 必须指向 `site_type=2` |
| 3 驿站/自提点 | 必须指向 `site_type=1` |');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('R-010',15,'logistics_site_area','logistics_site_area','```sql
CREATE TABLE logistics_site_area (
  logistics_site_area_id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT ''分区主键，自增；纯关联表，无可单独引用的业务身份'',
  logistics_site_id      CHAR(36)        NOT NULL COMMENT ''→ logistics_site.logistics_site_id，必须是 site_type=1 的营业网点'',
  adcode                 CHAR(6)         NOT NULL COMMENT ''揽派责任区县码；一个区县只归属一个营业网点'',
  created_at             DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at             DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (logistics_site_area_id),
  UNIQUE KEY uk_adcode (adcode),
  KEY idx_site (logistics_site_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci
  ROW_FORMAT=DYNAMIC COMMENT=''营业网点揽派责任区表（区县 → 营业网点，1:N）'';
```

反查链路：`waybill.sender_adcode` → 揽收营业网点；`waybill.receiver_adcode` → 派送营业网点。驿站不参与反查，由 App 按 `geo_address.lng/lat` 就近选取。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('R-010',16,'状态流转规则','状态流转规则','| 状态 | 可跳转到 |
| --- | --- |
| 1 待揽收 | 2, 6, 7 |
| 2 已揽收 | 3, 6, 7 |
| 3 运输中 | 3, 4, 7, 8 |
| 4 派送中 | 4, 5, 7, 8 |
| 5 已签收 | 终态 |
| 6 已取消 | 终态 |
| 7 异常 | 3, 4, 6, 8 |
| 8 退回中 | 8, 9, 7 |
| 9 已退回 | 终态 |

三处自跳转：`3→3` 到达/离开转运中心、`4→4` 投递失败、`8→8` 退回途中过转运中心。均为状态不变但需留轨迹的事件。

`3→6` 不开放：运输中取消必须走 `3→8` 并写退回单，货的返程轨迹不能断。`7→6` 是否允许由最近一条 `waybill_exception.status_before` 决定，见上文异常规则。

进入 `5已签收` 的动作有三个：`6本人签收`、`11他人代收`、`12驿站签收`。三者结果状态相同，靠 `trace_action_id` 区分，不新增状态值。

进入 `7异常` 必须同时写一条 `waybill_exception`；进入 `8退回中` 必须同时写一条 `waybill_return`。轨迹与业务表在同一事务写入。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('R-010',17,'未决事项','未决事项','统一见 `待办/快递业务待办.md` 的「设计未决」小节。本文件只保留已裁决口径与表结构，不再逐条挂未决。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('R-011',1,'正文','正文','');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('R-011',2,'已裁决口径','已裁决口径','### 定位

- 支付服务独立微服务，库 `fish_payment`，不只服务运单，用 `biz_type + biz_id` 多态关联业务。
- `biz_type` 使用全库统一词表：`1运单 2运单取消单 3员工入职申请单 4员工离职 5退回运费`；本服务只处理 1 与 5。
- 服务间调用统一服务码：`1认证 2物流 3支付 4短信`。
- 金额单位元，`DECIMAL(10,2)`；`biz_type=1` 时直接取 `waybill.total_amount`，`biz_type=5` 时按 `price_rule` 重算退回运费。

### 支付单

- 一个业务可有多条支付单（失败重试），但**只能有一条成功**，由 `paid_biz_key` 唯一键保证。
- 状态：`1待支付 2已支付 3支付失败 4已关闭 5已全额退款 6已超时待介入`。
- 支付成功判定只有两个来源：渠道异步回调、主动查单。前端上报一律不信。
- 结算用条件更新抢唯一赢家：`UPDATE ... WHERE payment_no=? AND status IN (1,3,4,6)`，影响行数为 1 才继续。
- `status=4 已关闭` 只是本地超时展示，渠道侧可能仍放行支付：迟到回调允许从 4 进入 2，并在 `pay_remark` 记「关闭后迟到支付」。渠道下单参数同时设 `timeout_express=30m`，让渠道侧也拒绝超时支付。
- `payment_no` 纯字母数字，直接作为渠道 `out_trade_no`，避免渠道字符集限制。
- 超时判失败不阻止迟到成功：条件更新允许从 6 进入 2。
- 复活原单：到付超时人工介入走 `6→1`（`remind_count=0`、`expire_at=now()+48h`、重新生成 `pay_token`）；退回运费欠费结清走 `4→1`（`expire_at=now()+24h`、`closed_at=NULL`）。两者都不新建支付单，避免旧单永远停在 4/6 导致欠费拦截无法解除。
- 支付成功撞 `uk_paid_biz`：说明该业务已有成功支付单，本单不写 `paid_biz_key`，置 `status=2`、`pay_remark=''重复支付，待人工退款''`；渠道已收款必须留账。

### 匿名付款

- 到付时收件人可能没有 App 账号，`payer_type=2`，`payer_account_id` 为 NULL。
- 匿名付款靠一次性令牌：`pay_token` 随机 32 字节，有效期与 `expire_at` 一致（到付 48 小时），支付成功或过期后置 NULL。
- 令牌只授权「付这一单」，不携带身份，不能查询其他运单。
- 二维码由快递员 App 展示；同一条链接可短信发送到 `waybill.receiver_phone`。
- 到付单在运单进入 `4派送中` 时才创建，48 小时从开始派送算，不在下单时建单。
- 寄付单在下单成功后立即创建，有效期 30 分钟；到付单在进入 `4派送中` 时创建，有效期 48 小时。
- 到付单必须 `status=2` 才允许签收；未支付只能拒收并转退回。

### 超时的两种含义

- `expire_at` 是**单次支付凭证的有效期**，也是 `pay_token` 的有效期：寄付 App 支付取 30 分钟，到付匿名支付取 48 小时。两者语义相同，不再单列令牌过期时间。
- `status=6 已超时待介入` 只用于到付：48 小时催付期满后进入，此时 `pay_token` 置 NULL。
- 寄付单过期直接置 `4 已关闭`，不进入 6。

### 催付与报备

- 到付单每 8 小时提醒一次，最多 6 次（第 8/16/24/32/40/48 小时）。
- 建单时 `next_remind_at = created_at + 8h`；寄付单该列为 NULL。
- 并发防重不靠唯一索引，靠 `remind_count` 乐观锁：`UPDATE payment SET remind_count=remind_count+1, next_remind_at=? WHERE payment_id=? AND remind_count=? AND next_remind_at<=NOW()`，影响行数为 1 才发短信。发送失败不回滚计数，下一次定时任务按 `next_remind_at` 继续，不会重复发同一轮。
- 第 6 次提醒文案不带支付链接（此时 `expire_at` 已到），改为提示联系快递员；随后 `status=6`、`pay_token=NULL`、`next_remind_at=NULL`，写 `payment_outbox` 报备事件。
- 物流服务收到报备后：写 `waybill_exception`（原因码 8 到付超时未付，系统标记）→ 运单置 `7异常` → 写轨迹。

### 退款

- 运单进入 `6已取消` 或 `8退回中` 时，物流服务在同一事务写 `event_outbox.event_type=3 业务终止`，支付服务据此结算该运单的支付单。
- 消费逻辑：按 `waybill_id` 查 `biz_type=1` 的支付单；`status IN (1,3,6)` 置 `4已关闭`；`status=2` 创建全额退款；无支付单直接返回成功。
- `refund_source` 由事件 `biz_type` 映射：`2运单取消单 → 1运单取消`，`1运单 → 4运单退回`（拒收、退回）。
- 当前策略为**全额原路退**：`refund.amount` 恒等于 `payment.amount`，代码校验，表结构保留金额列。
- 退款成功同一事务更新 `refund.status=2`、`refund.refunded_at`、`payment.status=5`。
- `refund.refund_source` 是触发来源枚举，不是业务对象词表；业务对象通过 `payment.biz_type + biz_id` 反查。取值：`1运单取消 2异常处理 3人工 4运单退回`。
- **防重复退款**：`refund` 对 `payment_id` 建唯一键。当前全额策略下，一个支付单最多一条退款单；创建时撞键直接复用已有记录。未来支持部分退款时，把唯一键改为 `(payment_id, refund_no)`。

### 退回运费

- 退回运输由寄出者二次付费，`biz_type=5`、`biz_id=waybill_return_id`，与原运单的 `1:waybill_id` 不冲突。
- 付款人固定为寄出者：`payer_type=1`、`payer_account_id=waybill.auth_account_id`、`payer_phone` 取寄件人手机号快照。
- 金额按当前 `price_rule` 重算运费，不含保价费；不取原运单的 `freight_amount` 快照，因为规则可能已改价。
- 建单时机：物流服务创建 `waybill_return` 时调用支付服务。
- `expire_at` 取 48 小时，不是寄付的 30 分钟。
- **不阻塞退回运输**：未支付只标记欠费并短信催付，货照常退回；欠费处置见下节。
- 原支付单照常全额退款（`refund_source=4 运单退回`），两笔资金互不影响。
- 欠费催收用 `payment_reminder.remind_type=2` 留痕：第 1、3、7 天各一条，以 `payment.closed_at` 为基准计算，发送前按 `(payment_id, remind_type=2, remind_no)` 判重，且只统计 `created_at >= payment.closed_at` 的记录（复活后重新计周期）。

### 退回运费欠费处置

- 支付单过 `expire_at` 仍未支付时置 `4已关闭`，即视为欠费；不阻塞退回运输。
- 催收节奏：第 1、3、7 天各发一条短信，模板 `ARREARS_REMIND`；用 `payment_reminder.remind_type=2` 留痕，以 `payment.closed_at` 为基准按天计算，发送前按 `(payment_id, remind_type=2, remind_no)` 判重，且只统计 `created_at >= payment.closed_at` 的记录。
- **硬拦截**：下单前查该账号是否存在未结清的 `biz_type=5` 支付单（`status IN (3,4)`），有则拒绝下单；支付服务调用失败按 fail-open 处理，不阻断下单，记告警。
- **结清入口**：`GET /payment/arrears?authAccountId=...` 查询未结清账单，`POST /payment/arrears/{paymentId}/pay` 把原单 `4→1`（顺延 24 小时、清空 `closed_at`）并返回支付参数；不新建支付单，避免旧单永远为 4。
- 欠费不新增表，状态从 `payment` 推导。

### 跨服务一致性

- 支付服务对物流服务的通知走 `payment_outbox`，与业务写入同一本地事务。
- `payment_outbox` 只保留两个事件：`1 到付超时报备`、`2 退款完成`。支付成功与支付失败不投递——运单不存支付状态，物流侧无动作可做。
- 物流服务处理事件必须幂等：按 `(event_type, payment_id)` 或 `(event_type, refund_id)` 去重，重复投递不重复写 `waybill_exception`。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('R-011',3,'payment','payment','```sql
CREATE TABLE payment (
  payment_id       CHAR(36)      NOT NULL COMMENT ''支付单主键 UUID'',
  payment_no       VARCHAR(32)   NOT NULL COMMENT ''对外支付单号：P+yyMMdd+8位日序号，纯字母数字，直接作渠道 out_trade_no'',
  biz_type         TINYINT UNSIGNED NOT NULL COMMENT ''业务类型（全库统一词表）：1运单 5退回运费'',
  biz_id           CHAR(36)      NOT NULL COMMENT ''业务主键：biz_type=1 时为 waybill.waybill_id；biz_type=5 时为 waybill_return.waybill_return_id'',

  payer_type       TINYINT UNSIGNED NOT NULL DEFAULT 1 COMMENT ''付款人类型：1账号 2匿名（扫码链接）'',
  payer_account_id CHAR(36)      NULL     COMMENT ''付款账号 → auth_account.auth_account_id；payer_type=2 时为 NULL'',
  payer_phone      VARCHAR(20)   NULL     COMMENT ''付款人手机号快照；匿名时取运单收件人手机号'',

  amount           DECIMAL(10,2) NOT NULL COMMENT ''应付金额，单位元，取运单下单快照'',
  pay_channel      TINYINT UNSIGNED NOT NULL COMMENT ''1模拟支付 2支付宝沙箱 3微信'',
  status           TINYINT       NOT NULL DEFAULT 1 COMMENT ''1待支付 2已支付 3支付失败 4已关闭 5已全额退款 6已超时待介入；4→1 仅限 biz_type=5 欠费结清，6→1 仅限到付人工介入'',
  channel_trade_no VARCHAR(64)   NULL     COMMENT ''渠道交易号；模拟支付为空'',
  paid_biz_key     VARCHAR(80)   NULL     COMMENT ''成功占位：成功时填 biz_type:biz_id；唯一键保证同一业务只有一条成功支付；重复支付不填此列'',
  pay_remark       VARCHAR(255)  NULL     COMMENT ''失败原因或渠道返回信息；关闭后迟到支付记「关闭后迟到支付」'',

  pay_token        VARCHAR(64)   NULL     COMMENT ''匿名付款令牌，32 字节随机串；成功或过期后置 NULL'',
  remind_count     TINYINT UNSIGNED NOT NULL DEFAULT 0 COMMENT ''已发送催付提醒次数，上限 6；同时是定时任务的乐观锁版本号'',
  next_remind_at   DATETIME      NULL     COMMENT ''下次催付时间；已支付、已关闭或停止提醒为 NULL'',

  expire_at        DATETIME      NOT NULL COMMENT ''单次支付凭证有效期，也是 pay_token 有效期：寄付 30 分钟，到付匿名 48 小时；复活原单时按规则顺延'',
  paid_at          DATETIME      NULL     COMMENT ''支付成功时间'',
  closed_at        DATETIME      NULL     COMMENT ''关闭时间；欠费结清复活原单时清空'',
  created_at       DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at       DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,

  PRIMARY KEY (payment_id),
  UNIQUE KEY uk_payment_no (payment_no),
  UNIQUE KEY uk_channel_trade (pay_channel, channel_trade_no),
  UNIQUE KEY uk_paid_biz (paid_biz_key),
  UNIQUE KEY uk_pay_token (pay_token),
  KEY idx_biz (biz_type, biz_id),
  KEY idx_status_expire (status, expire_at),
  KEY idx_remind (status, next_remind_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci
  ROW_FORMAT=DYNAMIC COMMENT=''支付单表'';
```');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('R-011',4,'refund','refund','```sql
CREATE TABLE refund (
  refund_id         CHAR(36)      NOT NULL COMMENT ''退款单主键 UUID'',
  refund_no         VARCHAR(32)   NOT NULL COMMENT ''对外退款单号，唯一'',
  payment_id        CHAR(36)      NOT NULL COMMENT ''→ payment.payment_id；退款挂在支付单上'',
  amount            DECIMAL(10,2) NOT NULL COMMENT ''退款金额；当前策略恒等于支付金额'',
  refund_source     TINYINT UNSIGNED NOT NULL COMMENT ''触发来源：1运单取消 2异常处理 3人工 4运单退回；业务对象经 payment 反查'',
  reason            VARCHAR(128)  NULL     COMMENT ''退款原因，业务方传入文本'',
  status            TINYINT       NOT NULL DEFAULT 1 COMMENT ''1待退款 2已退款 3退款失败'',
  channel_refund_no VARCHAR(64)   NULL     COMMENT ''渠道退款流水号，唯一'',
  refunded_at       DATETIME      NULL     COMMENT ''退款成功时间'',
  refund_remark     VARCHAR(255)  NULL     COMMENT ''失败原因'',
  created_at        DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at        DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,

  PRIMARY KEY (refund_id),
  UNIQUE KEY uk_refund_no (refund_no),
  UNIQUE KEY uk_payment (payment_id),
  UNIQUE KEY uk_channel_refund (channel_refund_no)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci
  ROW_FORMAT=DYNAMIC COMMENT=''退款单表'';
```

`uk_payment` 是当前全额退款策略下的防重核心：一个支付单最多一条退款单。未来支持部分退款时改为 `(payment_id, refund_no)`。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('R-011',5,'payment_reminder','payment_reminder','```sql
CREATE TABLE payment_reminder (
  payment_reminder_id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT ''提醒记录主键，自增'',
  payment_id          CHAR(36)        NOT NULL COMMENT ''→ payment.payment_id'',
  remind_type         TINYINT UNSIGNED NOT NULL DEFAULT 1 COMMENT ''1到付催付 2退回运费欠费催收'',
  remind_no           TINYINT UNSIGNED NOT NULL COMMENT ''第几次提醒：到付 1..6，欠费 1..3（第1/3/7天）'',
  send_channel        TINYINT UNSIGNED NOT NULL COMMENT ''1短信'',
  target_phone        VARCHAR(20)     NOT NULL COMMENT ''接收手机号，发送时快照'',
  result              TINYINT UNSIGNED NOT NULL COMMENT ''1成功 2失败'',
  fail_reason         VARCHAR(128)    NULL     COMMENT ''失败原因'',
  created_at          DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT ''发送时间，即时发送无需另设 sent_at'',

  PRIMARY KEY (payment_reminder_id),
  KEY idx_payment_remind (payment_id, remind_type, remind_no),
  KEY idx_payment_time (payment_id, created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci
  ROW_FORMAT=DYNAMIC COMMENT=''支付催付提醒记录表（到付/欠费）'';
```

到付并发防重由 `payment.remind_count` 乐观锁承担，本表不设唯一键：发送失败也要留痕，且下一次定时任务允许重试同一轮。欠费催收按 `(payment_id, remind_type=2, remind_no)` 判重。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('R-011',6,'payment_outbox','payment_outbox','```sql
CREATE TABLE payment_outbox (
  payment_outbox_id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT ''事件主键，自增'',
  target_service    TINYINT UNSIGNED NOT NULL COMMENT ''目标服务：2物流；服务码全库统一'',
  event_type        TINYINT UNSIGNED NOT NULL COMMENT ''本表独立事件词表：1到付超时报备 2退款完成；不与 event_outbox 共用'',
  biz_type          TINYINT UNSIGNED NOT NULL COMMENT ''业务类型（全库统一词表）：1运单 5退回运费'',
  biz_id            CHAR(36)        NOT NULL COMMENT ''业务主键'',
  payment_id        CHAR(36)        NULL     COMMENT ''关联支付单'',
  refund_id         CHAR(36)        NULL     COMMENT ''关联退款单'',
  status            TINYINT         NOT NULL DEFAULT 1 COMMENT ''1待投递 2已投递 3待重试 4已放弃'',
  retry_count       TINYINT UNSIGNED NOT NULL DEFAULT 0 COMMENT ''已重试次数'',
  next_retry_at     DATETIME        NULL     COMMENT ''下次重试时间；待投递为 NULL'',
  last_error        VARCHAR(255)    NULL     COMMENT ''最近一次失败原因'',
  created_at        DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at        DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,

  PRIMARY KEY (payment_outbox_id),
  KEY idx_status_next (status, next_retry_at),
  KEY idx_biz (biz_type, biz_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci
  ROW_FORMAT=DYNAMIC COMMENT=''支付服务事件投递表（Outbox）'';
```');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('R-011',7,'支付成功后的动作','支付成功后的动作','```
① UPDATE payment SET status=2, paid_at=now(), channel_trade_no=?, paid_biz_key=CONCAT(biz_type,'':'',biz_id)
   WHERE payment_no=? AND status IN (1,3,4,6)
   影响行数 = 0 → 已是终态，按幂等直接返回成功
② 不写 payment_outbox
COMMIT
```

支付成功不驱动物流侧任何状态变更：寄付成功后运单仍是 `1待揽收`，到付成功后运单仍在 `4派送中`。运单不存支付快照，需要展示支付状态时由调用方按 `biz_type=1 + waybill_id` 查支付服务。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('R-011',8,'到付超时报备','到付超时报备','```
① UPDATE payment SET status=6, pay_token=NULL, next_remind_at=NULL
   WHERE payment_id=? AND status=1 AND remind_count>=6
② INSERT payment_outbox (target_service=2, event_type=1, biz_type=1, biz_id=waybill_id, payment_id=?)
COMMIT
```

物流服务收到后在同一事务写 `waybill_exception`（原因码 8）→ 运单置 `7异常` → 写轨迹。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('R-011',9,'业务终止消费','业务终止消费','```
① 按 waybill_id 查 payment WHERE biz_type=1 AND biz_id=waybill_id
② status IN (1,3,6) → UPDATE status=4, closed_at=now()
③ status=2 → INSERT refund (payment_id, amount=payment.amount, refund_source=由事件 biz_type 映射)
   撞 uk_payment 直接复用已有退款单
④ 无支付单 → 直接返回成功
```

消费必须幂等：重复投递不会重复关单或重复退款；退款单存在即视为已完成。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('R-011',10,'未决事项','未决事项','统一见 `待办/快递业务待办.md` 的「设计未决」小节。本文件只保留已裁决口径与表结构。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('R-012',1,'正文','正文','');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('R-012',2,'已裁决口径','已裁决口径','### 路由模型

- **静态分级路由，不实时计算**。线路与规则预先配置，运行时只做查询。
- 线路两端必须是网点（`logistics_site`），不能指向自由地址。
- 运输时**逐跳查询**，不在运单上预存完整路径。
- 可达性不是「目的地有没有网点」，而是「收件区县是否被营业网点覆盖」：下单时用 `receiver_adcode` 查 `logistics_site_area`，查不到即超区，拒绝下单。
- 支线与默认路由规则由系统按网点层级生成；干线、例外规则、区县覆盖由管理员配置。
- 线路与规则均不物理删除，停用置 `enabled=0`；历史交接单存网点与车牌快照，不受改线影响。

### 线路约束

- `1支线`：一端是营业网点（`site_type=1`），另一端是转运中心（`site_type=2`），方向不限。
- `2干线`：两端都是转运中心。
- 驿站（`site_type=3`）不参与路由，只作为末端派送方式。
- 同一起终点同一类型只允许一条线路，不拆班次；发车时间记在交接单上。

### 车辆

- 公司车辆单独建表，交接单引用 `vehicle_id` + 车牌快照。
- 支线车归营业网点，干线车归转运中心，由应用层校验。
- 派车时校验 `vehicle.status=1`，维修或停用的车不能建交接单。
- 不做年检、保险、保养、GPS、油耗、装载率统计。

### 交接

- 一张交接单对应一趟车（一车多票），运单明细在 `handover_item`。
- 交接单记录交出/接收网点快照、车牌快照、交接人姓名快照、司机姓名快照。
- 到达时更新 `arrived_at` 与 `status=2`。
- 司机字段先留，司机申请渠道尚未开放（`logistics_staff.staff_role=3` 有码值，无入口）。

### 退回路由

- **原路返回为主**：按正向已完成的 `handover` 段倒序逐段逆向，不重新规划路径。
- 每段交换起点终点，`direction=2`；同一条 `transport_line` 双向使用，逆序时起终点与线路定义相反是合法的。
- 正向已停用的线路，退回仍可使用；正向建单仍要求线路 `enabled=1`。
- 网点停用后查 `logistics_site_merge` 解引用，把起终点替换为最终网点；撤并链最多 5 层。
- 只有「撤并替换后线路不存在」时才用 `route_rule` 兜底，按寄件 adcode 查下一跳；仍查不到则转人工。
- 退回终点是原揽收网点（经撤并解引用后的网点），不按 adcode 重新选择。
- 在途退回（`3运输中` 发起）不中断当前段：正向 `status=1` 的在途段不参与逆向，等它到达后再从该段终点开始退回。
- 退回运费由寄出者二次支付，**不阻塞退回运输**；欠费只标记，支付细节见 `支付表草稿.md`。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('R-012',3,'transport_line','transport_line','```sql
CREATE TABLE transport_line (
  transport_line_id CHAR(36)         NOT NULL COMMENT ''线路主键 UUID'',
  line_code         VARCHAR(24)      NOT NULL COMMENT ''线路编码，如 ZX-HZ-SH-01；唯一且不回收'',
  origin_site_id    CHAR(36)         NOT NULL COMMENT ''起点网点 → logistics_site.logistics_site_id'',
  dest_site_id      CHAR(36)         NOT NULL COMMENT ''终点网点 → logistics_site.logistics_site_id'',
  line_type         TINYINT UNSIGNED NOT NULL COMMENT ''1支线(营业网点↔转运中心) 2干线(转运中心↔转运中心)'',
  transit_hours     SMALLINT UNSIGNED NOT NULL COMMENT ''标准时效，小时'',
  enabled           TINYINT          NOT NULL DEFAULT 1 COMMENT ''1启用 0停用；不删行，历史交接单仍需渲染'',
  created_at        DATETIME         NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at        DATETIME         NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (transport_line_id),
  UNIQUE KEY uk_line_code (line_code),
  UNIQUE KEY uk_origin_dest (origin_site_id, dest_site_id, line_type),
  KEY idx_origin (origin_site_id, enabled),
  KEY idx_dest (dest_site_id, enabled)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci
  ROW_FORMAT=DYNAMIC COMMENT=''运输线路表'';
```');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('R-012',4,'route_rule','route_rule','```sql
CREATE TABLE route_rule (
  route_rule_id      CHAR(36)     NOT NULL COMMENT ''规则主键 UUID'',
  current_site_id    CHAR(36)     NOT NULL COMMENT ''当前网点 → logistics_site.logistics_site_id；只允许 site_type=1/2'',
  dest_adcode_prefix VARCHAR(6)   NOT NULL COMMENT ''目的地区划前缀，如 33（省）、3301（市）、330106（区县）'',
  transport_line_id  CHAR(36)     NOT NULL COMMENT ''下一跳线路 → transport_line.transport_line_id'',
  enabled            TINYINT      NOT NULL DEFAULT 1 COMMENT ''1启用 0停用'',
  created_at         DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at         DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (route_rule_id),
  UNIQUE KEY uk_site_prefix (current_site_id, dest_adcode_prefix),
  KEY idx_line (transport_line_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci
  ROW_FORMAT=DYNAMIC COMMENT=''路由规则表'';
```

匹配方式：`收件 adcode LIKE CONCAT(dest_adcode_prefix, ''%'')`，按 `CHAR_LENGTH(dest_adcode_prefix)` 倒序取第一条。`dest_adcode_prefix` 只允许 2、4、6 位，分别对应省、市、区县；最长前缀优先。数据量小，全表扫描可接受，不为前缀匹配单独建索引。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('R-012',5,'logistics_site_merge','logistics_site_merge','```sql
CREATE TABLE logistics_site_merge (
  logistics_site_merge_id CHAR(36)     NOT NULL COMMENT ''撤并记录主键 UUID'',
  from_site_id            CHAR(36)     NOT NULL COMMENT ''被撤并网点 → logistics_site.logistics_site_id'',
  to_site_id              CHAR(36)     NOT NULL COMMENT ''并入网点 → logistics_site.logistics_site_id'',
  merged_at               DATETIME     NOT NULL COMMENT ''撤并生效时间'',
  operator_name           VARCHAR(64)  NULL     COMMENT ''操作人姓名快照'',
  created_at              DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (logistics_site_merge_id),
  KEY idx_from_time (from_site_id, merged_at),
  KEY idx_to (to_site_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci
  ROW_FORMAT=DYNAMIC COMMENT=''网点撤并记录表'';
```

网点表不加字段，撤并历史全部留在本表。查询最新去向：

```sql
SELECT to_site_id
FROM logistics_site_merge
WHERE from_site_id = ?
ORDER BY merged_at DESC
LIMIT 1
```

解引用算法：

```
site = 原网点
depth = 0
while site.enabled = 0 and depth < 5:
    merge = 查 from_site_id = site 的最新记录
    if merge is null: 纯停用，转人工
    site = merge.to_site_id
    depth++
if depth >= 5: 撤并链异常，转人工
return site
```

三种情况分开：

| `enabled` | 撤并记录 | 处理 |
| --- | --- | --- |
| 1 | — | 直接使用 |
| 0 | 有 | 跳到新网点，继续解引用 |
| 0 | 无 | 纯停用，无人接收，转人工 |

撤并只允许同 `site_type` 之间进行。一个事务内做五件事：

1. 旧网点置 `enabled=0`；
2. 写一条 `logistics_site_merge`；
3. 若两者都是 `site_type=1`，把 `logistics_site_area` 中旧网点负责的区县改到新网点；
4. 把下级网点的 `parent_logistics_site_id` 从旧网点改到新网点；
5. 把 `logistics_staff.logistics_site_id`、`vehicle.logistics_site_id` 从旧网点改到新网点。

正向下单反查因此永远命中可用网点，退回原路则靠历史表解引用。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('R-012',6,'vehicle','vehicle','```sql
CREATE TABLE vehicle (
  vehicle_id        CHAR(36)         NOT NULL COMMENT ''车辆主键 UUID'',
  plate_no          VARCHAR(16)      NOT NULL COMMENT ''车牌号，唯一；含新能源 8 位牌'',
  vehicle_type      TINYINT UNSIGNED NOT NULL COMMENT ''1面包车 2厢式货车 3卡车'',
  load_weight       DECIMAL(10,3)    NOT NULL COMMENT ''核定载重 kg'',
  logistics_site_id CHAR(36)         NOT NULL COMMENT ''归属网点 → logistics_site.logistics_site_id；支线车归营业网点，干线车归转运中心'',
  status            TINYINT          NOT NULL DEFAULT 1 COMMENT ''1可用 2维修 3停用；停用不删行'',
  created_at        DATETIME         NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at        DATETIME         NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (vehicle_id),
  UNIQUE KEY uk_plate_no (plate_no),
  KEY idx_site_status (logistics_site_id, status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci
  ROW_FORMAT=DYNAMIC COMMENT=''公司车辆表'';
```');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('R-012',7,'handover','handover','```sql
CREATE TABLE handover (
  handover_id       CHAR(36)     NOT NULL COMMENT ''交接单主键 UUID'',
  handover_no       VARCHAR(24)  NOT NULL COMMENT ''交接单号：HO+yyMMdd+6位日序号'',
  transport_line_id CHAR(36)     NOT NULL COMMENT ''→ transport_line.transport_line_id'',
  direction         TINYINT UNSIGNED NOT NULL DEFAULT 1 COMMENT ''运输方向：1正向 2退回'',
  from_site_id      CHAR(36)     NOT NULL COMMENT ''交出网点快照 → logistics_site.logistics_site_id'',
  to_site_id        CHAR(36)     NOT NULL COMMENT ''接收网点快照 → logistics_site.logistics_site_id'',
  vehicle_id        CHAR(36)     NULL     COMMENT ''→ vehicle.vehicle_id；无车运输为空'',
  vehicle_plate     VARCHAR(16)  NULL     COMMENT ''车牌快照，发车时写入，之后不随车辆换牌更新'',
  driver_staff_id   CHAR(36)     NULL     COMMENT ''司机 → logistics_staff.logistics_staff_id；渠道未开放时为空'',
  driver_name       VARCHAR(32)  NULL     COMMENT ''司机姓名快照'',
  operator_name     VARCHAR(64)  NULL     COMMENT ''交接人姓名快照；与司机可能不是同一人'',
  departed_at       DATETIME     NOT NULL COMMENT ''发车时间'',
  arrived_at        DATETIME     NULL     COMMENT ''到达时间；在途为 NULL'',
  status            TINYINT      NOT NULL DEFAULT 1 COMMENT ''1在途 2已到达'',
  created_at        DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at        DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (handover_id),
  UNIQUE KEY uk_handover_no (handover_no),
  KEY idx_line_time (transport_line_id, departed_at),
  KEY idx_status (status),
  KEY idx_from_time (from_site_id, departed_at),
  KEY idx_to_time (to_site_id, departed_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci
  ROW_FORMAT=DYNAMIC COMMENT=''交接单表'';
```');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('R-012',8,'handover_item','handover_item','```sql
CREATE TABLE handover_item (
  handover_item_id CHAR(36) NOT NULL COMMENT ''明细主键 UUID'',
  handover_id      CHAR(36) NOT NULL COMMENT ''→ handover.handover_id'',
  waybill_id       CHAR(36) NOT NULL COMMENT ''→ waybill.waybill_id'',
  loaded_at        DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT ''装车时间'',
  PRIMARY KEY (handover_item_id),
  UNIQUE KEY uk_handover_waybill (handover_id, waybill_id),
  KEY idx_waybill_time (waybill_id, loaded_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci
  ROW_FORMAT=DYNAMIC COMMENT=''交接单明细表'';
```');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('R-012',9,'转运流程','转运流程','```
揽收网点装车
  → 查 route_rule：current_site_id=揽收网点，收件 adcode 最长前缀匹配
  → 命中 transport_line
  → 校验 vehicle.status=1
  → 建 handover（status=1）+ handover_item
  → 写轨迹「离开」，operator_type=3、operator_id=交出网点

到达下一站
  → handover.arrived_at=now()、status=2
  → 写轨迹「到达」，operator_type=3、operator_id=接收网点
  → 若接收网点就是派送网点，运单仍是 3运输中

快递员开始派送
  → 写轨迹「派送中」（动作码 4），运单置 4派送中
```

到达派送网点不等于开始派送：两者之间可能隔夜或排队，轨迹分开写，`status_after` 分别是 3 和 4。

查「这票货现在在哪」：按 `waybill_id` 取最新 `handover_item`，再取对应 `handover.status=1` 的记录；没有在途交接单说明货停在某个网点。

轨迹与交接单不互相存外键：轨迹只记「到达/离开」，交接单只记批次与明细，需要关联时按 `waybill_id + 时间` 对齐。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('R-012',10,'退回流程','退回流程','```
① 发起退回（4派送中拒收 / 7异常决定退回 / 3运输中取消联动）
   写 waybill_return，运单置 8退回中，写动作码 9 轨迹

② 取正向已完成的路径
   SELECT h.transport_line_id, h.from_site_id, h.to_site_id
   FROM handover_item hi
   JOIN handover h ON hi.handover_id = h.handover_id
   WHERE hi.waybill_id = ? AND h.direction = 1 AND h.status = 2
   ORDER BY h.departed_at DESC
   当前网点 = 最后一段的 to_site_id；没有正向段则为揽收网点

③ 判断是否存在正向在途段（direction=1 AND status=1）
   有：本次只写 waybill_return、运单置 8、写动作码 9 轨迹，暂不建退回交接单；
       等该段到达并置 status=2 后，由到达事件重新执行 ②③ 并创建第一张退回交接单
   无：立即从当前网点逐段逆向，每段交换起终点：from'' = 原 to，to'' = 原 from

④ 两端解引用撤并
   from'' = 解引用(from'')
   to''   = 解引用(to'')
   若 from'' = to''：跳过该段
   若替换后线路不存在：查 route_rule 兜底

⑤ 建退回交接单
   handover(direction=2, status=1) + handover_item
   写轨迹「离开」，status_after=8

⑥ 到达最终网点
   handover.arrived_at、status=2
   写轨迹「到达」，status_after=8
   联系寄件人签收，写动作码 10「退回签收」
   waybill_return.completed_at=now()，运单置 9已退回
```

在途退回：正向 `status=1` 的在途段不参与逆向，等它到达并置 `status=2` 后，再从该段终点开始退回。当前这一段不中断，避免车辆中途掉头。

退回终点不是按 adcode 重新选的，而是原揽收网点经撤并解引用后的网点。只有替换后线路不存在时，才用 `route_rule` 按寄件 adcode 兜底；仍查不到则货物停在当前网点，写异常转人工。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('R-012',11,'路由规划与校验','路由规划与校验','取下一跳固定按两级顺序：

1. **先查规则**：按 `current_site_id = 当前网点` 且 `dest_adcode_prefix` 是目的 adcode 的最长前缀取 `route_rule`，命中即用该规则指定的线路。规则只用于干线与例外，营业网点通常不配。
2. **再走层级默认**：未命中且当前是营业网点时，固定走「到 `parent_logistics_site_id`（转运中心）」的支线；当前是转运中心时视为断链。

营业网点不配规则，是因为层级已经由 `parent_logistics_site_id` 唯一确定；若给每个网点按 34 个省级前缀各配一条，网点数乘 34，改层级还要整体重配。

系统负责三件事：

1. **生成默认支线**：每个营业网点 → 其 `parent_logistics_site_id`，以及反向支线。
2. **生成默认规则**：只给转运中心配。干线按目的地省/市指向对端转运中心；本市区县按 6 位前缀指向归属营业网点。
3. **连通性校验**：对「每个营业网点 → 每个已覆盖区县的归属网点」做可达性矩阵，同时检测路由环（A→B→A）和断链（节点无后续规则）。线路双向各配一条，该矩阵同时覆盖正向揽收与反向派送两种口径。
4. **撤并链校验**：每条 `logistics_site_merge` 链必须能在 5 层内解引用到 `enabled=1` 的网点，且不形成环（A→B→A）。
5. **规则与线路对齐校验**：每条 `route_rule` 的 `current_site_id` 必须等于对应 `transport_line.origin_site_id`，避免下一跳不从当前网点出发。

管理员负责：区县覆盖、干线、例外规则、网点撤并登记。

建交接单时按方向做一致性校验：

| `direction` | `from_site_id` | `to_site_id` | 线路 `enabled` |
| --- | --- | --- | --- |
| 1 正向 | 等于 `origin_site_id` | 等于 `dest_site_id` | 必须 1 |
| 2 退回 | 未撤并时等于 `dest_site_id`；撤并解引用后允许为新网点 | 未撤并时等于 `origin_site_id`；撤并解引用后允许为新网点 | 不校验，允许停用 |

`direction=2` 只强制 `transport_line_id` 存在；起终点因撤并解引用偏离线路端点时，按「同一条线路反向使用」处理。

另外两条与方向无关：

- 支线的一端必须是营业网点、另一端是转运中心；干线两端都是转运中心。
- 车辆归属网点必须是线路两端之一，且 `vehicle.status=1`。

**运行时防环**：即使配置期校验通过，也可能有人手工改规则制造环。建交接单前检查该运单是否已经走过同一个 `transport_line_id`，走过则拒绝装车并标异常，避免包裹在两站之间来回运。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('R-012',12,'与现有表的关系','与现有表的关系','- `logistics_site`：提供线路端点与网点类型。
- `logistics_site_area`：提供「区县 → 营业网点」，决定可达性与派送网点。
- `waybill_trace`：装车写「离开」（动作码 3），到达写「到达」（动作码 2）。
- 运单状态 `3运输中` 由这些轨迹推进，不新增状态。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('R-012',13,'未决事项','未决事项','统一见 `待办/快递业务待办.md` 的「设计未决」小节。本文件只保留已裁决口径与表结构。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('S-001',1,'条目','条目','- fish：快递系统毕业设计（飞鱼速递）。
- `app`：Android 客户端，applicationId `me.feseis.fish`（高德 Key 按此包名 + SHA1 鉴权），Java 包名与 namespace 仍为 `com.feseis.fish`。
- `server8081-auth`：独立认证服务，只负责账号、登录、会话、角色与用户基础资料，不承载寄件/物流业务。
- `server8082-logistics`：物流业务服务，库 `fish_logistics`。
- `server8083-payment`：支付服务，库 `fish_payment`。
- `server8084-sms`：短信服务，库 `fish_sms`。
- `contract`：纯 Java 跨端协议常量模块，被 `app` 与四个后端服务依赖；不含 Spring、Android、Jackson、Jakarta 依赖。
- `common`：目录保留，已从 `settings.gradle.kts` 移除，当前不参与构建。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('S-002',1,'条目','条目','- Java 21；Spring Boot 4.1.2；Gradle 8.14.3（仓库自带 wrapper）。
- 持久层 MyBatis（`mybatis-spring-boot-starter` 4.1.0），表结构由 Flyway 管理。
- MySQL 四库：`fish_auth`（认证）、`fish_logistics`（物流）、`fish_payment`（支付）、`fish_sms`（短信）；Redis 存放认证令牌，物流侧预留计费缓存。
- Boot 4 已模块化：Flyway 自动配置在独立的 `spring-boot-flyway` 依赖中，不再随 `spring-boot-autoconfigure` 提供。
- 密码哈希只使用 `spring-security-crypto` 的 `BCryptPasswordEncoder`，不引入整套 Spring Security。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('S-003',1,'条目','条目','- 手机号是唯一登录标识，`auth_account.phone` 唯一。
- 角色多对多：`auth_account_role`，授予后长期有效、无有效期字段；离职时撤销，不是永久不可撤销。
- 用户基础资料 1:1 存 `auth_user_profile`（`auth_account_id` 唯一），姓名等业务展示统一以此为权威，业务库只存当前态快照；该表在 `fish_auth`，注册时同事务建空行，结构见 `草稿/auth扩展草稿.md`。
- 员工权限角色固定为 `auth_role_id=2`（显示名「物流员工」），不另设「员工」角色；岗位差异由业务库 `staff_role` 表达。实名认证已搁置，不设 `verified` 字段。
- 密码 1:1 存 `auth_password`；BCrypt 不可逆；`pwd_version` 改密时递增，用于让旧会话失效。
- 一次登录一行 `auth_session`；refresh token 原值只发给客户端，库中只存 SHA-256；状态 1 活跃 / 2 登出 / 3 被踢 / 4 过期。
- 双令牌分工：短期令牌放 Redis、可续签；refresh 只用于换新短期令牌。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('S-004',1,'条目','条目','- 成功：直接返回 DTO，HTTP 200，不包壳。
- 失败：RFC 9457 `ProblemDetail`，`Content-Type: application/problem+json`；HTTP 状态由 `ErrorCode` 决定，自定义属性挂 `code`、`timestamp`。
- `code` 取 `ErrorCode.name()`，与 `auth_login_log.fail_reason` 同一词表，改一处必须同步另一处。
- 禁止重新引入 `Result` 或 code-msg-data 统一壳（D-001）。
- 异常类型与全局处理只放在 `me.feseis.fish.auth.exp`；`@ExceptionHandler` 覆盖不到 Filter、容器层与异步线程的异常，需单独处理。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('S-005',1,'条目','条目','- 服务前缀：auth `/auth`（健康检查 `/auth/health/**`）、logistics `/logistics`。
- 类级 `@RequestMapping` 写完整前缀段，方法级只写相对段，禁止重复前缀。
- 包职责（每个服务模块统一）：

| 包 | 职责 | 禁止 |
| --- | --- | --- |
| `controller` | 参数接收、校验注解、组装响应 | 写业务规则、直接调 mapper |
| `service` | 业务编排与领域规则；类名以 `Service` 结尾 | 发 HTTP 请求、拼 SQL、放无状态工具类 |
| `job` | 定时触发：只调 `service`，控制批量大小与日志 | 写业务规则、直接调 mapper、发 HTTP |
| `support` | 跨多个 Service 复用的无状态支撑：单号生成、状态守卫、权限守卫、费用关系推导 | 持有事务、编排业务流程、依赖 `client` |
| `routing` | 单一子域的自洽包：算法 + 快照 + 校验 + 启动钩子 | 混入其他子域职责 |
| `client` | 外部服务调用封装（高德、auth、支付、短信） | 写业务分支、读写本库 |
| `client/model` | 第三方渠道的返回结构 | 直接作为对外响应返回 |
| `config` | `@Configuration` 类、`properties/` 配置属性、`interceptor/` 请求链组件 | 放业务编排、外部调用、持久化 |
| `config/interceptor` | `HandlerInterceptor` 等请求链组件 | 放 `@Configuration`、业务逻辑 |
| `mapper` | MyBatis 接口；`mapper/model` 放查询行对象 | 写业务判断 |
| `vo` | 对外的入参/出参对象（App / 前端），按领域分子包 | 服务间 DTO、持久化逻辑 |
| `bo` | 服务内部业务结果对象（如登录/续期结果） | 对外 VO/DTO、持久化对象 |
| `exp` | `ErrorCode`、`BizException`、`GlobalExceptionHandler` | 放业务代码 |

- 服务间 DTO 放独立 `xxx-api` 模块（现为 `auth-api`、`payment-api`、`sms-api`）：只放 DTO、路径常量、码值枚举；依赖仅 `compileOnly jakarta.validation-api`；禁止依赖 Spring、MyBatis 或任一服务模块。
- 依赖方向：消费方 → 提供方 `xxx-api`；提供方 `server` 使用同一份 DTO；禁止反向与跨服务互相引用。
- 命名：服务间 `XxxReqDTO` / `XxxRespDTO`；对外 `XxxReqVO` / `XxxRespVO`；持久化 `XxxRow`。服务模块内不再建 `dto` 包。
- 路径：对外接口不带 `internal`；服务间接口一律 `/xxx/internal/**`，统一校验请求头 `X-Internal-Token`，值取 `FISH_INTERNAL_TOKEN`（未配置时默认 `fish-internal-dev`）。
- 三方渠道结构放 `client/model`，由 `service` 映射成 `vo`，禁止 `client` 直接返回 `vo`。

- 归属判定：类名以 `Service` 结尾且编排两个以上组件 → `service`；单号生成、守卫、纯计算等无状态复用件 → `support`；一个子域自带算法/快照/校验/启动钩子 → 独立子域包（现仅 `routing`）。新增子域包须先改本表。
- `contract` 只放跨端协议常量、枚举与无注解纯数据；不得引入 Spring、Android、Jackson、Jakarta 或任何 HTTP 客户端。
- 异常类型与全局处理只放在各服务的 `exp` 包；`@ExceptionHandler` 覆盖不到 Filter、容器层与异步线程的异常，需单独处理。

**App（Android）包结构**：

| 包 | 职责 |
| --- | --- |
| `com.feseis.fish` | 仅 `FishApp` 与生成的 `R` / `BuildConfig` |
| `core/api` | 跨模块通用请求回调与结果：`ApiCallback`、`ApiResult`、`Json` |
| `core/model` | 跨模块通用错误模型：`AuthError` |
| `core/concurrent` | 客户端统一后台执行器 `AppExecutors` |
| `auth/api` | 认证接口、HTTP/Mock 实现、Provider、`TokenRefresher` |
| `auth/config` | 认证服务地址 `AuthEndpoint` |
| `auth/model` | 认证响应模型 |
| `auth/store` | 会话存储（内存 + 持久化） |
| `auth/support` | 认证侧无状态支撑（头像加载、日志脱敏等） |
| `logistics/api` | 物流接口、HTTP 实现、Provider |
| `logistics/model` | 物流请求/响应模型 |
| `logistics/store` | 寄收草稿、默认地址 |
| `payment/api` | 支付接口、HTTP 实现、Provider |
| `payment/model` | 支付单模型 |
| `payment/support` | 支付侧无状态支撑（二维码渲染等） |
| `account` | 账号会话管理、昵称加载、账号格式化；可依赖 `core`、`auth`、`logistics` |
| `ui/<功能>` | 页面与适配器，按功能分包：`launch`、`auth`、`main`、`home`、`orders`、`order`、`profile`、`address`、`staff`、`payment`、`account`、`settings` |

- 新增页面按功能归入 `ui/<功能>`，禁止直接放根包；新增功能域须先在本表登记。
- 依赖方向：`core` 不得依赖 `auth`、`logistics`、`payment`、`account`、`ui`；`account` 可依赖 `core`、`auth`、`logistics`；`ui` 可依赖 `core`、`auth`、`logistics`、`payment`、`account`。
- 移动页面后必须同步 `AndroidManifest.xml` 的 `android:name` 与布局 `tools:context` 的全限定名。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('S-006',1,'条目','条目','- 端口与身份：`server8081-auth` 8081/`auth-server`，`server8082-logistics` 8082/`logistics-server`，`server8083-payment` 8083/`payment-server`，`server8084-sms` 8084/`sms-server`。
- 环境变量来自 `a_run_env/<服务>.env`（`auth.env`、`logistics.env`、`payment.env`、`sms.env`），由 `spring.config.import: optional:file:./a_run_env/<服务>.env[.properties]` 加载；`file:` 相对路径按**当前工作目录**解析，因此 cwd 必须是仓库根：各模块 `build.gradle.kts` 的 `bootRun` 固定 `workingDir = rootProject.projectDir`，IDE 运行配置的 Working directory 也必须设为仓库根。
- auth 必需键：`AUTH_DB_URL`、`AUTH_DB_USERNAME`、`AUTH_DB_PASSWORD`、`REDIS_HOST`、`REDIS_PORT`；其余服务按 `<服务>_DB_URL` 等前缀区分，详见各模块 `application.yml`。
- Flyway `baseline-on-migrate=true`，脚本位于各模块 `src/main/resources/db/migration`。
- 定时任务：每个服务在自己的启动类加 `@EnableScheduling`；任务类放 `job` 包，只调 `service`；禁止 Job 通过 HTTP 调本服务接口；执行间隔与首次延迟写 `application.yml` 的 `<服务>.schedule` 段。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('S-007',1,'条目','条目','- 建库脚本 `.ai/脚本/建库.sql` 只建库；表结构全部由 Flyway 管理。
- 主键命名：主键 = 表名 + `_id`，跨表引用用全名。例如 `auth_account_id`、`logistics_site_id`，不用 `account_id`、`site_id` 这类脱离表名的缩写。既有表由 `V3__rename_auth_columns.sql` 改名，不设豁免。
- 跨表码值统一词表：`biz_type` = `1运单 2运单取消单 3员工入职申请单 4员工离职 5退回运费`；服务码 = `1认证 2物流 3支付 4短信`。不允许各表另立同名列词表。
- 字段长度与类型：人名字段 `VARCHAR(32)`，操作主体名称 `VARCHAR(64)`；码值列 `TINYINT UNSIGNED`，状态列 `TINYINT`。
- 字符集 `utf8mb4`；参与关联的字符列必须显式写 `COLLATE utf8mb4_general_ci`，否则 MySQL 8 取默认的 `utf8mb4_0900_ai_ci`，跨表 join 报 1267。
- 迁移失败：修脚本后 `flyway repair` 再 `migrate`，禁止手改 `flyway_schema_history`。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('S-008',1,'条目','条目','- 所有键带 `auth:` 前缀，格式 `auth:{用途}:{标识}`。
- 一律设置 TTL，禁止永不过期的键。
- 短期令牌键为 `auth:st:{sha256(token)}`，值为 `sessionId|accountId|pwdVersion`，TTL 与 access TTL 一致。
- refresh 原值只落 `auth_session`（存哈希），不进 Redis；轮换宽限使用 `auth:rt:grace:{sha256(旧refresh)}`，值为 `sessionId`，TTL 60 秒。
- 令牌原值不得进入键名或日志；必须落键时用 SHA-256 派生。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('S-009',1,'条目','条目','### 文档真源

- 项目文档唯一真源为 `agent/docs/`：本地工作库 `agent/docs/docs.db`（不入库），`agent/docs/docs.dump.sql` 与 `agent/docs/export/*.md` 入库；换环境或删库后 `py -3 agent/docs/ai_doc.py load --in agent/docs/docs.dump.sql` 重建。
- 类型与编号前缀：D=decision（必填章节 背景、决策）、T=todo（目标、验收）、S=spec（条目）、M=manual（步骤）、R=draft、A=archive。编号由 `ai_doc.py new` 分配或迁移时保留，禁止手写新编号。
- 常用命令：`py -3 agent/docs/ai_doc.py new --kind decision --title "标题"`、`get D-001 --format md`、`edit D-001 --section 决策 --text "正文"`、`search 关键词`、`list --kind todo`、`set D-001 --status 已废弃`、`dump`、`export`、`check --verify`。
- plan 模式下只读命令必须写成 `py -3 agent/docs/ai_doc.py --read-only search 关键词`（`get/list/graph/check` 同理，`--read-only` 写在子命令前）；普通模式会建库/写库，只在 build 授权轮使用。
- 改动文档资产后必须依次运行 `dump`、`export`、`check --verify`，不通过不得声称完成。

### 分类与单点事实

- 规范写结论（S-001~S-008 为项目规范），决策写原因（D-001~D-165），契约写接口（S-010~S-052），手册写步骤（M-001~M-044），待办写未完成事项（T-001~T-060），搁置为状态=搁置的待办（T-061~T-066），互不重复。
- 接口契约按服务拆分，契约条目标题以 `{模块身份}接口契约·<章>` 开头，覆盖 auth / logistics-server / payment-server / sms-server 四个服务；只列已实现与规划中接口。
- 细节进决策条目，未完成进待办（必须用 `ai_doc.py new --kind todo` 记录，不能只写回复），操作进手册；不新建平行文档。
- `A-` 归档条目不读、不改、不引用；草稿（R）不保证最新，完成后分流为决策/待办/手册并更新状态。
- 文档条目尽量单一事实；超长内容按逻辑章节拆成多条，不在单条内堆叠多个主题。
- 改 `agent/docs` 结构（表结构、类型、schema、索引）前先问用户。
- 通用/可复用原则库在 `agent/knowledge/<库名>/`；项目事实、决策、规范在 `agent/docs/`，两者不混放；与项目规范冲突时项目规范优先。

### 旧文档迁移映射（2026-12-17）

- 旧 `.ai/doc/决策日志/决策日志.md` 165 条 → D-001~D-165（每条单独条目）；原 `问题`→`背景`、`决定`→`决策`，`原因/影响/验证` 等同名保留。
- 重号条目按出现顺序改号：第二条 `D-134`→`D-157`，第二、三条 `D-135`→`D-158`/`D-159`，第二条 `D-146`→`D-160`，`D-147`→`D-161`，`D-148`→`D-162`，`D-150`→`D-163`，`D-149`→`D-164`，`D-151`→`D-165`。
- 旧 `.ai/doc/规范/项目规范.md` 第 1–8 章 → S-001~S-008；旧第 9 章「文档维护与上下文预算」并入本条。
- 旧 `.ai/doc/接口契约/*.md` 按 `##` 章拆分为 S-010~S-052：auth 4 条（S-010~S-013）、logistics-server 23 条（S-014~S-036）、payment-server 10 条（S-037~S-046）、sms-server 6 条（S-047~S-052）。
- 旧 `.ai/doc/操作手册/本地启动.md` 38 节 → M-001~M-038，`演示账号.md` 6 节 → M-039~M-044。
- 旧 `.ai/doc/待办/*.md` 未勾选条目 → T-001~T-059（app 4、auth-server 3、快递业务 38、论文 12、课程设计 2），闭环任务清单 C-04 → T-060；`.ai/doc/搁置/搁置清单.md` G-01~G-06 → T-061~T-066（状态=搁置）。
- 旧 `.ai/doc/草稿/` 非脚本依赖草稿 12 份 → R-001~R-012；`论文/` 目录（含 figs）、`开题报告草稿.md`、`UI设计规范.html`、`UI原型-关键页面.html` 保留为文件资产迁到 `.ai/草稿/`（`生成论文.ps1`、`生成论文HTML.ps1`、`生成开题报告.ps1` 依赖）；`建库/建库.sql` 迁到 `.ai/脚本/建库.sql`。旧 `草稿/说明.md` 与 `待办/待办.md` 索引不再保留。
- 迁移日期统一记为 2026-12-17（旧单文件无逐条日期）。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('S-010',1,'条目','条目','| 项 | 内容 |
| --- | --- |
| 模块目录 | `server8081-auth` |
| 服务身份 | `auth-server` |
| 端口 | 8081 |
| 直连调试地址 | `http://localhost:8081` |
| 令牌头 | `Authorization: Bearer <accessToken>`；常量定义在 `contract` 模块。`/auth/refresh` 可选携带，用于 refresh 过期时的自动续期 |
| 内部接口 | `/auth/internal/**` 需请求头 `X-Internal-Token`，值取 `FISH_INTERNAL_TOKEN`，未配置时默认 `fish-internal-dev` |
| 网关 | 暂无，客户端直连 |');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('S-011',1,'条目','条目','| 接口 | 方法 | 状态 | 说明 |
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
- 该接口不返回密码、资料明细（昵称/头像/性别等）与登录日志，也不修改任何状态。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('S-012',1,'条目','条目','成功：直接返回 DTO，HTTP 200。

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

令牌响应（密码登录、验证码登录、注册自动登录、刷新）统一带 `Cache-Control: no-store`，禁止中间层缓存。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('S-013',1,'条目','条目','以 `me.feseis.fish.auth.exp.ErrorCode` 为准，不在文档内复制枚举，避免两处不一致。当前已定义：

`PWD_WRONG`、`SMS_WRONG`、`SMS_EXPIRED`、`NO_ACCOUNT`、`FROZEN`、`CLOSED`、`PHONE_EXISTS`、`TOKEN_EXPIRED`、`INVALID_PARAM`、`RATE_LIMITED`、`SMS_SEND_FAILED`、`NOT_FOUND`、`INTERNAL`。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('S-014',1,'条目','条目','| 项 | 内容 |
| --- | --- |
| 模块目录 | `server8082-logistics` |
| 服务身份 | `logistics-server` |
| 端口 | 8082 |
| 直连调试地址 | `http://localhost:8082` |
| 网关 | 暂无，客户端直连 |
| 鉴权 | `/logistics/price/**`、`/logistics/item-categories`、`/logistics/cancel-reasons` 公开；`/logistics/address/**`、`/logistics/waybill/**`、`/logistics/staff/**`、`/logistics/phone/**`、`/logistics/ai/**` 需 `Authorization: Bearer <accessToken>`，由本服务转发到 auth `POST /auth/internal/verify` 换取账号；`/logistics/workbench/session/login`、`/logistics/workbench/session/refresh` 公开，其余 `/logistics/workbench/**` 需 Bearer 且手机号在管理员白名单内；`/logistics/internal/**` 需请求头 `X-Internal-Token`，值取 `FISH_INTERNAL_TOKEN`（默认 `fish-internal-dev`）；`/workbench/*.html` 与其他管理台页面一样需 `wb_refresh` Cookie，未登录跳登录页。派送任务员工端 `/logistics/staff/delivery-tasks/**` 与工作摘要 `/logistics/staff/work-summary` 沿用 Bearer 员工鉴权；派送任务工作台接口 `/logistics/workbench/**` 沿用管理员鉴权；寄付签收需额外提交收件码 |');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('S-015',1,'条目','条目','| 接口 | 方法 | 状态 | 说明 |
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
| `/logistics/workbench/handovers/{handoverId}/void` | POST | 已实现 | 管理端作废待发且未装车的交接单 |');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('S-016',1,'条目','条目','### 3.1 运费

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

失败响应为 RFC 9457 `ProblemDetail`，额外带 `code` 与 `timestamp`。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('S-017',1,'条目','条目','`GET /logistics/address/regeo?lng={lng}&lat={lat}`，需 `Authorization: Bearer`。调用高德 `v3/geocode/regeo`（`extensions=all`、半径 1000m、按距离排序），只返回不落库。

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

`keyword` 为空或超过 32 字返回 400 `INVALID_PARAM`；高德不可用返回 502 `AMAP_UNAVAILABLE`。每次调用消耗 1 次高德 Web 服务配额，客户端只在用户点击搜索时请求。App 默认不传 `city`，按全国范围搜索，保证跨城寄件可查；`city` 保留给需要限定城市的调用方。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('S-018',1,'条目','条目','`GET /logistics/address/user` → 当前账号未删除的地址列表，按 `created_at` 倒序。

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

错误码：`UNAUTHORIZED` 401、`ADDRESS_NOT_FOUND` 404、`ADDRESS_DUPLICATED` 409、`AMAP_UNAVAILABLE` 502、`AUTH_UNAVAILABLE` 502。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('S-019',1,'条目','条目','`POST /logistics/waybill`，需 `Authorization: Bearer`。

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

运单创建时同时写入支付状态快照 `pay_status`：寄付为 `0未支付`，到付为 `2无需支付`。支付成功后由 payment 通过内部接口回写为 `1已支付`，物流侧不实时查询支付服务。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('S-020',1,'条目','条目','`GET /logistics/waybill/{waybillId}` 返回详情，`GET /logistics/waybill?page=1&size=10` 返回当前账号列表（我寄的 + 我收的），按 `created_at` 倒序。`size` 上限 50。`keyword` 可选，匹配运单号、收件人姓名或收件人手机号（模糊匹配），与 `tab` 叠加生效。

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

可见范围：运单归属人、收件手机号匹配的账号、在职员工；其他情况或运单不存在返回 404 `WAYBILL_NOT_FOUND`。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('S-021',1,'条目','条目','`POST /logistics/waybill/{id}/cancel`，用户与员工共用同一接口，按调用者身份区分 `operator_type`。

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

错误码：`WAYBILL_STATUS_INVALID` 409、`AUDIT_UNAVAILABLE` 502（占位审核不可用，整笔不写库）。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('S-022',1,'条目','条目','`POST /logistics/waybill/{id}/exception`

```json
{"exceptionReasonId":4,"exceptionRemark":"电话空号"}
```

允许标记范围（收紧）：`biz_status=0`、`exception_status=0`、`status IN (1,2,10)`，且无进行中交接单、无待生效取消。写入 `waybill_exception` 与轨迹动作码 7，运单置 `exception_status=1`，`status` 不变。退回中、异常中不允许再次标记。仅在职员工，否则 403 `STAFF_FORBIDDEN`。

`POST /logistics/waybill/{id}/exception/resolve`：要求 `exception_status=1`，置回 `0`，回写最近一条未解除异常的 `resolved_at` 与轨迹动作码 13，`status` 不变。仅在职员工。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('S-023',1,'条目','条目','`GET /logistics/waybill/{id}/trace`，按 `occurred_at` 升序。

```json
[{"traceId":1,"actionId":8,"actionName":"取消","statusAfter":1,"bizStatusAfter":1,
  "operatorType":4,"operatorName":"张三","occurredAt":"2026-11-10T10:00:00",
  "siteCode":"XM-HL","siteName":"厦门湖里营业网点"}]
```

`actionId` 对应 `trace_action` 字典，`actionName` 由后端 join 返回。`siteCode/siteName` 为事件发生网点，旧轨迹或未写网点时为空。`bizStatusAfter` 为该动作后的业务分支，旧轨迹未记录时为 `null`；`statusAfter` 保留历史值。运单归属人、收件手机号匹配的账号或在职员工可见，否则 404。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('S-024',1,'条目','条目','`POST /logistics/waybill/{id}/pickup/verify`，需员工 `Authorization: Bearer`。App 中由点击待揽收卡片打开弹窗，`id` 取自 `GET /logistics/staff/waybills/pickup`；弹窗内输入 6 位发货码并拍摄寄件人身份证。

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

`POST /logistics/waybill/{id}/deliver/fail`：状态保持 4，只写轨迹动作码 5；同样要求运单在当前快递员的派送中任务里，成功后清单行 `result=2`、`finished_at=now`；若因此全部清单项都已处理（或仅剩异常票），任务同样自动完成。事务提交后给收件人发送 `DELIVERY_FAIL_NOTICE` 短信；退回派送（`biz_status=2`）发给寄件人。发送失败只记日志，不影响派送结果。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('S-025',1,'条目','条目','### 12.1 建单即封单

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

占用保护：`status=0` 任务中的运单，取消、异常标记、登记丢件返回 409 `DELIVERY_TASK_STATUS_INVALID`，提示“请先作废派送任务”；`status=1` 时运单已是 4，沿用现有派送中规则。统计口径：概览与网点卡的 `deliveryCount`/`deliveryWaybills` 同时包含正向与退回候选，`returnSignCount`/`returnSignWaybills` 字段保留但前端不再展示。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('S-026',1,'条目','条目','### 13.1 网点列表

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

错误码：`ACCOUNT_NOT_FOUND` 404、`VOUCHER_NOT_FOUND` 404、`ALREADY_STAFF` 409、`VOUCHER_EXISTS` 409（新码连续冲突）。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('S-027',1,'条目','条目','`POST /logistics/staff/apply`，需 `Authorization: Bearer`。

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
- `activeHandoverCount`：当前员工 `status in (0,1)` 的交接单数，司机以外岗位为 0。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('S-028',1,'条目','条目','`POST /logistics/internal/waybills/paid`，内部接口，当前不鉴权。

```json
{"waybillId":"..."}
```

`UPDATE waybill SET pay_status = 1 WHERE waybill_id = ? AND pay_status = 0`，条件更新保证重复投递只生效一次。到付运单 `pay_status=2` 不受影响。

首次回写成功时同事务生成 6 位 `pickup_code` 与 6 位 `receiver_code`；重复投递不覆盖已有码。收件码唯一且不等于发货码；到付 `pay_status=2` 不进入本接口，不生成收件码。

核验揽收接口对 `pay_status=0` 的运单返回 409 `PAYMENT_REQUIRED`。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('S-029',1,'条目','条目','`POST /logistics/internal/waybills/payment-timeout`，内部接口，当前不鉴权。
由支付服务 `payment_outbox(event_type=4)` 投递，重复投递幂等。

```json
{"waybillId":"..."}
```

- 只处理 `status=1`、`pay_status=0`、`biz_status=0`、`exception_status=0` 的运单。
- 成功：`biz_status=1`，写 `waybill_cancel`（原因 8「支付超时未支付」）、`approval` 占位与 `waybill_trace(action=8)`。
- 已支付、已取消、异常或非待揽收状态直接返回 200，不改数据。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('S-030',1,'条目','条目','`GET /logistics/item-categories`，公开接口，不鉴权。

返回 `item_category` 中 `enabled=1` 的类别，按 ID 升序：

```json
[{"itemCategoryId":1,"categoryName":"文件证件"},
 {"itemCategoryId":2,"categoryName":"食品"}]
```

App 下单页进入时拉取并动态渲染选项；接口失败时允许不传 `itemCategoryId` 下单（未分类）。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('S-031',1,'条目','条目','`GET /logistics/cancel-reasons`，公开接口，不鉴权。

返回 `cancel_reason` 中 `enabled=1` 的原因，按 ID 升序：

```json
[{"cancelReasonId":1,"reasonName":"用户主动取消（不需要了）"},
 {"cancelReasonId":2,"reasonName":"信息填写错误（地址/电话）"}]
```

App 取消运单时弹窗单选，提交 `cancelReasonId`。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('S-032',1,'条目','条目','### 18.1 查询运单当前网点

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
```');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('S-033',1,'条目','条目','内部接口，当前不鉴权，仅限局域网演示；管理端页面地址 `http://localhost:8082/workbench/`。页面路由不带 `.html` 后缀：`/workbench/` 概览、`/workbench/login` 登录、`/workbench/operation` 网点作业、`/workbench/handovers` 交接单、`/workbench/tools` 系统工具、`/workbench/staff` 员工、`/workbench/vehicles` 车辆、`/workbench/lines` 线路与路由、`/workbench/pricing` 运费规则、`/workbench/insurance` 运输保障、`/workbench/dicts` 字典、`/workbench/waybills` 运单监管、`/workbench/claims` 理赔管理、`/workbench/audit` 审计日志；访问 `/workbench` 302 到 `/workbench/`。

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
- 本页只提供“系统内注册账号总数与明细”，冻结/解冻、注销、角色编辑、重置密码均不在本期范围。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('S-034',1,'条目','条目','`GET /logistics/phone/registered?phone=13800138000`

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

`registered=false` 仍返回 200，由调用方决定是否阻断。当前 APP 在「填写收件地址」页点确认时阻断并提示；寄件人页不调用。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('S-035',1,'条目','条目','### 22.1 内部接口鉴权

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

`POST /logistics/workbench/handovers/{id}/void` 请求体新增必填 `reason`（1–100 字），原固定文案不再使用。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('S-036',1,'条目','条目','`POST /logistics/ai/orders/chat`，需 `Authorization: Bearer`。无服务端会话：客户端每轮携带最近消息与当前草稿，服务端每轮重新校验；只做信息收集与校验，不创建运单、不支付。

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
```');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('S-037',1,'条目','条目','| 项 | 值 |
| --- | --- |
| 模块目录 | `server8083-payment` |
| 服务身份 | `payment-server` |
| 端口 | 8083 |
| 直连调试地址 | `http://localhost:8083` |
| 鉴权 | `/payment/internal/**` 需请求头 `X-Internal-Token`，值取 `FISH_INTERNAL_TOKEN`（默认 `fish-internal-dev`）；`/payment/arrears` 暂不鉴权 |
| 出站调用 | 支付成功后回写 logistics，基址 `payment.logistics.base-url`，默认 `http://localhost:8082` |');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('S-038',1,'条目','条目','| 接口 | 方法 | 状态 | 说明 |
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

`PaymentOutboxJob` 每 60 秒自动投递一次，只处理 `next_retry_at` 已到期的事件；间隔由 `payment.schedule.outbox-delay-ms` 控制。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('S-039',1,'条目','条目','`POST /payment/internal/orders`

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

错误码：`INVALID_PARAM` 400、`PAYMENT_AMOUNT_INVALID` 422、`CHANNEL_NOT_SUPPORTED` 422、`CHANNEL_ERROR` 502。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('S-040',1,'条目','条目','`POST /payment/orders/{id}/mock-pay`

条件更新 `WHERE pay_channel=1 AND status IN (1,3,6)`，影响行数为 1 才算成功。成功后写 `paid_at` 与 `paid_biz_key = biz_type:biz_id`。

同业务已有别的成功单时，本单记为重复支付：状态仍置 2，但 `paid_biz_key` 留空、`pay_remark=''重复支付，待人工退款''`。

错误码：`PAYMENT_NOT_FOUND` 404、`PAYMENT_STATUS_INVALID` 409、`PAYMENT_EXPIRED` 422（寄付单创建超过 30 分钟，不再受理新支付）、`CHANNEL_NOT_SUPPORTED` 422。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('S-041',1,'条目','条目','`POST /payment/orders/{id}/close`：`status IN (1,3) → 4`，写 `closed_at`、清 `pay_token` 与 `next_remind_at`。否则 409。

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
- 错误码：`PAYMENT_NOT_FOUND` 404、`PAYMENT_STATUS_INVALID` 409、`PAYMENT_EXPIRED` 422、`CHANNEL_NOT_SUPPORTED`/`CHANNEL_ERROR` 422/502。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('S-042',1,'条目','条目','`POST /payment/orders/{id}/sync`：调 `alipay.trade.query`。`TRADE_SUCCESS` / `TRADE_FINISHED` 入账；`WAIT_BUYER_PAY`、`ACQ.TRADE_NOT_EXIST` 属正常中间态，原样返回当前状态。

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
| 关闭后迟到支付 | `status=2`、写渠道流水、`pay_remark=''关闭后迟到支付''`，不占 `paid_biz_key` |

模拟渠道的渠道字段统一写 `MOCK-T-{paymentNo}`，与沙箱保持同一数据形态；退款时同样写 `MOCK-R-{refundNo}`。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('S-043',1,'条目','条目','寄付运单（`payMethod=1`）由 logistics 在下单事务内同步调 `POST /payment/internal/orders`，`payChannel` 取订单入参，未传默认 1。调用失败整笔下单回滚，返回 502 `PAYMENT_UNAVAILABLE`。

到付运单（`payMethod=2`）下单时不建支付单，等运单进入 `4派送中` 时由 logistics 建 `bizType=1, payMethod=2, payChannel=2`，48 小时有效，见 §9.1。

退回到达寄件网点并签收后，由 logistics 按原运费建 `bizType=5` 欠费单，见 §9.2。

反向通知：支付成功后 payment 在本地事务内写 `payment_outbox(event_type=3)`，由 dispatch 投递 `POST /logistics/internal/waybills/paid`，回写运单 `pay_status=1`。`mock-pay` 返回前同步尝试投递一次；失败由 `PaymentOutboxJob` 每 60 秒按 `next_retry_at` 重试，也可调用 `/payment/internal/outbox/dispatch` 立即补投。目标地址由 `payment.logistics.base-url` 配置。

支付成功入账事务提交后，给付款人（支付单 `payer_phone` 快照）发送 `PAY_SUCCESS_NOTICE` 短信（运费金额、支付单号）。仅首次入账成功发送；重复支付、重复回调与关闭后迟到支付不重发。发送失败只记日志，不影响入账与运单回写。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('S-044',1,'条目','条目','`POST /payment/internal/biz-terminated`，由 logistics 投递 `event_outbox(event_type=3)` 时调用。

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

退款成功（模拟渠道即时退款，以及 `RefundRetryService` 重试成功）事务提交后，给付款人发送 `REFUND_DONE_NOTICE` 短信（退款金额、退款单号）；同一退款单只发一次，重复事件或重复投递不重发。发送失败只记日志，不影响退款状态。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('S-045',1,'条目','条目','`POST /payment/internal/claim-payout`

| 字段 | 类型 | 必填 | 说明 |
| --- | --- | --- | --- |
| `claimId` | String | 是 | 理赔单 ID，幂等键 |
| `claimNo` | String | 否 | 理赔单号快照 |
| `waybillId` | String | 否 | 关联运单 |
| `amount` | Number | 是 | 赔付金额，> 0 |

出参：`payoutId`、`payoutNo`、`status`（1待打款 2已打款 3失败）、`paidAt`、`failReason`。

赔付单独立于退款，不受原支付金额限制。`payment_payout.uk_claim` 保证同一理赔只生成一张赔付单；模拟渠道即时置 `2已打款`，赔付单号 `CP + yyMMdd + 8 位日序号`。支付宝真实转账能力预留，当前不接入。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('S-046',1,'条目','条目','内部接口均不鉴权，仅限局域网演示。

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
- `refund` 新增 `retry_count`（V7）；退款失败累计 3 次置 `status=3失败` 并发告警，不再无限重试。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('S-047',1,'条目','条目','| 项 | 值 |
| --- | --- |
| 模块目录 | `server8084-sms` |
| 服务身份 | `sms-server` |
| 端口 | 8084 |
| 直连调试地址 | `http://localhost:8084` |
| 鉴权 | `/sms/internal/**` 需请求头 `X-Internal-Token`，值取 `FISH_INTERNAL_TOKEN`（默认 `fish-internal-dev`） |
| 下游渠道 | fish-pbox `POST /sms/send-api` |');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('S-048',1,'条目','条目','| 接口 | 方法 | 状态 | 说明 |
| --- | --- | --- | --- |
| `/sms/internal/send` | POST | 已实现 | 内部接口：渲染模板并发送，按 `requestId` 幂等 |
| `/sms/internal/phones/exists` | GET | 已实现 | 内部接口：查询手机号是否在沙盒登记，返回 `registered` |');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('S-049',1,'条目','条目','`POST /sms/internal/send`

```json
{
  "requestId": "4f1c2f8e-8f0a-4c2f-9a1e-0d6b7c3a5e21",
  "templateCode": "LOGIN_CODE",
  "targetPhone": "13606666666",
  "sourceService": 1,
  "bizType": null,
  "bizId": null,
  "params": ["123456"]
}
```

| 字段 | 类型 | 必填 | 说明 |
| --- | --- | --- | --- |
| `requestId` | String(36) | 是 | 调用方生成的幂等号，建议 UUID |
| `templateCode` | String(32) | 是 | 模板码，见第 4 节 |
| `targetPhone` | String(20) | 是 | 接收手机号 |
| `sourceService` | Integer | 是 | 调用方服务码：1认证 2物流 3支付 4短信 |
| `bizType` | Integer | 否 | 全库统一业务类型词表，短信服务不解释 |
| `bizId` | String(36) | 否 | 调用方业务主键 |
| `params` | String[] | 是 | 模板参数，按 `{1}`..`{n}` 顺序对应 |

响应（成功与失败均 HTTP 200）：

```json
{
  "smsRecordId": 12,
  "requestId": "4f1c2f8e-8f0a-4c2f-9a1e-0d6b7c3a5e21",
  "result": 1,
  "failReason": null
}
```

| 字段 | 说明 |
| --- | --- |
| `result` | 1成功 2失败 |
| `failReason` | 失败原因，不含 `apiCode` |

口径：

- 同一 `requestId` 重复请求直接返回首次结果（含失败），不重复下发。
- 失败后调用方要重试必须换新 `requestId`。
- 模板参数个数与模板声明不一致返回 400 `INVALID_PARAM`；未知模板码返回 400 `TEMPLATE_NOT_FOUND`。
- 每次发送都写 `sms_record`，append-only；`content` 为脱敏后全文。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('S-050',1,'条目','条目','签名前缀 `【飞鱼速递】` 由代码统一拼接。

| 模板码 | messageType | 参数个数 | 正文 | 落库脱敏 |
| --- | --- | --- | --- | --- |
| `LOGIN_CODE` | CODE | 1 | 验证码提醒：尊敬的用户，您正在使用验证码登录，验证码为 {1} | 参数1整段替换为 `******` |
| `PAY_REMIND` | NOTICE | 4 | 您的到付快件 {1} 应付 {2} 元，请在 {3} 前完成支付：{4} | 参数4按 URL 脱敏 |
| `PAY_REMIND_FINAL` | NOTICE | 2 | 您的到付快件 {1} 应付 {2} 元，已逾期，请联系快递员处理 | 无 |
| `ARREARS_REMIND` | NOTICE | 3 | 您的快件 {1} 退回运费 {2} 元尚未支付，请及时结清：{3} | 参数3按 URL 脱敏 |
| `ARRIVAL_NOTICE` | NOTICE | 2 | 您的快件 {1} 已到达 {2}，请及时领取 | 无 |
| `SIGN_NOTICE` | NOTICE | 1 | 您的快件 {1} 已签收，感谢使用飞鱼速递 | 无 |
| `PROXY_SIGN_NOTICE` | NOTICE | 2 | 您的快件 {1} 已由 {2} 代收，如有疑问请联系快递员 | 无 |
| `RECEIVER_CODE` | NOTICE | 2 | 您的快件 {1} 收件码为 {2}，请当面出示给快递员 | 参数2整段替换为 `******` |
| `ALERT_NOTICE` | NOTICE | 1 | 系统告警：{1} | 无 |
| `LOST_NOTICE` | NOTICE | 1 | 您的快件 {1} 已登记丢失，可在 App 售后中申请理赔 | 无 |
| `CLAIM_SUBMITTED_NOTICE` | NOTICE | 2 | 您的快件 {1} 理赔申请已受理，理赔单号 {2}，可在 App 售后查看进度 | 无 |
| `CLAIM_APPROVED_NOTICE` | NOTICE | 2 | 您的快件 {1} 理赔已审核通过，核定赔付 {2} 元，我们将尽快安排赔付 | 无 |
| `CLAIM_PAID_NOTICE` | NOTICE | 3 | 您的快件 {1} 理赔已赔付，赔付金额 {2} 元，赔付单号 {3} | 无 |
| `CLAIM_REJECTED_NOTICE` | NOTICE | 2 | 您的快件 {1} 理赔申请未通过，原因：{2}，可在 App 售后查看详情 | 无 |
| `PICKUP_NOTICE` | NOTICE | 1 | 您的快件 {1} 已揽收，运输轨迹可在 App 查看 | 无 |
| `DELIVERY_FAIL_NOTICE` | NOTICE | 1 | 您的快件 {1} 本次派送未成功，请保持电话畅通，或联系快递员 | 无 |
| `RETURN_SIGN_NOTICE` | NOTICE | 1 | 您的快件 {1} 退回件已签收 | 无 |
| `PAY_SUCCESS_NOTICE` | NOTICE | 2 | 您的快件运费 {1} 元已支付成功，支付单号 {2} | 无 |
| `REFUND_DONE_NOTICE` | NOTICE | 2 | 您的退款 {1} 元已原路退回，退款单号 {2} | 无 |

`ARRIVAL_NOTICE` 仍为预留模板：暂无业务调用，文案保留以便后续接入。

pbox 适配：特殊发送方由 `apiCode` 识别，请求体不再携带 `senderPhone`、`messageType`；按模板业务分组发送 `businessCode/businessName`：`AUTH/认证`、`LOGISTICS/物流`、`PAYMENT/支付`、`CLAIM/理赔`。pbox 需至少 V5 迁移，否则业务标签不会落库。

URL 脱敏规则：只保留 `scheme://host[:port]` 与路径末段短码，中间路径以 `…` 代替；无法解析时整段替换为 `******`。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('S-051',1,'条目','条目','统一 RFC 9457 `ProblemDetail`，`Content-Type: application/problem+json`，自定义属性挂 `code`、`timestamp`。

| code | HTTP | 场景 |
| --- | --- | --- |
| `INVALID_PARAM` | 400 | 参数校验失败、参数个数不匹配 |
| `TEMPLATE_NOT_FOUND` | 400 | 未知模板码 |
| `NOT_FOUND` | 404 | 路径不存在 |
| `INTERNAL` | 500 | 未预期异常 |');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('S-052',1,'条目','条目','- 每个业务触发生成新的 `requestId`，不要复用；复用即视为重放。
- 发送失败不抛 5xx，调用方必须检查 `result`，为 2 时按自身策略处理。
- pbox 凭证只在短信服务配置（`sms.env` 的 `PBOX_*`），调用方不持有。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('S-053',1,'条目','条目','### 改动回写

- 定型结论写入 `agent/docs`（编号只能由 `ai_doc.py new` 分配，禁止手写）；未完成事项写为 todo（必须用 `ai_doc.py new --kind todo` 记录，不能只写回复）；操作步骤写为 manual；接口变化写对应契约条目；不新建平行文档。
- 代码审查结果与 `agent/knowledge/` 的内容维护不写入 `agent/docs/`；仅流程、架构、依赖等定型决策按本条款回写。
- 回写前先列出「本次改动影响哪些文档的哪些节」，逐项确认后再回复完成。
- 固定检查项：
  - 新增/改接口：更新对应服务契约条目（S-010~S-052），并同步相关规范条目与手册条目；
  - 新增跨服务调用：双方契约条目 + 操作手册的手动补偿步骤；
  - 新增置灰/占位入口：写入待办（`ai_doc.py new --kind todo`）；
  - 改数据/迁移：操作手册启动说明同步；
  - 更新所有被改条目的更新时间。
- 任务收尾前按 `AGENTS.md`「验证」做知识沉淀判断：项目事实/决策/规范→`agent/docs`（改后 `dump`/`export`/`check --verify`）；可复用经验/技法/踩坑→`agent/knowledge/<库>/` 并同步该库 `00-索引.md`；未完成事项→todo；都没有则回复「无需沉淀」；收尾回复末尾给一行回执。
- 只有跨项目可复用的原则才回写 agent-kit 模板/references 并记 CHANGELOG；项目专有内容不写入通用模板。

### 长时进程

- 为验证或测试启动的任何服务或进程（`gradlew bootRun`、后台 Gradle 任务、本地临时服务等），必须在当轮任务结束时、验证目的已达成时或用户明确表示不再需要时关闭。
- 启动前记录端口与 PID；关闭后复核端口/进程已释放，回复中说明关闭结果。
- 例外：用户当轮明确要求保持运行，则保留，并在回复里写明「服务仍在运行、端口、PID」。
- 会话前外部已启动的进程（非本会话启动）不擅自终止：在回复中报告 PID/端口与未关闭状态，需要关闭先询问用户。
- 会话中断导致未能关闭时，下一次回复开头先报告残留服务并询问是否关闭。
- `agent/hook/proc_guard.py` 会登记长时进程，可用 `py -3 agent/hook/proc_guard.py check --read-only` 核对残留（只读，不写 `procs.json`）。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('S-054',1,'条目','条目','### 触发

- 必须触发：大范围改动（跨模块/跨层、公共 API、核心领域模型、共享数据结构或协议）或复杂业务逻辑（多分支、状态机、结算/权限等）；涉及 equals/hashCode/compareTo、并发、序列化、资源生命周期的改动。
- 默认触发：其余代码改动；用户当轮明确说“跳过审查”时跳过，并在完成消息中注明“本轮跳过审查”。
- 不触发：纯文档、配置、资源、格式化改动。

### 流程

1. 主 agent 先概述改动：文件、意图、代码性质（生产/原型/脚本）、设计取舍、已知例外（性能、遗留、兼容）。
2. 派发只读子 agent；优先只读类型，若用通用子 agent 须在提示中禁止写文件和运行构建/进程。
3. 子 agent 必须读实际代码或差异，并从 `agent/knowledge/effective-java/00-索引.md` 按场景摘录 3–8 条相关条目；不得通读 90 条，也不得把索引当打卡清单。涉及项目稳定约定时同时参考 `agent/docs` 规范条目（S-001~S-008），冲突时项目规范优先。
4. 审查标准：不要“任何时刻机械遵守”，而要“默认遵循高价值原则，情境性条目做权衡，例外有理由”。对生产级 Java 代码，尤其公共 API 和核心领域代码，把《Effective Java》第 3 版作为强默认；对脚本、原型、遗留约束和性能热点，讲工程判断。真正要遵守的是背后的设计思想：优先正确、清晰、可维护，避免隐蔽陷阱，而不是逐条打卡。
5. 输出分级：必须修复 / 建议权衡 / 合理例外。每条给 file:line、对应 Item、理由、建议；没有问题的条目不罗列。
6. 主 agent 必须修完“必须修复”项才算完成；修复范围仅限审查发现的问题，不顺手重构。修完对相关项做一次聚焦复核；仍有未解决项则报告阻塞。对判定有异议的必须修复项，主 agent 须给出证据并重新分类，不得默默忽略。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('T-001',1,'目标','目标','`F-04` 我的页头部入口：消息、扫一扫仍只有图标，无点击行为；设置齿轮已改为进入设置页，
      设置页当前只有「账号中心」一项。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('T-001',2,'验收','验收','按原项描述完成并通过相应编译/复现验证；完成后从待办移除，定型结论回写 `agent/docs`。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('T-001',3,'说明','说明','所属小节：（无小节）

`F-04` 我的页头部入口：消息、扫一扫仍只有图标，无点击行为；设置齿轮已改为进入设置页，
      设置页当前只有「账号中心」一项。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('T-002',1,'目标','目标','`F-07` 地址录入增强：参考顺丰的「粘贴文本/图片智能识别」与手机号分机号，
      本轮地址簿未实现，后端也无分机号字段。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('T-002',2,'验收','验收','按原项描述完成并通过相应编译/复现验证；完成后从待办移除，定型结论回写 `agent/docs`。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('T-002',3,'说明','说明','所属小节：（无小节）

`F-07` 地址录入增强：参考顺丰的「粘贴文本/图片智能识别」与手机号分机号，
      本轮地址簿未实现，后端也无分机号字段。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('T-003',1,'目标','目标','`F-08` 智能下单联调：等待 `DEEPSEEK_API_KEY` 写入 `a_run_env/logistics.env` 并重启 8082，
      验证多轮补全、地址候选点选、运费试算与下单页预填；未配置时接口返回 `AI_UNAVAILABLE`。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('T-003',2,'验收','验收','按原项描述完成并通过相应编译/复现验证；完成后从待办移除，定型结论回写 `agent/docs`。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('T-003',3,'说明','说明','所属小节：（无小节）

`F-08` 智能下单联调：等待 `DEEPSEEK_API_KEY` 写入 `a_run_env/logistics.env` 并重启 8082，
      验证多轮补全、地址候选点选、运费试算与下单页预填；未配置时接口返回 `AI_UNAVAILABLE`。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('T-004',1,'目标','目标','`E-15` 清理未引用布局：`activity_register.xml`、`activity_forgot_password.xml`、
      `activity_account_switch.xml` 已无代码引用，删除前需用户明确点名。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('T-004',2,'验收','验收','按原项描述完成并通过相应编译/复现验证；完成后从待办移除，定型结论回写 `agent/docs`。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('T-004',3,'说明','说明','所属小节：（无小节）

`E-15` 清理未引用布局：`activity_register.xml`、`activity_forgot_password.xml`、
      `activity_account_switch.xml` 已无代码引用，删除前需用户明确点名。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('T-005',1,'目标','目标','`E-01` 端到端验收清单：17 个接口正常路径（以契约 §2 为准）+ 6 个错误码路径
      （`PWD_WRONG`、`SMS_WRONG`、`SMS_EXPIRED`、`NO_ACCOUNT`、`PHONE_EXISTS`、`RATE_LIMITED`）。
      当前 `src/test` 为空，只能手工验证。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('T-005',2,'验收','验收','按原项描述完成并通过相应编译/复现验证；完成后从待办移除，定型结论回写 `agent/docs`。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('T-005',3,'说明','说明','所属小节：A 收尾必做

`E-01` 端到端验收清单：17 个接口正常路径（以契约 §2 为准）+ 6 个错误码路径
      （`PWD_WRONG`、`SMS_WRONG`、`SMS_EXPIRED`、`NO_ACCOUNT`、`PHONE_EXISTS`、`RATE_LIMITED`）。
      当前 `src/test` 为空，只能手工验证。

### 模块说明（原文件保留）

无。
鉴权与账号安全项已整体搁置，见 `搁置/搁置清单.md` `G-06`：
`S-01`、`S-02`、`E-04`、`F-03`、`F-04`、`F-05`、`F-01`、`F-07`、`F-10`。
`F-09`（内部接口令牌）已完成，auth 的 `/auth/internal/**` 已统一校验 `X-Internal-Token`。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('T-006',1,'目标','目标','`E-05` 自动化测试脚手架：引入测试依赖并补关键路径用例。
      涉及依赖下载，执行前需用户授权。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('T-006',2,'验收','验收','按原项描述完成并通过相应编译/复现验证；完成后从待办移除，定型结论回写 `agent/docs`。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('T-006',3,'说明','说明','所属小节：C 工程与长期

`E-05` 自动化测试脚手架：引入测试依赖并补关键路径用例。
      涉及依赖下载，执行前需用户授权。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('T-007',1,'目标','目标','`L-01` 请求链路 ID 与 Actuator 指标：目前排障只能靠 `/auth/health` 与库表日志。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('T-007',2,'验收','验收','按原项描述完成并通过相应编译/复现验证；完成后从待办移除，定型结论回写 `agent/docs`。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('T-007',3,'说明','说明','所属小节：C 工程与长期

`L-01` 请求链路 ID 与 Actuator 指标：目前排障只能靠 `/auth/health` 与库表日志。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('T-008',1,'目标','目标','`F-15` 到付催付与欠费处置（后端已完成）：`4派送中` 建 48 小时到付单、8h×6 催付、
      第 6 次置 `status=6` 并写 `payment_outbox(event_type=1)`；退回签收建 `biz_type=5`、
      1/3/7 天催收、`GET /payment/arrears` 与结清、下单硬拦截 fail-open 均已实现。
      剩余：催付短信已接短信服务（待 `fish-pbox` 真机验证）；App 欠费入口已实现；
      到付无账号收款待做。
      - 到付无账号收款：向收件人手机号发送支付二维码/链接，收件人无需登录 App 即可付款；
        复用 precreate + pay_token，保留现有二维码能力。寄付 App 端以支付宝 App 支付为主，
        二维码仅作拉起失败兜底。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('T-008',2,'验收','验收','按原项描述完成并通过相应编译/复现验证；完成后从待办移除，定型结论回写 `agent/docs`。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('T-008',3,'说明','说明','所属小节：（无小节）

`F-15` 到付催付与欠费处置（后端已完成）：`4派送中` 建 48 小时到付单、8h×6 催付、
      第 6 次置 `status=6` 并写 `payment_outbox(event_type=1)`；退回签收建 `biz_type=5`、
      1/3/7 天催收、`GET /payment/arrears` 与结清、下单硬拦截 fail-open 均已实现。
      剩余：催付短信已接短信服务（待 `fish-pbox` 真机验证）；App 欠费入口已实现；
      到付无账号收款待做。
      - 到付无账号收款：向收件人手机号发送支付二维码/链接，收件人无需登录 App 即可付款；
        复用 precreate + pay_token，保留现有二维码能力。寄付 App 端以支付宝 App 支付为主，
        二维码仅作拉起失败兜底。

### 模块说明（原文件保留）

标注：`[待裁决]` 需要用户决定；`[默认]` 已按默认值执行；`[实现时定]` 编码时按实际情况选。均不阻塞建表。
`E-07` 计费规则缓存、`F-08` 地址缓存过期策略、`F-10` 路由撤并链校验；
重启条件见 `搁置/搁置清单.md`。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('T-009',1,'目标','目标','`F-17` App 沙箱支付接入（已完成）：下单页固定模拟渠道，收银台可切换
      「模拟支付/支付宝沙箱」；沙箱以 App 支付为主、二维码兜底，后端
      precreate/app-pay/sync/notify/refund 已完成，`a_run_env/payment.env` 已开沙箱；
      真机验证已完成。剩余：异步通知（`ALIPAY_NOTIFY_URL` 为空，只走查单）、
      司机端到付收款弹窗仍展示文本二维码。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('T-009',2,'验收','验收','按原项描述完成并通过相应编译/复现验证；完成后从待办移除，定型结论回写 `agent/docs`。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('T-009',3,'说明','说明','所属小节：（无小节）

`F-17` App 沙箱支付接入（已完成）：下单页固定模拟渠道，收银台可切换
      「模拟支付/支付宝沙箱」；沙箱以 App 支付为主、二维码兜底，后端
      precreate/app-pay/sync/notify/refund 已完成，`a_run_env/payment.env` 已开沙箱；
      真机验证已完成。剩余：异步通知（`ALIPAY_NOTIFY_URL` 为空，只走查单）、
      司机端到付收款弹窗仍展示文本二维码。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('T-010',1,'目标','目标','`E-09` Outbox 投递收尾：定时投递、死信人工重投接口、数据库租约多实例互斥已完成；
      告警已走 `ALERT_NOTICE` 短信，剩余告警手机号配置化与真实下发验证。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('T-010',2,'验收','验收','按原项描述完成并通过相应编译/复现验证；完成后从待办移除，定型结论回写 `agent/docs`。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('T-010',3,'说明','说明','所属小节：（无小节）

`E-09` Outbox 投递收尾：定时投递、死信人工重投接口、数据库租约多实例互斥已完成；
      告警已走 `ALERT_NOTICE` 短信，剩余告警手机号配置化与真实下发验证。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('T-011',1,'目标','目标','`E-10` 支付宝退款渠道接入：已补 `alipay.trade.refund`，结算时调用并写
      `channel_refund_no=ALIPAY-R-*`；失败保持待退款，由 `RefundRetryJob` 每 5 分钟回查重试。
      剩余：退款结果主动查询（`alipay.trade.fastpay.refund.query`）与人工补偿入口。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('T-011',2,'验收','验收','按原项描述完成并通过相应编译/复现验证；完成后从待办移除，定型结论回写 `agent/docs`。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('T-011',3,'说明','说明','所属小节：（无小节）

`E-10` 支付宝退款渠道接入：已补 `alipay.trade.refund`，结算时调用并写
      `channel_refund_no=ALIPAY-R-*`；失败保持待退款，由 `RefundRetryJob` 每 5 分钟回查重试。
      剩余：退款结果主动查询（`alipay.trade.fastpay.refund.query`）与人工补偿入口。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('T-012',1,'目标','目标','`E-16` 支付/客户端剩余权衡（本轮已修租约、告警、唯一键、切渠道、时钟等主项）：
      `uk_active_biz` 与迟到支付/重复支付分支的冲突需真实回归验证，必要时捕获后转人工；
      mock 渠道重复支付退款仍靠人工（退款重试只扫支付宝）；`/payment/arrears` 未鉴权；
      欠费催收抢占后进程崩溃不自动补发；换渠道临时单可能短暂成为孤儿（过期任务清理）；
      App `TokenRefresher` 结果被丢弃时仍返回 OK，调用方可能误判。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('T-012',2,'验收','验收','按原项描述完成并通过相应编译/复现验证；完成后从待办移除，定型结论回写 `agent/docs`。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('T-012',3,'说明','说明','所属小节：（无小节）

`E-16` 支付/客户端剩余权衡（本轮已修租约、告警、唯一键、切渠道、时钟等主项）：
      `uk_active_biz` 与迟到支付/重复支付分支的冲突需真实回归验证，必要时捕获后转人工；
      mock 渠道重复支付退款仍靠人工（退款重试只扫支付宝）；`/payment/arrears` 未鉴权；
      欠费催收抢占后进程崩溃不自动补发；换渠道临时单可能短暂成为孤儿（过期任务清理）；
      App `TokenRefresher` 结果被丢弃时仍返回 OK，调用方可能误判。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('T-013',1,'目标','目标','`E-12` App 多账号后续：账号切换列表头像仍用手机号缩写、
      账号管理（删除已保存账号）。
      会话绝对上限已完成（30 天 + refresh 轮换，D-128），不再列为待办。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('T-013',2,'验收','验收','按原项描述完成并通过相应编译/复现验证；完成后从待办移除，定型结论回写 `agent/docs`。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('T-013',3,'说明','说明','所属小节：（无小节）

`E-12` App 多账号后续：账号切换列表头像仍用手机号缩写、
      账号管理（删除已保存账号）。
      会话绝对上限已完成（30 天 + refresh 轮换，D-128），不再列为待办。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('T-014',1,'目标','目标','`F-21` 理赔后续：审核结果短信已完成（提交/通过/赔付/驳回，均发寄件人），
      推送通道尚未接入；剩余 App 申请页照片缩略图与删除、我的理赔分页与下拉刷新。
      重启 8082 使服务端 `evidencePhotos` 必填校验生效；工作台代录的文件上传尚未做浏览器端到端回归。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('T-014',2,'验收','验收','按原项描述完成并通过相应编译/复现验证；完成后从待办移除，定型结论回写 `agent/docs`。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('T-014',3,'说明','说明','所属小节：（无小节）

`F-21` 理赔后续：审核结果短信已完成（提交/通过/赔付/驳回，均发寄件人），
      推送通道尚未接入；剩余 App 申请页照片缩略图与删除、我的理赔分页与下拉刷新。
      重启 8082 使服务端 `evidencePhotos` 必填校验生效；工作台代录的文件上传尚未做浏览器端到端回归。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('T-015',1,'目标','目标','`E-13` 访客优先后续：登录成功后自动继续原操作（当前需再点一次）、
      退出登录清地址草稿、业务使用中会话失效立即切访客态、连接服务入口是否仅 debug 展示。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('T-015',2,'验收','验收','按原项描述完成并通过相应编译/复现验证；完成后从待办移除，定型结论回写 `agent/docs`。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('T-015',3,'说明','说明','所属小节：（无小节）

`E-13` 访客优先后续：登录成功后自动继续原操作（当前需再点一次）、
      退出登录清地址草稿、业务使用中会话失效立即切访客态、连接服务入口是否仅 debug 展示。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('T-016',1,'目标','目标','`[待裁决]` `approval.status=4 已撤回` 的触发条件与操作权限。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('T-016',2,'验收','验收','按原项描述完成并通过相应编译/复现验证；完成后从待办移除，定型结论回写 `agent/docs`。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('T-016',3,'说明','说明','所属小节：D 设计未决

`[待裁决]` `approval.status=4 已撤回` 的触发条件与操作权限。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('T-017',1,'目标','目标','`[待裁决]` 同一运单多次异常、多次退回是否限制次数。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('T-017',2,'验收','验收','按原项描述完成并通过相应编译/复现验证；完成后从待办移除，定型结论回写 `agent/docs`。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('T-017',3,'说明','说明','所属小节：D 设计未决

`[待裁决]` 同一运单多次异常、多次退回是否限制次数。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('T-018',1,'目标','目标','`[默认]` 异常解除不建表，用动作码 13，按最近一条 `waybill_exception.status_before` 判定目标状态。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('T-018',2,'验收','验收','按原项描述完成并通过相应编译/复现验证；完成后从待办移除，定型结论回写 `agent/docs`。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('T-018',3,'说明','说明','所属小节：D 设计未决

`[默认]` 异常解除不建表，用动作码 13，按最近一条 `waybill_exception.status_before` 判定目标状态。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('T-019',1,'目标','目标','`[默认]` 改址流程未设计，需要时扩 `biz_type`。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('T-019',2,'验收','验收','按原项描述完成并通过相应编译/复现验证；完成后从待办移除，定型结论回写 `agent/docs`。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('T-019',3,'说明','说明','所属小节：D 设计未决

`[默认]` 改址流程未设计，需要时扩 `biz_type`。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('T-020',1,'目标','目标','`[实现时定]` `apply_round` 并发下的唯一键重试；当前取值为「已有退回/取消条数 + 1」。

### 支付');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('T-020',2,'验收','验收','按原项描述完成并通过相应编译/复现验证；完成后从待办移除，定型结论回写 `agent/docs`。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('T-020',3,'说明','说明','所属小节：D 设计未决

`[实现时定]` `apply_round` 并发下的唯一键重试；当前取值为「已有退回/取消条数 + 1」。

### 支付');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('T-021',1,'目标','目标','`[默认]` 到付超时介入复活原单：`6→1`，`remind_count` 清零、有效期顺延 48 小时、重新生成 `pay_token`；不新建支付单。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('T-021',2,'验收','验收','按原项描述完成并通过相应编译/复现验证；完成后从待办移除，定型结论回写 `agent/docs`。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('T-021',3,'说明','说明','所属小节：D 设计未决

`[默认]` 到付超时介入复活原单：`6→1`，`remind_count` 清零、有效期顺延 48 小时、重新生成 `pay_token`；不新建支付单。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('T-022',1,'目标','目标','`[待裁决]` 部分退款：当前全额，扩展时放开 `refund.uk_payment`。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('T-022',2,'验收','验收','按原项描述完成并通过相应编译/复现验证；完成后从待办移除，定型结论回写 `agent/docs`。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('T-022',3,'说明','说明','所属小节：D 设计未决

`[待裁决]` 部分退款：当前全额，扩展时放开 `refund.uk_payment`。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('T-023',1,'目标','目标','`[待裁决]` 退款失败补偿：人工重试还是自动重试。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('T-023',2,'验收','验收','按原项描述完成并通过相应编译/复现验证；完成后从待办移除，定型结论回写 `agent/docs`。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('T-023',3,'说明','说明','所属小节：D 设计未决

`[待裁决]` 退款失败补偿：人工重试还是自动重试。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('T-024',1,'目标','目标','`[待裁决]` 关闭后迟到支付：已按 `markLatePaid` 记账并备注；剩余对账发现与人工退款。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('T-024',2,'验收','验收','按原项描述完成并通过相应编译/复现验证；完成后从待办移除，定型结论回写 `agent/docs`。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('T-024',3,'说明','说明','所属小节：D 设计未决

`[待裁决]` 关闭后迟到支付：已按 `markLatePaid` 记账并备注；剩余对账发现与人工退款。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('T-025',1,'目标','目标','`[待裁决]` 多笔欠费的账户升级处置（冻结、人工追缴）。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('T-025',2,'验收','验收','按原项描述完成并通过相应编译/复现验证；完成后从待办移除，定型结论回写 `agent/docs`。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('T-025',3,'说明','说明','所属小节：D 设计未决

`[待裁决]` 多笔欠费的账户升级处置（冻结、人工追缴）。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('T-026',1,'目标','目标','`[默认]` 欠费硬拦截调用支付服务失败时 fail-open：不阻断下单，记告警，欠费继续催收。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('T-026',2,'验收','验收','按原项描述完成并通过相应编译/复现验证；完成后从待办移除，定型结论回写 `agent/docs`。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('T-026',3,'说明','说明','所属小节：D 设计未决

`[默认]` 欠费硬拦截调用支付服务失败时 fail-open：不阻断下单，记告警，欠费继续催收。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('T-027',1,'目标','目标','`[实现时定]` 欠费催收调度：以 `payment.closed_at` 为基准第 1/3/7 天发送 `ARREARS_REMIND`，按 `payment_reminder(remind_type=2, remind_no)` 判重，且只统计 `created_at >= payment.closed_at` 的记录。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('T-027',2,'验收','验收','按原项描述完成并通过相应编译/复现验证；完成后从待办移除，定型结论回写 `agent/docs`。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('T-027',3,'说明','说明','所属小节：D 设计未决

`[实现时定]` 欠费催收调度：以 `payment.closed_at` 为基准第 1/3/7 天发送 `ARREARS_REMIND`，按 `payment_reminder(remind_type=2, remind_no)` 判重，且只统计 `created_at >= payment.closed_at` 的记录。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('T-028',1,'目标','目标','`[实现时定]` 渠道日终对账。

### 人员与组织');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('T-028',2,'验收','验收','按原项描述完成并通过相应编译/复现验证；完成后从待办移除，定型结论回写 `agent/docs`。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('T-028',3,'说明','说明','所属小节：D 设计未决

`[实现时定]` 渠道日终对账。

### 人员与组织');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('T-029',1,'目标','目标','`[待裁决]` 离职日志表：记录每次上工开始/结束时间。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('T-029',2,'验收','验收','按原项描述完成并通过相应编译/复现验证；完成后从待办移除，定型结论回写 `agent/docs`。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('T-029',3,'说明','说明','所属小节：D 设计未决

`[待裁决]` 离职日志表：记录每次上工开始/结束时间。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('T-030',1,'目标','目标','`[待裁决]` 岗位变更历史。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('T-030',2,'验收','验收','按原项描述完成并通过相应编译/复现验证；完成后从待办移除，定型结论回写 `agent/docs`。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('T-030',3,'说明','说明','所属小节：D 设计未决

`[待裁决]` 岗位变更历史。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('T-031',1,'目标','目标','`[默认]` 入职申请即审：核验通过即建员工与 `approval(status=2)`，无人工待审与驳回回滚。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('T-031',2,'验收','验收','按原项描述完成并通过相应编译/复现验证；完成后从待办移除，定型结论回写 `agent/docs`。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('T-031',3,'说明','说明','所属小节：D 设计未决

`[默认]` 入职申请即审：核验通过即建员工与 `approval(status=2)`，无人工待审与驳回回滚。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('T-032',1,'目标','目标','`[待裁决]` 卡车司机就职渠道。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('T-032',2,'验收','验收','按原项描述完成并通过相应编译/复现验证；完成后从待办移除，定型结论回写 `agent/docs`。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('T-032',3,'说明','说明','所属小节：D 设计未决

`[待裁决]` 卡车司机就职渠道。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('T-033',1,'目标','目标','`[待裁决]` 培训记录录错、手机号变更的人工补救通道。

### 计费');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('T-033',2,'验收','验收','按原项描述完成并通过相应编译/复现验证；完成后从待办移除，定型结论回写 `agent/docs`。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('T-033',3,'说明','说明','所属小节：D 设计未决

`[待裁决]` 培训记录录错、手机号变更的人工补救通道。

### 计费');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('T-034',1,'目标','目标','`[待裁决]` 偏远地区附加费、超重/超规格附加费。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('T-034',2,'验收','验收','按原项描述完成并通过相应编译/复现验证；完成后从待办移除，定型结论回写 `agent/docs`。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('T-034',3,'说明','说明','所属小节：D 设计未决

`[待裁决]` 偏远地区附加费、超重/超规格附加费。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('T-035',1,'目标','目标','`[默认]` 报价与下单之间不锁价，以落库结果为准。

### 路由与车辆');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('T-035',2,'验收','验收','按原项描述完成并通过相应编译/复现验证；完成后从待办移除，定型结论回写 `agent/docs`。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('T-035',3,'说明','说明','所属小节：D 设计未决

`[默认]` 报价与下单之间不锁价，以落库结果为准。

### 路由与车辆');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('T-036',1,'目标','目标','`[待裁决]` 派送方式：当前仅支持上门派送；快递员现场改投与系统按距离推荐未设计。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('T-036',2,'验收','验收','按原项描述完成并通过相应编译/复现验证；完成后从待办移除，定型结论回写 `agent/docs`。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('T-036',3,'说明','说明','所属小节：D 设计未决

`[待裁决]` 派送方式：当前仅支持上门派送；快递员现场改投与系统按距离推荐未设计。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('T-037',1,'目标','目标','`[待裁决]` 班次：同一起终点多条班次暂不支持。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('T-037',2,'验收','验收','按原项描述完成并通过相应编译/复现验证；完成后从待办移除，定型结论回写 `agent/docs`。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('T-037',3,'说明','说明','所属小节：D 设计未决

`[待裁决]` 班次：同一起终点多条班次暂不支持。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('T-038',1,'目标','目标','`[待裁决]` 车辆调度、装载率、司机排班。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('T-038',2,'验收','验收','按原项描述完成并通过相应编译/复现验证；完成后从待办移除，定型结论回写 `agent/docs`。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('T-038',3,'说明','说明','所属小节：D 设计未决

`[待裁决]` 车辆调度、装载率、司机排班。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('T-039',1,'目标','目标','`F-20` 回程车调度恢复：工作台候选已收窄为只取线路起点网点的司机/车辆（D-099），
      支线「营业网点 → 枢纽」允许目的枢纽资源派车的分支暂时移除。恢复时改回
      `HandoverResourceRule` 的支线分支，并同步契约 §19.2 与操作手册 §5.7。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('T-039',2,'验收','验收','按原项描述完成并通过相应编译/复现验证；完成后从待办移除，定型结论回写 `agent/docs`。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('T-039',3,'说明','说明','所属小节：D 设计未决

`F-20` 回程车调度恢复：工作台候选已收窄为只取线路起点网点的司机/车辆（D-099），
      支线「营业网点 → 枢纽」允许目的枢纽资源派车的分支暂时移除。恢复时改回
      `HandoverResourceRule` 的支线分支，并同步契约 §19.2 与操作手册 §5.7。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('T-040',1,'目标','目标','`[默认]` 撤并链超过 5 层或成环时转人工；当前无撤并数据，见搁置清单 `G-03`。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('T-040',2,'验收','验收','按原项描述完成并通过相应编译/复现验证；完成后从待办移除，定型结论回写 `agent/docs`。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('T-040',3,'说明','说明','所属小节：D 设计未决

`[默认]` 撤并链超过 5 层或成环时转人工；当前无撤并数据，见搁置清单 `G-03`。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('T-041',1,'目标','目标','`[默认]` 中转时效只存标准值，不预估到达。

### 短信');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('T-041',2,'验收','验收','按原项描述完成并通过相应编译/复现验证；完成后从待办移除，定型结论回写 `agent/docs`。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('T-041',3,'说明','说明','所属小节：D 设计未决

`[默认]` 中转时效只存标准值，不预估到达。

### 短信');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('T-042',1,'目标','目标','`[待裁决]` 同一手机号发送限流。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('T-042',2,'验收','验收','按原项描述完成并通过相应编译/复现验证；完成后从待办移除，定型结论回写 `agent/docs`。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('T-042',3,'说明','说明','所属小节：D 设计未决

`[待裁决]` 同一手机号发送限流。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('T-043',1,'目标','目标','`[待裁决]` 长文案超过 `VARCHAR(600)` 的截断策略。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('T-043',2,'验收','验收','按原项描述完成并通过相应编译/复现验证；完成后从待办移除，定型结论回写 `agent/docs`。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('T-043',3,'说明','说明','所属小节：D 设计未决

`[待裁决]` 长文案超过 `VARCHAR(600)` 的截断策略。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('T-044',1,'目标','目标','`[待裁决]` 渠道切换：目前只有 Pbox。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('T-044',2,'验收','验收','按原项描述完成并通过相应编译/复现验证；完成后从待办移除，定型结论回写 `agent/docs`。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('T-044',3,'说明','说明','所属小节：D 设计未决

`[待裁决]` 渠道切换：目前只有 Pbox。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('T-045',1,'目标','目标','`[待裁决]` 网点管理：管理端新增/编辑/停用网点、责任区 `adcode` 维护、层级与地址校验。
      当前管理台只展示现有网点，CRUD 整块延后；重启前需先定层级约束与责任区冲突规则。
      - 地址录入计划接入高德 API，复用现有 `logistics.amap` 配置与地址服务，不手填经纬度。
      - 该延后范围包含网点表单、地址解析、责任区维护，A–D 轮均不做。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('T-045',2,'验收','验收','按原项描述完成并通过相应编译/复现验证；完成后从待办移除，定型结论回写 `agent/docs`。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('T-045',3,'说明','说明','所属小节：已延后

`[待裁决]` 网点管理：管理端新增/编辑/停用网点、责任区 `adcode` 维护、层级与地址校验。
      当前管理台只展示现有网点，CRUD 整块延后；重启前需先定层级约束与责任区冲突规则。
      - 地址录入计划接入高德 API，复用现有 `logistics.amap` 配置与地址服务，不手填经纬度。
      - 该延后范围包含网点表单、地址解析、责任区维护，A–D 轮均不做。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('T-046',1,'目标','目标','**核实指导教师姓名**：开题报告写「朱宁」，中期检查表预填「朱圳鑫」，选题表为「朱圳鑫 / 郭剑平」。封面、页眉、评语表都要用，排版前必须定。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('T-046',2,'验收','验收','按原项描述完成并通过相应编译/复现验证；完成后从待办移除，定型结论回写 `agent/docs`。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('T-046',3,'说明','说明','所属小节：阻塞项

**核实指导教师姓名**：开题报告写「朱宁」，中期检查表预填「朱圳鑫」，选题表为「朱圳鑫 / 郭剑平」。封面、页眉、评语表都要用，排版前必须定。

### 模块说明（原文件保留）

> 产出位置：`C:\Users\Lenovo\Desktop\毕设目录\论文产出\`（成稿 .doc、全文 md、分章源稿、figs、截图）。
> 项目内只保留源稿与记录：`.ai/草稿/论文/`、`agent/docs` 草稿条目 R-005 论文自检报告、本待办。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('T-047',1,'目标','目标','**修复 Word 保存**：本机 Word COM 的 `SaveAs2` 对任意文档均挂起（已用最小空文档复现，非沙箱问题）。修复后执行 `.ai\脚本\生成论文.ps1` 可直接产出 docx；否则用生成的 `.doc` 在 Word 中「另存为」docx。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('T-047',2,'验收','验收','按原项描述完成并通过相应编译/复现验证；完成后从待办移除，定型结论回写 `agent/docs`。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('T-047',3,'说明','说明','所属小节：阻塞项

**修复 Word 保存**：本机 Word COM 的 `SaveAs2` 对任意文档均挂起（已用最小空文档复现，非沙箱问题）。修复后执行 `.ai\脚本\生成论文.ps1` 可直接产出 docx；否则用生成的 `.doc` 在 Word 中「另存为」docx。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('T-048',1,'目标','目标','补运营端截图 3—5 张：网点管理、线路与路由、计费规则三个配置页（第 4.3 节现在只有概览、网点作业、运单监管三张）');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('T-048',2,'验收','验收','按原项描述完成并通过相应编译/复现验证；完成后从待办移除，定型结论回写 `agent/docs`。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('T-048',3,'说明','说明','所属小节：交付前补齐

补运营端截图 3—5 张：网点管理、线路与路由、计费规则三个配置页（第 4.3 节现在只有概览、网点作业、运单监管三张）');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('T-049',1,'目标','目标','确认图 3.1—3.5 的 SVG 在 Word 中是否正常显示；不显示则在 Word 中另存为 PNG 后替换');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('T-049',2,'验收','验收','按原项描述完成并通过相应编译/复现验证；完成后从待办移除，定型结论回写 `agent/docs`。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('T-049',3,'说明','说明','所属小节：交付前补齐

确认图 3.1—3.5 的 SVG 在 Word 中是否正常显示；不显示则在 Word 中另存为 PNG 后替换');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('T-050',1,'目标','目标','目检 12 张 App 截图在 A4 版式下的缩放比例，必要时改为双图并排');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('T-050',2,'验收','验收','按原项描述完成并通过相应编译/复现验证；完成后从待办移除，定型结论回写 `agent/docs`。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('T-050',3,'说明','说明','所属小节：交付前补齐

目检 12 张 App 截图在 A4 版式下的缩放比例，必要时改为双图并排');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('T-051',1,'目标','目标','目录只列两级、页码前置罗马正文重编、每章另起页 —— 需在 Word 中确认');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('T-051',2,'验收','验收','按原项描述完成并通过相应编译/复现验证；完成后从待办移除，定型结论回写 `agent/docs`。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('T-051',3,'说明','说明','所属小节：格式与内容

目录只列两级、页码前置罗马正文重编、每章另起页 —— 需在 Word 中确认');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('T-052',1,'目标','目标','摘要 293 字、英文摘要 141 实词，已达标但需导师确认字数口径');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('T-052',2,'验收','验收','按原项描述完成并通过相应编译/复现验证；完成后从待办移除，定型结论回写 `agent/docs`。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('T-052',3,'说明','说明','所属小节：格式与内容

摘要 293 字、英文摘要 141 实词，已达标但需导师确认字数口径');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('T-053',1,'目标','目标','结论 640 汉字，若导师要求严格 600 字需再压 40 字');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('T-053',2,'验收','验收','按原项描述完成并通过相应编译/复现验证；完成后从待办移除，定型结论回写 `agent/docs`。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('T-053',3,'说明','说明','所属小节：格式与内容

结论 640 汉字，若导师要求严格 600 字需再压 40 字');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('T-054',1,'目标','目标','表 5.2 为 12 行合并用例，若学院要求一行一编号需回退为 20 行');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('T-054',2,'验收','验收','按原项描述完成并通过相应编译/复现验证；完成后从待办移除，定型结论回写 `agent/docs`。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('T-054',3,'说明','说明','所属小节：格式与内容

表 5.2 为 12 行合并用例，若学院要求一行一编号需回退为 20 行');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('T-055',1,'目标','目标','首次查重最迟 2027-03-04 前完成，为二次查重留 15 天缓冲');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('T-055',2,'验收','验收','按原项描述完成并通过相应编译/复现验证；完成后从待办移除，定型结论回写 `agent/docs`。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('T-055',3,'说明','说明','所属小节：查重与归档（寒假后）

首次查重最迟 2027-03-04 前完成，为二次查重留 15 天缓冲');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('T-056',1,'目标','目标','AIGC 检测比例 ≤ 30%，正文章节需人工改写降比例');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('T-056',2,'验收','验收','按原项描述完成并通过相应编译/复现验证；完成后从待办移除，定型结论回写 `agent/docs`。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('T-056',3,'说明','说明','所属小节：查重与归档（寒假后）

AIGC 检测比例 ≤ 30%，正文章节需人工改写降比例');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('T-057',1,'目标','目标','资料袋 9 项归档（含光盘与 AIGC 检测报告），2027-05-05 前提交');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('T-057',2,'验收','验收','按原项描述完成并通过相应编译/复现验证；完成后从待办移除，定型结论回写 `agent/docs`。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('T-057',3,'说明','说明','所属小节：查重与归档（寒假后）

资料袋 9 项归档（含光盘与 AIGC 检测报告），2027-05-05 前提交');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('T-058',1,'目标','目标','报告“总结与体会”当前为 AI 辅助草稿（955 字），提交前由本人结合真实体会润色定稿。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('T-058',2,'验收','验收','按原项描述完成并通过相应编译/复现验证；完成后从待办移除，定型结论回写 `agent/docs`。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('T-058',3,'说明','说明','所属小节：云计算平台运维与管理【中软】课程设计

报告“总结与体会”当前为 AI 辅助草稿（955 字），提交前由本人结合真实体会润色定稿。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('T-059',1,'目标','目标','交付物位于 `C:\Users\Lenovo\Desktop\云计算平台运维与管理\产出\`；当前配图为标注“示意渲染”的统一风格渲染图，后续在可关闭 VBS 的环境可按 `04-部署与运维手册.md` 复验并替换为真实截图。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('T-059',2,'验收','验收','按原项描述完成并通过相应编译/复现验证；完成后从待办移除，定型结论回写 `agent/docs`。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('T-059',3,'说明','说明','所属小节：云计算平台运维与管理【中软】课程设计

交付物位于 `C:\Users\Lenovo\Desktop\云计算平台运维与管理\产出\`；当前配图为标注“示意渲染”的统一风格渲染图，后续在可关闭 VBS 的环境可按 `04-部署与运维手册.md` 复验并替换为真实截图。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('T-060',1,'目标','目标','补齐本阶段闭环任务 C-04 剩余客服工作台，使「App 发货 → 中转 → 签收（含寄付）」闭环全部完成。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('T-060',2,'验收','验收','客服工作台落地并验证，C-04 标记完成，闭环任务清单与相关规范同步更新。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('T-060',3,'说明','说明','状态：有效（产出物）
用途：本阶段「App 发货 → 中转 → 签收（含寄付）」闭环的唯一进度视图；接任务前读，完成即删。
更新时间：2026-11-30');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('T-060',4,'1 范围','1 范围','依据 D-037：

```text
用户在 App 下单并支付 → 快递员揽收 → 网点装车发车 → 转运中心
→ 干线运输 → 派送网点 → 快递员签收
```

闭环外（本阶段不推进）：到付与欠费、驿站运营（已搁置）、退回运输、路由撤并、实名认证。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('T-060',5,'2 任务','2 任务','| 编号 | 任务 | 状态 | 依赖 | 完成标准 |
| --- | --- | --- | --- | --- |
| `C-01` | 员工身份注册页 | 已完成 | 样式图 | 已实现凭证入职页、发证脚本、入职接口与角色授予 |
| `C-02a` | App 地址簿 | 已完成 | `C-01` | 我的页地址簿支持增删改与设默认，走真实接口 |
| `C-02b` | App 下单与支付 | 已完成 | `C-02a` | 寄件信息、试算、确认下单已走通；模拟支付与支付宝沙箱 App 支付已接入，二维码兜底 |
| `C-02c` | App 运单列表/详情/轨迹 | 已完成 | `C-02b` | 订单页列表、详情、轨迹、继续支付与取消已实现（D-058） |
| `C-03` | 揽收前支付校验 | 已完成 | `C-02b` | 寄付运单 `pay_status=0` 时揽收返回 409 `PAYMENT_REQUIRED`，到付直接放行（D-056） |
| `C-04` | 员工侧流程驱动 | 进行中（客服） | `C-03` | 员工端入口、揽收核验、司机交接单、派送签收已实现；客服工作台未做 |
| `C-05` | 401 自动续期 | 已完成 | `C-02b` | 冷启动静默恢复登录，access 过期后自动 refresh 并重放原请求（D-054） |
| `C-06` | 接口切真实后端 | 已完成 | `C-01`~`C-05` | 全部页面已走真实 HTTP；`MockAuthApi` 无引用 |');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('T-060',6,'3 当前阻塞','3 当前阻塞','- `C-04` 仅剩客服工作台；司机交接单与派送签收已完成。其余无阻塞。地址簿、下单、模拟支付已接通；网点覆盖见操作手册 §9。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('T-060',7,'4 关联决策','4 关联决策','`D-037` 闭环范围；`D-038` 员工数据由注册流程产生；`D-056` 运单支付状态快照；`D-058` 订单页复用详情响应；`D-061` 员工端入口以员工记录为准；`D-072` 发货码核验；`D-074` 建单即封单；`D-075` 网点工作台；`D-076` 司机 App 交接单；`D-078` 车辆司机定位；`D-082` 到件与派送；`D-083` App 派送；`D-084` 签收短信；`D-085` 寄件人绑定；`D-089`/`D-090` 揽收拍照；`D-095` 订单分类；`D-099` 候选资源收紧。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('T-061',1,'目标','目标','推进「G-01 实名认证与身份证信息」相关事项。

搁置原因：毕业设计不做实名核验，需要证件数据合规与第三方核验服务，成本高于收益。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('T-061',2,'验收','验收','需要真实身份核验、法务要求留存证件，或接入第三方实名服务时。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('T-061',3,'说明','说明','- 搁置原因：毕业设计不做实名核验，需要证件数据合规与第三方核验服务，成本高于收益。
- 影响面：`auth_user_profile` 不设 `verified` 字段；`real_name` 只是用户自填值，不代表已核验身份。
- 重启条件：需要真实身份核验、法务要求留存证件，或接入第三方实名服务时。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('T-062',1,'目标','目标','推进「G-02 缓存策略优化」相关事项。

搁置原因：两项都不影响主链路，且需要真实流量才能判断阈值与收益。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('T-062',2,'验收','验收','报价接口出现明显慢查询，或地址数据出现大面积漂移。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('T-062',3,'说明','说明','- `E-07` 计费规则缓存：报价接口每次查库还是放 Redis、规则改价后如何失效，未定。
- `F-08` 地址缓存过期策略：`geo_address.updated_at` 超过阈值后的重新校验与覆盖策略未定，
  当前策略为「只存首次结果，永不刷新」。
- 搁置原因：两项都不影响主链路，且需要真实流量才能判断阈值与收益。
- 重启条件：报价接口出现明显慢查询，或地址数据出现大面积漂移。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('T-063',1,'目标','目标','推进「G-03 路由撤并链校验」相关事项。

搁置原因：当前没有任何撤并数据，无法验证。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('T-063',2,'验收','验收','引入网点撤并、合并业务时。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('T-063',3,'说明','说明','- `F-10` 撤并链校验：`RoutingValidator` 已实现可达性、断链与成环校验；
  多级撤并链校验未实现。
- 搁置原因：当前没有任何撤并数据，无法验证。
- 重启条件：引入网点撤并、合并业务时。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('T-064',1,'目标','目标','推进「G-04 驿站运营」相关事项。

搁置原因：项目所有者明确不做驿站业务。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('T-064',2,'验收','验收','需要驿站/自提点业务时。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('T-064',3,'说明','说明','- 原 `F-11`：暂存、货架/库位、取件码、超期退回、保管费结算、多驿站调拨，
  以及驿站管理员操作端接口；原计划新增 3~4 张表并给 `waybill.status` 增加「待取件」状态。
- 搁置原因：项目所有者明确不做驿站业务。
- 影响面：`logistics_site.site_type=3`、动作码 12「驿站签收」与相关注释保留不用，
  不做迁移；派送仅支持上门。
- 重启条件：需要驿站/自提点业务时。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('T-065',1,'目标','目标','推进「G-05 运单生命周期剩余项」相关事项。

搁置原因：项目所有者明确暂停该项；核心运单链路、四维状态、取消/异常/退回已完成。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('T-065',2,'验收','验收','需要多网点自动调度或对外暴露工作台时。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('T-065',3,'说明','说明','- 原 `F-18` 剩余：网点工作台鉴权、系统自动派单。
- 搁置原因：项目所有者明确暂停该项；核心运单链路、四维状态、取消/异常/退回已完成。
- 影响面：工作台与内部接口继续不鉴权；派单仍由人工在工作台选司机与车辆。
- 重启条件：需要多网点自动调度或对外暴露工作台时。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('T-066',1,'目标','目标','推进「G-06 安全加固与鉴权」相关事项。

搁置原因：项目所有者决定本阶段不做鉴权与账号安全改造，内部接口按局域网演示处理。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('T-066',2,'验收','验收','需要对外部署、多租户或真实资金接入时。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('T-066',3,'说明','说明','- 快递业务：`S-04` payment 服务无鉴权。
- auth：`S-01` 登录失败限流、`S-02` 登出吊销、`E-04` HTTPS 与 secure cookie、`F-03` 登录态改密、`F-04` 账号冻结/注销、`F-05` 角色撤销、`F-01` 会话设备信息与踢下线、`F-07` 登录日志清理与查询、`F-10` 手机号变更（`F-09` 内部接口鉴权已完成）。
- 搁置原因：项目所有者决定本阶段不做鉴权与账号安全改造，内部接口按局域网演示处理。
- 影响面：所有内部接口、支付接口、工作台保持不鉴权；付费线（到付、欠费、退款、Outbox 重投）同样不引入令牌。
- 重启条件：需要对外部署、多租户或真实资金接入时。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('T-067',1,'目标','目标','完成迁移后的宿主侧收尾：在 Trae 启用 fish 的 Hooks 并信任目录；按 references/05 将权限模式切到自定义并配置 deleteToolApproval 与 fish 的 readWrite 路径；核对后手动删除旧 `.ai/doc/` 与 `.ai/knowledge/`。');
INSERT INTO section(doc_id,seq,kind,heading,body) VALUES('T-067',2,'验收','验收','Trae 侧 `py -3 agent/hook/doctor.py` 判定通过且近 10 分钟有宿主调用记录；plan 下写文件被拒、授权轮放行；DeleteFile 探针出现审批框；旧目录删除后 grep `.ai/doc`/`.ai/knowledge` 仅剩迁移映射说明。');
INSERT INTO rev(doc_id,rev,ts,op,payload) VALUES('D-001',1,'2026-12-17T18:23:53','create','{"source": "D-001.md"}');
INSERT INTO rev(doc_id,rev,ts,op,payload) VALUES('D-002',1,'2026-12-17T18:23:53','create','{"source": "D-002.md"}');
INSERT INTO rev(doc_id,rev,ts,op,payload) VALUES('D-003',1,'2026-12-17T18:23:53','create','{"source": "D-003.md"}');
INSERT INTO rev(doc_id,rev,ts,op,payload) VALUES('D-004',1,'2026-12-17T18:23:53','create','{"source": "D-004.md"}');
INSERT INTO rev(doc_id,rev,ts,op,payload) VALUES('D-005',1,'2026-12-17T18:23:53','create','{"source": "D-005.md"}');
INSERT INTO rev(doc_id,rev,ts,op,payload) VALUES('D-006',1,'2026-12-17T18:23:53','create','{"source": "D-006.md"}');
INSERT INTO rev(doc_id,rev,ts,op,payload) VALUES('D-007',1,'2026-12-17T18:23:53','create','{"source": "D-007.md"}');
INSERT INTO rev(doc_id,rev,ts,op,payload) VALUES('D-008',1,'2026-12-17T18:23:53','create','{"source": "D-008.md"}');
INSERT INTO rev(doc_id,rev,ts,op,payload) VALUES('D-009',1,'2026-12-17T18:23:53','create','{"source": "D-009.md"}');
INSERT INTO rev(doc_id,rev,ts,op,payload) VALUES('D-010',1,'2026-12-17T18:23:53','create','{"source": "D-010.md"}');
INSERT INTO rev(doc_id,rev,ts,op,payload) VALUES('D-011',1,'2026-12-17T18:23:53','create','{"source": "D-011.md"}');
INSERT INTO rev(doc_id,rev,ts,op,payload) VALUES('D-012',1,'2026-12-17T18:23:53','create','{"source": "D-012.md"}');
INSERT INTO rev(doc_id,rev,ts,op,payload) VALUES('D-013',1,'2026-12-17T18:23:53','create','{"source": "D-013.md"}');
INSERT INTO rev(doc_id,rev,ts,op,payload) VALUES('D-014',1,'2026-12-17T18:23:53','create','{"source": "D-014.md"}');
INSERT INTO rev(doc_id,rev,ts,op,payload) VALUES('D-015',1,'2026-12-17T18:23:53','create','{"source": "D-015.md"}');
INSERT INTO rev(doc_id,rev,ts,op,payload) VALUES('D-016',1,'2026-12-17T18:23:53','create','{"source": "D-016.md"}');
INSERT INTO rev(doc_id,rev,ts,op,payload) VALUES('D-017',1,'2026-12-17T18:23:53','create','{"source": "D-017.md"}');
INSERT INTO rev(doc_id,rev,ts,op,payload) VALUES('D-018',1,'2026-12-17T18:23:53','create','{"source": "D-018.md"}');
INSERT INTO rev(doc_id,rev,ts,op,payload) VALUES('D-019',1,'2026-12-17T18:23:53','create','{"source": "D-019.md"}');
INSERT INTO rev(doc_id,rev,ts,op,payload) VALUES('D-019',2,'2026-12-17T18:26:12','update','{"section": "决策", "body": "已迁移为 `agent/docs` 待办条目（T-001~T-060）：原按模块拆分的条目保留在 T-001~T-060，原编号体系 `S-/F-/E-/L-` 全局连续、不按文件重置；待办索引见 S-009。"}');
INSERT INTO rev(doc_id,rev,ts,op,payload) VALUES('D-020',1,'2026-12-17T18:23:53','create','{"source": "D-020.md"}');
INSERT INTO rev(doc_id,rev,ts,op,payload) VALUES('D-021',1,'2026-12-17T18:23:53','create','{"source": "D-021.md"}');
INSERT INTO rev(doc_id,rev,ts,op,payload) VALUES('D-022',1,'2026-12-17T18:23:53','create','{"source": "D-022.md"}');
INSERT INTO rev(doc_id,rev,ts,op,payload) VALUES('D-023',1,'2026-12-17T18:23:53','create','{"source": "D-023.md"}');
INSERT INTO rev(doc_id,rev,ts,op,payload) VALUES('D-024',1,'2026-12-17T18:23:53','create','{"source": "D-024.md"}');
INSERT INTO rev(doc_id,rev,ts,op,payload) VALUES('D-025',1,'2026-12-17T18:23:53','create','{"source": "D-025.md"}');
INSERT INTO rev(doc_id,rev,ts,op,payload) VALUES('D-026',1,'2026-12-17T18:23:53','create','{"source": "D-026.md"}');
INSERT INTO rev(doc_id,rev,ts,op,payload) VALUES('D-027',1,'2026-12-17T18:23:53','create','{"source": "D-027.md"}');
INSERT INTO rev(doc_id,rev,ts,op,payload) VALUES('D-028',1,'2026-12-17T18:23:53','create','{"source": "D-028.md"}');
INSERT INTO rev(doc_id,rev,ts,op,payload) VALUES('D-029',1,'2026-12-17T18:23:53','create','{"source": "D-029.md"}');
INSERT INTO rev(doc_id,rev,ts,op,payload) VALUES('D-030',1,'2026-12-17T18:23:53','create','{"source": "D-030.md"}');
INSERT INTO rev(doc_id,rev,ts,op,payload) VALUES('D-031',1,'2026-12-17T18:23:53','create','{"source": "D-031.md"}');
INSERT INTO rev(doc_id,rev,ts,op,payload) VALUES('D-032',1,'2026-12-17T18:23:53','create','{"source": "D-032.md"}');
INSERT INTO rev(doc_id,rev,ts,op,payload) VALUES('D-033',1,'2026-12-17T18:23:53','create','{"source": "D-033.md"}');
INSERT INTO rev(doc_id,rev,ts,op,payload) VALUES('D-034',1,'2026-12-17T18:23:53','create','{"source": "D-034.md"}');
INSERT INTO rev(doc_id,rev,ts,op,payload) VALUES('D-035',1,'2026-12-17T18:23:53','create','{"source": "D-035.md"}');
INSERT INTO rev(doc_id,rev,ts,op,payload) VALUES('D-036',1,'2026-12-17T18:23:53','create','{"source": "D-036.md"}');
INSERT INTO rev(doc_id,rev,ts,op,payload) VALUES('D-037',1,'2026-12-17T18:23:53','create','{"source": "D-037.md"}');
INSERT INTO rev(doc_id,rev,ts,op,payload) VALUES('D-038',1,'2026-12-17T18:23:53','create','{"source": "D-038.md"}');
INSERT INTO rev(doc_id,rev,ts,op,payload) VALUES('D-039',1,'2026-12-17T18:23:53','create','{"source": "D-039.md"}');
INSERT INTO rev(doc_id,rev,ts,op,payload) VALUES('D-040',1,'2026-12-17T18:23:53','create','{"source": "D-040.md"}');
INSERT INTO rev(doc_id,rev,ts,op,payload) VALUES('D-041',1,'2026-12-17T18:23:53','create','{"source": "D-041.md"}');
INSERT INTO rev(doc_id,rev,ts,op,payload) VALUES('D-042',1,'2026-12-17T18:23:53','create','{"source": "D-042.md"}');
INSERT INTO rev(doc_id,rev,ts,op,payload) VALUES('D-043',1,'2026-12-17T18:23:53','create','{"source": "D-043.md"}');
INSERT INTO rev(doc_id,rev,ts,op,payload) VALUES('D-044',1,'2026-12-17T18:23:53','create','{"source": "D-044.md"}');
INSERT INTO rev(doc_id,rev,ts,op,payload) VALUES('D-045',1,'2026-12-17T18:23:53','create','{"source": "D-045.md"}');
INSERT INTO rev(doc_id,rev,ts,op,payload) VALUES('D-046',1,'2026-12-17T18:23:53','create','{"source": "D-046.md"}');
INSERT INTO rev(doc_id,rev,ts,op,payload) VALUES('D-047',1,'2026-12-17T18:23:53','create','{"source": "D-047.md"}');
INSERT INTO rev(doc_id,rev,ts,op,payload) VALUES('D-048',1,'2026-12-17T18:23:53','create','{"source": "D-048.md"}');
INSERT INTO rev(doc_id,rev,ts,op,payload) VALUES('D-049',1,'2026-12-17T18:23:53','create','{"source": "D-049.md"}');
INSERT INTO rev(doc_id,rev,ts,op,payload) VALUES('D-050',1,'2026-12-17T18:23:53','create','{"source": "D-050.md"}');
INSERT INTO rev(doc_id,rev,ts,op,payload) VALUES('D-051',1,'2026-12-17T18:23:53','create','{"source": "D-051.md"}');
INSERT INTO rev(doc_id,rev,ts,op,payload) VALUES('D-052',1,'2026-12-17T18:23:53','create','{"source": "D-052.md"}');
INSERT INTO rev(doc_id,rev,ts,op,payload) VALUES('D-053',1,'2026-12-17T18:23:53','create','{"source": "D-053.md"}');
INSERT INTO rev(doc_id,rev,ts,op,payload) VALUES('D-054',1,'2026-12-17T18:23:53','create','{"source": "D-054.md"}');
INSERT INTO rev(doc_id,rev,ts,op,payload) VALUES('D-055',1,'2026-12-17T18:23:53','create','{"source": "D-055.md"}');
INSERT INTO rev(doc_id,rev,ts,op,payload) VALUES('D-056',1,'2026-12-17T18:23:53','create','{"source": "D-056.md"}');
INSERT INTO rev(doc_id,rev,ts,op,payload) VALUES('D-057',1,'2026-12-17T18:23:53','create','{"source": "D-057.md"}');
INSERT INTO rev(doc_id,rev,ts,op,payload) VALUES('D-058',1,'2026-12-17T18:23:53','create','{"source": "D-058.md"}');
INSERT INTO rev(doc_id,rev,ts,op,payload) VALUES('D-059',1,'2026-12-17T18:23:53','create','{"source": "D-059.md"}');
INSERT INTO rev(doc_id,rev,ts,op,payload) VALUES('D-060',1,'2026-12-17T18:23:53','create','{"source": "D-060.md"}');
INSERT INTO rev(doc_id,rev,ts,op,payload) VALUES('D-061',1,'2026-12-17T18:23:53','create','{"source": "D-061.md"}');
INSERT INTO rev(doc_id,rev,ts,op,payload) VALUES('D-062',1,'2026-12-17T18:23:53','create','{"source": "D-062.md"}');
INSERT INTO rev(doc_id,rev,ts,op,payload) VALUES('D-063',1,'2026-12-17T18:23:53','create','{"source": "D-063.md"}');
INSERT INTO rev(doc_id,rev,ts,op,payload) VALUES('D-064',1,'2026-12-17T18:23:53','create','{"source": "D-064.md"}');
INSERT INTO rev(doc_id,rev,ts,op,payload) VALUES('D-065',1,'2026-12-17T18:23:53','create','{"source": "D-065.md"}');
INSERT INTO rev(doc_id,rev,ts,op,payload) VALUES('D-066',1,'2026-12-17T18:23:53','create','{"source": "D-066.md"}');
INSERT INTO rev(doc_id,rev,ts,op,payload) VALUES('D-067',1,'2026-12-17T18:23:53','create','{"source": "D-067.md"}');
INSERT INTO rev(doc_id,rev,ts,op,payload) VALUES('D-068',1,'2026-12-17T18:23:53','create','{"source": "D-068.md"}');
INSERT INTO rev(doc_id,rev,ts,op,payload) VALUES('D-069',1,'2026-12-17T18:23:53','create','{"source": "D-069.md"}');
INSERT INTO rev(doc_id,rev,ts,op,payload) VALUES('D-070',1,'2026-12-17T18:23:53','create','{"source": "D-070.md"}');
INSERT INTO rev(doc_id,rev,ts,op,payload) VALUES('D-071',1,'2026-12-17T18:23:53','create','{"source": "D-071.md"}');
INSERT INTO rev(doc_id,rev,ts,op,payload) VALUES('D-071',2,'2026-12-17T18:26:13','update','{"section": "决策", "body": "- 题目定为「基于Spring Cloud的快递物流综合运营管理系统的设计与实现」：突出微服务主线，不把 Android 写进题目。\n- 交付 `.doc`，版式、字体（宋体小四、1.5 倍行距、无首行缩进）、页边距与 7 行 6 列表格结构照抄学院参考件。\n- 正文源文件 `.ai/草稿/开题报告草稿.md`，由 `.ai/脚本/生成开题报告.ps1` 经 Word COM 套模板生成，改字只改 md 再重跑脚本。\n- 参考文献 11 条全部可溯源（含 DOI 或刊期页），不凑数、不虚构。"}');
INSERT INTO rev(doc_id,rev,ts,op,payload) VALUES('D-071',3,'2026-12-17T18:26:14','update','{"section": "影响", "body": "仓库根 `开题报告-飞鱼速递.doc`；`.ai/草稿/开题报告草稿.md`；`.ai/脚本/生成开题报告.ps1`；不涉及代码与数据库。"}');
INSERT INTO rev(doc_id,rev,ts,op,payload) VALUES('D-072',1,'2026-12-17T18:23:53','create','{"source": "D-072.md"}');
INSERT INTO rev(doc_id,rev,ts,op,payload) VALUES('D-073',1,'2026-12-17T18:23:53','create','{"source": "D-073.md"}');
INSERT INTO rev(doc_id,rev,ts,op,payload) VALUES('D-074',1,'2026-12-17T18:23:53','create','{"source": "D-074.md"}');
INSERT INTO rev(doc_id,rev,ts,op,payload) VALUES('D-075',1,'2026-12-17T18:23:53','create','{"source": "D-075.md"}');
INSERT INTO rev(doc_id,rev,ts,op,payload) VALUES('D-076',1,'2026-12-17T18:23:53','create','{"source": "D-076.md"}');
INSERT INTO rev(doc_id,rev,ts,op,payload) VALUES('D-077',1,'2026-12-17T18:23:53','create','{"source": "D-077.md"}');
INSERT INTO rev(doc_id,rev,ts,op,payload) VALUES('D-078',1,'2026-12-17T18:23:53','create','{"source": "D-078.md"}');
INSERT INTO rev(doc_id,rev,ts,op,payload) VALUES('D-079',1,'2026-12-17T18:23:53','create','{"source": "D-079.md"}');
INSERT INTO rev(doc_id,rev,ts,op,payload) VALUES('D-080',1,'2026-12-17T18:23:53','create','{"source": "D-080.md"}');
INSERT INTO rev(doc_id,rev,ts,op,payload) VALUES('D-081',1,'2026-12-17T18:23:53','create','{"source": "D-081.md"}');
INSERT INTO rev(doc_id,rev,ts,op,payload) VALUES('D-082',1,'2026-12-17T18:23:53','create','{"source": "D-082.md"}');
INSERT INTO rev(doc_id,rev,ts,op,payload) VALUES('D-083',1,'2026-12-17T18:23:53','create','{"source": "D-083.md"}');
INSERT INTO rev(doc_id,rev,ts,op,payload) VALUES('D-084',1,'2026-12-17T18:23:53','create','{"source": "D-084.md"}');
INSERT INTO rev(doc_id,rev,ts,op,payload) VALUES('D-085',1,'2026-12-17T18:23:53','create','{"source": "D-085.md"}');
INSERT INTO rev(doc_id,rev,ts,op,payload) VALUES('D-086',1,'2026-12-17T18:23:53','create','{"source": "D-086.md"}');
INSERT INTO rev(doc_id,rev,ts,op,payload) VALUES('D-086',2,'2026-12-17T18:26:15','update','{"section": "影响", "body": "`.ai/草稿/开题报告草稿.md` §3.3；`.ai/脚本/生成开题报告.ps1` `Set-Cell`。模板 `（上一届的仅供参考）开题报告.doc` 当前不在工作区，重新生成 .doc 前需放回项目根目录。"}');
INSERT INTO rev(doc_id,rev,ts,op,payload) VALUES('D-087',1,'2026-12-17T18:23:53','create','{"source": "D-087.md"}');
INSERT INTO rev(doc_id,rev,ts,op,payload) VALUES('D-088',1,'2026-12-17T18:23:53','create','{"source": "D-088.md"}');
INSERT INTO rev(doc_id,rev,ts,op,payload) VALUES('D-089',1,'2026-12-17T18:23:53','create','{"source": "D-089.md"}');
INSERT INTO rev(doc_id,rev,ts,op,payload) VALUES('D-090',1,'2026-12-17T18:23:53','create','{"source": "D-090.md"}');
INSERT INTO rev(doc_id,rev,ts,op,payload) VALUES('D-091',1,'2026-12-17T18:23:53','create','{"source": "D-091.md"}');
INSERT INTO rev(doc_id,rev,ts,op,payload) VALUES('D-092',1,'2026-12-17T18:23:53','create','{"source": "D-092.md"}');
INSERT INTO rev(doc_id,rev,ts,op,payload) VALUES('D-093',1,'2026-12-17T18:23:53','create','{"source": "D-093.md"}');
INSERT INTO rev(doc_id,rev,ts,op,payload) VALUES('D-094',1,'2026-12-17T18:23:53','create','{"source": "D-094.md"}');
INSERT INTO rev(doc_id,rev,ts,op,payload) VALUES('D-095',1,'2026-12-17T18:23:53','create','{"source": "D-095.md"}');
INSERT INTO rev(doc_id,rev,ts,op,payload) VALUES('D-096',1,'2026-12-17T18:23:53','create','{"source": "D-096.md"}');
INSERT INTO rev(doc_id,rev,ts,op,payload) VALUES('D-097',1,'2026-12-17T18:23:53','create','{"source": "D-097.md"}');
INSERT INTO rev(doc_id,rev,ts,op,payload) VALUES('D-098',1,'2026-12-17T18:23:53','create','{"source": "D-098.md"}');
INSERT INTO rev(doc_id,rev,ts,op,payload) VALUES('D-099',1,'2026-12-17T18:23:53','create','{"source": "D-099.md"}');
INSERT INTO rev(doc_id,rev,ts,op,payload) VALUES('D-100',1,'2026-12-17T18:23:53','create','{"source": "D-100.md"}');
INSERT INTO rev(doc_id,rev,ts,op,payload) VALUES('D-101',1,'2026-12-17T18:23:53','create','{"source": "D-101.md"}');
INSERT INTO rev(doc_id,rev,ts,op,payload) VALUES('D-102',1,'2026-12-17T18:23:53','create','{"source": "D-102.md"}');
INSERT INTO rev(doc_id,rev,ts,op,payload) VALUES('D-103',1,'2026-12-17T18:23:53','create','{"source": "D-103.md"}');
INSERT INTO rev(doc_id,rev,ts,op,payload) VALUES('D-104',1,'2026-12-17T18:23:53','create','{"source": "D-104.md"}');
INSERT INTO rev(doc_id,rev,ts,op,payload) VALUES('D-105',1,'2026-12-17T18:23:53','create','{"source": "D-105.md"}');
INSERT INTO rev(doc_id,rev,ts,op,payload) VALUES('D-106',1,'2026-12-17T18:23:53','create','{"source": "D-106.md"}');
INSERT INTO rev(doc_id,rev,ts,op,payload) VALUES('D-107',1,'2026-12-17T18:23:53','create','{"source": "D-107.md"}');
INSERT INTO rev(doc_id,rev,ts,op,payload) VALUES('D-108',1,'2026-12-17T18:23:53','create','{"source": "D-108.md"}');
INSERT INTO rev(doc_id,rev,ts,op,payload) VALUES('D-109',1,'2026-12-17T18:23:53','create','{"source": "D-109.md"}');
INSERT INTO rev(doc_id,rev,ts,op,payload) VALUES('D-110',1,'2026-12-17T18:23:53','create','{"source": "D-110.md"}');
INSERT INTO rev(doc_id,rev,ts,op,payload) VALUES('D-111',1,'2026-12-17T18:23:53','create','{"source": "D-111.md"}');
INSERT INTO rev(doc_id,rev,ts,op,payload) VALUES('D-112',1,'2026-12-17T18:23:53','create','{"source": "D-112.md"}');
INSERT INTO rev(doc_id,rev,ts,op,payload) VALUES('D-113',1,'2026-12-17T18:23:53','create','{"source": "D-113.md"}');
INSERT INTO rev(doc_id,rev,ts,op,payload) VALUES('D-114',1,'2026-12-17T18:23:53','create','{"source": "D-114.md"}');
INSERT INTO rev(doc_id,rev,ts,op,payload) VALUES('D-115',1,'2026-12-17T18:23:53','create','{"source": "D-115.md"}');
INSERT INTO rev(doc_id,rev,ts,op,payload) VALUES('D-116',1,'2026-12-17T18:23:53','create','{"source": "D-116.md"}');
INSERT INTO rev(doc_id,rev,ts,op,payload) VALUES('D-117',1,'2026-12-17T18:23:53','create','{"source": "D-117.md"}');
INSERT INTO rev(doc_id,rev,ts,op,payload) VALUES('D-118',1,'2026-12-17T18:23:53','create','{"source": "D-118.md"}');
INSERT INTO rev(doc_id,rev,ts,op,payload) VALUES('D-119',1,'2026-12-17T18:23:53','create','{"source": "D-119.md"}');
INSERT INTO rev(doc_id,rev,ts,op,payload) VALUES('D-120',1,'2026-12-17T18:23:53','create','{"source": "D-120.md"}');
INSERT INTO rev(doc_id,rev,ts,op,payload) VALUES('D-121',1,'2026-12-17T18:23:53','create','{"source": "D-121.md"}');
INSERT INTO rev(doc_id,rev,ts,op,payload) VALUES('D-122',1,'2026-12-17T18:23:53','create','{"source": "D-122.md"}');
INSERT INTO rev(doc_id,rev,ts,op,payload) VALUES('D-123',1,'2026-12-17T18:23:53','create','{"source": "D-123.md"}');
INSERT INTO rev(doc_id,rev,ts,op,payload) VALUES('D-124',1,'2026-12-17T18:23:53','create','{"source": "D-124.md"}');
INSERT INTO rev(doc_id,rev,ts,op,payload) VALUES('D-125',1,'2026-12-17T18:23:53','create','{"source": "D-125.md"}');
INSERT INTO rev(doc_id,rev,ts,op,payload) VALUES('D-126',1,'2026-12-17T18:23:53','create','{"source": "D-126.md"}');
INSERT INTO rev(doc_id,rev,ts,op,payload) VALUES('D-127',1,'2026-12-17T18:23:53','create','{"source": "D-127.md"}');
INSERT INTO rev(doc_id,rev,ts,op,payload) VALUES('D-128',1,'2026-12-17T18:23:53','create','{"source": "D-128.md"}');
INSERT INTO rev(doc_id,rev,ts,op,payload) VALUES('D-129',1,'2026-12-17T18:23:53','create','{"source": "D-129.md"}');
INSERT INTO rev(doc_id,rev,ts,op,payload) VALUES('D-129',2,'2026-12-17T18:26:16','update','{"section": "决策", "body": "- 新增 `agent/knowledge/effective-java/`，收录《Effective Java》第 3 版 90 条，共 12 个章节文件 + 使用说明 + 索引。\n- 索引按「改动类型」「代码信号」「章节」「强度」四维导航，审查入口固定为 `00-索引.md`。\n- AGENTS.md 增加「编码后审查（Effective Java）」：大范围或复杂改动必须触发，其余默认触发，纯文档/配置/格式化不触发。\n- 审查由只读子 agent 执行，按索引摘录 3–8 条，不要求通读 90 条；输出分「必须修复 / 建议权衡 / 合理例外」。"}');
INSERT INTO rev(doc_id,rev,ts,op,payload) VALUES('D-129',3,'2026-12-17T18:26:17','update','{"section": "影响", "body": "`AGENTS.md` 与 S-054、`agent/knowledge/effective-java/`；项目文档根为 `agent/docs/`，知识库不参与项目文档回写。"}');
INSERT INTO rev(doc_id,rev,ts,op,payload) VALUES('D-130',1,'2026-12-17T18:23:53','create','{"source": "D-130.md"}');
INSERT INTO rev(doc_id,rev,ts,op,payload) VALUES('D-131',1,'2026-12-17T18:23:53','create','{"source": "D-131.md"}');
INSERT INTO rev(doc_id,rev,ts,op,payload) VALUES('D-132',1,'2026-12-17T18:23:53','create','{"source": "D-132.md"}');
INSERT INTO rev(doc_id,rev,ts,op,payload) VALUES('D-133',1,'2026-12-17T18:23:53','create','{"source": "D-133.md"}');
INSERT INTO rev(doc_id,rev,ts,op,payload) VALUES('D-134',1,'2026-12-17T18:23:53','create','{"source": "D-134.md"}');
INSERT INTO rev(doc_id,rev,ts,op,payload) VALUES('D-135',1,'2026-12-17T18:23:53','create','{"source": "D-135.md"}');
INSERT INTO rev(doc_id,rev,ts,op,payload) VALUES('D-136',1,'2026-12-17T18:23:53','create','{"source": "D-136.md"}');
INSERT INTO rev(doc_id,rev,ts,op,payload) VALUES('D-137',1,'2026-12-17T18:23:53','create','{"source": "D-137.md"}');
INSERT INTO rev(doc_id,rev,ts,op,payload) VALUES('D-138',1,'2026-12-17T18:23:53','create','{"source": "D-138.md"}');
INSERT INTO rev(doc_id,rev,ts,op,payload) VALUES('D-139',1,'2026-12-17T18:23:53','create','{"source": "D-139.md"}');
INSERT INTO rev(doc_id,rev,ts,op,payload) VALUES('D-140',1,'2026-12-17T18:23:53','create','{"source": "D-140.md"}');
INSERT INTO rev(doc_id,rev,ts,op,payload) VALUES('D-141',1,'2026-12-17T18:23:53','create','{"source": "D-141.md"}');
INSERT INTO rev(doc_id,rev,ts,op,payload) VALUES('D-142',1,'2026-12-17T18:23:53','create','{"source": "D-142.md"}');
INSERT INTO rev(doc_id,rev,ts,op,payload) VALUES('D-143',1,'2026-12-17T18:23:53','create','{"source": "D-143.md"}');
INSERT INTO rev(doc_id,rev,ts,op,payload) VALUES('D-144',1,'2026-12-17T18:23:53','create','{"source": "D-144.md"}');
INSERT INTO rev(doc_id,rev,ts,op,payload) VALUES('D-145',1,'2026-12-17T18:23:53','create','{"source": "D-145.md"}');
INSERT INTO rev(doc_id,rev,ts,op,payload) VALUES('D-146',1,'2026-12-17T18:23:53','create','{"source": "D-146.md"}');
INSERT INTO rev(doc_id,rev,ts,op,payload) VALUES('D-147',1,'2026-12-17T18:23:53','create','{"source": "D-147.md"}');
INSERT INTO rev(doc_id,rev,ts,op,payload) VALUES('D-148',1,'2026-12-17T18:23:53','create','{"source": "D-148.md"}');
INSERT INTO rev(doc_id,rev,ts,op,payload) VALUES('D-149',1,'2026-12-17T18:23:53','create','{"source": "D-149.md"}');
INSERT INTO rev(doc_id,rev,ts,op,payload) VALUES('D-150',1,'2026-12-17T18:23:53','create','{"source": "D-150.md"}');
INSERT INTO rev(doc_id,rev,ts,op,payload) VALUES('D-151',1,'2026-12-17T18:23:53','create','{"source": "D-151.md"}');
INSERT INTO rev(doc_id,rev,ts,op,payload) VALUES('D-152',1,'2026-12-17T18:23:53','create','{"source": "D-152.md"}');
INSERT INTO rev(doc_id,rev,ts,op,payload) VALUES('D-153',1,'2026-12-17T18:23:53','create','{"source": "D-153.md"}');
INSERT INTO rev(doc_id,rev,ts,op,payload) VALUES('D-154',1,'2026-12-17T18:23:53','create','{"source": "D-154.md"}');
INSERT INTO rev(doc_id,rev,ts,op,payload) VALUES('D-155',1,'2026-12-17T18:23:53','create','{"source": "D-155.md"}');
INSERT INTO rev(doc_id,rev,ts,op,payload) VALUES('D-155',2,'2026-12-17T18:26:17','update','{"section": "决策", "body": "- 正文按指导老师模板定为 5 章（绪论 / 相关技术 / 需求分析与设计 / 系统实现 / 系统测试），开题报告承诺的「需求分析」「系统设计」合并为第 3 章两组节，结构不违约。\n- 先落 `.ai/草稿/论文/00-共享契约.md`（术语、角色、章节配额、图表编号、占位语法、写作禁令），再按章并行产出，主控合并后统一校验编号与引文。\n- 图 3.1—3.5 手写 SVG 矢量图；图 4.1—4.12 复用 `答辩演示/截图`；表 3.1—3.3、4.1、5.1—5.5 由各章写手产出可编辑 Markdown 表格。\n- docx 生成：Word COM 的 `SaveAs2` 在本机对任意文档（含最小空文档）均无响应，非沙箱与内容问题；改用 Word 兼容 HTML 输出 `.doc`，由用户在 Word 中另存为 docx。"}');
INSERT INTO rev(doc_id,rev,ts,op,payload) VALUES('D-155',3,'2026-12-17T18:26:18','update','{"section": "影响", "body": "新增 `.ai/草稿/论文/`（共享契约、ch00—ch99 共 7 个分章文件、figs 下 5 张 SVG、论文初稿.md）、`.ai/脚本/生成论文.ps1`、`.ai/脚本/生成论文HTML.ps1`、根目录 `202341054027-屈志飞-毕业论文.doc`；未改动业务代码、接口与迁移。"}');
INSERT INTO rev(doc_id,rev,ts,op,payload) VALUES('D-156',1,'2026-12-17T18:23:53','create','{"source": "D-156.md"}');
INSERT INTO rev(doc_id,rev,ts,op,payload) VALUES('D-157',1,'2026-12-17T18:23:53','create','{"source": "D-157.md"}');
INSERT INTO rev(doc_id,rev,ts,op,payload) VALUES('D-158',1,'2026-12-17T18:23:53','create','{"source": "D-158.md"}');
INSERT INTO rev(doc_id,rev,ts,op,payload) VALUES('D-159',1,'2026-12-17T18:23:53','create','{"source": "D-159.md"}');
INSERT INTO rev(doc_id,rev,ts,op,payload) VALUES('D-160',1,'2026-12-17T18:23:53','create','{"source": "D-160.md"}');
INSERT INTO rev(doc_id,rev,ts,op,payload) VALUES('D-161',1,'2026-12-17T18:23:53','create','{"source": "D-161.md"}');
INSERT INTO rev(doc_id,rev,ts,op,payload) VALUES('D-162',1,'2026-12-17T18:23:53','create','{"source": "D-162.md"}');
INSERT INTO rev(doc_id,rev,ts,op,payload) VALUES('D-163',1,'2026-12-17T18:23:53','create','{"source": "D-163.md"}');
INSERT INTO rev(doc_id,rev,ts,op,payload) VALUES('D-164',1,'2026-12-17T18:23:53','create','{"source": "D-164.md"}');
INSERT INTO rev(doc_id,rev,ts,op,payload) VALUES('D-165',1,'2026-12-17T18:23:53','create','{"source": "D-165.md"}');
INSERT INTO rev(doc_id,rev,ts,op,payload) VALUES('D-166',1,'2026-12-17T18:27:17','create','{"title": "文档模型迁移为 agent-kit（hook + agent/docs + agent/knowledge）", "kind": "decision"}');
INSERT INTO rev(doc_id,rev,ts,op,payload) VALUES('D-166',2,'2026-12-17T18:27:18','update','{"section": "背景", "body": "旧模型为 AGENTS.md 0–9 节纯文本规则 + `.ai/doc` 单文件 Markdown（决策日志 165 条、规范 9 章、契约 4 份、手册 2 份、待办 6 份、草稿 23 份）+ `.ai/knowledge`；约束靠模型自觉执行，文档未拆条，无法逐条检索与校验。"}');
INSERT INTO rev(doc_id,rev,ts,op,payload) VALUES('D-166',3,'2026-12-17T18:27:18','update','{"section": "决策", "body": "- 安装 agent-kit 2026-12-17 版：`agent/hook/*`（PreToolUse + UserPromptSubmit）、`agent/docs/`（ai_doc.py + schema + selftest_docs）、`agent/knowledge/` 骨架、`.trae/hooks.json`、`.gitignore` 忽略规则；`AGENTS.md` 重写为 89 行短索引（项目/命令/模块/非常规约定/场景入口/代码风格/验证/边界/提交/文档/知识库/未覆盖情形）。\n- `.ai/doc` 单文件拆为 `agent/docs` 条目：D-001~D-165（决策日志 165 条；9 条重号按出现顺序改为 D-157~D-165）、S-001~S-054（旧规范 1–8 章→S-001~S-008；S-009 文档地图与迁移映射；契约 43 章→S-010~S-052；S-053 回写与长时进程收尾；S-054 编码后审查流程）、M-001~M-044（本地启动 38 节 + 演示账号 6 节）、T-001~T-060 待办（59 条未勾选 + 闭环 C-04）、T-061~T-066 搁置、R-001~R-012 草稿。\n- 附件与脚本：论文目录/svg、开题报告草稿、2 个 UI html 保留为 `.ai/草稿/` 文件资产（生成论文/开题报告脚本依赖，路径已同步）；`建库.sql` 迁至 `.ai/脚本/建库.sql`（`.idea/runConfigurations/__sql.xml` 同步）。\n- 知识库：`.ai/knowledge/{effective-java,毕业论文}` 复制到 `agent/knowledge/`，毕业论文新增 `00-索引.md`，旧路径引用改为 `agent/docs` / `agent/knowledge`。\n- 旧 `.ai/doc`、`.ai/knowledge` 暂留原处，待用户核对后手动删除；Trae Hooks 启用与权限配置由用户完成。"}');
INSERT INTO rev(doc_id,rev,ts,op,payload) VALUES('D-166',4,'2026-12-17T18:27:19','update','{"section": "影响", "body": "`AGENTS.md`、`agent/`（hook/docs/knowledge/CHANGELOG.md）、`.trae/hooks.json`、`.gitignore`、`.ai/脚本/生成论文.ps1`、`.ai/脚本/生成论文HTML.ps1`、`.ai/脚本/生成开题报告.ps1`、`.ai/脚本/建库.sql`、`.ai/草稿/`、`.idea/runConfigurations/__sql.xml`；未改业务代码、接口与数据库。"}');
INSERT INTO rev(doc_id,rev,ts,op,payload) VALUES('D-166',5,'2026-12-17T18:27:20','update','{"section": "验证", "body": "`py -3 agent/hook/selftest.py` 61/61；`py -3 agent/docs/selftest_docs.py` 10/10；`py -3 agent/docs/ai_doc.py check --verify` 341 篇 0 项不通过；`check_knowledge.py --target .` 全部通过（effective-java 1 条告警）；`verify.py --target .` 18/18 通过。"}');
INSERT INTO rev(doc_id,rev,ts,op,payload) VALUES('D-166',6,'2026-12-17T18:27:33','update','{"section": "验证", "body": "`py -3 agent/hook/selftest.py` 61/61；`py -3 agent/docs/selftest_docs.py` 10/10；`py -3 agent/docs/ai_doc.py check --verify` 343 篇 0 项不通过；`check_knowledge.py --target .` 全部通过（effective-java 1 条告警）；`verify.py --target .` 18/18 通过。"}');
INSERT INTO rev(doc_id,rev,ts,op,payload) VALUES('D-167',1,'2026-12-17T19:05:24','create','{"title": "论文初稿统一题名与教师、补齐运营端截图并改为 OOXML 直出 docx", "kind": "decision"}');
INSERT INTO rev(doc_id,rev,ts,op,payload) VALUES('D-167',2,'2026-12-17T19:05:35','update','{"section": "背景", "body": "2026-12-17 用户要求统一论文题名与指导教师、补齐运营端截图，并提供真 docx 而非 Word 兼容 HTML 的 .doc；此前 Word COM 保存挂起导致只交了 .doc。"}');
INSERT INTO rev(doc_id,rev,ts,op,payload) VALUES('D-167',3,'2026-12-17T19:05:36','update','{"section": "决策", "body": "题名统一为「基于 Spring Cloud 的快递物流综合运营管理系统的设计与实现」；指导教师统一为朱圳鑫（开题报告草稿、共享契约、论文、致谢、开题报告 docx 同步）。启动 8081/8082 用管理员登录工作台，补拍线路与路由、运费规则、运输保障三页并重拍网点作业页，图 4.10—4.15 编入第 4 章。用 Node 直接写 OOXML 打包生成 docx（9 节、20 图、9 表、TOC 域、分节页眉、前置罗马与正文阿拉伯页码），不依赖 Word 保存；同一 PNG 渲染路径把 5 张 SVG 转成内嵌图片。"}');
INSERT INTO rev(doc_id,rev,ts,op,payload) VALUES('D-167',4,'2026-12-17T19:05:37','update','{"section": "原因", "body": "Word COM 在本机任何 SaveAs2 都挂起，但文档打开读取正常；直接拼 OOXML zip 可绕开保存故障并精确控制版式。题名、教师必须与选题表/中期表一致，运营端缺少配置页截图会使第 4.3 节无图可证。"}');
INSERT INTO rev(doc_id,rev,ts,op,payload) VALUES('D-167',5,'2026-12-17T19:05:38','update','{"section": "影响", "body": "新增 .ai/脚本/build-docx.mjs、.ai/脚本/build-kaiti-docx.mjs；论文产出.doc 被 202341054027-屈志飞-毕业论文.docx 取代（旧 doc 归档待用户确认删除）；答辩演示-飞鱼速递.pptx 与桌面 软件2391-202341054027-屈志飞.pptx 封面题名同步；新增桌面 1-开题报告-202341054027-屈志飞.docx；截图目录新增 pc_lines、pc_pricing、pc_insurance 并重拍 pc_operation。"}');
INSERT INTO rev(doc_id,rev,ts,op,payload) VALUES('D-167',6,'2026-12-17T19:05:39','update','{"section": "验证", "body": "docx Zip 条目 44 个、XML 解析错误 0；Word 只读打开成功：段落 721、表 9、InlineShapes 20、节 9；论文全文汉字 17980；图 4.1—4.15 与表 3.1—3.3、4.1、5.1—5.5 无跳缺；标题/教师旧写法全文命中 0（引用文献 [3] 除外）；截完服务停止，8081/8082 端口释放。"}');
INSERT INTO rev(doc_id,rev,ts,op,payload) VALUES('M-001',1,'2026-12-17T18:23:53','create','{"source": "M-001.md"}');
INSERT INTO rev(doc_id,rev,ts,op,payload) VALUES('M-002',1,'2026-12-17T18:23:53','create','{"source": "M-002.md"}');
INSERT INTO rev(doc_id,rev,ts,op,payload) VALUES('M-003',1,'2026-12-17T18:23:53','create','{"source": "M-003.md"}');
INSERT INTO rev(doc_id,rev,ts,op,payload) VALUES('M-004',1,'2026-12-17T18:23:53','create','{"source": "M-004.md"}');
INSERT INTO rev(doc_id,rev,ts,op,payload) VALUES('M-005',1,'2026-12-17T18:23:53','create','{"source": "M-005.md"}');
INSERT INTO rev(doc_id,rev,ts,op,payload) VALUES('M-006',1,'2026-12-17T18:23:53','create','{"source": "M-006.md"}');
INSERT INTO rev(doc_id,rev,ts,op,payload) VALUES('M-007',1,'2026-12-17T18:23:53','create','{"source": "M-007.md"}');
INSERT INTO rev(doc_id,rev,ts,op,payload) VALUES('M-008',1,'2026-12-17T18:23:53','create','{"source": "M-008.md"}');
INSERT INTO rev(doc_id,rev,ts,op,payload) VALUES('M-009',1,'2026-12-17T18:23:53','create','{"source": "M-009.md"}');
INSERT INTO rev(doc_id,rev,ts,op,payload) VALUES('M-010',1,'2026-12-17T18:23:53','create','{"source": "M-010.md"}');
INSERT INTO rev(doc_id,rev,ts,op,payload) VALUES('M-011',1,'2026-12-17T18:23:53','create','{"source": "M-011.md"}');
INSERT INTO rev(doc_id,rev,ts,op,payload) VALUES('M-012',1,'2026-12-17T18:23:53','create','{"source": "M-012.md"}');
INSERT INTO rev(doc_id,rev,ts,op,payload) VALUES('M-013',1,'2026-12-17T18:23:53','create','{"source": "M-013.md"}');
INSERT INTO rev(doc_id,rev,ts,op,payload) VALUES('M-014',1,'2026-12-17T18:23:53','create','{"source": "M-014.md"}');
INSERT INTO rev(doc_id,rev,ts,op,payload) VALUES('M-015',1,'2026-12-17T18:23:53','create','{"source": "M-015.md"}');
INSERT INTO rev(doc_id,rev,ts,op,payload) VALUES('M-016',1,'2026-12-17T18:23:53','create','{"source": "M-016.md"}');
INSERT INTO rev(doc_id,rev,ts,op,payload) VALUES('M-017',1,'2026-12-17T18:23:53','create','{"source": "M-017.md"}');
INSERT INTO rev(doc_id,rev,ts,op,payload) VALUES('M-018',1,'2026-12-17T18:23:53','create','{"source": "M-018.md"}');
INSERT INTO rev(doc_id,rev,ts,op,payload) VALUES('M-019',1,'2026-12-17T18:23:53','create','{"source": "M-019.md"}');
INSERT INTO rev(doc_id,rev,ts,op,payload) VALUES('M-020',1,'2026-12-17T18:23:53','create','{"source": "M-020.md"}');
INSERT INTO rev(doc_id,rev,ts,op,payload) VALUES('M-021',1,'2026-12-17T18:23:53','create','{"source": "M-021.md"}');
INSERT INTO rev(doc_id,rev,ts,op,payload) VALUES('M-022',1,'2026-12-17T18:23:53','create','{"source": "M-022.md"}');
INSERT INTO rev(doc_id,rev,ts,op,payload) VALUES('M-023',1,'2026-12-17T18:23:53','create','{"source": "M-023.md"}');
INSERT INTO rev(doc_id,rev,ts,op,payload) VALUES('M-024',1,'2026-12-17T18:23:53','create','{"source": "M-024.md"}');
INSERT INTO rev(doc_id,rev,ts,op,payload) VALUES('M-025',1,'2026-12-17T18:23:53','create','{"source": "M-025.md"}');
INSERT INTO rev(doc_id,rev,ts,op,payload) VALUES('M-026',1,'2026-12-17T18:23:53','create','{"source": "M-026.md"}');
INSERT INTO rev(doc_id,rev,ts,op,payload) VALUES('M-027',1,'2026-12-17T18:23:53','create','{"source": "M-027.md"}');
INSERT INTO rev(doc_id,rev,ts,op,payload) VALUES('M-028',1,'2026-12-17T18:23:53','create','{"source": "M-028.md"}');
INSERT INTO rev(doc_id,rev,ts,op,payload) VALUES('M-029',1,'2026-12-17T18:23:53','create','{"source": "M-029.md"}');
INSERT INTO rev(doc_id,rev,ts,op,payload) VALUES('M-030',1,'2026-12-17T18:23:53','create','{"source": "M-030.md"}');
INSERT INTO rev(doc_id,rev,ts,op,payload) VALUES('M-031',1,'2026-12-17T18:23:53','create','{"source": "M-031.md"}');
INSERT INTO rev(doc_id,rev,ts,op,payload) VALUES('M-032',1,'2026-12-17T18:23:53','create','{"source": "M-032.md"}');
INSERT INTO rev(doc_id,rev,ts,op,payload) VALUES('M-033',1,'2026-12-17T18:23:53','create','{"source": "M-033.md"}');
INSERT INTO rev(doc_id,rev,ts,op,payload) VALUES('M-034',1,'2026-12-17T18:23:53','create','{"source": "M-034.md"}');
INSERT INTO rev(doc_id,rev,ts,op,payload) VALUES('M-035',1,'2026-12-17T18:23:53','create','{"source": "M-035.md"}');
INSERT INTO rev(doc_id,rev,ts,op,payload) VALUES('M-036',1,'2026-12-17T18:23:53','create','{"source": "M-036.md"}');
INSERT INTO rev(doc_id,rev,ts,op,payload) VALUES('M-037',1,'2026-12-17T18:23:53','create','{"source": "M-037.md"}');
INSERT INTO rev(doc_id,rev,ts,op,payload) VALUES('M-038',1,'2026-12-17T18:23:53','create','{"source": "M-038.md"}');
INSERT INTO rev(doc_id,rev,ts,op,payload) VALUES('M-039',1,'2026-12-17T18:23:53','create','{"source": "M-039.md"}');
INSERT INTO rev(doc_id,rev,ts,op,payload) VALUES('M-040',1,'2026-12-17T18:23:53','create','{"source": "M-040.md"}');
INSERT INTO rev(doc_id,rev,ts,op,payload) VALUES('M-041',1,'2026-12-17T18:23:53','create','{"source": "M-041.md"}');
INSERT INTO rev(doc_id,rev,ts,op,payload) VALUES('M-042',1,'2026-12-17T18:23:53','create','{"source": "M-042.md"}');
INSERT INTO rev(doc_id,rev,ts,op,payload) VALUES('M-043',1,'2026-12-17T18:23:53','create','{"source": "M-043.md"}');
INSERT INTO rev(doc_id,rev,ts,op,payload) VALUES('M-044',1,'2026-12-17T18:23:53','create','{"source": "M-044.md"}');
INSERT INTO rev(doc_id,rev,ts,op,payload) VALUES('R-001',1,'2026-12-17T18:23:53','create','{"source": "R-001.md"}');
INSERT INTO rev(doc_id,rev,ts,op,payload) VALUES('R-002',1,'2026-12-17T18:23:53','create','{"source": "R-002.md"}');
INSERT INTO rev(doc_id,rev,ts,op,payload) VALUES('R-003',1,'2026-12-17T18:23:53','create','{"source": "R-003.md"}');
INSERT INTO rev(doc_id,rev,ts,op,payload) VALUES('R-004',1,'2026-12-17T18:23:53','create','{"source": "R-004.md"}');
INSERT INTO rev(doc_id,rev,ts,op,payload) VALUES('R-005',1,'2026-12-17T18:23:53','create','{"source": "R-005.md"}');
INSERT INTO rev(doc_id,rev,ts,op,payload) VALUES('R-006',1,'2026-12-17T18:23:53','create','{"source": "R-006.md"}');
INSERT INTO rev(doc_id,rev,ts,op,payload) VALUES('R-007',1,'2026-12-17T18:23:53','create','{"source": "R-007.md"}');
INSERT INTO rev(doc_id,rev,ts,op,payload) VALUES('R-008',1,'2026-12-17T18:23:53','create','{"source": "R-008.md"}');
INSERT INTO rev(doc_id,rev,ts,op,payload) VALUES('R-009',1,'2026-12-17T18:23:53','create','{"source": "R-009.md"}');
INSERT INTO rev(doc_id,rev,ts,op,payload) VALUES('R-010',1,'2026-12-17T18:23:53','create','{"source": "R-010.md"}');
INSERT INTO rev(doc_id,rev,ts,op,payload) VALUES('R-011',1,'2026-12-17T18:23:53','create','{"source": "R-011.md"}');
INSERT INTO rev(doc_id,rev,ts,op,payload) VALUES('R-012',1,'2026-12-17T18:23:53','create','{"source": "R-012.md"}');
INSERT INTO rev(doc_id,rev,ts,op,payload) VALUES('S-001',1,'2026-12-17T18:23:53','create','{"source": "S-001.md"}');
INSERT INTO rev(doc_id,rev,ts,op,payload) VALUES('S-002',1,'2026-12-17T18:23:53','create','{"source": "S-002.md"}');
INSERT INTO rev(doc_id,rev,ts,op,payload) VALUES('S-003',1,'2026-12-17T18:23:53','create','{"source": "S-003.md"}');
INSERT INTO rev(doc_id,rev,ts,op,payload) VALUES('S-004',1,'2026-12-17T18:23:53','create','{"source": "S-004.md"}');
INSERT INTO rev(doc_id,rev,ts,op,payload) VALUES('S-005',1,'2026-12-17T18:23:53','create','{"source": "S-005.md"}');
INSERT INTO rev(doc_id,rev,ts,op,payload) VALUES('S-006',1,'2026-12-17T18:23:53','create','{"source": "S-006.md"}');
INSERT INTO rev(doc_id,rev,ts,op,payload) VALUES('S-007',1,'2026-12-17T18:23:53','create','{"source": "S-007.md"}');
INSERT INTO rev(doc_id,rev,ts,op,payload) VALUES('S-008',1,'2026-12-17T18:23:53','create','{"source": "S-008.md"}');
INSERT INTO rev(doc_id,rev,ts,op,payload) VALUES('S-009',1,'2026-12-17T18:23:53','create','{"source": "S-009.md"}');
INSERT INTO rev(doc_id,rev,ts,op,payload) VALUES('S-010',1,'2026-12-17T18:23:53','create','{"source": "S-010.md"}');
INSERT INTO rev(doc_id,rev,ts,op,payload) VALUES('S-011',1,'2026-12-17T18:23:53','create','{"source": "S-011.md"}');
INSERT INTO rev(doc_id,rev,ts,op,payload) VALUES('S-012',1,'2026-12-17T18:23:53','create','{"source": "S-012.md"}');
INSERT INTO rev(doc_id,rev,ts,op,payload) VALUES('S-013',1,'2026-12-17T18:23:53','create','{"source": "S-013.md"}');
INSERT INTO rev(doc_id,rev,ts,op,payload) VALUES('S-014',1,'2026-12-17T18:23:53','create','{"source": "S-014.md"}');
INSERT INTO rev(doc_id,rev,ts,op,payload) VALUES('S-015',1,'2026-12-17T18:23:53','create','{"source": "S-015.md"}');
INSERT INTO rev(doc_id,rev,ts,op,payload) VALUES('S-016',1,'2026-12-17T18:23:53','create','{"source": "S-016.md"}');
INSERT INTO rev(doc_id,rev,ts,op,payload) VALUES('S-017',1,'2026-12-17T18:23:53','create','{"source": "S-017.md"}');
INSERT INTO rev(doc_id,rev,ts,op,payload) VALUES('S-018',1,'2026-12-17T18:23:53','create','{"source": "S-018.md"}');
INSERT INTO rev(doc_id,rev,ts,op,payload) VALUES('S-019',1,'2026-12-17T18:23:53','create','{"source": "S-019.md"}');
INSERT INTO rev(doc_id,rev,ts,op,payload) VALUES('S-020',1,'2026-12-17T18:23:53','create','{"source": "S-020.md"}');
INSERT INTO rev(doc_id,rev,ts,op,payload) VALUES('S-021',1,'2026-12-17T18:23:53','create','{"source": "S-021.md"}');
INSERT INTO rev(doc_id,rev,ts,op,payload) VALUES('S-022',1,'2026-12-17T18:23:53','create','{"source": "S-022.md"}');
INSERT INTO rev(doc_id,rev,ts,op,payload) VALUES('S-023',1,'2026-12-17T18:23:53','create','{"source": "S-023.md"}');
INSERT INTO rev(doc_id,rev,ts,op,payload) VALUES('S-024',1,'2026-12-17T18:23:53','create','{"source": "S-024.md"}');
INSERT INTO rev(doc_id,rev,ts,op,payload) VALUES('S-025',1,'2026-12-17T18:23:53','create','{"source": "S-025.md"}');
INSERT INTO rev(doc_id,rev,ts,op,payload) VALUES('S-026',1,'2026-12-17T18:23:53','create','{"source": "S-026.md"}');
INSERT INTO rev(doc_id,rev,ts,op,payload) VALUES('S-027',1,'2026-12-17T18:23:53','create','{"source": "S-027.md"}');
INSERT INTO rev(doc_id,rev,ts,op,payload) VALUES('S-028',1,'2026-12-17T18:23:53','create','{"source": "S-028.md"}');
INSERT INTO rev(doc_id,rev,ts,op,payload) VALUES('S-029',1,'2026-12-17T18:23:53','create','{"source": "S-029.md"}');
INSERT INTO rev(doc_id,rev,ts,op,payload) VALUES('S-030',1,'2026-12-17T18:23:53','create','{"source": "S-030.md"}');
INSERT INTO rev(doc_id,rev,ts,op,payload) VALUES('S-031',1,'2026-12-17T18:23:53','create','{"source": "S-031.md"}');
INSERT INTO rev(doc_id,rev,ts,op,payload) VALUES('S-032',1,'2026-12-17T18:23:53','create','{"source": "S-032.md"}');
INSERT INTO rev(doc_id,rev,ts,op,payload) VALUES('S-033',1,'2026-12-17T18:23:53','create','{"source": "S-033.md"}');
INSERT INTO rev(doc_id,rev,ts,op,payload) VALUES('S-034',1,'2026-12-17T18:23:53','create','{"source": "S-034.md"}');
INSERT INTO rev(doc_id,rev,ts,op,payload) VALUES('S-035',1,'2026-12-17T18:23:53','create','{"source": "S-035.md"}');
INSERT INTO rev(doc_id,rev,ts,op,payload) VALUES('S-036',1,'2026-12-17T18:23:53','create','{"source": "S-036.md"}');
INSERT INTO rev(doc_id,rev,ts,op,payload) VALUES('S-037',1,'2026-12-17T18:23:53','create','{"source": "S-037.md"}');
INSERT INTO rev(doc_id,rev,ts,op,payload) VALUES('S-038',1,'2026-12-17T18:23:53','create','{"source": "S-038.md"}');
INSERT INTO rev(doc_id,rev,ts,op,payload) VALUES('S-039',1,'2026-12-17T18:23:53','create','{"source": "S-039.md"}');
INSERT INTO rev(doc_id,rev,ts,op,payload) VALUES('S-040',1,'2026-12-17T18:23:53','create','{"source": "S-040.md"}');
INSERT INTO rev(doc_id,rev,ts,op,payload) VALUES('S-041',1,'2026-12-17T18:23:53','create','{"source": "S-041.md"}');
INSERT INTO rev(doc_id,rev,ts,op,payload) VALUES('S-042',1,'2026-12-17T18:23:53','create','{"source": "S-042.md"}');
INSERT INTO rev(doc_id,rev,ts,op,payload) VALUES('S-043',1,'2026-12-17T18:23:53','create','{"source": "S-043.md"}');
INSERT INTO rev(doc_id,rev,ts,op,payload) VALUES('S-044',1,'2026-12-17T18:23:53','create','{"source": "S-044.md"}');
INSERT INTO rev(doc_id,rev,ts,op,payload) VALUES('S-045',1,'2026-12-17T18:23:53','create','{"source": "S-045.md"}');
INSERT INTO rev(doc_id,rev,ts,op,payload) VALUES('S-046',1,'2026-12-17T18:23:53','create','{"source": "S-046.md"}');
INSERT INTO rev(doc_id,rev,ts,op,payload) VALUES('S-047',1,'2026-12-17T18:23:53','create','{"source": "S-047.md"}');
INSERT INTO rev(doc_id,rev,ts,op,payload) VALUES('S-048',1,'2026-12-17T18:23:53','create','{"source": "S-048.md"}');
INSERT INTO rev(doc_id,rev,ts,op,payload) VALUES('S-049',1,'2026-12-17T18:23:53','create','{"source": "S-049.md"}');
INSERT INTO rev(doc_id,rev,ts,op,payload) VALUES('S-050',1,'2026-12-17T18:23:53','create','{"source": "S-050.md"}');
INSERT INTO rev(doc_id,rev,ts,op,payload) VALUES('S-051',1,'2026-12-17T18:23:53','create','{"source": "S-051.md"}');
INSERT INTO rev(doc_id,rev,ts,op,payload) VALUES('S-052',1,'2026-12-17T18:23:53','create','{"source": "S-052.md"}');
INSERT INTO rev(doc_id,rev,ts,op,payload) VALUES('S-053',1,'2026-12-17T18:23:53','create','{"source": "S-053.md"}');
INSERT INTO rev(doc_id,rev,ts,op,payload) VALUES('S-054',1,'2026-12-17T18:23:53','create','{"source": "S-054.md"}');
INSERT INTO rev(doc_id,rev,ts,op,payload) VALUES('T-001',1,'2026-12-17T18:23:53','create','{"source": "T-001.md"}');
INSERT INTO rev(doc_id,rev,ts,op,payload) VALUES('T-002',1,'2026-12-17T18:23:53','create','{"source": "T-002.md"}');
INSERT INTO rev(doc_id,rev,ts,op,payload) VALUES('T-003',1,'2026-12-17T18:23:53','create','{"source": "T-003.md"}');
INSERT INTO rev(doc_id,rev,ts,op,payload) VALUES('T-004',1,'2026-12-17T18:23:53','create','{"source": "T-004.md"}');
INSERT INTO rev(doc_id,rev,ts,op,payload) VALUES('T-005',1,'2026-12-17T18:23:53','create','{"source": "T-005.md"}');
INSERT INTO rev(doc_id,rev,ts,op,payload) VALUES('T-006',1,'2026-12-17T18:23:53','create','{"source": "T-006.md"}');
INSERT INTO rev(doc_id,rev,ts,op,payload) VALUES('T-007',1,'2026-12-17T18:23:53','create','{"source": "T-007.md"}');
INSERT INTO rev(doc_id,rev,ts,op,payload) VALUES('T-008',1,'2026-12-17T18:23:53','create','{"source": "T-008.md"}');
INSERT INTO rev(doc_id,rev,ts,op,payload) VALUES('T-009',1,'2026-12-17T18:23:53','create','{"source": "T-009.md"}');
INSERT INTO rev(doc_id,rev,ts,op,payload) VALUES('T-010',1,'2026-12-17T18:23:53','create','{"source": "T-010.md"}');
INSERT INTO rev(doc_id,rev,ts,op,payload) VALUES('T-011',1,'2026-12-17T18:23:53','create','{"source": "T-011.md"}');
INSERT INTO rev(doc_id,rev,ts,op,payload) VALUES('T-012',1,'2026-12-17T18:23:53','create','{"source": "T-012.md"}');
INSERT INTO rev(doc_id,rev,ts,op,payload) VALUES('T-013',1,'2026-12-17T18:23:53','create','{"source": "T-013.md"}');
INSERT INTO rev(doc_id,rev,ts,op,payload) VALUES('T-014',1,'2026-12-17T18:23:53','create','{"source": "T-014.md"}');
INSERT INTO rev(doc_id,rev,ts,op,payload) VALUES('T-015',1,'2026-12-17T18:23:53','create','{"source": "T-015.md"}');
INSERT INTO rev(doc_id,rev,ts,op,payload) VALUES('T-016',1,'2026-12-17T18:23:53','create','{"source": "T-016.md"}');
INSERT INTO rev(doc_id,rev,ts,op,payload) VALUES('T-017',1,'2026-12-17T18:23:53','create','{"source": "T-017.md"}');
INSERT INTO rev(doc_id,rev,ts,op,payload) VALUES('T-018',1,'2026-12-17T18:23:53','create','{"source": "T-018.md"}');
INSERT INTO rev(doc_id,rev,ts,op,payload) VALUES('T-019',1,'2026-12-17T18:23:53','create','{"source": "T-019.md"}');
INSERT INTO rev(doc_id,rev,ts,op,payload) VALUES('T-020',1,'2026-12-17T18:23:53','create','{"source": "T-020.md"}');
INSERT INTO rev(doc_id,rev,ts,op,payload) VALUES('T-021',1,'2026-12-17T18:23:53','create','{"source": "T-021.md"}');
INSERT INTO rev(doc_id,rev,ts,op,payload) VALUES('T-022',1,'2026-12-17T18:23:53','create','{"source": "T-022.md"}');
INSERT INTO rev(doc_id,rev,ts,op,payload) VALUES('T-023',1,'2026-12-17T18:23:53','create','{"source": "T-023.md"}');
INSERT INTO rev(doc_id,rev,ts,op,payload) VALUES('T-024',1,'2026-12-17T18:23:53','create','{"source": "T-024.md"}');
INSERT INTO rev(doc_id,rev,ts,op,payload) VALUES('T-025',1,'2026-12-17T18:23:53','create','{"source": "T-025.md"}');
INSERT INTO rev(doc_id,rev,ts,op,payload) VALUES('T-026',1,'2026-12-17T18:23:53','create','{"source": "T-026.md"}');
INSERT INTO rev(doc_id,rev,ts,op,payload) VALUES('T-027',1,'2026-12-17T18:23:53','create','{"source": "T-027.md"}');
INSERT INTO rev(doc_id,rev,ts,op,payload) VALUES('T-028',1,'2026-12-17T18:23:53','create','{"source": "T-028.md"}');
INSERT INTO rev(doc_id,rev,ts,op,payload) VALUES('T-029',1,'2026-12-17T18:23:53','create','{"source": "T-029.md"}');
INSERT INTO rev(doc_id,rev,ts,op,payload) VALUES('T-030',1,'2026-12-17T18:23:53','create','{"source": "T-030.md"}');
INSERT INTO rev(doc_id,rev,ts,op,payload) VALUES('T-031',1,'2026-12-17T18:23:53','create','{"source": "T-031.md"}');
INSERT INTO rev(doc_id,rev,ts,op,payload) VALUES('T-032',1,'2026-12-17T18:23:53','create','{"source": "T-032.md"}');
INSERT INTO rev(doc_id,rev,ts,op,payload) VALUES('T-033',1,'2026-12-17T18:23:53','create','{"source": "T-033.md"}');
INSERT INTO rev(doc_id,rev,ts,op,payload) VALUES('T-034',1,'2026-12-17T18:23:53','create','{"source": "T-034.md"}');
INSERT INTO rev(doc_id,rev,ts,op,payload) VALUES('T-035',1,'2026-12-17T18:23:53','create','{"source": "T-035.md"}');
INSERT INTO rev(doc_id,rev,ts,op,payload) VALUES('T-036',1,'2026-12-17T18:23:53','create','{"source": "T-036.md"}');
INSERT INTO rev(doc_id,rev,ts,op,payload) VALUES('T-037',1,'2026-12-17T18:23:53','create','{"source": "T-037.md"}');
INSERT INTO rev(doc_id,rev,ts,op,payload) VALUES('T-038',1,'2026-12-17T18:23:53','create','{"source": "T-038.md"}');
INSERT INTO rev(doc_id,rev,ts,op,payload) VALUES('T-039',1,'2026-12-17T18:23:53','create','{"source": "T-039.md"}');
INSERT INTO rev(doc_id,rev,ts,op,payload) VALUES('T-040',1,'2026-12-17T18:23:53','create','{"source": "T-040.md"}');
INSERT INTO rev(doc_id,rev,ts,op,payload) VALUES('T-041',1,'2026-12-17T18:23:53','create','{"source": "T-041.md"}');
INSERT INTO rev(doc_id,rev,ts,op,payload) VALUES('T-042',1,'2026-12-17T18:23:53','create','{"source": "T-042.md"}');
INSERT INTO rev(doc_id,rev,ts,op,payload) VALUES('T-043',1,'2026-12-17T18:23:53','create','{"source": "T-043.md"}');
INSERT INTO rev(doc_id,rev,ts,op,payload) VALUES('T-044',1,'2026-12-17T18:23:53','create','{"source": "T-044.md"}');
INSERT INTO rev(doc_id,rev,ts,op,payload) VALUES('T-045',1,'2026-12-17T18:23:53','create','{"source": "T-045.md"}');
INSERT INTO rev(doc_id,rev,ts,op,payload) VALUES('T-046',1,'2026-12-17T18:23:53','create','{"source": "T-046.md"}');
INSERT INTO rev(doc_id,rev,ts,op,payload) VALUES('T-046',2,'2026-12-17T18:26:19','update','{"section": "说明", "body": "所属小节：阻塞项\n\n**核实指导教师姓名**：开题报告写「朱宁」，中期检查表预填「朱圳鑫」，选题表为「朱圳鑫 / 郭剑平」。封面、页眉、评语表都要用，排版前必须定。\n\n### 模块说明（原文件保留）\n\n> 产出位置：`C:\\Users\\Lenovo\\Desktop\\毕设目录\\论文产出\\`（成稿 .doc、全文 md、分章源稿、figs、截图）。\n> 项目内只保留源稿与记录：`.ai/草稿/论文/`、`agent/docs` 草稿条目 R-005 论文自检报告、本待办。"}');
INSERT INTO rev(doc_id,rev,ts,op,payload) VALUES('T-046',3,'2026-12-17T19:05:48','status','{"status": "已删除"}');
INSERT INTO rev(doc_id,rev,ts,op,payload) VALUES('T-047',1,'2026-12-17T18:23:53','create','{"source": "T-047.md"}');
INSERT INTO rev(doc_id,rev,ts,op,payload) VALUES('T-047',2,'2026-12-17T19:05:49','status','{"status": "已删除"}');
INSERT INTO rev(doc_id,rev,ts,op,payload) VALUES('T-048',1,'2026-12-17T18:23:53','create','{"source": "T-048.md"}');
INSERT INTO rev(doc_id,rev,ts,op,payload) VALUES('T-048',2,'2026-12-17T19:05:50','status','{"status": "已删除"}');
INSERT INTO rev(doc_id,rev,ts,op,payload) VALUES('T-049',1,'2026-12-17T18:23:53','create','{"source": "T-049.md"}');
INSERT INTO rev(doc_id,rev,ts,op,payload) VALUES('T-050',1,'2026-12-17T18:23:53','create','{"source": "T-050.md"}');
INSERT INTO rev(doc_id,rev,ts,op,payload) VALUES('T-051',1,'2026-12-17T18:23:53','create','{"source": "T-051.md"}');
INSERT INTO rev(doc_id,rev,ts,op,payload) VALUES('T-052',1,'2026-12-17T18:23:53','create','{"source": "T-052.md"}');
INSERT INTO rev(doc_id,rev,ts,op,payload) VALUES('T-053',1,'2026-12-17T18:23:53','create','{"source": "T-053.md"}');
INSERT INTO rev(doc_id,rev,ts,op,payload) VALUES('T-054',1,'2026-12-17T18:23:53','create','{"source": "T-054.md"}');
INSERT INTO rev(doc_id,rev,ts,op,payload) VALUES('T-055',1,'2026-12-17T18:23:53','create','{"source": "T-055.md"}');
INSERT INTO rev(doc_id,rev,ts,op,payload) VALUES('T-056',1,'2026-12-17T18:23:53','create','{"source": "T-056.md"}');
INSERT INTO rev(doc_id,rev,ts,op,payload) VALUES('T-057',1,'2026-12-17T18:23:53','create','{"source": "T-057.md"}');
INSERT INTO rev(doc_id,rev,ts,op,payload) VALUES('T-058',1,'2026-12-17T18:23:53','create','{"source": "T-058.md"}');
INSERT INTO rev(doc_id,rev,ts,op,payload) VALUES('T-059',1,'2026-12-17T18:23:53','create','{"source": "T-059.md"}');
INSERT INTO rev(doc_id,rev,ts,op,payload) VALUES('T-060',1,'2026-12-17T18:23:53','create','{"source": "T-060.md"}');
INSERT INTO rev(doc_id,rev,ts,op,payload) VALUES('T-061',1,'2026-12-17T18:23:53','create','{"source": "T-061.md"}');
INSERT INTO rev(doc_id,rev,ts,op,payload) VALUES('T-061',2,'2026-12-17T18:26:20','update','{"section": "目标", "body": "推进「G-01 实名认证与身份证信息」相关事项。\n\n搁置原因：毕业设计不做实名核验，需要证件数据合规与第三方核验服务，成本高于收益。"}');
INSERT INTO rev(doc_id,rev,ts,op,payload) VALUES('T-061',3,'2026-12-17T18:26:21','update','{"section": "验收", "body": "需要真实身份核验、法务要求留存证件，或接入第三方实名服务时。"}');
INSERT INTO rev(doc_id,rev,ts,op,payload) VALUES('T-061',4,'2026-12-17T18:26:21','update','{"section": "说明", "body": "- 搁置原因：毕业设计不做实名核验，需要证件数据合规与第三方核验服务，成本高于收益。\n- 影响面：`auth_user_profile` 不设 `verified` 字段；`real_name` 只是用户自填值，不代表已核验身份。\n- 重启条件：需要真实身份核验、法务要求留存证件，或接入第三方实名服务时。"}');
INSERT INTO rev(doc_id,rev,ts,op,payload) VALUES('T-062',1,'2026-12-17T18:23:53','create','{"source": "T-062.md"}');
INSERT INTO rev(doc_id,rev,ts,op,payload) VALUES('T-063',1,'2026-12-17T18:23:53','create','{"source": "T-063.md"}');
INSERT INTO rev(doc_id,rev,ts,op,payload) VALUES('T-064',1,'2026-12-17T18:23:53','create','{"source": "T-064.md"}');
INSERT INTO rev(doc_id,rev,ts,op,payload) VALUES('T-065',1,'2026-12-17T18:23:53','create','{"source": "T-065.md"}');
INSERT INTO rev(doc_id,rev,ts,op,payload) VALUES('T-066',1,'2026-12-17T18:23:53','create','{"source": "T-066.md"}');
INSERT INTO rev(doc_id,rev,ts,op,payload) VALUES('T-067',1,'2026-12-17T18:27:21','create','{"title": "启用 fish 的 Trae Hook 并清理旧文档目录", "kind": "todo"}');
INSERT INTO rev(doc_id,rev,ts,op,payload) VALUES('T-067',2,'2026-12-17T18:27:22','update','{"section": "目标", "body": "完成迁移后的宿主侧收尾：在 Trae 启用 fish 的 Hooks 并信任目录；按 references/05 将权限模式切到自定义并配置 deleteToolApproval 与 fish 的 readWrite 路径；核对后手动删除旧 `.ai/doc/` 与 `.ai/knowledge/`。"}');
INSERT INTO rev(doc_id,rev,ts,op,payload) VALUES('T-067',3,'2026-12-17T18:27:22','update','{"section": "验收", "body": "Trae 侧 `py -3 agent/hook/doctor.py` 判定通过且近 10 分钟有宿主调用记录；plan 下写文件被拒、授权轮放行；DeleteFile 探针出现审批框；旧目录删除后 grep `.ai/doc`/`.ai/knowledge` 仅剩迁移映射说明。"}');
INSERT INTO rev(doc_id,rev,ts,op,payload) VALUES('T-067',4,'2026-12-17T18:50:19','status','{"status": "已删除"}');
COMMIT;
