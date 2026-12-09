export function readJson(key) {
  const stored = localStorage.getItem(key)

  try {
    return JSON.parse(stored)
  } catch {
    return null
  }
}
