export default function DialogCloseButton({ children, label }) {
  return (
    <button
      type="button"
      className="btn btn-secondary"
      aria-label={label}
      onClick={(event) => event.currentTarget.closest('dialog').close()}
    >
      {children}
    </button>
  )
}
