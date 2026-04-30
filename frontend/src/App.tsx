import { BrowserRouter, Routes, Route } from 'react-router-dom';
import { useEffect } from 'react';
import { useAuthStore } from './store/authStore';
import MainLayout from './layouts/MainLayout';
import ProtectedRoute from './components/ProtectedRoute';
import Dashboard from './pages/Dashboard';
import Login from './pages/Login';
import Register from './pages/Register';
import Calculator from './pages/Calculator';
import Obligations from './pages/Obligations';
import CalendarView from './pages/CalendarView';
import PaymentHistory from './pages/PaymentHistory';
import AdminTaxRules from './pages/AdminTaxRules';
import Profile from './pages/Profile';
import './App.css';

function App() {
  const { initialize } = useAuthStore();

  useEffect(() => {
    initialize();
  }, [initialize]);

  return (
    <BrowserRouter>
      <Routes>
        <Route path="/login" element={<Login />} />
        <Route path="/register" element={<Register />} />

        <Route path="/" element={<ProtectedRoute><MainLayout /></ProtectedRoute>}>
          <Route index element={<Dashboard />} />
          <Route path="calculator" element={<Calculator />} />
          <Route path="obligations" element={<Obligations />} />
          <Route path="calendar" element={<CalendarView />} />
          <Route path="payments" element={<PaymentHistory />} />
          <Route path="profile" element={<Profile />} />
          <Route path="admin/tax-rules" element={<AdminTaxRules />} />
        </Route>
      </Routes>
    </BrowserRouter>
  );
}

export default App;
