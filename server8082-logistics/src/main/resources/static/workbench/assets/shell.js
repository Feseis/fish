/* 工作台左侧导航壳层：统一侧栏、顶栏与内容区。 */
(function () {
    const page = document.body.dataset.page || 'overview';
    const title = document.body.dataset.title || '概览';

    const groups = [
        {
            label: '概览',
            items: [
                { id: 'overview', label: '概览', href: '/workbench/' }
            ]
        },
        {
            label: '运营监管',
            items: [
                { id: 'waybills', label: '运单监管', href: '/workbench/waybills' },
                { id: 'claims', label: '理赔管理', href: '/workbench/claims' },
                { id: 'handovers', label: '交接单', href: '/workbench/handovers' },
                { id: 'operation', label: '网点作业', href: '/workbench/operation' }
            ]
        },
        {
            label: '基础数据',
            items: [
                { id: 'accounts', label: '账号管理', href: '/workbench/accounts' },
                { id: 'staff', label: '员工管理', href: '/workbench/staff' },
                { id: 'vehicles', label: '车辆管理', href: '/workbench/vehicles' },
                { id: 'lines', label: '线路与路由', href: '/workbench/lines' }
            ]
        },
        {
            label: '规则配置',
            items: [
                { id: 'pricing', label: '运费规则', href: '/workbench/pricing' },
                { id: 'insurance', label: '运输保障', href: '/workbench/insurance' },
                { id: 'dicts', label: '字典维护', href: '/workbench/dicts' }
            ]
        },
        {
            label: '系统',
            items: [
                { id: 'audit', label: '审计日志', href: '/workbench/audit' },
                { id: 'tools', label: '系统工具', href: '/workbench/tools' }
            ]
        }
    ];

    function itemHtml(item) {
        if (item.href) {
            const active = item.id === page ? ' active' : '';
            return `<a class="nav-item${active}" href="${item.href}">${item.label}</a>`;
        }
        return `<span class="nav-item disabled">${item.label}<span class="soon">待上线</span></span>`;
    }

    function navHtml() {
        return groups.map(group => `
            <div class="nav-group">
                <div class="nav-group-label">${group.label}</div>
                ${group.items.map(itemHtml).join('')}
            </div>`).join('');
    }

    const sidebar = document.createElement('aside');
    sidebar.className = 'wb-sidebar';
    sidebar.id = 'wbSidebar';
    sidebar.innerHTML = `
        <div class="wb-brand">飞鱼速递<span>物流管理台</span></div>
        <nav class="wb-nav">${navHtml()}</nav>
        <div class="wb-sidebar-foot">
            <button id="wbLogout" class="wb-logout">退出登录</button>
        </div>`;

    const backdrop = document.createElement('div');
    backdrop.className = 'wb-backdrop';
    backdrop.id = 'wbBackdrop';

    const main = document.querySelector('main');
    const content = document.createElement('div');
    content.className = 'wb-content';

    const topbar = document.createElement('header');
    topbar.className = 'wb-topbar';
    topbar.innerHTML = `
        <button class="wb-menu" id="wbMenu" aria-label="展开导航">☰</button>
        <div class="wb-crumb">${title}</div>
        <div class="wb-topbar-spacer"></div>
        <div class="wb-admin">平台管理员</div>`;
    content.appendChild(topbar);

    if (main) {
        main.parentNode.insertBefore(content, main);
        content.appendChild(main);
    } else {
        document.body.appendChild(content);
    }

    document.body.insertBefore(sidebar, document.body.firstChild);
    document.body.insertBefore(backdrop, sidebar.nextSibling);
    document.body.classList.add('wb-shell');

    function closeNav() {
        document.body.classList.remove('nav-open');
    }

    document.getElementById('wbMenu').addEventListener('click', () => {
        document.body.classList.toggle('nav-open');
    });
    backdrop.addEventListener('click', closeNav);
    sidebar.querySelectorAll('a.nav-item').forEach(link => link.addEventListener('click', closeNav));
    document.getElementById('wbLogout').addEventListener('click', () => WB.logout());
})();
