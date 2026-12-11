import Layout from './components/layout/Layout.jsx'
import AuthProvider from './context/AuthProvider.jsx'
import DrivesProvider from './context/DrivesProvider.jsx'
import AppRoutes from './routes/AppRoutes.jsx'

// Share authentication and drive state across all pages.
export default function App() {
  return (
    <AuthProvider>
      <DrivesProvider>
        <Layout>
          <AppRoutes />
        </Layout>
      </DrivesProvider>
    </AuthProvider>
  )
}