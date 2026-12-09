import { seedDrives } from '../data/drives.js'
import { hasDeadlinePassed } from '../utils/date.js'
import { readJson } from '../utils/storage.js'

const STORAGE_KEY = 'offerDeskDrives'
const STORAGE_VERSION = 2

// Keep existing saved drives and metadata. Sample records are for first use.
function readRecord() {
  const stored = readJson(STORAGE_KEY)
  if (Array.isArray(stored?.drives)) return stored

  return {
    version: STORAGE_VERSION,
    drives: Array.isArray(stored) ? stored : seedDrives,
  }
}

export function getDrives() {
  try {
    return readRecord().drives
  } catch {
    return seedDrives
  }
}

function saveChange(change) {
  try {
    // Read again before writing so the operation sees the latest saved list.
    const record = readRecord()
    const result = change(record.drives)
    if (!result.ok) return result

    // Save first so React state can change only after persistence succeeds.
    // React state updates only after the browser accepts the saved change.
    localStorage.setItem(STORAGE_KEY, JSON.stringify({ ...record, drives: result.drives }))
    return result
  } catch {
    return { ok: false, error: 'Changes could not be saved in this browser. Please try again.' }
  }
}

function changeDrive(id, change) {
  return saveChange((drives) => {
    const drive = drives.find((item) => item.id === id)
    if (!drive) return { ok: false, error: 'This drive is no longer available.' }

    const result = change(drive)
    if (!result.ok) return result

    return {
      ok: true,
      drives: drives.map((item) => (item.id === id ? result.drive : item)),
    }
  })
}

export function addDrive(details) {
  if (Object.values(details).some((value) => !value)) {
    return { ok: false, error: 'Enter a value for every drive field.' }
  }

  return saveChange((drives) => ({
    ok: true,
    drives: [...drives, { ...details, id: crypto.randomUUID(), students: [], confirmed: false }],
  }))
}

export function registerStudent(driveId, student) {
  return changeDrive(driveId, (drive) => {
    if (drive.confirmed) {
      return { ok: false, error: 'The final list has already been confirmed for this drive.' }
    }
    if (hasDeadlinePassed(drive.applyBy)) {
      return { ok: false, error: 'The application deadline has passed for this drive.' }
    }
    if (Object.values(student).some((value) => !value)) {
      return { ok: false, error: 'Enter a value for every application field.' }
    }

    const email = student.email.toLowerCase()
    if (drive.students.some((existing) => existing.email?.trim().toLowerCase() === email)) {
      return { ok: false, error: 'This email is already registered for this drive.' }
    }

    const application = {
      ...student,
      id: crypto.randomUUID(),
      appliedAt: new Date().toISOString(),
    }
    return { ok: true, drive: { ...drive, students: [...drive.students, application] } }
  })
}

export function removeStudent(driveId, studentId) {
  return changeDrive(driveId, (drive) => {
    if (drive.confirmed) {
      return { ok: false, error: 'Applicants cannot be removed from a confirmed drive.' }
    }

    const students = drive.students.filter((student) => student.id !== studentId)
    if (students.length === drive.students.length) {
      return { ok: false, error: 'This applicant is no longer on the list.' }
    }
    return { ok: true, drive: { ...drive, students } }
  })
}

export function confirmDrive(driveId) {
  return changeDrive(driveId, (drive) => {
    if (drive.confirmed) {
      return { ok: false, error: 'The final list has already been confirmed for this drive.' }
    }
    if (!hasDeadlinePassed(drive.applyBy)) {
      return { ok: false, error: 'The final list can only be confirmed after the deadline.' }
    }
    if (drive.students.length === 0) {
      return { ok: false, error: 'At least one applicant is required to confirm the final list.' }
    }
    return { ok: true, drive: { ...drive, confirmed: true } }
  })
}
