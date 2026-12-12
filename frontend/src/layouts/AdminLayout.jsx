import AppLink from '../routes/AppLink.jsx'

function AdminLayout({ children, pathname }) {

  return (
    <div className="app-shell admin-shell">
      <header className="topbar">
        <AppLink className="brand" href="/admin" aria-label="ATL quản trị">
          <span className="brand-mark" aria-hidden="true">A</span>
          <span><strong>ATL</strong><small>Trung tâm vận hành</small></span>
        </AppLink>
        <nav className="site-navigation" aria-label="Điều hướng quản trị">
          <AppLink className={pathname.startsWith('/admin/requests') || pathname === '/admin' ? 'active' : ''} href="/admin/requests">Yêu cầu vận chuyển</AppLink>
          <AppLink className={pathname.startsWith('/admin/shipments') ? 'active' : ''} href="/admin/shipments">Vận đơn</AppLink>
          <AppLink className={pathname.startsWith('/admin/customers') ? 'active' : ''} href="/admin/customers">Khách hàng</AppLink>
          <AppLink href="/">Giao diện Client</AppLink>
        </nav>
        <span className="demo-badge">DEMO LOCAL</span>
      </header>
      <div className="admin-notice" role="note">Giao diện quản trị demo. API hiện chưa có đăng nhập hoặc phân quyền; chỉ dùng trong môi trường local.</div>
      {children}
      <footer className="site-footer"><span>© ATL · Giao Hàng An Tín</span><span>Quản lý yêu cầu vận chuyển và hồ sơ Customer</span></footer>
    </div>
  )
}

export default AdminLayout
