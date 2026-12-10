import { useState } from 'react'
import { Link, Navigate } from 'react-router-dom'
import Field from '../components/common/Field.jsx'
import { useAuth } from '../context/AuthContext.js'

export default function Login() {
  const { admin, login } = useAuth()
  const [error, setError] = useState('')
  const [submitting, setSubmitting] = useState(false)

  async function handleSubmit(event) {
    event.preventDefault()
    const form = new FormData(event.currentTarget)
    const username = form.get('username').trim()
    const password = form.get('password')

    setError('')
    setSubmitting(true)
    const result = await login(username, password)
    setSubmitting(false)

    if (!result.ok) setError(result.error)
  }

  if (admin) return <Navigate to="/" replace />

  return (
    <section className="card narrow stack" aria-labelledby="login-title">
      <div>
        <h1 id="login-title">Placement Officer Sign In</h1>
        <p className="muted">Sign in with your admin username and password.</p>
      </div>
      <form className="form" onSubmit={handleSubmit}>
        <Field label="Username">
          <input name="username" autoComplete="username" required autoFocus />
        </Field>
        <Field label="Password">
          <input name="password" type="password" autoComplete="current-password" required />
        </Field>
        {error && <p className="error" role="alert">{error}</p>}
        <button type="submit" className="btn btn-primary" disabled={submitting}>
          {submitting ? 'Signing In…' : 'Sign In'}
        </button>
      </form>
      <Link to="/">Back to Home</Link>
    </section>
  )
}
