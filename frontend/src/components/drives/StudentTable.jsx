function formatCgpa(value) {
  if (value == null || value === '') return '—'
  const number = Number(value)
  return Number.isFinite(number) ? number.toFixed(2) : String(value)
}

export default function StudentTable({
  students,
  applicantView = false,
  onRemove,
}) {
  const canRemove = applicantView && typeof onRemove === 'function'

  return (
    <div
      className={`student-table-scroll${applicantView ? ' student-table-applicants' : ''}`}
    >
      <table
        className="student-table"
        aria-label={applicantView ? 'Applicants' : 'Confirmed students'}
      >
        <thead>
          <tr>
            <th scope="col">Roll Number</th>
            <th scope="col">Register Number</th>
            <th scope="col">Name</th>
            <th scope="col">Department</th>

            {applicantView && <th scope="col">CGPA</th>}
            {applicantView && <th scope="col">Phone</th>}
            {applicantView && <th scope="col">Resume</th>}
            {canRemove && (
              <th scope="col">
                <span className="visually-hidden">Action</span>
              </th>
            )}
          </tr>
        </thead>

        <tbody>
          {students.map((student) => (
            <tr
              key={
                applicantView
                  ? student.id
                  : student.key || student.studentId
              }
            >
              <td className="student-table-id">{student.studentId}</td>
              <td className="student-table-muted">
                {student.registerNumber || '—'}
              </td>
              <td className="student-table-name">{student.studentName}</td>
              <td className="student-table-dept">{student.department}</td>

              {applicantView && (
                <td className="student-table-cgpa">
                  {formatCgpa(student.cgpa)}
                </td>
              )}

              {applicantView && (
                <td className="student-table-phone">
                  {student.phone || '—'}
                </td>
              )}

              {applicantView && (
                <td className="student-table-resume">
                  {student.resumeUrl ? (
                    <a
                      href={student.resumeUrl}
                      target="_blank"
                      rel="noreferrer"
                    >
                      Open
                    </a>
                  ) : (
                    <span className="student-table-muted">—</span>
                  )}
                </td>
              )}

              {canRemove && (
                <td className="student-table-action">
                  <button
                    type="button"
                    className="student-table-remove"
                    aria-label={`Remove ${student.studentName}`}
                    onClick={() => onRemove(student)}
                  >
                    Remove
                  </button>
                </td>
              )}
            </tr>
          ))}
        </tbody>
      </table>
    </div>
  )
}
