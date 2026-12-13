import { useEffect, useRef, useState } from 'react'
import { Link } from 'react-router-dom'

import { filterDepartments, isDepartment } from '../../constants/departments.js'
import { useDrives } from '../../context/DrivesContext.js'
import { ApiError } from '../../services/apiClient.js'
import * as studentsApi from '../../services/studentsApi.js'
import { hasDeadlinePassed } from '../../utils/date.js'
import ModalShell from '../common/ModalShell.jsx'
import ApplicationForm from './ApplicationForm.jsx'
import DriveDetails from './DriveDetails.jsx'

export default function ApplicationModal({ drive, onClose }) {
  const { applyToDrive } = useDrives()

  const [step, setStep] = useState('details')
  const [profile, setProfile] = useState(null)
  const [profileStatus, setProfileStatus] = useState('loading')
  const [error, setError] = useState('')
  const [submitting, setSubmitting] = useState(false)

  const submitted = useRef(false)

  useEffect(() => {
    let active = true

    studentsApi
      .getProfile()
      .then((data) => {
        if (!active) return
        setProfile(data)
        setProfileStatus('ready')
      })
      .catch((loadError) => {
        if (!active) return

        if (loadError instanceof ApiError && loadError.status === 404) {
          setProfileStatus('missing')
        } else {
          setProfileStatus('error')
          setError(loadError?.message || 'Unable to load your profile.')
        }
      })

    return () => {
      active = false
    }
  }, [])

  function openForm() {
    setError('')

    if (drive.finalized || hasDeadlinePassed(drive.applicationDeadline)) {
      setError('Applications are closed for this drive.')
      return
    }

    if (!profile || !isDepartment(profile.department)) {
      setError(
        'Save a valid department (CSE, IT, ECE, EEE, Civil, or Mech) before applying.',
      )
      return
    }

    if (!String(profile.registerNumber ?? '').trim()) {
      setError('Save your register number in Student Details before applying.')
      return
    }

    const eligible = filterDepartments(drive.eligibleDepartments)

    if (!eligible.includes(profile.department)) {
      setError(
        `Your department (${profile.department}) is not eligible for this drive.`,
      )
      return
    }

    if (Number(profile.cgpa) < Number(drive.minimumCgpa)) {
      setError(
        `Your CGPA must be at least ${Number(drive.minimumCgpa).toFixed(2)} for this drive.`,
      )
      return
    }

    submitted.current = false
    setStep('form')
  }

  async function handleSubmit(event) {
    event.preventDefault()

    if (submitted.current) return

    submitted.current = true
    setError('')
    setSubmitting(true)

    try {
      const result = await applyToDrive(drive.id)

      if (!result.ok) {
        throw new Error(result.error || 'Unable to submit application.')
      }

      setStep('success')
    } catch (submitError) {
      submitted.current = false
      setError(submitError?.message || 'Unable to submit application.')
    } finally {
      setSubmitting(false)
    }
  }

  const canApply = profileStatus === 'ready'
  const formDepartments = filterDepartments(drive.eligibleDepartments)

  return (
    <ModalShell
      title={
        step === 'details'
          ? drive.role
          : step === 'form'
            ? 'Application Form'
            : 'Application Submitted'
      }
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
        <>
          <DriveDetails
            drive={drive}
            onApply={canApply ? openForm : undefined}
          />

          {profileStatus === 'loading' && (
            <p className="muted" role="status">
              Loading your profile…
            </p>
          )}

          {profileStatus === 'missing' && (
            <p className="error" role="alert">
              Save your details before applying.{' '}
              <Link to="/details">Complete your profile</Link>.
            </p>
          )}

          {error && (
            <p className="error" role="alert">
              {error}
            </p>
          )}
        </>
      )}

      {step === 'form' && profile && (
        <ApplicationForm
          key={profile.studentId}
          draft={profile}
          departments={
            formDepartments.includes(profile.department)
              ? formDepartments
              : [...formDepartments, profile.department]
          }
          minimumCgpa={drive.minimumCgpa}
          error={error}
          submitting={submitting}
          onBack={() => {
            setError('')
            setStep('details')
          }}
          onSubmit={handleSubmit}
        />
      )}

      {step === 'success' && (
        <p className="success" role="status">
          Your application has been recorded successfully. Check the
          confirmed list once the placement officer publishes the final
          selections.
        </p>
      )}
    </ModalShell>
  )
}
