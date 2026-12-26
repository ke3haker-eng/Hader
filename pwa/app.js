(() => {
  'use strict';

  const STORAGE_KEY = 'hader_official_pwa_v2';
  const CFG_KEY = 'hader_pwa_custom_cfg';
  const AR_DAYS = ['الأحد', 'الاثنين', 'الثلاثاء', 'الأربعاء', 'الخميس', 'الجمعة', 'السبت'];

  // Crisp inline Material-style SVG icons (zero emojis)
  const SVG = {
    home: '<svg class="svg-icon" viewBox="0 0 24 24" fill="currentColor"><path d="M10 20v-6h4v6h5v-8h3L12 3 2 12h3v8z"/></svg>',
    qr: '<svg class="svg-icon" viewBox="0 0 24 24" fill="currentColor"><path d="M3 11h8V3H3v8zm2-6h4v4H5V5zm8-2v8h8V3h-8zm6 6h-4V5h4v4zM3 21h8v-8H3v8zm2-6h4v4H5v-4zm13-2h-2v3h-3v2h3v3h2v-3h3v-2h-3v-3z"/></svg>',
    people: '<svg class="svg-icon" viewBox="0 0 24 24" fill="currentColor"><path d="M16 11c1.66 0 2.99-1.34 2.99-3S17.66 5 16 5s-3 1.34-3 3 1.34 3 3 3zm-8 0c1.66 0 2.99-1.34 2.99-3S9.66 5 8 5 5 6.34 5 8s1.34 3 3 3zm0 2c-2.33 0-7 1.17-7 3.5V19h14v-2.5c0-2.33-4.67-3.5-7-3.5zm8 0c-.29 0-.62.02-.97.05 1.16.84 1.97 1.97 1.97 3.45V19h6v-2.5c0-2.33-4.67-3.5-7-3.5z"/></svg>',
    report: '<svg class="svg-icon" viewBox="0 0 24 24" fill="currentColor"><path d="M19 3H5c-1.1 0-2 .9-2 2v14c0 1.1.9 2 2 2h14c1.1 0 2-.9 2-2V5c0-1.1-.9-2-2-2zM9 17H7v-7h2v7zm4 0h-2V7h2v10zm4 0h-2v-4h2v4z"/></svg>',
    settings: '<svg class="svg-icon" viewBox="0 0 24 24" fill="currentColor"><path d="M19.14 12.94c.04-.3.06-.61.06-.94s-.02-.64-.07-.94l2.03-1.58a.5.5 0 0 0 .12-.61l-1.92-3.32a.5.5 0 0 0-.59-.22l-2.39.96a7.04 7.04 0 0 0-1.62-.94l-.36-2.54a.49.49 0 0 0-.48-.41h-3.84a.49.49 0 0 0-.48.41l-.36 2.54c-.59.24-1.13.57-1.62.94l-2.39-.96a.5.5 0 0 0-.59.22L2.74 8.87a.5.5 0 0 0 .12.61l2.03 1.58c-.05.3-.07.62-.07.94s.02.64.07.94l-2.03 1.58a.5.5 0 0 0-.12.61l1.92 3.32c.12.22.37.3.59.22l2.39-.96c.5.38 1.03.7 1.62.94l.36 2.54c.05.24.24.41.48.41h3.84c.24 0 .44-.17.48-.41l.36-2.54c.59-.24 1.13-.56 1.62-.94l2.39.96c.22.08.47 0 .59-.22l1.92-3.32a.5.5 0 0 0-.12-.61l-2.01-1.58zM12 15.6A3.6 3.6 0 1 1 12 8.4a3.6 3.6 0 0 1 0 7.2z"/></svg>',
    sync: '<svg class="svg-icon svg-sm" viewBox="0 0 24 24" fill="currentColor"><path d="M12 4V1L8 5l4 4V6c3.31 0 6 2.69 6 6 0 1.01-.25 1.97-.7 2.8l1.46 1.46A7.93 7.93 0 0 0 20 12c0-4.42-3.58-8-8-8zm0 14c-3.31 0-6-2.69-6-6 0-1.01.25-1.97.7-2.8L5.24 7.74A7.93 7.93 0 0 0 4 12c0 4.42 3.58 8 8 8v3l4-4-4-4v3z"/></svg>',
    check: '<svg class="svg-icon svg-sm" viewBox="0 0 24 24" fill="currentColor"><path d="M12 2a10 10 0 1 0 10 10A10 10 0 0 0 12 2zm-2 15-5-5 1.41-1.41L10 14.17l7.59-7.59L19 8l-9 9z"/></svg>',
    trash: '<svg class="svg-icon svg-sm" viewBox="0 0 24 24" fill="currentColor"><path d="M6 19a2 2 0 0 0 2 2h8a2 2 0 0 0 2-2V7H6v12zM19 4h-3.5l-1-1h-5l-1 1H5v2h14V4z"/></svg>',
    download: '<svg class="svg-icon svg-sm" viewBox="0 0 24 24" fill="currentColor"><path d="M5 20h14v-2H5v2zM19 9h-4V3H9v6H5l7 7 7-7z"/></svg>',
    trophy: '<svg class="svg-icon svg-sm" viewBox="0 0 24 24" fill="#d97706"><path d="M19 5h-2V3H7v2H5c-1.1 0-2 .9-2 2v1c0 2.55 1.92 4.63 4.39 4.94A5.01 5.01 0 0 0 11 15.9V19H7v2h10v-2h-4v-3.1a5.01 5.01 0 0 0 3.61-2.96C19.08 12.63 21 10.55 21 8V7c0-1.1-.9-2-2-2zM5 8V7h2v3.82C5.84 10.4 5 9.3 5 8zm14 0c0 1.3-.84 2.4-2 2.82V7h2v1z"/></svg>',
    logout: '<svg class="svg-icon svg-sm" viewBox="0 0 24 24" fill="currentColor"><path d="M17 7l-1.41 1.41L18.17 11H8v2h10.17l-2.58 2.58L17 17l5-5zM4 5h8V3H4c-1.1 0-2 .9-2 2v14c0 1.1.9 2 2 2h8v-2H4V5z"/></svg>',
    chevDown: '<svg class="svg-icon svg-sm" viewBox="0 0 24 24" fill="currentColor"><path d="M7.41 8.59 12 13.17l4.59-4.58L18 10l-6 6-6-6 1.41-1.41z"/></svg>',
    chevUp: '<svg class="svg-icon svg-sm" viewBox="0 0 24 24" fill="currentColor"><path d="M7.41 15.41 12 10.83l4.59 4.58L18 14l-6-6-6 6z"/></svg>',
    plus: '<svg class="svg-icon svg-sm" viewBox="0 0 24 24" fill="currentColor"><path d="M19 13h-6v6h-2v-6H5v-2h6V5h2v6h6v2z"/></svg>',
    user: '<svg class="svg-icon svg-sm" viewBox="0 0 24 24" fill="currentColor"><path d="M12 12a4 4 0 1 0-4-4 4 4 0 0 0 4 4zm0 2c-2.67 0-8 1.34-8 4v2h16v-2c0-2.66-5.33-4-8-4z"/></svg>'
  };

  const defaultState = () => ({
    session: null, // null | { role: 'OWNER'|'SUPERVISOR'|'MEMBER', user: {...} }
    loginRole: 'MEMBER',
    loginError: '',
    tab: 'dashboard',
    search: '',
    filter: 'REGISTERED',
    expandedDays: {},
    campaign: {
      id: 'default-campaign',
      name: 'حاضر',
      member_label: 'الطلاب',
      owner_email: '',
      start_time_hhmm: '08:00',
      end_time_hhmm: '09:00',
      grace_minutes: 10
    },
    people: [],
    attendance: [],
    users: [],
    pendingAttendance: [],
    pendingPeople: []
  });

  function loadState() {
    try {
      const raw = localStorage.getItem(STORAGE_KEY);
      return raw ? { ...defaultState(), ...JSON.parse(raw) } : defaultState();
    } catch {
      return defaultState();
    }
  }

  let state = loadState();
  let qrScanner = null;
  let lastScanAt = 0;
  let selectionMode = false;
  let selectedPersonIds = new Set();
  let detailPersonId = null;

  function sessionDurationHours() {
    try {
      const sp = (state.campaign.start_time_hhmm || '08:00').split(':');
      const ep = (state.campaign.end_time_hhmm || '09:00').split(':');
      const sMin = (parseInt(sp[0] || '8', 10) * 60) + parseInt(sp[1] || '0', 10);
      const eMin = (parseInt(ep[0] || '9', 10) * 60) + parseInt(ep[1] || '0', 10);
      const diff = eMin > sMin ? (eMin - sMin) : 60;
      return diff / 60;
    } catch { return 1; }
  }

  async function deletePeopleList(targets) {
    if (!targets || targets.length === 0) return;
    const msg = targets.length === 1
      ? `هل أنت متأكد من حذف «${fullNameOf(targets[0])}» (${targets[0].qr_code}) نهائياً من التطبيق والسحابة؟`
      : `هل أنت متأكد من حذف عدد ${targets.length} من الطلاب نهائياً من التطبيق والسحابة؟ لا يمكن التراجع عن ذلك.`;
    if (!confirm(msg)) return;

    const idSet = new Set(targets.map((p) => p.id));
    state.people = state.people.filter((p) => !idSet.has(p.id));
    state.pendingPeople = state.pendingPeople.filter((p) => !idSet.has(p.id));
    state.attendance = state.attendance.filter((a) => !idSet.has(a.person_id));
    state.pendingAttendance = state.pendingAttendance.filter((a) => !idSet.has(a.person_id));
    targets.forEach((t) => selectedPersonIds.delete(t.id));
    if (selectedPersonIds.size === 0) selectionMode = false;
    if (detailPersonId && idSet.has(detailPersonId)) detailPersonId = null;
    saveState();
    render();

    if (navigator.onLine && getConfig().ready) {
      let errCount = 0;
      for (const p of targets) {
        try {
          await sbFetch(`people?qr_code=eq.${encodeURIComponent(p.qr_code)}`, { method: 'DELETE' });
        } catch {
          errCount++;
        }
      }
      if (errCount > 0) {
        toast(`تم الحذف محلياً، وتعذّر حذف ${errCount} من السحابة`);
      } else {
        toast(targets.length === 1 ? `تم حذف ${fullNameOf(targets[0])} نهائياً` : `تم حذف ${targets.length} طالب نهائياً`);
      }
    } else {
      toast(`تم حذف ${targets.length} طالب محلياً`);
    }
  }

  function saveState() {
    localStorage.setItem(STORAGE_KEY, JSON.stringify(state));
  }

  function getConfig() {
    const injected = window.HADER_CONFIG || {};
    let custom = {};
    try { custom = JSON.parse(localStorage.getItem(CFG_KEY) || '{}'); } catch {}
    const url = (custom.SUPABASE_URL || injected.SUPABASE_URL || '').trim().replace(/\/+$/, '');
    const key = (custom.SUPABASE_ANON_KEY || injected.SUPABASE_ANON_KEY || '').trim();
    return { url, key, ready: url.startsWith('http') && key.length > 10 };
  }

  function todayStr() {
    const d = new Date();
    return `${d.getFullYear()}-${String(d.getMonth() + 1).padStart(2, '0')}-${String(d.getDate()).padStart(2, '0')}`;
  }

  function dayWithArabic(dateStr) {
    const d = new Date(`${dateStr}T12:00:00`);
    if (isNaN(d.getTime())) return dateStr;
    return `${AR_DAYS[d.getDay()]} - ${dateStr}`;
  }

  function fmtTime(val) {
    const d = new Date(val);
    if (isNaN(d.getTime())) return '';
    return d.toLocaleTimeString('ar-EG', { hour: '2-digit', minute: '2-digit' });
  }

  function uuid() {
    return (crypto && crypto.randomUUID)
      ? crypto.randomUUID()
      : 'id-' + Math.random().toString(36).slice(2) + '-' + Date.now();
  }

  function toast(msg) {
    const el = document.getElementById('toast');
    el.textContent = msg;
    el.classList.remove('hidden');
    clearTimeout(toast._t);
    toast._t = setTimeout(() => el.classList.add('hidden'), 3200);
  }

  function esc(str) {
    return String(str ?? '')
      .replace(/&/g, '&amp;')
      .replace(/</g, '&lt;')
      .replace(/>/g, '&gt;')
      .replace(/"/g, '&quot;');
  }

  function copyText(text) {
    if (navigator.clipboard && navigator.clipboard.writeText) {
      navigator.clipboard.writeText(text).then(() => toast('تم نسخ الرمز: ' + text)).catch(() => toast(text));
    } else {
      const ta = document.createElement('textarea');
      ta.value = text;
      document.body.appendChild(ta);
      ta.select();
      try { document.execCommand('copy'); toast('تم نسخ الرمز: ' + text); } catch { toast(text); }
      document.body.removeChild(ta);
    }
  }

  function normalizeArabic(s) {
    return String(s || '')
      .trim()
      .toLowerCase()
      .replace(/[\u064B-\u065F\u0670\u0640]/g, '')
      .replace(/[أإآٱ]/g, 'ا')
      .replace(/ة/g, 'ه')
      .replace(/ى/g, 'ي')
      .replace(/ؤ/g, 'و')
      .replace(/ئ/g, 'ي')
      .replace(/\s+/g, ' ')
      .replace(/\bعبد\s+/g, 'عبد')
      .replace(/\bابو\s+/g, 'ابو');
  }

  function printCardsHtml(title, items) {
    const w = window.open('', '_blank');
    if (!w) { toast('اسمح بالنوافذ المنبثقة للطباعة'); return; }
    const cards = items.map((it) => `
      <div style="border:1.5px solid #0f766e;border-radius:12px;padding:14px;text-align:center;page-break-inside:avoid;background:#fff;">
        <div style="font-size:11px;color:#0f766e;font-weight:700;margin-bottom:4px;">${esc(state.campaign.name || 'رجال الفجر')}</div>
        <div style="font-size:16px;font-weight:800;color:#064e3b;margin-bottom:6px;">${esc(it.name)}</div>
        <div style="font-size:11px;color:#64748b;margin-bottom:6px;">${esc(it.role || 'طالب')}</div>
        <div style="display:inline-block;padding:6px 12px;background:#f0fdfa;border:1px solid #0f766e;border-radius:8px;font-family:monospace;font-weight:700;font-size:14px;color:#064e3b;">${esc(it.code)}</div>
      </div>
    `).join('');
    w.document.write(`<!DOCTYPE html><html dir="rtl" lang="ar"><head><meta charset="utf-8"><title>${esc(title)}</title>
      <style>body{font-family:system-ui,sans-serif;padding:16px;background:#f8fafc;} .grid{display:grid;grid-template-columns:repeat(2,1fr);gap:12px;} @media print{body{background:#fff;padding:0;}}</style>
      </head><body><h2 style="text-align:center;color:#064e3b;">${esc(title)}</h2><div class="grid">${cards}</div>
      <script>window.onload=()=>window.print();</script></body></html>`);
    w.document.close();
  }

  function fullNameOf(p) {
    const n = [p.first_name, p.father_name, p.family_name].filter(Boolean).join(' ').trim();
    return n || `بطاقة جاهزة (${p.qr_code})`;
  }

  function badgeForXp(xp) {
    if (xp >= 300) return 'سفير الالتزام';
    if (xp >= 150) return 'مبادر متميز';
    if (xp >= 60) return 'منضبط';
    return 'بداية موفقة';
  }

  function recomputeXpLocally(personId) {
    const xp = state.attendance
      .filter((a) => a.person_id === personId)
      .reduce((acc, a) => acc + (a.status === 'ON_TIME' ? 15 : 8), 0);
    const p = state.people.find((x) => x.id === personId);
    if (p) p.xp_points = xp;
    if (state.session?.role === 'MEMBER' && state.session.user?.id === personId) {
      state.session.user.xp_points = xp;
    }
    return xp;
  }

  function evaluateStatus(startHhmm, graceMin) {
    const now = new Date();
    const parts = (startHhmm || '08:00').split(':');
    const target = new Date();
    target.setHours(parseInt(parts[0] || '8', 10), parseInt(parts[1] || '0', 10), 0, 0);
    const diff = Math.floor((now.getTime() - target.getTime()) / 60000);
    return diff <= (Number(graceMin) || 0)
      ? { status: 'ON_TIME', lateMinutes: 0 }
      : { status: 'LATE', lateMinutes: Math.max(1, diff) };
  }

  async function sbFetch(path, options = {}) {
    const cfg = getConfig();
    if (!cfg.ready) throw new Error('إعدادات Supabase غير مضبوطة في نسخة الويب');
    const headers = {
      apikey: cfg.key,
      'Content-Type': 'application/json',
      ...(options.headers || {})
    };
    // مفاتيح sb_publishable_ الجديدة ليست JWT، إرسالها في Authorization يسبب HTTP 401
    if (cfg.key.startsWith('eyJ')) {
      headers.Authorization = `Bearer ${cfg.key}`;
    }
    const resp = await fetch(`${cfg.url}/rest/v1/${path}`, {
      ...options,
      headers
    });
    if (!resp.ok) {
      let body = '';
      try { body = (await resp.text()).replace(/\s+/g, ' ').slice(0, 140); } catch {}
      throw new Error(`HTTP ${resp.status}${body ? `: ${body}` : ''}`);
    }
    return resp;
  }

  let lastSyncError = '';
  let isSyncing = false;

  async function syncAll(silent = false, campaignIdOverride = null, ownerEmailLookup = null) {
    const cfg = getConfig();
    if (!cfg.ready) {
      lastSyncError = 'أضف رابط ومفتاح Supabase في الإعدادات أولاً';
      if (!silent) toast(lastSyncError);
      return false;
    }
    if (isSyncing) return false;
    isSyncing = true;
    try {
      lastSyncError = '';
      if (state.pendingPeople.length > 0) {
        await sbFetch('people?on_conflict=qr_code', {
          method: 'POST',
          headers: { Prefer: 'resolution=merge-duplicates,return=minimal' },
          body: JSON.stringify(state.pendingPeople)
        });
        state.pendingPeople = [];
      }
      if (state.pendingAttendance.length > 0) {
        await sbFetch('attendance_records?on_conflict=person_id,attendance_date', {
          method: 'POST',
          headers: { Prefer: 'resolution=ignore-duplicates,return=minimal' },
          body: JSON.stringify(state.pendingAttendance)
        });
        state.pendingAttendance = [];
      }

      let foundCamp = null;
      if (ownerEmailLookup) {
        const eRes = await sbFetch(`campaigns?owner_email=ilike.${encodeURIComponent(ownerEmailLookup)}&select=*&limit=1`);
        const eCamps = await eRes.json();
        if (Array.isArray(eCamps) && eCamps[0]) foundCamp = eCamps[0];
      }
      if (!foundCamp && campaignIdOverride) {
        const cRes = await sbFetch(`campaigns?id=eq.${encodeURIComponent(campaignIdOverride)}&select=*&limit=1`);
        const cCamps = await cRes.json();
        if (Array.isArray(cCamps) && cCamps[0]) foundCamp = cCamps[0];
      }
      if (!foundCamp) {
        const campRes = await sbFetch('campaigns?select=*&limit=1');
        const camps = await campRes.json();
        if (Array.isArray(camps) && camps[0]) foundCamp = camps[0];
      }
      if (foundCamp) state.campaign = foundCamp;

      const cid = campaignIdOverride || state.campaign.id || 'default-campaign';
      const [pRes, uRes, aRes] = await Promise.all([
        sbFetch(`people?campaign_id=eq.${encodeURIComponent(cid)}&select=*`),
        sbFetch(`app_users?campaign_id=eq.${encodeURIComponent(cid)}&select=*`),
        sbFetch(`attendance_records?campaign_id=eq.${encodeURIComponent(cid)}&select=*`)
      ]);
      state.people = await pRes.json();
      state.users = await uRes.json();
      state.attendance = await aRes.json();

      // Refresh active session object from latest cloud pull
      if (state.session?.role === 'SUPERVISOR') {
        const fresh = state.users.find((u) => u.id === state.session.user.id);
        if (fresh) state.session.user = fresh;
      } else if (state.session?.role === 'MEMBER') {
        const fresh = state.people.find((p) => p.id === state.session.user.id);
        if (fresh) state.session.user = fresh;
      }

      saveState();
      // لا تُعد رسم الشاشة أثناء كتابة المستخدم داخل حقل نصي حتى لا يضيع ما يكتبه
      const ae = document.activeElement;
      const isTyping = ae && (ae.tagName === 'INPUT' || ae.tagName === 'TEXTAREA' || ae.tagName === 'SELECT');
      if (!silent || !isTyping) render();
      if (!silent) toast(`تمت المزامنة: ${state.people.length} عضو، ${state.users.length} مستخدم`);
      return true;
    } catch (err) {
      lastSyncError = err?.message || 'تعذّر الاتصال بالسحابة';
      if (!silent) toast(`فشلت المزامنة: ${lastSyncError}`);
      return false;
    } finally {
      isSyncing = false;
    }
  }

  function recordAttendance(person, method = 'MANUAL') {
    const today = todayStr();
    const exists = state.attendance.find((a) => a.person_id === person.id && a.attendance_date === today);
    if (exists) {
      toast(`${fullNameOf(person)} مسجّل حضوره بالفعل اليوم الساعة ${fmtTime(exists.check_in_time)}`);
      showScanBanner(fullNameOf(person), `مسجّل مسبقاً اليوم • الساعة ${fmtTime(exists.check_in_time)}`, 'dup');
      return;
    }
    const { status, lateMinutes } = evaluateStatus(state.campaign.start_time_hhmm, state.campaign.grace_minutes);
    const rec = {
      id: uuid(),
      campaign_id: state.campaign.id || 'default-campaign',
      person_id: person.id,
      person_name_snapshot: fullNameOf(person),
      attendance_date: today,
      check_in_time: new Date().toISOString(),
      status,
      late_minutes: lateMinutes,
      method,
      recorded_by_user_id: state.session?.user?.id || 'owner-1',
      recorded_by_name: state.session?.user?.full_name || 'المالك الرئيسي'
    };
    state.attendance.unshift(rec);
    state.pendingAttendance.push(rec);
    recomputeXpLocally(person.id);
    saveState();
    render();
    const xp = status === 'ON_TIME' ? 15 : 8;
    toast(`تم تسجيل ${fullNameOf(person)} — ${status === 'ON_TIME' ? 'في الموعد' : `متأخر ${lateMinutes} دقيقة`} (+${xp} XP)`);
    showScanBanner(fullNameOf(person), status === 'ON_TIME' ? `تم تسجيل الحضور الآن • في الموعد (+${xp} XP)` : `تم تسجيل الحضور الآن • متأخر ${lateMinutes} د (+${xp} XP)`, status === 'ON_TIME' ? 'success' : 'late');
    if (navigator.onLine) syncAll(true);
  }

  function showScanBanner(studentName, badgeText, tone = 'success') {
    const existing = document.getElementById('haderScanBanner');
    if (existing) existing.remove();
    const palette = tone === 'dup'
      ? { bg: '#e0f2fe', border: '#0369a1', color: '#0369a1' }
      : tone === 'late'
        ? { bg: '#fef3c7', border: '#b45309', color: '#b45309' }
        : tone === 'error'
          ? { bg: '#fee2e2', border: '#b91c1c', color: '#b91c1c' }
          : { bg: '#d1fae5', border: '#047857', color: '#047857' };
    const el = document.createElement('div');
    el.id = 'haderScanBanner';
    el.style.cssText = `position:fixed;bottom:84px;left:16px;right:16px;z-index:9999;background:${palette.bg};border:2px solid ${palette.border};border-radius:18px;padding:16px 18px;text-align:center;box-shadow:0 12px 28px rgba(0,0,0,0.22);direction:rtl;`;
    el.innerHTML = `
      <div style="font-size:13px;font-weight:700;color:${palette.color};margin-bottom:6px;">${esc(badgeText)}</div>
      <div style="font-size:22px;font-weight:800;color:#064e3b;margin-bottom:10px;">${esc(studentName)}</div>
      <button id="haderScanBannerClose" style="background:${palette.border};color:#fff;border:none;border-radius:10px;padding:7px 20px;font-weight:700;font-size:13px;cursor:pointer;">حسناً</button>
    `;
    document.body.appendChild(el);
    el.querySelector('#haderScanBannerClose')?.addEventListener('click', () => el.remove());
    clearTimeout(window.__haderScanBannerTimer);
    window.__haderScanBannerTimer = setTimeout(() => el.remove(), 3400);
  }

  function recordAttendanceForDate(person, dateStr, isLate = false) {
    const cleanDate = (dateStr || '').trim();
    if (!/^\d{4}-\d{2}-\d{2}$/.test(cleanDate)) {
      toast('صيغة التاريخ غير صحيحة (YYYY-MM-DD)');
      return;
    }
    const exists = state.attendance.find((a) => a.person_id === person.id && a.attendance_date === cleanDate);
    if (exists) {
      toast(`${fullNameOf(person)} مسجّل مسبقاً بتاريخ ${cleanDate}`);
      return;
    }
    const status = isLate ? 'LATE' : 'ON_TIME';
    const rec = {
      id: uuid(),
      campaign_id: state.campaign.id || 'default-campaign',
      person_id: person.id,
      person_name_snapshot: fullNameOf(person),
      attendance_date: cleanDate,
      check_in_time: new Date(`${cleanDate}T${state.campaign.start_time_hhmm || '04:15'}:00`).toISOString(),
      status,
      late_minutes: isLate ? 15 : 0,
      method: 'MANUAL_PAST',
      recorded_by_user_id: state.session?.user?.id || 'owner-1',
      recorded_by_name: state.session?.user?.full_name || 'المالك الرئيسي'
    };
    state.attendance.unshift(rec);
    state.pendingAttendance.push(rec);
    recomputeXpLocally(person.id);
    saveState();
    render();
    toast(`تم إضافة حضور ${fullNameOf(person)} بتاريخ ${cleanDate} (+${isLate ? 8 : 15} XP)`);
    if (navigator.onLine) syncAll(true);
  }

  async function deleteAttendance(rec) {
    if (!confirm(`حذف سجل حضور ${rec.person_name_snapshot} ليوم ${rec.attendance_date}؟`)) return;
    state.attendance = state.attendance.filter((a) => a.id !== rec.id);
    state.pendingAttendance = state.pendingAttendance.filter((a) => a.id !== rec.id);
    recomputeXpLocally(rec.person_id);
    saveState();
    render();
    toast('تم حذف السجل وخصم نقاط XP');
    try {
      if (navigator.onLine && getConfig().ready) {
        await sbFetch(
          `attendance_records?person_id=eq.${encodeURIComponent(rec.person_id)}&attendance_date=eq.${encodeURIComponent(rec.attendance_date)}`,
          { method: 'DELETE' }
        );
      }
    } catch {}
  }

  function addPerson(first, father, family, phone, nationalId, email) {
    if (!first.trim()) return toast('الاسم الأول مطلوب');
    const qr = 'HDR-' + Math.random().toString(16).slice(2, 10).toUpperCase();
    const p = {
      id: qr,
      campaign_id: state.campaign.id || 'default-campaign',
      qr_code: qr,
      first_name: first.trim(),
      father_name: father.trim(),
      family_name: family.trim(),
      phone: phone.trim() || null,
      national_id: nationalId.trim() || null,
      email: email.trim() || null,
      is_placeholder: false,
      xp_points: 0
    };
    state.people.unshift(p);
    state.pendingPeople.push(p);
    saveState();
    render();
    toast(`تمت إضافة ${fullNameOf(p)}`);
    if (navigator.onLine) syncAll(true);
  }

  function downloadCsv(filename, rows) {
    const csv = '\uFEFF' + rows.map((r) => r.map((v) => `"${String(v ?? '').replace(/"/g, '""')}"`).join(',')).join('\n');
    const blob = new Blob([csv], { type: 'text/csv;charset=utf-8;' });
    const url = URL.createObjectURL(blob);
    const a = document.createElement('a');
    a.href = url;
    a.download = filename;
    a.click();
    setTimeout(() => URL.revokeObjectURL(url), 1000);
  }

  function exportFullCsv() {
    const rows = [['التاريخ', 'اليوم', 'الاسم', 'وقت الدخول', 'الحالة', 'دقائق التأخير', 'الطريقة', 'المسجل بواسطة']];
    state.attendance.forEach((r) => {
      rows.push([
        r.attendance_date,
        dayWithArabic(r.attendance_date).split(' - ')[0],
        r.person_name_snapshot || '',
        fmtTime(r.check_in_time),
        r.status === 'ON_TIME' ? 'في الموعد' : 'متأخر',
        r.late_minutes || 0,
        r.method || '',
        r.recorded_by_name || ''
      ]);
    });
    downloadCsv(`hader_attendance_${todayStr()}.csv`, rows);
    toast('تم تنزيل سجل الحضور الكامل (CSV)');
  }

  function exportRankingCsv() {
    const byPerson = {};
    state.attendance.forEach((a) => { (byPerson[a.person_id] ||= []).push(a); });
    const totalDays = Math.max(1, new Set(state.attendance.map((a) => a.attendance_date)).size);
    const ranked = state.people
      .filter((p) => !p.is_placeholder)
      .sort((a, b) => (byPerson[b.id]?.length || 0) - (byPerson[a.id]?.length || 0) || (b.xp_points || 0) - (a.xp_points || 0));
    const rows = [['الترتيب', 'الاسم', 'QR', 'الجوال', 'أيام الحضور', 'في الموعد', 'متأخر', 'XP', 'نسبة الالتزام']];
    ranked.forEach((p, idx) => {
      const recs = byPerson[p.id] || [];
      const onT = recs.filter((r) => r.status === 'ON_TIME').length;
      const lt = recs.filter((r) => r.status === 'LATE').length;
      const pct = Math.min(100, Math.round((recs.length * 100) / totalDays));
      rows.push([idx + 1, fullNameOf(p), p.qr_code, p.phone || '', recs.length, onT, lt, p.xp_points || 0, `${pct}%`]);
    });
    downloadCsv(`hader_ranking_${todayStr()}.csv`, rows);
    toast('تم تنزيل ترتيب الحضور (CSV)');
  }

  async function stopScanner() {
    if (qrScanner) {
      try { await qrScanner.stop(); } catch {}
      try { qrScanner.clear(); } catch {}
      qrScanner = null;
    }
  }

  function startScanner() {
    const target = document.getElementById('qr-reader');
    if (!target || typeof Html5Qrcode === 'undefined') return;
    stopScanner().then(() => {
      qrScanner = new Html5Qrcode('qr-reader');
      qrScanner.start(
        { facingMode: 'environment' },
        { fps: 10, qrbox: { width: 220, height: 220 } },
        (decoded) => {
          const now = Date.now();
          if (now - lastScanAt < 2200) return;
          lastScanAt = now;
          const code = decoded.trim();
          const person = state.people.find((p) => p.qr_code.toLowerCase() === code.toLowerCase());
          if (person && !person.is_placeholder) recordAttendance(person, 'QR');
          else toast(`رمز غير مربوط بعد: ${code}`);
        },
        () => {}
      ).catch(() => toast('يرجى السماح للمتصفح بالوصول إلى الكاميرا'));
    });
  }

  function permsOf() {
    if (!state.session) return {};
    if (state.session.role === 'OWNER') {
      return { scan: true, add: true, export: true, del: true, editSettings: true };
    }
    const u = state.session.user || {};
    return {
      scan: u.can_scan_qr !== false,
      add: u.can_add_people !== false,
      export: !!u.can_export,
      del: !!u.can_delete_attendance,
      editSettings: !!u.can_edit_settings
    };
  }

  // ---------- VIEWS ----------

  function renderLogin(root) {
    const cfg = getConfig();
    const role = state.loginRole || 'MEMBER';
    const mosqueSvg = `
      <svg viewBox="0 0 360 124" style="width:100%;max-width:340px;height:118px;display:block;margin:0 auto 12px;" xmlns="http://www.w3.org/2000/svg" aria-hidden="true">
        <circle cx="72" cy="30" r="26" fill="#e7c873" opacity="0.14"/>
        <circle cx="72" cy="30" r="14.5" fill="#e7c873"/>
        <circle cx="79.5" cy="25.5" r="12.5" fill="#042b21"/>
        <circle cx="136" cy="22" r="2.6" fill="#e7c873" opacity="0.82"/>
        <circle cx="204" cy="18" r="3" fill="#e7c873" opacity="0.85"/>
        <circle cx="258" cy="26" r="2.4" fill="#e7c873" opacity="0.75"/>
        <circle cx="300" cy="18" r="2.8" fill="#e7c873" opacity="0.8"/>
        <rect x="64" y="48" width="16" height="76" fill="#0a3a2e"/>
        <polygon points="60,49 72,29 84,49" fill="#0a3a2e"/>
        <line x1="72" y1="22" x2="72" y2="30" stroke="#e7c873" stroke-width="2"/>
        <rect x="280" y="48" width="16" height="76" fill="#0a3a2e"/>
        <polygon points="276,49 288,29 300,49" fill="#0a3a2e"/>
        <line x1="288" y1="22" x2="288" y2="30" stroke="#e7c873" stroke-width="2"/>
        <path d="M88,124 A28,28 0 0,1 144,124 Z" fill="#0a3a2e"/>
        <path d="M216,124 A28,28 0 0,1 272,124 Z" fill="#0a3a2e"/>
        <path d="M122,98 C120,56 158,42 180,30 C202,42 240,56 238,98 Z" fill="#0a3a2e" stroke="#34d399" stroke-opacity="0.48" stroke-width="2"/>
        <line x1="180" y1="20" x2="180" y2="31" stroke="#e7c873" stroke-width="2.5"/>
        <circle cx="180" cy="19" r="3.5" fill="#e7c873"/>
        <rect x="28" y="96" width="304" height="28" fill="#0a3a2e"/>
        <path d="M164,124 L164,104 Q180,92 196,104 L196,124 Z" fill="#e7c873" opacity="0.28"/>
        <line x1="0" y1="123" x2="360" y2="123" stroke="#e7c873" stroke-opacity="0.45" stroke-width="2"/>
      </svg>
    `;
    const memberLbl = state.campaign.member_label || 'الطلاب';
    root.innerHTML = `
      <div class="login-shell">
        <div class="login-top-pills">
          <button class="login-pill ${role === 'OWNER' ? 'active' : ''}" data-role="OWNER">المالك</button>
          <button class="login-pill ${role === 'SUPERVISOR' ? 'active' : ''}" data-role="SUPERVISOR">المشرف</button>
          ${role !== 'MEMBER' ? `<button class="login-pill" data-role="MEMBER">${esc(memberLbl)}</button>` : ''}
        </div>

        <div class="login-brand">
          ${mosqueSvg}
          <h1 style="font-size:32px;letter-spacing:0.3px;">حاضر</h1>
          <p style="color:#e7c873;font-size:17px;font-weight:700;margin:6px 0 4px;">${esc(state.campaign.name || 'رجال الفجر')}</p>
          <p style="font-size:12.5px;color:rgba(204,251,241,0.92);margin:0;">«إِنَّ قُرْآنَ الْفَجْرِ كَانَ مَشْهُودًا»</p>
        </div>

        <div class="login-card">
          ${state.loginError ? `<div class="error-box">${esc(state.loginError)}</div>` : ''}

          ${role === 'OWNER' ? `
            <h2 class="login-card-title">دخول المالك وإدارة الحملة</h2>
            <p class="login-card-sub">أدخل حساب Gmail المربوط بحملتك للمزامنة وإدارة السجل</p>
            <div class="stack">
              <input class="input" id="ownerEmailInput" type="email" autocomplete="off" placeholder="البريد الإلكتروني المربوط (Gmail)" />
              <button class="btn btn-primary" id="ownerLoginBtn" style="height:48px;font-size:15px;">الدخول بحساب Gmail المربوط</button>
            </div>
          ` : role === 'SUPERVISOR' ? `
            <h2 class="login-card-title">دخول المشرفين بالرمز</h2>
            <p class="login-card-sub">أدخل رمز المشرف المخصص لك أو بريدك الإلكتروني</p>
            <div class="stack">
              <input class="input" id="supInput" placeholder="الرمز (SUP-...) أو Gmail" />
              <button class="btn btn-primary" id="supLoginBtn" style="height:48px;font-size:15px;">دخول كمشرف</button>
            </div>
          ` : `
            <h2 class="login-card-title">بوابة ${esc(memberLbl)}</h2>
            <p class="login-card-sub">أدخل رمز بطاقتك أو بريد Gmail لعرض حضورك ونقاطك</p>
            <div class="stack">
              <input class="input" id="memInput" placeholder="الرمز (HDR-...) أو Gmail" />
              <button class="btn btn-primary" id="memLoginBtn" style="height:48px;font-size:15px;">عرض بياناتي وحضوري</button>
            </div>
          `}

          ${!cfg.ready ? `
            <div class="divider" style="margin:14px 0;"></div>
            <div class="stack">
              <button type="button" class="advanced-toggle-btn" id="loginToggleCfgBtn">إعدادات الاتصال المتقدمة (Supabase)</button>
              <div id="loginCfgPanel" style="display:none;">
                <div class="supabase-warn-box">تحذير: هذه الإعدادات تقنية خاصة بالمالك فقط. أي عبث أو تعديل بها سيؤدي إلى توقف التطبيق عن العمل على جهازك.</div>
                <div class="stack">
                  <input class="input" id="loginCfgUrl" placeholder="https://xxxx.supabase.co" value="${esc(cfg.url)}" />
                  <input class="input" id="loginCfgKey" type="password" placeholder="Supabase Anon / Publishable Key" value="${esc(cfg.key)}" />
                  <button class="btn btn-outline btn-sm" id="loginSaveCfgBtn" style="width:100%;">حفظ الاتصال</button>
                </div>
              </div>
            </div>
          ` : ''}
        </div>
      </div>
    `;

    root.querySelector('#loginToggleCfgBtn')?.addEventListener('click', () => {
      const panel = root.querySelector('#loginCfgPanel');
      if (panel) panel.style.display = panel.style.display === 'none' ? 'block' : 'none';
    });

    root.querySelectorAll('[data-role]').forEach((b) => {
      b.addEventListener('click', () => {
        state.loginRole = b.dataset.role;
        state.loginError = '';
        render();
      });
    });

    root.querySelector('#loginSaveCfgBtn')?.addEventListener('click', async () => {
      localStorage.setItem(CFG_KEY, JSON.stringify({
        SUPABASE_URL: root.querySelector('#loginCfgUrl').value.trim(),
        SUPABASE_ANON_KEY: root.querySelector('#loginCfgKey').value.trim()
      }));
      toast('تم حفظ الاتصال — جارٍ التحقق من السحابة');
      await syncAll(true);
      render();
    });

    root.querySelector('#ownerLoginBtn')?.addEventListener('click', async () => {
      const email = root.querySelector('#ownerEmailInput').value.trim().toLowerCase();
      if (!email.includes('@')) {
        state.loginError = 'يرجى إدخال بريد Gmail صحيح';
        return render();
      }
      state.loginError = '';
      toast('جارٍ سحب بيانات الحملة من السحابة...');
      try {
        const eRes = await sbFetch(`campaigns?owner_email=ilike.${encodeURIComponent(email)}&select=*&limit=1`);
        const eCamps = await eRes.json();
        if (!Array.isArray(eCamps) || !eCamps[0]) {
          state.loginError = 'لا توجد حملة مرتبطة بهذا البريد. تأكد من إدخال بريد المالك الصحيح.';
          return render();
        }
        await syncAll(true, eCamps[0].id, email);
      } catch (err) {
        state.loginError = `فشل التحقق من السحابة: ${err?.message || ''}`;
        return render();
      }
      state.session = { role: 'OWNER', user: { id: 'owner-1', full_name: 'المالك الرئيسي', email } };
      state.tab = 'dashboard';
      saveState();
      render();
    });

    root.querySelector('#supLoginBtn')?.addEventListener('click', async () => {
      const raw = root.querySelector('#supInput').value.trim();
      const q = raw.toLowerCase();
      if (!q) {
        state.loginError = 'أدخل رمز المشرف (SUP-...) أو Gmail';
        return render();
      }
      toast('جارٍ التحقق من بيانات المشرف...');
      let match = null;
      try {
        const enc = encodeURIComponent(raw);
        const res = await sbFetch(`app_users?role=eq.SUPERVISOR&is_active=eq.true&or=(access_code.ilike.${enc},email.ilike.${enc})&select=*&limit=1`);
        const rows = await res.json();
        if (Array.isArray(rows) && rows[0]) {
          match = rows[0];
          await syncAll(true, match.campaign_id);
        }
      } catch (err) {
        lastSyncError = err?.message || '';
      }
      if (!match) {
        const ok = await syncAll(true);
        if (!ok && lastSyncError) {
          state.loginError = `فشل الاتصال بـ Supabase: ${lastSyncError}`;
          return render();
        }
        match = state.users.find((u) =>
          u.role === 'SUPERVISOR' && u.is_active !== false && (
            (u.access_code || '').toLowerCase() === q ||
            (u.email || '').toLowerCase() === q
          )
        );
      }
      if (!match) {
        state.loginError = lastSyncError
          ? `فشل الاتصال بـ Supabase: ${lastSyncError}`
          : 'لم يتم العثور على مشرف نشط بهذه البيانات على السحابة.';
        return render();
      }
      state.loginError = '';
      state.session = { role: 'SUPERVISOR', user: match };
      state.tab = 'dashboard';
      saveState();
      render();
    });

    root.querySelector('#memLoginBtn')?.addEventListener('click', async () => {
      const raw = root.querySelector('#memInput').value.trim();
      const q = raw.toLowerCase();
      if (!q) {
        state.loginError = 'أدخل رمز الطالب (HDR-...) أو Gmail';
        return render();
      }
      toast('جارٍ البحث عن حساب الطالب في السحابة...');
      let match = null;
      try {
        const enc = encodeURIComponent(raw);
        const res = await sbFetch(`people?is_placeholder=eq.false&or=(qr_code.ilike.${enc},email.ilike.${enc})&select=*&limit=1`);
        const rows = await res.json();
        if (Array.isArray(rows) && rows[0]) {
          match = rows[0];
          await syncAll(true, match.campaign_id);
        }
      } catch (err) {
        lastSyncError = err?.message || '';
      }
      if (!match) {
        const ok = await syncAll(true);
        if (!ok && lastSyncError) {
          state.loginError = `فشل الاتصال بـ Supabase: ${lastSyncError}`;
          return render();
        }
        match = state.people.find((p) =>
          !p.is_placeholder && (
            (p.qr_code || '').toLowerCase() === q ||
            (p.email || '').toLowerCase() === q
          )
        );
      }
      if (!match) {
        state.loginError = lastSyncError
          ? `فشل الاتصال بـ Supabase: ${lastSyncError}`
          : 'لم يتم العثور على طالب مطابق لهذه البيانات.';
        return render();
      }
      state.loginError = '';
      state.session = { role: 'MEMBER', user: match };
      saveState();
      render();
    });
  }

  function renderMemberPortal(root) {
    const p = state.people.find((x) => x.id === state.session.user.id) || state.session.user;
    const recs = state.attendance
      .filter((a) => a.person_id === p.id)
      .sort((a, b) => b.attendance_date.localeCompare(a.attendance_date));
    const onTime = recs.filter((r) => r.status === 'ON_TIME').length;
    const xp = p.xp_points || 0;
    const pct = Math.min(100, Math.round((xp % 100)));

    root.innerHTML = `
      <header class="topbar">
        <div>
          <div class="topbar-title">${esc(state.campaign.name || 'حاضر')}</div>
          <div class="topbar-sub">بوابة ${esc(state.campaign.member_label || 'الطالب')}</div>
        </div>
        <div class="topbar-actions">
          <button class="icon-btn" id="syncBtn">${SVG.sync}<span>مزامنة</span></button>
          <button class="icon-btn" id="logoutBtn">${SVG.logout}</button>
        </div>
      </header>
      <main class="container">
        <div class="member-hero">
          <div class="topbar-sub">أهلاً بك</div>
          <div style="font-size:21px;font-weight:800;margin-top:2px;">${esc(fullNameOf(p))}</div>
          <div class="topbar-sub" style="margin-top:4px;display:flex;align-items:center;gap:8px;"><span>الرمز الشخصي: ${esc(p.qr_code)}</span><button class="icon-btn" style="padding:2px 8px;font-size:11px;" id="copyMyCodeBtn">نسخ</button></div>
        </div>

        <div class="kpi-grid-3">
          <div class="kpi"><div class="val">${xp}</div><div class="lbl">نقاط XP</div></div>
          <div class="kpi"><div class="val">${recs.length}</div><div class="lbl">أيام الحضور</div></div>
          <div class="kpi"><div class="val" style="color:var(--success)">${onTime}</div><div class="lbl">في الموعد</div></div>
        </div>

        <div class="card">
          <div class="row" style="margin-bottom:6px;">
            <strong style="color:var(--emerald-dark);font-size:14px;">${badgeForXp(xp)}</strong>
            <span class="meta">${pct}% نحو المستوى التالي</span>
          </div>
          <div class="progress-track"><div class="progress-fill" style="width:${pct}%"></div></div>
        </div>

        <div class="card">
          <h3 class="card-title">ربط البريد الإلكتروني (Gmail)</h3>
          <div class="row">
            <input class="input" id="memberEmailInput" type="email" placeholder="example@gmail.com" value="${esc(p.email || '')}" />
            <button class="btn btn-primary btn-sm" id="saveMemberEmailBtn">حفظ</button>
          </div>
        </div>

        <div class="card">
          <h3 class="card-title">سجل حضوري (${recs.length} يوم)</h3>
          ${recs.length === 0 ? '<p class="meta">لا توجد سجلات حضور مسجّلة حتى الآن.</p>' : recs.map((r) => `
            <div class="perm-row">
              <div>
                <strong>${dayWithArabic(r.attendance_date)}</strong>
                <div class="meta">الدخول: ${fmtTime(r.check_in_time)}</div>
              </div>
              <span class="${r.status === 'ON_TIME' ? 'pill-success' : 'pill-amber'}">
                ${r.status === 'ON_TIME' ? 'في الموعد' : `متأخر ${r.late_minutes} د`}
              </span>
            </div>
          `).join('')}
        </div>
      </main>
    `;

    root.querySelector('#copyMyCodeBtn')?.addEventListener('click', () => copyText(p.qr_code));
    root.querySelector('#syncBtn')?.addEventListener('click', () => syncAll(false));
    root.querySelector('#logoutBtn')?.addEventListener('click', () => {
      state.session = null;
      state.loginRole = 'MEMBER';
      saveState();
      render();
    });
    root.querySelector('#saveMemberEmailBtn')?.addEventListener('click', async () => {
      const em = root.querySelector('#memberEmailInput').value.trim();
      if (!em.includes('@')) return toast('أدخل بريد Gmail صحيح');
      p.email = em;
      state.pendingPeople.push(p);
      saveState();
      toast('تم تحديث البريد الإلكتروني');
      await syncAll(true);
    });
  }

  function renderWorkspace(root) {
    const perms = permsOf();
    const roleLabel = state.session.role === 'OWNER' ? 'مالك' : 'مشرف';
    const pendingCount = state.pendingAttendance.length + state.pendingPeople.length;

    const navItems = [
      { id: 'dashboard', label: 'الرئيسية', icon: SVG.home, show: true },
      { id: 'scanner', label: 'الماسح', icon: SVG.qr, show: perms.scan },
      { id: 'people', label: state.campaign.member_label || 'الأعضاء', icon: SVG.people, show: true },
      { id: 'reports', label: 'التقارير', icon: SVG.report, show: perms.export },
      { id: 'settings', label: perms.editSettings ? 'الإعدادات' : 'حسابي', icon: SVG.settings, show: true }
    ].filter((x) => x.show);

    if (!navItems.some((n) => n.id === state.tab)) state.tab = 'dashboard';

    root.innerHTML = `
      <header class="topbar">
        <div>
          <div class="topbar-title">${esc(state.campaign.name || 'حاضر')}</div>
          <div class="topbar-sub">${esc(state.session.user?.full_name || roleLabel)} (${roleLabel})</div>
        </div>
        <div class="topbar-actions">
          <button class="icon-btn" id="syncBtn">
            ${SVG.sync}
            <span>مزامنة</span>
            ${pendingCount > 0 ? `<span class="badge-count">${pendingCount}</span>` : ''}
          </button>
        </div>
      </header>
      <main class="container" id="tabBody"></main>
      <nav class="bottom-nav">
        ${navItems.map((n) => `
          <button class="nav-item ${state.tab === n.id ? 'active' : ''}" data-tab="${n.id}">
            ${n.icon}
            <span>${esc(n.label)}</span>
          </button>
        `).join('')}
      </nav>
    `;

    root.querySelector('#syncBtn').addEventListener('click', () => syncAll(false));
    root.querySelectorAll('[data-tab]').forEach((b) => {
      b.addEventListener('click', () => {
        state.tab = b.dataset.tab;
        saveState();
        render();
      });
    });

    const body = root.querySelector('#tabBody');
    if (state.tab !== 'scanner') stopScanner();
    if (state.tab === 'dashboard') renderDashboard(body, perms);
    else if (state.tab === 'scanner') renderScanner(body);
    else if (state.tab === 'people') renderPeople(body, perms);
    else if (state.tab === 'reports') renderReports(body);
    else renderSettings(body, perms);
  }

  function renderDashboard(el, perms) {
    const today = todayStr();
    const todayRecs = state.attendance.filter((a) => a.attendance_date === today);
    const onTime = todayRecs.filter((a) => a.status === 'ON_TIME').length;
    const late = todayRecs.filter((a) => a.status === 'LATE').length;
    const registered = state.people.filter((p) => !p.is_placeholder);
    const blanks = state.people.filter((p) => p.is_placeholder).length;
    const topFive = [...registered].sort((a, b) => (b.xp_points || 0) - (a.xp_points || 0)).slice(0, 5);

    const groups = {};
    state.attendance.forEach((a) => { (groups[a.attendance_date] ||= []).push(a); });
    const dates = Object.keys(groups).sort((a, b) => b.localeCompare(a));

    el.innerHTML = `
      <div class="kpi-grid-3">
        <div class="kpi"><div class="val">${todayRecs.length}</div><div class="lbl">حضور اليوم</div></div>
        <div class="kpi"><div class="val" style="color:var(--success)">${onTime}</div><div class="lbl">في الموعد</div></div>
        <div class="kpi"><div class="val" style="color:var(--amber)">${late}</div><div class="lbl">متأخر</div></div>
      </div>
      <div class="kpi-grid-2">
        <div class="kpi"><div class="val">${registered.length}</div><div class="lbl">إجمالي ${esc(state.campaign.member_label || 'الأعضاء')}</div></div>
        <div class="kpi"><div class="val" style="color:var(--muted)">${blanks}</div><div class="lbl">بطاقات QR فارغة</div></div>
      </div>
      <div class="stack" style="margin-bottom:12px;">
        ${perms.scan ? `<button class="btn btn-primary" id="goScanBtn">${SVG.qr}<span>ابدأ المسح (QR)</span></button>` : ''}
        <button class="btn btn-outline" id="dashRankBtn">${SVG.download}<span>تصدير ترتيب الحضور (Excel CSV)</span></button>
      </div>
      ${topFive.length ? `
        <div class="card">
          <h3 class="card-title">${SVG.trophy}<span>أفضل 5 ملتزمين</span></h3>
          ${topFive.map((p, i) => `
            <div class="perm-row">
              <div style="display:flex;align-items:center;gap:8px;">
                <span class="rank-num ${i === 0 ? 'top1' : ''}">${i + 1}</span>
                <strong>${esc(fullNameOf(p))}</strong>
              </div>
              <strong style="color:var(--emerald)">${p.xp_points || 0} XP</strong>
            </div>
          `).join('')}
        </div>
      ` : ''}
      <div class="card">
        <h3 class="card-title">سجل الأيام</h3>
        ${dates.length === 0 ? '<p class="meta">لا توجد سجلات حضور بعد.</p>' : dates.map((d) => {
          const isOpen = state.expandedDays[d] ?? (d === today);
          const recs = groups[d];
          return `
            <div style="padding:6px 0;border-bottom:1px solid var(--border);">
              <div class="day-header" data-day="${d}">
                <div>
                  <strong>${dayWithArabic(d)}</strong>
                  <div class="meta">${recs.length} مسجل حضور</div>
                </div>
                ${isOpen ? SVG.chevUp : SVG.chevDown}
              </div>
              ${isOpen ? `
                <div class="divider"></div>
                <div class="stack">
                  ${recs.map((r) => `
                    <div class="row">
                      <div>
                        <strong>${esc(r.person_name_snapshot || 'عضو')}</strong>
                        <div class="meta">${fmtTime(r.check_in_time)} | ${esc(r.method)}</div>
                      </div>
                      <div class="row">
                        <span class="${r.status === 'ON_TIME' ? 'pill-success' : 'pill-amber'}">${r.status === 'ON_TIME' ? 'في الموعد' : `متأخر ${r.late_minutes} د`}</span>
                        ${perms.del ? `<button class="btn btn-danger btn-sm" data-del="${r.id}">${SVG.trash}</button>` : ''}
                      </div>
                    </div>
                  `).join('')}
                </div>
              ` : ''}
            </div>
          `;
        }).join('')}
      </div>
    `;

    el.querySelector('#goScanBtn')?.addEventListener('click', () => { state.tab = 'scanner'; saveState(); render(); });
    el.querySelector('#dashRankBtn')?.addEventListener('click', exportRankingCsv);
    el.querySelectorAll('[data-day]').forEach((h) => {
      h.addEventListener('click', () => {
        const d = h.dataset.day;
        state.expandedDays[d] = !(state.expandedDays[d] ?? (d === today));
        saveState();
        render();
      });
    });
    el.querySelectorAll('[data-del]').forEach((b) => {
      b.addEventListener('click', () => {
        const rec = state.attendance.find((a) => a.id === b.dataset.del);
        if (rec) deleteAttendance(rec);
      });
    });
  }

  function renderScanner(el) {
    el.innerHTML = `
      <div class="card">
        <h3 class="card-title">${SVG.qr}<span>ماسح رمز QR</span></h3>
        <div class="scanner-frame"><div id="qr-reader"></div></div>
        <p class="meta" style="margin:10px 0 0;">وجّه الكاميرا نحو بطاقة العضو. يمنع النظام تسجيل الحضور المكرر في نفس اليوم تلقائياً.</p>
      </div>
      <div class="card">
        <h3 class="card-title">إدخال رمز QR يدوياً</h3>
        <div class="row">
          <input class="input" id="manualQrInput" placeholder="HDR-12345678" />
          <button class="btn btn-primary btn-sm" id="manualQrBtn">تسجيل</button>
        </div>
      </div>
    `;
    startScanner();
    el.querySelector('#manualQrBtn')?.addEventListener('click', () => {
      const code = el.querySelector('#manualQrInput').value.trim();
      const p = state.people.find((x) => x.qr_code.toLowerCase() === code.toLowerCase());
      if (p) recordAttendance(p, 'MANUAL');
      else {
        toast('لم يتم العثور على هذا الرمز');
        showScanBanner(code || 'بطاقة غير معروفة', 'غير مسجّلة في الحملة', 'error');
      }
    });
  }

  function renderPeople(el, perms) {
    const today = todayStr();
    const presentIds = new Set(state.attendance.filter((a) => a.attendance_date === today).map((a) => a.person_id));
    const q = normalizeArabic(state.search);
    const filtered = state.people.filter((p) => {
      const okTab = state.filter === 'ALL' ? true : state.filter === 'PLACEHOLDER' ? p.is_placeholder : !p.is_placeholder;
      const okQ = !q || normalizeArabic(fullNameOf(p)).includes(q) || p.qr_code.toLowerCase().includes(q) || (p.phone || '').includes(q);
      return okTab && okQ;
    });

    const attByPerson = {};
    state.attendance.forEach((a) => {
      if (!attByPerson[a.person_id]) attByPerson[a.person_id] = [];
      attByPerson[a.person_id].push(a);
    });
    const rankedIds = state.people
      .filter((p) => !p.is_placeholder)
      .slice()
      .sort((a, b) => {
        const ac = (attByPerson[a.id] || []).length;
        const bc = (attByPerson[b.id] || []).length;
        if (bc !== ac) return bc - ac;
        const ao = (attByPerson[a.id] || []).filter((r) => r.status === 'ON_TIME').length;
        const bo = (attByPerson[b.id] || []).filter((r) => r.status === 'ON_TIME').length;
        if (bo !== ao) return bo - ao;
        return (b.xp_points || 0) - (a.xp_points || 0);
      })
      .map((p) => p.id);

    const allFilteredSelected = filtered.length > 0 && filtered.every((p) => selectedPersonIds.has(p.id));
    const detailP = detailPersonId ? state.people.find((x) => x.id === detailPersonId) : null;

    let detailHtml = '';
    if (detailP) {
      const recs = (attByPerson[detailP.id] || []).slice().sort((a, b) => (b.attendance_date || '').localeCompare(a.attendance_date || ''));
      const onTime = recs.filter((r) => r.status === 'ON_TIME').length;
      const late = recs.filter((r) => r.status === 'LATE').length;
      const hrs = recs.length * sessionDurationHours();
      const hrsText = Number.isInteger(hrs) ? `${hrs} ساعة` : `${hrs.toFixed(1)} ساعة`;
      const rIdx = rankedIds.indexOf(detailP.id);
      const rankText = rIdx >= 0 ? `#${rIdx + 1} من ${rankedIds.length}` : 'غير مصنّف';
      detailHtml = `
        <div class="card" style="border:2px solid var(--emerald);background:#f0fdfa;">
          <div class="row" style="margin-bottom:8px;">
            <strong style="font-size:16px;color:var(--emerald-dark);">${esc(fullNameOf(detailP))}</strong>
            <button class="chip" id="closeDetailBtn">إغلاق</button>
          </div>
          <div class="meta" style="display:flex;align-items:center;gap:6px;margin-bottom:6px;">
            <span>الرمز: <strong>${esc(detailP.qr_code)}</strong></span>
            <button class="chip" style="padding:2px 8px;font-size:11px;" data-copy="${esc(detailP.qr_code)}">نسخ</button>
          </div>
          ${detailP.phone ? `<div class="meta">الجوال: ${esc(detailP.phone)}</div>` : ''}
          ${detailP.national_id ? `<div class="meta">الهوية: ${esc(detailP.national_id)}</div>` : ''}
          ${detailP.email ? `<div class="meta" style="color:var(--emerald);">Gmail: ${esc(detailP.email)}</div>` : ''}
          <div class="divider" style="margin:8px 0;"></div>
          <div class="perm-row"><span>الترتيب العام</span><strong>${rankText}</strong></div>
          <div class="perm-row"><span>أيام الحضور</span><strong>${recs.length} يوم</strong></div>
          <div class="perm-row"><span>إجمالي الساعات</span><strong>${hrsText}</strong></div>
          <div class="perm-row"><span>في الموعد / متأخر</span><strong>${onTime} / ${late}</strong></div>
          <div class="perm-row"><span>نقاط XP</span><strong>${detailP.xp_points || 0} XP</strong></div>
          <div class="divider" style="margin:8px 0;"></div>
          <div style="font-weight:700;font-size:13px;margin-bottom:6px;">سجل الحضور (${recs.length}):</div>
          ${recs.length === 0 ? '<div class="meta">لا توجد سجلات حضور بعد.</div>' : recs.map((r) => `
            <div style="background:#fff;border-radius:10px;padding:8px;margin-bottom:6px;border:1px solid #e2e8f0;">
              <div style="font-weight:700;font-size:12px;">${esc(dayWithArabic(r.attendance_date))}</div>
              <div class="meta">${esc(fmtTime(r.check_in_time))} | ${r.status === 'ON_TIME' ? 'في الموعد (+15 XP)' : `متأخر ${r.late_minutes || 0} دقيقة (+8 XP)`}</div>
              <div class="meta">${esc(r.method || 'MANUAL')} | ${esc(r.recorded_by_name || '')}</div>
            </div>
          `).join('')}
          ${perms.add ? `
            <div class="divider" style="margin:10px 0;"></div>
            <div style="background:#fff;border-radius:10px;padding:10px;border:1px solid #cbd5e1;">
              <div style="font-weight:700;font-size:13px;color:var(--emerald-dark);margin-bottom:6px;">تسجيل حضور ليوم سابق</div>
              <div class="row" style="gap:6px;margin-bottom:6px;">
                <input class="input" type="date" id="pastDateInput" value="${todayStr()}" />
                <select class="input" id="pastStatusSelect" style="max-width:130px;">
                  <option value="ON_TIME">في الموعد (+15)</option>
                  <option value="LATE">متأخر (+8)</option>
                </select>
              </div>
              <button class="btn btn-primary btn-sm" id="addPastAttBtn" style="width:100%;">إضافة حضور لهذا اليوم</button>
            </div>
            <button class="btn" id="detailDeleteBtn" style="background:#dc2626;color:#fff;margin-top:8px;">${SVG.trash}<span>حذف الطالب نهائياً</span></button>
          ` : ''}
        </div>
      `;
    }

    el.innerHTML = `
      ${detailHtml}
      ${perms.add ? `
        <div class="card">
          <h3 class="card-title">${SVG.plus}<span>إضافة ${esc(state.campaign.member_label || 'عضو')} جديد</span></h3>
          <div class="grid-2" style="margin-bottom:8px;">
            <input class="input" id="pFirst" placeholder="الاسم الأول *" />
            <input class="input" id="pFather" placeholder="اسم الأب" />
            <input class="input" id="pFamily" placeholder="اسم العائلة" />
            <input class="input" id="pPhone" placeholder="رقم الجوال" />
          </div>
          <button class="btn btn-primary" id="addPersonBtn">حفظ وإضافة</button>
        </div>
      ` : ''}
      <div class="card">
        <input class="input" id="searchInput" value="${esc(state.search)}" placeholder="بحث بالاسم أو QR أو الجوال" />
        <div class="chips">
          <button class="chip ${state.filter === 'REGISTERED' ? 'active' : ''}" data-f="REGISTERED">المسجلون (${state.people.filter((p) => !p.is_placeholder).length})</button>
          <button class="chip ${state.filter === 'PLACEHOLDER' ? 'active' : ''}" data-f="PLACEHOLDER">بطاقات فارغة (${state.people.filter((p) => p.is_placeholder).length})</button>
          <button class="chip ${state.filter === 'ALL' ? 'active' : ''}" data-f="ALL">الكل</button>
        </div>
        ${perms.add && filtered.length > 0 ? `
          <div style="margin-top:8px;display:flex;gap:8px;align-items:center;flex-wrap:wrap;">
            ${!selectionMode ? `
              <button class="btn btn-outline btn-sm" id="toggleSelectModeBtn">تحديد / حذف</button>
            ` : `
              <button class="chip" id="selectAllFilteredBtn">${allFilteredSelected ? 'إلغاء تحديد الكل' : 'تحديد الكل'}</button>
              <button class="btn btn-outline btn-sm" id="printSelectedBtn" style="width:auto;" ${selectedPersonIds.size === 0 ? 'disabled' : ''}>طباعة المحددين</button><button class="btn btn-sm" id="deleteSelectedBtn" style="background:#dc2626;color:#fff;" ${selectedPersonIds.size === 0 ? 'disabled' : ''}>حذف المحدد (${selectedPersonIds.size})</button>
              <button class="chip" id="cancelSelectModeBtn">إغلاق</button>
            `}
          </div>
        ` : ''}
      </div>
      ${filtered.map((p) => {
        const isPresent = presentIds.has(p.id);
        const isSel = selectedPersonIds.has(p.id);
        const daysCnt = (attByPerson[p.id] || []).length;
        return `
          <div class="card" style="${isSel ? 'border:1.5px solid #dc2626;background:#fef2f2;' : ''}">
            <div class="row" style="gap:8px;">
              ${selectionMode ? `<input type="checkbox" data-sel="${p.id}" ${isSel ? 'checked' : ''} style="width:18px;height:18px;accent-color:#dc2626;" />` : ''}
              <div style="flex:1;cursor:pointer;" data-detail="${p.id}">
                <strong style="color:var(--emerald-dark);">${esc(fullNameOf(p))}</strong>
                <div class="meta" style="display:flex;align-items:center;gap:6px;flex-wrap:wrap;">
                  <span>QR: ${esc(p.qr_code)} | ${p.xp_points || 0} XP${!p.is_placeholder ? ` | ${daysCnt} يوم` : ''}</span>
                  <button class="chip" style="padding:2px 8px;font-size:11px;" data-copy="${esc(p.qr_code)}">نسخ</button>
                </div>
                ${p.email ? `<div class="meta" style="color:var(--emerald)">${esc(p.email)}</div>` : ''}
              </div>
              ${!selectionMode ? `
                <div style="display:flex;align-items:center;gap:4px;">
                  ${!p.is_placeholder ? (
                    isPresent
                      ? `<span class="pill-success">${SVG.check}<span>حاضر</span></span>`
                      : `<button class="btn btn-primary btn-sm" data-checkin="${p.id}">تحضير</button>`
                  ) : ''}
                  ${perms.add ? `<button class="chip" style="color:#dc2626;padding:4px 8px;" data-del="${p.id}" title="حذف">${SVG.trash}</button>` : ''}
                </div>
              ` : ''}
            </div>
          </div>
        `;
      }).join('')}
    `;

    el.querySelector('#closeDetailBtn')?.addEventListener('click', () => { detailPersonId = null; render(); });
    el.querySelector('#addPastAttBtn')?.addEventListener('click', () => {
      if (!detailP) return;
      const d = el.querySelector('#pastDateInput')?.value || '';
      const isLate = (el.querySelector('#pastStatusSelect')?.value || 'ON_TIME') === 'LATE';
      recordAttendanceForDate(detailP, d, isLate);
    });
    el.querySelector('#detailDeleteBtn')?.addEventListener('click', () => { if (detailP) deletePeopleList([detailP]); });
    el.querySelector('#addPersonBtn')?.addEventListener('click', () => {
      addPerson(
        el.querySelector('#pFirst').value,
        el.querySelector('#pFather').value,
        el.querySelector('#pFamily').value,
        el.querySelector('#pPhone').value,
        '',
        ''
      );
    });
    const si = el.querySelector('#searchInput');
    si?.addEventListener('input', () => { state.search = si.value; saveState(); render(); });
    el.querySelectorAll('[data-f]').forEach((c) => c.addEventListener('click', () => { state.filter = c.dataset.f; saveState(); render(); }));
    el.querySelector('#toggleSelectModeBtn')?.addEventListener('click', () => { selectionMode = true; selectedPersonIds.clear(); render(); });
    el.querySelector('#cancelSelectModeBtn')?.addEventListener('click', () => { selectionMode = false; selectedPersonIds.clear(); render(); });
    el.querySelector('#selectAllFilteredBtn')?.addEventListener('click', () => {
      if (allFilteredSelected) filtered.forEach((p) => selectedPersonIds.delete(p.id));
      else filtered.forEach((p) => selectedPersonIds.add(p.id));
      render();
    });
    el.querySelector('#printSelectedBtn')?.addEventListener('click', () => {
      const chosen = state.people.filter((p) => selectedPersonIds.has(p.id)).map((p) => ({ name: fullNameOf(p), code: p.qr_code, role: state.campaign.member_label || 'طالب' }));
      if (!chosen.length) { toast('حدد طالباً واحداً على الأقل'); return; }
      printCardsHtml('بطاقات الطلاب المحددين', chosen);
    });
    el.querySelector('#deleteSelectedBtn')?.addEventListener('click', () => {
      const targets = state.people.filter((p) => selectedPersonIds.has(p.id));
      deletePeopleList(targets);
    });
    el.querySelectorAll('[data-sel]').forEach((cb) => {
      cb.addEventListener('change', () => {
        if (cb.checked) selectedPersonIds.add(cb.dataset.sel);
        else selectedPersonIds.delete(cb.dataset.sel);
        render();
      });
    });
    el.querySelectorAll('[data-detail]').forEach((div) => {
      div.addEventListener('click', (e) => {
        if (e.target.closest('[data-copy]')) return;
        const pid = div.dataset.detail;
        if (selectionMode) {
          if (selectedPersonIds.has(pid)) selectedPersonIds.delete(pid);
          else selectedPersonIds.add(pid);
          render();
        } else {
          detailPersonId = pid;
          render();
          el.scrollTop = 0;
        }
      });
    });
    el.querySelectorAll('[data-del]').forEach((b) => {
      b.addEventListener('click', () => {
        const p = state.people.find((x) => x.id === b.dataset.del);
        if (p) deletePeopleList([p]);
      });
    });
    el.querySelectorAll('[data-copy]').forEach((b) => b.addEventListener('click', (e) => { e.stopPropagation(); copyText(b.dataset.copy); }));
    el.querySelectorAll('[data-checkin]').forEach((b) => {
      b.addEventListener('click', () => {
        const p = state.people.find((x) => x.id === b.dataset.checkin);
        if (p) recordAttendance(p, 'MANUAL');
      });
    });
  }

  function renderReports(el) {
    el.innerHTML = `
      <div class="card">
        <h3 class="card-title">${SVG.report}<span>التصدير والتقارير</span></h3>
        <div class="stack">
          <button class="btn btn-dark" id="expFullBtn">${SVG.download}<span>تصدير سجل الحضور الكامل (Excel CSV)</span></button>
          <button class="btn btn-outline" id="expRankBtn">${SVG.download}<span>تصدير الترتيب من الأكثر حضوراً إلى الأقل</span></button>
        </div>
      </div>
      <div class="card">
        <h3 class="card-title">ملخص الإحصائيات</h3>
        <div class="perm-row"><span>إجمالي الأعضاء المسجلين</span><strong>${state.people.filter((p) => !p.is_placeholder).length}</strong></div>
        <div class="perm-row"><span>إجمالي سجلات الحضور</span><strong>${state.attendance.length}</strong></div>
        <div class="perm-row"><span>في الموعد</span><strong style="color:var(--success)">${state.attendance.filter((a) => a.status === 'ON_TIME').length}</strong></div>
        <div class="perm-row"><span>متأخر</span><strong style="color:var(--amber)">${state.attendance.filter((a) => a.status === 'LATE').length}</strong></div>
      </div>
    `;
    el.querySelector('#expFullBtn')?.addEventListener('click', exportFullCsv);
    el.querySelector('#expRankBtn')?.addEventListener('click', exportRankingCsv);
  }

  function renderSettings(el, perms) {
    const cfg = getConfig();
    const u = state.session.user || {};
    el.innerHTML = `
      <div class="card">
        <h3 class="card-title">${SVG.user}<span>الحساب الحالي</span></h3>
        <div class="perm-row"><span>الاسم</span><strong>${esc(u.full_name || 'مستخدم')}</strong></div>
        <div class="perm-row"><span>الدور</span><strong>${state.session.role === 'OWNER' ? 'مالك' : 'مشرف'}</strong></div>
        ${u.access_code ? `<div class="perm-row"><span>رمز الدخول</span><div style="display:flex;align-items:center;gap:6px;"><strong>${esc(u.access_code)}</strong><button class="chip" style="padding:2px 8px;font-size:11px;" data-copy="${esc(u.access_code)}">نسخ</button></div></div>` : ''}
        ${u.email ? `<div class="perm-row"><span>البريد</span><strong>${esc(u.email)}</strong></div>` : ''}
      </div>

      ${state.session.role === 'SUPERVISOR' ? `
        <div class="card">
          <h3 class="card-title">الصلاحيات المفعّلة</h3>
          <div class="perm-row"><span>مسح الحضور (QR)</span><strong>${perms.scan ? 'مسموح' : 'غير متاح'}</strong></div>
          <div class="perm-row"><span>إضافة وتعديل الأعضاء</span><strong>${perms.add ? 'مسموح' : 'غير متاح'}</strong></div>
          <div class="perm-row"><span>التقارير والتصدير</span><strong>${perms.export ? 'مسموح' : 'غير متاح'}</strong></div>
          <div class="perm-row"><span>حذف سجل حضور</span><strong>${perms.del ? 'مسموح' : 'غير متاح'}</strong></div>
        </div>
      ` : ''}

      ${state.session.role === 'OWNER' && state.users.filter((x) => x.role === 'SUPERVISOR').length > 0 ? `
        <div class="card">
          <div style="display:flex;align-items:center;justify-content:space-between;gap:8px;margin-bottom:8px;">
            <h3 class="card-title" style="margin:0;">المشرفون وأكواد الدخول</h3>
            <button type="button" class="btn btn-outline btn-sm" id="printSupervisorsBtn" style="width:auto;">طباعة بطاقات المشرفين</button>
          </div>
          ${state.users.filter((x) => x.role === 'SUPERVISOR').map((s) => `
            <div class="perm-row">
              <div>
                <strong>${esc(s.full_name)}</strong>
                <div class="meta">${s.is_active !== false ? 'نشط' : 'معلّق'} • ${esc(s.access_code || s.id)}</div>
              </div>
              <button class="chip" style="padding:4px 10px;font-size:12px;" data-copy="${esc(s.access_code || s.id)}">نسخ الكود</button>
            </div>
          `).join('')}
        </div>
      ` : ''}

      <div class="card">
        <h3 class="card-title">أوقات الدوام المعتمدة</h3>
        <div class="perm-row"><span>وقت البداية</span><strong>${esc(state.campaign.start_time_hhmm || '08:00')}</strong></div>
        <div class="perm-row"><span>فترة السماح</span><strong>${state.campaign.grace_minutes ?? 10} دقيقة</strong></div>
      </div>

      <div class="card" style="padding:12px;">
        <button type="button" class="advanced-toggle-btn" id="toggleSupabaseSettingsBtn">إعدادات متقدمة — الاتصال بقاعدة البيانات (اضغط لفتحها)</button>
        <div id="supabaseSettingsPanel" style="display:none;margin-top:10px;">
          <div class="supabase-warn-box">تحذير هام: هذه الإعدادات تقنية خاصة بالمطور/المالك فقط. أي عبث أو تعديل في الرابط أو المفتاح سيؤدي إلى توقف التطبيق والمزامنة عن العمل على هذا الجهاز.</div>
          <div class="stack">
            <input class="input" id="cfgUrl" placeholder="https://xxxx.supabase.co" value="${esc(cfg.url)}" />
            <input class="input" id="cfgKey" type="password" autocomplete="off" placeholder="Supabase Anon / Publishable Key" value="${esc(cfg.key)}" />
            <button class="btn btn-primary" id="saveCfgBtn">حفظ ومزامنة الآن</button>
          </div>
        </div>
      </div>

      <div class="card">
        <h3 class="card-title">التثبيت على الآيفون</h3>
        <p class="meta" style="margin:0;">افتح الرابط في Safari ثم اختر «مشاركة» ثم «إضافة إلى الشاشة الرئيسية» لتثبيت التطبيق بأيقونته الكاملة.</p>
      </div>

      <button class="btn btn-subtle" id="logoutBtn">${SVG.logout}<span>تسجيل الخروج / تبديل الدور</span></button>
    `;

    el.querySelectorAll('[data-copy]').forEach((b) => b.addEventListener('click', () => copyText(b.dataset.copy)));
    el.querySelector('#printSupervisorsBtn')?.addEventListener('click', () => {
      const sups = state.users
        .filter((x) => x.role === 'SUPERVISOR' && x.is_active !== false)
        .map((s) => ({
          full_name: s.full_name || 'مشرف',
          qr_code: s.access_code || s.id,
          is_placeholder: false
        }));
      if (sups.length === 0) { toast('لا يوجد مشرفون نشطون للطباعة'); return; }
      printCardsHtml('بطاقات المشرفين', sups);
    });
    el.querySelector('#toggleSupabaseSettingsBtn')?.addEventListener('click', () => {
      const panel = el.querySelector('#supabaseSettingsPanel');
      if (panel) panel.style.display = panel.style.display === 'none' ? 'block' : 'none';
    });
    el.querySelector('#saveCfgBtn')?.addEventListener('click', () => {
      localStorage.setItem(CFG_KEY, JSON.stringify({
        SUPABASE_URL: el.querySelector('#cfgUrl').value.trim(),
        SUPABASE_ANON_KEY: el.querySelector('#cfgKey').value.trim()
      }));
      syncAll(false);
    });
    el.querySelector('#logoutBtn')?.addEventListener('click', () => {
      state.session = null;
      saveState();
      render();
    });
  }

  function render() {
    const root = document.getElementById('root');
    if (!state.session) {
      stopScanner();
      renderLogin(root);
    } else if (state.session.role === 'MEMBER') {
      stopScanner();
      renderMemberPortal(root);
    } else {
      renderWorkspace(root);
    }
  }

  window.addEventListener('online', () => { if (state.session) syncAll(true); });
  document.addEventListener('visibilitychange', () => {
    if (!document.hidden && state.session && navigator.onLine && getConfig().ready) {
      syncAll(true);
    }
  });
  setInterval(() => {
    if (navigator.onLine && getConfig().ready && state.session && !document.hidden) {
      syncAll(true);
    }
  }, 30000);

  render();
  if (state.session && navigator.onLine && getConfig().ready) syncAll(true);
})();
