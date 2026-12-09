import Footer from './Footer.jsx'
import Navbar from './Navbar.jsx'

// Layout gives every page the same header, content area, and footer.
function Layout({ children }) {
  return (
    <div className="layout">
      <Navbar />
      <main className="layout__main">{children}</main>
      <Footer />
    </div>
  )
}

export default Layout
