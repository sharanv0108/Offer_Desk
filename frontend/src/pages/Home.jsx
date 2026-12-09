import { useState } from 'react'
import AddDriveModal from '../components/admin/AddDriveModal.jsx'
import RegisteredStudentsModal from '../components/admin/RegisteredStudentsModal.jsx'
import ApplicationModal from '../components/drives/ApplicationModal.jsx'
import ConfirmedStudentsModal from '../components/drives/ConfirmedStudentsModal.jsx'
import DriveCard from '../components/drives/DriveCard.jsx'
import { useAuth } from '../context/AuthContext.js'
import { useDrives } from '../context/DrivesContext.js'

export default function Home() {
  const { admin } = useAuth()
  const { drives, loading, error } = useDrives()
  const [modal, setModal] = useState(null)
  const current = drives.filter((drive) => !drive.confirmed)
  const confirmed = drives.filter((drive) => drive.confirmed)
  const selected = drives.find((drive) => drive.id === modal?.driveId)
  const closeModal = () => setModal(null)

  return (
    <>
      {error && <p className="error" role="alert">{error}</p>}
      {loading && <p className="muted">Loading drives…</p>}
      <section className="stack" aria-labelledby="current-drives">
        <div className="spread">
          <h1 id="current-drives">Current Drives</h1>
          {admin && (
            <button type="button" className="btn btn-primary" onClick={() => setModal({ type: 'add' })}>
              Add Drive
            </button>
          )}
        </div>
        {current.length ? (
          <div className="grid">
            {current.map((drive) => (
              <DriveCard
                key={drive.id}
                drive={drive}
                action={admin ? 'Manage Applicants' : 'View Details'}
                onView={() => setModal({ type: admin ? 'manage' : 'apply', driveId: drive.id })}
              />
            ))}
          </div>
        ) : (
          <p className="empty">No current drives.</p>
        )}
      </section>

      <section className="stack" aria-labelledby="confirmed-drives">
        <h2 id="confirmed-drives">Confirmed List</h2>
        {confirmed.length ? (
          <div className="grid">
            {confirmed.map((drive) => (
              <DriveCard
                key={drive.id}
                drive={drive}
                action="View Confirmed List"
                onView={() => setModal({ type: 'confirmed', driveId: drive.id })}
              />
            ))}
          </div>
        ) : (
          <p className="empty">No confirmed selections have been published yet.</p>
        )}
      </section>

      {selected && modal.type === 'apply' && <ApplicationModal drive={selected} onClose={closeModal} />}
      {selected && modal.type === 'confirmed' && <ConfirmedStudentsModal drive={selected} onClose={closeModal} />}
      {admin && selected && modal.type === 'manage' && (
        <RegisteredStudentsModal drive={selected} onClose={closeModal} />
      )}
      {admin && modal?.type === 'add' && <AddDriveModal onClose={closeModal} />}
    </>
  )
}
