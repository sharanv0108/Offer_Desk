import { useCallback, useEffect, useState } from 'react'
import { finalizedApplicants } from '../../services/drivesApi.js'
import { toFinalizedStudent } from '../../services/adapters.js'
import ModalShell from '../common/ModalShell.jsx'

export default function ConfirmedStudentsModal({ drive, onClose }) {
  const [students, setStudents] = useState([])
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')

  const fetchStudents = useCallback(
    async () => (await finalizedApplicants(drive.id)).map(toFinalizedStudent),
    [drive.id],
  )

  useEffect(() => {
    let active = true

    async function run() {
      try {
        const next = await fetchStudents()
        if (active) {
          setStudents(next)
          setError('')
        }
      } catch (err) {
        if (active) setError(err.message || 'Unable to load the confirmed list.')
      } finally {
        if (active) setLoading(false)
      }
    }

    run()
    return () => {
      active = false
    }
  }, [fetchStudents])

  const count = students.length

  return (
    <ModalShell
      title="Confirmed List"
      subtitle={`${drive.company} · ${drive.role}`}
      onClose={onClose}
    >
      {loading && <p className="muted">Loading confirmed list…</p>}
      {error && <p className="error" role="alert">{error}</p>}
      {!loading && count ? (
        <>
          <p className="muted">{count} {count === 1 ? 'student' : 'students'} selected</p>
          <ul className="list">
            {students.map((student) => (
              <li key={student.id} className="card">
                <strong>{student.fullName}</strong>
                <p className="muted">{student.department || 'Department not provided'}</p>
              </li>
            ))}
          </ul>
        </>
      ) : (
        !loading && <p className="empty">No students are listed for this confirmed drive.</p>
      )}
    </ModalShell>
  )
}
