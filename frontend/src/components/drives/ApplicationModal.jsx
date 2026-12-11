import { useRef, useState } from 'react'

import { useDrives } from '../../context/DrivesContext.js'
import { hasDeadlinePassed } from '../../utils/date.js'
import { readForm } from '../../utils/form.js'
import ModalShell from '../common/ModalShell.jsx'
import ApplicationForm from './ApplicationForm.jsx'
import DriveDetails from './DriveDetails.jsx'

const titles = {
  form: 'Application Form',
  success: 'Application Submitted',
}

export default function ApplicationModal({ drive, onClose }) {
  const { registerStudent } = useDrives()

  const [step, setStep] = useState('details')
  const [draft, setDraft] = useState({})
  const [error, setError] = useState('')
  const [submitting, setSubmitting] = useState(false)

  const submitted = useRef(false)

  // Preserve entered values when returning to drive details.
  function handleBack(form) {
    if (submitted.current) return

    setDraft(Object.fromEntries(new FormData(form)))
    setError('')
    setStep('details')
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
      const student = readForm(event.currentTarget)

      if (Object.values(student).some((value) => !value)) {
        throw new Error('All application fields are required.')
      }

      // The backend expects CGPA as a numeric value.
      student.cgpa = Number(student.cgpa)

      if (
        !Number.isFinite(student.cgpa) ||
        student.cgpa < drive.minimumCgpa ||
        student.cgpa > 10
      ) {
        throw new Error(
          `CGPA must be between ${drive.minimumCgpa} and 10.`,
        )
      }

      setSubmitting(true)

      const result = await registerStudent(drive.id, student)

      if (!result.ok) {
        throw new Error(result.error || 'Unable to submit application.')
      }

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
      focusKey={step}
      busy={submitting}
      onClose={onClose}
    >
      {step === 'details' && (
        <DriveDetails
          drive={drive}
          onApply={() => setStep('form')}
        />
      )}

      {step === 'form' && (
        <ApplicationForm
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