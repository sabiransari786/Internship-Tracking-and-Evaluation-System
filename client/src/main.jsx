import React, { useEffect, useMemo, useState } from "react";
import { createRoot } from "react-dom/client";
import "./style.css";

const API = "http://localhost:5050/api";
async function api(path, options = {}) {
  const response = await fetch(API + path, {
    ...options,
    headers: { "Content-Type": "application/json", ...(options.headers || {}) }
  });
  const data = await response.json().catch(() => ({}));
  if (!response.ok) throw new Error(data.message || "Request failed.");
  return data;
}
const json = body => ({ method: "POST", body: JSON.stringify(body) });

function Login({ onLogin }) {
  const [mode, setMode] = useState("login");
  const [values, setValues] = useState({ username: "student1", password: "student123" });
  const [error, setError] = useState("");
  const [submitting, setSubmitting] = useState(false);
  async function submit(event) {
    event.preventDefault();
    setError("");
    setSubmitting(true);
    try { onLogin(await api(`/auth/${mode === "register" ? "register" : "login"}`, json(values))); }
    catch (e) { setError(e.message); }
    finally { setSubmitting(false); }
  }
  function switchMode() {
    const registering = mode === "login";
    setMode(registering ? "register" : "login");
    setValues(registering
      ? { fullName: "", email: "", username: "", password: "", department: "", enrollmentNumber: "" }
      : { username: "student1", password: "student123" });
    setError("");
  }
  return <main className="login"><form className="panel login-panel" onSubmit={submit}>
    <p className="eyebrow">INTERNSHIPHUB</p><h1>{mode === "login" ? "Welcome back" : "Create account"}</h1>
    <p>{mode === "login" ? "Track internships, reports, evaluations, and approvals." : "Sign up as a student to start tracking your internships."}</p>
    {mode === "register" && <>
      <label>Full name<input required autoComplete="name" value={values.fullName} onChange={e => setValues({ ...values, fullName: e.target.value })}/></label>
      <label>Email<input required type="email" autoComplete="email" value={values.email} onChange={e => setValues({ ...values, email: e.target.value })}/></label>
      <label>Department (optional)<input value={values.department} onChange={e => setValues({ ...values, department: e.target.value })}/></label>
      <label>Enrollment number (optional)<input value={values.enrollmentNumber} onChange={e => setValues({ ...values, enrollmentNumber: e.target.value })}/></label>
    </>}
    <label>Username<input required autoComplete="username" value={values.username} onChange={e => setValues({ ...values, username: e.target.value })}/></label>
    <label>Password<input required type="password" minLength={mode === "register" ? 8 : undefined} autoComplete={mode === "register" ? "new-password" : "current-password"} value={values.password} onChange={e => setValues({ ...values, password: e.target.value })}/></label>
    {error && <div className="error">{error}</div>}<button disabled={submitting}>{submitting ? "Please wait..." : mode === "login" ? "Sign in" : "Create student account"}</button>
    <p className="auth-switch">{mode === "login" ? "New student?" : "Already have an account?"} <button type="button" className="text-button" onClick={switchMode}>{mode === "login" ? "Sign up" : "Sign in"}</button></p>
  </form></main>;
}

function App() {
  const [session, setSession] = useState(() => JSON.parse(localStorage.getItem("session") || "null"));
  const [tab, setTab] = useState("dashboard");
  const [internships, setInternships] = useState([]);
  const [selected, setSelected] = useState(null);
  const [activity, setActivity] = useState({ documents: [], reports: [], feedback: [], evaluation: null });
  const [notifications, setNotifications] = useState([]);
  const [summary, setSummary] = useState(null);
  const [error, setError] = useState("");
  const headers = useMemo(() => ({ Authorization: `Bearer ${session?.token}` }), [session]);
  const is = role => session?.user.role === role;
  const load = async () => {
    try {
      const [items, notes] = await Promise.all([
        api("/internships", { headers }), api("/notifications", { headers })
      ]);
      setInternships(items); setNotifications(notes);
      if (["FACULTY", "ADMINISTRATOR"].includes(session.user.role)) {
        setSummary(await api("/reports/summary", { headers }));
      } else setSummary(null);
      if (items.length) select(items[0]);
    } catch (e) { setError(e.message); }
  };
  const select = async item => { setSelected(item); setActivity(await api(`/internships/${item.internshipId}/activity`, { headers })); };
  useEffect(() => { if (session) load(); }, [session]);
  function login(value) { localStorage.setItem("session", JSON.stringify(value)); setSession(value); }
  function logout() { localStorage.clear(); setSession(null); }
  if (!session) return <Login onLogin={login}/>;
  const role = session.user.role;
  const nav = role === "STUDENT"
    ? [["dashboard", "Overview"], ["internship", "My internships"], ["activity", "Documents & reports"], ["profile", "My profile"]]
    : role === "FACULTY"
      ? [["dashboard", "Overview"], ["internship", "Review internships"], ["activity", "Reports & documents"], ["evaluation", "Evaluations"], ["profile", "My profile"]]
      : role === "INDUSTRY_SUPERVISOR"
        ? [["dashboard", "Overview"], ["internship", "Assigned interns"], ["feedback", "Feedback"], ["profile", "My profile"]]
        : [["dashboard", "Overview"], ["users", "Users"], ["companies", "Companies"], ["reports", "Reports"], ["profile", "My profile"]];
  return <div className="app"><aside><div className="brand">Internship<span>Hub</span></div><p className="muted">{role.replaceAll("_", " ")}</p><nav>{nav.map(([key, label]) => <button className={tab === key ? "active" : ""} onClick={() => setTab(key)} key={key}>{label}</button>)}</nav><button className="logout" onClick={logout}>Log out</button></aside>
    <section className="content"><header><div><p className="eyebrow">WORKSPACE</p><h1>Good morning, {session.user.fullName.split(" ")[0]}</h1></div><div className="header-actions"><span className="role">{role}</span><button className="bell" onClick={() => setTab("notifications")}>Notifications {notifications.filter(n => !n.read).length}</button></div></header>
      {error && <div className="error">{error}</div>}
      {tab === "dashboard" && <Dashboard role={role} internships={internships} notifications={notifications} summary={summary} onSelect={select} onNavigate={setTab}/>}
      {tab === "internship" && <InternshipModule role={role} internships={internships} selected={selected} onSelect={select} onReload={load} headers={headers} setError={setError}/>}
      {tab === "activity" && <ActivityModule role={role} selected={selected} activity={activity} onReload={() => selected && select(selected)} headers={headers} setError={setError}/>}
      {tab === "feedback" && <FeedbackModule internships={internships} selected={selected} activity={activity} onSelect={select} headers={headers} setError={setError}/>}
      {tab === "evaluation" && <EvaluationModule internships={internships} selected={selected} activity={activity} onSelect={select} headers={headers} setError={setError}/>}
      {tab === "users" && <UsersModule headers={headers} setError={setError}/>}
      {tab === "companies" && <CompaniesModule headers={headers} setError={setError}/>}
      {tab === "reports" && <ReportsModule headers={headers} setError={setError}/>}
      {tab === "profile" && <ProfileModule session={session} headers={headers} setSession={value => { const next = { ...session, user: value }; localStorage.setItem("session", JSON.stringify(next)); setSession(next); }} setError={setError}/>}
      {tab === "notifications" && <NotificationsModule notifications={notifications} headers={headers} onReload={load}/>}
    </section>
  </div>;
}

function Dashboard({ role, internships, notifications, summary, onSelect, onNavigate }) {
  const counts = { submitted: internships.filter(i => i.status === "SUBMITTED").length, approved: internships.filter(i => ["FACULTY_APPROVED", "IN_PROGRESS"].includes(i.status)).length, completed: internships.filter(i => i.status === "COMPLETED").length };
  const actionCount = role === "FACULTY" ? (summary?.pendingApprovals || counts.submitted) : role === "ADMINISTRATOR" ? (summary?.pendingApprovals || 0) : notifications.filter(n => !n.read).length;
  return <><div className="stats"><Stat label="Total internships" value={summary?.internships ?? internships.length}/><Stat label={role === "FACULTY" ? "Awaiting review" : "Approved / active"} value={role === "FACULTY" ? actionCount : counts.approved}/><Stat label="Completed" value={summary?.completed ?? counts.completed}/><Stat label="Action items" value={actionCount}/></div>{summary && <section className="panel insight-panel"><div><p className="eyebrow">WORKFLOW HEALTH</p><h2>{summary.pendingApprovals ? `${summary.pendingApprovals} internship${summary.pendingApprovals === 1 ? "" : "s"} need attention` : "All internship approvals are up to date"}</h2><p className="muted">{summary.reviewedReports}/{summary.reports} progress reports reviewed · {summary.verifiedDocuments}/{summary.documents} documents verified</p></div><button onClick={() => onNavigate(role === "ADMINISTRATOR" ? "reports" : "internship")}>{summary.pendingApprovals ? "Open review queue" : "View reports"}</button></section>}<div className="two-col"><section className="panel"><div className="section-heading"><div><p className="eyebrow">LIVE PIPELINE</p><h2>Recent internships</h2></div><button className="text-button" onClick={() => onNavigate("internship")}>View all</button></div>{internships.slice(0, 5).map(i => <button className="list-row" onClick={() => { onSelect(i); onNavigate("internship"); }} key={i.internshipId}><span><b>{i.title}</b><small>{i.studentName} · {i.company}</small></span><em>{i.status}</em></button>)}{!internships.length && <Empty text="No internships found."/>}</section><section className="panel"><div className="section-heading"><div><p className="eyebrow">NEXT ACTIONS</p><h2>Notifications</h2></div><button className="text-button" onClick={() => onNavigate("notifications")}>See all</button></div>{notifications.slice(0, 5).map(n => <div className={`list-row ${n.read ? "" : "unread"}`} key={n.notificationId}><span><b>{n.title}</b><small>{n.message}</small></span>{!n.read && <em>NEW</em>}</div>)}{!notifications.length && <Empty text="No notifications."/>}</section></div></>;
}
function Stat({ label, value }) { return <div className="stat"><span>{label}</span><strong>{value}</strong></div>; }
function Empty({ text }) { return <div className="empty-state"><span className="empty-icon">—</span><strong>{text}</strong><small>There is nothing to show here yet.</small></div>; }

function InternshipModule({ role, internships, selected, onSelect, onReload, headers, setError }) {
  const student = role === "STUDENT"; const [form, setForm] = useState({ company: "", title: "", description: "", startDate: "", endDate: "" });
  const [query, setQuery] = useState(""); const [filter, setFilter] = useState("ALL");
  const filtered = internships.filter(item => `${item.title} ${item.company} ${item.studentName}`.toLowerCase().includes(query.toLowerCase()) && (filter === "ALL" || item.status === filter));
  async function create(event) { event.preventDefault(); try { await api("/internships", { ...json(form), headers }); setForm({ company: "", title: "", description: "", startDate: "", endDate: "" }); onReload(); } catch (e) { setError(e.message); } }
  async function decide(status) { try { await api(`/internships/${selected.internshipId}/decision`, { method: "PATCH", body: JSON.stringify({ status, facultyFeedback: window.prompt("Feedback") || "" }), headers }); onReload(); } catch (e) { setError(e.message); } }
  async function status(value) { try { await api(`/internships/${selected.internshipId}/status`, { method: "PATCH", body: JSON.stringify({ status: value }), headers }); onReload(); } catch (e) { setError(e.message); } }
  const selectedVisible = selected && filtered.some(item => item.internshipId === selected.internshipId);
  return <><div className="page-title"><div><p className="eyebrow">INTERNSHIP LIFECYCLE</p><h2>{student ? "My internships" : "Student internships"}</h2><p>Search, filter, and manage every placement from submission to completion.</p></div></div>{student && <form className="panel form-grid" onSubmit={create}><h3>Register internship</h3><input placeholder="Company" required value={form.company} onChange={e => setForm({ ...form, company: e.target.value })}/><input placeholder="Title" required value={form.title} onChange={e => setForm({ ...form, title: e.target.value })}/><input type="date" required value={form.startDate} onChange={e => setForm({ ...form, startDate: e.target.value })}/><input type="date" required value={form.endDate} onChange={e => setForm({ ...form, endDate: e.target.value })}/><textarea placeholder="Description" value={form.description} onChange={e => setForm({ ...form, description: e.target.value })}/><button>Submit internship</button></form>}<div className="two-col"><section className="panel"><div className="section-heading"><div><h3>Records</h3><small className="muted">{filtered.length} of {internships.length} placements</small></div></div><div className="toolbar"><input aria-label="Search internships" placeholder="Search title, student, company..." value={query} onChange={e => setQuery(e.target.value)}/><select aria-label="Filter by status" value={filter} onChange={e => setFilter(e.target.value)}><option value="ALL">All statuses</option>{["SUBMITTED", "FACULTY_APPROVED", "FACULTY_REJECTED", "IN_PROGRESS", "COMPLETED"].map(statusValue => <option key={statusValue}>{statusValue}</option>)}</select></div>{filtered.map(i => <button className={`list-row ${selected?.internshipId === i.internshipId ? "selected" : ""}`} onClick={() => onSelect(i)} key={i.internshipId}><span><b>{i.title}</b><small>{i.studentName} · {i.company}</small></span><em>{i.status}</em></button>)}{!filtered.length && <Empty text="No matching internships."/>}</section>{selectedVisible && <section className="panel detail"><p className="eyebrow">PLACEMENT DETAILS</p><h3>{selected.title}</h3><p>{selected.company} · {selected.startDate.slice(0, 10)} to {selected.endDate.slice(0, 10)}</p><span className="status">{selected.status}</span><div className="lifecycle"><span className={["SUBMITTED", "FACULTY_APPROVED", "IN_PROGRESS", "COMPLETED"].includes(selected.status) ? "done" : ""}>Submitted</span><span className={["IN_PROGRESS", "COMPLETED"].includes(selected.status) ? "done" : ""}>Active</span><span className={selected.status === "COMPLETED" ? "done" : ""}>Completed</span></div>{selected.facultyFeedback && <div className="notice">Faculty: {selected.facultyFeedback}</div>}{role === "FACULTY" && selected.status === "SUBMITTED" && <div className="actions"><button onClick={() => decide("FACULTY_APPROVED")}>Approve</button><button className="danger" onClick={() => decide("FACULTY_REJECTED")}>Reject</button></div>}{role === "FACULTY" && <select onChange={e => status(e.target.value)} defaultValue=""><option value="" disabled>Change lifecycle status</option><option value="IN_PROGRESS">In progress</option><option value="COMPLETED">Completed</option></select>}</section>}</div></>;
}

function ActivityModule({ role, selected, activity, onReload, headers, setError }) {
  const student = role === "STUDENT"; const [doc, setDoc] = useState({ name: "", path: "", type: "" }); const [report, setReport] = useState({ title: "", content: "", week: "" });
  if (!selected) return <Empty text="Select an internship first."/>;
  async function submitDoc(e) { e.preventDefault(); try { await api(`/internships/${selected.internshipId}/documents`, { ...json(doc), headers }); setDoc({ name: "", path: "", type: "" }); onReload(); } catch (x) { setError(x.message); } }
  async function submitReport(e) { e.preventDefault(); try { await api(`/internships/${selected.internshipId}/reports`, { ...json(report), headers }); setReport({ title: "", content: "", week: "" }); onReload(); } catch (x) { setError(x.message); } }
  async function review(reportId) { try { await api(`/reports/${reportId}/review`, { method: "PATCH", body: JSON.stringify({ facultyComment: window.prompt("Review comment") || "" }), headers }); onReload(); } catch (x) { setError(x.message); } }
  async function verify(documentId) { try { await api(`/documents/${documentId}/verify`, { method: "PATCH", body: JSON.stringify({}), headers }); onReload(); } catch (x) { setError(x.message); } }
  return <div className="two-col"><section className="panel"><h2>Documents</h2>{student && <form className="stack" onSubmit={submitDoc}><input placeholder="Document name" required value={doc.name} onChange={e => setDoc({ ...doc, name: e.target.value })}/><input placeholder="File path or URL" required value={doc.path} onChange={e => setDoc({ ...doc, path: e.target.value })}/><input placeholder="Type (offer letter, report...)" value={doc.type} onChange={e => setDoc({ ...doc, type: e.target.value })}/><button>Add document</button></form>}{activity.documents.map(d => <div className="list-row" key={d.documentId}><span><b>{d.name}</b><small>{d.type || "Document"} · {d.path}</small></span>{d.verified ? <strong className="good">Verified</strong> : role === "FACULTY" ? <button onClick={() => verify(d.documentId)}>Verify</button> : <em>Pending</em>}</div>)}{!activity.documents.length && <Empty text="No documents submitted."/>}</section><section className="panel"><h2>Progress reports</h2>{student && <form className="stack" onSubmit={submitReport}><input placeholder="Report title" required value={report.title} onChange={e => setReport({ ...report, title: e.target.value })}/><input type="number" min="1" placeholder="Week number" value={report.week} onChange={e => setReport({ ...report, week: e.target.value })}/><textarea placeholder="Work completed, challenges, next steps" required value={report.content} onChange={e => setReport({ ...report, content: e.target.value })}/><button>Submit report</button></form>}{activity.reports.map(r => <div className="report" key={r.reportId}><b>{r.title} {r.week && `(Week ${r.week})`}</b><p>{r.content}</p>{role === "FACULTY" && !r.reviewed && <button onClick={() => review(r.reportId)}>Review report</button>}{r.reviewed && <small className="good">Reviewed: {r.facultyComment || "Approved"}</small>}</div>)}{!activity.reports.length && <Empty text="No reports submitted."/>}</section></div>;
}

function FeedbackModule({ internships, selected, activity, onSelect, headers, setError }) {
  const [form, setForm] = useState({ rating: 5, technicalSkills: 5, communication: 5, professionalism: 5, comments: "" });
  if (!selected) return <Empty text="Select an assigned internship first."/>;
  async function save(e) { e.preventDefault(); try { await api(`/internships/${selected.internshipId}/feedback`, { ...json(form), headers }); onSelect(selected); } catch (x) { setError(x.message); } }
  return <div className="two-col"><section className="panel"><h2>Assigned interns</h2>{internships.map(i => <button className="list-row" onClick={() => onSelect(i)} key={i.internshipId}><span><b>{i.studentName}</b><small>{i.title} · {i.company}</small></span><em>{i.status}</em></button>)}</section><form className="panel stack" onSubmit={save}><h2>Industry evaluation</h2>{["rating", "technicalSkills", "communication", "professionalism"].map(k => <label key={k}>{k.replace(/([A-Z])/g, " $1")}<input type="number" min="1" max="5" required value={form[k]} onChange={e => setForm({ ...form, [k]: e.target.value })}/></label>)}<textarea placeholder="Detailed supervisor comments" required value={form.comments} onChange={e => setForm({ ...form, comments: e.target.value })}/><button>Save feedback</button>{activity.feedback.map(f => <div className="notice" key={f.feedbackId}>Existing feedback: {f.comments}</div>)}</form></div>;
}

function EvaluationModule({ internships, selected, activity, onSelect, headers, setError }) {
  const [form, setForm] = useState({ attendance: 0, performance: 0, reportQuality: 0, viva: 0, comments: "" });
  if (!selected) return <Empty text="Select an internship first."/>;
  async function save(e) { e.preventDefault(); try { await api(`/internships/${selected.internshipId}/evaluation`, { ...json(form), headers }); onSelect(selected); } catch (x) { setError(x.message); } }
  return <div className="two-col"><section className="panel"><h2>Evaluation candidates</h2>{internships.map(i => <button className="list-row" onClick={() => onSelect(i)} key={i.internshipId}><span><b>{i.studentName}</b><small>{i.title}</small></span><em>{i.status}</em></button>)}</section><form className="panel stack" onSubmit={save}><h2>Final evaluation</h2>{["attendance", "performance", "reportQuality", "viva"].map(k => <label key={k}>{k.replace(/([A-Z])/g, " $1")} / 10<input type="number" min="0" max="10" required value={form[k]} onChange={e => setForm({ ...form, [k]: e.target.value })}/></label>)}<textarea placeholder="Final comments" value={form.comments} onChange={e => setForm({ ...form, comments: e.target.value })}/><button>Submit evaluation</button>{activity.evaluation && <div className="notice">Evaluation submitted.</div>}</form></div>;
}

function UsersModule({ headers, setError }) {
  const [users, setUsers] = useState([]); const [form, setForm] = useState({ fullName: "", email: "", username: "", password: "student123", role: "STUDENT" });
  const load = async () => setUsers(await api("/users", { headers })); useEffect(() => { load().catch(e => setError(e.message)); }, []);
  async function create(e) { e.preventDefault(); try { await api("/users", { ...json(form), headers }); setForm({ ...form, fullName: "", email: "", username: "" }); load(); } catch (x) { setError(x.message); } }
  async function toggle(u) { try { await api(`/users/${u.userId}`, { method: "PATCH", body: JSON.stringify({ active: !u.active }), headers }); load(); } catch (x) { setError(x.message); } }
  return <div className="two-col"><form className="panel stack" onSubmit={create}><h2>Create user</h2>{["fullName", "email", "username", "password"].map(k => <input key={k} placeholder={k} required value={form[k]} onChange={e => setForm({ ...form, [k]: e.target.value })}/>)}<select value={form.role} onChange={e => setForm({ ...form, role: e.target.value })}><option>STUDENT</option><option>FACULTY</option><option>INDUSTRY_SUPERVISOR</option><option>ADMINISTRATOR</option></select><button>Create account</button></form><section className="panel"><h2>All users</h2>{users.map(u => <div className="list-row" key={u.userId}><span><b>{u.fullName}</b><small>{u.username} · {u.role}</small></span><button onClick={() => toggle(u)}>{u.active ? "Disable" : "Enable"}</button></div>)}</section></div>;
}

function CompaniesModule({ headers, setError }) {
  const [companies, setCompanies] = useState([]); const [form, setForm] = useState({ name: "", contactName: "", contactEmail: "", address: "" });
  const load = async () => setCompanies(await api("/companies", { headers })); useEffect(() => { load().catch(e => setError(e.message)); }, []);
  async function create(e) { e.preventDefault(); try { await api("/companies", { ...json(form), headers }); setForm({ name: "", contactName: "", contactEmail: "", address: "" }); load(); } catch (x) { setError(x.message); } }
  return <div className="two-col"><form className="panel stack" onSubmit={create}><h2>Add company</h2>{Object.keys(form).map(k => <input key={k} placeholder={k} required={k === "name"} value={form[k]} onChange={e => setForm({ ...form, [k]: e.target.value })}/>)}<button>Add company</button></form><section className="panel"><h2>Companies</h2>{companies.map(c => <div className="list-row" key={c.companyId}><span><b>{c.name}</b><small>{c.contactName} · {c.contactEmail}</small></span><em>{c.active ? "Active" : "Inactive"}</em></div>)}</section></div>;
}

function ReportsModule({ headers, setError }) { const [summary, setSummary] = useState(null); useEffect(() => { api("/reports/summary", { headers }).then(setSummary).catch(e => setError(e.message)); }, []); return <section className="panel reports-page"><div className="page-title"><div><p className="eyebrow">SYSTEM INTELLIGENCE</p><h2>Reports & analytics</h2><p>Monitor placement health, review throughput, and completion progress.</p></div></div>{summary ? <><div className="stats"><Stat label="Active users" value={summary.users}/><Stat label="Internships" value={summary.internships}/><Stat label="Documents verified" value={`${summary.verifiedDocuments}/${summary.documents}`}/><Stat label="Reports reviewed" value={`${summary.reviewedReports}/${summary.reports}`}/><Stat label="Completed" value={summary.completed}/></div><h3>Status distribution</h3><div className="status-bars">{summary.statusBreakdown.map(item => <div className="status-bar" key={item.status}><div><span>{item.status.replaceAll("_", " ")}</span><b>{item.count}</b></div><i style={{ width: `${Math.max(8, (item.count / Math.max(summary.internships, 1)) * 100)}%` }}/></div>)}</div></> : <Empty text="Loading report..."/>}</section>; }
function ProfileModule({ session, headers, setSession, setError }) { const [form, setForm] = useState(session.user); async function save(e) { e.preventDefault(); try { const user = await api("/me", { method: "PATCH", body: JSON.stringify(form), headers }); setSession(user); } catch (x) { setError(x.message); } } return <form className="panel profile stack" onSubmit={save}><h2>My profile</h2><input value={form.fullName || ""} onChange={e => setForm({ ...form, fullName: e.target.value })}/><input type="email" value={form.email || ""} onChange={e => setForm({ ...form, email: e.target.value })}/><input value={form.department || ""} placeholder="Department" onChange={e => setForm({ ...form, department: e.target.value })}/><button>Save profile</button></form>; }
function NotificationsModule({ notifications, headers, onReload }) { async function read(id) { await api(`/notifications/${id}/read`, { method: "PATCH", headers }); onReload(); } return <section className="panel"><h2>Notifications</h2>{notifications.map(n => <div className={`list-row ${n.read ? "" : "unread"}`} key={n.notificationId}><span><b>{n.title}</b><small>{n.message}</small></span>{!n.read && <button onClick={() => read(n.notificationId)}>Mark read</button>}</div>)}</section>; }

createRoot(document.getElementById("root")).render(<App/>);
