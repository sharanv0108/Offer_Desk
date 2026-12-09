const dateFormat = new Intl.DateTimeFormat('en-IN', { dateStyle: 'medium' })
const timeFormat = new Intl.DateTimeFormat('en-IN', {
  dateStyle: 'medium',
  timeStyle: 'short',
})

export function formatDate(value) {
  const date = new Date(`${value}T00:00:00`)
  return Number.isNaN(date.getTime()) ? 'Not provided' : dateFormat.format(date)
}

export function formatDateTime(value) {
  const date = new Date(value)
  return !value || Number.isNaN(date.getTime()) ? 'Not provided' : timeFormat.format(date)
}

export function hasDeadlinePassed(value) {
  const endOfDay = new Date(`${value}T23:59:59.999`)
  return Date.now() > endOfDay.getTime()
}
