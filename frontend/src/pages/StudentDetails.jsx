import { useEffect, useRef, useState } from 'react'

import DepartmentSelect from '../components/common/DepartmentSelect.jsx'
import Field from '../components/common/Field.jsx'
import { isDepartment } from '../constants/departments.js'
import { ApiError } from '../services/apiClient.js'
import * as studentsApi from '../services/studentsApi.js'
import { readForm } from '../utils/form.js'

const EMPTY_PROFILE = {
  studentName: '',
  studentId: '',
  registerNumber: '',
  studentEmail: '',
  department: '',
  cgpa: '',
  phone: '',
  resumeUrl: '',
}

export default function StudentDetails() {
  const [profile, setProfile] = useState(EMPTY_PROFILE)
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')
  const [success, setSuccess] = useState('')
  const [submitting, setSubmitting] = useState(false)

  const submissionLock = useRef(false)

  useEffect(() => {
    let active = true

    studentsApi
      .getProfile()
      .then((data) => {
        if (!active) return
        setProfile({
          ...EMPTY_PROFILE,
          ...data,
          registerNumber: data?.registerNumber ?? '',
          cgpa: data?.cgpa == null ? '' : String(data.cgpa),
        })
      })
      .catch((loadError) => {
        if (!active) return
        if (!(loadError instanceof ApiError && loadError.status === 404)) {
          setError(loadError?.message || 'Unable to load your profile.')
        }
      })
      .finally(() => {
        if (active) setLoading(false)
      })

    return () => {
      active = false
    }
  }, [])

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

      if (!isDepartment(details.department)) {
        throw new Error(
          'Department must be CSE, IT, ECE, EEE, Civil, or Mech.',
        )
      }

      const cgpa = Number(details.cgpa)

      if (!Number.isFinite(cgpa) || cgpa < 0 || cgpa > 10) {
        throw new Error('CGPA must be between 0 and 10.')
      }

      const saved = await studentsApi.saveProfile({
        studentName: details.studentName,
        studentId: details.studentId,
        registerNumber: details.registerNumber,
        studentEmail: details.studentEmail,
        department: details.department,
        cgpa,
        phone: details.phone,
        resumeUrl: details.resumeUrl,
      })

      setProfile({
        ...EMPTY_PROFILE,
        ...saved,
        registerNumber: saved?.registerNumber ?? details.registerNumber,
        cgpa: saved?.cgpa == null ? '' : String(saved.cgpa),
      })
      setSuccess('Your details were saved. They will be used when you apply.')
    } catch (submitError) {
      setError(submitError?.message || 'Unable to save details.')
    } finally {
      submissionLock.current = false
      setSubmitting(false)
    }
  }

  if (loading) {
    return (
      <p className="muted" role="status">
        Loading your details…
      </p>
    )
  }

  const rollLocked = Boolean(profile.studentId)
  const registerLocked = Boolean(profile.registerNumber)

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
              disabled={!rollLocked && submitting}
              readOnly={rollLocked}
              aria-readonly={rollLocked}
              title={
                rollLocked
                  ? 'Contact the placement office to change your roll number.'
                  : undefined
              }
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
              disabled={!registerLocked && submitting}
              readOnly={registerLocked}
              aria-readonly={registerLocked}
              title={
                registerLocked
                  ? 'Contact the placement office to change your register number.'
                  : undefined
              }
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

        {(rollLocked || registerLocked) && (
          <p className="muted">
            Roll and register numbers are locked once set. Contact the
            placement office to correct them.
          </p>
        )}

        <div className="form-row">
          <Field label="Department">
            <DepartmentSelect
              key={profile.department || 'empty'}
              defaultValue={profile.department}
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
