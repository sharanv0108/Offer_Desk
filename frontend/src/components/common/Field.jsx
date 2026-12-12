import { Children, cloneElement, isValidElement, useId } from 'react'

export default function Field({ label, children }) {
  const generatedId = useId()
  const child = Children.only(children)
  const controlId = isValidElement(child)
    ? (child.props.id ?? generatedId)
    : generatedId

  return (
    <div className="field">
      <label htmlFor={controlId}>{label}</label>
      {isValidElement(child)
        ? cloneElement(child, { id: controlId })
        : children}
    </div>
  )
}
