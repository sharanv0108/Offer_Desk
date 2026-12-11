import { createContext, useContext } from 'react'

export const DrivesContext = createContext(null)

export function useDrives() {
  const context = useContext(DrivesContext)

  if (!context) {
    throw new Error('useDrives must be used within DrivesProvider.')
  }

  return context
}