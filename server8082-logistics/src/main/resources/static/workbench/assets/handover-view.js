/* 交接单公共视图：列表行、详情弹层、作废流程。交接单页与网点作业页共用。 */
window.WBHandover = (function () {
    const esc = WB.escapeHtml;
    const time = WB.formatTime;
    const COLSPAN = 13;
    let modal = null;

    function statusBadge(status) {
        if (status === 0) return '<span class="badge warn">待发</span>';
        if (status === 1) return '<span class="badge ok">在途</span>';
        if (status === 2) return '<span class="badge">已到达</span>';
        if (status === 3) return '<span class="badge gray">已作废</span>';
        return '<span class="badge">—</span>';
    }

    function directionText(direction) {
        return direction === 2 ? '<span class="direction-return">退回</span>' : '正向';
    }

    function overdueText(item) {
        return item.overdue
            ? `<span class="badge danger">超时 ${item.overdueMinutes} 分钟</span>`
            : '<span class="muted">—</span>';
    }

    function thead() {
        return '<tr><th>交接单号</th><th>线路</th><th>方向</th><th>起点 → 终点</th>'
            + '<th>司机</th><th>车牌</th><th>票数</th><th>创建</th><th>发车</th>'
            + '<th>到达</th><th>状态</th><th>超时</th><th>操作</th></tr>';
    }

    function row(item) {
        return `
            <tr>
                <td class="mono">${esc(item.handoverNo)}</td>
                <td class="mono">${esc(item.lineCode)}</td>
                <td>${directionText(item.direction)}</td>
                <td>${esc(item.fromSiteName)} → ${esc(item.toSiteName)}</td>
                <td>${item.driverName
                    ? `<button type="button" class="link-btn btn-driver" data-id="${esc(item.handoverId)}">${esc(item.driverName)}</button>`
                    : '—'}</td>
                <td class="mono">${esc(item.vehiclePlate || '—')}</td>
                <td>${item.loadedItems}/${item.totalItems}</td>
                <td>${time(item.createdAt)}</td>
                <td>${time(item.departedAt)}</td>
                <td>${time(item.arrivedAt)}</td>
                <td>${statusBadge(item.status)}</td>
                <td>${overdueText(item)}</td>
                <td>
                    <div class="table-actions">
                        <button data-id="${esc(item.handoverId)}" class="link-btn btn-detail">详情</button>
                        ${item.status === 0 && item.loadedItems === 0
                            ? `<button data-id="${esc(item.handoverId)}" class="link-btn danger btn-void">作废</button>`
                            : ''}
                    </div>
                </td>
            </tr>`;
    }

    function notify(options, message) {
        const fn = options && options.notify;
        if (typeof fn === 'function') {
            fn(message);
        } else {
            console.log(message);
        }
    }

    function render(tbody, items, options) {
        if (!tbody) {
            return;
        }
        const opts = options || {};
        if (!items || !items.length) {
            tbody.innerHTML = `<tr><td colspan="${COLSPAN}" class="empty">`
                + `${esc(opts.emptyText || '没有符合条件的交接单')}</td></tr>`;
            return;
        }
        tbody.innerHTML = items.map(row).join('');
        tbody.querySelectorAll('.btn-detail').forEach(button => {
            button.addEventListener('click', () => openDetail(button.dataset.id));
        });
        tbody.querySelectorAll('.btn-void').forEach(button => {
            button.addEventListener('click', () => voidOne(button.dataset.id, opts));
        });
        tbody.querySelectorAll('.btn-driver').forEach(button => {
            button.addEventListener('click', () => openDriver(button.dataset.id));
        });
    }

    function detailHtml(data) {
        const items = data.items || [];
        return `
            <div class="detail-grid">
                <div class="detail-item"><div class="k">线路</div><div class="v mono">${esc(data.lineCode)}</div></div>
                <div class="detail-item"><div class="k">方向</div><div class="v">${directionText(data.direction)}</div></div>
                <div class="detail-item"><div class="k">起点</div><div class="v">${esc(data.fromSiteName)}</div></div>
                <div class="detail-item"><div class="k">终点</div><div class="v">${esc(data.toSiteName)}</div></div>
                <div class="detail-item"><div class="k">司机</div><div class="v">${data.driverName
                    ? `<button type="button" class="link-btn btn-driver" data-id="${esc(data.handoverId)}">${esc(data.driverName)}</button>`
                    : '—'}</div></div>
                <div class="detail-item"><div class="k">车牌</div><div class="v mono">${esc(data.vehiclePlate || '—')}</div></div>
                <div class="detail-item"><div class="k">状态</div><div class="v">${statusBadge(data.status)}</div></div>
                <div class="detail-item"><div class="k">装车进度</div><div class="v">${data.loadedItems}/${data.totalItems}</div></div>
                <div class="detail-item"><div class="k">创建</div><div class="v">${time(data.createdAt)}</div></div>
                <div class="detail-item"><div class="k">发车</div><div class="v">${time(data.departedAt)}</div></div>
                <div class="detail-item"><div class="k">到达</div><div class="v">${time(data.arrivedAt)}</div></div>
                <div class="detail-item"><div class="k">超时</div><div class="v">${overdueText(data)}</div></div>
            </div>
            <div class="table-wrap">
                <table>
                    <thead><tr><th>运单号</th><th>装车时间</th><th>状态</th></tr></thead>
                    <tbody>${items.length ? items.map(item => `
                        <tr>
                            <td class="mono">${esc(item.waybillNo)}</td>
                            <td>${time(item.loadedAt)}</td>
                            <td>${item.loaded
                                ? '<span class="badge ok">已装车</span>'
                                : '<span class="badge warn">待装车</span>'}</td>
                        </tr>`).join('')
                        : '<tr><td colspan="3" class="empty">清单为空</td></tr>'}</tbody>
                </table>
            </div>`;
    }

    function ensureModal() {
        if (modal) {
            return modal;
        }
        modal = document.createElement('div');
        modal.className = 'modal hidden';
        modal.id = 'wbHandoverModal';
        modal.innerHTML = `
            <div class="modal-box">
                <div class="modal-head">
                    <h2 id="wbHandoverTitle">交接单详情</h2>
                    <button type="button" id="wbHandoverClose">关闭</button>
                </div>
                <div id="wbHandoverBody"></div>
            </div>`;
        document.body.appendChild(modal);
        modal.querySelector('#wbHandoverClose').addEventListener('click', closeDetail);
        modal.addEventListener('click', event => {
            if (event.target === modal) {
                closeDetail();
            }
        });
        return modal;
    }

    function closeDetail() {
        if (modal) {
            modal.classList.add('hidden');
        }
    }

    let driverModal = null;

    function ensureDriverModal() {
        if (driverModal) {
            return driverModal;
        }
        driverModal = document.createElement('div');
        driverModal.className = 'modal hidden';
        driverModal.id = 'wbDriverModal';
        driverModal.innerHTML = `
            <div class="modal-box">
                <div class="modal-head">
                    <h2 id="wbDriverTitle">司机信息</h2>
                    <button type="button" id="wbDriverClose">关闭</button>
                </div>
                <div id="wbDriverBody"></div>
            </div>`;
        document.body.appendChild(driverModal);
        driverModal.querySelector('#wbDriverClose').addEventListener('click', closeDriver);
        driverModal.addEventListener('click', event => {
            if (event.target === driverModal) {
                closeDriver();
            }
        });
        return driverModal;
    }

    function closeDriver() {
        if (driverModal) {
            driverModal.classList.add('hidden');
        }
    }

    function infoItem(label, value, mono) {
        return `<div class="detail-item"><div class="k">${label}</div>`
            + `<div class="v${mono ? ' mono' : ''}">${value}</div></div>`;
    }

    async function openDriver(handoverId) {
        const box = ensureDriverModal();
        const body = box.querySelector('#wbDriverBody');
        box.classList.remove('hidden');
        body.innerHTML = '<div class="muted">加载中…</div>';
        try {
            const data = await WB.api('/logistics/workbench/handovers/'
                + encodeURIComponent(handoverId));
            box.querySelector('#wbDriverTitle').textContent =
                (data.driverName || '司机') + ' · 基本信息';
            const site = [data.driverSiteCode, data.driverSiteName].filter(Boolean).join(' ');
            const current = [data.driverCurrentSiteCode, data.driverCurrentSiteName]
                .filter(Boolean).join(' ');
            body.innerHTML = `<div class="detail-grid">
                ${infoItem('姓名', esc(data.driverName || '—'))}
                ${infoItem('工号', esc(data.driverStaffNo || '—'), true)}
                ${infoItem('手机号', esc(data.driverPhone || '—'), true)}
                ${infoItem('归属网点', esc(site || '—'))}
                ${infoItem('当前位置', esc(current || '—'))}
                ${infoItem('岗位', '司机')}
                ${infoItem('交接单', esc(data.handoverNo || '—'), true)}
                ${infoItem('交接单状态', statusBadge(data.status))}
            </div>`;
        } catch (e) {
            body.innerHTML = `<div class="muted">加载失败：${esc(e.message)}</div>`;
        }
    }

    async function openDetail(handoverId) {
        const box = ensureModal();
        const body = box.querySelector('#wbHandoverBody');
        box.classList.remove('hidden');
        body.innerHTML = '<div class="muted">加载中…</div>';
        try {
            const data = await WB.api('/logistics/workbench/handovers/'
                + encodeURIComponent(handoverId));
            box.querySelector('#wbHandoverTitle').textContent = data.handoverNo || '交接单详情';
            body.innerHTML = detailHtml(data);
            body.querySelectorAll('.btn-driver').forEach(button => {
                button.addEventListener('click', () => openDriver(button.dataset.id));
            });
        } catch (e) {
            body.innerHTML = `<div class="muted">加载失败：${esc(e.message)}</div>`;
        }
    }

    async function voidOne(handoverId, options) {
        const opts = options || {};
        const reason = await WBCrud.prompt('作废原因（1–100 字）', '');
        if (reason === null) {
            return;
        }
        const text = String(reason).trim();
        if (!text || text.length > 100) {
            notify(opts, '作废原因需 1–100 字');
            return;
        }
        if (!await WBCrud.confirm('确认作废该交接单？仅待发且未装车的交接单可作废，作废后不可恢复。')) {
            return;
        }
        try {
            await WB.api('/logistics/workbench/handovers/'
                + encodeURIComponent(handoverId) + '/void', {
                method: 'POST',
                headers: { 'Content-Type': 'application/json' },
                body: JSON.stringify({ reason: text })
            });
            notify(opts, '交接单已作废');
            if (opts.onDone) {
                await opts.onDone();
            }
        } catch (e) {
            notify(opts, e.message);
        }
    }

    return {
        thead: thead,
        render: render,
        openDetail: openDetail,
        openDriver: openDriver,
        statusBadge: statusBadge,
        directionText: directionText,
        overdueText: overdueText
    };
})();
