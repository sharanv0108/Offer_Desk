export function readForm(form) {
  const entries = new FormData(form).entries()

  return Object.fromEntries(
    Array.from(entries, ([name, value]) => [name, value.trim()]),
  )
}
