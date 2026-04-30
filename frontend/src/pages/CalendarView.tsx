import React, { useEffect, useState } from 'react';
import api from '../services/api';
import type { Obligation } from '../types';

const CalendarView: React.FC = () => {
  const [obligations, setObligations] = useState<Obligation[]>([]);
  const [currentDate, setCurrentDate] = useState(new Date());
  const [selectedDay, setSelectedDay] = useState<number | null>(null);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    const fetchObligations = async () => {
      try {
        const year = currentDate.getFullYear();
        const month = currentDate.getMonth();
        const start = new Date(year, month, 1).toISOString().split('T')[0];
        const end = new Date(year, month + 1, 0).toISOString().split('T')[0];
        const res = await api.get(`/api/obligations?startDate=${start}&endDate=${end}`);
        setObligations(res.data);
      } catch { /* fallback: get all */ 
        try { const res = await api.get('/api/obligations'); setObligations(res.data); } catch {}
      }
      setLoading(false);
    };
    fetchObligations();
  }, [currentDate]);

  const year = currentDate.getFullYear();
  const month = currentDate.getMonth();
  const firstDay = new Date(year, month, 1).getDay();
  const daysInMonth = new Date(year, month + 1, 0).getDate();
  const today = new Date();

  const prevMonth = () => setCurrentDate(new Date(year, month - 1, 1));
  const nextMonth = () => setCurrentDate(new Date(year, month + 1, 1));

  const getObligationsForDay = (day: number) => {
    const dateStr = `${year}-${String(month + 1).padStart(2, '0')}-${String(day).padStart(2, '0')}`;
    return obligations.filter(o => o.dueDate === dateStr);
  };

  const dotClass = (status: string) => {
    switch (status) {
      case 'OVERDUE': return 'dot-overdue';
      case 'DUE_SOON': return 'dot-due-soon';
      case 'PAID': return 'dot-paid';
      default: return 'dot-upcoming';
    }
  };

  const fmt = (n: number) => new Intl.NumberFormat('bg-BG', { style: 'currency', currency: 'BGN' }).format(n);
  const monthName = currentDate.toLocaleDateString('en-US', { month: 'long', year: 'numeric' });

  // Build calendar grid
  const cells: (number | null)[] = [];
  const startOffset = firstDay === 0 ? 6 : firstDay - 1; // Monday start
  for (let i = 0; i < startOffset; i++) cells.push(null);
  for (let d = 1; d <= daysInMonth; d++) cells.push(d);
  while (cells.length % 7 !== 0) cells.push(null);

  const selectedObligations = selectedDay ? getObligationsForDay(selectedDay) : [];

  if (loading) return <div className="empty-state"><div className="empty-state-icon">⏳</div><p>Loading...</p></div>;

  return (
    <div className="animate-in">
      <div className="page-header">
        <div>
          <h1 className="page-title">Calendar & Deadlines</h1>
          <p className="page-subtitle">Track all upcoming obligations on a monthly calendar</p>
        </div>
      </div>

      <div className="grid grid-3" style={{ gridTemplateColumns: '1fr 320px', alignItems: 'start' }}>
        {/* Calendar */}
        <div className="card" style={{ padding: 0, overflow: 'hidden' }}>
          <div className="flex items-center justify-between" style={{ padding: '16px 20px', borderBottom: '1px solid var(--border-primary)' }}>
            <button className="btn btn-ghost btn-sm" onClick={prevMonth}>← Prev</button>
            <h3>{monthName}</h3>
            <button className="btn btn-ghost btn-sm" onClick={nextMonth}>Next →</button>
          </div>

          <div className="calendar-grid">
            {['Mon', 'Tue', 'Wed', 'Thu', 'Fri', 'Sat', 'Sun'].map(d => (
              <div key={d} className="calendar-header-cell">{d}</div>
            ))}
            {cells.map((day, i) => {
              const isToday = day && today.getFullYear() === year && today.getMonth() === month && today.getDate() === day;
              const dayObligations = day ? getObligationsForDay(day) : [];
              return (
                <div key={i}
                  className={`calendar-cell ${!day ? 'other-month' : ''} ${isToday ? 'today' : ''}`}
                  onClick={() => day && setSelectedDay(day)}
                  style={{ cursor: day ? 'pointer' : 'default', border: selectedDay === day ? '2px solid var(--accent-primary)' : 'none' }}>
                  {day && (
                    <>
                      <div className="calendar-day">{day}</div>
                      <div>{dayObligations.map((o, j) => <span key={j} className={`calendar-dot ${dotClass(o.status)}`} />)}</div>
                    </>
                  )}
                </div>
              );
            })}
          </div>
        </div>

        {/* Side Panel */}
        <div className="card">
          <h3 style={{ marginBottom: 16 }}>
            {selectedDay ? `${monthName.split(' ')[0]} ${selectedDay}` : 'Select a day'}
          </h3>
          {selectedDay ? (
            selectedObligations.length === 0 ? (
              <div className="empty-state" style={{ padding: '24px 0' }}>
                <div className="empty-state-icon">✨</div>
                <p>No obligations on this day</p>
              </div>
            ) : (
              <div className="flex flex-col gap-12">
                {selectedObligations.map(o => (
                  <div key={o.id} className="card" style={{ padding: 14 }}>
                    <div className="flex items-center justify-between" style={{ marginBottom: 6 }}>
                      <span style={{ fontSize: '0.8125rem', fontWeight: 600 }}>{o.obligationType.replace(/_/g, ' ')}</span>
                      <span className={`badge badge-${o.status.toLowerCase().replace('_', '-')}`} style={{ fontSize: '0.6875rem' }}>{o.status}</span>
                    </div>
                    <div style={{ fontSize: '1.125rem', fontWeight: 700 }}>{fmt(o.amount)}</div>
                    {o.description && <p style={{ fontSize: '0.8125rem', marginTop: 4 }}>{o.description}</p>}
                  </div>
                ))}
              </div>
            )
          ) : (
            <p style={{ color: 'var(--text-tertiary)' }}>Click on a day to see its obligations</p>
          )}
        </div>
      </div>
    </div>
  );
};

export default CalendarView;
