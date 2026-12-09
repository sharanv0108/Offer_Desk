import { readJson } from '../utils/storage.js'

// Local storage provides a temporary demo session until an authentication service exists.
const SESSION_KEY = 'offerDeskAdminSession'

export function getAdmin() {
  try {
    return readJson(SESSION_KEY)
  } catch {
    return null
  }
}

export function signIn(email) {
  const admin = { email }

  try {
    localStorage.setItem(SESSION_KEY, JSON.stringify(admin))
    return { ok: true, admin }
  } catch {
    return { ok: false, error: 'Demo sign-in could not be saved in this browser.' }
  }
}

export function signOut() {
  try {
    localStorage.removeItem(SESSION_KEY)
    return { ok: true }
  } catch {
    return { ok: false, error: 'Demo sign-out could not be saved in this browser.' }
  }
}
