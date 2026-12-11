export default function DialogCloseButton({ children, label, disabled = false }) {
  return (
    <button
      type="button"
      className="btn btn-secondary"
      aria-label={label}
      disabled={disabled}
      onClick={(event) => event.currentTarget.closest('dialog')?.close()}
    >
      {children}
    </button>
  )
}