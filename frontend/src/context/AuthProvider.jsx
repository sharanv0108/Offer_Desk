import { useEffect, useRef, useState } from 'react'

import { AuthContext } from './AuthContext.js'
import { ApiError, setAuthLostHandler } from '../services/apiClient.js'
import * as authApi from '../services/authApi.js'
import {
  clearStudentSession,
  getStudentSession,
  setStudentSession,
} from '../services/studentSession.js'
import {
  clearSession,
  getSession,
  getSessionVersion,
} from '../services/tokenStore.js'

export default function AuthProvider({ children }) {
  const [user, setUser] = useState(null)
  const [checking, setChecking] = useState(
    () => Boolean(getSession()) || Boolean(getStudentSession()),
  )
  const [sessionError, setSessionError] = useState('')

  const operationRef = useRef(0)

  useEffect(() => {
    let active = true

    setAuthLostHandler((message) => {
      operationRef.current++

      // JWT loss only clears the officer session; keep a local student session.
      setUser((current) => (current?.role === 'STUDENT' ? current : null))
      setChecking(false)
      setSessionError(message)
    })

    async function restoreSession() {
      const student = getStudentSession()

      if (student) {
        if (!active) return
        setUser(student)
        setChecking(false)
        return
      }

      if (!getSession()) {
        setChecking(false)
        return
      }

      const version = getSessionVersion()

      try {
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
      } catch (error) {
        if (!active || version !== getSessionVersion()) return

        setUser(null)

        if (
          error instanceof ApiError &&
          [401, 403].includes(error.status)
        ) {
          const cleared = clearSession()

          setChecking(false)
          setSessionError(
            cleared
              ? ''
              : 'Unable to remove all stored credentials.',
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

    clearStudentSession()
    setUser(null)
    setChecking(false)
    setSessionError('')

    try {
      const { admin } = await authApi.login(username, password)

      if (operation !== operationRef.current) {
        return {
          ok: false,
          error: 'Authentication session changed.',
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

    setSessionError('')

    if (!username.trim() || !password.trim()) {
      return {
        ok: false,
        error: 'Username and password are required.',
      }
    }

    try {
      // Clear any officer JWT so the two sessions never overlap.
      if (getSession()) {
        await authApi.logout().catch(() => undefined)
      } else {
        clearSession()
      }

      if (operation !== operationRef.current) {
        return {
          ok: false,
          error: 'Authentication session changed.',
        }
      }

      const nextUser = setStudentSession(username)
      setUser(nextUser)
      setChecking(false)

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

    const wasStudent = user?.role === 'STUDENT'

    setUser(null)
    setChecking(false)
    setSessionError('')

    if (wasStudent) {
      const cleared = clearStudentSession()

      return cleared
        ? { ok: true }
        : {
            ok: false,
            error: 'Unable to clear the student session.',
          }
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
        admin: isAdmin ? user : null,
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
