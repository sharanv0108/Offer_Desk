import DrivesBoard from '../components/drives/DrivesBoard.jsx'
import { useAuth } from '../context/AuthContext.js'

export default function Drives() {
  const { isAdmin } = useAuth()

  return <DrivesBoard mode={isAdmin ? 'admin' : 'student'} />
}
