/**
 * MoneyLux - Main JavaScript
 * Utilities: theme, toast, API helpers, formatters
 */

// ════════════════════════════════════════════════════════════
//  THEME (Dark / Light)
// ════════════════════════════════════════════════════════════

const THEME_KEY = 'moneylux-theme';

function apDungChuDe(chuDe) {
  document.documentElement.setAttribute('data-theme', chuDe);
  localStorage.setItem(THEME_KEY, chuDe);
  // Cập nhật tất cả icon chế độ (desktop + mobile drawer)
  document.querySelectorAll('#iconChuDe').forEach(icon => {
    icon.className = chuDe === 'dark' ? 'fas fa-sun' : 'fas fa-moon';
  });
}

function chuyenChuDe() {
  const current = document.documentElement.getAttribute('data-theme') || 'light';
  apDungChuDe(current === 'dark' ? 'light' : 'dark');
}

// Áp dụng theme khi tải trang
(function () {
  const saved = localStorage.getItem(THEME_KEY) || 'light';
  apDungChuDe(saved);
})();


// ════════════════════════════════════════════════════════════
//  JWT AUTO REFRESH
// ════════════════════════════════════════════════════════════

let jwtRefreshInterval = null;

async function lamMoiToken() {
  try {
    await fetch('/auth/refresh-token', {
      method: 'POST',
      credentials: 'same-origin',
      headers: { 'X-Requested-With': 'XMLHttpRequest' }
    });
  } catch (e) {
    // Không làm gián đoạn trải nghiệm người dùng khi refresh thất bại.
  }
}

function khoiDongLamMoiToken() {
  if (window.location.pathname.startsWith('/auth/')) return;
  if (jwtRefreshInterval) return;

  setTimeout(lamMoiToken, 15 * 1000);
  jwtRefreshInterval = setInterval(lamMoiToken, 10 * 60 * 1000);

  document.addEventListener('visibilitychange', () => {
    if (document.visibilityState === 'visible') {
      lamMoiToken();
    }
  });
}

if (document.readyState === 'loading') {
  document.addEventListener('DOMContentLoaded', khoiDongLamMoiToken);
} else {
  khoiDongLamMoiToken();
}


// ════════════════════════════════════════════════════════════
//  TOAST NOTIFICATIONS
// ════════════════════════════════════════════════════════════

function hienThiThongBao(noiDung, loai = 'info', thoiGian = 3500) {
  let container = document.getElementById('toastContainer');
  if (!container) {
    container = document.createElement('div');
    container.id = 'toastContainer';
    container.className = 'toast-container-luxury';
    document.body.appendChild(container);
  }

  const icons = { success: '✅', error: '❌', warning: '⚠️', info: 'ℹ️' };
  const toast = document.createElement('div');
  toast.className = `toast-luxury ${loai}`;
  toast.innerHTML = `
    <span style="font-size:1.1rem;flex-shrink:0">${icons[loai] || icons.info}</span>
    <div style="flex:1;font-size:0.875rem;color:var(--mau-chu)">${noiDung}</div>
    <button onclick="this.closest('.toast-luxury').remove()"
            style="background:none;border:none;color:var(--mau-chu-mo);cursor:pointer;font-size:1rem;flex-shrink:0;padding:0">×</button>
  `;
  container.appendChild(toast);

  setTimeout(() => {
    toast.classList.add('hiding');
    setTimeout(() => toast.remove(), 350);
  }, thoiGian);
}


// ════════════════════════════════════════════════════════════
//  CONFIRM DIALOG
// ════════════════════════════════════════════════════════════

function xacNhanXoa(tieuDe, noiDung, callback) {
  const modal = document.createElement('div');
  modal.style.cssText = `
    position:fixed;inset:0;z-index:9999;display:flex;align-items:center;justify-content:center;
    background:rgba(15,23,42,0.6);backdrop-filter:blur(4px);padding:1rem;
  `;
  modal.innerHTML = `
    <div style="background:var(--mau-nen);border-radius:16px;padding:2rem;max-width:380px;width:100%;
                box-shadow:0 25px 60px rgba(0,0,0,0.3);border:1px solid var(--mau-vien)">
      <div style="text-align:center;margin-bottom:1.25rem">
        <div style="width:56px;height:56px;background:rgba(220,38,38,0.1);border-radius:14px;
                    display:flex;align-items:center;justify-content:center;margin:0 auto 1rem;font-size:1.5rem">⚠️</div>
        <h5 style="font-weight:700;margin:0 0 0.5rem;color:var(--mau-chu)">${tieuDe}</h5>
        <p style="color:var(--mau-chu-phu);font-size:0.9rem;margin:0">${noiDung}</p>
      </div>
      <div style="display:flex;gap:0.75rem">
        <button id="btnHuy" style="flex:1;padding:0.75rem;border:2px solid var(--mau-vien);border-radius:8px;
                background:transparent;color:var(--mau-chu);font-weight:600;cursor:pointer">Hủy</button>
        <button id="btnXacNhan" style="flex:1;padding:0.75rem;border:none;border-radius:8px;
                background:linear-gradient(135deg,#dc2626,#ef4444);color:white;font-weight:600;cursor:pointer">Xóa</button>
      </div>
    </div>
  `;
  document.body.appendChild(modal);

  modal.querySelector('#btnHuy').onclick = () => modal.remove();
  modal.querySelector('#btnXacNhan').onclick = () => { modal.remove(); callback(); };
  modal.onclick = (e) => { if (e.target === modal) modal.remove(); };
}


// ════════════════════════════════════════════════════════════
//  LOADING OVERLAY
// ════════════════════════════════════════════════════════════

let loadingEl = null;

function hienLoading(thongBao = 'Đang xử lý...') {
  if (loadingEl) return;
  loadingEl = document.createElement('div');
  loadingEl.className = 'loading-overlay';
  loadingEl.innerHTML = `
    <div class="loading-box">
      <div class="spinner-luxury" style="width:36px;height:36px;border-width:3px;margin:0 auto 1rem"></div>
      <p style="color:var(--mau-chu-phu);margin:0;font-size:0.9rem">${thongBao}</p>
    </div>
  `;
  document.body.appendChild(loadingEl);
}

function anLoading() {
  if (loadingEl) { loadingEl.remove(); loadingEl = null; }
}


// ════════════════════════════════════════════════════════════
//  API HELPER
// ════════════════════════════════════════════════════════════

async function goiAPI(url, options = {}) {
  const defaultOptions = {
    headers: { 'Content-Type': 'application/json', 'X-Requested-With': 'XMLHttpRequest' },
    credentials: 'same-origin',
  };
  const merged = { ...defaultOptions, ...options };
  if (merged.body && typeof merged.body === 'object') {
    merged.body = JSON.stringify(merged.body);
  }

  const res = await fetch(url, merged);

  // Xử lý redirect khi chưa đăng nhập
  if (res.status === 401) {
    const data = await res.json().catch(() => ({}));
    if (data.chuyenHuong) window.location.href = data.chuyenHuong;
    throw new Error(data.loi || 'Phiên đăng nhập hết hạn');
  }

  if (!res.ok) {
    const data = await res.json().catch(() => ({}));
    throw new Error(data.loi || `Lỗi ${res.status}`);
  }

  const contentType = res.headers.get('content-type');
  if (contentType && contentType.includes('application/json')) {
    return res.json();
  }
  return null;
}


// ════════════════════════════════════════════════════════════
//  FORMATTERS
// ════════════════════════════════════════════════════════════

function dinhDangTien(soTien, donVi = 'VND') {
  if (soTien == null || isNaN(soTien)) return '0 ₫';
  return new Intl.NumberFormat('vi-VN', {
    style: 'currency',
    currency: donVi,
    maximumFractionDigits: 0
  }).format(soTien);
}

function dinhDangNgay(ngay) {
  if (!ngay) return '';
  const d = new Date(ngay);
  return new Intl.DateTimeFormat('vi-VN', { day: '2-digit', month: '2-digit', year: 'numeric' }).format(d);
}

function dinhDangNgayNgan(ngay) {
  if (!ngay) return '';
  const d = new Date(ngay);
  return new Intl.DateTimeFormat('vi-VN', { day: '2-digit', month: '2-digit' }).format(d);
}

function tinhSoNgayConLai(denNgay) {
  const today = new Date();
  today.setHours(0, 0, 0, 0);
  const end = new Date(denNgay);
  end.setHours(0, 0, 0, 0);
  const diff = Math.ceil((end - today) / (1000 * 60 * 60 * 24));
  return diff;
}

function dinhDangSoNho(so) {
  if (so >= 1_000_000_000) return (so / 1_000_000_000).toFixed(1) + ' tỷ';
  if (so >= 1_000_000) return (so / 1_000_000).toFixed(1) + ' tr';
  if (so >= 1_000) return (so / 1_000).toFixed(0) + 'k';
  return so.toLocaleString('vi-VN');
}


// ════════════════════════════════════════════════════════════
//  ACTIVE NAV LINK
// ════════════════════════════════════════════════════════════

(function () {
  const path = window.location.pathname;
  document.querySelectorAll('.nav-link[data-page]').forEach(link => {
    const page = link.getAttribute('data-page');
    if (path.startsWith('/' + page) || (page === 'dashboard' && (path === '/' || path === '/dashboard'))) {
      link.classList.add('active');
    }
  });
})();


// ════════════════════════════════════════════════════════════
//  FORM HELPERS
// ════════════════════════════════════════════════════════════

function layGiaTriForm(formEl) {
  const data = {};
  const inputs = formEl.querySelectorAll('input, select, textarea');
  inputs.forEach(input => {
    if (!input.name) return;
    if (input.type === 'checkbox') {
      data[input.name] = input.checked;
    } else if (input.type === 'number') {
      data[input.name] = input.value ? Number(input.value) : null;
    } else {
      data[input.name] = input.value || null;
    }
  });
  return data;
}

function datGiaTriForm(formEl, data) {
  Object.keys(data).forEach(key => {
    const input = formEl.querySelector(`[name="${key}"]`);
    if (input && data[key] != null) {
      input.value = data[key];
    }
  });
}

function datNgayHomNay(inputId) {
  const el = document.getElementById(inputId);
  if (el) el.value = new Date().toISOString().split('T')[0];
}


// ════════════════════════════════════════════════════════════
//  TAG INPUT
// ════════════════════════════════════════════════════════════

class TagInput {
  constructor(containerId, inputId) {
    this.container = document.getElementById(containerId);
    this.input = document.getElementById(inputId);
    this.tags = [];
    if (this.input) this._bindEvents();
  }

  _bindEvents() {
    this.input.addEventListener('keydown', (e) => {
      if (e.key === 'Enter' || e.key === ',') {
        e.preventDefault();
        this.themTag(this.input.value.trim());
        this.input.value = '';
      }
    });
  }

  themTag(tag) {
    if (!tag || this.tags.includes(tag)) return;
    this.tags.push(tag);
    this._render();
  }

  xoaTag(tag) {
    this.tags = this.tags.filter(t => t !== tag);
    this._render();
  }

  _render() {
    const tagArea = this.container.querySelector('.tag-area');
    if (!tagArea) return;
    tagArea.innerHTML = this.tags.map(t => `
      <span class="tag-pill">
        ${t}
        <button type="button" onclick="tagInput.xoaTag('${t}')"
                style="background:none;border:none;color:inherit;cursor:pointer;padding:0;font-size:0.9em">×</button>
      </span>
    `).join('');
  }

  layGiaTri() { return this.tags; }
  datGiaTri(tags) { this.tags = tags || []; this._render(); }
}


// ════════════════════════════════════════════════════════════
//  GLOBAL EXPORTS
// ════════════════════════════════════════════════════════════

window.ML = {
  apDungChuDe,
  chuyenChuDe,
  hienThiThongBao,
  xacNhanXoa,
  hienLoading,
  anLoading,
  goiAPI,
  dinhDangTien,
  dinhDangNgay,
  dinhDangNgayNgan,
  tinhSoNgayConLai,
  dinhDangSoNho,
  layGiaTriForm,
  datGiaTriForm,
  datNgayHomNay,
  TagInput,
};

// Backward compat aliases
window.apDungChuDe = apDungChuDe;
window.chuyenChuDe = chuyenChuDe;
window.hienThiThongBao = hienThiThongBao;
window.xacNhanXoa = xacNhanXoa;


// ════════════════════════════════════════════════════════════
//  MOBILE DRAWER
// ════════════════════════════════════════════════════════════

function moDrawer() {
  const drawer = document.getElementById('mobileDrawer');
  const overlay = document.getElementById('drawerOverlay');
  if (!drawer) return;
  overlay.classList.add('show');
  drawer.classList.add('show');
  document.body.style.overflow = 'hidden';
}

function dongDrawer() {
  const drawer = document.getElementById('mobileDrawer');
  const overlay = document.getElementById('drawerOverlay');
  if (!drawer) return;
  drawer.classList.remove('show');
  overlay.classList.remove('show');
  document.body.style.overflow = '';
}

// Swipe down để đóng drawer
(function () {
  let startY = 0;
  document.addEventListener('touchstart', e => {
    const drawer = document.getElementById('mobileDrawer');
    if (drawer && drawer.classList.contains('show')) {
      startY = e.touches[0].clientY;
    }
  }, { passive: true });

  document.addEventListener('touchend', e => {
    const drawer = document.getElementById('mobileDrawer');
    if (drawer && drawer.classList.contains('show')) {
      const diff = e.changedTouches[0].clientY - startY;
      if (diff > 60) dongDrawer();
    }
  }, { passive: true });
})();

window.moDrawer = moDrawer;
window.dongDrawer = dongDrawer;
