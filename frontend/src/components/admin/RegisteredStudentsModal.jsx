import { useRef, useState } from 'react'

import { useDrives } from '../../context/DrivesContext.js'
import useApplicants from '../../hooks/useApplicants.js'
import { mergeStudentOverride } from '../../services/studentDirectory.js'
import { formatDate, hasDeadlinePassed } from '../../utils/date.js'
import ModalShell from '../common/ModalShell.jsx'
import StudentTable from '../drives/StudentTable.jsx'

function sortByRoll(students) {
  return [...students].sort((left, right) =>
    String(left.studentId).localeCompare(String(right.studentId), undefined, {
      numeric: true,
      sensitivity: 'base',
    }),
  )
}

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

  const rows = sortByRoll(
    students.map((student) => mergeStudentOverride(student)),
  )
  const count = rows.length
  const closed = hasDeadlinePassed(drive.applicationDeadline)
  const removing = pending?.type === 'remove'
  const confirming = pending?.type === 'confirm'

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

  const title = removing
    ? 'Remove Applicant'
    : confirming
      ? 'Confirm Final List'
      : drive.role

  const subtitle = removing || confirming
    ? `${drive.companyName} · ${drive.role}`
    : drive.companyName

  return (
    <ModalShell
      title={title}
      subtitle={subtitle}
      wide
      focusKey={title}
      busy={submitting}
      onClose={onClose}
    >
      {pending ? (
        <div className="applicants-panel">
          <p className="applicants-confirm-copy">
            {removing
              ? `Remove ${pending.student.studentName} (Roll Number ${pending.student.studentId}${pending.student.registerNumber ? `, Register Number ${pending.student.registerNumber}` : ''}) from this drive?`
              : 'Publish the remaining applicants as the final confirmed list? This cannot be undone.'}
          </p>

          {(actionError || loadError) && (
            <p className="error" role="alert">
              {actionError || loadError}
            </p>
          )}

          <div className="applicants-footer">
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
              {submitting
                ? removing
                  ? 'Removing…'
                  : 'Confirming…'
                : removing
                  ? 'Remove'
                  : 'Confirm Final List'}
            </button>
          </div>
        </div>
      ) : (
        <div className="applicants-panel">
          <div className="applicants-banner">
            <span className={closed ? 'badge badge-closed' : 'badge'}>
              {closed ? 'Closed' : 'Open'}
            </span>

            <p className="applicants-banner-meta">
              {loading
                ? 'Loading…'
                : `${count} ${count === 1 ? 'applicant' : 'applicants'}`}
              {!loading && (
                <>
                  <span className="applicants-banner-sep" aria-hidden="true">
                    ·
                  </span>
                  {closed
                    ? `Closed on ${formatDate(drive.applicationDeadline)}`
                    : `Closes ${formatDate(drive.applicationDeadline)}`}
                </>
              )}
            </p>
          </div>

          {notice && (
            <p className="success" role="status">
              {notice}
            </p>
          )}

          {(loadError || actionError) && (
            <p className="error" role="alert">
              {loadError || actionError}
            </p>
          )}

          {loading && (
            <p className="muted" role="status">
              Loading applicants…
            </p>
          )}

          {!loading && !loadError && (
            count > 0 ? (
              <StudentTable
                students={rows}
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
            )
          )}

          <div className="applicants-footer">
            {!loading && !loadError && count === 0 && (
              <p className="muted applicants-footer-note">
                At least one applicant is required to confirm the final list.
              </p>
            )}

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
      )}
    </ModalShell>
  )
}
