import { useEffect, useState } from 'react'
import { useNavigate, useParams } from 'react-router-dom'
import Shell from '../components/Shell'
import Loading from '../components/Loading'
import api from '../services/api'

export default function AnalysisPage(){
 const {id}=useParams(); const [data,setData]=useState(null); const [error,setError]=useState(''); const navigate=useNavigate()
 useEffect(()=>{if(!id)return;api.get(`/analyses/${id}`).then(r=>setData(r.data)).catch(e=>setError(e.response?.data?.message||'Analysis could not be loaded'))},[id])
 if(!id)return <Shell title="Analysis"><div className="card empty-detail"><span>◎</span><h2>No analysis selected</h2><p>Upload a resume and analyze a job description.</p><button className="primary-button" onClick={()=>navigate('/resume')}>Start new analysis</button></div></Shell>
 if(error)return <Shell title="Analysis"><div className="auth-error">{error}</div></Shell>
 if(!data)return <Shell title="Analysis"><Loading label="Preparing compatibility report"/></Shell>
 const pct=Math.round(data.matchPercentage||0)
 return <Shell title="Analysis report"><div className="analysis-heading"><div><span className="eyebrow">COMPATIBILITY REPORT</span><h2>{data.job?.jobTitle}</h2><p>{data.job?.companyName||'Company not specified'} • {data.job?.experienceLevel}</p></div><button className="secondary-button" onClick={()=>navigate('/job')}>New analysis</button></div>
  <div className="analysis-layout"><section className="card score-card"><span className="eyebrow">SKILL COMPATIBILITY</span><div className="big-score" style={{'--score':`${pct*3.6}deg`}}><div><strong>{pct}%</strong><span>match</span></div></div><h3>{data.overallResult}</h3><p>{data.matchedSkillCount} of {data.requiredSkillCount} required skills detected</p></section>
  <section className="card skill-card"><div className="card-head"><div><span className="eyebrow">SKILL BREAKDOWN</span><h3>Matched skills</h3></div><b className="success-badge">{data.matchedSkills?.length||0}</b></div><div className="badge-grid">{data.matchedSkills?.map(s=><span className="skill-badge matched" key={s}>✓ {s}</span>)}{!data.matchedSkills?.length&&<p className="muted">No detected matches</p>}</div></section>
  <section className="card skill-card"><div className="card-head"><div><span className="eyebrow">IMPROVEMENT AREA</span><h3>Missing skills</h3></div><b className="warning-badge">{data.missingSkills?.length||0}</b></div><div className="badge-grid">{data.missingSkills?.map(s=><span className="skill-badge missing" key={s}>+ {s}</span>)}{!data.missingSkills?.length&&<p className="muted">No missing requirements detected</p>}</div></section>
  <section className="card skill-card additional"><div className="card-head"><div><span className="eyebrow">ADDITIONAL VALUE</span><h3>Extra skills</h3></div><b>{data.additionalSkills?.length||0}</b></div><div className="badge-grid">{data.additionalSkills?.map(s=><span className="skill-badge additional" key={s}>{s}</span>)}</div></section>
  <section className="card recommendations"><span className="eyebrow">PERSONALIZED PLAN</span><h3>Recommended next steps</h3>{data.recommendations?.map((r,i)=><article key={i}><span>{i+1}</span><p>{r}</p></article>)}</section></div></Shell>
}
