import { request } from './apiClient.js'

// Public drive endpoints
export function listPublicDrives() {
  return request('/api/companies', { auth: false })
}

export function getPublicDrive(companyId) {
  return request(`/api/companies/${companyId}`, { auth: false })
}

export function applyToDrive(companyId, application) {
  return request(`/api/companies/${companyId}/applications`, {
    method: 'POST',
    body: application,
    auth: false,
  })
}

export function finalizedApplicants(companyId) {
  return request(`/api/companies/${companyId}/finalized-applicants`, { auth: false })
}

// Admin drive endpoints
export function listAdminDrives() {
  return request('/api/admin/companies')
}

export function createDrive(drive) {
  return request('/api/admin/companies', { method: 'POST', body: drive })
}

export function listApplicants(companyId) {
  return request(`/api/admin/companies/${companyId}/applications`)
}

export function removeApplicant(companyId, applicationId) {
  return request(`/api/admin/companies/${companyId}/applications/${applicationId}`, {
    method: 'DELETE',
  })
}

export function finalizeDrive(companyId) {
  return request(`/api/admin/companies/${companyId}/finalize`, { method: 'POST' })
}
