import { formatDateTime } from '../../utils/date.js'

export default function ApplicantCard({ student, onRemove }) {
  return (
    <li className="card stack">
      <div className="spread">
        <h3>{student.fullName}</h3>
        <button
          type="button"
          className="btn btn-danger"
          aria-label={`Remove ${student.fullName}`}
          onClick={onRemove}
        >
          Remove
        </button>
      </div>
      <dl className="facts">
        <div><dt>Roll Number</dt><dd>{student.rollNumber || 'Not provided'}</dd></div>
        <div>
          <dt>Email</dt>
          <dd><a href={`mailto:${student.email}`}>{student.email}</a></dd>
        </div>
        <div>
          <dt>Phone</dt>
          <dd><a href={`tel:${student.phone}`}>{student.phone}</a></dd>
        </div>
        <div><dt>CGPA</dt><dd>{student.cgpa}</dd></div>
        <div>
          <dt>Resume</dt>
          <dd><a href={student.resumeUrl} target="_blank" rel="noreferrer">Open resume</a></dd>
        </div>
        <div><dt>Applied</dt><dd>{formatDateTime(student.appliedAt)}</dd></div>
      </dl>
    </li>
  )
}
