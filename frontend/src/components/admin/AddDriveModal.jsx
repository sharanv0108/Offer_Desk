import { useState } from 'react'
import DialogCloseButton from '../common/DialogCloseButton.jsx'
import { useDrives } from '../../context/DrivesContext.js'
import { readForm } from '../../utils/form.js'
import Field from '../common/Field.jsx'
import ModalShell from '../common/ModalShell.jsx'

export default function AddDriveModal({ onClose }) {
  const { addDrive } = useDrives()
  const [error, setError] = useState('')
  const [company, setCompany] = useState('')

  async function handleSubmit(event) {
    event.preventDefault()
    const details = readForm(event.currentTarget)
    const result = await addDrive(details)

    if (result.ok) {
      setCompany(details.company)
    } else {
      setError(result.error)
    }
  }

  return (
    <ModalShell title={company ? 'Drive Added' : 'Add Drive'} focusKey={company} onClose={onClose}>
      {company ? (
        <p className="success" role="status">{company} was added to Current Drives.</p>
      ) : (
        <form className="form" onSubmit={handleSubmit}>
          <Field label="Company Name">
            <input name="company" required data-dialog-focus />
          </Field>
          <Field label="Job Role">
            <input name="role" required />
          </Field>
          <Field label="Job Description">
            <textarea name="description" rows={3} required />
          </Field>
          <div className="form-row">
            <Field label="Location">
              <input name="location" required />
            </Field>
            <Field label="Salary Package (LPA)">
              <input name="package" placeholder="e.g. 6.5 LPA" required />
            </Field>
          </div>
          <div className="form-row">
            <Field label="Apply Before">
              <input name="applyBy" type="date" required />
            </Field>
            <Field label="Minimum CGPA">
              <input name="minimumCgpa" type="number" min="0" max="10" step="0.01" required />
            </Field>
          </div>
          <Field label="Eligible Departments (comma separated)">
            <textarea
              name="eligibleDepartments"
              rows={2}
              placeholder="Computer Science, Information Technology"
              required
            />
          </Field>
          <Field label="Eligibility Criteria (one per line)">
            <textarea
              name="eligibilityCriteria"
              rows={3}
              placeholder={'No active backlogs\nGraduating in 2026'}
              required
            />
          </Field>
          {error && <p className="error" role="alert">{error}</p>}
          <div className="actions">
            <DialogCloseButton>Cancel</DialogCloseButton>
            <button type="submit" className="btn btn-primary">Add Drive</button>
          </div>
        </form>
      )}
    </ModalShell>
  )
}
