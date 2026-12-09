/* 派送任务公共视图：列表行、详情弹层、自动规划确认弹层。 */
window.WBDeliveryView = (function () {
    const esc = WB.escapeHtml;
    const time = WB.formatTime;
    const COLSPAN = 6;
    let detailModal = null;

    function statusBadge(status) {
        if (status === 0) return '<span class="badge warn">待派送</span>';
        if (status === 1) return '<span class="badge primary">派送中</span>';
        if (status === 2) return '<span class="badge ok">已完成</span>';
        if (status === 3) return '<span class="badge gray">已作废</span>';
        return '<span class="badge">—</span>';
    }

    function resultBadge(result, resultName) {
        if (result != null && resultName) {
            return `<span class="badge ${result === 2 ? 'danger' : 'ok'}">${esc(resultName)}</span>`;
        }
        if (result === 1) return '<span class="badge ok">已签收</span>';
        if (result === 2) return '<span class="badge danger">投递失败</span>';
        return '<span class="badge gray">待处理</span>';
    }

    function typeBadge(itemType) {
        return itemType === 2 ? '<span class="badge warn">退回</span>' : '';
    }

    function thead() {
        return '<tr><th>任务号</th><th>区县</th><th>快递员</th><th>进度</th>'
            + '<th>状态</th><th>操作</th></tr>';
    }

    function progressCell(item) {
        const total = Number(item.totalItems) || 0;
        const signed = Number(item.signedItems) || 0;
        const percent = total ? Math.min(100, Math.round(signed / total * 100)) : 0;
        return `<div class="progress-line">
                <div class="progress-track"><div class="progress-fill" style="width:${percent}%"></div></div>
                <span class="delivery-progress">${signed}/${total}</span>
            </div>`
            + (item.failedItems
                ? `<div class="delivery-failed">失败 ${item.failedItems}</div>`
                : '');
    }

    function row(item) {
        return `
            <tr>
                <td class="mono">${esc(item.deliveryTaskNo)}</td>
                <td>${esc(item.areaSummary || '—')}</td>
                <td>${esc(item.courierName || '—')}</td>
                <td>${progressCell(item)}</td>
                <td>${statusBadge(item.status)}</td>
                <td>
                    <div class="table-actions">
                        <button type="button" class="link-btn btn-detail" data-id="${esc(item.deliveryTaskId)}">详情</button>
                        ${item.status === 0
                            ? `<button type="button" class="link-btn danger btn-void" data-id="${esc(item.deliveryTaskId)}">作废</button>`
                            : ''}
                    </div>
                </td>
            </tr>`;
    }

    function render(tbody, items, options) {
        if (!tbody) {
            return;
        }
        const opts = options || {};
        if (!items || !items.length) {
            tbody.innerHTML = `<tr><td colspan="${COLSPAN}" class="empty">`
                + `${esc(opts.emptyText || '本站暂无派送任务')}</td></tr>`;
            return;
        }
        tbody.innerHTML = items.map(row).join('');
        tbody.querySelectorAll('.btn-detail').forEach(button => {
            button.addEventListener('click', () => {
                if (typeof opts.onDetail === 'function') {
                    opts.onDetail(button.dataset.id);
                }
            });
        });
        tbody.querySelectorAll('.btn-void').forEach(button => {
            button.addEventListener('click', () => {
                if (typeof opts.onVoid === 'function') {
                    opts.onVoid(button.dataset.id);
                }
            });
        });
    }

    function ensureDetailModal() {
        if (detailModal) {
            return detailModal;
        }
        detailModal = document.createElement('div');
        detailModal.className = 'modal hidden';
        detailModal.id = 'wbDeliveryModal';
        detailModal.innerHTML = `
            <div class="modal-box wide">
                <div class="modal-head">
                    <h2 id="wbDeliveryTitle">派送任务详情</h2>
                    <button type="button" id="wbDeliveryClose">关闭</button>
                </div>
                <div id="wbDeliveryBody"></div>
            </div>`;
        document.body.appendChild(detailModal);
        detailModal.querySelector('#wbDeliveryClose').addEventListener('click', closeDetail);
        detailModal.addEventListener('click', event => {
            if (event.target === detailModal) {
                closeDetail();
            }
        });
        return detailModal;
    }

    function closeDetail() {
        if (detailModal) {
            detailModal.classList.add('hidden');
        }
    }

    function infoItem(label, value, mono) {
        return `<div class="detail-item"><div class="k">${label}</div>`
            + `<div class="v${mono ? ' mono' : ''}">${value}</div></div>`;
    }

    function detailHtml(data) {
        const items = data.items || [];
        const failed = data.failedItems
            ? ` <span class="delivery-failed">（失败 ${data.failedItems}）</span>`
            : '';
        return `
            <div class="detail-grid">
                ${infoItem('任务号', esc(data.deliveryTaskNo || '—'), true)}
                ${infoItem('区县汇总', esc(data.areaSummary || '—'))}
                ${infoItem('快递员', esc(data.courierName || '—'))}
                ${infoItem('手机号', esc(data.courierPhone || '—'), true)}
                ${infoItem('状态', statusBadge(data.status))}
                ${infoItem('进度', `${data.signedItems}/${data.totalItems}${failed}`)}
                ${infoItem('创建', time(data.createdAt))}
                ${infoItem('开始', time(data.startedAt))}
                ${infoItem('完成', time(data.completedAt))}
            </div>
            <div class="table-wrap">
                <table>
                    <thead><tr>
                        <th>序号</th><th>运单号</th><th>收件人</th><th>地址</th>
                        <th>物品</th><th>状态 / 结果</th>
                    </tr></thead>
                    <tbody>${items.length ? items.map(item => `
                        <tr>
                            <td>${item.sortNo}</td>
                            <td class="mono">${esc(item.waybillNo)} ${typeBadge(item.itemType)}</td>
                            <td>${esc(item.receiverName || '—')}
                                <div class="muted">${esc(item.receiverPhone || '')}</div></td>
                            <td class="wrap-cell">${esc(item.receiverAddress || '—')}</td>
                            <td>${esc(item.itemName || '—')}
                                <div class="muted">${item.itemWeight == null ? '' : esc(item.itemWeight) + ' kg'}</div></td>
                            <td>${resultBadge(item.result, item.resultName)}
                                ${item.finishedAt ? `<div class="muted">${time(item.finishedAt)}</div>` : ''}</td>
                        </tr>`).join('')
                        : '<tr><td colspan="6" class="empty">清单为空</td></tr>'}</tbody>
                </table>
            </div>`;
    }

    function openDetail(data) {
        const box = ensureDetailModal();
        box.querySelector('#wbDeliveryTitle').textContent = data.deliveryTaskNo || '派送任务详情';
        box.querySelector('#wbDeliveryBody').innerHTML = detailHtml(data);
        box.classList.remove('hidden');
    }

    function planCouriers(tasks) {
        const map = new Map();
        tasks.forEach(task => {
            const key = task.courierStaffId || task.courierName || 'unknown';
            if (!map.has(key)) {
                map.set(key, {
                    name: task.courierName || '无人可派',
                    count: 0,
                    tasks: 0
                });
            }
            const entry = map.get(key);
            entry.count += Number(task.itemCount) || 0;
            entry.tasks += 1;
        });
        return Array.from(map.values()).sort((a, b) => b.count - a.count);
    }

    function confirmPlan(plan, options) {
        const opts = options || {};
        const tasks = (plan && plan.tasks) || [];
        const redeliveryIds = opts.redeliveryIds instanceof Set
            ? opts.redeliveryIds : new Set();
        const couriers = planCouriers(tasks);
        const totalItems = tasks.reduce((sum, task) => sum + (Number(task.itemCount) || 0), 0);
        const maxCount = couriers.reduce((max, item) => Math.max(max, item.count), 0);
        const heaviest = couriers[0];
        const lightest = couriers[couriers.length - 1];
        const redeliveryOf = task => (task.waybills || []).filter(waybill =>
            redeliveryIds.has(String(waybill.waybillId))).length;
        const barsHtml = couriers.length ? `
            <div class="plan-courier-bars">
                ${couriers.map(courier => `
                    <div class="plan-courier-row">
                        <span>${esc(courier.name)}</span>
                        <div class="plan-courier-track"><span style="width:${maxCount ? Math.round(courier.count / maxCount * 100) : 0}%"></span></div>
                        <span class="plan-courier-meta">${courier.count} 票 / ${courier.tasks} 张</span>
                    </div>`).join('')}
            </div>
            <div class="plan-balance">最重：${esc(heaviest.name)} ${heaviest.count} 票 · 最轻：${esc(lightest.name)} ${lightest.count} 票</div>`
            : '';
        return new Promise(resolve => {
            const mask = document.createElement('div');
            mask.className = 'modal';
            mask.innerHTML = `
                <div class="modal-box">
                    <div class="modal-head">
                        <h2>自动规划结果</h2>
                        <button type="button" class="plan-cancel">关闭</button>
                    </div>
                    <div class="muted plan-summary">
                        站点 ${esc(plan && plan.siteCode || '')} · 候选 ${plan && plan.totalItems || 0} 票 ·
                        将生成 ${tasks.length} 张任务
                    </div>
                    ${barsHtml}
                    <div class="table-wrap">
                        <table>
                            <thead><tr><th>区县汇总</th><th>票数</th><th>快递员</th></tr></thead>
                            <tbody>${tasks.length ? tasks.map(task => {
                                const redelivery = redeliveryOf(task);
                                const returns = (task.waybills || [])
                                    .filter(waybill => waybill.itemType === 2).length;
                                const noCourier = !task.courierStaffId && !task.courierName;
                                return `
                                <tr>
                                    <td>${esc(task.areaSummary || '—')}</td>
                                    <td>${task.itemCount}</td>
                                    <td>${esc(task.courierName || '—')}
                                        ${redelivery ? ` <span class="badge warn">含重派 ${redelivery}</span>` : ''}
                                        ${returns ? ` <span class="badge warn">含退回 ${returns}</span>` : ''}
                                        ${noCourier ? ' <span class="badge danger">无人可派</span>' : ''}</td>
                                </tr>`;
                            }).join('')
                                : '<tr><td colspan="3" class="empty">没有可规划候选</td></tr>'}</tbody>
                        </table>
                    </div>
                    <div class="modal-actions">
                        <span class="plan-total">共 ${totalItems} 票 / ${couriers.length} 人</span>
                        <button type="button" class="plan-cancel">取消</button>
                        <button type="button" class="primary plan-confirm"${tasks.length ? '' : ' disabled'}>确认生成</button>
                    </div>
                </div>`;
            document.body.appendChild(mask);
            const finish = value => {
                mask.remove();
                resolve(value);
            };
            mask.querySelectorAll('.plan-cancel').forEach(button => {
                button.addEventListener('click', () => finish(false));
            });
            mask.querySelector('.plan-confirm').addEventListener('click', () => finish(true));
            mask.addEventListener('click', event => {
                if (event.target === mask) {
                    finish(false);
                }
            });
        });
    }

    return {
        thead: thead,
        render: render,
        openDetail: openDetail,
        confirmPlan: confirmPlan,
        statusBadge: statusBadge,
        resultBadge: resultBadge
    };
})();
