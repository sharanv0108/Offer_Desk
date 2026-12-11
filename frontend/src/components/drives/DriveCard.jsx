import { formatDate, hasDeadlinePassed } from '../../utils/date.js'

export default function DriveCard({ drive, action, onView }) {
  const closed = hasDeadlinePassed(drive.applicationDeadline)

  let badge = <span className="badge">Open</span>

  if (drive.finalized) {
    badge = <span className="badge badge-confirmed">Confirmed</span>
  } else if (closed) {
    badge = (
      <span className="badge badge-closed">
        Applications Closed
      </span>
    )
  }

  return (
    <article className="card drive-card">
      {badge}

      <div>
        <h3>{drive.companyName}</h3>
        <p className="muted">{drive.role}</p>
      </div>

      {!drive.finalized && (
        <p className="muted">
          {closed ? 'Closed' : 'Apply by'}{' '}
          {formatDate(drive.applicationDeadline)}
        </p>
      )}

      <button
        type="button"
        className="btn btn-primary"
        aria-label={`${action} for ${drive.role} at ${drive.companyName}`}
        onClick={onView}
      >
        {action}
      </button>
    </article>
  )
}