import {useEffect,useState,useCallback} from 'react';
import {Link,useSearchParams} from 'react-router-dom';
import {BookOpen,GraduationCap,ClipboardCheck,Users,ArrowRight} from 'lucide-react';
import toast from 'react-hot-toast';
import PageTitle from '../components/PageTitle';
import {Panel,Table,Field,Select,Actions,useLoad,Status,useAction} from '../components/LiveUI';
import {get,send,message} from '../services/api';
import {TimingEditor, ScheduleTable, CreditSummary, GpaPanel, StudentAccountForm, AccountStatus, PasswordForm, timingLabel, enrollmentLabel, loadTimings} from './NewFeatures';
const isAdmin=r=>r==='admin';
const enrollmentPath=r=>isAdmin(r)?'/enrollments':'/enrollments/me';
const gradePath=r=>isAdmin(r)?'/grades':'/grades/me';
const courseName=(courses,id)=>courses.find(c=>c.id===id)?.title || `Course #${id}`;
async function withHistoricalCourses(courses, records) {
  const missing=[...new Set(records.map(g=>g.courseId))].filter(id=>!courses.some(c=>c.id===id));
  const historical=await Promise.all(missing.map(id=>get(`/courses/${id}`).catch(()=>null)));
  return [...courses,...historical.filter(Boolean)];
}
const studentName=(students,id)=>students.find(s=>s.id===id)?.fullName || `Student #${id}`;
export function Dashboard({role,user}){const loader=useCallback(async()=>{const [courses,enrollments,grades,students]=await Promise.all([get('/courses'),get(enrollmentPath(role)),get(gradePath(role)),isAdmin(role)?get('/students'):Promise.resolve([])]);return {courses,enrollments,grades,students,historicalCourses:await withHistoricalCourses(courses,grades),timings:await loadTimings(courses),gpa:isAdmin(role)?null:await get('/grades/me/gpa')};},[role]);const state=useLoad(loader);return <div className="dashboard-page"><section className="welcome-hero"><div className="hero-copy"><h1>Welcome back, {user.name.split(' ')[0]}! 👋</h1><p>Manage your courses, enrollments and academic progress in one place.</p></div><div className="hero-photo"/></section><Status state={state}>{({courses,enrollments,grades,students,timings,gpa,historicalCourses})=>{const active=enrollments.filter(e=>e.status==='ENROLLED');const credits=active.reduce((n,e)=>n+(courses.find(c=>c.id===e.courseId)?.creditHours||0),0);const cards=[[isAdmin(role)?'Students':'Current Courses',isAdmin(role)?students.length:active.length,Users,'peach'],[isAdmin(role)?'Course Catalog':'Enrolled Credits',isAdmin(role)?courses.length:credits,BookOpen,'blue'],[isAdmin(role)?'Recorded Grades':'Cumulative GPA',isAdmin(role)?grades.length:Number(gpa.gpa).toFixed(2),GraduationCap,'gold'],['Awaiting Approval',enrollments.filter(e=>e.status==='REQUESTED').length,ClipboardCheck,'peach-2']];return <><section className="stats-grid">{cards.map(([label,value,Icon,tone])=><div key={label} className={`stat-card ${tone}`}><div className="stat-card-head"><div className="stat-icon"><Icon size={20}/></div><div><span className="stat-title">{label}</span><div className="stat-number">{value}</div></div></div></div>)}</section><section className="dashboard-grid"><div className="dashboard-left">{!isAdmin(role)&&<><CreditSummary courses={courses} enrollments={enrollments}/><ScheduleTable courses={courses} timings={timings} enrollments={enrollments}/></>}<Panel title={isAdmin(role)?'Recent Enrollments':'My Enrollment Records'}><Table headers={['Course','Status','Enrolled at']} rows={enrollments.slice(0,8).map(e=>[courseName(courses,e.courseId),enrollmentLabel(e.status),e.enrolledAt?new Date(e.enrolledAt).toLocaleDateString():'—'])}/></Panel><Panel title="Recorded Scores"><Table headers={['Course','Score / 100']} rows={grades.slice(0,8).map(g=>[courseName(historicalCourses,g.courseId),g.score])}/></Panel></div><div className="dashboard-right"><Panel title="Course availability"><Table headers={['Course','Available seats']} rows={courses.slice(0,6).map(c=>[c.courseCode,c.availableSeats])}/></Panel><Panel title="Quick Actions"><div className="quick-actions">{[['courses','Browse Courses','gold'],['grades','View Grades','blue'],['enrollments','Manage Enrollments','brown']].map(([path,title,tone])=><Link className={`quick-card ${tone}`} to={`/${role}/${path}`} key={path}><b>{title}</b><ArrowRight size={18}/></Link>)}</div></Panel></div></section></>;}}</Status></div>;}
const blankCourse={courseCode:'',title:'',description:'',creditHours:3,capacity:30,instructorName:'',semester:''};
const courseFields = {
  courseCode: 'Course code', title: 'Title', description: 'Description',
  creditHours: 'Credit hours', capacity: 'Capacity', instructorName: 'Instructor', semester: 'Semester'
};
const formatRegistrationDate = value => value ? value.slice(0,16).replace('T',' · ') : 'No limit';
const committedStatuses = ['ENROLLED','PENDING','WITHDRAWING'];
function enrollmentRestriction(course, timings, courses, enrollments) {
  const timing = timings[course.id];
  if (!timing?.registrationOpen) return 'Registration is closed';
  const semester = c => (c.semester || '').trim().toLowerCase();
  const committed = enrollments.filter(e => e.courseId !== course.id && committedStatuses.includes(e.status))
    .map(e => courses.find(c => c.id === e.courseId)).filter(c => c && semester(c) === semester(course));
  if (committed.reduce((sum,c) => sum + Number(c.creditHours), Number(course.creditHours)) > 18)
    return '18-credit semester limit exceeded';
  const timeKey = value => (value || '').length === 5 ? `${value}:00` : value;
  const conflict = committed.find(c => {
    const other = timings[c.id];
    return timing.dayOfWeek && timing.dayOfWeek === other?.dayOfWeek && timing.startTime && timing.endTime && other.startTime && other.endTime &&
      timeKey(timing.startTime) < timeKey(other.endTime) && timeKey(other.startTime) < timeKey(timing.endTime);
  });
  return conflict ? `Schedule conflict with ${conflict.courseCode}` : '';
}
export function Courses({role}) {
  const admin = isAdmin(role);
  const [params,setParams] = useSearchParams();
  const q = params.get('search') || '';
  const [filter,setFilter] = useState('all');
  const [edit,setEdit] = useState(null);
  const [timing,setTiming] = useState(null);
  const loader = useCallback(async () => {
    const [courses,enrollments,grades] = await Promise.all([
      get('/courses'), get(admin ? '/enrollments' : '/enrollments/me'), admin ? get('/grades') : Promise.resolve([])
    ]);
    return {courses,enrollments,grades,timings:await loadTimings(courses)};
  },[admin]);
  const state = useLoad(loader), action = useAction(state.reload);
  const save = async e => {
    e.preventDefault();
    const {id,locked,originalCredits,...fields} = edit;
    const body = {...fields,creditHours:Number(fields.creditHours),capacity:Number(fields.capacity)};
    if (body.creditHours > 18 && body.creditHours !== originalCredits) {
      toast.error('Credit hours cannot exceed 18.'); return;
    }
    if (await action.run(() => send(id?'put':'post',id?`/courses/${id}`:'/courses',body),'Course saved')) setEdit(null);
  };
  const openEdit = (c,locked) => {
    setTiming(null);
    setEdit({id:c.id,locked,originalCredits:c.creditHours,...Object.fromEntries(Object.keys(blankCourse).map(k=>[k,c[k]??'']))});
    window.scrollTo({top:0,behavior:'smooth'});
  };
  return <div className="page-stack">
    <PageTitle title={admin?'Course Management':'Browse Courses'} description={admin?'Manage courses, schedules and registration windows.':'Find courses and check registration eligibility.'}
      action={admin&&<button className="primary-btn" onClick={()=>{setTiming(null);setEdit({...blankCourse});}}>Add Course</button>}/>
    {edit&&<Panel title={edit.id?'Edit course':'Create course'}>
      {edit.locked&&<p className="course-hint">Credit hours and semester are protected while enrollments or grades depend on this course. Other fields can still be edited.</p>}
      <form className="live-form" onSubmit={save}>
        {Object.keys(blankCourse).map(k=><Field key={k} name={`course-${k}`} label={courseFields[k]}
          type={['creditHours','capacity'].includes(k)?'number':'text'} min={1}
          max={k==='creditHours'?Math.max(18,edit.originalCredits||0):undefined}
          maxLength={k==='courseCode'?20:k==='semester'?30:undefined}
          disabled={edit.locked&&['creditHours','semester'].includes(k)}
          required={['courseCode','title','creditHours','capacity'].includes(k)} value={edit[k]} onChange={v=>setEdit({...edit,[k]:v})}/>)}
        <Actions><button className="primary-btn" disabled={action.busy}>Save</button><button type="button" className="secondary-btn" onClick={()=>setEdit(null)}>Cancel</button></Actions>
      </form>
    </Panel>}
    {timing&&<TimingEditor key={timing.id} course={timing} onDone={()=>{setTiming(null);state.reload();}}/>}
    <div className="panel tools-row">
      <label className="search-field"><input aria-label="Search courses" value={q} placeholder="Search by title, code, instructor or semester…" onChange={e=>setParams({search:e.target.value},{replace:true})}/></label>
      <label className="select-field"><select aria-label="Availability" value={filter} onChange={e=>setFilter(e.target.value)}><option value="all">All courses</option><option value="available">Seats available</option><option value="full">Full</option><option value="open">Registration open</option><option value="closed">Registration closed</option></select></label>
    </div>
    <Status state={state}>{({courses,enrollments,timings,grades})=>{
      const items=courses.filter(c=>[c.courseCode,c.title,c.instructorName,c.semester].join(' ').toLowerCase().includes(q.toLowerCase()) &&
        (filter==='all'||(filter==='available'&&c.available)||(filter==='full'&&!c.available)||(filter==='open'&&timings[c.id]?.registrationOpen)||(filter==='closed'&&!timings[c.id]?.registrationOpen)));
      return <section className="catalog-grid">{!items.length&&<p>No matching courses.</p>}{items.map(c=>{
        const existing=enrollments.find(e=>e.courseId===c.id), t=timings[c.id]||{};
        const hasEnrollments=enrollments.some(e=>e.courseId===c.id);
        const hasGrades=grades.some(g=>g.courseId===c.id);
        const deleteLocked=c.seatsTaken>0||hasEnrollments;
        const editLocked=deleteLocked||hasGrades;
        const restriction=admin?'':enrollmentRestriction(c,timings,courses,enrollments);
        const retry=existing?.status==='PENDING';
        const mayRequest=!existing||existing.status==='REJECTED'||retry;
        return <article className="course-card course-card-clean" key={c.id}>
          <div className="course-card-top"><span className="catalog-code">{c.courseCode}</span><span className={`tag ${t.registrationOpen&&c.available?'ok':'warn'}`}>{!t.registrationOpen?'Registration closed':c.available?'Open':'Full'}</span></div>
          <h3>{c.title}</h3><p>{c.description||'No description provided.'}</p>
          <div className="meta-grid">{c.creditHours} credits · {c.availableSeats} / {c.capacity} seats available</div>
          <div className="meter"><div style={{width:`${Math.min(100,100*c.seatsTaken/c.capacity)}%`}}/></div>
          <div className="course-details"><small>Semester</small><b>{c.semester||'Not specified'}</b><small>Lecture schedule</small><span>{timingLabel(t)}</span><small>Registration window (Cairo)</small><span>{formatRegistrationDate(t.registrationStart)}<br/>{formatRegistrationDate(t.registrationEnd)}</span><small>Instructor</small><b>{c.instructorName||'Not specified'}</b></div>
          {admin&&editLocked&&<p className="course-hint">{deleteLocked?'Remove existing enrollments or requests before deleting. Credit hours and semester are protected.':'Historical grades protect credit hours and semester. Deletion retains grade history.'}</p>}
          {!admin&&restriction&&mayRequest&&!retry&&<p className="course-hint">{restriction}</p>}
          <div className="course-card-foot">{admin?<Actions>
            <button className="secondary-btn" onClick={()=>{setEdit(null);setTiming({...c,...t});}}>Schedule / period</button>
            <button className="secondary-btn" onClick={()=>openEdit(c,editLocked)}>Edit</button>
            <button className="danger-btn" disabled={action.busy||deleteLocked} title={deleteLocked?'Remove enrollment records first':'Remove from active catalog; history retained'} onClick={()=>{if(confirm(`Delete ${c.courseCode} from the active catalog? Historical records will be retained.`))action.run(()=>send('delete',`/courses/${c.id}`),'Course removed');}}>Delete</button>
          </Actions>:<button className="primary-btn" disabled={action.busy||!mayRequest||(!retry&&!!restriction)} onClick={()=>action.run(()=>send('post','/enrollments',{courseId:c.id}),retry?'Enrollment confirmed':'Request submitted for approval')}>{retry?'Retry processing':existing?.status==='REJECTED'?'Request again':existing?enrollmentLabel(existing.status):'Request enrollment'}</button>}</div>
        </article>;
      })}</section>;
    }}</Status>
  </div>;
}
export function Enrollments({role}){const [student,setStudent]=useState(''),[course,setCourse]=useState(''),[statusFilter,setStatusFilter]=useState('ALL');const loader=useCallback(async()=>{const [rows,courses,students]=await Promise.all([get(enrollmentPath(role)),get('/courses'),isAdmin(role)?get('/students'):Promise.resolve([])]);return {rows,courses,students};},[role]);const state=useLoad(loader),action=useAction(state.reload);return <div className="page-stack"><PageTitle title={isAdmin(role)?'Enrollment Management':'My Enrollments'} description="Track requests, approvals and confirmed registrations."/><Status state={state}>{({rows,courses,students})=><>{isAdmin(role)&&<Panel title="Directly enroll a student (Admin)"><form className="live-form" onSubmit={e=>{e.preventDefault();action.run(()=>send('post','/enrollments',{studentId:Number(student),courseId:Number(course)}),'Enrollment confirmed');}}><Select label="Student" value={student} onChange={setStudent} options={students.map(s=>[s.id,`${s.fullName} (${s.studentNumber})`])}/><Select label="Course" value={course} onChange={setCourse} options={courses.map(c=>[c.id,`${c.courseCode} — ${c.title}`])}/><button className="primary-btn" disabled={action.busy}>Enroll</button></form></Panel>}<Panel title="Enrollment records"><label className="field">Filter by status<select value={statusFilter} onChange={e=>setStatusFilter(e.target.value)}>{['ALL','REQUESTED','PENDING','ENROLLED','REJECTED','WITHDRAWING'].map(v=><option key={v} value={v}>{v==='ALL'?'All records':enrollmentLabel(v)}</option>)}</select></label><Table headers={['ID',...(isAdmin(role)?['Student']:[]),'Course','Status','Action']} rows={rows.filter(e=>statusFilter==='ALL'||e.status===statusFilter).map(e=>{const ids={courseId:e.courseId,...(isAdmin(role)?{studentId:e.studentId}:{})};return [e.id,...(isAdmin(role)?[studentName(students,e.studentId)]:[]),courseName(courses,e.courseId),<span className="status-pill">{enrollmentLabel(e.status)}</span>,<Actions>{isAdmin(role)&&e.status==='REQUESTED'&&<><button className="primary-btn" disabled={action.busy} onClick={()=>action.run(()=>send('post',`/enrollments/${e.id}/approve`),'Request approved')}>Approve</button><button className="danger-btn" disabled={action.busy} onClick={()=>{if(confirm('Reject this request?'))action.run(()=>send('post',`/enrollments/${e.id}/reject`),'Request rejected');}}>Reject</button></>}{e.status==='PENDING'?<button className="secondary-btn" disabled={action.busy} onClick={()=>action.run(()=>isAdmin(role)?send('post',`/enrollments/${e.id}/approve`):send('post','/enrollments',ids),'Enrollment confirmed')}>Retry processing</button>:<button className="secondary-btn" disabled={action.busy} onClick={()=>{if(confirm('Remove this enrollment or request?'))action.run(()=>send('delete','/enrollments/withdraw',undefined,ids),'Enrollment removed');}}>{['REQUESTED','REJECTED'].includes(e.status)?'Cancel request':e.status==='WITHDRAWING'?'Retry withdrawal':'Withdraw'}</button>}</Actions>];})}/></Panel></>}</Status></div>;}
export function Grades({role}){const [edit,setEdit]=useState(null);const loader=useCallback(async()=>{const [rows,courses,students,enrollments]=await Promise.all([get(gradePath(role)),get('/courses'),isAdmin(role)?get('/students'):Promise.resolve([]),isAdmin(role)?get('/enrollments'):Promise.resolve([])]);return {rows,courses:await withHistoricalCourses(courses,rows),students,enrollments};},[role]);const state=useLoad(loader),action=useAction(state.reload);return <div className="page-stack"><PageTitle title={isAdmin(role)?'Grade Management':'My Grades'} description="Official numerical scores out of 100." action={isAdmin(role)&&<button className="primary-btn" onClick={()=>setEdit({enrollmentId:'',score:''})}>Assign Grade</button>}/><Status state={state}>{({rows,courses,students,enrollments})=><>{edit&&<Panel title={edit.id?'Update score':'Assign grade'}><form className="live-form" onSubmit={async e=>{e.preventDefault();if(await action.run(()=>send(edit.id?'put':'post',edit.id?`/grades/${edit.id}`:'/grades',{score:Number(edit.score),...(edit.id?{}:{enrollmentId:Number(edit.enrollmentId)})}),'Grade saved'))setEdit(null);}}>{!edit.id&&<Select label="Confirmed enrollment" value={edit.enrollmentId} onChange={v=>setEdit({...edit,enrollmentId:v})} options={enrollments.filter(e=>e.status==='ENROLLED'&&!rows.some(g=>g.enrollmentId===e.id)).map(e=>[e.id,`${studentName(students,e.studentId)} — ${courseName(courses,e.courseId)}`])}/>}<Field name="score" label="Score" type="number" min={0} max={100} step="0.01" value={edit.score} onChange={v=>setEdit({...edit,score:v})}/><Actions><button className="primary-btn" disabled={action.busy}>Save grade</button><button type="button" className="secondary-btn" onClick={()=>setEdit(null)}>Cancel</button></Actions></form></Panel>}<GpaPanel role={role} students={students}/><Panel title="Grade report"><Table headers={[...(isAdmin(role)?['Student']:[]),'Course','Score / 100',...(isAdmin(role)?['Actions']:[])]} rows={rows.map(g=>[...(isAdmin(role)?[studentName(students,g.studentId)]:[]),courseName(courses,g.courseId),<span className="grade-badge">{Number(g.score).toFixed(2)}</span>,...(isAdmin(role)?[<Actions><button className="secondary-btn" onClick={()=>setEdit(g)}>Edit</button><button className="danger-btn" disabled={action.busy} onClick={()=>{if(confirm('Delete this grade?'))action.run(()=>send('delete',`/grades/${g.id}`),'Grade deleted');}}>Delete</button></Actions>]:[])])}/></Panel></>}</Status></div>;}
function ProfileForm({profile,save,busy,cancel}){const [form,setForm]=useState({fullName:profile.fullName,department:profile.department,academicLevel:profile.academicLevel});return <form className="live-form" onSubmit={e=>{e.preventDefault();save({...form,academicLevel:Number(form.academicLevel)});}}>{[['fullName','Full name'],['department','Department'],['academicLevel','Academic level']].map(([k,l])=><Field key={k} name={k} label={l} type={k==='academicLevel'?'number':'text'} min={1} value={form[k]} onChange={v=>setForm({...form,[k]:v})}/>)}<Actions><button className="primary-btn" disabled={busy}>Save profile</button>{cancel&&<button className="secondary-btn" type="button" onClick={cancel}>Cancel</button>}</Actions></form>;}
export function Profile({onUpdate}){const loader=useCallback(()=>get('/students/me'),[]),state=useLoad(loader),action=useAction(state.reload);return <div className="page-stack"><PageTitle title="My Profile" description="Manage your student profile."/><PasswordForm/><Status state={state}>{p=><Panel title="Student Information"><p>Student number: <b>{p.studentNumber}</b></p><ProfileForm key={JSON.stringify(p)} profile={p} busy={action.busy} save={body=>action.run(async()=>onUpdate(await send('put','/students/me',body)),'Profile updated')}/></Panel>}</Status></div>;}
export function Students(){const loader=useCallback(()=>get('/students'),[]),state=useLoad(loader),action=useAction(state.reload);const [edit,setEdit]=useState(null);return <div className="page-stack"><PageTitle title="Students" description="Create, update, enable or disable student accounts."/><StudentAccountForm onSaved={state.reload}/>{edit&&<Panel title="Edit student"><ProfileForm key={edit.id} profile={edit} busy={action.busy} cancel={()=>setEdit(null)} save={async body=>{if(await action.run(()=>send('put',`/students/${edit.id}`,body),'Student updated'))setEdit(null);}}/></Panel>}<Status state={state}>{rows=><Panel title="Student directory"><Table headers={['Student number','Name','Department','Level','Account status','Action']} rows={rows.map(s=>[s.studentNumber,s.fullName,s.department,s.academicLevel,<AccountStatus key={s.id} student={s}/>,<button className="secondary-btn" onClick={()=>setEdit(s)}>Edit</button>])}/></Panel>}</Status></div>;}
