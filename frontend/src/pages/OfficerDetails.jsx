import { useEffect, useState } from 'react'

import AddStudentModal from '../components/admin/AddStudentModal.jsx'
import EditStudentModal from '../components/admin/EditStudentModal.jsx'
import { useDrives } from '../context/DrivesContext.js'
import * as adminStudentsApi from '../services/adminStudentsApi.js'
import { studentKey, uniqueStudents } from '../utils/students.js'

function normalizeDirectoryRow(row) {
  return {
    ...row,
    key: row.key || row.directoryId || row.id || studentKey(row),
    directoryId: row.directoryId ?? row.id ?? null,
    registerNumber: row.registerNumber ?? '',
  }
}

export default function OfficerDetails() {
  const { drives, getApplicants } = useDrives()

  const [rows, setRows] = useState([])
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')
  const [editing, setEditing] = useState(null)
  const [adding, setAdding] = useState(false)

  useEffect(() => {
    let active = true

    async function load() {
      setLoading(true)
      setError('')

      try {
        try {
          const directory = await adminStudentsApi.listStudents()
          if (!active) return
          setRows(
            (Array.isArray(directory) ? directory : []).map(normalizeDirectoryRow),
          )
          return
        } catch {
          // Fall back to applicants until the admin directory API exists.
        }

        const results = await Promise.all(
          drives.map(async (drive) => {
            try {
              return await getApplicants(drive.id)
            } catch (error) {
              throw new Error(
                error?.message ||
                  `Unable to load applicants for ${drive.companyName}.`,
                { cause: error },
              )
            }
          }),
        )

        if (!active) return

        setRows(uniqueStudents(results.flat()).map(normalizeDirectoryRow))
      } catch (error) {
        if (!active) return
        setRows([])
        setError(error?.message || 'Unable to load student details.')
      } finally {
        if (active) setLoading(false)
      }
    }

    load()

    return () => {
      active = false
    }
  }, [drives, getApplicants])

  function handleSaved(updated) {
    setRows((current) =>
      current
        .map((row) => (row.key === updated.key ? { ...row, ...updated } : row))
        .sort((left, right) =>
          String(left.studentId).localeCompare(
            String(right.studentId),
            undefined,
            { numeric: true, sensitivity: 'base' },
          ),
        ),
    )
  }

  function handleAdded(created) {
    const row = normalizeDirectoryRow(created)
    setRows((current) =>
      [...current.filter((item) => item.key !== row.key), row].sort(
        (left, right) =>
          String(left.studentId).localeCompare(
            String(right.studentId),
            undefined,
            { numeric: true, sensitivity: 'base' },
          ),
      ),
    )
  }

  return (
    <section className="stack" aria-labelledby="officer-details-title">
      <div className="page-intro page-intro-actions">
        <h1 id="officer-details-title">Student Details</h1>

        <button
          type="button"
          className="btn btn-primary"
          onClick={() => setAdding(true)}
        >
          Add Student
        </button>
      </div>

      {error && (
        <p className="error" role="alert">
          {error}
        </p>
      )}

      {loading ? (
        <p className="muted" role="status">
          Loading students…
        </p>
      ) : rows.length === 0 ? (
        <p className="empty">No student records yet.</p>
      ) : (
        <div className="student-table-scroll student-directory">
          <table
            className="student-table"
            aria-label="Unique student details"
          >
            <thead>
              <tr>
                <th scope="col">Roll Number</th>
                <th scope="col">Register Number</th>
                <th scope="col">Name</th>
                <th scope="col">Email</th>
                <th scope="col">Department</th>
                <th scope="col">CGPA</th>
                <th scope="col">Phone</th>
                <th scope="col">Resume</th>
                <th scope="col">
                  <span className="visually-hidden">Action</span>
                </th>
              </tr>
            </thead>

            <tbody>
              {rows.map((row) => (
                <tr key={row.key}>
                  <td className="student-table-id">{row.studentId}</td>
                  <td className="student-table-muted">
                    {row.registerNumber || '—'}
                  </td>
                  <td className="student-table-name">
                    {row.studentName || (
                      <span className="student-table-muted">Pending</span>
                    )}
                  </td>
                  <td className="student-table-email">
                    {row.studentEmail || '—'}
                  </td>
                  <td>{row.department || '—'}</td>
                  <td className="student-table-cgpa">
                    {row.cgpa ?? '—'}
                  </td>
                  <td className="student-table-phone">
                    {row.phone || '—'}
                  </td>
                  <td className="student-table-resume">
                    {row.resumeUrl ? (
                      <a
                        href={row.resumeUrl}
                        target="_blank"
                        rel="noreferrer"
                      >
                        Open
                      </a>
                    ) : (
                      <span className="student-table-muted">—</span>
                    )}
                  </td>
                  <td className="student-table-action">
                    <button
                      type="button"
                      className="student-table-edit"
                      aria-label={`Edit ${row.studentName || row.studentId}`}
                      onClick={() => setEditing(row)}
                    >
                      Edit
                    </button>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}

      {adding && (
        <AddStudentModal
          onClose={() => setAdding(false)}
          onAdded={handleAdded}
        />
      )}

      {editing && (
        <EditStudentModal
          key={editing.key}
          student={editing}
          onClose={() => setEditing(null)}
          onSaved={handleSaved}
        />
      )}
    </section>
  )
}
