import { useRef, useState } from 'react'

import { useDrives } from '../../context/DrivesContext.js'
import useApplicants from '../../hooks/useApplicants.js'
import { formatDate } from '../../utils/date.js'
import ModalShell from '../common/ModalShell.jsx'
import StudentTable from '../drives/StudentTable.jsx'

export default function RegisteredStudentsModal({ drive, onClose }) {
  const {
    getApplicants,
    removeStudent,
    confirmDrive,
  } = useDrives()

  const {
    students,
    loading,
    error: loadError,
    reload,
  } = useApplicants(
    drive.id,
    getApplicants,
    'Unable to load applicants.',
  )

  const [pending, setPending] = useState(null)
  const [actionError, setActionError] = useState('')
  const [notice, setNotice] = useState('')
  const [submitting, setSubmitting] = useState(false)

  const actionLock = useRef(false)

  const count = students.length
  const removing = pending?.type === 'remove'

  const title = removing
    ? 'Remove Applicant'
    : pending
      ? 'Confirm Final List'
      : 'Applicants'

  const actionLabel = removing
    ? 'Remove Applicant'
    : 'Confirm Final List'

  const submittingLabel = removing
    ? 'Removing…'
    : 'Confirming…'

  // Finalization and removal require an available, unfinalized list.
  const canManage =
    !loading &&
    !loadError &&
    !submitting &&
    !drive.finalized &&
    count > 0

  function selectAction(action) {
    if (actionLock.current || (action && !canManage)) return

    setActionError('')
    setNotice('')
    setPending(action)
  }

  async function confirmAction() {
    if (!pending || !canManage || actionLock.current) return

    actionLock.current = true
    setSubmitting(true)
    setActionError('')

    try {
      const result = removing
        ? await removeStudent(drive.id, pending.student.id)
        : await confirmDrive(drive.id)

      if (!result.ok) {
        throw new Error(result.error || 'Unable to complete the operation.')
      }

      if (removing) {
        setNotice(
          `${pending.student.studentName} was removed from the applicant list.`,
        )

        setPending(null)
        reload()
      } else {
        onClose()
      }
    } catch (error) {
      setActionError(
        error?.message || 'Unable to complete the operation.',
      )
    } finally {
      actionLock.current = false
      setSubmitting(false)
    }
  }

  return (
    <ModalShell
      title={title}
      subtitle={`${drive.companyName} · ${drive.role}`}
      wide
      focusKey={title}
      busy={submitting}
      onClose={onClose}
    >
      {loadError && (
        <p className="error" role="alert">
          {loadError}
        </p>
      )}

      {actionError && (
        <p className="error" role="alert">
          {actionError}
        </p>
      )}

      {pending ? (
        <>
          <p>
            {removing
              ? `Remove ${pending.student.studentName} (Roll No. ${pending.student.studentId}) from this drive?`
              : 'Publish the roll numbers, names and departments of all remaining applicants? The final list cannot be edited.'}
          </p>

          <div className="actions">
            <button
              type="button"
              className="btn btn-secondary"
              onClick={() => selectAction(null)}
              disabled={submitting}
              data-dialog-focus
            >
              Cancel
            </button>

            <button
              type="button"
              className={removing ? 'btn btn-danger' : 'btn btn-primary'}
              onClick={confirmAction}
              disabled={!canManage}
            >
              {submitting ? submittingLabel : actionLabel}
            </button>
          </div>
        </>
      ) : (
        <>
          {notice && (
            <p className="success" role="status">
              {notice}
            </p>
          )}

          {loading && (
            <p className="muted" role="status">
              Loading applicants…
            </p>
          )}

          {!loading && !loadError && (
            <>
              <p className="muted">
                {count} {count === 1 ? 'applicant' : 'applicants'} ·{' '}
                Applications close on{' '}
                {formatDate(drive.applicationDeadline)}
              </p>

              {count > 0 ? (
                <StudentTable
                  students={students}
                  applicantView
                  onRemove={
                    canManage
                      ? (student) =>
                          selectAction({ type: 'remove', student })
                      : undefined
                  }
                />
              ) : (
                <p className="empty">
                  No applications have been received for this drive.
                </p>
              )}
            </>
          )}

          <div className="stack">
            {!loading && !loadError && count === 0 && (
              <p className="muted">
                At least one applicant is required to confirm the final list.
              </p>
            )}

            <div className="actions">
              <button
                type="button"
                className="btn btn-primary"
                disabled={!canManage}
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