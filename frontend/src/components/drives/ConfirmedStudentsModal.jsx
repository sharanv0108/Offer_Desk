import { useDrives } from '../../context/DrivesContext.js'
import useApplicants from '../../hooks/useApplicants.js'
import { uniqueStudents } from '../../utils/students.js'
import ModalShell from '../common/ModalShell.jsx'
import StudentTable from './StudentTable.jsx'

export default function ConfirmedStudentsModal({ drive, onClose }) {
  const { getFinalizedApplicants } = useDrives()

  const { students, loading, error } = useApplicants(
    drive.id,
    getFinalizedApplicants,
    'Unable to load the confirmed list.',
  )

  const rows = uniqueStudents(students)
  const count = rows.length

  return (
    <ModalShell
      title={drive.role}
      subtitle={drive.companyName}
      wide
      onClose={onClose}
    >
      <div className="confirmed-list">
        <div className="confirmed-list-banner">
          <span className="badge badge-confirmed">Confirmed</span>
          <p className="confirmed-list-count">
            {loading
              ? 'Loading…'
              : error
                ? 'Unable to load list'
                : `${count} ${count === 1 ? 'student' : 'students'} selected`}
          </p>
        </div>

        {loading && (
          <p className="muted" role="status">
            Loading confirmed list…
          </p>
        )}

        {error && (
          <p className="error" role="alert">
            {error}
          </p>
        )}

        {!loading && !error && (
          count > 0 ? (
            <StudentTable students={rows} />
          ) : (
            <p className="empty">
              No students are listed for this confirmed drive.
            </p>
          )
        )}
      </div>
    </ModalShell>
  )
}
