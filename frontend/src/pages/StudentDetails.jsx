import { useRef, useState } from 'react'

import Field from '../components/common/Field.jsx'
import { useAuth } from '../context/AuthContext.js'
import {
  getStudentProfile,
  saveStudentProfile,
} from '../services/studentSession.js'
import { readForm } from '../utils/form.js'

export default function StudentDetails() {
  const { user } = useAuth()

  const [profile, setProfile] = useState(() =>
    getStudentProfile(user.username),
  )
  const [error, setError] = useState('')
  const [success, setSuccess] = useState('')
  const [submitting, setSubmitting] = useState(false)

  const submissionLock = useRef(false)

  async function handleSubmit(event) {
    event.preventDefault()

    if (submissionLock.current) return

    submissionLock.current = true
    setError('')
    setSuccess('')
    setSubmitting(true)

    try {
      const details = readForm(event.currentTarget)

      if (Object.values(details).some((value) => !value)) {
        throw new Error('All profile fields are required.')
      }

      const cgpa = Number(details.cgpa)

      if (!Number.isFinite(cgpa) || cgpa < 0 || cgpa > 10) {
        throw new Error('CGPA must be between 0 and 10.')
      }

      const saved = saveStudentProfile(user.username, {
        ...details,
        cgpa: String(cgpa),
      })

      setProfile(saved)
      setSuccess('Your details were saved. They will fill in when you apply.')
    } catch (error) {
      setError(error?.message || 'Unable to save details.')
    } finally {
      submissionLock.current = false
      setSubmitting(false)
    }
  }

  return (
    <section className="stack" aria-labelledby="student-details-title">
      <div className="page-intro">
        <h1 id="student-details-title">Student Details</h1>
      </div>

      <form
        className="form card"
        onSubmit={handleSubmit}
        aria-busy={submitting}
      >
        <div className="form-row">
          <Field label="Full Name">
            <input
              name="studentName"
              defaultValue={profile.studentName}
              maxLength={150}
              disabled={submitting}
              required
            />
          </Field>

          <Field label="Roll Number">
            <input
              name="studentId"
              defaultValue={profile.studentId}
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
              defaultValue={profile.registerNumber}
              maxLength={50}
              disabled={submitting}
              required
            />
          </Field>

          <Field label="Email">
            <input
              name="studentEmail"
              type="email"
              defaultValue={profile.studentEmail}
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
              defaultValue={profile.department}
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
              defaultValue={profile.cgpa}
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
              defaultValue={profile.phone}
              maxLength={20}
              disabled={submitting}
              required
            />
          </Field>

          <Field label="Resume URL">
            <input
              name="resumeUrl"
              type="url"
              defaultValue={profile.resumeUrl}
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

        {success && (
          <p className="success" role="status">
            {success}
          </p>
        )}

        <div className="actions">
          <button
            type="submit"
            className="btn btn-primary"
            disabled={submitting}
          >
            {submitting ? 'Saving…' : 'Save Details'}
          </button>
        </div>
      </form>
    </section>
  )
}
