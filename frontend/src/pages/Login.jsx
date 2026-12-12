import { useRef, useState } from 'react'
import { Link, Navigate, useLocation } from 'react-router-dom'

import Field from '../components/common/Field.jsx'
import BrandLogo from '../components/layout/BrandLogo.jsx'
import { useAuth } from '../context/AuthContext.js'

const TABS = [
  { id: 'student', label: 'Student' },
  { id: 'officer', label: 'Placement Officer' },
]

export default function Login() {
  const {
    user,
    checking,
    sessionError,
    loginAsStudent,
    loginAsOfficer,
  } = useAuth()

  const location = useLocation()
  const redirectTo = location.state?.from || '/drives'

  const [tab, setTab] = useState('student')
  const [error, setError] = useState('')
  const [submitting, setSubmitting] = useState(false)

  const submissionLock = useRef(false)

  async function handleSubmit(event) {
    event.preventDefault()

    if (submissionLock.current) return

    const form = new FormData(event.currentTarget)
    const username = String(form.get('username') ?? '').trim()
    const password = String(form.get('password') ?? '')

    if (!username || !password.trim()) {
      setError('Username and password are required.')
      return
    }

    submissionLock.current = true
    setSubmitting(true)
    setError('')

    try {
      const result =
        tab === 'student'
          ? await loginAsStudent(username, password)
          : await loginAsOfficer(username, password)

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

  if (user) {
    return <Navigate to={redirectTo} replace />
  }

  if (checking) {
    return (
      <p className="muted" role="status">
        Verifying session…
      </p>
    )
  }

  return (
    <div className="login-page">
      <section
        className="card narrow stack login-card"
        aria-labelledby="login-title"
      >
        <div className="login-brand">
          <BrandLogo className="brand-logo brand-logo-login" />
          <div>
            <p className="login-kicker">Campus placements</p>
            <p className="login-product">Offer Desk</p>
          </div>
        </div>

        <h1 id="login-title" className="login-title">
          Sign in
        </h1>

        <div className="login-tabs" role="tablist" aria-label="Sign in as">
          {TABS.map((item) => (
            <button
              key={item.id}
              type="button"
              role="tab"
              id={`login-tab-${item.id}`}
              aria-selected={tab === item.id}
              className={
                tab === item.id
                  ? 'login-tab login-tab-active'
                  : 'login-tab'
              }
              disabled={submitting}
              onClick={() => {
                setTab(item.id)
                setError('')
              }}
            >
              {item.label}
            </button>
          ))}
        </div>

        <form
          className="form login-form"
          onSubmit={handleSubmit}
          aria-busy={submitting}
          aria-labelledby="login-title"
        >
          <Field label="Username">
            <input
              key={`username-${tab}`}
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
              key={`password-${tab}`}
              name="password"
              type="password"
              autoComplete="current-password"
              maxLength={72}
              disabled={submitting}
              required
            />
          </Field>

          {(error || sessionError) && (
            <p className="error login-error" role="alert">
              {error || sessionError}
            </p>
          )}

          <button
            type="submit"
            className="btn btn-primary login-submit"
            disabled={submitting}
          >
            {submitting ? 'Signing In…' : 'Sign In'}
          </button>
        </form>

        <div className="login-footer">
          <Link to="/" className="login-back">
            Back to Home
          </Link>
        </div>
      </section>
    </div>
  )
}
