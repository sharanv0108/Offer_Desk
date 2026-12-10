// Persists the admin session tokens and profile in localStorage so a page
// refresh keeps the placement officer signed in.

const ACCESS_KEY = 'offerDeskAccessToken'
const REFRESH_KEY = 'offerDeskRefreshToken'
const ADMIN_KEY = 'offerDeskAdmin'

function safeGet(key) {
  try {
    return localStorage.getItem(key)
  } catch {
    return null
  }
}

function safeSet(key, value) {
  try {
    localStorage.setItem(key, value)
  } catch {
    // Ignore storage failures; the in-memory session still works for this tab.
  }
}

function safeRemove(key) {
  try {
    localStorage.removeItem(key)
  } catch {
    // Ignore storage failures.
  }
}

export function getAccessToken() {
  return safeGet(ACCESS_KEY)
}

export function getRefreshToken() {
  return safeGet(REFRESH_KEY)
}

export function getAdmin() {
  const raw = safeGet(ADMIN_KEY)
  if (!raw) return null

  try {
    return JSON.parse(raw)
  } catch {
    return null
  }
}

export function setSession({ accessToken, refreshToken, admin }) {
  if (accessToken) safeSet(ACCESS_KEY, accessToken)
  if (refreshToken) safeSet(REFRESH_KEY, refreshToken)
  if (admin) safeSet(ADMIN_KEY, JSON.stringify(admin))
}

export function clearSession() {
  safeRemove(ACCESS_KEY)
  safeRemove(REFRESH_KEY)
  safeRemove(ADMIN_KEY)
}
