const STUDENT_SESSION_KEY = 'offerDeskStudentSession'
const STUDENT_PROFILES_KEY = 'offerDeskStudentProfiles'

function readJson(key) {
  try {
    const raw = localStorage.getItem(key)
    return raw == null ? null : JSON.parse(raw)
  } catch {
    return null
  }
}

function writeJson(key, value) {
  localStorage.setItem(key, JSON.stringify(value))
}

export function getStudentSession() {
  const session = readJson(STUDENT_SESSION_KEY)

  if (!session?.username || typeof session.username !== 'string') {
    return null
  }

  return {
    id: session.id ?? session.username,
    username: session.username,
    role: 'STUDENT',
  }
}

export function setStudentSession(username) {
  const normalized = username.trim().toLowerCase()

  if (!normalized) {
    throw new Error('Username is required.')
  }

  const session = {
    id: normalized,
    username: normalized,
    role: 'STUDENT',
  }

  writeJson(STUDENT_SESSION_KEY, session)
  return session
}

export function clearStudentSession() {
  try {
    localStorage.removeItem(STUDENT_SESSION_KEY)
    return true
  } catch {
    return false
  }
}

export function getStudentProfile(username) {
  const profiles = readJson(STUDENT_PROFILES_KEY) ?? {}
  const key = username.trim().toLowerCase()
  const profile = profiles[key]

  if (!profile || typeof profile !== 'object') {
    return {
      studentName: '',
      studentId: '',
      registerNumber: '',
      studentEmail: '',
      department: '',
      cgpa: '',
      phone: '',
      resumeUrl: '',
    }
  }

  return {
    studentName: String(profile.studentName ?? ''),
    studentId: String(profile.studentId ?? ''),
    registerNumber: String(profile.registerNumber ?? ''),
    studentEmail: String(profile.studentEmail ?? ''),
    department: String(profile.department ?? ''),
    cgpa: profile.cgpa == null || profile.cgpa === '' ? '' : String(profile.cgpa),
    phone: String(profile.phone ?? ''),
    resumeUrl: String(profile.resumeUrl ?? ''),
  }
}

export function saveStudentProfile(username, profile) {
  const key = username.trim().toLowerCase()
  const profiles = readJson(STUDENT_PROFILES_KEY) ?? {}

  profiles[key] = {
    studentName: String(profile.studentName ?? '').trim(),
    studentId: String(profile.studentId ?? '').trim(),
    registerNumber: String(profile.registerNumber ?? '').trim(),
    studentEmail: String(profile.studentEmail ?? '').trim(),
    department: String(profile.department ?? '').trim(),
    cgpa: String(profile.cgpa ?? '').trim(),
    phone: String(profile.phone ?? '').trim(),
    resumeUrl: String(profile.resumeUrl ?? '').trim(),
  }

  writeJson(STUDENT_PROFILES_KEY, profiles)
  return profiles[key]
}
