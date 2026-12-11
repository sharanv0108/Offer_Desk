const dateFormat = new Intl.DateTimeFormat('en-IN', {
  dateStyle: 'medium',
})

function toDateString(date) {
  const year = String(date.getFullYear()).padStart(4, '0')
  const month = String(date.getMonth() + 1).padStart(2, '0')
  const day = String(date.getDate()).padStart(2, '0')

  return `${year}-${month}-${day}`
}

// Parse calendar dates without converting them to UTC.
function parseDate(value) {
  if (
    typeof value !== 'string' ||
    !/^\d{4}-\d{2}-\d{2}$/.test(value)
  ) {
    return null
  }

  const date = new Date(`${value}T00:00:00`)

  if (
    Number.isNaN(date.getTime()) ||
    toDateString(date) !== value
  ) {
    return null
  }

  return date
}

export function todayDate() {
  return toDateString(new Date())
}

export function formatDate(value) {
  const date = parseDate(value)

  return date ? dateFormat.format(date) : 'Not provided'
}

// Keep applications open throughout the deadline date.
export function hasDeadlinePassed(value) {
  if (!parseDate(value)) return true

  return value < todayDate()
}