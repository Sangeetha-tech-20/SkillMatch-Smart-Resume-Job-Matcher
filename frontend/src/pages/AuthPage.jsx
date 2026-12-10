import { useState } from 'react'
import { Link, useNavigate } from 'react-router-dom'
import { useAuth } from '../context/AuthContext'

export default function AuthPage({ mode }) {
  const isRegister = mode === 'register'
  const navigate = useNavigate()
  const { login, register } = useAuth()
  const [form, setForm] = useState({ fullName: '', email: '', password: '', confirmPassword: '', rememberMe: true })
  const [showPassword, setShowPassword] = useState(false)
  const [error, setError] = useState('')
  const [success, setSuccess] = useState(false)
  const [loading, setLoading] = useState(false)

  const submit = async (event) => {
    event.preventDefault(); setError('')
    if (isRegister && form.password !== form.confirmPassword) return setError('Passwords do not match')
    if (isRegister && !/^(?=.*[a-z])(?=.*[A-Z])(?=.*\d).{8,72}$/.test(form.password)) return setError('Use 8+ characters with uppercase, lowercase and a number')
    setLoading(true)
    try {
      if (isRegister) await register({ fullName: form.fullName, email: form.email, password: form.password })
      else await login({ email: form.email, password: form.password, rememberMe: form.rememberMe })
      if (isRegister) setSuccess(true)
      setTimeout(() => navigate('/dashboard'), isRegister ? 800 : 100)
    } catch (err) {
      setError(err.response?.data?.message || 'Unable to complete the request')
    } finally { setLoading(false) }
  }

  return (
    <div className="auth-page">
      <aside className="auth-art"><div className="auth-brand"> <span className="brand-mark">S</span><b>SkillMatch</b></div><div className="auth-quote"><span>“</span><h2>Find the skills. Close the gaps. Move your career forward.</h2><p>Smart resume and job compatibility analysis.</p></div><div className="auth-orb" /></aside>
      <main className="auth-form-wrap"><div className="auth-form-card"><Link className="auth-mobile-brand" to="/"><span className="brand-mark">S</span>SkillMatch</Link><span className="section-kicker">{isRegister ? 'CREATE ACCOUNT' : 'WELCOME BACK'}</span><h1>{isRegister ? 'Start building your advantage' : 'Sign in to your workspace'}</h1><p>{isRegister ? 'Create your profile and begin your first analysis.' : 'Continue to your career dashboard.'}</p>
        {success && <div className="auth-success">Account created successfully. Redirecting...</div>}
        {error && <div className="auth-error">{error}</div>}
        <form onSubmit={submit}>
          {isRegister && <label>Full name<input value={form.fullName} onChange={e => setForm({...form, fullName:e.target.value})} placeholder="Your full name" required /></label>}
          <label>Email address<input type="email" value={form.email} onChange={e => setForm({...form, email:e.target.value})} placeholder="name@example.com" required /></label>
          <label>Password<div className="password-field"><input type={showPassword ? 'text' : 'password'} value={form.password} onChange={e => setForm({...form, password:e.target.value})} placeholder="Minimum 8 characters" required /><button type="button" onClick={() => setShowPassword(!showPassword)}>{showPassword ? 'Hide' : 'Show'}</button></div></label>
          {isRegister && <label>Confirm password<input type={showPassword ? 'text' : 'password'} value={form.confirmPassword} onChange={e => setForm({...form, confirmPassword:e.target.value})} placeholder="Repeat your password" required /></label>}
          {!isRegister && <label className="check-label"><input type="checkbox" checked={form.rememberMe} onChange={e => setForm({...form, rememberMe:e.target.checked})} />Remember me</label>}
          <button className="auth-submit" disabled={loading}>{loading ? 'Please wait...' : isRegister ? 'Create account' : 'Sign in'} <span>→</span></button>
        </form>
        <p className="auth-switch">{isRegister ? 'Already have an account?' : 'New to SkillMatch?'} <Link to={isRegister ? '/login' : '/register'}>{isRegister ? 'Sign in' : 'Create account'}</Link></p>
      </div></main>
    </div>
  )
}
