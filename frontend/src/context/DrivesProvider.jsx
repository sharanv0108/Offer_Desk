import { useCallback, useEffect, useRef, useState } from 'react'

import { filterDepartments } from '../constants/departments.js'
import { DrivesContext } from './DrivesContext.js'
import * as api from '../services/drivesApi.js'
import * as studentsApi from '../services/studentsApi.js'

function normalizeDrive(drive) {
  return {
    ...drive,
    eligibleDepartments: filterDepartments(drive.eligibleDepartments),
  }
}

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

    async function loadDrives() {
      const requestId = ++latestRequest

      try {
        const data = await api.listPublicDrives()

        if (active && requestId === latestRequest) {
          setDrives(data.map(normalizeDrive))
          setError('')
        }
      } catch (error) {
        if (active && requestId === latestRequest) {
          setError(getErrorMessage(error, 'Unable to load drives.'))
        }
      } finally {
        if (active && requestId === latestRequest) {
          setLoading(false)
        }
      }
    }

    reloadRef.current = async () => {
      setLoading(true)
      setError('')
      await loadDrives()
    }

    loadDrives()

    return () => {
      active = false
      reloadRef.current = null
    }
  }, [])

  const reload = useCallback(async () => {
    await reloadRef.current?.()
  }, [])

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

    applyToDrive: (driveId) =>
      runMutation(() => studentsApi.applyToDrive(driveId)),

    addDrive: (details) =>
      runMutation(() => api.createDrive(details)),

    updateDrive: (driveId, details) =>
      runMutation(() => api.updateDrive(driveId, details)),

    removeStudent: (driveId, applicationId) =>
      runMutation(() => api.removeApplicant(driveId, applicationId)),

    finalizeDrive: (driveId) =>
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
