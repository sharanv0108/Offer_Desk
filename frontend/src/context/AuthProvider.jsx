import { useState } from 'react'
import { AuthContext } from './AuthContext.js'
import { getAdmin, signIn, signOut } from '../services/demoAuth.js'

// This provider stores the demo session and changes React state only after storage succeeds.
export default function AuthProvider({ children }) {
  const [admin, setAdmin] = useState(getAdmin)

  function login(email) {
    const result = signIn(email)
    if (result.ok) setAdmin(result.admin)
    return result
  }

  function logout() {
    const result = signOut()
    if (result.ok) setAdmin(null)
    return result
  }

  return (
    <AuthContext.Provider value={{ admin, login, logout }}>
      {children}
    </AuthContext.Provider>
  )
}
