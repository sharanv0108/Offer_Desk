import { request } from './apiClient.js'

// Student account endpoints (JWT-protected).
export function me() {
  return request('/api/student/me')
}

export function getProfile() {
  return request('/api/student/profile')
}

export function saveProfile(profile) {
  return request('/api/student/profile', {
    method: 'PUT',
    body: profile,
  })
}

// No body: the backend uses the student's saved profile.
export function applyToDrive(companyId) {
  return request(`/api/student/companies/${companyId}/apply`, {
    method: 'POST',
  })
}
