export default function StudentTable({
  students,
  applicantView = false,
  onRemove,
}) {
  const canRemove = applicantView && typeof onRemove === 'function'

  return (
    <div className="student-table-scroll">
      <table
        className="student-table"
        aria-label={applicantView ? 'Applicants' : 'Confirmed students'}
      >
        <thead>
          <tr>
            <th scope="col">Roll Number</th>
            <th scope="col">Name</th>
            <th scope="col">Department</th>

            {applicantView && <th scope="col">CGPA</th>}
            {applicantView && <th scope="col">Phone</th>}
            {applicantView && <th scope="col">Resume</th>}
            {canRemove && <th scope="col">Action</th>}
          </tr>
        </thead>

        <tbody>
          {students.map((student) => (
            <tr key={applicantView ? student.id : student.key || student.studentId}>
              <td>{student.studentId}</td>
              <td className="student-table-name">{student.studentName}</td>
              <td>{student.department}</td>

              {applicantView && (
                <td>{student.cgpa ?? 'Not provided'}</td>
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
                    className="btn btn-danger"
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
