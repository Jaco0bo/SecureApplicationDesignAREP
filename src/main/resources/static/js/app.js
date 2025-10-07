const API = {
    register: '/api/auth/register',
    login: '/api/auth/login',
    users: '/api/users',
    publicPing: '/api/public/ping'
};

const $ = id => document.getElementById(id);

function setSessionInfo(text) {
    $('session-info').textContent = text;
}

function saveToken(token) {
    if (token) sessionStorage.setItem('jwt', token);
    else sessionStorage.removeItem('jwt');
    setSessionInfo(token ? `Authenticated — token length ${token.length}` : 'Not authenticated');
}

function getToken() {
    return sessionStorage.getItem('jwt');
}

async function safeFetch(url, options = {}) {
    // default timeout
    const TIMEOUT_MS = 10000;
    const controller = new AbortController();
    const signal = controller.signal;
    const timeout = setTimeout(() => controller.abort(), TIMEOUT_MS);

    const headers = options.headers ?? {};
    const token = getToken();
    if (token) headers['Authorization'] = `Bearer ${token}`;

    try {
        const resp = await fetch(url, {
            ...options,
            headers,
            signal,
            credentials: 'same-origin'
        });
        clearTimeout(timeout);
        const text = await resp.text();
        let body;
        try { body = JSON.parse(text); } catch (e) { body = text; }
        return { ok: resp.ok, status: resp.status, body };
    } catch (err) {
        clearTimeout(timeout);
        if (err.name === 'AbortError') {
            return { ok: false, status: 0, body: 'Request timed out' };
        }
        return { ok: false, status: 0, body: err.message || String(err) };
    }
}

async function registerUser() {
    const username = $('reg-username').value.trim();
    const email = $('reg-email').value.trim();
    const password = $('reg-password').value;
    if (!username || !email || !password) {
        alert('Please fill register fields');
        return;
    }
    const res = await safeFetch(API.register, {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ username, email, password })
    });
    $('result').textContent = JSON.stringify(res, null, 2);
}

async function loginUser() {
    const username = $('login-username').value.trim();
    const password = $('login-password').value;
    if (!username || !password) { alert('fill login'); return; }

    const res = await safeFetch(API.login, {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ username, password })
    });
    if (res.ok && res.body && res.body.token) {
        saveToken(res.body.token);
    } else {
        saveToken(null);
    }
    $('result').textContent = JSON.stringify(res, null, 2);
}

async function logout() {
    saveToken(null);
    $('result').textContent = 'Logged out';
}

async function getProtectedUsers() {
    const [usersRes, publicRes] = await Promise.all([
        safeFetch(API.users, { method: 'GET' }),
        safeFetch(API.publicPing, { method: 'GET' })
    ]);
    $('result').textContent = 'Users:\n' + JSON.stringify(usersRes, null, 2) +
        '\n\nPublic:\n' + JSON.stringify(publicRes, null, 2);
}

async function getPublic() {
    const r = await safeFetch(API.publicPing, { method: 'GET' });
    $('public-result').textContent = JSON.stringify(r, null, 2);
}

function init() {
    $('btn-register').addEventListener('click', registerUser);
    $('btn-login').addEventListener('click', loginUser);
    $('btn-logout').addEventListener('click', logout);
    $('btn-get-users').addEventListener('click', getProtectedUsers);
    $('btn-public').addEventListener('click', getPublic);

    const token = getToken();
    setSessionInfo(token ? `Authenticated — token length ${token.length}` : 'Not authenticated');
}

document.addEventListener('DOMContentLoaded', init);
