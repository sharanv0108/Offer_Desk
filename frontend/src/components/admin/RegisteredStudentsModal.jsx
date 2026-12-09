import { useCallback, useEffect, useState } from 'react'
import { useDrives } from '../../context/DrivesContext.js'
import { formatDate } from '../../utils/date.js'
import { listApplicants } from '../../services/drivesApi.js'
import { toViewStudent } from '../../services/adapters.js'
import ModalShell from '../common/ModalShell.jsx'
import ApplicantCard from './ApplicantCard.jsx'

export default function RegisteredStudentsModal({ drive, onClose }) {
  const { removeStudent, confirmDrive } = useDrives()
  const [students, setStudents] = useState([])
  const [loading, setLoading] = useState(true)
  const [pending, setPending] = useState(null)
  const [error, setError] = useState('')
  const [notice, setNotice] = useState('')
  const count = students.length
  const removing = pending?.type === 'remove'

  const title = removing ? 'Remove Applicant' : pending ? 'Confirm Final List' : 'Applicants'

  const fetchStudents = useCallback(
    async () => (await listApplicants(drive.id)).map(toViewStudent),
    [drive.id],
  )

  useEffect(() => {
    let active = true

    async function run() {
      try {
        const next = await fetchStudents()
        if (active) setStudents(next)
      } catch (err) {
        if (active) setError(err.message || 'Unable to load applicants.')
      } finally {
        if (active) setLoading(false)
      }
    }

    run()
    return () => {
      active = false
    }
  }, [fetchStudents])

  async function reloadStudents() {
    setLoading(true)
    try {
      setStudents(await fetchStudents())
    } catch (err) {
      setError(err.message || 'Unable to load applicants.')
    } finally {
      setLoading(false)
    }
  }

  function selectAction(action) {
    setError('')
    setNotice('')
    setPending(action)
  }

  // Require a separate confirmation before changing the list or publishing it.
  async function confirmAction() {
    const result = removing
      ? await removeStudent(drive.id, pending.student.id)
      : await confirmDrive(drive.id)

    if (!result.ok) {
      setError(result.error)
      return
    }

    if (removing) {
      const name = pending.student.fullName
      setPending(null)
      await reloadStudents()
      setNotice(`${name} was removed from the applicant list.`)
    } else {
      onClose()
    }
  }

  return (
    <ModalShell
      title={title}
      subtitle={`${drive.company} · ${drive.role}`}
      wide
      focusKey={title}
      onClose={onClose}
    >
      {pending ? (
        <>
          <p>
            {removing
              ? `Remove ${pending.student.fullName} (Roll No. ${pending.student.rollNumber || 'not provided'}) from this drive?`
              : 'Publish the names and departments of all remaining applicants? The final list cannot be edited.'}
          </p>
          {error && <p className="error" role="alert">{error}</p>}
          <div className="actions">
            <button
              type="button"
              className="btn btn-secondary"
              onClick={() => selectAction(null)}
              data-dialog-focus
            >
              Cancel
            </button>
            <button
              type="button"
              className={removing ? 'btn btn-danger' : 'btn btn-primary'}
              onClick={confirmAction}
            >
              {removing ? 'Remove Applicant' : 'Confirm Final List'}
            </button>
          </div>
        </>
      ) : (
        <>
          {notice && <p className="success" role="status">{notice}</p>}
          {error && <p className="error" role="alert">{error}</p>}
          {loading ? (
            <p className="muted">Loading applicants…</p>
          ) : (
            <p className="muted">
              {count} {count === 1 ? 'applicant' : 'applicants'} ·{' '}
              Applications close on {formatDate(drive.applyBy)}
            </p>
          )}
          {!loading && count ? (
            <ul className="list">
              {students.map((student) => (
                <ApplicantCard
                  key={student.id}
                  student={student}
                  onRemove={() => selectAction({ type: 'remove', student })}
                />
              ))}
            </ul>
          ) : (
            !loading && <p className="empty">No applications have been received for this drive.</p>
          )}
          <div className="stack">
            {!count && (
              <p className="muted">At least one applicant is required to confirm the final list.</p>
            )}
            <div className="actions">
              <button
                type="button"
                className="btn btn-primary"
                disabled={!count}
                onClick={() => selectAction({ type: 'confirm' })}
              >
                Confirm Final List
              </button>
            </div>
          </div>
        </>
      )}
    </ModalShell>
  )
}
