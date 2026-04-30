import React from 'react';
import { Outlet, Link, useLocation, useNavigate } from 'react-router-dom';
import { useAuthStore } from '../store/authStore';

const MainLayout: React.FC = () => {
  const location = useLocation();
  const navigate = useNavigate();
  const { user, logout } = useAuthStore();

  const handleLogout = () => {
    logout();
    navigate('/login');
  };

  const isActive = (path: string) => location.pathname === path ? 'nav-link active' : 'nav-link';
  const initials = user?.fullName?.split(' ').map(n => n[0]).join('').toUpperCase() || '?';

  return (
    <div className="app-layout">
      <aside className="sidebar">
        <div className="sidebar-header">
          <Link to="/" className="sidebar-logo">
            <div className="sidebar-logo-icon">📊</div>
            <div>
              <div className="sidebar-logo-text">TaxFlow BG</div>
              <div className="sidebar-logo-sub">Tax & Obligation Tracker</div>
            </div>
          </Link>
        </div>

        <nav className="sidebar-nav">
          <div className="nav-section">
            <div className="nav-section-label">Overview</div>
            <Link to="/" className={isActive('/')}>
              <span className="nav-link-icon">🏠</span> Dashboard
            </Link>
            <Link to="/calendar" className={isActive('/calendar')}>
              <span className="nav-link-icon">📅</span> Calendar
            </Link>
          </div>

          <div className="nav-section">
            <div className="nav-section-label">Finance</div>
            <Link to="/calculator" className={isActive('/calculator')}>
              <span className="nav-link-icon">🧮</span> Calculator
            </Link>
            <Link to="/obligations" className={isActive('/obligations')}>
              <span className="nav-link-icon">📋</span> Obligations
            </Link>
            <Link to="/payments" className={isActive('/payments')}>
              <span className="nav-link-icon">💳</span> Payments
            </Link>
          </div>

          <div className="nav-section">
            <div className="nav-section-label">Account</div>
            <Link to="/profile" className={isActive('/profile')}>
              <span className="nav-link-icon">👤</span> Profile
            </Link>
            {user?.role === 'ADMIN' && (
              <Link to="/admin/tax-rules" className={isActive('/admin/tax-rules')}>
                <span className="nav-link-icon">⚙️</span> Tax Rules
              </Link>
            )}
          </div>
        </nav>

        <div className="sidebar-footer">
          <div className="sidebar-user">
            <div className="sidebar-avatar">{initials}</div>
            <div className="sidebar-user-info">
              <div className="sidebar-user-name">{user?.fullName || 'User'}</div>
              <div className="sidebar-user-role">{user?.role || 'USER'}</div>
            </div>
          </div>
        </div>
      </aside>

      <div className="main-content">
        <header className="topbar">
          <button className="topbar-logout" onClick={handleLogout}>Sign Out</button>
        </header>
        <div className="page-content">
          <Outlet />
        </div>
      </div>
    </div>
  );
};

export default MainLayout;
