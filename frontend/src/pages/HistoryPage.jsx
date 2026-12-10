import { useEffect, useState } from 'react'
import { useNavigate } from 'react-router-dom'
import Shell from '../components/Shell'
import api from '../services/api'

export default function HistoryPage(){
 const [items,setItems]=useState([]); const [search,setSearch]=useState(''); const [from,setFrom]=useState(''); const [to,setTo]=useState(''); const navigate=useNavigate()
 const load=async()=>{const params={};if(search)params.search=search;if(from)params.from=from;if(to)params.to=to;const r=await api.get('/analyses',{params});setItems(r.data)}
 useEffect(()=>{load()},[])
 const remove=async id=>{if(window.confirm('Delete this analysis?')){await api.delete(`/analyses/${id}`);load()}}
 return <Shell title="Analysis history"><div className="page-heading"><div><span className="eyebrow">YOUR RECORDS</span><h2>Analysis history</h2></div><button className="primary-button" onClick={()=>navigate('/job')}>New analysis <span>＋</span></button></div><section className="card history-card"><div className="history-filters"><label>Search<input value={search} onChange={e=>setSearch(e.target.value)} placeholder="Job title or company"/></label><label>From<input type="date" value={from} onChange={e=>setFrom(e.target.value)}/></label><label>To<input type="date" value={to} onChange={e=>setTo(e.target.value)}/></label><button onClick={load}>Apply</button></div>{items.length?<div className="history-table"><div className="history-table-head"><span>Position</span><span>Match</span><span>Created</span><span>Actions</span></div>{items.map(a=><div className="history-row" key={a.id}><div><span className="history-icon">◎</span><div><b>{a.job?.jobTitle}</b><small>{a.job?.companyName||'Company not specified'}</small></div></div><strong>{Math.round(a.matchPercentage)}%</strong><time>{new Date(a.createdAt).toLocaleDateString()}</time><div><button onClick={()=>navigate(`/analysis/${a.id}`)}>View</button><button className="danger" onClick={()=>remove(a.id)}>Delete</button></div></div>)}</div>:<div className="empty-state"><span>◷</span><p>No matching analysis records</p></div>}</section></Shell>
}
