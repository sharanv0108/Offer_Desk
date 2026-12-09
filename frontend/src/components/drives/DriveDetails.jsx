import { formatDate, hasDeadlinePassed } from '../../utils/date.js'

export default function DriveDetails({ drive, onApply }) {
  const deadline = formatDate(drive.applyBy)

  return (
    <>
      <dl className="facts">
        <div><dt>Job Description</dt><dd>{drive.description}</dd></div>
        <div><dt>Location</dt><dd>{drive.location || 'Not provided'}</dd></div>
        <div><dt>Salary Package</dt><dd>{drive.package}</dd></div>
        <div><dt>Eligibility Criteria</dt><dd>{drive.eligibility}</dd></div>
        <div><dt>Apply Before</dt><dd>{deadline}</dd></div>
      </dl>
      {hasDeadlinePassed(drive.applyBy) ? (
        <p className="empty">Applications closed on {deadline}.</p>
      ) : (
        <div className="actions">
          <button type="button" className="btn btn-primary" onClick={onApply} data-dialog-focus>
            Apply Now
          </button>
        </div>
      )}
    </>
  )
}
