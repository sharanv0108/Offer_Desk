const dateFormat = new Intl.DateTimeFormat('en-IN', {
  dateStyle: 'medium',
})

const monthTitleFormat = new Intl.DateTimeFormat('en-IN', {
  month: 'long',
  year: 'numeric',
})

export function toDateString(date) {
  const year = String(date.getFullYear()).padStart(4, '0')
  const month = String(date.getMonth() + 1).padStart(2, '0')
  const day = String(date.getDate()).padStart(2, '0')

  return `${year}-${month}-${day}`
}

// Parse calendar dates without converting them to UTC.
export function parseDate(value) {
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

export function formatMonthTitle(year, monthIndex) {
  return monthTitleFormat.format(new Date(year, monthIndex, 1))
}

// Monday-first month grid for calendar pickers.
export function getMonthGrid(year, monthIndex) {
  const first = new Date(year, monthIndex, 1)
  const startOffset = (first.getDay() + 6) % 7
  const daysInMonth = new Date(year, monthIndex + 1, 0).getDate()
  const cells = []

  for (let index = 0; index < 42; index += 1) {
    const day = index - startOffset + 1
    const inMonth = day >= 1 && day <= daysInMonth
    const date = new Date(year, monthIndex, inMonth ? day : 1)

    if (!inMonth) {
      const overflow = new Date(year, monthIndex, day)
      cells.push({
        key: toDateString(overflow),
        value: toDateString(overflow),
        day: overflow.getDate(),
        inMonth: false,
      })
      continue
    }

    cells.push({
      key: toDateString(date),
      value: toDateString(date),
      day,
      inMonth: true,
    })
  }

  return cells
}

// Keep applications open throughout the deadline date.
export function hasDeadlinePassed(value) {
  if (!parseDate(value)) return true

  return value < todayDate()
}