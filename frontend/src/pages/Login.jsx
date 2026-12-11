import { useRef, useState } from 'react'
import { Link, Navigate } from 'react-router-dom'

import Field from '../components/common/Field.jsx'
import { useAuth } from '../context/AuthContext.js'

export default function Login() {
  const { admin, checking, sessionError, login } = useAuth()

  const [error, setError] = useState('')
  const [submitting, setSubmitting] = useState(false)

  const submissionLock = useRef(false)

  async function handleSubmit(event) {
    event.preventDefault()

    if (submissionLock.current) return

    const form = new FormData(event.currentTarget)
    const username = String(form.get('username') ?? '').trim()

    // Preserve the original password when sending credentials.
    const password = String(form.get('password') ?? '')

    if (!username || !password.trim()) {
      setError('Username and password are required.')
      return
    }

    submissionLock.current = true
    setSubmitting(true)
    setError('')

    try {
      const result = await login(username, password)

      if (!result.ok) {
        setError(result.error)
      }
    } catch (error) {
      setError(error?.message || 'Sign in failed.')
    } finally {
      submissionLock.current = false
      setSubmitting(false)
    }
  }

  if (admin) {
    return <Navigate to="/" replace />
  }

  if (checking) {
    return (
      <p className="muted" role="status">
        Verifying session…
      </p>
    )
  }

  return (
    <section className="card narrow stack" aria-labelledby="login-title">
      <div>
        <h1 id="login-title">Placement Officer Sign In</h1>

        <p className="muted">
          Sign in with your admin username and password.
        </p>
      </div>

      <form
        className="form"
        onSubmit={handleSubmit}
        aria-busy={submitting}
      >
        <Field label="Username">
          <input
            name="username"
            autoComplete="username"
            maxLength={150}
            disabled={submitting}
            required
            autoFocus
          />
        </Field>

        <Field label="Password">
          <input
            name="password"
            type="password"
            autoComplete="current-password"
            maxLength={72}
            disabled={submitting}
            required
          />
        </Field>

        {(error || sessionError) && (
          <p className="error" role="alert">
            {error || sessionError}
          </p>
        )}

        <button
          type="submit"
          className="btn btn-primary"
          disabled={submitting}
        >
          {submitting ? 'Signing In…' : 'Sign In'}
        </button>
      </form>

      <Link to="/">Back to Home</Link>
    </section>
  )
}