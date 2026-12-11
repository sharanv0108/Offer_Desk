import { useEffect, useRef, useState } from 'react'

import { AuthContext } from './AuthContext.js'
import { ApiError, setAuthLostHandler } from '../services/apiClient.js'
import * as authApi from '../services/authApi.js'
import {
  clearSession,
  getSession,
  getSessionVersion,
} from '../services/tokenStore.js'

export default function AuthProvider({ children }) {
  const [admin, setAdmin] = useState(null)
  const [checking, setChecking] = useState(
    () => Boolean(getSession()),
  )
  const [sessionError, setSessionError] = useState('')

  const operationRef = useRef(0)

  // Verify persisted credentials before displaying administrator controls.
  useEffect(() => {
    let active = true

    setAuthLostHandler((message) => {
      operationRef.current++

      setAdmin(null)
      setChecking(false)
      setSessionError(message)
    })

    async function restoreSession() {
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

        setAdmin(profile)
      } catch (error) {
        if (!active || version !== getSessionVersion()) return

        setAdmin(null)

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

  async function login(username, password) {
    const operation = ++operationRef.current

    setAdmin(null)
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

      setAdmin(admin)

      return { ok: true, admin }
    } catch (error) {
      return {
        ok: false,
        error: error?.message || 'Sign in failed.',
      }
    }
  }

  async function logout() {
    operationRef.current++

    setAdmin(null)
    setChecking(false)
    setSessionError('')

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

  return (
    <AuthContext.Provider
      value={{ admin, checking, sessionError, login, logout }}
    >
      {children}
    </AuthContext.Provider>
  )
}