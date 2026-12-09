import { Link } from 'react-router-dom'

// NotFound is shown when a user visits a URL that does not exist.
function NotFound() {
  return (
    <section className="not-found">
      <p className="not-found__code">404</p>
      <h1 className="not-found__title">Page not found</h1>
      <p className="not-found__description">
        The page you are looking for does not exist.
      </p>
      <Link to="/" className="not-found__link">
        Back to Home
      </Link>
    </section>
  )
}

export default NotFound
