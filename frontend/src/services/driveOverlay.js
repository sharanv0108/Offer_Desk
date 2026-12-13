const OVERLAY_KEY = 'offerDeskDriveOverlay'

function readOverlay() {
  try {
    const raw = localStorage.getItem(OVERLAY_KEY)
    const data = raw == null ? {} : JSON.parse(raw)
    return data && typeof data === 'object' ? data : {}
  } catch {
    return {}
  }
}

function writeOverlay(overlay) {
  localStorage.setItem(OVERLAY_KEY, JSON.stringify(overlay))
}

export function getDriveOverlay() {
  return readOverlay()
}

export function setDriveOverlayEntry(driveId, patch) {
  const overlay = readOverlay()
  const key = String(driveId)
  overlay[key] = {
    ...(overlay[key] ?? {}),
    ...patch,
  }
  writeOverlay(overlay)
  return overlay[key]
}

export function applyDriveOverlay(drives) {
  const overlay = readOverlay()

  return drives.map((drive) => {
    const patch = overlay[String(drive.id)]
    return patch ? { ...drive, ...patch } : drive
  })
}
