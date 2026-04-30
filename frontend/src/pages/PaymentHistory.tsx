import React, { useEffect, useState } from 'react';
import api from '../services/api';
import type { Payment } from '../types';

const PaymentHistory: React.FC = () => {
  const [payments, setPayments] = useState<Payment[]>([]);
  const [loading, setLoading] = useState(true);
  const [startDate, setStartDate] = useState('');
  const [endDate, setEndDate] = useState('');

  const fetchPayments = async () => {
    try {
      let url = '/api/payments';
      if (startDate && endDate) url += `?startDate=${startDate}&endDate=${endDate}`;
      const res = await api.get(url);
      setPayments(res.data);
    } catch (err) { console.error(err); }
    finally { setLoading(false); }
  };

  useEffect(() => { fetchPayments(); }, []);

  const handleFilter = () => { setLoading(true); fetchPayments(); };

  const fmt = (n: number) => new Intl.NumberFormat('bg-BG', { style: 'currency', currency: 'BGN' }).format(n);
  const fmtDate = (d: string) => new Date(d).toLocaleDateString('en-GB', { day: 'numeric', month: 'short', year: 'numeric' });
  const totalPaid = payments.reduce((sum, p) => sum + p.paidAmount, 0);

  const exportCSV = () => {
    const headers = 'Date,Type,Description,Amount,Note\n';
    const rows = payments.map(p =>
      `${p.paymentDate},${p.obligationType || ''},${p.obligationDescription || ''},${p.paidAmount},${p.note || ''}`
    ).join('\n');
    const blob = new Blob([headers + rows], { type: 'text/csv' });
    const url = URL.createObjectURL(blob);
    const a = document.createElement('a');
    a.href = url; a.download = `payments_${new Date().toISOString().split('T')[0]}.csv`;
    a.click(); URL.revokeObjectURL(url);
  };

  if (loading) return <div className="empty-state"><div className="empty-state-icon">⏳</div><p>Loading...</p></div>;

  return (
    <div className="animate-in">
      <div className="page-header">
        <div>
          <h1 className="page-title">Payment History</h1>
          <p className="page-subtitle">Review past payments and export reports</p>
        </div>
        <button className="btn btn-secondary" onClick={exportCSV} disabled={payments.length === 0}>📥 Export CSV</button>
      </div>

      {/* Filters */}
      <div className="card" style={{ marginBottom: 20 }}>
        <div className="flex items-center gap-16" style={{ flexWrap: 'wrap' }}>
          <div className="form-group" style={{ flex: 1, minWidth: 160 }}>
            <label className="form-label">Start Date</label>
            <input type="date" className="form-input" value={startDate} onChange={e => setStartDate(e.target.value)} />
          </div>
          <div className="form-group" style={{ flex: 1, minWidth: 160 }}>
            <label className="form-label">End Date</label>
            <input type="date" className="form-input" value={endDate} onChange={e => setEndDate(e.target.value)} />
          </div>
          <button className="btn btn-primary" onClick={handleFilter} style={{ alignSelf: 'flex-end' }}>Filter</button>
        </div>
      </div>

      {/* Summary */}
      <div className="stat-card" style={{ marginBottom: 20 }}>
        <div className="stat-icon" style={{ background: 'var(--success-bg)', color: 'var(--success)' }}>💳</div>
        <div className="stat-content">
          <div className="stat-value">{fmt(totalPaid)}</div>
          <div className="stat-label">Total Paid ({payments.length} payments)</div>
        </div>
      </div>

      {/* Table */}
      {payments.length === 0 ? (
        <div className="empty-state"><div className="empty-state-icon">💳</div><div className="empty-state-title">No payments found</div><p>Payments will appear here when you mark obligations as paid</p></div>
      ) : (
        <div className="table-container">
          <table>
            <thead><tr><th>Date</th><th>Type</th><th>Description</th><th>Amount</th><th>Note</th></tr></thead>
            <tbody>
              {payments.map(p => (
                <tr key={p.id}>
                  <td>{fmtDate(p.paymentDate)}</td>
                  <td>{p.obligationType?.replace(/_/g, ' ') || '—'}</td>
                  <td>{p.obligationDescription || '—'}</td>
                  <td style={{ fontWeight: 600, color: 'var(--success)' }}>{fmt(p.paidAmount)}</td>
                  <td>{p.note || '—'}</td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}
    </div>
  );
};

export default PaymentHistory;
