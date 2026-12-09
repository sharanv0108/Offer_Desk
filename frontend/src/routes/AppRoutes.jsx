import { Route, Routes } from 'react-router-dom'
import Home from '../pages/Home.jsx'
import NotFound from '../pages/NotFound.jsx'

// All application routes are declared in one place.
function AppRoutes() {
  return (
    <Routes>
      <Route path="/" element={<Home />} />

      {/* The wildcard route catches every unknown URL. */}
      <Route path="*" element={<NotFound />} />
    </Routes>
  )
}

export default AppRoutes
