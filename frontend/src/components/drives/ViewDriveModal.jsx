import ModalShell from '../common/ModalShell.jsx'
import DriveDetails from './DriveDetails.jsx'

export default function ViewDriveModal({ drive, onClose }) {
  return (
    <ModalShell
      title={drive.role}
      subtitle={drive.companyName}
      wide
      onClose={onClose}
    >
      <DriveDetails drive={drive} />
    </ModalShell>
  )
}
