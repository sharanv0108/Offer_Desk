import { hasDeadlinePassed } from './date.js'

const LABELS = {
  confirmed: 'Confirmed',
  closed: 'Closed',
  open: 'Open',
}

const CLASSES = {
  confirmed: 'badge badge-confirmed',
  closed: 'badge badge-closed',
  open: 'badge',
}

export function driveStatus(drive) {
  if (drive.finalized) return 'confirmed'
  if (hasDeadlinePassed(drive.applicationDeadline)) return 'closed'
  return 'open'
}

export function driveStatusLabel(drive) {
  return LABELS[driveStatus(drive)]
}

export function driveStatusClass(drive) {
  return CLASSES[driveStatus(drive)]
}
