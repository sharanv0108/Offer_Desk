import { useRef, useState } from 'react'

import * as adminStudentsApi from '../../services/adminStudentsApi.js'
import { readForm } from '../../utils/form.js'
import DepartmentSelect from '../common/DepartmentSelect.jsx'
import DialogCloseButton from '../common/DialogCloseButton.jsx'
import Field from '../common/Field.jsx'
import ModalShell from '../common/ModalShell.jsx'

export default function EditStudentModal({ student, onClose, onSaved }) {
  const [error, setError] = useState('')
  const [submitting, setSubmitting] = useState(false)

  const submitted = useRef(false)
  const recordId = student.directoryId ?? student.studentUserId ?? student.id

  async function handleSubmit(event) {
    event.preventDefault()

    if (submitted.current) return

    submitted.current = true
    setError('')
    setSubmitting(true)

    try {
      if (recordId == null) {
        throw new Error(
          'Student directory id is missing. Backend student directory API is required.',
        )
      }

      const details = readForm(event.currentTarget)

      if (Object.values(details).some((value) => !value)) {
        throw new Error('All student fields are required.')
      }

      const cgpa = Number(details.cgpa)

      if (!Number.isFinite(cgpa) || cgpa < 0 || cgpa > 10) {
        throw new Error('CGPA must be between 0 and 10.')
      }

      const saved = await adminStudentsApi.updateStudent(recordId, {
        studentName: details.studentName,
        studentId: details.studentId,
        registerNumber: details.registerNumber,
        studentEmail: details.studentEmail,
        department: details.department,
        cgpa,
        phone: details.phone,
        resumeUrl: details.resumeUrl,
      })

      onSaved({
        ...student,
        ...saved,
        key: student.key,
      })
      onClose()
    } catch (submitError) {
      submitted.current = false
      setError(submitError?.message || 'Unable to save student details.')
    } finally {
      setSubmitting(false)
    }
  }

  return (
    <ModalShell
      title="Edit Student"
      subtitle={student.studentName || student.studentId}
      wide
      busy={submitting}
      onClose={onClose}
    >
      <form
        className="form drive-form"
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
            <DepartmentSelect
              defaultValue={student.department}
              disabled={submitting}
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
              placeholder="https://"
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

        <div className="drive-form-actions">
          <DialogCloseButton disabled={submitting}>Cancel</DialogCloseButton>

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
