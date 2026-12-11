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
            <th scope="col">Roll No.</th>
            <th scope="col">Name</th>
            <th scope="col">Department</th>

            {applicantView && <th scope="col">CGPA</th>}
            {canRemove && <th scope="col">Action</th>}
          </tr>
        </thead>

        <tbody>
          {students.map((student) => (
            <tr key={applicantView ? student.id : student.studentId}>
              <td>{student.studentId}</td>
              <td>{student.studentName}</td>
              <td>{student.department}</td>

              {applicantView && (
                <td>{student.cgpa ?? 'Not provided'}</td>
              )}

              {canRemove && (
                <td>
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