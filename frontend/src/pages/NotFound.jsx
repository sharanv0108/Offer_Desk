import { Link } from 'react-router-dom'

export default function NotFound() {
  return (
    <div className="page-stack">
      <section
        className="panel stack narrow"
        aria-labelledby="not-found-title"
      >
        <div className="page-intro">
          <p className="section-kicker">404</p>
          <h1 id="not-found-title">Page not found</h1>
          <p className="muted">
            The page you requested could not be found.
          </p>
        </div>

        <div className="actions">
          <Link to="/" className="btn btn-primary">
            Return to Home
          </Link>
        </div>
      </section>
    </div>
  )
}
