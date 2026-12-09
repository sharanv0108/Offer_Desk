import ModalShell from '../common/ModalShell.jsx'

export default function ConfirmedStudentsModal({ drive, onClose }) {
  const count = drive.students.length

  return (
    <ModalShell
      title="Confirmed List"
      subtitle={`${drive.company} · ${drive.role}`}
      onClose={onClose}
    >
      {count ? (
        <>
          <p className="muted">{count} {count === 1 ? 'student' : 'students'} selected</p>
          <ul className="list">
            {drive.students.map((student) => (
              <li key={student.id} className="card">
                <strong>{student.fullName}</strong>
                <p className="muted">Roll No. {student.rollNumber || 'Not provided'}</p>
              </li>
            ))}
          </ul>
        </>
      ) : (
        <p className="empty">No students are listed for this confirmed drive.</p>
      )}
    </ModalShell>
  )
}
