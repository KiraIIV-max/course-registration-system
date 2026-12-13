import { Outlet } from 'react-router-dom';
import { useEffect, useState } from 'react';
import Sidebar from './Sidebar';
import Header from './Header';
import AutumnLeaves from './AutumnLeaves';

export default function AppLayout({ role, user, onLogout }) {
  const [mobileOpen, setMobileOpen] = useState(false);

  useEffect(() => {
    const media = window.matchMedia('(max-width: 1023px)');
    const closeOnDesktop = () => { if (!media.matches) setMobileOpen(false); };
    media.addEventListener('change', closeOnDesktop);
    return () => media.removeEventListener('change', closeOnDesktop);
  }, []);
  useEffect(() => {
    if (!mobileOpen) return;
    const previous = document.body.style.overflow;
    document.body.style.overflow = 'hidden';
    const escape = e => { if (e.key === 'Escape') setMobileOpen(false); };
    window.addEventListener('keydown', escape);
    return () => { document.body.style.overflow = previous; window.removeEventListener('keydown', escape); document.querySelector('.menu-trigger')?.focus(); };
  }, [mobileOpen]);

  return (
    <div className="app-shell">
      <AutumnLeaves />
      <Sidebar role={role} user={user} mobileOpen={mobileOpen} setMobileOpen={setMobileOpen} onLogout={onLogout} />
      <main className="main-shell" inert={mobileOpen ? "" : undefined}>
        <Header role={role} user={user} setMobileOpen={setMobileOpen} mobileOpen={mobileOpen} />
        <div className="page-content">
          <Outlet />
        </div>
      </main>
    </div>
  );
}
