import Layout from './components/layout/Layout.jsx'
import AuthProvider from './context/AuthProvider.jsx'
import DrivesProvider from './context/DrivesProvider.jsx'
import AppRoutes from './routes/AppRoutes.jsx'

// Keep shared state above routes so each page uses the same session and drive list.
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
