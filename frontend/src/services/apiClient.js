import { clearSession, getAccessToken, getRefreshToken, setSession } from './tokenStore.js'

// Relative by default so the Vite dev proxy forwards /api to the backend.
// For a split deployment set VITE_API_URL to the backend origin, e.g.
// http://localhost:8080.
const API_BASE = (import.meta.env.VITE_API_URL ?? '').replace(/\/$/, '')

let onAuthLost = () => {}

export function setAuthLostHandler(handler) {
  onAuthLost = typeof handler === 'function' ? handler : () => {}
}

export class ApiError extends Error {
  constructor(status, problem) {
    super(problem?.detail || problem?.title || `Request failed (${status})`)
    this.name = 'ApiError'
    this.status = status
    this.problem = problem
    this.fieldErrors = problem?.errors ?? null
  }
}

async function parseBody(response) {
  const text = await response.text()
  if (!text) return null

  try {
    return JSON.parse(text)
  } catch {
    return text
  }
}

async function send(path, { method = 'GET', body, auth = true, headers = {} } = {}) {
  const finalHeaders = { Accept: 'application/json', ...headers }
  if (body !== undefined) finalHeaders['Content-Type'] = 'application/json'

  const token = auth ? getAccessToken() : null
  if (token) finalHeaders.Authorization = `Bearer ${token}`

  const response = await fetch(`${API_BASE}${path}`, {
    method,
    headers: finalHeaders,
    body: body !== undefined ? JSON.stringify(body) : undefined,
  })

  const data = await parseBody(response)
  if (!response.ok) throw new ApiError(response.status, data)
  return data
}

let refreshInFlight = null

function refreshSession() {
  const refreshToken = getRefreshToken()
  if (!refreshToken) return Promise.reject(new ApiError(401, { detail: 'Session expired' }))

  if (!refreshInFlight) {
    refreshInFlight = send('/api/auth/refresh', {
      method: 'POST',
      body: { refreshToken },
      auth: false,
    })
      .then((data) => {
        setSession(data)
        return data
      })
      .finally(() => {
        refreshInFlight = null
      })
  }

  return refreshInFlight
}

export async function request(path, options = {}) {
  try {
    return await send(path, options)
  } catch (error) {
    const canRefresh = options.auth !== false && getRefreshToken()
    if (error instanceof ApiError && error.status === 401 && canRefresh) {
      try {
        await refreshSession()
        return await send(path, options)
      } catch {
        clearSession()
        onAuthLost()
      }
    }

    throw error
  }
}
