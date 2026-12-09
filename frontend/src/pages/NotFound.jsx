import { Link } from 'react-router-dom'

export default function NotFound() {
  return (
    <section className="card narrow stack" aria-labelledby="not-found-title">
      <h1 id="not-found-title">Page not found</h1>
      <p className="muted">The page you requested could not be found.</p>
      <div className="actions">
        <Link to="/" className="btn btn-primary">Return to Home</Link>
      </div>
    </section>
  )
}
