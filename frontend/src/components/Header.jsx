import { Menu,Search } from 'lucide-react';
import {useState} from 'react';
import {useNavigate} from 'react-router-dom';
import ThemeToggle from './ThemeToggle';
export default function Header({role,user,setMobileOpen}){const [q,setQ]=useState('');const navigate=useNavigate();return <header className="topbar"><button className="icon-btn menu-trigger" onClick={()=>setMobileOpen(true)} aria-label="Open menu"><Menu size={20}/></button><form className="global-search" onSubmit={e=>{e.preventDefault();navigate(`/${role}/courses?search=${encodeURIComponent(q.trim())}`);}}><Search size={17}/><input aria-label="Search courses" placeholder="Search courses…" value={q} onChange={e=>setQ(e.target.value)}/></form><div className="top-actions"><ThemeToggle/><div className="profile-trigger"><div className="avatar avatar-sm">{user.initials}</div><div className="profile-copy"><b>{user.name}</b><small>{role==='admin'?'Administrator':'Student'}</small></div></div></div></header>;}
