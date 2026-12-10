import { useNavigate } from 'react-router-dom'

export default function LandingPage() {
  const navigate = useNavigate()
  return (
    <div className="landing">
      <nav className="landing-nav">
        <button className="brand landing-brand" onClick={() => navigate('/')}><span className="brand-mark">S</span><span>SkillMatch</span></button>
        <div className="nav-links"><a href="#how">How it works</a><a href="#features">Features</a><a href="#benefits">Benefits</a></div>
        <div><button className="nav-login" onClick={() => navigate('/login')}>Sign in</button><button className="primary-button small" onClick={() => navigate('/register')}>Get started</button></div>
      </nav>
      <header className="hero">
        <div className="hero-copy">
          <div className="hero-tag"><span>✦</span> AI-powered career intelligence</div>
          <h1>Turn your resume into a <em>career advantage.</em></h1>
          <p>Compare your resume with real job requirements, discover your skill gaps and receive a focused improvement plan.</p>
          <div className="hero-actions"><button className="primary-button" onClick={() => navigate('/register')}>Analyze your resume <span>→</span></button><a className="text-button" href="#how">See how it works</a></div>
          <div className="trust-row"><span>✓ PDF-friendly</span><span>✓ Private by design</span><span>✓ Skill-focused</span></div>
        </div>
        <div className="hero-visual">
          <div className="orb orb-one"/><div className="orb orb-two"/>
          <div className="match-card">
            <div className="match-card-head"><span>Compatibility analysis</span><b>LIVE</b></div>
            <div className="score-ring"><div><strong>84%</strong><span>match</span></div></div>
            <div className="skill-progress"><span>Matched skills</span><b>12 / 14</b></div>
            <div className="skill-bars"><div><i style={{width:'86%'}}/></div><div><i style={{width:'64%'}}/></div><div><i style={{width:'92%'}}/></div></div>
          </div>
        </div>
      </header>
      <section className="logo-strip"><span>BUILT FOR AMBITIOUS JOB SEEKERS</span><b>Java</b><b>React</b><b>MySQL</b><b>Spring</b><b>PDFBox</b></section>
      <section className="landing-section" id="how"><span className="section-kicker">HOW IT WORKS</span><h2>From resume to roadmap in minutes</h2><div className="steps"><article><b>01</b><div className="step-icon">↥</div><h3>Upload your resume</h3><p>Securely add a PDF and let the parser identify your skills.</p></article><article><b>02</b><div className="step-icon">◎</div><h3>Add a job description</h3><p>Paste the role requirements you want to target.</p></article><article><b>03</b><div className="step-icon">↗</div><h3>Build your gap plan</h3><p>Compare, prioritize and improve with clear actions.</p></article></div></section>
      <section className="landing-section feature-section" id="features"><div><span className="section-kicker">FEATURES</span><h2>Everything you need to understand your fit</h2></div><div className="feature-grid"><article><span>◉</span><h3>Skill compatibility</h3><p>See matched and missing requirements clearly.</p></article><article><span>▧</span><h3>Resume extraction</h3><p>Detect technical skills from text-based PDFs.</p></article><article><span>◷</span><h3>Analysis history</h3><p>Search and revisit previous comparisons.</p></article><article><span>↗</span><h3>Personal roadmap</h3><p>Turn gaps into practical learning actions.</p></article></div></section>
      <section className="landing-section benefits" id="benefits"><div><span className="section-kicker">WHY SKILLMATCH</span><h2>A smarter way to prepare for your next role</h2></div><div className="benefit-panel"><div><strong>3×</strong><span>clearer skill priorities</span></div><div><strong>5 min</strong><span>to create an analysis</span></div><div><strong>100%</strong><span>under your control</span></div></div></section>
      <footer><button className="brand landing-brand" onClick={() => navigate('/')}><span className="brand-mark">S</span><span>SkillMatch</span></button><p>Skill compatibility, not an official ATS or hiring assessment.</p><button className="text-button" onClick={() => navigate('/register')}>Start analyzing →</button></footer>
    </div>
  )
}
