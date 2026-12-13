export const DEPARTMENTS = ['CSE', 'IT', 'ECE', 'EEE', 'Civil', 'Mech']

export function isDepartment(value) {
  return DEPARTMENTS.includes(String(value ?? '').trim())
}

export function normalizeDepartment(value) {
  const trimmed = String(value ?? '').trim()
  return isDepartment(trimmed) ? trimmed : ''
}

export function filterDepartments(values) {
  if (!Array.isArray(values)) {
    return []
  }

  return [
    ...new Set(
      values
        .map((value) => normalizeDepartment(value))
        .filter(Boolean),
    ),
  ]
}
