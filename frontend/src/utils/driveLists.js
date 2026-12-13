export function parseDriveLists(details) {
  const eligibleDepartments = details.eligibleDepartments
    .split(/[\n,]+/)
    .map((item) => item.trim())
    .filter(Boolean)

  const eligibilityCriteria = details.eligibilityCriteria
    .split(/\n+/)
    .map((item) => item.trim())
    .filter(Boolean)

  if (
    eligibleDepartments.length === 0 ||
    eligibleDepartments.length > 30
  ) {
    throw new Error(
      'Eligible departments must contain between 1 and 30 entries.',
    )
  }

  if (eligibleDepartments.some((item) => item.length > 100)) {
    throw new Error(
      'Each entry in eligible departments must not exceed 100 characters.',
    )
  }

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

  return { eligibleDepartments, eligibilityCriteria }
}
