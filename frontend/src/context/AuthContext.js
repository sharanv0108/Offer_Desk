import { createContext, useContext } from 'react'

export const AuthContext = createContext(null)

export function useAuth() {
  const context = useContext(AuthContext)

  // Ensure authentication is accessed within its provider.
  if (!context) {
    throw new Error('useAuth must be used within AuthProvider.')
  }

  return context
}