import { useEffect, useState } from 'react'
import AppLink from '../routes/AppLink.jsx'
import { getCurrentUser, MOCK_USERS, switchMockUser } from '../services/authService.js'

function AdminLayout({ children, pathname }) {
  const [currentUser, setCurrentUser] = useState(getCurrentUser)

  useEffect(() => {
    const onUserChanged = (event) => setCurrentUser(event.detail)
    window.addEventListener('atl-mock-user-changed', onUserChanged)
    return () => window.removeEventListener('atl-mock-user-changed', onUserChanged)
  }, [])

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
          <AppLink className={pathname.startsWith('/admin/dispatch') ? 'active' : ''} href="/admin/dispatch">Điều phối & Tài xế</AppLink>
          <AppLink className={pathname.startsWith('/admin/customers') ? 'active' : ''} href="/admin/customers">Khách hàng</AppLink>
          <AppLink href="/">Giao diện Client</AppLink>
        </nav>
        <label style={{ display: 'flex', alignItems: 'center', gap: '0.4rem', fontSize: '0.82rem' }}>
          <span className="demo-badge">{currentUser.role}</span>
          <select
            aria-label="Chuyển tài khoản giả lập"
            value={currentUser.username}
            onChange={(e) => setCurrentUser(switchMockUser(e.target.value))}
          >
            {MOCK_USERS.map((u) => (
              <option key={u.username} value={u.username}>{u.fullName} ({u.role})</option>
            ))}
          </select>
        </label>
      </header>
      <div className="admin-notice" role="note">
        Đang dùng tài khoản giả lập (Mock Auth): <strong>{currentUser.fullName}</strong> ({currentUser.role}). Chỉ dùng cho demo local Giai đoạn 1.
      </div>
      {children}
      <footer className="site-footer"><span>© ATL · Giao Hàng An Tín</span><span>Quản lý Yêu cầu, Vận đơn, Điều phối Tài xế & Khách hàng</span></footer>
    </div>
  )
}

export default AdminLayout
