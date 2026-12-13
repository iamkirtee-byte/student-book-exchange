import { useState } from 'react'
import { Link, Navigate, useLocation, useNavigate } from 'react-router-dom'
import { useAuth } from '../AuthContext'
import { getErrorMessage } from '../api'
import { Notice } from '../components'

function AuthFrame({ title, description, children, footer }) {
  return <section className="auth-wrap"><div className="auth-art"><span className="eyebrow">A GOOD READ IS NEVER WASTED</span><div className="auth-art-book"><span>THE CAMPUS<br/>COMMONS</span><b>STORIES<br/>SHARED.</b><small>VOL. 01 · STUDENT EDITION</small></div><p>Find the book.<br/><em>Find your people.</em></p></div><div className="auth-panel"><p className="eyebrow">WELCOME TO MARGIN</p><h1>{title}</h1><p className="muted">{description}</p>{children}<div className="auth-footer">{footer}</div></div></section>
}

export function LoginPage() {
  const { user, login } = useAuth()
  const navigate = useNavigate()
  const location = useLocation()
  const [form, setForm] = useState({ email: '', password: '' })
  const [error, setError] = useState('')
  const [busy, setBusy] = useState(false)
  if (user) return <Navigate to="/app" replace />
  async function submit(event) {
    event.preventDefault(); setError(''); setBusy(true)
    try { await login(form); navigate(location.state?.from || '/app', { replace: true }) }
    catch (reason) { setError(getErrorMessage(reason)) }
    finally { setBusy(false) }
  }
  return <AuthFrame title="Good to see you." description="Log in to your campus book exchange." footer={<>New to Margin? <Link to="/register">Create a student account <span>↗</span></Link></>}>
    <form className="form-stack" onSubmit={submit}>
      <Notice kind="error">{error}</Notice>
      <label>Email address<input autoComplete="email" type="email" required value={form.email} onChange={(e) => setForm({ ...form, email: e.target.value })} placeholder="you@campus.edu"/></label>
      <label>Password<input autoComplete="current-password" type="password" required value={form.password} onChange={(e) => setForm({ ...form, password: e.target.value })} placeholder="Your password"/></label>
      <button disabled={busy} className="button button-dark button-wide">{busy ? 'Logging in…' : 'Log in'} <span>↗</span></button>
    </form>
  </AuthFrame>
}

export function RegisterPage() {
  const { user, register } = useAuth()
  const navigate = useNavigate()
  const [form, setForm] = useState({ name: '', email: '', password: '' })
  const [error, setError] = useState('')
  const [busy, setBusy] = useState(false)
  if (user) return <Navigate to="/app" replace />
  async function submit(event) {
    event.preventDefault(); setError(''); setBusy(true)
    try { await register(form); navigate('/app', { replace: true }) }
    catch (reason) { setError(getErrorMessage(reason)) }
    finally { setBusy(false) }
  }
  return <AuthFrame title="Join the exchange." description="Create a student account and start sharing." footer={<>Already have an account? <Link to="/login">Log in <span>↗</span></Link></>}>
    <form className="form-stack" onSubmit={submit}>
      <Notice kind="error">{error}</Notice>
      <label>Your name<input autoComplete="name" required maxLength="100" value={form.name} onChange={(e) => setForm({ ...form, name: e.target.value })} placeholder="What should we call you?"/></label>
      <label>Campus email<input autoComplete="email" type="email" required value={form.email} onChange={(e) => setForm({ ...form, email: e.target.value })} placeholder="you@campus.edu"/></label>
      <label>Create a password<input autoComplete="new-password" type="password" required minLength="8" maxLength="72" value={form.password} onChange={(e) => setForm({ ...form, password: e.target.value })} placeholder="At least 8 characters"/><small>Use at least 8 characters.</small></label>
      <button disabled={busy} className="button button-dark button-wide">{busy ? 'Creating account…' : 'Create student account'} <span>↗</span></button>
    </form>
  </AuthFrame>
}
