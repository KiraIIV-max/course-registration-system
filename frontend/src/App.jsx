import { useEffect,useState } from 'react';
import { Navigate,Route,Routes,useNavigate } from 'react-router-dom';
import AppLayout from './components/AppLayout';
import Auth from './pages/Auth';
import { Dashboard,Courses,Enrollments,Grades,Profile,Students } from './pages/LivePages';
import {get} from './services/api';
import {Admins,Security,SchedulePage} from './pages/NewFeatures';
function display(user,profile){const name=profile?.fullName || user.email;return {...user,name,initials:name.split(/\s+/).map(s=>s[0]).join('').slice(0,2).toUpperCase(),profile};}
export default function App(){const navigate=useNavigate();const [user,setUser]=useState(()=>{try{const token=localStorage.getItem('uniflow-token');return token?.split('.').length===3?JSON.parse(localStorage.getItem('uniflow-user')):null;}catch{return null;}});
 function logout(){localStorage.removeItem('uniflow-token');localStorage.removeItem('uniflow-user');setUser(null);navigate('/login',{replace:true});}
 useEffect(()=>{window.addEventListener('uniflow-expired',logout);return()=>window.removeEventListener('uniflow-expired',logout);},[]);
 async function login(response){if(!response.accessToken||!['ADMIN','STUDENT'].includes(response.user?.role))throw new Error('Invalid authentication response');localStorage.setItem('uniflow-token',response.accessToken);let profile;try{if(response.user.role==='STUDENT')profile=await get('/students/me');}catch(e){localStorage.removeItem('uniflow-token');throw e;}const u=display(response.user,profile);localStorage.setItem('uniflow-user',JSON.stringify(u));setUser(u);navigate(`/${u.role.toLowerCase()}/dashboard`,{replace:true});}
 function updateProfile(p){const u=display(user,p);setUser(u);localStorage.setItem('uniflow-user',JSON.stringify(u));}
 const home=user?`/${user.role.toLowerCase()}/dashboard`:'/login';
 return <Routes><Route path="/" element={<Navigate to={home} replace/>}/><Route path="/login" element={user?<Navigate to={home} replace/>:<Auth onAuthenticated={login}/>}/><Route path="/register" element={user?<Navigate to={home} replace/>:<Auth key="register" register onAuthenticated={login}/>}/>{['student','admin'].map(role=><Route key={role} path={`/${role}`} element={user?.role===role.toUpperCase()?<AppLayout role={role} user={user} onLogout={logout}/>:<Navigate to={home} replace/>}><Route index element={<Navigate to="dashboard" replace/>}/><Route path="dashboard" element={<Dashboard role={role} user={user}/>}/><Route path="courses" element={<Courses role={role}/>}/><Route path="enrollments" element={<Enrollments role={role}/>}/><Route path="grades" element={<Grades role={role}/>}/><Route path="security" element={<Security/>}/>{role==='admin'?<Route path="admins" element={<Admins user={user}/>}/>:<Route path="schedule" element={<SchedulePage/>}/>}{role==='admin'?<Route path="students" element={<Students/>}/>:<Route path="profile" element={<Profile onUpdate={updateProfile}/>}/>}</Route>)}<Route path="*" element={<Navigate to={home} replace/>}/></Routes>;
}
