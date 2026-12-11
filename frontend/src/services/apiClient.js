import {
  clearSession,
  getSession,
  getSessionVersion,
  setSession,
} from './tokenStore.js'

// Use relative API paths unless a backend URL is configured.
const API_BASE = (import.meta.env.VITE_API_URL ?? '').replace(/\/+$/, '')
const REQUEST_TIMEOUT = 20_000

let onAuthLost = () => {}
let refreshInFlight = null

export function setAuthLostHandler(handler) {
  onAuthLost = typeof handler === 'function' ? handler : () => {}
}

export class ApiError extends Error {
  constructor(status, problem, options) {
    super(
      problem?.detail ||
      problem?.message ||
      problem?.title ||
      problem?.error ||
      `Request failed (${status})`,
      options,
    )

    this.name = 'ApiError'
    this.status = status
    this.problem = problem
    this.fieldErrors = problem?.errors ?? null
  }
}

function isUnauthorized(error) {
  return error instanceof ApiError && error.status === 401
}

function assertSession(version) {
  if (version !== getSessionVersion()) {
    throw new Error('Authentication session changed.')
  }
}

function loseSession(version) {
  if (version !== getSessionVersion()) return

  const cleared = clearSession()

  onAuthLost(
    cleared
      ? ''
      : 'Unable to remove all stored credentials. Clear browser site data.',
  )
}

// Support JSON, plain-text and empty backend responses.
async function parseBody(response) {
  const text = await response.text()

  if (!text) return null

  try {
    return JSON.parse(text)
  } catch {
    return text
  }
}

async function send(
  path,
  { method = 'GET', body, headers = {} } = {},
  token,
) {
  const finalHeaders = new Headers(headers)

  if (!finalHeaders.has('Accept')) {
    finalHeaders.set('Accept', 'application/json')
  }

  if (body !== undefined) {
    finalHeaders.set('Content-Type', 'application/json')
  }

  if (token) {
    finalHeaders.set('Authorization', `Bearer ${token}`)
  }

  const signal = AbortSignal.timeout(REQUEST_TIMEOUT)

  try {
    const response = await fetch(`${API_BASE}${path}`, {
      method,
      headers: finalHeaders,
      body: body !== undefined ? JSON.stringify(body) : undefined,
      signal,
    })

    const data = await parseBody(response)

    if (!response.ok) {
      throw new ApiError(response.status, data)
    }

    return data
  } catch (error) {
    if (signal.aborted) {
      throw new Error(
        'Request timed out. Check whether the operation completed before retrying.',
        { cause: error },
      )
    }

    throw error
  }
}

// Allow logout to account for a refresh that is already running.
export function getPendingRefresh() {
  return refreshInFlight?.version === getSessionVersion()
    ? refreshInFlight.promise
    : null
}

// Share one refresh request between concurrent authentication failures.
async function refreshSession(version) {
  assertSession(version)

  const pending = getPendingRefresh()

  if (pending) return pending

  const refreshToken = getSession()?.refreshToken

  if (!refreshToken) {
    throw new ApiError(401, { detail: 'Session expired.' })
  }

  const refresh = { version, promise: null }

  refresh.promise = send('/api/auth/refresh', {
    method: 'POST',
    body: { refreshToken },
  })
    .then((data) => {
      // Prevent completed refreshes from restoring invalidated sessions.
      if (version === getSessionVersion()) {
        try {
          setSession(data)
        } catch (error) {
          loseSession(version)
          throw error
        }
      }

      return data
    })
    .finally(() => {
      if (refreshInFlight === refresh) {
        refreshInFlight = null
      }
    })

  refreshInFlight = refresh

  return refresh.promise
}

export async function request(path, options = {}) {
  if (options.auth === false) {
    return send(path, options)
  }

  const version = getSessionVersion()
  const originalSession = getSession()

  try {
    const data = await send(
      path,
      options,
      originalSession?.accessToken,
    )

    assertSession(version)

    return data
  } catch (error) {
    assertSession(version)

    if (!isUnauthorized(error)) {
      throw error
    }
  }

  try {
    // Skip refresh when another request has already rotated the tokens.
    if (
      getSession()?.refreshToken === originalSession?.refreshToken
    ) {
      await refreshSession(version)
    }
  } catch (error) {
    if (isUnauthorized(error)) {
      loseSession(version)

      throw new ApiError(
        401,
        { detail: 'Session expired. Please sign in again.' },
        { cause: error },
      )
    }

    throw error
  }

  assertSession(version)

  // Retry the original request once with the latest access token.
  try {
    const data = await send(
      path,
      options,
      getSession()?.accessToken,
    )

    assertSession(version)

    return data
  } catch (error) {
    if (isUnauthorized(error)) {
      loseSession(version)
    }

    throw error
  }
}