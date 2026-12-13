export function readForm(form, { multi = [] } = {}) {
  const data = new FormData(form)
  const details = {}

  for (const [name, value] of data.entries()) {
    if (multi.includes(name)) continue
    details[name] = String(value).trim()
  }

  for (const name of multi) {
    details[name] = data
      .getAll(name)
      .map((value) => String(value).trim())
      .filter(Boolean)
  }

  return details
}
