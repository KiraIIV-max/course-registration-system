import { Outlet } from 'react-router-dom';
import { useState } from 'react';
import Sidebar from './Sidebar';
import Header from './Header';
import AutumnLeaves from './AutumnLeaves';

export default function AppLayout({ role, user, onLogout }) {
  const [mobileOpen, setMobileOpen] = useState(false);

  return (
    <div className="app-shell">
      <AutumnLeaves />
      <Sidebar role={role} user={user} mobileOpen={mobileOpen} setMobileOpen={setMobileOpen} onLogout={onLogout} />
      <main className="main-shell">
        <Header role={role} user={user} setMobileOpen={setMobileOpen} />
        <div className="page-content">
          <Outlet />
        </div>
      </main>
    </div>
  );
}
