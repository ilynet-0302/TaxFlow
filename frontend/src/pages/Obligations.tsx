import React, { useEffect, useState } from 'react';
import api from '../services/api';
import { ObligationStatus, ObligationType } from '../types';
import type { Obligation } from '../types';

const Obligations: React.FC = () => {
  const [obligations, setObligations] = useState<Obligation[]>([]);
  const [filter, setFilter] = useState<string>('ALL');
  const [loading, setLoading] = useState(true);
  const [showModal, setShowModal] = useState(false);
  const [editItem, setEditItem] = useState<Obligation | null>(null);

  // Form state
  const [formType, setFormType] = useState<ObligationType>(ObligationType.INCOME_TAX);
  const [formAmount, setFormAmount] = useState('');
  const [formDueDate, setFormDueDate] = useState('');
  const [formDescription, setFormDescription] = useState('');
  const [formNotes, setFormNotes] = useState('');

  const fetchObligations = async () => {
    try {
      const res = await api.get('/api/obligations');
      setObligations(res.data);
    } catch (err) { console.error(err); }
    finally { setLoading(false); }
  };

  useEffect(() => { fetchObligations(); }, []);

  const filtered = filter === 'ALL' ? obligations : obligations.filter(o => o.status === filter);
  const fmt = (n: number) => new Intl.NumberFormat('bg-BG', { style: 'currency', currency: 'BGN' }).format(n);
  const fmtDate = (d: string) => new Date(d).toLocaleDateString('en-GB', { day: 'numeric', month: 'short', year: 'numeric' });

  const openCreate = () => {
    setEditItem(null); setFormType(ObligationType.INCOME_TAX);
    setFormAmount(''); setFormDueDate(''); setFormDescription(''); setFormNotes('');
    setShowModal(true);
  };

  const openEdit = (o: Obligation) => {
    setEditItem(o); setFormType(o.obligationType);
    setFormAmount(String(o.amount)); setFormDueDate(o.dueDate);
    setFormDescription(o.description || ''); setFormNotes(o.notes || '');
    setShowModal(true);
  };

  const handleSave = async (e: React.FormEvent) => {
    e.preventDefault();
    const body = { obligationType: formType, amount: parseFloat(formAmount), dueDate: formDueDate, description: formDescription, notes: formNotes, status: editItem?.status || 'UPCOMING' };
    try {
      if (editItem) { await api.put(`/api/obligations/${editItem.id}`, body); }
      else { await api.post('/api/obligations', body); }
      setShowModal(false);
      fetchObligations();
    } catch (err) { console.error(err); }
  };

  const handleMarkPaid = async (id: number) => {
    try { await api.patch(`/api/obligations/${id}/mark-paid`); fetchObligations(); }
    catch (err) { console.error(err); }
  };

  const handleDelete = async (id: number) => {
    if (!confirm('Delete this obligation?')) return;
    try { await api.delete(`/api/obligations/${id}`); fetchObligations(); }
    catch (err) { console.error(err); }
  };

  if (loading) return <div className="empty-state"><div className="empty-state-icon">⏳</div><p>Loading...</p></div>;

  return (
    <div className="animate-in">
      <div className="page-header">
        <div>
          <h1 className="page-title">Obligations</h1>
          <p className="page-subtitle">View, create, and manage your financial obligations</p>
        </div>
        <button className="btn btn-primary" onClick={openCreate}>+ New Obligation</button>
      </div>

      {/* Filter Tabs */}
      <div className="tabs" style={{ marginBottom: 20 }}>
        {['ALL', ...Object.values(ObligationStatus)].map(s => (
          <button key={s} className={`tab ${filter === s ? 'active' : ''}`} onClick={() => setFilter(s)}>
            {s.replace(/_/g, ' ')} {s !== 'ALL' && `(${obligations.filter(o => o.status === s).length})`}
          </button>
        ))}
      </div>

      {filtered.length === 0 ? (
        <div className="empty-state"><div className="empty-state-icon">📋</div><div className="empty-state-title">No obligations found</div></div>
      ) : (
        <div className="table-container">
          <table>
            <thead><tr><th>Type</th><th>Description</th><th>Amount</th><th>Due Date</th><th>Status</th><th>Actions</th></tr></thead>
            <tbody>
              {filtered.map(o => (
                <tr key={o.id}>
                  <td>{o.obligationType.replace(/_/g, ' ')}</td>
                  <td>{o.description || '—'}</td>
                  <td style={{ fontWeight: 600 }}>{fmt(o.amount)}</td>
                  <td>{fmtDate(o.dueDate)}</td>
                  <td><span className={`badge badge-${o.status.toLowerCase().replace('_', '-')}`}>{o.status.replace('_', ' ')}</span></td>
                  <td>
                    <div className="flex gap-8">
                      {o.status !== 'PAID' && o.status !== 'CANCELLED' && (
                        <button className="btn btn-sm btn-secondary" onClick={() => handleMarkPaid(o.id)}>✓ Pay</button>
                      )}
                      <button className="btn btn-sm btn-ghost" onClick={() => openEdit(o)}>Edit</button>
                      <button className="btn btn-sm btn-danger" onClick={() => handleDelete(o.id)}>×</button>
                    </div>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}

      {/* Modal */}
      {showModal && (
        <div className="modal-overlay" onClick={() => setShowModal(false)}>
          <div className="modal-content" onClick={e => e.stopPropagation()}>
            <div className="modal-header">
              <h3>{editItem ? 'Edit Obligation' : 'New Obligation'}</h3>
              <button className="modal-close" onClick={() => setShowModal(false)}>×</button>
            </div>
            <form onSubmit={handleSave} className="flex flex-col gap-16">
              <div className="form-group">
                <label className="form-label">Type</label>
                <select className="form-select" value={formType} onChange={e => setFormType(e.target.value as ObligationType)}>
                  {Object.values(ObligationType).map(t => <option key={t} value={t}>{t.replace(/_/g, ' ')}</option>)}
                </select>
              </div>
              <div className="form-group">
                <label className="form-label">Amount (BGN)</label>
                <input type="number" className="form-input" value={formAmount} onChange={e => setFormAmount(e.target.value)} required min="0" step="0.01" />
              </div>
              <div className="form-group">
                <label className="form-label">Due Date</label>
                <input type="date" className="form-input" value={formDueDate} onChange={e => setFormDueDate(e.target.value)} required />
              </div>
              <div className="form-group">
                <label className="form-label">Description</label>
                <input type="text" className="form-input" value={formDescription} onChange={e => setFormDescription(e.target.value)} placeholder="Optional description" />
              </div>
              <div className="form-group">
                <label className="form-label">Notes</label>
                <textarea className="form-textarea" value={formNotes} onChange={e => setFormNotes(e.target.value)} placeholder="Optional notes" />
              </div>
              <div className="flex gap-8" style={{ justifyContent: 'flex-end' }}>
                <button type="button" className="btn btn-secondary" onClick={() => setShowModal(false)}>Cancel</button>
                <button type="submit" className="btn btn-primary">{editItem ? 'Update' : 'Create'}</button>
              </div>
            </form>
          </div>
        </div>
      )}
    </div>
  );
};

export default Obligations;
