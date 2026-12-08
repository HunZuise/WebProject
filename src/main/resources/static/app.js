const API = '/api';
let chart = null;

const $ = (id) => document.getElementById(id);
const money = (n) => Number(n).toFixed(2);

function showBanner(msg, ok = false) {
  const b = $('banner');
  b.textContent = msg;
  b.className = 'banner' + (ok ? ' ok' : '');
  b.hidden = false;
  clearTimeout(showBanner.t);
  showBanner.t = setTimeout(() => (b.hidden = true), 5000);
}

// One fetch wrapper: handles server errors and "backend is down".
async function api(path, options = {}) {
  let res;
  try {
    res = await fetch(API + path, {
      headers: { 'Content-Type': 'application/json' }, ...options });
  } catch (e) {
    throw { message: 'Cannot reach the server. Check that the backend is running.' };
  }
  if (res.status === 204) return null;
  const data = await res.json().catch(() => ({}));
  if (!res.ok) throw { message: data.message || 'Request failed', fieldErrors: data.fieldErrors };
  return data;
}

function clearErrors() {
  document.querySelectorAll('.err').forEach((e) => (e.textContent = ''));
}
function showFieldErrors(fe) {
  Object.entries(fe || {}).forEach(([k, v]) => { const el = $('err-' + k); if (el) el.textContent = v; });
}

async function loadCategories() {
  const cats = await api('/categories');
  const sel = $('category');
  const prev = sel.value;
  sel.replaceChildren(...cats.map((c) => new Option(c.name, c.id)));
  if (prev) sel.value = prev;
}

async function loadExpenses() {
  const list = await api('/expenses');
  const tbody = $('rows');
  tbody.replaceChildren();
  $('emptyList').hidden = list.length > 0;
  let sum = 0;
  for (const e of list) {
    sum += Number(e.amount);
    const tr = document.createElement('tr');
    [e.date, e.title, e.categoryName].forEach((v) => {
      const td = document.createElement('td'); td.textContent = v; tr.append(td);
    });
    const amount = document.createElement('td');
    amount.className = 'num'; amount.textContent = money(e.amount); tr.append(amount);

    const actions = document.createElement('td'); actions.className = 'actions';
    const edit = document.createElement('button');
    edit.textContent = 'Edit'; edit.className = 'small ghost';
    edit.onclick = () => startEdit(e);
    const del = document.createElement('button');
    del.textContent = 'Delete'; del.className = 'small danger';
    del.onclick = () => removeExpense(e);
    actions.append(edit, del); tr.append(actions);
    tbody.append(tr);
  }
  $('grandTotal').textContent = money(sum);
}

async function loadChart() {
  const data = await api('/summary/by-category');
  $('emptyChart').hidden = data.length > 0;
  const labels = data.map((d) => d.categoryName);
  const values = data.map((d) => Number(d.total));
  if (chart) chart.destroy();
  chart = new Chart($('chart'), {
    type: 'bar',
    data: { labels, datasets: [{ label: 'Total spent', data: values, backgroundColor: '#0f6b6b' }] },
    options: { responsive: true, maintainAspectRatio: false,
               plugins: { legend: { display: false } },
               scales: { y: { beginAtZero: true } } },
  });
}

async function refresh() {
  try {
    await loadCategories();
    await Promise.all([loadExpenses(), loadChart()]);
  } catch (e) { showBanner(e.message); }
}

function startEdit(e) {
  $('expenseId').value = e.id;
  $('title').value = e.title;
  $('amount').value = e.amount;
  $('date').value = e.date;
  $('category').value = e.categoryId;
  $('formTitle').textContent = 'Edit expense';
  $('saveBtn').textContent = 'Save changes';
  $('cancelBtn').hidden = false;
  $('title').focus();
}
function resetForm() {
  $('expenseForm').reset();
  $('expenseId').value = '';
  $('date').value = new Date().toISOString().slice(0, 10);
  $('formTitle').textContent = 'Add expense';
  $('saveBtn').textContent = 'Add expense';
  $('cancelBtn').hidden = true;
  clearErrors();
}

$('cancelBtn').onclick = resetForm;

$('expenseForm').addEventListener('submit', async (ev) => {
  ev.preventDefault();
  clearErrors();
  const id = $('expenseId').value;
  const body = {
    title: $('title').value,
    amount: $('amount').value === '' ? null : Number($('amount').value),
    date: $('date').value || null,
    categoryId: $('category').value ? Number($('category').value) : null,
  };
  try {
    await api(id ? `/expenses/${id}` : '/expenses', {
      method: id ? 'PUT' : 'POST', body: JSON.stringify(body) });
    showBanner(id ? 'Expense updated' : 'Expense added', true);
    resetForm();
    await refresh();
  } catch (e) {
    showFieldErrors(e.fieldErrors);
    showBanner(e.message);
  }
});

async function removeExpense(e) {
  if (!confirm(`Delete "${e.title}"?`)) return;
  try {
    await api(`/expenses/${e.id}`, { method: 'DELETE' });
    showBanner('Expense deleted', true);
    await refresh();
  } catch (err) { showBanner(err.message); }
}

$('categoryForm').addEventListener('submit', async (ev) => {
  ev.preventDefault();
  try {
    await api('/categories', { method: 'POST', body: JSON.stringify({ name: $('catName').value }) });
    $('catName').value = '';
    showBanner('Category added', true);
    await loadCategories();
  } catch (e) { showFieldErrors(e.fieldErrors); showBanner(e.fieldErrors?.name || e.message); }
});

resetForm();
refresh();
