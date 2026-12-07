/* 派送任务 Mock 后端：仅在 operation.html?mock=1 时经页面 api() 兼容层调用，刷新页面后重置。 */
window.WBMockDelivery = (function () {
    const DELAY = 300;
    const SITE_CODE = 'SITE-HZ-001';
    const SITE_NAME = '杭州西湖营业部';

    const site = { siteCode: SITE_CODE, siteName: SITE_NAME, siteType: 1, enabled: 1 };
    const couriers = [
        { staffId: 'CS001', staffName: '李强', staffPhone: '13900000001' },
        { staffId: 'CS002', staffName: '张伟', staffPhone: '13900000002' },
        { staffId: 'CS003', staffName: '王敏', staffPhone: '13900000003' },
        { staffId: 'CS004', staffName: '刘杰', staffPhone: '13900000004' }
    ];
    const drivers = [
        { staffId: 'D001', staffName: '王师傅', siteId: SITE_CODE },
        { staffId: 'D002', staffName: '赵师傅', siteId: SITE_CODE }
    ];
    const vehicles = [
        { vehicleId: 'V001', plateNo: '浙A12345', currentSiteId: SITE_CODE },
        { vehicleId: 'V002', plateNo: '浙A67890', currentSiteId: SITE_CODE }
    ];

    let db = null;

    function iso(offsetMinutes) {
        return new Date(Date.now() + (offsetMinutes || 0) * 60000).toISOString();
    }

    function statusName(status) {
        return status === 0 ? '待派送' : status === 1 ? '派送中'
            : status === 2 ? '已完成' : status === 3 ? '已作废' : '—';
    }

    function resultName(result) {
        return result === 1 ? '已签收' : result === 2 ? '投递失败' : '待处理';
    }

    function waybill(id, no, district, name, phone, address, itemName, weight, status) {
        return {
            waybillId: id,
            waybillNo: no,
            senderName: '王寄件',
            senderCity: '杭州市',
            senderDistrict: '西湖区',
            receiverCity: '杭州市',
            receiverDistrict: district,
            receiverName: name,
            receiverPhone: phone,
            receiverAddress: address,
            itemName: itemName,
            itemWeight: weight,
            status: status,
            bizStatus: 1,
            createdAt: iso(-240)
        };
    }

    function returnWaybill(id, no, city, district, name, phone, address, itemName, weight) {
        return {
            waybillId: id,
            waybillNo: no,
            senderName: name,
            senderCity: city,
            senderDistrict: district,
            receiverCity: city,
            receiverDistrict: district,
            receiverName: name,
            receiverPhone: phone,
            receiverAddress: address,
            itemName: itemName,
            itemWeight: weight,
            status: 10,
            bizStatus: 2,
            createdAt: iso(-150)
        };
    }

    function groupWaybill(id, no, city, district, itemName, weight, handoverNo) {
        return {
            waybillId: id,
            waybillNo: no,
            senderName: '李寄件',
            senderCity: '杭州市',
            senderDistrict: '西湖区',
            receiverCity: city,
            receiverDistrict: district,
            itemName: itemName,
            itemWeight: weight,
            status: 10,
            bizStatus: 1,
            createdAt: iso(-120),
            handoverNo: handoverNo || null
        };
    }

    function buildGroups() {
        return [
            {
                transportLineId: 'L001',
                lineCode: 'HZ-NB-01',
                direction: 1,
                toSiteCode: 'SITE-NB-001',
                toSiteName: '宁波鄞州营业部',
                resourceSiteIds: [SITE_CODE],
                waybills: [
                    groupWaybill('G001', 'SF202612070101', '宁波市', '鄞州区', '文件', 0.4, null),
                    groupWaybill('G002', 'SF202612070102', '宁波市', '海曙区', '茶叶', 1.0, 'HO202612070001')
                ]
            },
            {
                transportLineId: 'L002',
                lineCode: 'HZ-SH-02',
                direction: 2,
                toSiteCode: 'SITE-SH-001',
                toSiteName: '上海徐汇营业部',
                resourceSiteIds: [SITE_CODE],
                waybills: [
                    groupWaybill('G003', 'SF202612070103', '上海市', '徐汇区', '衣物', 2.2, null)
                ]
            }
        ];
    }

    function buildSeed() {
        const pool = [
            waybill('W001', 'SF202612070001', '西湖区', '李明', '13800000001', '杭州市西湖区文三路100号', '文件袋', 0.5, 10),
            waybill('W002', 'SF202612070002', '西湖区', '王芳', '13800000002', '杭州市西湖区古翠路28号', '化妆品', 0.8, 4),
            waybill('W003', 'SF202612070003', '西湖区', '张伟', '13800000003', '杭州市西湖区文一西路88号', '日用百货', 2.0, 10),
            waybill('W004', 'SF202612070004', '上城区', '刘洋', '13800000004', '杭州市上城区延安路200号', '数码配件', 0.8, 4),
            waybill('W005', 'SF202612070005', '上城区', '陈静', '13800000005', '杭州市上城区庆春路56号', '服装', 1.1, 10),
            waybill('W006', 'SF202612070006', '拱墅区', '赵强', '13800000006', '杭州市拱墅区莫干山路300号', '食品', 3.5, 10),
            waybill('W007', 'SF202612070007', '拱墅区', '孙丽', '13800000007', '杭州市拱墅区湖墅南路12号', '图书', 0.9, 4),
            waybill('W008', 'SF202612070008', '滨江区', '周涛', '13800000008', '杭州市滨江区江南大道500号', '乐器', 5.2, 10),
            waybill('W009', 'SF202612070009', '滨江区', '吴敏', '13800000009', '杭州市滨江区滨盛路66号', '护肤品', 0.6, 10),
            waybill('W010', 'SF202612070010', '余杭区', '郑凯', '13800000010', '杭州市余杭区文一西路969号', '小家电', 4.1, 10),
            waybill('W011', 'SF202612070011', '余杭区', '冯雪', '13800000011', '杭州市余杭区良睦路18号', '文件', 0.3, 4),
            waybill('W012', 'SF202612070012', '西湖区', '何平', '13800000012', '杭州市西湖区丰潭路25号', '礼品', 1.6, 10),
            returnWaybill('R001', 'SF202612070201', '杭州市', '西湖区', '钱寄件', '13800000104', '杭州市西湖区文二路10号', '退回文件', 0.4),
            returnWaybill('R002', 'SF202612070202', '杭州市', '上城区', '孙寄件', '13800000105', '杭州市上城区解放路20号', '退回衣物', 1.2)
        ];
        const poolById = new Map(pool.map(item => [item.waybillId, item]));

        const makeItems = entries => entries.map((entry, index) => {
            const source = poolById.get(entry.id);
            const itemType = source.bizStatus === 2 ? 2 : 1;
            return {
                waybillId: source.waybillId,
                waybillNo: source.waybillNo,
                sortNo: index + 1,
                receiverName: source.receiverName,
                receiverPhone: source.receiverPhone,
                receiverAddress: source.receiverAddress,
                itemName: source.itemName,
                itemWeight: source.itemWeight,
                itemType: itemType,
                requiresReceiverCode: itemType !== 2,
                result: entry.result == null ? null : entry.result,
                resultName: resultName(entry.result),
                finishedAt: entry.finishedAt || null
            };
        });

        const makeTask = (no, courierStaffId, courierName, areaSummary, status, entries,
            createdOffset, startedOffset, completedOffset) => {
            const items = makeItems(entries);
            return {
                deliveryTaskId: 'mock-' + no,
                deliveryTaskNo: no,
                siteCode: SITE_CODE,
                courierStaffId: courierStaffId,
                courierName: courierName,
                areaSummary: areaSummary,
                status: status,
                statusName: statusName(status),
                totalItems: items.length,
                signedItems: items.filter(item => item.result === 1).length,
                failedItems: items.filter(item => item.result === 2).length,
                createdAt: iso(createdOffset),
                startedAt: startedOffset == null ? null : iso(startedOffset),
                completedAt: completedOffset == null ? null : iso(completedOffset),
                items: items
            };
        };

        const tasks = [
            makeTask('DT202612070001', 'CS002', '张伟', '西湖区', 0,
                [{ id: 'W001' }, { id: 'W003' }], -45, null, null),
            makeTask('DT202612070002', 'CS001', '李强', '上城区', 1,
                [{ id: 'W004', result: 1, finishedAt: iso(-15) }, { id: 'W005' }, { id: 'R002' }],
                -75, -60, null),
            makeTask('DT202612070003', 'CS003', '王敏', '拱墅区 / 滨江区', 2,
                [
                    { id: 'W006', result: 1, finishedAt: iso(-120) },
                    { id: 'W007', result: 2, finishedAt: iso(-118) },
                    { id: 'W008', result: 1, finishedAt: iso(-110) }
                ], -200, -190, -100)
        ];

        const consumed = new Set();
        tasks.forEach(task => task.items.forEach(item => consumed.add(item.waybillId)));

        return {
            pool: poolById,
            delivery: pool.filter(item => !consumed.has(item.waybillId)),
            tasks: tasks,
            groups: buildGroups(),
            unrouted: [{
                waybillId: 'U001',
                waybillNo: 'SF202612070105',
                senderName: '孙寄件',
                createdAt: iso(-60)
            }],
            idSeq: 200,
            taskSeq: 3
        };
    }

    function ensureDb() {
        if (!db) {
            db = buildSeed();
        }
        return db;
    }

    function dashboard() {
        const data = ensureDb();
        const storedCount = data.groups.reduce((sum, group) =>
            sum + (group.waybills || []).length, 0);
        const pendingCount = data.groups.reduce((sum, group) =>
            sum + (group.waybills || []).filter(item => !item.handoverNo).length, 0);
        return {
            metrics: {
                storedWaybills: storedCount,
                pendingHandoverWaybills: pendingCount,
                deliveryWaybills: data.delivery.length
            },
            sites: [{
                siteCode: SITE_CODE,
                storedCount: storedCount,
                pendingCount: pendingCount,
                sealedCount: storedCount - pendingCount,
                deliveryCount: data.delivery.length,
                transitHandoverCount: 0,
                pendingHandoverCount: 0
            }]
        };
    }

    function stored() {
        const data = ensureDb();
        return {
            siteCode: SITE_CODE,
            siteName: SITE_NAME,
            groups: data.groups,
            deliveryWaybills: data.delivery.slice(),
            unrouted: data.unrouted
        };
    }

    function buildPlan() {
        const data = ensureDb();
        const byDistrict = new Map();
        data.delivery.forEach(item => {
            const district = (item.bizStatus === 2
                ? item.senderDistrict : item.receiverDistrict) || '其他';
            if (!byDistrict.has(district)) {
                byDistrict.set(district, []);
            }
            byDistrict.get(district).push(item);
        });
        const tasks = [];
        let courierIndex = 0;
        byDistrict.forEach((list, district) => {
            for (let start = 0; start < list.length; start += 6) {
                const chunk = list.slice(start, start + 6);
                const courier = couriers[courierIndex % couriers.length];
                courierIndex += 1;
                tasks.push({
                    courierStaffId: courier.staffId,
                    courierName: courier.staffName,
                    areaSummary: district,
                    itemCount: chunk.length,
                    waybills: chunk.map(item => ({
                        waybillId: item.waybillId,
                        waybillNo: item.waybillNo,
                        receiverDistrict: (item.bizStatus === 2
                            ? item.senderDistrict : item.receiverDistrict),
                        itemType: item.bizStatus === 2 ? 2 : 1
                    }))
                });
            }
        });
        return { siteCode: SITE_CODE, totalItems: data.delivery.length, tasks: tasks };
    }

    function nextTaskNo(data) {
        const now = new Date();
        const stamp = String(now.getFullYear())
            + String(now.getMonth() + 1).padStart(2, '0')
            + String(now.getDate()).padStart(2, '0');
        data.taskSeq += 1;
        return 'DT' + stamp + String(data.taskSeq).padStart(4, '0');
    }

    function createTasks() {
        const data = ensureDb();
        const plan = buildPlan();
        const results = [];
        plan.tasks.forEach(task => {
            const items = task.waybills.map((waybill, index) => {
                const source = data.pool.get(waybill.waybillId);
                const itemType = source.bizStatus === 2 ? 2 : 1;
                return {
                    waybillId: source.waybillId,
                    waybillNo: source.waybillNo,
                    sortNo: index + 1,
                    receiverName: source.receiverName,
                    receiverPhone: source.receiverPhone,
                    receiverAddress: source.receiverAddress,
                    itemName: source.itemName,
                    itemWeight: source.itemWeight,
                    itemType: itemType,
                    requiresReceiverCode: itemType !== 2,
                    result: null,
                    resultName: '待处理',
                    finishedAt: null
                };
            });
            data.idSeq += 1;
            const deliveryTaskId = 'mock-dt-' + data.idSeq;
            const deliveryTaskNo = nextTaskNo(data);
            data.tasks.unshift({
                deliveryTaskId: deliveryTaskId,
                deliveryTaskNo: deliveryTaskNo,
                siteCode: SITE_CODE,
                courierStaffId: task.courierStaffId,
                courierName: task.courierName,
                areaSummary: task.areaSummary,
                status: 0,
                statusName: '待派送',
                totalItems: items.length,
                signedItems: 0,
                failedItems: 0,
                createdAt: iso(0),
                startedAt: null,
                completedAt: null,
                items: items
            });
            const consumed = new Set(items.map(item => item.waybillId));
            data.delivery = data.delivery.filter(item => !consumed.has(item.waybillId));
            results.push({
                deliveryTaskId: deliveryTaskId,
                deliveryTaskNo: deliveryTaskNo,
                courierName: task.courierName,
                itemCount: items.length,
                success: true,
                message: '已生成'
            });
        });
        return { siteCode: SITE_CODE, results: results };
    }

    function listTasks(params) {
        const data = ensureDb();
        const status = params.get('status');
        const keyword = (params.get('keyword') || '').trim().toLowerCase();
        const page = Math.max(1, parseInt(params.get('page') || '1', 10) || 1);
        const size = Math.max(1, parseInt(params.get('size') || '10', 10) || 10);
        let items = data.tasks.slice();
        if (status !== null && status !== '') {
            items = items.filter(task => String(task.status) === status);
        }
        if (keyword) {
            items = items.filter(task => [task.deliveryTaskNo, task.courierName, task.areaSummary]
                .some(value => String(value || '').toLowerCase().includes(keyword)));
        }
        const total = items.length;
        const start = (page - 1) * size;
        return {
            items: items.slice(start, start + size).map(task => {
                const copy = Object.assign({}, task);
                delete copy.items;
                return copy;
            }),
            total: total,
            page: page,
            size: size
        };
    }

    function getTask(id) {
        const data = ensureDb();
        const task = data.tasks.find(item => item.deliveryTaskId === id);
        if (!task) {
            throw new Error('派送任务不存在');
        }
        return JSON.parse(JSON.stringify(task));
    }

    function voidTask(id, body) {
        const data = ensureDb();
        const task = data.tasks.find(item => item.deliveryTaskId === id);
        if (!task) {
            throw new Error('派送任务不存在');
        }
        if (task.status !== 0) {
            throw new Error('仅待派送任务可作废');
        }
        task.status = 3;
        task.statusName = '已作废';
        task.voidReason = body && body.reason ? body.reason : '';
        task.items.forEach(item => {
            const source = data.pool.get(item.waybillId);
            if (source && !data.delivery.some(exist => exist.waybillId === source.waybillId)) {
                data.delivery.push(Object.assign({}, source));
            }
        });
        return { success: true, deliveryTaskId: id };
    }

    function createHandovers(options) {
        const data = ensureDb();
        const body = parseBody(options);
        const assignments = (body && body.assignments) || [];
        return {
            results: assignments.map((assignment, index) => {
                const group = data.groups.find(item => item.transportLineId === assignment.transportLineId);
                return {
                    success: true,
                    transportLineId: assignment.transportLineId,
                    lineCode: group ? group.lineCode : 'LINE-' + (index + 1),
                    handoverNo: 'HO20261207' + String(1000 + index)
                };
            })
        };
    }

    function parseBody(options) {
        if (!options || !options.body) {
            return null;
        }
        try {
            return JSON.parse(options.body);
        } catch (_) {
            return null;
        }
    }

    function handle(path, options) {
        const url = new URL(path, location.href);
        const route = url.pathname.replace(/^\/logistics\/workbench/, '');
        const method = String((options && options.method) || 'GET').toUpperCase();
        let match;

        if (method === 'GET' && route === '/sites') {
            return [site];
        }
        if (method === 'GET' && route === '/dashboard') {
            return dashboard();
        }
        if (method === 'GET' && route === '/handover-resources') {
            return { drivers: drivers, vehicles: vehicles };
        }
        if (method === 'GET' && route === '/handovers') {
            return { items: [], total: 0, page: 1, size: 10 };
        }
        if (method === 'GET' && /^\/sites\/[^/]+\/stored-waybills$/.test(route)) {
            return stored();
        }
        if (method === 'GET' && /^\/sites\/[^/]+\/delivery-couriers$/.test(route)) {
            return couriers.slice();
        }
        if (method === 'GET' && /^\/sites\/[^/]+\/delivery-plan$/.test(route)) {
            return buildPlan();
        }
        if (method === 'GET' && /^\/sites\/[^/]+\/delivery-tasks$/.test(route)) {
            return listTasks(url.searchParams);
        }
        if (method === 'POST' && /^\/sites\/[^/]+\/delivery-tasks$/.test(route)) {
            return createTasks();
        }
        if (method === 'POST' && /^\/sites\/[^/]+\/handovers$/.test(route)) {
            return createHandovers(options);
        }
        if (method === 'GET' && (match = route.match(/^\/delivery-tasks\/([^/]+)$/))) {
            return getTask(decodeURIComponent(match[1]));
        }
        if (method === 'POST' && (match = route.match(/^\/delivery-tasks\/([^/]+)\/void$/))) {
            return voidTask(decodeURIComponent(match[1]), parseBody(options));
        }
        throw new Error('Mock 未实现的接口：' + method + ' ' + route);
    }

    function request(path, options) {
        return new Promise((resolve, reject) => {
            setTimeout(() => {
                try {
                    resolve(handle(path, options));
                } catch (error) {
                    reject(error);
                }
            }, DELAY);
        });
    }

    return {
        request: request,
        reset: function () { db = null; }
    };
})();
