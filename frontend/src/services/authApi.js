import {
  getPendingRefresh,
  request,
} from './apiClient.js'

import {
  clearSession,
  getSession,
  getSessionVersion,
  setSession,
} from './tokenStore.js'

export async function login(username, password) {
  // A new login attempt replaces the previous local session.
  if (!clearSession()) {
    throw new Error('Unable to clear the previous authentication session.')
  }

  const version = getSessionVersion()

  const data = await request('/api/auth/login', {
    method: 'POST',
    body: { username, password },
    auth: false,
  })

  if (version !== getSessionVersion()) {
    throw new Error('Authentication session changed.')
  }

  if (data?.admin?.role !== 'ADMIN') {
    throw new Error('A valid administrator account is required.')
  }

  try {
    setSession(data)
  } catch (error) {
    clearSession()
    throw error
  }

  return data
}

export function me() {
  return request('/api/auth/me')
}

function revokeToken(refreshToken) {
  return request('/api/auth/logout', {
    method: 'POST',
    body: { refreshToken },
    auth: false,
  })
}

export async function logout() {
  const refreshToken = getSession()?.refreshToken
  const pendingRefresh = getPendingRefresh()

  // Clear local credentials immediately and invalidate pending requests.
  const cleared = clearSession()
  const operations = []

  if (refreshToken) {
    operations.push(revokeToken(refreshToken))
  }

  // Revoke a replacement token if rotation overlaps with logout.
  if (pendingRefresh) {
    operations.push(
      pendingRefresh.then(
        (data) => {
          const replacement = data?.refreshToken

          if (replacement && replacement !== refreshToken) {
            return revokeToken(replacement)
          }
        },
        () => undefined,
      ),
    )
  }

  const results = await Promise.allSettled(operations)

  if (!cleared) {
    throw new Error(
      'Unable to remove all stored credentials. Clear browser site data.',
    )
  }

  if (results.some((result) => result.status === 'rejected')) {
    throw new Error(
      'Signed out locally, but server session revocation could not be confirmed.',
    )
  }
}