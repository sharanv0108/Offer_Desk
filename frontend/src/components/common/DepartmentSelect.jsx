import { DEPARTMENTS, normalizeDepartment } from '../../constants/departments.js'

export default function DepartmentSelect({
  id,
  name = 'department',
  defaultValue = '',
  options = DEPARTMENTS,
  disabled = false,
  required = true,
  ...rest
}) {
  const allowed = options.filter((department) =>
    DEPARTMENTS.includes(department),
  )
  const initial = normalizeDepartment(defaultValue)
  const value = allowed.includes(initial) ? initial : ''

  return (
    <select
      {...rest}
      id={id}
      className="select-input"
      name={name}
      defaultValue={value}
      disabled={disabled}
      required={required}
    >
      <option value="" disabled>
        Select department
      </option>

      {allowed.map((department) => (
        <option key={department} value={department}>
          {department}
        </option>
      ))}
    </select>
  )
}
