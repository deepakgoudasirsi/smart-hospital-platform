import { useEffect, useState } from 'react';
import { analyticsApi } from '../api/client';

export default function Dashboard() {
  const [data, setData] = useState(null);
  const [error, setError] = useState('');

  useEffect(() => {
    analyticsApi.dashboard()
      .then((res) => setData(res.data))
      .catch((e) => setError(e.message));
  }, []);

  const stats = data ? [
    { label: 'Appointments Today', value: data.totalAppointmentsToday, color: 'var(--primary)' },
    { label: 'Completed', value: data.completedAppointmentsToday, color: 'var(--success)' },
    { label: 'Cancelled', value: data.cancelledAppointmentsToday, color: 'var(--danger)' },
    { label: 'Total Patients', value: data.totalPatients, color: 'var(--accent)' },
    { label: 'Revenue Today', value: `$${Number(data.revenueToday).toFixed(2)}`, color: 'var(--warning)' },
    { label: 'Revenue (Month)', value: `$${Number(data.revenueThisMonth).toFixed(2)}`, color: 'var(--warning)' },
  ] : [];

  return (
    <div>
      <header className="page-header">
        <h1>Analytics Dashboard</h1>
        <p>Real-time hospital operations overview</p>
      </header>

      {error && <p className="error-banner">{error}</p>}

      <div className="stats-grid">
        {stats.map((s) => (
          <div key={s.label} className="stat-card" style={{ borderLeftColor: s.color }}>
            <span className="stat-label">{s.label}</span>
            <span className="stat-value">{s.value}</span>
          </div>
        ))}
      </div>

      {!data && !error && <p className="loading">Loading metrics...</p>}

      <style>{`
        .page-header { margin-bottom: 2rem; }
        .page-header h1 { font-size: 1.75rem; }
        .page-header p { color: var(--muted); }
        .stats-grid {
          display: grid; grid-template-columns: repeat(auto-fill, minmax(200px, 1fr)); gap: 1rem;
        }
        .stat-card {
          background: var(--surface); border: 1px solid var(--border); border-left: 4px solid;
          border-radius: 12px; padding: 1.25rem;
        }
        .stat-label { display: block; color: var(--muted); font-size: 0.85rem; margin-bottom: 0.5rem; }
        .stat-value { font-size: 1.75rem; font-weight: 700; }
        .error-banner { background: rgba(239,68,68,0.15); color: var(--danger); padding: 1rem; border-radius: 8px; }
        .loading { color: var(--muted); }
      `}</style>
    </div>
  );
}
