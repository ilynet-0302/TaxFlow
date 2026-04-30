import React, { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import api from '../services/api';
import type { DashboardData, Obligation } from '../types';

const Dashboard: React.FC = () => {
  const [data, setData] = useState<DashboardData | null>(null);
  const [recentObligations, setRecentObligations] = useState<Obligation[]>([]);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    const fetchData = async () => {
      try {
        const [dashRes, oblRes] = await Promise.all([
          api.get('/api/dashboard'),
          api.get('/api/obligations'),
        ]);
        setData(dashRes.data);
        setRecentObligations(oblRes.data.slice(0, 5));
      } catch (err) {
        console.error('Failed to load dashboard', err);
      } finally {
        setLoading(false);
      }
    };
    fetchData();
  }, []);

  const formatCurrency = (n: number) => new Intl.NumberFormat('bg-BG', { style: 'currency', currency: 'BGN' }).format(n);
  const formatDate = (d: string | null) => d ? new Date(d).toLocaleDateString('en-GB', { day: 'numeric', month: 'short', year: 'numeric' }) : '—';
  const statusClass = (s: string) => `badge badge-${s.toLowerCase().replace('_', '-')}`;

  if (loading) return <div className="empty-state"><div className="empty-state-icon">⏳</div><p>Loading dashboard...</p></div>;

  return (
    <div className="animate-in">
      <div className="page-header">
        <div>
          <h1 className="page-title">Dashboard</h1>
          <p className="page-subtitle">Overview of your financial obligations</p>
        </div>
        <div className="flex gap-8">
          <Link to="/calculator" className="btn btn-secondary">🧮 Calculator</Link>
          <Link to="/obligations" className="btn btn-primary">+ Add Obligation</Link>
        </div>
      </div>

      {/* Stat Cards */}
      <div className="grid grid-4" style={{ marginBottom: 28 }}>
        <div className="stat-card">
          <div className="stat-icon" style={{ background: 'var(--danger-bg)', color: 'var(--danger)' }}>💰</div>
          <div className="stat-content">
            <div className="stat-value">{data ? formatCurrency(data.totalUnpaid) : '—'}</div>
            <div className="stat-label">Total Unpaid</div>
          </div>
        </div>
        <div className="stat-card">
          <div className="stat-icon" style={{ background: 'var(--success-bg)', color: 'var(--success)' }}>✅</div>
          <div className="stat-content">
            <div className="stat-value">{data ? formatCurrency(data.totalPaidThisYear) : '—'}</div>
            <div className="stat-label">Paid This Year</div>
          </div>
        </div>
        <div className="stat-card">
          <div className="stat-icon" style={{ background: 'var(--warning-bg)', color: 'var(--warning)' }}>📅</div>
          <div className="stat-content">
            <div className="stat-value">{data?.nextDeadline ? formatDate(data.nextDeadline) : 'None'}</div>
            <div className="stat-label">Next Deadline</div>
          </div>
        </div>
        <div className="stat-card">
          <div className="stat-icon" style={{ background: 'var(--danger-bg)', color: 'var(--danger)' }}>⚠️</div>
          <div className="stat-content">
            <div className="stat-value">{data?.overdueCount ?? 0}</div>
            <div className="stat-label">Overdue</div>
          </div>
        </div>
      </div>

      {/* Additional stats row */}
      <div className="grid grid-2" style={{ marginBottom: 28 }}>
        <div className="stat-card">
          <div className="stat-icon" style={{ background: 'var(--info-bg)', color: 'var(--info)' }}>📋</div>
          <div className="stat-content">
            <div className="stat-value">{data?.dueThisMonthCount ?? 0}</div>
            <div className="stat-label">Due This Month</div>
          </div>
        </div>
        <div className="stat-card">
          <div className="stat-icon" style={{ background: 'var(--accent-primary-bg)', color: 'var(--accent-primary)' }}>🔔</div>
          <div className="stat-content">
            <div className="stat-value">{data?.pendingReminders ?? 0}</div>
            <div className="stat-label">Pending Reminders</div>
          </div>
        </div>
      </div>

      {/* Recent Obligations */}
      <div className="card">
        <div className="flex items-center justify-between" style={{ marginBottom: 16 }}>
          <h3>Recent Obligations</h3>
          <Link to="/obligations" className="btn btn-ghost btn-sm">View All →</Link>
        </div>

        {recentObligations.length === 0 ? (
          <div className="empty-state">
            <div className="empty-state-icon">📋</div>
            <div className="empty-state-title">No obligations yet</div>
            <p>Create your first obligation to get started</p>
          </div>
        ) : (
          <div className="table-container">
            <table>
              <thead>
                <tr>
                  <th>Type</th>
                  <th>Description</th>
                  <th>Amount</th>
                  <th>Due Date</th>
                  <th>Status</th>
                </tr>
              </thead>
              <tbody>
                {recentObligations.map(o => (
                  <tr key={o.id}>
                    <td>{o.obligationType.replace(/_/g, ' ')}</td>
                    <td>{o.description || '—'}</td>
                    <td style={{ fontWeight: 600 }}>{formatCurrency(o.amount)}</td>
                    <td>{formatDate(o.dueDate)}</td>
                    <td><span className={statusClass(o.status)}>{o.status.replace('_', ' ')}</span></td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )}
      </div>

      {/* Disclaimer */}
      <div className="disclaimer" style={{ marginTop: 28 }}>
        ⚠️ This application provides estimated tax calculations and deadline tracking for informational purposes only. It does not replace professional accounting, tax, or legal advice.
      </div>
    </div>
  );
};

export default Dashboard;
