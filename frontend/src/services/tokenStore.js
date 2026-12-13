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

function describe(data) {
  if (data?.admin?.role === 'ADMIN') {
    return {
      role: 'ADMIN',
      user: {
        id: data.admin.id,
        username: data.admin.username,
        role: 'ADMIN',
      },
    }
  }

  if (data?.student?.role === 'STUDENT') {
    return {
      role: 'STUDENT',
      user: {
        id: data.student.id,
        username: data.student.username,
        role: 'STUDENT',
        profileCreated: Boolean(data.student.profileCreated),
      },
    }
  }

  return { role: data?.role ?? null, user: data?.user ?? null }
}

function readSession() {
  try {
    const stored = localStorage.getItem(SESSION_KEY)

    // Support sessions created by the previous storage implementation.
    const data =
      stored !== null
        ? JSON.parse(stored)
        : {
            accessToken: localStorage.getItem(LEGACY_KEYS[0]),
            refreshToken: localStorage.getItem(LEGACY_KEYS[1]),
          }

    if (!hasValidTokens(data)) return null

    return {
      accessToken: data.accessToken,
      refreshToken: data.refreshToken,
      role: data.role ?? null,
      user: data.user ?? null,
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

function persist() {
  try {
    localStorage.setItem(SESSION_KEY, JSON.stringify(session))
  } catch {
    throw new Error('Unable to store the authentication session.')
  }
}

// Store both tokens (and the account they belong to) together.
export function setSession(data) {
  if (!hasValidTokens(data)) {
    throw new Error('Invalid authentication response.')
  }

  const { role, user } = describe(data)

  try {
    for (const key of LEGACY_KEYS) {
      localStorage.removeItem(key)
    }
  } catch {
    // Ignore cleanup failures; the new session still replaces the old one.
  }

  session = {
    accessToken: data.accessToken,
    refreshToken: data.refreshToken,
    role,
    user,
  }
  persist()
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
