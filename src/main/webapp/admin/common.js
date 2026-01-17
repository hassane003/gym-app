// ...common helpers for admin UI
// compute base path (context) e.g. '/GYM_APP_war_exploded' or '' for root
(function(){
  var parts = window.location.pathname.split('/');
  // parts[0] is empty string because pathname starts with '/'
  window.APP_BASE_PATH = (parts.length>1 && parts[1]) ? ('/' + parts[1]) : '';
})();

// Loading spinner counter
let loadingCount = 0;

function showLoading() {
  loadingCount++;
  const spinner = document.getElementById('globalSpinner');
  if (spinner) spinner.style.display = 'flex';
}

function hideLoading() {
  loadingCount--;
  if (loadingCount <= 0) {
    loadingCount = 0;
    const spinner = document.getElementById('globalSpinner');
    if (spinner) spinner.style.display = 'none';
  }
}

function getAuthHeaders() {
  const token = localStorage.getItem('token');
  const headers = { 'Accept': 'application/json', 'Content-Type': 'application/json' };
  if (token) headers['Authorization'] = 'Bearer ' + token;
  return headers;
}

function setToken(token) {
  if (token) localStorage.setItem('token', token);
  else localStorage.removeItem('token');
}

function showMessage(msg) {
  const el = document.getElementById('message');
  if (!el) return;
  el.innerText = msg;
  setTimeout(()=>{ el.innerText = ''; }, 4000);
}

async function request(method, url, body, showSpinner = true) {
  if (showSpinner) showLoading();

  try {
    // normalize URL to include application base path
    if (!url) url = '';
    if (url.startsWith('/')) {
      url = window.APP_BASE_PATH + url;
    } else {
      // ensure there's a slash between base and relative path
      url = window.APP_BASE_PATH + (window.APP_BASE_PATH && url ? '/' + url : '/' + url);
    }

    // If this looks like an API call (admin/auth/members/... etc) ensure /api is present after app base
    const apiPrefixes = ['/admin','/auth','/members','/plans','/payments','/coaches','/courses','/subscriptions','/member-programs','/reservations','/waitlist','/programs','/checkins','/gamification','/body-measurements'];
    for (const p of apiPrefixes) {
      if (url.startsWith(window.APP_BASE_PATH + p)) {
        // insert /api after APP_BASE_PATH
        url = window.APP_BASE_PATH + '/api' + url.substring(window.APP_BASE_PATH.length);
        break;
      }
    }

    const headers = getAuthHeaders();
    const opts = { method, headers };
    if (body) opts.body = JSON.stringify(body);
    const res = await fetch(url, opts);
    if (!res.ok) {
      const text = await res.text();
      throw new Error(res.status + ' ' + text);
    }
    const ct = res.headers.get('content-type') || '';
    if (ct.includes('application/json')) return await res.json();
    const arr = await res.arrayBuffer();
    return arr;
  } finally {
    if (showSpinner) hideLoading();
  }
}

// Ensure the user is authenticated; if not, redirect to login
function ensureAuth() {
  const token = localStorage.getItem('token');
  if (!token) {
    // do not redirect if already on login page
    if (!window.location.pathname.endsWith('/admin/login.html')) {
      // redirect to login using base path
      window.location.href = window.APP_BASE_PATH + '/admin/login.html';
    }
    return false;
  }
  return true;
}

// Parse a JWT payload (no verification) to extract claims
function parseJwt(token) {
  try {
    const parts = token.split('.');
    if (parts.length !== 3) return null;
    const payload = parts[1];
    const json = atob(payload.replace(/-/g, '+').replace(/_/g, '/'));
    return JSON.parse(decodeURIComponent(escape(json)));
  } catch (e) {
    return null;
  }
}

function getCurrentUser() {
  const token = localStorage.getItem('token');
  if (!token) return null;
  const p = parseJwt(token);
  if (!p) return null;
  return { username: p.sub || p.username || null, role: p.role || p.roles || p.roles?.join?.(',') || null, claims: p };
}

// Return the role string (e.g. ROLE_ADMIN) or null
function getRole() {
  const u = getCurrentUser();
  if (!u) return null;
  // role may be a string or array
  if (!u.role) return null;
  if (Array.isArray(u.role)) return u.role[0];
  return u.role;
}

// Ensure the current user has one of the required roles (array or single string)
function ensureRole(required) {
  if (!ensureAuth()) return false;
  const role = getRole();
  if (!role) {
    // no role -> redirect to login
    window.location.href = window.APP_BASE_PATH + '/admin/login.html';
    return false;
  }
  let allowed = false;
  if (Array.isArray(required)) {
    allowed = required.includes(role);
  } else {
    allowed = (role === required);
  }
  if (!allowed) {
    // unauthorized -> redirect to login or show message
    alert('Accès refusé: rôle requis ' + (Array.isArray(required)? required.join(','):required) + ' (vous: '+role+')');
    window.location.href = window.APP_BASE_PATH + '/admin/login.html';
    return false;
  }
  return true;
}

function logout() {
  setToken(null);
  window.location.href = window.APP_BASE_PATH + '/admin/login.html';
}

// Call this from login page to perform login and store token
async function performLogin(username, password) {
  try {
    const data = await request('POST', '/auth/login', { username, password });
    if (data && data.token) {
      setToken(data.token);
      return getCurrentUser();
    }
    return null;
  } catch (e) {
    throw e;
  }
}
