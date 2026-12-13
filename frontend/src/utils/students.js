export function studentKey(student) {
  const email = String(student.studentEmail ?? '')
    .trim()
    .toLowerCase()

  if (email) return `email:${email}`

  const roll = String(student.studentId ?? '')
    .trim()
    .toLowerCase()

  return roll ? `roll:${roll}` : `id:${student.id}`
}

export function sortByRoll(students) {
  return [...students].sort((left, right) =>
    String(left.studentId).localeCompare(String(right.studentId), undefined, {
      numeric: true,
      sensitivity: 'base',
    }),
  )
}

/** Collapse applications into one row per unique student. */
export function uniqueStudents(applicants) {
  const byKey = new Map()

  for (const applicant of applicants) {
    const key = studentKey(applicant)
    const existing = byKey.get(key)
    const appliedAt = applicant.appliedAt
      ? new Date(applicant.appliedAt).getTime()
      : 0
    const existingApplied = existing?.appliedAt
      ? new Date(existing.appliedAt).getTime()
      : 0

    // Keep the newest application as the base profile.
    if (!existing || appliedAt >= existingApplied) {
      byKey.set(key, applicant)
    }
  }

  return sortByRoll(
    Array.from(byKey.entries()).map(([key, student]) => ({
      ...student,
      key,
    })),
  )
}
