import { useAuth } from '../context/AuthContext.js'
import OfficerDetails from './OfficerDetails.jsx'
import StudentDetails from './StudentDetails.jsx'

export default function Details() {
  const { isAdmin } = useAuth()

  return isAdmin ? <OfficerDetails /> : <StudentDetails />
}
