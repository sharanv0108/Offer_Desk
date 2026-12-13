import { request } from './apiClient.js'

/** Admin student directory — requires backend endpoints listed in the stand-in removal report. */
export function listStudents() {
  return request('/api/admin/students')
}

export function createStudentAccount({ studentId, registerNumber }) {
  return request('/api/admin/students', {
    method: 'POST',
    body: { studentId, registerNumber },
  })
}

export function updateStudent(studentId, details) {
  return request(`/api/admin/students/${studentId}`, {
    method: 'PUT',
    body: details,
  })
}
