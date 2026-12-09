import { createContext, useContext } from 'react'

// Authentication state is shared by navigation, routes, and admin actions.
export const AuthContext = createContext(null)

export function useAuth() {
  return useContext(AuthContext)
}
