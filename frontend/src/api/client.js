const API_BASE = import.meta.env.VITE_API_URL || '';

function getToken() {
  return localStorage.getItem('accessToken');
}

export async function api(path, options = {}) {
  const headers = {
    'Content-Type': 'application/json',
    ...options.headers,
  };
  const token = getToken();
  if (token) {
    headers.Authorization = `Bearer ${token}`;
  }

  const res = await fetch(`${API_BASE}${path}`, { ...options, headers });
  const json = await res.json().catch(() => ({}));

  if (!res.ok) {
    throw new Error(json.message || `Request failed (${res.status})`);
  }
  return json;
}

export const authApi = {
  login: (email, password) =>
    api('/api/auth/login', { method: 'POST', body: JSON.stringify({ email, password }) }),
  register: (data) =>
    api('/api/auth/register', { method: 'POST', body: JSON.stringify(data) }),
};

export const patientsApi = {
  list: () => api('/api/patients'),
  create: (data) => api('/api/patients', { method: 'POST', body: JSON.stringify(data) }),
};

export const appointmentsApi = {
  listByPatient: (patientId) => api(`/api/appointments/patient/${patientId}`),
  book: (data) => api('/api/appointments', { method: 'POST', body: JSON.stringify(data) }),
};

export const analyticsApi = {
  dashboard: () => api('/api/analytics/dashboard'),
};

export const pharmacyApi = {
  inventory: () => api('/api/pharmacy/medicines'),
  lowStock: () => api('/api/pharmacy/medicines/low-stock'),
};

export const doctorsApi = {
  listAvailable: () => api('/api/doctors/available'),
  create: (data) => api('/api/doctors', { method: 'POST', body: JSON.stringify(data) }),
  getSchedule: (id) => api(`/api/doctors/${id}/schedule`),
};

export const billingApi = {
  createInvoice: (data) => api('/api/billing/invoices', { method: 'POST', body: JSON.stringify(data) }),
  getByPatient: (patientId) => api(`/api/billing/invoices/patient/${patientId}`),
  recordPayment: (invoiceId, data) =>
    api(`/api/billing/invoices/${invoiceId}/payments`, { method: 'POST', body: JSON.stringify(data) }),
};

export const staffApi = {
  list: () => api('/api/staff'),
};
