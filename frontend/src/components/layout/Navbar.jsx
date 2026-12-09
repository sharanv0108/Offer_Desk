import { Link, NavLink } from 'react-router-dom'
import '../../styles/navbar.css'

// Navbar shows the project brand and the main navigation links.
function Navbar() {
  return (
    <header className="navbar">
      <div className="navbar__container">
        <Link to="/" className="navbar__brand">
          Offer Desk
        </Link>

        <nav className="navbar__nav" aria-label="Main navigation">
          <NavLink
            to="/"
            end
            className={({ isActive }) =>
              isActive ? 'navbar__link navbar__link--active' : 'navbar__link'
            }
          >
            Home
          </NavLink>
        </nav>
      </div>
    </header>
  )
}

export default Navbar
