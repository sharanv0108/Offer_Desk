import '../../styles/footer.css'

// Footer stays at the bottom of every page.
function Footer() {
  const currentYear = new Date().getFullYear()

  return (
    <footer className="footer">
      <div className="footer__container">
        <p className="footer__text">
          &copy; {currentYear} Offer Desk. All rights reserved.
        </p>
      </div>
    </footer>
  )
}

export default Footer
