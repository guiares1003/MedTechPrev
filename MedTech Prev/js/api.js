/**
 * MedTechPrev - Camada Central de Comunicação com API Spring Boot & Sessão
 */
const API_BASE_URL = window.location.port === '8080'
    ? '/api'
    : `http://${window.location.hostname || '127.0.0.1'}:8080/api`;

const SESSION_KEY = 'medtechprev_session';

// ==================== GERENCIAMENTO DE SESSÃO ====================
function getSession() {
    try {
        const raw = localStorage.getItem(SESSION_KEY) || sessionStorage.getItem(SESSION_KEY);
        return raw ? JSON.parse(raw) : null;
    } catch {
        return null;
    }
}

function saveSession(authResponse, fallbackEmail = '', persist = true) {
    const session = {
        token: authResponse.token || '',
        id: authResponse.usuarioId || authResponse.id || null,
        name: authResponse.nome || authResponse.nomeCompleto || fallbackEmail.split('@')[0] || 'Operador TI',
        email: authResponse.email || fallbackEmail,
        matricula: authResponse.matricula || '',
        role: authResponse.cargo || authResponse.perfil || 'Suporte Técnico',
        sector: authResponse.setor || 'TI Hospitalar'
    };

    localStorage.removeItem(SESSION_KEY);
    sessionStorage.removeItem(SESSION_KEY);

    if (persist) {
        localStorage.setItem(SESSION_KEY, JSON.stringify(session));
    } else {
        sessionStorage.setItem(SESSION_KEY, JSON.stringify(session));
    }
    return session;
}

function logout() {
    localStorage.removeItem(SESSION_KEY);
    sessionStorage.removeItem(SESSION_KEY);
    window.location.href = 'login.html';
}

function requireAuth() {
    const session = getSession();
    if (!session) {
        window.location.href = 'login.html';
        return null;
    }
    hydrateUserSidebar(session);
    return session;
}

function hydrateUserSidebar(session) {
    const nameEl = document.getElementById('sidebarUserName');
    const roleEl = document.getElementById('sidebarUserRole');
    const avatarEl = document.getElementById('sidebarUserInitials');

    if (nameEl) nameEl.textContent = session.name;
    if (roleEl) roleEl.textContent = session.role;
    if (avatarEl) {
        const parts = session.name.trim().split(/\s+/);
        const initials = parts.length > 1
            ? `${parts[0][0]}${parts[parts.length - 1][0]}`.toUpperCase()
            : session.name.slice(0, 2).toUpperCase();
        avatarEl.textContent = initials;
    }
}

// ==================== CLIENTE HTTP (FETCH) ====================
async function apiFetch(endpoint, options = {}) {
    const session = getSession();
    const headers = {
        'Content-Type': 'application/json',
        ...(options.headers || {})
    };

    if (session && session.token) {
        headers['Authorization'] = `Bearer ${session.token}`;
    }

    let response;
    try {
        response = await fetch(`${API_BASE_URL}${endpoint}`, {
            ...options,
            headers
        });
    } catch {
        throw new Error('Não foi possível conectar ao servidor Spring Boot (porta 8080). Verifique se o backend está ativo.');
    }

    if (response.status === 204) {
        return null;
    }

    const contentType = response.headers.get('content-type') || '';
    const data = contentType.includes('application/json')
        ? await response.json()
        : await response.text();

    if (!response.ok) {
        let errorMsg = `Erro HTTP ${response.status}`;
        if (typeof data === 'object' && data !== null) {
            const fieldErrors = data.validationErrors || data.erros || data.errors || data.campos || data.detalhes;
            if (fieldErrors && typeof fieldErrors === 'object') {
                const details = Array.isArray(fieldErrors)
                    ? fieldErrors.map(e => e.defaultMessage || e.mensagem || JSON.stringify(e)).join(' | ')
                    : Object.values(fieldErrors).join(' | ');
                errorMsg = details || data.message || data.mensagem || errorMsg;
            } else if (data.message || data.mensagem || data.erro) {
                errorMsg = data.message || data.mensagem || data.erro;
            }
        } else if (typeof data === 'string' && data.trim()) {
            errorMsg = data;
        }
        console.error('Detalhes do erro da API:', data);
        throw new Error(errorMsg);
    }

    return data;
}

// ==================== ATUALIZAÇÃO GLOBAL DE BADGES DA SIDEBAR ====================
async function refreshGlobalNavBadges() {
    try {
        const [equipamentos, servicosAtivos] = await Promise.all([
            apiFetch('/equipamentos'),
            apiFetch('/servicos-checklist/ativos')
        ]);

        const eqList = Array.isArray(equipamentos) ? equipamentos : [];
        const svcList = Array.isArray(servicosAtivos) ? servicosAtivos : [];

        const pendentes = eqList.filter(e => {
            const st = (e.statusPreventiva || e.status || '').toLowerCase();
            return !st.includes('conclu');
        }).length;

        const badgeSvc = document.getElementById('serviceCountBadge');
        const badgeAsset = document.getElementById('navAssetCount');
        const badgePend = document.getElementById('navPendingCount');

        if (badgeSvc) badgeSvc.textContent = svcList.length;
        if (badgeAsset) badgeAsset.textContent = eqList.length;
        if (badgePend) badgePend.textContent = pendentes;

        return { equipamentos: eqList, servicosAtivos: svcList };
    } catch (err) {
        console.warn('Não foi possível sincronizar contadores globais:', err.message);
        return { equipamentos: [], servicosAtivos: [] };
    }
}

// ==================== DOWNLOAD DA PLANILHA EXCEL (.XLSX) ====================
async function downloadExcel() {
    try {
        showToast('Gerando planilha consolidada .XLSX no servidor...', 'info');
        const session = getSession();
        const headers = session && session.token ? { 'Authorization': `Bearer ${session.token}` } : {};

        let response;
        try {
            response = await fetch(`${API_BASE_URL}/relatorios/excel`, { headers });
        } catch {
            throw new Error('Servidor Spring Boot inacessível na porta 8080.');
        }

        if (!response.ok) {
            throw new Error(`Falha ao gerar a planilha Excel no backend (HTTP ${response.status}).`);
        }

        const disposition = response.headers.get('Content-Disposition') || '';
        const match = disposition.match(/filename="?([^"]+)"?/i);
        const dataHoje = new Date().toISOString().slice(0, 10);
        const filename = match ? match[1] : `MedTechPrev_Preventivas_${dataHoje}.xlsx`;

        const blob = await response.blob();
        const url = window.URL.createObjectURL(blob);
        const a = document.createElement('a');
        a.href = url;
        a.download = filename;
        document.body.appendChild(a);
        a.click();
        a.remove();
        window.URL.revokeObjectURL(url);

        updateSyncTimestamp();
        showToast('Planilha Excel baixada com sucesso!', 'success');
    } catch (err) {
        showToast(err.message, 'error');
    }
}

function updateSyncTimestamp() {
    const syncTimeEl = document.getElementById('lastSyncTime');
    const backupTimeEl = document.getElementById('lastBackupTime');
    const now = new Date().toLocaleTimeString('pt-BR');
    if (syncTimeEl) syncTimeEl.textContent = now;
    if (backupTimeEl) backupTimeEl.textContent = `Hoje às ${now}`;
}

// ==================== SIDEBAR RESPONSIVA (MOBILE DRAWER) ====================
function toggleSidebar() {
    const sidebar = document.getElementById('appSidebar');
    const backdrop = document.getElementById('sidebarBackdrop');
    if (!sidebar || !backdrop) return;

    const isClosed = sidebar.classList.contains('-translate-x-full');
    if (isClosed) {
        sidebar.classList.remove('-translate-x-full');
        backdrop.classList.remove('hidden');
    } else {
        sidebar.classList.add('-translate-x-full');
        backdrop.classList.add('hidden');
    }
}

// ==================== SISTEMA DE NOTIFICAÇÕES TOAST ====================
function showToast(message, type = 'info') {
    let container = document.getElementById('toastContainer');
    if (!container) {
        container = document.createElement('div');
        container.id = 'toastContainer';
        container.className = 'fixed bottom-5 right-5 z-50 flex flex-col gap-2 pointer-events-none max-w-md';
        document.body.appendChild(container);
    }

    const toast = document.createElement('div');
    let colors = 'bg-slate-800 border-slate-700 text-slate-200';
    let icon = 'info';

    if (type === 'success') {
        colors = 'bg-emerald-950/95 border-emerald-500/40 text-emerald-200';
        icon = 'check-circle-2';
    } else if (type === 'warning') {
        colors = 'bg-amber-950/95 border-amber-500/40 text-amber-200';
        icon = 'alert-triangle';
    } else if (type === 'error') {
        colors = 'bg-red-950/95 border-red-500/40 text-red-200';
        icon = 'x-circle';
    }

    toast.className = `flex items-center gap-3 px-4 py-3 rounded-xl border shadow-xl text-xs font-medium pointer-events-auto transform transition-all duration-300 translate-y-2 ${colors}`;
    toast.innerHTML = `
        <i data-lucide="${icon}" class="w-4 h-4 shrink-0"></i>
        <span>${message}</span>
    `;

    container.appendChild(toast);
    if (window.lucide) lucide.createIcons();

    setTimeout(() => {
        toast.classList.add('opacity-0', 'translate-y-4');
        setTimeout(() => toast.remove(), 300);
    }, 4500);
}