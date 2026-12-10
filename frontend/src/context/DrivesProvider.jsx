import { useCallback, useEffect, useState } from 'react'
import { useAuth } from './AuthContext.js'
import { DrivesContext } from './DrivesContext.js'
import * as api from '../services/drivesApi.js'
import {
  toApplicationPayload,
  toDrivePayload,
  toFinalizedStudent,
  toViewDrive,
  toViewStudent,
} from '../services/adapters.js'

// Loads drives from the backend and exposes async operations. Admin sessions
// see the admin list (with applicant counts); visitors see the public list.
export default function DrivesProvider({ children }) {
  const { admin } = useAuth()
  const [drives, setDrives] = useState([])
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')

  const fetchDrives = useCallback(async () => {
    const data = admin ? await api.listAdminDrives() : await api.listPublicDrives()
    return data.map(toViewDrive)
  }, [admin])

  useEffect(() => {
    let active = true

    async function run() {
      try {
        const next = await fetchDrives()
        if (active) {
          setDrives(next)
          setError('')
        }
      } catch (err) {
        if (active) setError(err.message || 'Unable to load drives.')
      } finally {
        if (active) setLoading(false)
      }
    }

    run()
    return () => {
      active = false
    }
  }, [fetchDrives])

  const reload = useCallback(async () => {
    setLoading(true)
    setError('')
    try {
      setDrives(await fetchDrives())
    } catch (err) {
      setError(err.message || 'Unable to load drives.')
    } finally {
      setLoading(false)
    }
  }, [fetchDrives])

  async function run(operation) {
    try {
      const result = await operation()
      await reload()
      return { ok: true, result }
    } catch (err) {
      return { ok: false, error: err.message || 'Something went wrong. Please try again.' }
    }
  }

  const value = {
    drives,
    loading,
    error,
    reload,
    registerStudent: (driveId, student) =>
      run(() => api.applyToDrive(driveId, toApplicationPayload(student))),
    addDrive: (details) => run(() => api.createDrive(toDrivePayload(details))),
    removeStudent: (driveId, applicationId) =>
      run(() => api.removeApplicant(driveId, applicationId)),
    confirmDrive: (driveId) => run(() => api.finalizeDrive(driveId)),
    getApplicants: async (driveId) =>
      (await api.listApplicants(driveId)).map(toViewStudent),
    getFinalizedApplicants: async (driveId) =>
      (await api.finalizedApplicants(driveId)).map(toFinalizedStudent),
  }

  return <DrivesContext.Provider value={value}>{children}</DrivesContext.Provider>
}
