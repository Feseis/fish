/* 工作台公共脚本：登录态、401 自动续期、请求封装。 */
window.WB = (function () {
    const TOKEN_KEY = 'wb_access';
    let refreshing = null;

    function token() {
        return sessionStorage.getItem(TOKEN_KEY) || '';
    }

    function setToken(value) {
        if (value) {
            sessionStorage.setItem(TOKEN_KEY, value);
        } else {
            sessionStorage.removeItem(TOKEN_KEY);
        }
    }

    function clearAndLogin() {
        setToken('');
        if (!location.pathname.endsWith('/login')) {
            location.href = '/workbench/login';
        }
    }

    async function readError(response) {
        const text = await response.text();
        let data = null;
        if (text) {
            try { data = JSON.parse(text); } catch (_) { data = text; }
        }
        const message = data && (data.detail || data.message || data.title)
            ? (data.detail || data.message || data.title)
            : `请求失败（${response.status}）`;
        const error = new Error(message);
        error.status = response.status;
        error.code = data && data.code;
        return error;
    }

    async function refresh() {
        if (!refreshing) {
            refreshing = fetch('/logistics/workbench/session/refresh', {
                method: 'POST',
                credentials: 'same-origin'
            }).then(async response => {
                if (!response.ok) throw await readError(response);
                return response.json();
            }).then(data => {
                setToken(data.accessToken);
                return data;
            }).finally(() => {
                refreshing = null;
            });
        }
        return refreshing;
    }

    function withAuth(options) {
        const result = Object.assign({}, options || {});
        result.headers = Object.assign({}, (options && options.headers) || {});
        result.credentials = 'same-origin';
        const current = token();
        if (current) {
            result.headers['Authorization'] = 'Bearer ' + current;
        }
        return result;
    }

    async function request(path, options) {
        let response = await fetch(path, withAuth(options));
        if (response.status === 401) {
            try {
                await refresh();
            } catch (e) {
                clearAndLogin();
                throw e;
            }
            response = await fetch(path, withAuth(options));
            if (response.status === 401) {
                clearAndLogin();
            }
        }
        return response;
    }

    async function api(path, options) {
        const response = await request(path, options);
        const text = await response.text();
        let data = null;
        if (text) {
            try { data = JSON.parse(text); } catch (_) { data = text; }
        }
        if (!response.ok) {
            const message = data && (data.detail || data.message || data.title)
                ? (data.detail || data.message || data.title)
                : `请求失败（${response.status}）`;
            const error = new Error(message);
            error.status = response.status;
            error.code = data && data.code;
            throw error;
        }
        return data;
    }

    async function boot() {
        if (token()) {
            return true;
        }
        try {
            await refresh();
            return true;
        } catch (e) {
            clearAndLogin();
            return false;
        }
    }

    async function login(phone, password) {
        const response = await fetch('/logistics/workbench/session/login', {
            method: 'POST',
            credentials: 'same-origin',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({ phone: phone, password: password })
        });
        if (!response.ok) {
            throw await readError(response);
        }
        const data = await response.json();
        setToken(data.accessToken);
        return data;
    }

    async function logout() {
        try {
            try {
                await refresh();
            } catch (_) {
                // access 已过期且无法续期，仍继续尝试注销
            }
            const current = token();
            await fetch('/logistics/workbench/session/logout', {
                method: 'POST',
                credentials: 'same-origin',
                headers: current ? { 'Authorization': 'Bearer ' + current } : {}
            });
        } catch (_) {
            // 注销请求失败不影响本地清理
        } finally {
            sessionStorage.clear();
            location.href = '/workbench/login';
        }
    }

    function escapeHtml(value) {
        return String(value == null ? '' : value)
            .replace(/&/g, '&amp;').replace(/</g, '&lt;').replace(/>/g, '&gt;')
            .replace(/"/g, '&quot;').replace(/'/g, '&#39;');
    }

    function formatTime(value) {
        if (!value) return '—';
        return escapeHtml(String(value).replace('T', ' ').slice(0, 16));
    }

    return {
        boot: boot,
        request: request,
        api: api,
        login: login,
        logout: logout,
        token: token,
        escapeHtml: escapeHtml,
        formatTime: formatTime
    };
})();
