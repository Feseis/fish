/* 工作台 CRUD 公共组件：右侧抽屉、确认框、表单字段。 */
window.WBCrud = (function () {
    let activeDrawer = null;

    function closeDrawer() {
        if (activeDrawer) {
            activeDrawer.remove();
            activeDrawer = null;
        }
    }

    function openDrawer(options) {
        closeDrawer();
        const mask = document.createElement('div');
        mask.className = 'crud-drawer-mask';
        mask.innerHTML = `
            <div class="crud-drawer" role="dialog" aria-modal="true">
                <div class="crud-drawer-head">
                    <h2></h2>
                    <button type="button" class="crud-close">关闭</button>
                </div>
                <form class="crud-form">
                    ${options.body || ''}
                    <div class="crud-actions">
                        <button type="button" class="crud-cancel">取消</button>
                        <button type="submit" class="primary">${options.submitText || '保存'}</button>
                    </div>
                </form>
            </div>`;
        document.body.appendChild(mask);
        activeDrawer = mask;
        mask.querySelector('.crud-drawer-head h2').textContent = options.title || '';

        const form = mask.querySelector('form');
        const submit = form.querySelector('button[type="submit"]');
        mask.querySelector('.crud-close').addEventListener('click', closeDrawer);
        mask.querySelector('.crud-cancel').addEventListener('click', closeDrawer);
        mask.addEventListener('click', event => {
            if (event.target === mask) {
                closeDrawer();
            }
        });
        form.addEventListener('submit', async event => {
            event.preventDefault();
            submit.disabled = true;
            try {
                await options.onSubmit(new FormData(form), form);
            } finally {
                submit.disabled = false;
            }
        });
        const first = form.querySelector('input,select,textarea');
        if (first) {
            first.focus();
        }
        return { form: form, close: closeDrawer };
    }

    function confirmDialog(message) {
        return new Promise(resolve => {
            const mask = document.createElement('div');
            mask.className = 'crud-confirm-mask';
            mask.innerHTML = `
                <div class="crud-confirm">
                    <p></p>
                    <div class="crud-actions">
                        <button type="button" class="crud-no">取消</button>
                        <button type="button" class="primary crud-yes">确认</button>
                    </div>
                </div>`;
            document.body.appendChild(mask);
            mask.querySelector('.crud-confirm p').textContent = message;
            const finish = value => {
                mask.remove();
                resolve(value);
            };
            mask.querySelector('.crud-no').addEventListener('click', () => finish(false));
            mask.querySelector('.crud-yes').addEventListener('click', () => finish(true));
            mask.addEventListener('click', event => {
                if (event.target === mask) {
                    finish(false);
                }
            });
        });
    }

    function promptDialog(message, defaultValue) {
        return new Promise(resolve => {
            const mask = document.createElement('div');
            mask.className = 'crud-confirm-mask';
            mask.innerHTML = `
                <div class="crud-confirm">
                    <p></p>
                    <input class="crud-prompt-input" type="text" maxlength="100">
                    <div class="crud-actions">
                        <button type="button" class="crud-no">取消</button>
                        <button type="button" class="primary crud-yes">确认</button>
                    </div>
                </div>`;
            document.body.appendChild(mask);
            mask.querySelector('.crud-confirm p').textContent = message;
            const input = mask.querySelector('.crud-prompt-input');
            input.value = defaultValue || '';
            const finish = value => {
                mask.remove();
                resolve(value);
            };
            mask.querySelector('.crud-no').addEventListener('click', () => finish(null));
            mask.querySelector('.crud-yes').addEventListener('click', () => finish(input.value));
            input.addEventListener('keydown', event => {
                if (event.key === 'Enter') {
                    event.preventDefault();
                    finish(input.value);
                }
            });
            mask.addEventListener('click', event => {
                if (event.target === mask) {
                    finish(null);
                }
            });
            input.focus();
        });
    }

    function field(name, label, inputHtml) {
        return `<div class="crud-field"><label for="crud-${name}">${label}</label>${inputHtml}</div>`;
    }

    return {
        openDrawer: openDrawer,
        closeDrawer: closeDrawer,
        confirm: confirmDialog,
        prompt: promptDialog,
        field: field
    };
})();
