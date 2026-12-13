import { useEffect, useRef, useState } from 'react'
import { Link } from 'react-router-dom'

import { filterDepartments, isDepartment } from '../../constants/departments.js'
import { useDrives } from '../../context/DrivesContext.js'
import { ApiError } from '../../services/apiClient.js'
import * as studentsApi from '../../services/studentsApi.js'
import { hasDeadlinePassed } from '../../utils/date.js'
import ModalShell from '../common/ModalShell.jsx'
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

  async function handleApply() {
    if (submitted.current) return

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

  return (
    <ModalShell
      title={step === 'details' ? drive.role : 'Application Submitted'}
      subtitle={
        step === 'details'
          ? drive.companyName
          : `${drive.companyName} · ${drive.role}`
      }
      wide={step === 'details'}
      focusKey={step}
      busy={submitting}
      onClose={onClose}
    >
      {step === 'details' && (
        <>
          <DriveDetails
            drive={drive}
            onApply={canApply ? handleApply : undefined}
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

          {profile && (
            <p className="muted">
              Applying as {profile.studentName} ({profile.studentId}
              {profile.registerNumber
                ? ` · Reg ${profile.registerNumber}`
                : ''}
              ), {profile.department}.
            </p>
          )}

          {error && (
            <p className="error" role="alert">
              {error}
            </p>
          )}
        </>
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
