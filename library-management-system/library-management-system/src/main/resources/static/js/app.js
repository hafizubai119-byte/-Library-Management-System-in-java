document.addEventListener('DOMContentLoaded', () => {
  // Theme toggle (remembered)
  document.getElementById('themeToggle')?.addEventListener('click', () => {
    const dark = getComputedStyle(document.documentElement).colorScheme === 'dark';
    const next = dark ? 'light' : 'dark';
    document.documentElement.dataset.theme = next;
    try { localStorage.setItem('theme', next); } catch (e) {}
  });

  // Mobile nav
  document.getElementById('menuToggle')?.addEventListener('click', () =>
    document.getElementById('nav').classList.toggle('is-open'));

  // Auto-dismiss alerts
  document.querySelectorAll('.alert').forEach(a =>
    setTimeout(() => { a.style.opacity = '0'; setTimeout(() => a.remove(), 400); }, 5000));

  // Modals
  document.querySelectorAll('[data-open]').forEach(btn => btn.addEventListener('click', () => {
    const m = document.getElementById(btn.dataset.open);
    m.hidden = false;
    m.querySelector('input')?.focus();
  }));
  document.querySelectorAll('.modal').forEach(m =>
    m.addEventListener('click', e => { if (e.target === m || e.target.closest('[data-close]')) m.hidden = true; }));
  document.addEventListener('keydown', e => {
    if (e.key === 'Escape') document.querySelectorAll('.modal').forEach(m => (m.hidden = true));
  });

  // Category filter auto-submits
  document.getElementById('categoryFilter')?.addEventListener('change', () =>
    document.getElementById('filterForm').submit());

  // Loan status tabs (client-side filter)
  const tabs = document.querySelectorAll('.tab[data-filter]');
  tabs.forEach(tab => tab.addEventListener('click', () => {
    tabs.forEach(t => t.classList.remove('is-active'));
    tab.classList.add('is-active');
    const f = tab.dataset.filter;
    document.querySelectorAll('#loanTable tbody tr[data-status]').forEach(tr => {
      const s = tr.dataset.status;
      tr.hidden = !(f === 'all' || s === f || (f === 'active' && s === 'overdue'));
    });
  }));

  // Confirm destructive actions + prevent double submit
  document.querySelectorAll('form[data-confirm]').forEach(f =>
    f.addEventListener('submit', e => { if (!confirm(f.dataset.confirm)) e.preventDefault(); }));
  document.querySelectorAll('form').forEach(f => f.addEventListener('submit', e => {
    if (e.defaultPrevented) return;
    const b = f.querySelector('button[type=submit]');
    if (b) setTimeout(() => (b.disabled = true), 0);
  }));
});
