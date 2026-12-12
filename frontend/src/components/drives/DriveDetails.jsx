import { formatDate, hasDeadlinePassed } from '../../utils/date.js'

function statusLabel(drive, closed) {
  if (drive.finalized) return 'Confirmed'
  if (closed) return 'Closed'
  return 'Open'
}

function statusClass(drive, closed) {
  if (drive.finalized) return 'badge badge-confirmed'
  if (closed) return 'badge badge-closed'
  return 'badge'
}

export default function DriveDetails({ drive, onApply }) {
  const deadline = formatDate(drive.applicationDeadline)
  const closed = hasDeadlinePassed(drive.applicationDeadline)
  const canApply = typeof onApply === 'function'
  const cgpa = Number(drive.minimumCgpa).toFixed(2)

  return (
    <div className="drive-details">
      <div className="drive-details-banner">
        <span className={statusClass(drive, closed)}>
          {statusLabel(drive, closed)}
        </span>
        <p className="drive-details-deadline muted">
          {drive.finalized
            ? 'Final list published'
            : closed
              ? `Closed on ${deadline}`
              : `Apply by ${deadline}`}
        </p>
      </div>

      <dl className="drive-facts">
        <div>
          <dt>Location</dt>
          <dd>{drive.location || 'Not provided'}</dd>
        </div>
        <div>
          <dt>Salary package</dt>
          <dd>{drive.salaryPackage}</dd>
        </div>
        <div>
          <dt>Minimum CGPA</dt>
          <dd>{cgpa}</dd>
        </div>
        <div>
          <dt>Eligible departments</dt>
          <dd>
            {drive.eligibleDepartments.length > 0
              ? drive.eligibleDepartments.join(', ')
              : 'Not provided'}
          </dd>
        </div>
      </dl>

      <section className="drive-block" aria-labelledby="drive-description">
        <h3 id="drive-description">Job description</h3>
        <p>{drive.description}</p>
      </section>

      <section className="drive-block" aria-labelledby="drive-criteria">
        <h3 id="drive-criteria">Eligibility criteria</h3>

        {drive.eligibilityCriteria.length > 0 ? (
          <ol>
            {drive.eligibilityCriteria.map((criterion) => (
              <li key={criterion}>{criterion}</li>
            ))}
          </ol>
        ) : (
          <p className="muted">No additional criteria listed.</p>
        )}
      </section>

      {canApply && !closed && !drive.finalized ? (
        <div className="drive-details-actions">
          <button
            type="button"
            className="btn btn-primary"
            onClick={onApply}
            data-dialog-focus
          >
            Apply Now
          </button>
        </div>
      ) : (closed || drive.finalized) ? (
        <p className="drive-details-note">
          {drive.finalized
            ? 'Applications are closed for this drive.'
            : `Applications closed on ${deadline}.`}
        </p>
      ) : null}
    </div>
  )
}
