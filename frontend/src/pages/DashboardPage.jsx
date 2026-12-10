import { useEffect, useState } from 'react'
import { useNavigate } from 'react-router-dom'
import Shell from '../components/Shell'
import Loading from '../components/Loading'
import api from '../services/api'
import { useAuth } from '../context/AuthContext'

export default function DashboardPage() {
  const [data, setData] = useState(null)
  const [error, setError] = useState('')
  const { user } = useAuth()
  const navigate = useNavigate()

  useEffect(() => { api.get('/dashboard').then(r => setData(r.data)).catch(e => setError(e.response?.data?.message || 'Dashboard could not be loaded')) }, [])

  return <Shell title="Overview"><div className="welcome-row"><div><span className="eyebrow">CAREER COMMAND CENTER</span><h2>Welcome back, {user?.fullName?.split(' ')[0] || 'Job seeker'}</h2><p>Here's where your resume and career opportunities stand.</p></div><button className="primary-button" onClick={() => navigate('/resume')}>Upload resume <span>↥</span></button></div>
    {error && <div className="auth-error">{error}</div>}{!data ? <Loading label="Loading your career insights" /> : <>
      <div className="stat-grid"><Stat label="Resumes uploaded" value={data.totalResumes} icon="▧" tone="violet"/><Stat label="Job analyses" value={data.totalAnalyses} icon="◎" tone="blue"/><Stat label="Average match" value={`${Math.round(data.averageMatchPercentage || 0)}%`} icon="↗" tone="pink"/><Stat label="Best match" value={`${Math.round(data.bestMatchPercentage || 0)}%`} icon="◆" tone="green"/></div>
      <div className="dashboard-grid"><section className="card chart-card"><div className="card-head"><div><span className="eyebrow">PERFORMANCE</span><h3>Match score overview</h3></div><b>Recent</b></div><div className="chart-bars">{(data.recentAnalyses?.length ? data.recentAnalyses : [{matchPercentage:0},{matchPercentage:0},{matchPercentage:0},{matchPercentage:0},{matchPercentage:0}]).slice().reverse().map((a,i)=><div key={i}><span style={{height:`${Math.max(8,a.matchPercentage)}%`}}/><small>{i+1}</small></div>)}</div></section>
      <section className="card activity-card"><div className="card-head"><div><span className="eyebrow">ACTIVITY</span><h3>Recent analysis</h3></div><button onClick={() => navigate('/history')}>View all</button></div>{data.recentAnalyses?.length ? data.recentAnalyses.slice(0,4).map(a => <button className="activity-row" key={a.id} onClick={() => navigate(`/analysis/${a.id}`)}><span className="activity-icon">◎</span><div><b>{a.jobTitle}</b><small>{a.companyName || 'Company not specified'}</small></div><strong>{Math.round(a.matchPercentage)}%</strong></button>) : <div className="empty-state"><span>◎</span><p>No analyses yet</p><button onClick={() => navigate('/resume')}>Create one</button></div>}</section></div>
    </>}</Shell>
}
function Stat({label,value,icon,tone}){return <article className={`stat-card ${tone}`}><div className="stat-icon">{icon}</div><div><span>{label}</span><strong>{value}</strong></div><i>↗</i></article>}
