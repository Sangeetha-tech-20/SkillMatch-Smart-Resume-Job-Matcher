import { useEffect, useRef, useState } from 'react'
import { useNavigate } from 'react-router-dom'
import Shell from '../components/Shell'
import Toast from '../components/Toast'
import api from '../services/api'

export default function ResumePage(){
  const [resumes,setResumes]=useState([]); const [file,setFile]=useState(null); const [progress,setProgress]=useState(0); const [loading,setLoading]=useState(false); const [toast,setToast]=useState(null); const [drag,setDrag]=useState(false); const input=useRef(); const navigate=useNavigate()
  const load=()=>api.get('/resumes').then(r=>setResumes(r.data)).catch(()=>{})
  useEffect(()=>{ load() },[])
  const valid=f=>f?.type==='application/pdf'&&f.size<=5*1024*1024
  const choose=f=>{if(valid(f)){setFile(f);setToast(null)}else setToast({message:'Choose a PDF smaller than 5 MB',type:'error'})}
  const upload=async()=>{if(!file)return setToast({message:'Select a PDF resume first',type:'error'});setLoading(true);setProgress(20);try{const r=await api.post('/resumes',{file},{headers:{'Content-Type':'multipart/form-data'},onUploadProgress:e=>setProgress(Math.round(e.loaded/e.total*100))});setToast({message:'Resume uploaded successfully'});setFile(null);load();setTimeout(()=>navigate('/job',{state:{resumeId:r.data.id}}),700)}catch(e){setToast({message:e.response?.data?.message||'Upload failed',type:'error'})}finally{setLoading(false);setProgress(0)}}
  const remove=async id=>{if(!window.confirm('Delete this resume?'))return;await api.delete(`/resumes/${id}`);load();setToast({message:'Resume deleted'})}
  return <Shell title="Resume upload"><div className="page-heading"><div><span className="eyebrow">YOUR PROFILE ASSET</span><h2>Upload a resume</h2></div></div><div className="resume-layout"><section className="card resume-drop"><div className={drag?'dropzone active':'dropzone'} onDragOver={e=>{e.preventDefault();setDrag(true)}} onDragLeave={()=>setDrag(false)} onDrop={e=>{e.preventDefault();setDrag(false);choose(e.dataTransfer.files[0])}} onClick={()=>input.current.click()}><input ref={input} type="file" accept="application/pdf" hidden onChange={e=>choose(e.target.files[0])}/><div className="upload-icon">↥</div><h3>{file?file.name:'Drop your resume PDF here'}</h3><p>{file?`${(file.size/1024/1024).toFixed(2)} MB`:'PDF format • Maximum 5 MB'}</p><button type="button" className="browse-button">Browse files</button></div>{loading&&<div className="progress"><span style={{width:`${progress}%`}}/><b>{progress}%</b></div>}<button className="primary-button full" onClick={upload} disabled={loading}>{loading?'Uploading...':'Upload and continue'}<span>→</span></button></section>
  <section className="card resume-list"><div className="card-head"><div><span className="eyebrow">LIBRARY</span><h3>Recent resumes</h3></div><b>{resumes.length}</b></div>{resumes.length?resumes.map(r=><article className="resume-row" key={r.id}><div className="pdf-icon">PDF</div><div><b>{r.originalFilename}</b><small>{r.extractedSkills?.length||0} skills detected</small></div><button title="Delete" onClick={()=>remove(r.id)}>×</button></article>):<div className="empty-state"><span>▧</span><p>No resumes uploaded</p></div>}</section></div><Toast {...toast} onClose={()=>setToast(null)}/></Shell>
}
