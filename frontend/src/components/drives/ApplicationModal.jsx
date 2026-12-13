import { useRef, useState } from 'react'

import { useAuth } from '../../context/AuthContext.js'
import { useDrives } from '../../context/DrivesContext.js'
import { saveStudentOverride, studentKey } from '../../services/studentDirectory.js'
import {
  getStudentProfile,
  saveStudentProfile,
} from '../../services/studentSession.js'
import { hasDeadlinePassed } from '../../utils/date.js'
import { readForm } from '../../utils/form.js'
import ModalShell from '../common/ModalShell.jsx'
import ApplicationForm from './ApplicationForm.jsx'
import DriveDetails from './DriveDetails.jsx'

const titles = {
  form: 'Application Form',
  success: 'Application Submitted',
}

function profileDraft(username, departments = []) {
  const profile = getStudentProfile(username)
  const departmentMatch = departments.find(
    (department) =>
      department.toLowerCase() === profile.department.toLowerCase(),
  )

  return {
    ...profile,
    department: departmentMatch ?? '',
  }
}

export default function ApplicationModal({ drive, onClose }) {
  const { user, isStudent } = useAuth()
  const { registerStudent } = useDrives()

  const [step, setStep] = useState('details')
  const [draft, setDraft] = useState(() =>
    isStudent && user?.username
      ? profileDraft(user.username, drive.eligibleDepartments)
      : {},
  )
  const [error, setError] = useState('')
  const [submitting, setSubmitting] = useState(false)

  const submitted = useRef(false)

  function handleBack(form) {
    if (submitted.current) return

    setDraft(Object.fromEntries(new FormData(form)))
    setError('')
    setStep('details')
  }

  function handleApply() {
    if (isStudent && user?.username) {
      setDraft(profileDraft(user.username, drive.eligibleDepartments))
    }

    setStep('form')
  }

  async function handleSubmit(event) {
    event.preventDefault()

    if (submitted.current) return

    if (drive.finalized || hasDeadlinePassed(drive.applicationDeadline)) {
      setError('Applications are closed for this drive.')
      return
    }

    submitted.current = true
    setError('')

    try {
      const details = readForm(event.currentTarget)

      if (Object.values(details).some((value) => !value)) {
        throw new Error('All application fields are required.')
      }

      const cgpa = Number(details.cgpa)

      if (
        !Number.isFinite(cgpa) ||
        cgpa < drive.minimumCgpa ||
        cgpa > 10
      ) {
        throw new Error(
          `CGPA must be between ${drive.minimumCgpa} and 10.`,
        )
      }

      // Register number is frontend-only until the backend supports it.
      const { registerNumber, ...application } = details
      application.cgpa = cgpa

      setSubmitting(true)

      const result = await registerStudent(drive.id, application)

      if (!result.ok) {
        throw new Error(result.error || 'Unable to submit application.')
      }

      const profilePayload = {
        ...details,
        cgpa: String(cgpa),
        registerNumber,
      }

      if (isStudent && user?.username) {
        saveStudentProfile(user.username, profilePayload)
      }

      saveStudentOverride(studentKey(profilePayload), profilePayload)

      setStep('success')
    } catch (error) {
      submitted.current = false
      setError(error?.message || 'Unable to submit application.')
    } finally {
      setSubmitting(false)
    }
  }

  return (
    <ModalShell
      title={step === 'details' ? drive.role : titles[step]}
      subtitle={
        step === 'details'
          ? drive.companyName
          : `${drive.companyName} · ${drive.role}`
      }
      wide={step === 'details' || step === 'form'}
      focusKey={step}
      busy={submitting}
      onClose={onClose}
    >
      {step === 'details' && (
        <DriveDetails
          drive={drive}
          onApply={handleApply}
        />
      )}

      {step === 'form' && (
        <ApplicationForm
          key={[
            draft.studentName,
            draft.studentId,
            draft.registerNumber,
            draft.studentEmail,
            draft.department,
            draft.cgpa,
            draft.phone,
            draft.resumeUrl,
          ].join('|')}
          draft={draft}
          departments={drive.eligibleDepartments}
          minimumCgpa={drive.minimumCgpa}
          error={error}
          submitting={submitting}
          onBack={handleBack}
          onSubmit={handleSubmit}
        />
      )}

      {step === 'success' && (
        <p className="success" role="status">
          Your application has been recorded successfully. Check the
          confirmed list once the placement officer publishes the
          final selections.
        </p>
      )}
    </ModalShell>
  )
}
