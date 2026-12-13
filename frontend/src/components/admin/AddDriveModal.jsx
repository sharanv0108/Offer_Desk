import { useRef, useState } from 'react'

import { useDrives } from '../../context/DrivesContext.js'
import { parseDriveLists } from '../../utils/driveLists.js'
import { readForm } from '../../utils/form.js'
import DialogCloseButton from '../common/DialogCloseButton.jsx'
import ModalShell from '../common/ModalShell.jsx'
import DriveFormFields from './DriveFormFields.jsx'

export default function AddDriveModal({ onClose }) {
  const { addDrive } = useDrives()

  const [error, setError] = useState('')
  const [companyName, setCompanyName] = useState('')
  const [submitting, setSubmitting] = useState(false)

  const submitted = useRef(false)

  async function handleSubmit(event) {
    event.preventDefault()

    if (submitted.current) return

    submitted.current = true
    setError('')

    try {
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

      const result = await addDrive(details)

      if (!result.ok) {
        throw new Error(result.error || 'Unable to add drive.')
      }

      setCompanyName(details.companyName)
    } catch (error) {
      submitted.current = false
      setError(error?.message || 'Unable to add drive.')
    } finally {
      setSubmitting(false)
    }
  }

  return (
    <ModalShell
      title={companyName ? 'Drive Added' : 'Add Drive'}
      subtitle={companyName ? undefined : 'New campus drive'}
      wide
      focusKey={companyName}
      busy={submitting}
      onClose={onClose}
    >
      {companyName ? (
        <p className="success" role="status">
          {companyName} was added to Current Drives.
        </p>
      ) : (
        <form
          className="form drive-form"
          onSubmit={handleSubmit}
          aria-busy={submitting}
        >
          <DriveFormFields submitting={submitting} />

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
              {submitting ? 'Adding Drive…' : 'Add Drive'}
            </button>
          </div>
        </form>
      )}
    </ModalShell>
  )
}
