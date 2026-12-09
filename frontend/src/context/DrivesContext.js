import { createContext, useContext } from 'react'

// Drive records and operations are shared across student and admin screens.
export const DrivesContext = createContext(null)

export function useDrives() {
  return useContext(DrivesContext)
}
