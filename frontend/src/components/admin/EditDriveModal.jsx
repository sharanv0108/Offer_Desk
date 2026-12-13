import { useRef, useState } from 'react'

import { useDrives } from '../../context/DrivesContext.js'
import { parseDriveLists } from '../../utils/driveLists.js'
import { readForm } from '../../utils/form.js'
import DialogCloseButton from '../common/DialogCloseButton.jsx'
import ModalShell from '../common/ModalShell.jsx'
import DriveFormFields from './DriveFormFields.jsx'

export default function EditDriveModal({ drive, onClose }) {
  const { updateDrive } = useDrives()

  const [error, setError] = useState('')
  const [saved, setSaved] = useState(false)
  const [submitting, setSubmitting] = useState(false)

  const submitted = useRef(false)

  async function handleSubmit(event) {
    event.preventDefault()

    if (submitted.current) return

    submitted.current = true
    setError('')

    try {
      if (drive.finalized) {
        throw new Error('Finalized drives cannot be edited.')
      }

      const details = readForm(event.currentTarget, {
        multi: ['eligibleDepartments'],
      })

      const { eligibleDepartments, eligibilityCriteria } =
        parseDriveLists(details)

      const scalarValues = Object.entries(details)
        .filter(([key]) => key !== 'eligibleDepartments')
        .map(([, value]) => value)

      if (scalarValues.some((value) => !value)) {
        throw new Error('All drive fields are required.')
      }

      details.minimumCgpa = Number(details.minimumCgpa)

      if (
        !Number.isFinite(details.minimumCgpa) ||
        details.minimumCgpa < 0 ||
        details.minimumCgpa > 10
      ) {
        throw new Error('Minimum CGPA must be between 0 and 10.')
      }

      Object.assign(details, { eligibleDepartments, eligibilityCriteria })

      setSubmitting(true)

      const result = await updateDrive(drive.id, details)

      if (!result.ok) {
        throw new Error(result.error || 'Unable to update drive.')
      }

      setSaved(true)
    } catch (error) {
      submitted.current = false
      setError(error?.message || 'Unable to update drive.')
    } finally {
      setSubmitting(false)
    }
  }

  return (
    <ModalShell
      title={saved ? 'Drive Updated' : 'Edit Drive'}
      subtitle={drive.companyName}
      wide
      focusKey={saved}
      busy={submitting}
      onClose={onClose}
    >
      {saved ? (
        <p className="success" role="status">
          Changes saved.
        </p>
      ) : (
        <form
          className="form drive-form"
          onSubmit={handleSubmit}
          aria-busy={submitting}
        >
          <p className="drive-form-role muted">{drive.role}</p>

          <DriveFormFields
            defaults={drive}
            submitting={submitting}
            allowPastDeadline
          />

          {error && (
            <p className="error" role="alert">
              {error}
            </p>
          )}

          <div className="drive-form-actions">
            <DialogCloseButton disabled={submitting}>
              Cancel
            </DialogCloseButton>

            <button
              type="submit"
              className="btn btn-primary"
              disabled={submitting}
            >
              {submitting ? 'Saving…' : 'Save Changes'}
            </button>
          </div>
        </form>
      )}
    </ModalShell>
  )
}
