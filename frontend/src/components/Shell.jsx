import { useEffect, useState } from 'react'
import { NavLink, useNavigate } from 'react-router-dom'
import { useAuth } from '../context/AuthContext'

export default function Shell({ title, children }) {
  const { user, logout } = useAuth()
  const navigate = useNavigate()
  const [open, setOpen] = useState(false)
  const [dark, setDark] = useState(() => localStorage.getItem('skillmatch_theme') === 'dark')

  useEffect(() => {
    document.documentElement.dataset.theme = dark ? 'dark' : 'light'
    localStorage.setItem('skillmatch_theme', dark ? 'dark' : 'light')
  }, [dark])

  const links = [
    ['/dashboard', '▦', 'Dashboard'], ['/resume', '↥', 'Resume'],
    ['/job', '◎', 'New analysis'], ['/history', '◷', 'History'], ['/profile', '◯', 'Profile']
  ]

  return (
    <div className="app-shell">
      <aside className={open ? 'sidebar open' : 'sidebar'}>
        <button className="sidebar-close" onClick={() => setOpen(false)}>×</button>
        <button className="brand" onClick={() => navigate('/dashboard')}><span className="brand-mark">S</span><span>SkillMatch</span></button>
        <nav>
          {links.map(([path, icon, label]) => (
            <NavLink key={path} to={path} onClick={() => setOpen(false)}>
              <span className="nav-icon">{icon}</span>{label}
            </NavLink>
          ))}
        </nav>
        <button className="theme-toggle" onClick={() => setDark(!dark)}>
          <span>{dark ? '☀' : '◐'}</span>{dark ? 'Light mode' : 'Dark mode'}
        </button>
      </aside>
      {open && <button className="sidebar-backdrop" aria-label="Close menu" onClick={() => setOpen(false)} />}
      <main className="main-area">
        <header className="topbar">
          <button className="menu-button" onClick={() => setOpen(true)}>☰</button>
          <div><span className="eyebrow">SKILLMATCH WORKSPACE</span><h1>{title}</h1></div>
          <div className="topbar-actions">
            <button className="icon-button" title="Notifications">♢</button>
            <button className="avatar" onClick={() => navigate('/profile')}>
              {(user?.fullName || 'U').charAt(0).toUpperCase()}
            </button>
            <button className="logout-button" onClick={() => { logout(); navigate('/') }}>Exit</button>
          </div>
        </header>
        <div className="page-content">{children}</div>
      </main>
    </div>
  )
}
