import { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { authApi } from '../api/client';

export default function Login() {
  const navigate = useNavigate();
  const [mode, setMode] = useState('login');
  const [error, setError] = useState('');
  const [loading, setLoading] = useState(false);
  const [form, setForm] = useState({
    email: '', password: '', firstName: '', lastName: '',
  });

  async function handleSubmit(e) {
    e.preventDefault();
    setError('');
    setLoading(true);
    try {
      const res = mode === 'login'
        ? await authApi.login(form.email, form.password)
        : await authApi.register({
            email: form.email,
            password: form.password,
            firstName: form.firstName,
            lastName: form.lastName,
          });
      const data = res.data;
      localStorage.setItem('accessToken', data.accessToken);
      localStorage.setItem('user', JSON.stringify({
        email: data.email,
        fullName: data.fullName,
        roles: data.roles,
      }));
      navigate('/');
    } catch (err) {
      setError(err.message);
    } finally {
      setLoading(false);
    }
  }

  return (
    <div className="login-page">
      <div className="login-card">
        <h1>Smart Hospital</h1>
        <p className="subtitle">Management & Telemedicine Platform</p>

        <div className="tabs">
          <button type="button" className={mode === 'login' ? 'active' : ''} onClick={() => setMode('login')}>Login</button>
          <button type="button" className={mode === 'register' ? 'active' : ''} onClick={() => setMode('register')}>Register</button>
        </div>

        <form onSubmit={handleSubmit}>
          {mode === 'register' && (
            <>
              <input placeholder="First name" value={form.firstName} onChange={(e) => setForm({ ...form, firstName: e.target.value })} required />
              <input placeholder="Last name" value={form.lastName} onChange={(e) => setForm({ ...form, lastName: e.target.value })} required />
            </>
          )}
          <input type="email" placeholder="Email" value={form.email} onChange={(e) => setForm({ ...form, email: e.target.value })} required />
          <input type="password" placeholder="Password" value={form.password} onChange={(e) => setForm({ ...form, password: e.target.value })} required minLength={8} />
          {error && <p className="error">{error}</p>}
          <button type="submit" className="btn-primary" disabled={loading}>
            {loading ? 'Please wait...' : mode === 'login' ? 'Sign in' : 'Create account'}
          </button>
        </form>
      </div>
      <style>{`
        .login-page {
          min-height: 100vh; display: flex; align-items: center; justify-content: center;
          background: radial-gradient(ellipse at top, #1e3a5f 0%, var(--bg) 60%);
        }
        .login-card {
          width: 100%; max-width: 400px; background: var(--surface); border: 1px solid var(--border);
          border-radius: 16px; padding: 2rem;
        }
        h1 { font-size: 1.75rem; margin-bottom: 0.25rem; }
        .subtitle { color: var(--muted); margin-bottom: 1.5rem; font-size: 0.9rem; }
        .tabs { display: flex; gap: 0.5rem; margin-bottom: 1.25rem; }
        .tabs button {
          flex: 1; padding: 0.5rem; border: none; background: var(--bg); color: var(--muted);
          border-radius: 8px;
        }
        .tabs button.active { background: var(--primary); color: white; }
        form { display: flex; flex-direction: column; gap: 0.75rem; }
        input {
          padding: 0.75rem 1rem; border: 1px solid var(--border); border-radius: 8px;
          background: var(--bg); color: var(--text);
        }
        input:focus { outline: 2px solid var(--primary); border-color: transparent; }
        .btn-primary {
          margin-top: 0.5rem; padding: 0.85rem; border: none; border-radius: 8px;
          background: var(--primary); color: white; font-weight: 600;
        }
        .btn-primary:hover:not(:disabled) { background: var(--primary-hover); }
        .btn-primary:disabled { opacity: 0.6; }
        .error { color: var(--danger); font-size: 0.85rem; }
      `}</style>
    </div>
  );
}
