export default function StudentTable({ students, onRemove }) {
  return (
    <div className="student-table-scroll">
      <table className="student-table" aria-label={onRemove ? 'Applicants' : 'Confirmed students'}>
        <thead>
          <tr>
            <th scope="col">Roll No.</th>
            <th scope="col">Name</th>
            <th scope="col">Department</th>
            {onRemove && <th scope="col">CGPA</th>}
            {onRemove && <th scope="col">Action</th>}
          </tr>
        </thead>
        <tbody>
          {students.map((student) => (
            <tr key={student.id}>
              <td>{student.rollNumber || 'Not provided'}</td>
              <td>{student.fullName}</td>
              <td>{student.department || 'Not provided'}</td>
              {onRemove && <td>{student.cgpa ?? 'Not provided'}</td>}
              {onRemove && (
                <td>
                  <button
                    type="button"
                    className="btn btn-danger"
                    aria-label={`Remove ${student.fullName}`}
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
