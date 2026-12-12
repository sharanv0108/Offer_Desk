import { useRef, useState } from 'react'

import { saveStudentOverride } from '../../services/studentDirectory.js'
import { readForm } from '../../utils/form.js'
import DialogCloseButton from '../common/DialogCloseButton.jsx'
import Field from '../common/Field.jsx'
import ModalShell from '../common/ModalShell.jsx'

export default function EditStudentModal({ student, onClose, onSaved }) {
  const [error, setError] = useState('')
  const [submitting, setSubmitting] = useState(false)

  const submitted = useRef(false)

  async function handleSubmit(event) {
    event.preventDefault()

    if (submitted.current) return

    submitted.current = true
    setError('')
    setSubmitting(true)

    try {
      const details = readForm(event.currentTarget)

      if (Object.values(details).some((value) => !value)) {
        throw new Error('All student fields are required.')
      }

      const cgpa = Number(details.cgpa)

      if (!Number.isFinite(cgpa) || cgpa < 0 || cgpa > 10) {
        throw new Error('CGPA must be between 0 and 10.')
      }

      const saved = saveStudentOverride(student.key, {
        ...details,
        cgpa: String(cgpa),
      })

      onSaved({
        ...student,
        ...saved,
      })
      onClose()
    } catch (error) {
      submitted.current = false
      setError(error?.message || 'Unable to save student details.')
    } finally {
      setSubmitting(false)
    }
  }

  return (
    <ModalShell
      title="Edit Student"
      subtitle={student.studentName || student.studentId}
      busy={submitting}
      onClose={onClose}
    >
      <form
        className="form"
        onSubmit={handleSubmit}
        aria-busy={submitting}
      >
        <div className="form-row">
          <Field label="Full Name">
            <input
              name="studentName"
              defaultValue={student.studentName}
              maxLength={150}
              disabled={submitting}
              required
              data-dialog-focus
            />
          </Field>

          <Field label="Roll Number">
            <input
              name="studentId"
              defaultValue={student.studentId}
              maxLength={50}
              disabled={submitting}
              required
            />
          </Field>
        </div>

        <div className="form-row">
          <Field label="Register Number">
            <input
              name="registerNumber"
              defaultValue={student.registerNumber}
              maxLength={50}
              disabled={submitting}
              required
            />
          </Field>

          <Field label="Email">
            <input
              name="studentEmail"
              type="email"
              defaultValue={student.studentEmail}
              maxLength={254}
              disabled={submitting}
              required
            />
          </Field>
        </div>

        <div className="form-row">
          <Field label="Department">
            <input
              name="department"
              defaultValue={student.department}
              maxLength={100}
              disabled={submitting}
              required
            />
          </Field>

          <Field label="CGPA">
            <input
              name="cgpa"
              type="number"
              min="0"
              max="10"
              step="0.01"
              defaultValue={student.cgpa}
              disabled={submitting}
              required
            />
          </Field>
        </div>

        <div className="form-row">
          <Field label="Phone">
            <input
              name="phone"
              type="tel"
              defaultValue={student.phone}
              maxLength={20}
              disabled={submitting}
              required
            />
          </Field>

          <Field label="Resume URL">
            <input
              name="resumeUrl"
              type="url"
              defaultValue={student.resumeUrl}
              maxLength={500}
              disabled={submitting}
              required
            />
          </Field>
        </div>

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
            {submitting ? 'Saving…' : 'Save Changes'}
          </button>
        </div>
      </form>
    </ModalShell>
  )
}
