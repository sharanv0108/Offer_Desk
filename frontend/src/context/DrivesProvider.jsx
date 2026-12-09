import { useState } from 'react'
import { useAuth } from './AuthContext.js'
import { DrivesContext } from './DrivesContext.js'
import * as service from '../services/mockDrives.js'

// Keep the displayed drive list in sync only with successful service operations.
export default function DrivesProvider({ children }) {
  const { admin } = useAuth()
  const [drives, setDrives] = useState(service.getDrives)

  function applyResult(result) {
    if (result.ok) setDrives(result.drives)
    return result
  }

  function manage(operation, ...args) {
    if (!admin) {
      return { ok: false, error: 'Sign in as a demo admin to manage placement drives.' }
    }
    return applyResult(operation(...args))
  }

  const value = {
    drives,
    registerStudent: (driveId, student) => applyResult(service.registerStudent(driveId, student)),
    addDrive: (details) => manage(service.addDrive, details),
    removeStudent: (driveId, studentId) => manage(service.removeStudent, driveId, studentId),
    confirmDrive: (driveId) => manage(service.confirmDrive, driveId),
  }

  return <DrivesContext.Provider value={value}>{children}</DrivesContext.Provider>
}
