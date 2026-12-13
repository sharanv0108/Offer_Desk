const DIRECTORY_KEY = 'offerDeskAdminStudentDirectory'

function readDirectory() {
  try {
    const raw = localStorage.getItem(DIRECTORY_KEY)
    const data = raw == null ? {} : JSON.parse(raw)
    return data && typeof data === 'object' ? data : {}
  } catch {
    return {}
  }
}

function writeDirectory(directory) {
  localStorage.setItem(DIRECTORY_KEY, JSON.stringify(directory))
}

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

export function getStudentOverride(key) {
  return readDirectory()[key] ?? null
}

export function saveStudentOverride(key, details) {
  const directory = readDirectory()

  directory[key] = {
    studentName: String(details.studentName ?? '').trim(),
    studentId: String(details.studentId ?? '').trim(),
    registerNumber: String(details.registerNumber ?? '').trim(),
    studentEmail: String(details.studentEmail ?? '').trim(),
    department: String(details.department ?? '').trim(),
    cgpa: String(details.cgpa ?? '').trim(),
    phone: String(details.phone ?? '').trim(),
    resumeUrl: String(details.resumeUrl ?? '').trim(),
  }

  writeDirectory(directory)
  return directory[key]
}

export function mergeStudentOverride(student) {
  const key = studentKey(student)
  const override = getStudentOverride(key)

  if (!override) {
    return { ...student, key }
  }

  return {
    ...student,
    ...override,
    key,
  }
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

  return Array.from(byKey.values())
    .map(mergeStudentOverride)
    .sort((left, right) =>
      String(left.studentId).localeCompare(
        String(right.studentId),
        undefined,
        { numeric: true, sensitivity: 'base' },
      ),
    )
}
