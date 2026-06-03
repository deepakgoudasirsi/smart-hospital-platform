import { useEffect, useState } from 'react';
import { patientsApi } from '../api/client';

export default function Patients() {
  const [patients, setPatients] = useState([]);
  const [error, setError] = useState('');
  const [showForm, setShowForm] = useState(false);
  const [form, setForm] = useState({ firstName: '', lastName: '', email: '', phone: '', bloodGroup: '' });

  function load() {
    patientsApi.list().then((res) => setPatients(res.data || [])).catch((e) => setError(e.message));
  }

  useEffect(() => { load(); }, []);

  async function handleCreate(e) {
    e.preventDefault();
    try {
      await patientsApi.create(form);
      setShowForm(false);
      setForm({ firstName: '', lastName: '', email: '', phone: '', bloodGroup: '' });
      load();
    } catch (err) {
      setError(err.message);
    }
  }

  return (
    <div>
      <header className="page-header row">
        <div>
          <h1>Patients</h1>
          <p>Registration and profile management</p>
        </div>
        <button type="button" className="btn-primary" onClick={() => setShowForm(!showForm)}>
          {showForm ? 'Cancel' : '+ Register Patient'}
        </button>
      </header>

      {error && <p className="error-banner">{error}</p>}

      {showForm && (
        <form className="card form-grid" onSubmit={handleCreate}>
          <input placeholder="First name" value={form.firstName} onChange={(e) => setForm({ ...form, firstName: e.target.value })} required />
          <input placeholder="Last name" value={form.lastName} onChange={(e) => setForm({ ...form, lastName: e.target.value })} required />
          <input type="email" placeholder="Email" value={form.email} onChange={(e) => setForm({ ...form, email: e.target.value })} required />
          <input placeholder="Phone" value={form.phone} onChange={(e) => setForm({ ...form, phone: e.target.value })} />
          <input placeholder="Blood group" value={form.bloodGroup} onChange={(e) => setForm({ ...form, bloodGroup: e.target.value })} />
          <button type="submit" className="btn-primary">Save</button>
        </form>
      )}

      <div className="table-wrap card">
        <table>
          <thead>
            <tr><th>ID</th><th>Name</th><th>Email</th><th>Phone</th><th>Blood</th></tr>
          </thead>
          <tbody>
            {patients.map((p) => (
              <tr key={p.id}>
                <td>{p.id}</td>
                <td>{p.firstName} {p.lastName}</td>
                <td>{p.email}</td>
                <td>{p.phone || '—'}</td>
                <td>{p.bloodGroup || '—'}</td>
              </tr>
            ))}
            {patients.length === 0 && <tr><td colSpan={5} className="empty">No patients yet</td></tr>}
          </tbody>
        </table>
      </div>

      <style>{`
        .page-header.row { display: flex; justify-content: space-between; align-items: flex-start; margin-bottom: 1.5rem; }
        .card { background: var(--surface); border: 1px solid var(--border); border-radius: 12px; padding: 1.25rem; margin-bottom: 1rem; }
        .form-grid { display: grid; grid-template-columns: repeat(auto-fill, minmax(180px, 1fr)); gap: 0.75rem; align-items: end; }
        input { padding: 0.65rem 0.85rem; border: 1px solid var(--border); border-radius: 8px; background: var(--bg); color: var(--text); }
        .btn-primary { padding: 0.65rem 1.25rem; border: none; border-radius: 8px; background: var(--primary); color: white; font-weight: 600; }
        table { width: 100%; border-collapse: collapse; }
        th, td { text-align: left; padding: 0.75rem; border-bottom: 1px solid var(--border); }
        th { color: var(--muted); font-size: 0.8rem; text-transform: uppercase; }
        .empty { text-align: center; color: var(--muted); }
        .error-banner { color: var(--danger); margin-bottom: 1rem; }
      `}</style>
    </div>
  );
}
