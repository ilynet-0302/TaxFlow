import React, { useEffect, useState } from 'react';
import api from '../services/api';
import { UserType } from '../types';
import type { UserProfile } from '../types';

const Profile: React.FC = () => {
  const [profile, setProfile] = useState<UserProfile | null>(null);
  const [loading, setLoading] = useState(true);
  const [saving, setSaving] = useState(false);
  const [success, setSuccess] = useState(false);

  const [userType, setUserType] = useState<string>('');
  const [monthlyIncome, setMonthlyIncome] = useState('');
  const [yearlyIncome, setYearlyIncome] = useState('');
  const [hasProperty, setHasProperty] = useState(false);
  const [hasVehicle, setHasVehicle] = useState(false);
  const [selfEmployed, setSelfEmployed] = useState(false);
  const [remindersEnabled, setRemindersEnabled] = useState(true);

  useEffect(() => {
    const fetchProfile = async () => {
      try {
        const res = await api.get('/api/profile');
        const p = res.data;
        setProfile(p);
        setUserType(p.userType || '');
        setMonthlyIncome(p.monthlyIncomeEstimate?.toString() || '');
        setYearlyIncome(p.yearlyIncomeEstimate?.toString() || '');
        setHasProperty(p.hasProperty || false);
        setHasVehicle(p.hasVehicle || false);
        setSelfEmployed(p.selfEmployed || false);
        setRemindersEnabled(p.remindersEnabled ?? true);
      } catch (err) { console.error(err); }
      finally { setLoading(false); }
    };
    fetchProfile();
  }, []);

  const handleSave = async (e: React.FormEvent) => {
    e.preventDefault();
    setSaving(true); setSuccess(false);
    try {
      await api.put('/api/profile', {
        userType: userType || null,
        monthlyIncomeEstimate: monthlyIncome ? parseFloat(monthlyIncome) : null,
        yearlyIncomeEstimate: yearlyIncome ? parseFloat(yearlyIncome) : null,
        hasProperty, hasVehicle, selfEmployed, remindersEnabled,
      });
      setSuccess(true);
      setTimeout(() => setSuccess(false), 3000);
    } catch (err) { console.error(err); }
    finally { setSaving(false); }
  };

  if (loading) return <div className="empty-state"><div className="empty-state-icon">⏳</div><p>Loading...</p></div>;

  return (
    <div className="animate-in">
      <div className="page-header">
        <div>
          <h1 className="page-title">Profile Settings</h1>
          <p className="page-subtitle">Update your profile information for personalized obligations</p>
        </div>
      </div>

      <div className="card" style={{ maxWidth: 640 }}>
        {success && <div className="disclaimer" style={{ marginBottom: 20, background: 'var(--success-bg)', borderColor: 'var(--success-border)', color: 'var(--success)' }}>✓ Profile updated successfully</div>}

        <form onSubmit={handleSave} className="flex flex-col gap-20">
          <div className="form-group">
            <label className="form-label">User Type</label>
            <select className="form-select" value={userType} onChange={e => setUserType(e.target.value)}>
              <option value="">Select type...</option>
              {Object.values(UserType).map(t => <option key={t} value={t}>{t.replace(/_/g, ' ')}</option>)}
            </select>
          </div>

          <div className="grid grid-2">
            <div className="form-group">
              <label className="form-label">Monthly Income (BGN)</label>
              <input type="number" className="form-input" value={monthlyIncome} onChange={e => setMonthlyIncome(e.target.value)} placeholder="e.g. 3000" />
            </div>
            <div className="form-group">
              <label className="form-label">Yearly Income (BGN)</label>
              <input type="number" className="form-input" value={yearlyIncome} onChange={e => setYearlyIncome(e.target.value)} placeholder="e.g. 36000" />
            </div>
          </div>

          <div>
            <div className="form-label" style={{ marginBottom: 12 }}>Properties & Assets</div>
            <div className="flex flex-col gap-12">
              <label className="flex items-center gap-8" style={{ cursor: 'pointer' }}>
                <input type="checkbox" checked={hasProperty} onChange={e => setHasProperty(e.target.checked)} />
                <span style={{ fontSize: '0.875rem' }}>I own property</span>
              </label>
              <label className="flex items-center gap-8" style={{ cursor: 'pointer' }}>
                <input type="checkbox" checked={hasVehicle} onChange={e => setHasVehicle(e.target.checked)} />
                <span style={{ fontSize: '0.875rem' }}>I own a vehicle</span>
              </label>
              <label className="flex items-center gap-8" style={{ cursor: 'pointer' }}>
                <input type="checkbox" checked={selfEmployed} onChange={e => setSelfEmployed(e.target.checked)} />
                <span style={{ fontSize: '0.875rem' }}>I am self-employed</span>
              </label>
            </div>
          </div>

          <div>
            <div className="form-label" style={{ marginBottom: 12 }}>Notifications</div>
            <label className="flex items-center gap-8" style={{ cursor: 'pointer' }}>
              <input type="checkbox" checked={remindersEnabled} onChange={e => setRemindersEnabled(e.target.checked)} />
              <span style={{ fontSize: '0.875rem' }}>Enable deadline reminders</span>
            </label>
          </div>

          <button type="submit" className="btn btn-primary" disabled={saving}>
            {saving ? 'Saving...' : 'Save Changes'}
          </button>
        </form>
      </div>
    </div>
  );
};

export default Profile;
