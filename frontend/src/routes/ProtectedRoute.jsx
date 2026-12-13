import { Navigate, useLocation } from 'react-router-dom'

import { useAuth } from '../context/AuthContext.js'

export default function ProtectedRoute({ children, roles }) {
  const { user, checking } = useAuth()
  const location = useLocation()

  if (checking) {
    return (
      <p className="muted" role="status">
        Verifying session…
      </p>
    )
  }

  if (!user) {
    return (
      <Navigate
        to="/login"
        replace
        state={{ from: location.pathname }}
      />
    )
  }

  if (roles && !roles.includes(user.role)) {
    return <Navigate to="/drives" replace />
  }

  return children
}
