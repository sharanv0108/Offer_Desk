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
      className="form application-form"
      onSubmit={onSubmit}
      aria-busy={submitting}
    >
      <div className="form-row">
        <Field label="Full name">
          <input
            name="studentName"
            autoComplete="name"
            defaultValue={draft.studentName}
            maxLength={150}
            readOnly
            disabled={submitting}
            required
            data-dialog-focus
          />
        </Field>

        <Field label="Email">
          <input
            name="studentEmail"
            type="email"
            autoComplete="email"
            defaultValue={draft.studentEmail}
            maxLength={254}
            readOnly
            disabled={submitting}
            required
          />
        </Field>
      </div>

      <div className="form-row">
        <Field label="Roll number">
          <input
            name="studentId"
            defaultValue={draft.studentId}
            maxLength={50}
            readOnly
            disabled={submitting}
            required
          />
        </Field>

        <Field label="Register number">
          <input
            name="registerNumber"
            defaultValue={draft.registerNumber}
            maxLength={50}
            readOnly
            disabled={submitting}
            required
          />
        </Field>
      </div>

      <div className="form-row">
        <Field label="Department">
          <select
            className="select-input"
            name="department"
            defaultValue={draft.department ?? ''}
            disabled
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

        <Field label={`CGPA (min ${Number(minimumCgpa).toFixed(2)})`}>
          <input
            name="cgpa"
            type="number"
            min={0}
            max="10"
            step="0.01"
            defaultValue={draft.cgpa}
            readOnly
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
            readOnly
            disabled={submitting}
            required
          />
        </Field>

        <Field label="Resume URL">
          <input
            name="resumeUrl"
            type="url"
            autoComplete="url"
            placeholder="https://"
            defaultValue={draft.resumeUrl}
            maxLength={500}
            readOnly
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

      <div className="application-form-actions">
        <button
          type="button"
          className="btn btn-secondary"
          disabled={submitting}
          onClick={onBack}
        >
          Back
        </button>

        <div className="application-form-actions-end">
          <DialogCloseButton disabled={submitting}>Cancel</DialogCloseButton>

          <button
            type="submit"
            className="btn btn-primary"
            disabled={submitting}
          >
            {submitting ? 'Submitting…' : 'Submit'}
          </button>
        </div>
      </div>
    </form>
  )
}
