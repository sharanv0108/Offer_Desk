import { useRef, useState } from 'react'
import { useDrives } from '../../context/DrivesContext.js'
import { formatDate } from '../../utils/date.js'
import { readForm } from '../../utils/form.js'
import ModalShell from '../common/ModalShell.jsx'
import ApplicationForm from './ApplicationForm.jsx'
import DriveDetails from './DriveDetails.jsx'

const titles = {
  details: 'Drive Details',
  form: 'Application Form',
  success: 'Application Submitted',
}

export default function ApplicationModal({ drive, onClose }) {
  const { registerStudent } = useDrives()
  const [step, setStep] = useState('details')
  const [draft, setDraft] = useState({})
  const [error, setError] = useState('')
  const submitted = useRef(false)

  // Keep entered values when returning to drive details.
  // Save current form values before returning to the details step.
  function handleBack(form) {
    setDraft(Object.fromEntries(new FormData(form)))
    setError('')
    setStep('details')
  }

  function handleSubmit(event) {
    event.preventDefault()
    // Guard against rapid repeated submits before the success screen renders.
    // Ignore rapid repeat events while the first submission is being processed.
    if (submitted.current) return

    const result = registerStudent(drive.id, readForm(event.currentTarget))
    if (!result.ok) {
      setError(result.error)
      return
    }

    submitted.current = true
    setStep('success')
  }

  return (
    <ModalShell
      title={titles[step]}
      subtitle={`${drive.company} · ${drive.role}`}
      focusKey={step}
      onClose={onClose}
    >
      {step === 'details' && <DriveDetails drive={drive} onApply={() => setStep('form')} />}
      {step === 'form' && (
        <ApplicationForm draft={draft} error={error} onBack={handleBack} onSubmit={handleSubmit} />
      )}
      {step === 'success' && (
        <p className="success" role="status">
          Your application has been recorded. The final list will be reviewed after the
          deadline on {formatDate(drive.applyBy)}.
        </p>
      )}
    </ModalShell>
  )
}
