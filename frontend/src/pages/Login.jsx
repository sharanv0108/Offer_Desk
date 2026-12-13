import { useEffect, useRef, useState } from 'react'
import { Link, Navigate, useLocation, useNavigate } from 'react-router-dom'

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
  const navigate = useNavigate()
  const redirectTo = location.state?.from || '/drives'
  const cleared = Boolean(location.state?.cleared)

  const [tab, setTab] = useState('student')
  const [username, setUsername] = useState('')
  const [password, setPassword] = useState('')
  const [error, setError] = useState('')
  const [submitting, setSubmitting] = useState(false)
  const [suppressAutofill, setSuppressAutofill] = useState(cleared)

  const [clearedLocationKey, setClearedLocationKey] = useState(
    cleared ? location.key : null,
  )

  const submissionLock = useRef(false)

  // Reset the form when a new logout navigation is received.
  if (cleared && clearedLocationKey !== location.key) {
    setClearedLocationKey(location.key)
    setUsername('')
    setPassword('')
    setError('')
    setSuppressAutofill(true)
  }

  // Remove the temporary logout flag from the navigation state.
  useEffect(() => {
    if (cleared) {
      navigate('/login', { replace: true, state: {} })
    }
  }, [cleared, location.key, navigate])

  async function handleSubmit(event) {
    event.preventDefault()

    if (submissionLock.current) return

    const nextUsername = username.trim()
    const nextPassword = password

    if (!nextUsername || !nextPassword.trim()) {
      setError('Username and password are required.')
      return
    }

    submissionLock.current = true
    setSubmitting(true)
    setError('')

    try {
      const result =
        tab === 'student'
          ? await loginAsStudent(nextUsername, nextPassword)
          : await loginAsOfficer(nextUsername, nextPassword)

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

  const usernameAutoComplete = suppressAutofill ? 'off' : 'username'

  const passwordAutoComplete = suppressAutofill
    ? 'new-password'
    : 'current-password'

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
                setUsername('')
                setPassword('')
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
          autoComplete="off"
        >
          <Field label="Username">
            <input
              key={`username-${tab}`}
              name="username"
              value={username}
              onChange={(event) => setUsername(event.target.value)}
              autoComplete={usernameAutoComplete}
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
              value={password}
              onChange={(event) => setPassword(event.target.value)}
              autoComplete={passwordAutoComplete}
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