import { useState } from 'react';
import { appointmentsApi } from '../api/client';

export default function Appointments() {
  const [patientId, setPatientId] = useState('1');
  const [appointments, setAppointments] = useState([]);
  const [error, setError] = useState('');
  const [message, setMessage] = useState('');
  const [form, setForm] = useState({
    patientId: '1', doctorId: '1',
    scheduledAt: '', type: 'IN_PERSON', reason: '',
  });

  async function load() {
    setError('');
    try {
      const res = await appointmentsApi.listByPatient(patientId);
      setAppointments(res.data || []);
    } catch (e) {
      setError(e.message);
    }
  }

  async function handleBook(e) {
    e.preventDefault();
    setMessage('');
    try {
      const scheduledAt = form.scheduledAt.length === 16
        ? `${form.scheduledAt}:00`
        : form.scheduledAt;
      await appointmentsApi.book({
        patientId: Number(form.patientId),
        doctorId: Number(form.doctorId),
        scheduledAt,
        type: form.type,
        reason: form.reason,
        durationMinutes: 30,
      });
      setMessage('Appointment booked successfully');
      load();
    } catch (err) {
      setError(err.message);
    }
  }

  return (
    <div>
      <header className="page-header">
        <h1>Appointments</h1>
        <p>Book in-person or telemedicine consultations</p>
      </header>

      <form className="card form-row" onSubmit={handleBook}>
        <input placeholder="Patient ID" value={form.patientId} onChange={(e) => setForm({ ...form, patientId: e.target.value })} />
        <input placeholder="Doctor ID" value={form.doctorId} onChange={(e) => setForm({ ...form, doctorId: e.target.value })} />
        <input type="datetime-local" value={form.scheduledAt} onChange={(e) => setForm({ ...form, scheduledAt: e.target.value })} required />
        <select value={form.type} onChange={(e) => setForm({ ...form, type: e.target.value })}>
          <option value="IN_PERSON">In Person</option>
          <option value="TELEMEDICINE">Telemedicine</option>
        </select>
        <input placeholder="Reason" value={form.reason} onChange={(e) => setForm({ ...form, reason: e.target.value })} />
        <button type="submit" className="btn-primary">Book</button>
      </form>

      <div className="card search-row">
        <input placeholder="Load by patient ID" value={patientId} onChange={(e) => setPatientId(e.target.value)} />
        <button type="button" className="btn-primary" onClick={load}>Load</button>
      </div>

      {message && <p className="success">{message}</p>}
      {error && <p className="error-banner">{error}</p>}

      <div className="table-wrap card">
        <table>
          <thead>
            <tr><th>ID</th><th>Doctor</th><th>Scheduled</th><th>Type</th><th>Status</th><th>Meeting</th></tr>
          </thead>
          <tbody>
            {appointments.map((a) => (
              <tr key={a.id}>
                <td>{a.id}</td>
                <td>{a.doctorId}</td>
                <td>{a.scheduledAt}</td>
                <td><span className={`badge ${a.type?.toLowerCase()}`}>{a.type}</span></td>
                <td>{a.status}</td>
                <td>{a.meetingUrl ? <a href={a.meetingUrl} target="_blank" rel="noreferrer">Join</a> : '—'}</td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>

      <style>{`
        .page-header { margin-bottom: 1.5rem; }
        .card { background: var(--surface); border: 1px solid var(--border); border-radius: 12px; padding: 1.25rem; margin-bottom: 1rem; }
        .form-row, .search-row { display: flex; flex-wrap: wrap; gap: 0.75rem; align-items: center; }
        input, select { padding: 0.65rem; border: 1px solid var(--border); border-radius: 8px; background: var(--bg); color: var(--text); }
        .btn-primary { padding: 0.65rem 1rem; border: none; border-radius: 8px; background: var(--primary); color: white; }
        table { width: 100%; border-collapse: collapse; }
        th, td { padding: 0.75rem; border-bottom: 1px solid var(--border); text-align: left; }
        .badge { padding: 0.2rem 0.5rem; border-radius: 4px; font-size: 0.75rem; background: var(--border); }
        .badge.telemedicine { background: rgba(6,182,212,0.25); color: var(--accent); }
        .success { color: var(--success); margin-bottom: 0.75rem; }
        .error-banner { color: var(--danger); }
      `}</style>
    </div>
  );
}
