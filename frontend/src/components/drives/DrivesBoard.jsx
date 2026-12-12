import { useState } from 'react'

import AddDriveModal from '../admin/AddDriveModal.jsx'
import EditDriveModal from '../admin/EditDriveModal.jsx'
import RegisteredStudentsModal from '../admin/RegisteredStudentsModal.jsx'
import ApplicationModal from './ApplicationModal.jsx'
import ConfirmedStudentsModal from './ConfirmedStudentsModal.jsx'
import DriveCard from './DriveCard.jsx'
import ViewDriveModal from './ViewDriveModal.jsx'
import { useDrives } from '../../context/DrivesContext.js'

export default function DrivesBoard({ mode = 'public' }) {
  const { drives, loading, error } = useDrives()
  const [modal, setModal] = useState(null)

  const currentDrives = drives.filter((drive) => !drive.finalized)
  const finalizedDrives = drives.filter((drive) => drive.finalized)
  const showEmptyState = !loading && !error
  const modalType = modal?.type

  const selectedDrive =
    modal?.driveId != null
      ? drives.find((drive) => drive.id === modal.driveId)
      : null

  function closeModal() {
    setModal((current) => (current === modal ? null : current))
  }

  function currentDriveProps(drive) {
    if (mode === 'admin') {
      return {
        action: 'Manage Applicants',
        onView: () =>
          setModal({ type: 'manage', driveId: drive.id }),
        secondaryAction: 'Edit',
        onSecondary: () =>
          setModal({ type: 'edit', driveId: drive.id }),
      }
    }

    if (mode === 'student') {
      return {
        action: 'View Details',
        onView: () =>
          setModal({ type: 'apply', driveId: drive.id }),
      }
    }

    return {
      action: 'View Details',
      onView: () =>
        setModal({ type: 'view', driveId: drive.id }),
    }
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

          {mode === 'admin' && (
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
                {...currentDriveProps(drive)}
              />
            ))}
          </div>
        ) : (
          showEmptyState && <p className="empty">No current drives.</p>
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
        ) : (
          showEmptyState && (
            <p className="empty">
              No confirmed selections have been published yet.
            </p>
          )
        )}
      </section>

      {modalType === 'view' && selectedDrive && (
        <ViewDriveModal
          key={selectedDrive.id}
          drive={selectedDrive}
          onClose={closeModal}
        />
      )}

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

      {mode === 'admin' && modalType === 'manage' && selectedDrive && (
        <RegisteredStudentsModal
          key={selectedDrive.id}
          drive={selectedDrive}
          onClose={closeModal}
        />
      )}

      {mode === 'admin' && modalType === 'add' && (
        <AddDriveModal onClose={closeModal} />
      )}

      {mode === 'admin' && modalType === 'edit' && selectedDrive && (
        <EditDriveModal
          key={selectedDrive.id}
          drive={selectedDrive}
          onClose={closeModal}
        />
      )}
    </>
  )
}
