import { useState } from 'react'
import { Link, Navigate } from 'react-router-dom'
import Field from '../components/common/Field.jsx'
import { useAuth } from '../context/AuthContext.js'

export default function Login() {
  const { admin, login } = useAuth()
  const [error, setError] = useState('')

  function handleSubmit(event) {
    event.preventDefault()
    const email = new FormData(event.currentTarget).get('email').trim()
    const result = login(email)
    if (!result.ok) setError(result.error)
  }

  if (admin) return <Navigate to="/" replace />

  return (
    <section className="card narrow stack" aria-labelledby="login-title">
      <div>
        <h1 id="login-title">Admin Sign In</h1>
        <p className="muted">Use an email address and any password for the local demo.</p>
      </div>
      <form className="form" onSubmit={handleSubmit}>
        <Field label="Email">
          <input name="email" type="email" autoComplete="email" required />
        </Field>
        <Field label="Password">
          <input name="password" type="password" autoComplete="current-password" required />
        </Field>
        {error && <p className="error" role="alert">{error}</p>}
        <button type="submit" className="btn btn-primary">Sign In</button>
      </form>
      <Link to="/">Back to Home</Link>
    </section>
  )
}
