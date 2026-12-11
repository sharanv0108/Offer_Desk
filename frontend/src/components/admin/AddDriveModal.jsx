import { useRef, useState } from 'react'

import { useDrives } from '../../context/DrivesContext.js'
import { todayDate } from '../../utils/date.js'
import { readForm } from '../../utils/form.js'
import DialogCloseButton from '../common/DialogCloseButton.jsx'
import Field from '../common/Field.jsx'
import ModalShell from '../common/ModalShell.jsx'

// Convert form text into a list that satisfies backend limits.
function parseList(value, separator, label, maxLength) {
  const items = value
    .split(separator)
    .map((item) => item.trim())
    .filter(Boolean)

  if (items.length === 0 || items.length > 30) {
    throw new Error(`${label} must contain between 1 and 30 entries.`)
  }

  if (items.some((item) => item.length > maxLength)) {
    throw new Error(
      `Each entry in ${label.toLowerCase()} must not exceed ${maxLength} characters.`,
    )
  }

  return items
}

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
      const details = readForm(event.currentTarget)

      if (Object.values(details).some((value) => !value)) {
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

      details.eligibleDepartments = parseList(
        details.eligibleDepartments,
        /[\n,]+/,
        'Eligible departments',
        100,
      )

      details.eligibilityCriteria = parseList(
        details.eligibilityCriteria,
        /\n+/,
        'Eligibility criteria',
        300,
      )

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
          className="form"
          onSubmit={handleSubmit}
          aria-busy={submitting}
        >
          <Field label="Company Name">
            <input
              name="companyName"
              maxLength={150}
              disabled={submitting}
              required
              data-dialog-focus
            />
          </Field>

          <Field label="Job Role">
            <input
              name="role"
              maxLength={120}
              disabled={submitting}
              required
            />
          </Field>

          <Field label="Job Description">
            <textarea
              name="description"
              rows={3}
              maxLength={3000}
              disabled={submitting}
              required
            />
          </Field>

          <div className="form-row">
            <Field label="Location">
              <input
                name="location"
                maxLength={150}
                disabled={submitting}
                required
              />
            </Field>

            <Field label="Salary Package (LPA)">
              <input
                name="salaryPackage"
                placeholder="e.g. 6.5 LPA"
                maxLength={100}
                disabled={submitting}
                required
              />
            </Field>
          </div>

          <div className="form-row">
            <Field label="Application Deadline">
              <input
                name="applicationDeadline"
                type="date"
                min={todayDate()}
                disabled={submitting}
                required
              />
            </Field>

            <Field label="Minimum CGPA">
              <input
                name="minimumCgpa"
                type="number"
                min="0"
                max="10"
                step="0.01"
                disabled={submitting}
                required
              />
            </Field>
          </div>

          <Field label="Eligible Departments (comma separated)">
            <textarea
              name="eligibleDepartments"
              rows={2}
              placeholder="Computer Science, Information Technology"
              disabled={submitting}
              required
            />
          </Field>

          <Field label="Eligibility Criteria (one per line)">
            <textarea
              name="eligibilityCriteria"
              rows={3}
              placeholder={'No active backlogs\nGraduating in 2027'}
              disabled={submitting}
              required
            />
          </Field>

          {error && (
            <p className="error" role="alert">
              {error}
            </p>
          )}

          <div className="actions">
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