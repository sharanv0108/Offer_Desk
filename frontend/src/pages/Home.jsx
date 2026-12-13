import { Navigate } from 'react-router-dom'

import DrivesBoard from '../components/drives/DrivesBoard.jsx'
import { useAuth } from '../context/AuthContext.js'

export default function Home() {
  const { user, checking } = useAuth()

  if (checking) {
    return (
      <p className="muted" role="status">
        Verifying session…
      </p>
    )
  }

  if (user) {
    return <Navigate to="/drives" replace />
  }

  return <DrivesBoard mode="public" />
}
