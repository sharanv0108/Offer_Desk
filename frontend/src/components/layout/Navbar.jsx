import { useState } from 'react'
import { Link, useMatch, useNavigate } from 'react-router-dom'

import { useAuth } from '../../context/AuthContext.js'

export default function Navbar() {
  const { admin, checking, logout } = useAuth()

  const navigate = useNavigate()
  const loginPage = useMatch('/login')

  const [error, setError] = useState('')
  const [signingOut, setSigningOut] = useState(false)

  async function handleLogout() {
    if (signingOut) return

    setError('')
    setSigningOut(true)

    try {
      // Local authentication is cleared before the server request finishes.
      const operation = logout()
      navigate('/')

      const result = await operation

      if (!result.ok) {
        setError(result.error || 'Unable to complete server sign-out.')
      }
    } catch (error) {
      setError(error?.message || 'Sign out failed.')
    } finally {
      setSigningOut(false)
    }
  }

  return (
    <header className="navbar">
      <div className="container stack">
        <nav className="spread" aria-label="Main navigation">
          <Link to="/" className="brand">
            Offer Desk
          </Link>

          {!loginPage && (
            <>
              {checking ? (
                <span className="muted" role="status">
                  Verifying session…
                </span>
              ) : signingOut ? (
                <span className="muted" role="status">
                  Signing Out…
                </span>
              ) : admin ? (
                <button
                  type="button"
                  className="btn btn-secondary"
                  onClick={handleLogout}
                >
                  Sign Out
                </button>
              ) : (
                <Link to="/login" className="btn btn-primary">
                  Sign In
                </Link>
              )}
            </>
          )}
        </nav>

        {error && !admin && !loginPage && (
          <p className="error" role="alert">
            {error}
          </p>
        )}
      </div>
    </header>
  )
}