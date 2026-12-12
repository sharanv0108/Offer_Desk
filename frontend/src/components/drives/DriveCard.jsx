import { formatDate, hasDeadlinePassed } from '../../utils/date.js'

export default function DriveCard({
  drive,
  action,
  onView,
  secondaryAction,
  onSecondary,
}) {
  const closed = hasDeadlinePassed(drive.applicationDeadline)
  const showEdit =
    secondaryAction && typeof onSecondary === 'function'

  let badge = <span className="badge">Open</span>
  let meta = `Apply by ${formatDate(drive.applicationDeadline)}`

  if (drive.finalized) {
    badge = <span className="badge badge-confirmed">Confirmed</span>
    meta = 'Final list published'
  } else if (closed) {
    badge = <span className="badge badge-closed">Closed</span>
    meta = `Closed on ${formatDate(drive.applicationDeadline)}`
  }

  return (
    <article className="card drive-card">
      <div className="drive-card-top">
        {badge}

        {showEdit && (
          <button
            type="button"
            className="btn btn-secondary drive-card-edit"
            aria-label={`${secondaryAction} for ${drive.role} at ${drive.companyName}`}
            onClick={onSecondary}
          >
            {secondaryAction}
          </button>
        )}
      </div>

      <div className="drive-card-body">
        <h3>{drive.companyName}</h3>
        <p className="drive-card-role">{drive.role}</p>
        <p className="drive-card-meta">{meta}</p>
      </div>

      <div className="drive-card-actions">
        <button
          type="button"
          className="btn btn-primary"
          aria-label={`${action} for ${drive.role} at ${drive.companyName}`}
          onClick={onView}
        >
          {action}
        </button>
      </div>
    </article>
  )
}
