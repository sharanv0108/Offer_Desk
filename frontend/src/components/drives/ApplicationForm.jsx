import DialogCloseButton from '../common/DialogCloseButton.jsx'
import Field from '../common/Field.jsx'

export default function ApplicationForm({ draft, error, onBack, onSubmit }) {
  return (
    <form className="form" onSubmit={onSubmit}>
      <div className="form-row">
        <Field label="Full Name">
          <input name="fullName" autoComplete="name" defaultValue={draft.fullName} required data-dialog-focus />
        </Field>
        <Field label="Roll Number">
          <input name="rollNumber" defaultValue={draft.rollNumber} required />
        </Field>
      </div>
      <Field label="Email">
        <input name="email" type="email" autoComplete="email" defaultValue={draft.email} required />
      </Field>
      <div className="form-row">
        <Field label="Phone">
          <input name="phone" type="tel" autoComplete="tel" defaultValue={draft.phone} required />
        </Field>
        <Field label="CGPA">
          <input name="cgpa" type="number" min="0" max="10" step="0.01" defaultValue={draft.cgpa} required />
        </Field>
      </div>
      <Field label="Resume URL">
        <input name="resumeUrl" type="url" autoComplete="url" defaultValue={draft.resumeUrl} required />
      </Field>
      {error && <p className="error" role="alert">{error}</p>}
      <div className="actions">
        <button type="button" className="btn btn-secondary" onClick={(event) => onBack(event.currentTarget.form)}>
          Back
        </button>
        <DialogCloseButton>Cancel</DialogCloseButton>
        <button type="submit" className="btn btn-primary">Submit</button>
      </div>
    </form>
  )
}
