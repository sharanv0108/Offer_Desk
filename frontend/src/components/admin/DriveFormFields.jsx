import { todayDate } from '../../utils/date.js'
import DateField from '../common/DateField.jsx'
import Field from '../common/Field.jsx'

export default function DriveFormFields({
  defaults = {},
  submitting = false,
  allowPastDeadline = false,
}) {
  const departmentsValue = Array.isArray(defaults.eligibleDepartments)
    ? defaults.eligibleDepartments.join(', ')
    : defaults.eligibleDepartments

  const criteriaValue = Array.isArray(defaults.eligibilityCriteria)
    ? defaults.eligibilityCriteria.join('\n')
    : defaults.eligibilityCriteria

  const criteriaRows = Math.min(
    8,
    Math.max(3, String(criteriaValue ?? '').split('\n').length + 1),
  )

  return (
    <div className="drive-form-fields">
      <div className="form-row">
        <Field label="Company name">
          <input
            name="companyName"
            defaultValue={defaults.companyName}
            maxLength={150}
            disabled={submitting}
            required
            data-dialog-focus
          />
        </Field>

        <Field label="Job role">
          <input
            name="role"
            defaultValue={defaults.role}
            maxLength={120}
            disabled={submitting}
            required
          />
        </Field>
      </div>

      <Field label="Job description">
        <textarea
          name="description"
          defaultValue={defaults.description}
          rows={4}
          maxLength={3000}
          disabled={submitting}
          required
        />
      </Field>

      <div className="form-row">
        <Field label="Location">
          <input
            name="location"
            defaultValue={defaults.location}
            maxLength={150}
            disabled={submitting}
            required
          />
        </Field>

        <Field label="Salary package">
          <input
            name="salaryPackage"
            defaultValue={defaults.salaryPackage}
            placeholder="e.g. 6.5 LPA"
            maxLength={100}
            disabled={submitting}
            required
          />
        </Field>
      </div>

      <div className="form-row">
        <Field label="Application deadline">
          <DateField
            name="applicationDeadline"
            defaultValue={defaults.applicationDeadline}
            min={allowPastDeadline ? undefined : todayDate()}
            disabled={submitting}
            required
            placeholder="Select deadline"
          />
        </Field>

        <Field label="Minimum CGPA">
          <input
            name="minimumCgpa"
            type="number"
            min="0"
            max="10"
            step="0.01"
            defaultValue={defaults.minimumCgpa}
            placeholder="0.00"
            disabled={submitting}
            required
          />
        </Field>
      </div>

      <Field label="Eligible departments">
        <textarea
          name="eligibleDepartments"
          defaultValue={departmentsValue}
          rows={2}
          placeholder="Computer Science, Information Technology"
          disabled={submitting}
          required
        />
      </Field>

      <Field label="Eligibility criteria">
        <textarea
          name="eligibilityCriteria"
          defaultValue={criteriaValue}
          rows={criteriaRows}
          placeholder={'No active backlogs\nGraduating in 2027'}
          disabled={submitting}
          required
        />
      </Field>
    </div>
  )
}
