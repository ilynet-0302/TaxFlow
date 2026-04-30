import React, { useEffect, useState } from 'react';
import api from '../services/api';
import { ObligationType, UserType, RecurrenceType } from '../types';
import type { TaxRule } from '../types';

const AdminTaxRules: React.FC = () => {
  const [rules, setRules] = useState<TaxRule[]>([]);
  const [loading, setLoading] = useState(true);
  const [showModal, setShowModal] = useState(false);
  const [editItem, setEditItem] = useState<TaxRule | null>(null);

  // Form
  const [fName, setFName] = useState('');
  const [fOblType, setFOblType] = useState<ObligationType>(ObligationType.INCOME_TAX);
  const [fUserType, setFUserType] = useState<string>('');
  const [fRate, setFRate] = useState('');
  const [fFixed, setFFixed] = useState('');
  const [fDueDay, setFDueDay] = useState('');
  const [fDueMonth, setFDueMonth] = useState('');
  const [fRecurrence, setFRecurrence] = useState<string>('');
  const [fDescription, setFDescription] = useState('');
  const [fEnabled, setFEnabled] = useState(true);

  const fetchRules = async () => {
    try { const res = await api.get('/api/admin/tax-rules'); setRules(res.data); }
    catch (err) { console.error(err); }
    finally { setLoading(false); }
  };

  useEffect(() => { fetchRules(); }, []);

  const openCreate = () => {
    setEditItem(null); setFName(''); setFOblType(ObligationType.INCOME_TAX); setFUserType('');
    setFRate(''); setFFixed(''); setFDueDay(''); setFDueMonth(''); setFRecurrence('');
    setFDescription(''); setFEnabled(true); setShowModal(true);
  };

  const openEdit = (r: TaxRule) => {
    setEditItem(r); setFName(r.name); setFOblType(r.obligationType); setFUserType(r.userType || '');
    setFRate(r.rate?.toString() || ''); setFFixed(r.fixedAmount?.toString() || '');
    setFDueDay(r.dueDay?.toString() || ''); setFDueMonth(r.dueMonth?.toString() || '');
    setFRecurrence(r.recurrenceType || ''); setFDescription(r.description || '');
    setFEnabled(r.enabled); setShowModal(true);
  };

  const handleSave = async (e: React.FormEvent) => {
    e.preventDefault();
    const body: any = {
      name: fName, obligationType: fOblType, enabled: fEnabled, description: fDescription,
      userType: fUserType || null, rate: fRate ? parseFloat(fRate) : null,
      fixedAmount: fFixed ? parseFloat(fFixed) : null, dueDay: fDueDay ? parseInt(fDueDay) : null,
      dueMonth: fDueMonth ? parseInt(fDueMonth) : null, recurrenceType: fRecurrence || null,
    };
    try {
      if (editItem) await api.put(`/api/admin/tax-rules/${editItem.id}`, body);
      else await api.post('/api/admin/tax-rules', body);
      setShowModal(false); fetchRules();
    } catch (err) { console.error(err); }
  };

  const handleToggle = async (id: number, enabled: boolean) => {
    try {
      await api.patch(`/api/admin/tax-rules/${id}/${enabled ? 'disable' : 'enable'}`);
      fetchRules();
    } catch (err) { console.error(err); }
  };

  const handleDelete = async (id: number) => {
    if (!confirm('Delete this tax rule?')) return;
    try { await api.delete(`/api/admin/tax-rules/${id}`); fetchRules(); }
    catch (err) { console.error(err); }
  };

  if (loading) return <div className="empty-state"><div className="empty-state-icon">⏳</div><p>Loading...</p></div>;

  return (
    <div className="animate-in">
      <div className="page-header">
        <div>
          <h1 className="page-title">Admin: Tax Rules</h1>
          <p className="page-subtitle">Manage configurable tax and obligation rules</p>
        </div>
        <button className="btn btn-primary" onClick={openCreate}>+ New Rule</button>
      </div>

      <div className="table-container">
        <table>
          <thead><tr><th>Name</th><th>Type</th><th>User Type</th><th>Rate / Fixed</th><th>Recurrence</th><th>Status</th><th>Actions</th></tr></thead>
          <tbody>
            {rules.map(r => (
              <tr key={r.id}>
                <td style={{ fontWeight: 500 }}>{r.name}</td>
                <td>{r.obligationType.replace(/_/g, ' ')}</td>
                <td>{r.userType?.replace(/_/g, ' ') || 'All'}</td>
                <td>{r.rate ? `${r.rate}%` : r.fixedAmount ? `${r.fixedAmount} BGN` : '—'}</td>
                <td>{r.recurrenceType || '—'}</td>
                <td>
                  <span className={`badge ${r.enabled ? 'badge-paid' : 'badge-cancelled'}`}
                    style={{ cursor: 'pointer' }} onClick={() => handleToggle(r.id, r.enabled)}>
                    {r.enabled ? 'Active' : 'Disabled'}
                  </span>
                </td>
                <td>
                  <div className="flex gap-8">
                    <button className="btn btn-sm btn-ghost" onClick={() => openEdit(r)}>Edit</button>
                    <button className="btn btn-sm btn-danger" onClick={() => handleDelete(r.id)}>×</button>
                  </div>
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>

      {showModal && (
        <div className="modal-overlay" onClick={() => setShowModal(false)}>
          <div className="modal-content" onClick={e => e.stopPropagation()} style={{ maxWidth: 560 }}>
            <div className="modal-header">
              <h3>{editItem ? 'Edit Tax Rule' : 'New Tax Rule'}</h3>
              <button className="modal-close" onClick={() => setShowModal(false)}>×</button>
            </div>
            <form onSubmit={handleSave} className="flex flex-col gap-16">
              <div className="form-group">
                <label className="form-label">Name</label>
                <input className="form-input" value={fName} onChange={e => setFName(e.target.value)} required />
              </div>
              <div className="grid grid-2">
                <div className="form-group">
                  <label className="form-label">Obligation Type</label>
                  <select className="form-select" value={fOblType} onChange={e => setFOblType(e.target.value as ObligationType)}>
                    {Object.values(ObligationType).map(t => <option key={t} value={t}>{t.replace(/_/g, ' ')}</option>)}
                  </select>
                </div>
                <div className="form-group">
                  <label className="form-label">User Type</label>
                  <select className="form-select" value={fUserType} onChange={e => setFUserType(e.target.value)}>
                    <option value="">All users</option>
                    {Object.values(UserType).map(t => <option key={t} value={t}>{t.replace(/_/g, ' ')}</option>)}
                  </select>
                </div>
              </div>
              <div className="grid grid-2">
                <div className="form-group"><label className="form-label">Rate (%)</label><input type="number" className="form-input" value={fRate} onChange={e => setFRate(e.target.value)} step="0.01" /></div>
                <div className="form-group"><label className="form-label">Fixed Amount</label><input type="number" className="form-input" value={fFixed} onChange={e => setFFixed(e.target.value)} step="0.01" /></div>
              </div>
              <div className="grid grid-3" style={{ gridTemplateColumns: '1fr 1fr 1fr' }}>
                <div className="form-group"><label className="form-label">Due Day</label><input type="number" className="form-input" value={fDueDay} onChange={e => setFDueDay(e.target.value)} min="1" max="31" /></div>
                <div className="form-group"><label className="form-label">Due Month</label><input type="number" className="form-input" value={fDueMonth} onChange={e => setFDueMonth(e.target.value)} min="1" max="12" /></div>
                <div className="form-group"><label className="form-label">Recurrence</label>
                  <select className="form-select" value={fRecurrence} onChange={e => setFRecurrence(e.target.value)}>
                    <option value="">None</option>
                    {Object.values(RecurrenceType).map(t => <option key={t} value={t}>{t}</option>)}
                  </select>
                </div>
              </div>
              <div className="form-group"><label className="form-label">Description</label><textarea className="form-textarea" value={fDescription} onChange={e => setFDescription(e.target.value)} /></div>
              <div className="flex items-center gap-8">
                <input type="checkbox" id="rule-enabled" checked={fEnabled} onChange={e => setFEnabled(e.target.checked)} />
                <label htmlFor="rule-enabled" style={{ fontSize: '0.875rem', color: 'var(--text-secondary)' }}>Enabled</label>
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

export default AdminTaxRules;
