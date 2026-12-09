import { request } from './apiClient.js'
import { clearSession, getRefreshToken, setSession } from './tokenStore.js'

export async function login(username, password) {
  const data = await request('/api/auth/login', {
    method: 'POST',
    body: { username, password },
    auth: false,
  })
  setSession(data)
  return data
}

export function me() {
  return request('/api/auth/me')
}

export async function logout() {
  const refreshToken = getRefreshToken()
  try {
    if (refreshToken) {
      await request('/api/auth/logout', {
        method: 'POST',
        body: { refreshToken },
        auth: false,
      })
    }
  } finally {
    clearSession()
  }
}
