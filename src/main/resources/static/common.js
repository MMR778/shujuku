const BASE_URL = 'http://localhost:8080';

async function apiRequest(url, options = {}) {
    const fullUrl = BASE_URL + url;
    const defaultOptions = {
        credentials: 'include',
        headers: { 'Content-Type': 'application/json' },
    };
    const merged = { ...defaultOptions, ...options };
    if (options.body && typeof options.body === 'object') {
        merged.body = JSON.stringify(options.body);
    }
    try {
        const response = await fetch(fullUrl, merged);
        const text = await response.text();
        if (!text) return null;
        try { return JSON.parse(text); } catch (e) { return text; }
    } catch (error) {
        console.error('请求失败:', error);
        return { code: 500, message: '网络请求失败', data: null };
    }
}

async function getCurrentUser() {
    const res = await apiRequest('/api/auth/current');
    if (res && res.code === 200) return res.data;
    return null;
}

async function logout() {
    await apiRequest('/api/auth/logout', { method: 'POST' });
    window.location.href = 'login.html';
}

async function checkAuth(requiredRole) {
    const user = await getCurrentUser();
    if (!user) {
        window.location.href = 'login.html';
        return null;
    }
    if (requiredRole && user.role !== requiredRole) {
        window.location.href = 'unauthorized.html';
        return null;
    }
    document.getElementById('userInfo').textContent = `${user.realName} (${user.role})`;
    return user;
}


function showToast(message, type = 'info') {
    showAlert(message);
}

function showAlert(message, title = '提示') {
    return new Promise(resolve => {
        const modalEl = document.createElement('div');
        modalEl.className = 'modal fade';
        modalEl.tabIndex = -1;
        modalEl.innerHTML = `
            <div class="modal-dialog modal-dialog-centered">
                <div class="modal-content" style="border-radius:16px;border:none;box-shadow:0 20px 60px rgba(0,0,0,0.15);overflow:hidden;">
                    <div class="modal-header" style="background:linear-gradient(135deg,#667eea,#764ba2);color:#fff;padding:18px 24px;border:none;">
                        <h5 class="modal-title" style="font-weight:600;font-size:1rem;"><i class="fas fa-info-circle me-2"></i>${title}</h5>
                        <button type="button" class="btn-close btn-close-white" data-bs-dismiss="modal" aria-label="Close"></button>
                    </div>
                    <div class="modal-body" style="padding:28px 24px;text-align:center;">
                        <p style="font-size:1rem;color:#444;margin:0;line-height:1.6;">${message}</p>
                    </div>
                    <div class="modal-footer" style="border-top:1px solid #f0f2f5;padding:16px 24px;background:#fafafa;">
                        <button type="button" class="btn btn-primary" data-bs-dismiss="modal" style="border-radius:10px;padding:8px 28px;font-weight:500;background:linear-gradient(135deg,#667eea,#764ba2);border:none;">确定</button>
                    </div>
                </div>
            </div>`;
        document.body.appendChild(modalEl);
        const modal = new bootstrap.Modal(modalEl);
        modalEl.addEventListener('hidden.bs.modal', () => {
            modal.dispose();
            modalEl.remove();
            resolve();
        });
        modal.show();
    });
}


function showConfirm(message, title = '确认') {
    return new Promise(resolve => {
        const modalEl = document.createElement('div');
        modalEl.className = 'modal fade';
        modalEl.tabIndex = -1;
        modalEl.innerHTML = `
            <div class="modal-dialog modal-dialog-centered">
                <div class="modal-content" style="border-radius:16px;border:none;box-shadow:0 20px 60px rgba(0,0,0,0.15);overflow:hidden;">
                    <div class="modal-header" style="background:linear-gradient(135deg,#f59e0b,#d97706);color:#fff;padding:18px 24px;border:none;">
                        <h5 class="modal-title" style="font-weight:600;font-size:1rem;"><i class="fas fa-question-circle me-2"></i>${title}</h5>
                        <button type="button" class="btn-close btn-close-white" data-bs-dismiss="modal" aria-label="Close"></button>
                    </div>
                    <div class="modal-body" style="padding:28px 24px;text-align:center;">
                        <p style="font-size:1rem;color:#444;margin:0;line-height:1.6;">${message}</p>
                    </div>
                    <div class="modal-footer" style="border-top:1px solid #f0f2f5;padding:16px 24px;background:#fafafa;display:flex;justify-content:center;gap:12px;">
                        <button type="button" class="btn btn-secondary" data-bs-dismiss="modal" style="border-radius:10px;padding:8px 24px;font-weight:500;">取消</button>
                        <button type="button" class="btn btn-primary modal-confirm-btn" style="border-radius:10px;padding:8px 24px;font-weight:500;background:linear-gradient(135deg,#ef476f,#d63060);border:none;">确认</button>
                    </div>
                </div>
            </div>`;
        document.body.appendChild(modalEl);
        const modal = new bootstrap.Modal(modalEl);
        modalEl.querySelector('.modal-confirm-btn').addEventListener('click', () => {
            modal.hide();
            resolve(true);
        });
        modalEl.addEventListener('hidden.bs.modal', () => {
            modal.dispose();
            modalEl.remove();
            resolve(false);
        });
        modal.show();
    });
}

function showPrompt(message, title = '请输入') {
    return new Promise(resolve => {
        const modalEl = document.createElement('div');
        modalEl.className = 'modal fade';
        modalEl.tabIndex = -1;
        modalEl.innerHTML = `
            <div class="modal-dialog modal-dialog-centered">
                <div class="modal-content" style="border-radius:16px;border:none;box-shadow:0 20px 60px rgba(0,0,0,0.15);overflow:hidden;">
                    <div class="modal-header" style="background:linear-gradient(135deg,#06d6a0,#059669);color:#fff;padding:18px 24px;border:none;">
                        <h5 class="modal-title" style="font-weight:600;font-size:1rem;"><i class="fas fa-edit me-2"></i>${title}</h5>
                        <button type="button" class="btn-close btn-close-white" data-bs-dismiss="modal" aria-label="Close"></button>
                    </div>
                    <div class="modal-body" style="padding:28px 24px;">
                        <p style="font-size:0.95rem;color:#666;margin-bottom:16px;">${message}</p>
                        <textarea class="form-control modal-prompt-input" rows="3" style="border-radius:10px;border:1.5px solid #e2e8f0;padding:12px;font-size:0.95rem;"></textarea>
                    </div>
                    <div class="modal-footer" style="border-top:1px solid #f0f2f5;padding:16px 24px;background:#fafafa;display:flex;justify-content:center;gap:12px;">
                        <button type="button" class="btn btn-secondary" data-bs-dismiss="modal" style="border-radius:10px;padding:8px 24px;font-weight:500;">取消</button>
                        <button type="button" class="btn btn-primary modal-prompt-ok-btn" style="border-radius:10px;padding:8px 24px;font-weight:500;background:linear-gradient(135deg,#06d6a0,#059669);border:none;">确定</button>
                    </div>
                </div>
            </div>`;
        document.body.appendChild(modalEl);
        const modal = new bootstrap.Modal(modalEl);
        modalEl.querySelector('.modal-prompt-ok-btn').addEventListener('click', () => {
            const val = modalEl.querySelector('.modal-prompt-input').value;
            modal.hide();
            resolve(val);
        });
        modalEl.addEventListener('hidden.bs.modal', () => {
            modal.dispose();
            modalEl.remove();
            resolve(null);
        });
        modal.show();
    });
}
