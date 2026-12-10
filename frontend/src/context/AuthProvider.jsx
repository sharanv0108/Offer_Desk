import { useEffect, useState } from 'react'
import { AuthContext } from './AuthContext.js'
import { setAuthLostHandler } from '../services/apiClient.js'
import * as authApi from '../services/authApi.js'
import { clearSession, getAdmin } from '../services/tokenStore.js'

// Holds the real JWT-backed admin session. The access token is stored in
// localStorage; the API client transparently refreshes it on a 401.
export default function AuthProvider({ children }) {
  const [admin, setAdmin] = useState(getAdmin)

  useEffect(() => {
    setAuthLostHandler(() => setAdmin(null))

    let active = true
    async function bootstrap() {
      if (!getAdmin()) return
      try {
        const profile = await authApi.me()
        if (active) setAdmin(profile)
      } catch {
        if (active) {
          clearSession()
          setAdmin(null)
        }
      }
    }

    bootstrap()
    return () => {
      active = false
    }
  }, [])

  async function login(username, password) {
    try {
      const data = await authApi.login(username, password)
      setAdmin(data.admin)
      return { ok: true, admin: data.admin }
    } catch (error) {
      return { ok: false, error: error.message || 'Sign in failed.' }
    }
  }

  async function logout() {
    try {
      await authApi.logout()
      return { ok: true }
    } catch (error) {
      return { ok: false, error: error.message || 'Sign out failed.' }
    } finally {
      clearSession()
      setAdmin(null)
    }
  }

  return (
    <AuthContext.Provider value={{ admin, login, logout }}>
      {children}
    </AuthContext.Provider>
  )
}
