import { formatDate, hasDeadlinePassed } from '../../utils/date.js'

export default function DriveDetails({ drive, onApply }) {
  const deadline = formatDate(drive.applicationDeadline)
  const closed = hasDeadlinePassed(drive.applicationDeadline)

  return (
    <>
      <dl className="drive-summary">
        <div>
          <dt>Location</dt>
          <dd>{drive.location || 'Not provided'}</dd>
        </div>

        <div>
          <dt>Salary Package</dt>
          <dd>{drive.salaryPackage}</dd>
        </div>

        <div>
          <dt>Application Deadline</dt>
          <dd>{deadline}</dd>
        </div>
      </dl>

      <section className="drive-section">
        <h3>Job Description</h3>
        <p>{drive.description}</p>
      </section>

      <section className="drive-section">
        <h3>Eligibility Criteria</h3>

        <ul>
          <li>
            Minimum CGPA: {Number(drive.minimumCgpa).toFixed(2)}
          </li>

          {drive.eligibleDepartments.length > 0 && (
            <li>
              Departments: {drive.eligibleDepartments.join(', ')}
            </li>
          )}

          {drive.eligibilityCriteria.map((criterion) => (
            <li key={criterion}>{criterion}</li>
          ))}
        </ul>
      </section>

      {drive.finalized ? (
        <p className="empty">
          The final list has been published. Applications are closed.
        </p>
      ) : closed ? (
        <p className="empty">
          Applications closed on {deadline}.
        </p>
      ) : (
        <div className="actions">
          <button
            type="button"
            className="btn btn-primary"
            onClick={onApply}
            data-dialog-focus
          >
            Apply Now
          </button>
        </div>
      )}
    </>
  )
}