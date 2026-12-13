import { useEffect, useId, useRef } from 'react'

import DialogCloseButton from './DialogCloseButton.jsx'

export default function ModalShell({
  title,
  subtitle,
  wide,
  focusKey,
  busy = false,
  onClose,
  children,
}) {
  const dialogRef = useRef(null)
  const opener = useRef(null)
  const backdropPressed = useRef(false)
  const titleId = useId()

  // Open the native dialog and remember the triggering element.
  useEffect(() => {
    const dialog = dialogRef.current

    if (!dialog.open) {
      opener.current = document.activeElement
      dialog.showModal()
    }
  }, [])

  // Reset focus and scroll position when the dialog step changes.
  useEffect(() => {
    const dialog = dialogRef.current

    dialog.scrollTop = 0

    const target =
      dialog.querySelector('[data-dialog-focus]:not(:disabled)') ??
      document.getElementById(titleId)

    target?.focus({ preventScroll: true })
  }, [focusKey, titleId])

  // Restore focus to the opener or main content after dismissal.
  function handleClose() {
    const target = opener.current

    if (target?.isConnected && target !== document.body) {
      target.focus()
    } else {
      document.querySelector('main')?.focus()
    }

    onClose()
  }

  function handleCancel(event) {
    if (busy) {
      event.preventDefault()
    }
  }

  function handlePointerDown(event) {
    backdropPressed.current =
      !busy && event.target === event.currentTarget
  }

  function handleBackdropClick(event) {
    const shouldClose =
      !busy &&
      backdropPressed.current &&
      event.target === event.currentTarget

    backdropPressed.current = false

    if (shouldClose) {
      event.currentTarget.close()
    }
  }

  return (
    <dialog
      ref={dialogRef}
      className={wide ? 'modal modal-wide' : 'modal'}
      aria-labelledby={titleId}
      onClose={handleClose}
      onCancel={handleCancel}
      onPointerDown={handlePointerDown}
      onPointerCancel={() => {
        backdropPressed.current = false
      }}
      onClick={handleBackdropClick}
    >
      <div className="modal-content stack">
        <header className="modal-header spread">
          <div className="modal-heading">
            {subtitle && (
              <p className="modal-eyebrow">{subtitle}</p>
            )}

            <h2 id={titleId} tabIndex={-1}>
              {title}
            </h2>
          </div>

          <DialogCloseButton
            label="Close dialog"
            disabled={busy}
          >
            Close
          </DialogCloseButton>
        </header>

        {children}
      </div>
    </dialog>
  )
}