const SESSION_KEY = 'offerDeskSession'

const LEGACY_KEYS = [
  'offerDeskAccessToken',
  'offerDeskRefreshToken',
  'offerDeskAdmin',
]

function hasValidTokens(data) {
  return (
    typeof data?.accessToken === 'string' &&
    data.accessToken.length > 0 &&
    typeof data?.refreshToken === 'string' &&
    data.refreshToken.length > 0
  )
}

function readSession() {
  try {
    const stored = localStorage.getItem(SESSION_KEY)

    // Support sessions created by the previous storage implementation.
    const data = stored !== null
      ? JSON.parse(stored)
      : {
          accessToken: localStorage.getItem(LEGACY_KEYS[0]),
          refreshToken: localStorage.getItem(LEGACY_KEYS[1]),
        }

    if (!hasValidTokens(data)) return null

    return {
      accessToken: data.accessToken,
      refreshToken: data.refreshToken,
    }
  } catch {
    return null
  }
}

let session = readSession()
let sessionVersion = 0

export function getSession() {
  return session
}

export function getSessionVersion() {
  return sessionVersion
}

// Store both tokens together to avoid partially updated credentials.
export function setSession(data) {
  if (!hasValidTokens(data)) {
    throw new Error('Invalid authentication response.')
  }

  const nextSession = {
    accessToken: data.accessToken,
    refreshToken: data.refreshToken,
  }

  try {
    for (const key of LEGACY_KEYS) {
      localStorage.removeItem(key)
    }

    localStorage.setItem(
      SESSION_KEY,
      JSON.stringify(nextSession),
    )
  } catch {
    throw new Error('Unable to store the authentication session.')
  }

  session = nextSession
}

// Invalidate pending requests before removing persistent credentials.
export function clearSession() {
  session = null
  sessionVersion++

  let cleared = true

  for (const key of [SESSION_KEY, ...LEGACY_KEYS]) {
    try {
      localStorage.removeItem(key)
    } catch {
      cleared = false
    }
  }

  return cleared
}