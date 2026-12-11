import { useCallback, useEffect, useRef, useState } from 'react'

import { DrivesContext } from './DrivesContext.js'
import * as api from '../services/drivesApi.js'

function getErrorMessage(error, fallback) {
  const fieldErrors = Object.entries(error?.fieldErrors ?? {})

  if (fieldErrors.length > 0) {
    return fieldErrors
      .map(([field, message]) => `${field}: ${message}`)
      .join('; ')
  }

  return error?.message || fallback
}

export default function DrivesProvider({ children }) {
  const [drives, setDrives] = useState([])
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')

  const reloadRef = useRef(null)

  useEffect(() => {
    let active = true
    let latestRequest = 0

    // Ignore responses superseded by newer requests or effect cleanup.
    async function loadDrives() {
      const requestId = ++latestRequest

      try {
        const data = await api.listPublicDrives()

        if (active && requestId === latestRequest) {
          setDrives(data)
          setError('')
        }
      } catch (error) {
        if (active && requestId === latestRequest) {
          setError(
            getErrorMessage(error, 'Unable to load drives.'),
          )
        }
      } finally {
        if (active && requestId === latestRequest) {
          setLoading(false)
        }
      }
    }

    // Manual reloads reset feedback before requesting updated data.
    reloadRef.current = async () => {
      setLoading(true)
      setError('')

      await loadDrives()
    }

    // Initial loading state is already established by useState.
    loadDrives()

    return () => {
      active = false
      reloadRef.current = null
    }
  }, [])

  const reload = useCallback(async () => {
    await reloadRef.current?.()
  }, [])

  // Refresh shared data after successful backend mutations.
  async function runMutation(operation) {
    try {
      const result = await operation()

      await reload()

      return { ok: true, result }
    } catch (error) {
      return {
        ok: false,
        error: getErrorMessage(
          error,
          'Something went wrong. Please try again.',
        ),
      }
    }
  }

  const value = {
    drives,
    loading,
    error,
    reload,

    registerStudent: (driveId, student) =>
      runMutation(() => api.applyToDrive(driveId, student)),

    addDrive: (details) =>
      runMutation(() => api.createDrive(details)),

    removeStudent: (driveId, applicationId) =>
      runMutation(() => api.removeApplicant(driveId, applicationId)),

    confirmDrive: (driveId) =>
      runMutation(() => api.finalizeDrive(driveId)),

    getApplicants: api.listApplicants,
    getFinalizedApplicants: api.finalizedApplicants,
  }

  return (
    <DrivesContext.Provider value={value}>
      {children}
    </DrivesContext.Provider>
  )
}