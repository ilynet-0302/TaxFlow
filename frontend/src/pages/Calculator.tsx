import React, { useState } from 'react';
import api from '../services/api';
import { UserType, ObligationType } from '../types';
import type { CalculationResult } from '../types';

const Calculator: React.FC = () => {
  const [income, setIncome] = useState('');
  const [userType, setUserType] = useState<UserType>(UserType.INDIVIDUAL);
  const [obligationType, setObligationType] = useState<ObligationType>(ObligationType.INCOME_TAX);
  const [result, setResult] = useState<CalculationResult | null>(null);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState('');

  const handleCalculate = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!income || parseFloat(income) <= 0) { setError('Enter a valid income amount'); return; }
    setError('');
    setLoading(true);
    try {
      const res = await api.post('/api/calculator/estimate', {
        incomeAmount: parseFloat(income), userType, obligationType
      });
      setResult(res.data);
    } catch (err: any) {
      setError(err.response?.data?.message || 'Calculation failed');
    } finally {
      setLoading(false);
    }
  };

  const fmt = (n: number) => new Intl.NumberFormat('bg-BG', { style: 'currency', currency: 'BGN' }).format(n);

  return (
    <div className="animate-in">
      <div className="page-header">
        <div>
          <h1 className="page-title">Tax Calculator</h1>
          <p className="page-subtitle">Estimate your upcoming tax and social security obligations</p>
        </div>
      </div>

      <div className="grid grid-2" style={{ alignItems: 'start' }}>
        {/* Input Form */}
        <div className="card">
          <h3 style={{ marginBottom: 20 }}>Calculation Parameters</h3>
          {error && <div className="disclaimer" style={{ marginBottom: 16, background: 'var(--danger-bg)', borderColor: 'var(--danger-border)', color: 'var(--danger)' }}>{error}</div>}

          <form onSubmit={handleCalculate} className="flex flex-col gap-16">
            <div className="form-group">
              <label className="form-label" htmlFor="calc-income">Gross Income (BGN)</label>
              <input id="calc-income" type="number" className="form-input" placeholder="e.g. 3000"
                value={income} onChange={e => setIncome(e.target.value)} min="0" step="0.01" required />
            </div>

            <div className="form-group">
              <label className="form-label" htmlFor="calc-user-type">User Type</label>
              <select id="calc-user-type" className="form-select" value={userType} onChange={e => setUserType(e.target.value as UserType)}>
                {Object.values(UserType).map(t => (
                  <option key={t} value={t}>{t.replace(/_/g, ' ')}</option>
                ))}
              </select>
            </div>

            <div className="form-group">
              <label className="form-label" htmlFor="calc-obl-type">Obligation Type</label>
              <select id="calc-obl-type" className="form-select" value={obligationType} onChange={e => setObligationType(e.target.value as ObligationType)}>
                {Object.values(ObligationType).map(t => (
                  <option key={t} value={t}>{t.replace(/_/g, ' ')}</option>
                ))}
              </select>
            </div>

            <button type="submit" className="btn btn-primary btn-lg" disabled={loading}>
              {loading ? 'Calculating...' : '🧮 Calculate'}
            </button>
          </form>
        </div>

        {/* Results */}
        <div>
          {result ? (
            <div className="calc-result">
              <div className="calc-result-header">
                <div style={{ fontSize: '0.875rem', color: 'var(--text-secondary)', marginBottom: 4 }}>Total Estimated Obligation</div>
                <div className="calc-result-total">{fmt(result.totalObligation)}</div>
              </div>
              <div className="calc-breakdown">
                {result.breakdown.map((item, i) => (
                  <div key={i} className="calc-breakdown-row">
                    <div>
                      <div className="calc-breakdown-label">{item.label}</div>
                    </div>
                    <div className={`calc-breakdown-value ${item.amount < 0 ? 'negative' : ''} ${item.label.includes('Total') ? 'total' : ''}`}>
                      {item.amount < 0 ? '−' : ''}{fmt(Math.abs(item.amount))}
                    </div>
                  </div>
                ))}
              </div>
            </div>
          ) : (
            <div className="card" style={{ textAlign: 'center', padding: '48px 24px' }}>
              <div style={{ fontSize: '3rem', marginBottom: 16 }}>🧮</div>
              <h3 style={{ color: 'var(--text-secondary)' }}>Enter your details</h3>
              <p style={{ marginTop: 8 }}>Fill in the form and click Calculate to see your tax estimation breakdown</p>
            </div>
          )}

          <div className="disclaimer" style={{ marginTop: 16 }}>
            ⚠️ These are estimates only. Actual obligations may vary. Consult a tax professional for accurate calculations.
          </div>
        </div>
      </div>
    </div>
  );
};

export default Calculator;
