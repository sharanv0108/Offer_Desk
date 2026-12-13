import { DEPARTMENTS, isDepartment } from '../constants/departments.js'

export function parseDriveLists(details) {
  const eligibleDepartments = Array.isArray(details.eligibleDepartments)
    ? details.eligibleDepartments.map((item) => String(item).trim()).filter(Boolean)
    : String(details.eligibleDepartments ?? '')
        .split(/[\n,]+/)
        .map((item) => item.trim())
        .filter(Boolean)

  const eligibilityCriteria = String(details.eligibilityCriteria ?? '')
    .split(/\n+/)
    .map((item) => item.trim())
    .filter(Boolean)

  if (eligibleDepartments.length === 0) {
    throw new Error('Select at least one eligible department.')
  }

  if (eligibleDepartments.some((item) => !isDepartment(item))) {
    throw new Error(
      `Eligible departments must be one of: ${DEPARTMENTS.join(', ')}.`,
    )
  }

  const uniqueDepartments = [...new Set(eligibleDepartments)]

  if (
    eligibilityCriteria.length === 0 ||
    eligibilityCriteria.length > 30
  ) {
    throw new Error(
      'Eligibility criteria must contain between 1 and 30 entries.',
    )
  }

  if (eligibilityCriteria.some((item) => item.length > 300)) {
    throw new Error(
      'Each entry in eligibility criteria must not exceed 300 characters.',
    )
  }

  return {
    eligibleDepartments: uniqueDepartments,
    eligibilityCriteria,
  }
}
