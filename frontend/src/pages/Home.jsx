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

  const currentDrives = drives.filter((drive) => !drive.finalized)
  const finalizedDrives = drives.filter((drive) => drive.finalized)

  const modalType = modal?.type

  const selectedDrive = modal?.driveId != null
    ? drives.find((drive) => drive.id === modal.driveId)
    : null

  const currentDriveAction = admin ? 'Manage Applicants' : 'View Details'
  const currentDriveModal = admin ? 'manage' : 'apply'
  const showEmptyState = !loading && !error

  // Ignore close requests from previously dismissed modals.
  function closeModal() {
    setModal((current) => current === modal ? null : current)
  }

  return (
    <>
      {error && (
        <p className="error" role="alert">
          {error}
        </p>
      )}

      {loading && (
        <p className="muted" role="status">
          Loading drives…
        </p>
      )}

      <section className="stack" aria-labelledby="current-drives">
        <div className="spread">
          <h1 id="current-drives">Current Drives</h1>

          {admin && (
            <button
              type="button"
              className="btn btn-primary"
              onClick={() => setModal({ type: 'add' })}
            >
              Add Drive
            </button>
          )}
        </div>

        {currentDrives.length > 0 ? (
          <div className="grid">
            {currentDrives.map((drive) => (
              <DriveCard
                key={drive.id}
                drive={drive}
                action={currentDriveAction}
                onView={() =>
                  setModal({
                    type: currentDriveModal,
                    driveId: drive.id,
                  })
                }
              />
            ))}
          </div>
        ) : showEmptyState && (
          <p className="empty">No current drives.</p>
        )}
      </section>

      <section className="stack" aria-labelledby="confirmed-drives">
        <h2 id="confirmed-drives">Confirmed List</h2>

        {finalizedDrives.length > 0 ? (
          <div className="grid">
            {finalizedDrives.map((drive) => (
              <DriveCard
                key={drive.id}
                drive={drive}
                action="View Confirmed List"
                onView={() =>
                  setModal({
                    type: 'confirmed',
                    driveId: drive.id,
                  })
                }
              />
            ))}
          </div>
        ) : showEmptyState && (
          <p className="empty">
            No confirmed selections have been published yet.
          </p>
        )}
      </section>

      {modalType === 'apply' && selectedDrive && (
        <ApplicationModal
          key={selectedDrive.id}
          drive={selectedDrive}
          onClose={closeModal}
        />
      )}

      {modalType === 'confirmed' && selectedDrive && (
        <ConfirmedStudentsModal
          key={selectedDrive.id}
          drive={selectedDrive}
          onClose={closeModal}
        />
      )}

      {admin && modalType === 'manage' && selectedDrive && (
        <RegisteredStudentsModal
          key={selectedDrive.id}
          drive={selectedDrive}
          onClose={closeModal}
        />
      )}

      {admin && modalType === 'add' && (
        <AddDriveModal onClose={closeModal} />
      )}
    </>
  )
}