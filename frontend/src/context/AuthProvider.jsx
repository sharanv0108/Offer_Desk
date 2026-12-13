import { useEffect, useRef, useState } from 'react'

import { AuthContext } from './AuthContext.js'
import { ApiError, setAuthLostHandler } from '../services/apiClient.js'
import * as authApi from '../services/authApi.js'
import * as studentsApi from '../services/studentsApi.js'
import {
  clearSession,
  getSession,
  getSessionVersion,
} from '../services/tokenStore.js'

export default function AuthProvider({ children }) {
  const [user, setUser] = useState(null)
  const [checking, setChecking] = useState(() => Boolean(getSession()))
  const [sessionError, setSessionError] = useState('')

  const operationRef = useRef(0)

  useEffect(() => {
    let active = true

    setAuthLostHandler((message) => {
      operationRef.current++

      // Both administrators and students now authenticate with a JWT.
      setUser(null)
      setChecking(false)
      setSessionError(message)
    })

    async function restoreSession() {
      const session = getSession()

      if (!session) {
        setChecking(false)
        return
      }

      const version = getSessionVersion()

      try {
        if (session.role === 'STUDENT') {
          const account = await studentsApi.me()

          if (!active || version !== getSessionVersion()) return

          setUser({
            id: account.id,
            username: account.username,
            role: 'STUDENT',
            profileCreated: account.profileCreated,
          })
        } else {
          const profile = await authApi.me()

          if (!active || version !== getSessionVersion()) return

          if (profile?.role !== 'ADMIN') {
            throw new ApiError(403, {
              detail: 'Administrator access is required.',
            })
          }

          setUser({
            id: profile.id,
            username: profile.username,
            role: 'ADMIN',
          })
        }
      } catch (error) {
        if (!active || version !== getSessionVersion()) return

        setUser(null)

        if (error instanceof ApiError && [401, 403].includes(error.status)) {
          const cleared = clearSession()

          setChecking(false)
          setSessionError(
            cleared ? '' : 'Unable to remove all stored credentials.',
          )
        } else {
          setSessionError(
            'Unable to verify your session. Reload the page or sign in again.',
          )
        }
      } finally {
        if (active && version === getSessionVersion()) {
          setChecking(false)
        }
      }
    }

    restoreSession()

    return () => {
      active = false
      setAuthLostHandler(null)
    }
  }, [])

  async function loginAsOfficer(username, password) {
    const operation = ++operationRef.current

    setUser(null)
    setChecking(false)
    setSessionError('')

    try {
      const data = await authApi.login(username, password)

      if (operation !== operationRef.current) {
        clearSession()
        return { ok: false, error: 'Authentication session changed.' }
      }

      const admin = data?.admin

      if (admin?.role !== 'ADMIN') {
        clearSession()
        return {
          ok: false,
          error: 'This account is not a placement officer account.',
        }
      }

      const nextUser = {
        id: admin.id,
        username: admin.username,
        role: 'ADMIN',
      }

      setUser(nextUser)

      return { ok: true, user: nextUser }
    } catch (error) {
      return {
        ok: false,
        error: error?.message || 'Sign in failed.',
      }
    }
  }

  async function loginAsStudent(username, password) {
    const operation = ++operationRef.current

    setUser(null)
    setChecking(false)
    setSessionError('')

    if (!username.trim() || !password.trim()) {
      return {
        ok: false,
        error: 'Username and password are required.',
      }
    }

    try {
      const data = await authApi.login(username, password)

      if (operation !== operationRef.current) {
        clearSession()
        return { ok: false, error: 'Authentication session changed.' }
      }

      const student = data?.student

      if (student?.role !== 'STUDENT') {
        clearSession()
        return {
          ok: false,
          error: 'This account is not a student account.',
        }
      }

      const nextUser = {
        id: student.id,
        username: student.username,
        role: 'STUDENT',
        profileCreated: student.profileCreated,
      }

      setUser(nextUser)

      return { ok: true, user: nextUser }
    } catch (error) {
      return {
        ok: false,
        error: error?.message || 'Sign in failed.',
      }
    }
  }

  async function logout() {
    operationRef.current++

    const hadSession = Boolean(getSession())

    setUser(null)
    setChecking(false)
    setSessionError('')

    if (!hadSession) {
      return { ok: true }
    }

    try {
      await authApi.logout()
      return { ok: true }
    } catch (error) {
      return {
        ok: false,
        error: error?.message || 'Sign out failed.',
      }
    }
  }

  const isAdmin = user?.role === 'ADMIN'
  const isStudent = user?.role === 'STUDENT'

  return (
    <AuthContext.Provider
      value={{
        user,
        isAdmin,
        isStudent,
        checking,
        sessionError,
        loginAsOfficer,
        loginAsStudent,
        logout,
      }}
    >
      {children}
    </AuthContext.Provider>
  )
}
