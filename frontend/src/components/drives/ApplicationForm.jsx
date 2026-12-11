import DialogCloseButton from '../common/DialogCloseButton.jsx'
import Field from '../common/Field.jsx'

export default function ApplicationForm({
  draft,
  departments = [],
  minimumCgpa = 0,
  error,
  submitting = false,
  onBack,
  onSubmit,
}) {
  return (
    <form
      className="form"
      onSubmit={onSubmit}
      aria-busy={submitting}
    >
      <div className="form-row">
        <Field label="Full Name">
          <input
            name="studentName"
            autoComplete="name"
            defaultValue={draft.studentName}
            maxLength={150}
            disabled={submitting}
            required
            data-dialog-focus
          />
        </Field>

        <Field label="Roll Number">
          <input
            name="studentId"
            defaultValue={draft.studentId}
            maxLength={50}
            disabled={submitting}
            required
          />
        </Field>
      </div>

      <Field label="Email">
        <input
          name="studentEmail"
          type="email"
          autoComplete="email"
          defaultValue={draft.studentEmail}
          maxLength={254}
          disabled={submitting}
          required
        />
      </Field>

      <div className="form-row">
        <Field label="Department">
          <select
            name="department"
            defaultValue={draft.department ?? ''}
            disabled={submitting}
            required
          >
            <option value="" disabled>
              Select department
            </option>

            {departments.map((department) => (
              <option key={department} value={department}>
                {department}
              </option>
            ))}
          </select>
        </Field>

        <Field label="CGPA">
          <input
            name="cgpa"
            type="number"
            min={minimumCgpa}
            max="10"
            step="0.01"
            defaultValue={draft.cgpa}
            disabled={submitting}
            required
          />
        </Field>
      </div>

      <div className="form-row">
        <Field label="Phone">
          <input
            name="phone"
            type="tel"
            autoComplete="tel"
            defaultValue={draft.phone}
            maxLength={20}
            disabled={submitting}
            required
          />
        </Field>

        <Field label="Resume URL">
          <input
            name="resumeUrl"
            type="url"
            autoComplete="url"
            defaultValue={draft.resumeUrl}
            maxLength={500}
            disabled={submitting}
            required
          />
        </Field>
      </div>

      {error && (
        <p className="error" role="alert">
          {error}
        </p>
      )}

      <div className="actions">
        <button
          type="button"
          className="btn btn-secondary"
          disabled={submitting}
          onClick={(event) => onBack(event.currentTarget.form)}
        >
          Back
        </button>

        <DialogCloseButton disabled={submitting}>
          Cancel
        </DialogCloseButton>

        <button
          type="submit"
          className="btn btn-primary"
          disabled={submitting}
        >
          {submitting ? 'Submitting…' : 'Submit'}
        </button>
      </div>
    </form>
  )
}