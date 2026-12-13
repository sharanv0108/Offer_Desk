import { formatDate } from '../../utils/date.js'
import {
  driveStatus,
  driveStatusClass,
  driveStatusLabel,
} from '../../utils/driveStatus.js'

export default function DriveCard({
  drive,
  action,
  onView,
  secondaryAction,
  onSecondary,
}) {
  const status = driveStatus(drive)
  const showEdit =
    secondaryAction && typeof onSecondary === 'function'

  const badge = (
    <span className={driveStatusClass(drive)}>
      {driveStatusLabel(drive)}
    </span>
  )

  const meta =
    status === 'confirmed'
      ? 'Final list published'
      : status === 'closed'
        ? `Closed on ${formatDate(drive.applicationDeadline)}`
        : `Apply by ${formatDate(drive.applicationDeadline)}`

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
