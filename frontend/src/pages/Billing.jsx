import { useState } from 'react';
import { billingApi } from '../api/client';

export default function Billing() {
  const [patientId, setPatientId] = useState('1');
  const [invoices, setInvoices] = useState([]);
  const [error, setError] = useState('');

  async function loadInvoices() {
    try {
      const res = await billingApi.getByPatient(patientId);
      setInvoices(res.data || []);
      setError('');
    } catch (e) {
      setError(e.message);
    }
  }

  async function createSampleInvoice() {
    try {
      await billingApi.createInvoice({
        patientId: Number(patientId),
        lineItems: [{ description: 'Consultation', quantity: 1, unitPrice: 150 }],
      });
      loadInvoices();
    } catch (e) {
      setError(e.message);
    }
  }

  return (
    <div>
      <header className="page-header row">
        <div>
          <h1>Billing</h1>
          <p>Invoices, payments, and refunds</p>
        </div>
        <div className="row" style={{ gap: '0.5rem' }}>
          <input value={patientId} onChange={(e) => setPatientId(e.target.value)} placeholder="Patient ID" />
          <button type="button" className="btn-primary" onClick={loadInvoices}>Load</button>
          <button type="button" className="btn-ghost" onClick={createSampleInvoice}>+ Invoice</button>
        </div>
      </header>
      {error && <p className="error-banner">{error}</p>}
      <div className="table-wrap card">
        <table>
          <thead>
            <tr><th>Invoice #</th><th>Total</th><th>Paid</th><th>Status</th></tr>
          </thead>
          <tbody>
            {invoices.map((inv) => (
              <tr key={inv.id}>
                <td>{inv.invoiceNumber}</td>
                <td>${inv.totalAmount}</td>
                <td>${inv.paidAmount}</td>
                <td>{inv.status}</td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>
    </div>
  );
}
