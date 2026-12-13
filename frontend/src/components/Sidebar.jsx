import { useEffect, useRef } from 'react';
import { NavLink } from 'react-router-dom';
import { BookOpen, CalendarDays, ClipboardList, GraduationCap, LayoutDashboard, Bell, UserRound, LogOut, MenuSquare, Users, BarChart3, Settings, X } from 'lucide-react';

const studentLinks = [
  { to: '/student/dashboard', label: 'Dashboard', icon: LayoutDashboard },
  { to: '/student/courses', label: 'Courses', icon: BookOpen },
  { to: '/student/enrollments', label: 'Enrollments', icon: ClipboardList },
  { to: '/student/schedule', label: 'Schedule', icon: CalendarDays },
  { to: '/student/grades', label: 'Grades', icon: GraduationCap },
  { to: '/student/profile', label: 'Profile', icon: UserRound },
];

const adminLinks = [
  { to: '/admin/dashboard', label: 'Dashboard', icon: LayoutDashboard },
  { to: '/admin/students', label: 'Students', icon: Users },
  { to: '/admin/courses', label: 'Courses', icon: BookOpen },
  { to: '/admin/enrollments', label: 'Enrollments', icon: ClipboardList },
  { to: '/admin/admins', label: 'Administrators', icon: Users },
  { to: '/admin/security', label: 'Account Security', icon: Settings },
  { to: '/admin/grades', label: 'Grades', icon: GraduationCap },
];

export default function Sidebar({ role = 'student', user, mobileOpen, setMobileOpen, onLogout }) {
  const closeRef = useRef(null);
  useEffect(() => { if (mobileOpen) closeRef.current?.focus(); }, [mobileOpen]);
  const links = role === 'admin' ? adminLinks : studentLinks;

  return (
    <>
      <div className={`sidebar-backdrop ${mobileOpen ? 'show' : ''}`} onClick={() => setMobileOpen(false)} />
      <aside id="portal-sidebar" className={`sidebar ${mobileOpen ? 'open' : ''}`}>
        <div className="brand">
          <div className="brand-mark"><GraduationCap size={28} /></div>
          <div>
            <strong>UniFlow</strong>
            <small>University Course Registration System</small>
          </div>
          <button className="mobile-close" onClick={() => setMobileOpen(false)} aria-label="Close menu" ref={closeRef}><X size={20} /></button>
        </div>

        <nav className="side-nav">
          {links.map((item) => {
            const Icon = item.icon;
            return (
              <NavLink key={item.to} to={item.to} className={({ isActive }) => `nav-link ${isActive ? 'active' : ''}`} onClick={() => setMobileOpen(false)}>
                <Icon size={20} />
                <span>{item.label}</span>
                {item.dot ? <span className="nav-dot" /> : null}
              </NavLink>
            );
          })}
        </nav>

        <div className="sidebar-campus">
          <img src="/images/campus-sidebar.png" alt="University campus" />
          <div>
            <b>Academic Portal</b>
            <span>Growth, opportunities and fresh starts.</span>
          </div>
        </div>

        <div className="side-user">
          <div className="avatar">{user?.initials || 'U'}</div>
          <div className="side-user-copy">
            <b>{user?.name || 'User'}</b>
            <span>{role === 'admin' ? 'Administrator' : 'Student'}</span>
          </div>
          <button className="logout-icon" onClick={onLogout} title="Log out" aria-label="Log out">
            <LogOut size={18} />
          </button>
        </div>
      </aside>
    </>
  );
}