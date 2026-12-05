import AppLink from '../routes/AppLink.jsx'

function ClientLayout({ children }) {

  return (
    <div className="app-shell">
      <header className="topbar">
        <AppLink className="brand" href="/" aria-label="ATL - Giao Hàng An Tín">
          <span className="brand-mark" aria-hidden="true">A</span>
          <span><strong>ATL</strong><small>Giao Hàng An Tín</small></span>
        </AppLink>
        <nav className="site-navigation" aria-label="Điều hướng chính">
          <AppLink href="/">Gửi hàng</AppLink>
          <AppLink href="/admin">Quản trị</AppLink>
        </nav>
        <span className="topbar-note">Dịch vụ vận chuyển nội địa</span>
      </header>
      {children}
      <footer className="site-footer">
        <span>© ATL · Giao Hàng An Tín</span>
        <span>Nền tảng vận chuyển và giao nhận nội địa</span>
      </footer>
    </div>
  )
}

export default ClientLayout
