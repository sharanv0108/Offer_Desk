import Layout from './components/layout/Layout.jsx'
import AppRoutes from './routes/AppRoutes.jsx'

// App keeps the shared layout around every page.
function App() {
  return (
    <Layout>
      <AppRoutes />
    </Layout>
  )
}

export default App
