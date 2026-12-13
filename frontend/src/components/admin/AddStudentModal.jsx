import { useRef, useState } from 'react'

import * as adminStudentsApi from '../../services/adminStudentsApi.js'
import { readForm } from '../../utils/form.js'
import DialogCloseButton from '../common/DialogCloseButton.jsx'
import Field from '../common/Field.jsx'
import ModalShell from '../common/ModalShell.jsx'

export default function AddStudentModal({ onClose, onAdded }) {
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

      if (!details.studentId || !details.registerNumber) {
        throw new Error('Roll number and register number are required.')
      }

      const created = await adminStudentsApi.createStudentAccount({
        studentId: details.studentId,
        registerNumber: details.registerNumber,
      })

      onAdded(created)
      onClose()
    } catch (submitError) {
      submitted.current = false
      setError(submitError?.message || 'Unable to add student.')
    } finally {
      setSubmitting(false)
    }
  }

  return (
    <ModalShell
      title="Add Student"
      subtitle="Create login account — student signs in with roll number (username) and register number (password)"
      busy={submitting}
      onClose={onClose}
    >
      <form
        className="form drive-form"
        onSubmit={handleSubmit}
        aria-busy={submitting}
      >
        <Field label="Roll Number">
          <input
            name="studentId"
            defaultValue=""
            maxLength={50}
            disabled={submitting}
            required
            data-dialog-focus
          />
        </Field>

        <Field label="Register Number">
          <input
            name="registerNumber"
            defaultValue=""
            maxLength={50}
            disabled={submitting}
            required
          />
        </Field>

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
            {submitting ? 'Adding…' : 'Add Student'}
          </button>
        </div>
      </form>
    </ModalShell>
  )
}
