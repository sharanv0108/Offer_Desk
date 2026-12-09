import { useEffect, useId, useRef } from 'react'
import DialogCloseButton from './DialogCloseButton.jsx'

export default function ModalShell({ title, subtitle, wide, focusKey, onClose, children }) {
  const dialogRef = useRef(null)
  const opener = useRef(null)
  const backdropPressed = useRef(false)
  const titleId = useId()

  // The native dialog supplies Escape dismissal and keeps focus inside while open.
  useEffect(() => {
    const dialog = dialogRef.current
    if (!dialog.open) {
      opener.current = document.activeElement
      dialog.showModal()
    }
  }, [])

  // Move focus when the dialog step changes, such as opening the application form.
  useEffect(() => {
    const dialog = dialogRef.current
    dialog.scrollTop = 0
    const target = dialog.querySelector('[data-dialog-focus]') ?? document.getElementById(titleId)
    target.focus({ preventScroll: true })
  }, [focusKey, titleId])

  // Restore focus to the opener, or to the main content if the opener was removed.
  function handleClose() {
    const target = opener.current
    if (target?.isConnected && target !== document.body) {
      target.focus()
    } else {
      document.querySelector('main')?.focus()
    }
    onClose()
  }

  return (
    <dialog
      className={wide ? 'modal modal-wide' : 'modal'}
      ref={dialogRef}
      aria-labelledby={titleId}
      onClose={handleClose}
      onPointerDown={(event) => {
        backdropPressed.current = event.target === event.currentTarget
      }}
      onClick={(event) => {
        if (backdropPressed.current && event.target === event.currentTarget) event.currentTarget.close()
        backdropPressed.current = false
      }}
    >
      <div className="modal-content stack">
        <header className="spread">
          <div>
            <h2 id={titleId} tabIndex={-1}>{title}</h2>
            {subtitle && <p className="muted">{subtitle}</p>}
          </div>
          <DialogCloseButton label="Close dialog">Close</DialogCloseButton>
        </header>
        {children}
      </div>
    </dialog>
  )
}
