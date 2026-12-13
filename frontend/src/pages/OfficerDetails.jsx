import { useEffect, useState } from 'react'

import { useDrives } from '../context/DrivesContext.js'
import { uniqueStudents } from '../utils/students.js'

export default function OfficerDetails() {
  const { drives, getApplicants } = useDrives()

  const [rows, setRows] = useState([])
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')

  useEffect(() => {
    let active = true

    async function load() {
      setLoading(true)
      setError('')

      try {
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

        setRows(uniqueStudents(results.flat()))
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

  return (
    <section className="stack" aria-labelledby="officer-details-title">
      <div className="page-intro">
        <h1 id="officer-details-title">Student Details</h1>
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
                <th scope="col">Name</th>
                <th scope="col">Email</th>
                <th scope="col">Department</th>
                <th scope="col">CGPA</th>
                <th scope="col">Phone</th>
                <th scope="col">Resume</th>
              </tr>
            </thead>

            <tbody>
              {rows.map((row) => (
                <tr key={row.key}>
                  <td className="student-table-id">{row.studentId}</td>
                  <td className="student-table-name">{row.studentName}</td>
                  <td className="student-table-email">{row.studentEmail}</td>
                  <td>{row.department}</td>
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
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}
    </section>
  )
}
