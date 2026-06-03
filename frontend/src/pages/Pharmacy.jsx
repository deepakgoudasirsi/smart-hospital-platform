import { useEffect, useState } from 'react';
import { pharmacyApi } from '../api/client';

export default function Pharmacy() {
  const [inventory, setInventory] = useState([]);
  const [lowStock, setLowStock] = useState([]);
  const [error, setError] = useState('');

  useEffect(() => {
    Promise.all([pharmacyApi.inventory(), pharmacyApi.lowStock()])
      .then(([inv, low]) => {
        setInventory(inv.data || []);
        setLowStock(low.data || []);
      })
      .catch((e) => setError(e.message));
  }, []);

  return (
    <div>
      <header className="page-header">
        <h1>Pharmacy</h1>
        <p>Medicine inventory and stock alerts</p>
      </header>

      {error && <p className="error-banner">{error}</p>}

      {lowStock.length > 0 && (
        <div className="alert-card">
          <strong>Low stock alert:</strong> {lowStock.map((m) => m.name).join(', ')}
        </div>
      )}

      <div className="table-wrap card">
        <table>
          <thead>
            <tr><th>SKU</th><th>Name</th><th>Category</th><th>Stock</th><th>Reorder</th><th>Price</th></tr>
          </thead>
          <tbody>
            {inventory.map((m) => (
              <tr key={m.id} className={m.stockQuantity <= m.reorderLevel ? 'low' : ''}>
                <td>{m.sku}</td>
                <td>{m.name}</td>
                <td>{m.category || '—'}</td>
                <td>{m.stockQuantity}</td>
                <td>{m.reorderLevel}</td>
                <td>${m.unitPrice}</td>
              </tr>
            ))}
            {inventory.length === 0 && <tr><td colSpan={6} className="empty">No medicines in inventory</td></tr>}
          </tbody>
        </table>
      </div>

      <style>{`
        .page-header { margin-bottom: 1.5rem; }
        .alert-card {
          background: rgba(245,158,11,0.15); border: 1px solid var(--warning);
          color: var(--warning); padding: 1rem; border-radius: 8px; margin-bottom: 1rem;
        }
        .card { background: var(--surface); border: 1px solid var(--border); border-radius: 12px; padding: 1.25rem; }
        table { width: 100%; border-collapse: collapse; }
        th, td { padding: 0.75rem; border-bottom: 1px solid var(--border); text-align: left; }
        tr.low td { color: var(--warning); }
        .empty { color: var(--muted); text-align: center; }
        .error-banner { color: var(--danger); }
      `}</style>
    </div>
  );
}
