import { mergeStudentOverride } from '../../services/studentDirectory.js'

export default function StudentTable({
  students,
  applicantView = false,
  onRemove,
}) {
  const canRemove = applicantView && typeof onRemove === 'function'
  const rows = students.map((student) =>
    student.key ? student : mergeStudentOverride(student),
  )

  return (
    <div className="student-table-scroll">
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
            {canRemove && <th scope="col">Action</th>}
          </tr>
        </thead>

        <tbody>
          {rows.map((student) => (
            <tr key={applicantView ? student.id : student.key || student.studentId}>
              <td>{student.studentId}</td>
              <td className="student-table-muted">
                {student.registerNumber || '—'}
              </td>
              <td className="student-table-name">{student.studentName}</td>
              <td>{student.department}</td>

              {applicantView && (
                <td>{student.cgpa ?? 'Not provided'}</td>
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
