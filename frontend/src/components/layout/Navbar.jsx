import { useState } from 'react'
import { Link, NavLink, useMatch, useNavigate } from 'react-router-dom'

import { useAuth } from '../../context/AuthContext.js'
import BrandLogo from './BrandLogo.jsx'

export default function Navbar() {
  const { user, checking, logout } = useAuth()

  const navigate = useNavigate()
  const loginPage = useMatch('/login')

  const [error, setError] = useState('')
  const [signingOut, setSigningOut] = useState(false)

  const brandTo = user ? '/drives' : '/'

  async function handleLogout() {
    if (signingOut) return

    setError('')
    setSigningOut(true)

    try {
      const operation = logout()
      navigate('/login', { replace: true, state: { cleared: true } })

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
          <Link to={brandTo} className="brand">
            <BrandLogo />
            <span className="brand-text">
              <span className="brand-name">Offer Desk</span>
              <span className="brand-tagline">Campus placements</span>
            </span>
          </Link>

          {!loginPage && (
            <div className="nav-actions">
              {checking ? (
                <span className="muted" role="status">
                  Verifying session…
                </span>
              ) : signingOut ? (
                <span className="muted" role="status">
                  Signing Out…
                </span>
              ) : user ? (
                <>
                  <NavLink
                    to="/drives"
                    className={({ isActive }) =>
                      isActive ? 'nav-link nav-link-active' : 'nav-link'
                    }
                  >
                    Drives
                  </NavLink>

                  <NavLink
                    to="/details"
                    className={({ isActive }) =>
                      isActive ? 'nav-link nav-link-active' : 'nav-link'
                    }
                  >
                    Details
                  </NavLink>

                  <button
                    type="button"
                    className="btn btn-secondary"
                    onClick={handleLogout}
                  >
                    Sign Out
                  </button>
                </>
              ) : (
                <Link to="/login" className="btn btn-primary">
                  Sign In
                </Link>
              )}
            </div>
          )}
        </nav>

        {error && !user && !loginPage && (
          <p className="error" role="alert">
            {error}
          </p>
        )}
      </div>
    </header>
  )
}
