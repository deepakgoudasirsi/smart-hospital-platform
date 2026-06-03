import { NavLink, Outlet, useNavigate } from 'react-router-dom';

const nav = [
  { to: '/', label: 'Dashboard', end: true },
  { to: '/patients', label: 'Patients' },
  { to: '/appointments', label: 'Appointments' },
  { to: '/pharmacy', label: 'Pharmacy' },
  { to: '/doctors', label: 'Doctors' },
  { to: '/billing', label: 'Billing' },
];

export default function Layout() {
  const navigate = useNavigate();
  const user = JSON.parse(localStorage.getItem('user') || '{}');

  function logout() {
    localStorage.removeItem('accessToken');
    localStorage.removeItem('user');
    navigate('/login');
  }

  return (
    <div className="layout">
      <aside className="sidebar">
        <div className="brand">
          <span className="brand-icon">+</span>
          <div>
            <strong>Smart Hospital</strong>
            <small>Telemedicine Platform</small>
          </div>
        </div>
        <nav>
          {nav.map((item) => (
            <NavLink key={item.to} to={item.to} end={item.end} className={({ isActive }) => (isActive ? 'nav-link active' : 'nav-link')}>
              {item.label}
            </NavLink>
          ))}
        </nav>
        <div className="sidebar-footer">
          <span>{user.fullName || user.email || 'User'}</span>
          <button type="button" className="btn-ghost" onClick={logout}>Logout</button>
        </div>
      </aside>
      <main className="main">
        <Outlet />
      </main>
      <style>{`
        .layout { display: flex; min-height: 100vh; }
        .sidebar {
          width: 240px; background: var(--surface); border-right: 1px solid var(--border);
          display: flex; flex-direction: column; padding: 1.5rem 1rem;
        }
        .brand { display: flex; gap: 0.75rem; align-items: center; margin-bottom: 2rem; }
        .brand-icon {
          width: 40px; height: 40px; background: var(--primary); border-radius: 10px;
          display: flex; align-items: center; justify-content: center; font-size: 1.5rem; font-weight: 700;
        }
        .brand small { display: block; color: var(--muted); font-size: 0.75rem; }
        nav { display: flex; flex-direction: column; gap: 0.25rem; flex: 1; }
        .nav-link {
          padding: 0.65rem 0.85rem; border-radius: 8px; color: var(--muted); transition: all 0.15s;
        }
        .nav-link:hover { background: var(--surface-hover); color: var(--text); }
        .nav-link.active { background: var(--primary); color: white; }
        .sidebar-footer {
          border-top: 1px solid var(--border); padding-top: 1rem;
          display: flex; flex-direction: column; gap: 0.5rem; font-size: 0.85rem; color: var(--muted);
        }
        .main { flex: 1; padding: 2rem; overflow: auto; }
        .btn-ghost {
          background: transparent; border: 1px solid var(--border); color: var(--text);
          padding: 0.4rem 0.75rem; border-radius: 6px; font-size: 0.85rem;
        }
        .btn-ghost:hover { border-color: var(--danger); color: var(--danger); }
      `}</style>
    </div>
  );
}
