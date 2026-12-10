import { useState } from 'react'
import { Link, useMatch, useNavigate } from 'react-router-dom'
import { useAuth } from '../../context/AuthContext.js'

export default function Navbar() {
  const { admin, logout } = useAuth()
  const navigate = useNavigate()
  const loginPage = useMatch('/login')
  const [error, setError] = useState('')

  async function handleLogout() {
    const result = await logout()
    setError(result.ok ? '' : result.error)
    if (result.ok) navigate('/')
  }

  return (
    <header className="navbar">
      <div className="container stack">
        <nav className="spread" aria-label="Main navigation">
          <Link to="/" className="brand">Offer Desk</Link>
          {!loginPage && (admin ? (
            <button type="button" className="btn btn-secondary" onClick={handleLogout}>
              Sign Out
            </button>
          ) : (
            <Link to="/login" className="btn btn-primary">Sign In</Link>
          ))}
        </nav>
        {error && <p className="error" role="alert">{error}</p>}
      </div>
    </header>
  )
}
