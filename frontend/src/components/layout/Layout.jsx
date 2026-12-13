import { useAuth } from '../../context/AuthContext.js'
import Navbar from './Navbar.jsx'

export default function Layout({ children }) {
  const { isAdmin, isStudent, checking } = useAuth()

  let theme = 'public'

  if (!checking && isAdmin) theme = 'admin'
  else if (!checking && isStudent) theme = 'student'

  return (
    <div className="app-shell" data-theme={theme}>
      <Navbar />
      <main className="container app-main" tabIndex={-1}>
        {children}
      </main>
    </div>
  )
}
