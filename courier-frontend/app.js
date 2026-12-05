// Change this if your backend runs on a different host/port
const API = 'http://localhost:8080/api/parcels';
let parcels = [];

const form = document.getElementById('parcelForm');
const tableBody = document.getElementById('tableBody');
const msg = document.getElementById('message');
const emptyEl = document.getElementById('empty');
const cancelBtn = document.getElementById('cancelBtn');
const fields = ['parcelNumber', 'senderName', 'receiverName', 'parcelWeight',
                'parcelType', 'deliveryAddress', 'deliveryStatus', 'bookingDate'];

function showMessage(text, ok = true) {
  msg.textContent = text;
  msg.className = 'message ' + (ok ? 'ok' : 'err');
  msg.hidden = false;
  setTimeout(() => (msg.hidden = true), 4000);
}

function esc(s) {
  return String(s ?? '').replace(/[&<>"']/g, c => ({ '&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;', "'": '&#39;' }[c]));
}

async function request(url, options = {}) {
  const res = await fetch(url, { headers: { 'Content-Type': 'application/json' }, ...options });
  if (res.status === 204) return null;
  const data = await res.json().catch(() => ({}));
  if (!res.ok) {
    let text = data.error || 'Request failed';
    if (data.fields) text += ': ' + Object.values(data.fields).join(', ');
    throw new Error(text);
  }
  return data;
}

async function loadParcels() {
  try {
    parcels = await request(API);
    render();
  } catch (e) {
    showMessage(e.message, false);
  }
}

function render() {
  const q = document.getElementById('search').value.toLowerCase().trim();
  const list = parcels.filter(p => !q || [p.parcelNumber, p.senderName, p.receiverName, p.deliveryStatus, p.parcelType]
    .some(v => String(v).toLowerCase().includes(q)));

  tableBody.innerHTML = list.map(p => `
    <tr>
      <td>${p.parcelId}</td>
      <td>${esc(p.parcelNumber)}</td>
      <td>${esc(p.senderName)}</td>
      <td>${esc(p.receiverName)}</td>
      <td>${p.parcelWeight} kg</td>
      <td>${esc(p.parcelType)}</td>
      <td>${esc(p.deliveryAddress)}</td>
      <td><span class="badge ${esc(p.deliveryStatus)}">${esc(p.deliveryStatus)}</span></td>
      <td>${esc(p.bookingDate)}</td>
      <td class="actions-cell">
        <button class="btn small edit" onclick="editParcel(${p.parcelId})">Edit</button>
        <button class="btn small del" onclick="deleteParcel(${p.parcelId})">Delete</button>
      </td>
    </tr>`).join('');
  emptyEl.hidden = list.length > 0;
}

function resetForm() {
  form.reset();
  document.getElementById('parcelId').value = '';
  document.getElementById('bookingDate').value = new Date().toISOString().slice(0, 10);
  document.getElementById('formTitle').textContent = 'Book New Parcel';
  document.getElementById('saveBtn').textContent = 'Save Parcel';
  cancelBtn.hidden = true;
}

form.addEventListener('submit', async e => {
  e.preventDefault();
  const id = document.getElementById('parcelId').value;
  const body = {};
  fields.forEach(f => (body[f] = document.getElementById(f).value));
  body.parcelWeight = parseFloat(body.parcelWeight);

  try {
    if (id) {
      await request(`${API}/${id}`, { method: 'PUT', body: JSON.stringify(body) });
      showMessage('Parcel updated successfully');
    } else {
      await request(API, { method: 'POST', body: JSON.stringify(body) });
      showMessage('Parcel booked successfully');
    }
    resetForm();
    loadParcels();
  } catch (err) {
    showMessage(err.message, false);
  }
});

window.editParcel = async function (id) {
  try {
    const p = await request(`${API}/${id}`);
    document.getElementById('parcelId').value = p.parcelId;
    fields.forEach(f => (document.getElementById(f).value = p[f]));
    document.getElementById('formTitle').textContent = 'Edit Parcel #' + p.parcelId;
    document.getElementById('saveBtn').textContent = 'Update Parcel';
    cancelBtn.hidden = false;
    window.scrollTo({ top: 0, behavior: 'smooth' });
  } catch (err) {
    showMessage(err.message, false);
  }
};

window.deleteParcel = async function (id) {
  if (!confirm('Delete parcel #' + id + '?')) return;
  try {
    await request(`${API}/${id}`, { method: 'DELETE' });
    showMessage('Parcel deleted');
    loadParcels();
  } catch (err) {
    showMessage(err.message, false);
  }
};

cancelBtn.addEventListener('click', resetForm);
document.getElementById('search').addEventListener('input', render);

resetForm();
loadParcels();
