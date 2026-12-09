import { useState } from 'react'
import { useDrives } from '../../context/DrivesContext.js'
import { formatDate, hasDeadlinePassed } from '../../utils/date.js'
import ModalShell from '../common/ModalShell.jsx'
import ApplicantCard from './ApplicantCard.jsx'

export default function RegisteredStudentsModal({ drive, onClose }) {
  const { removeStudent, confirmDrive } = useDrives()
  const [pending, setPending] = useState(null)
  const [error, setError] = useState('')
  const [notice, setNotice] = useState('')
  const count = drive.students.length
  const closed = hasDeadlinePassed(drive.applyBy)
  const removing = pending?.type === 'remove'

  const title = removing ? 'Remove Applicant' : pending ? 'Confirm Final List' : 'Applicants'

  function selectAction(action) {
    setError('')
    setNotice('')
    setPending(action)
  }

  // Require a separate confirmation before changing an applicant list or publishing it.
  // Require a separate confirmation before changing the list or publishing it.
  // Apply removal or final confirmation only after the user confirms the action.
  function confirmAction() {
    const result = removing
      ? removeStudent(drive.id, pending.student.id)
      : confirmDrive(drive.id)

    if (!result.ok) {
      setError(result.error)
      return
    }

    selectAction(null)
    setNotice(removing
      ? `${pending.student.fullName} was removed from the applicant list.`
      : 'The final list has been published. It is now visible in the Confirmed List.')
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
              : 'Publish the names and roll numbers of all remaining applicants? The final list cannot be edited.'}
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
          {!drive.confirmed && (
            <>
              <p className="muted">
                {count} {count === 1 ? 'applicant' : 'applicants'} ·{' '}
                Applications {closed ? 'closed on' : 'close on'} {formatDate(drive.applyBy)}
              </p>
              {count ? (
                <ul className="list">
                  {drive.students.map((student) => (
                    <ApplicantCard
                      key={student.id}
                      student={student}
                      onRemove={() => selectAction({ type: 'remove', student })}
                    />
                  ))}
                </ul>
              ) : (
                <p className="empty">No applications have been received for this drive.</p>
              )}
              <div className="stack">
                {!closed && <p className="muted">The final list can be confirmed after the deadline.</p>}
                {closed && !count && (
                  <p className="muted">At least one applicant is required to confirm the final list.</p>
                )}
                <div className="actions">
                  <button
                    type="button"
                    className="btn btn-primary"
                    disabled={!closed || !count}
                    onClick={() => selectAction({ type: 'confirm' })}
                  >
                    Confirm Final List
                  </button>
                </div>
              </div>
            </>
          )}
        </>
      )}
    </ModalShell>
  )
}
