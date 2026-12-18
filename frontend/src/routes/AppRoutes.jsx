import AdminLayout from '../layouts/AdminLayout.jsx'
import ClientLayout from '../layouts/ClientLayout.jsx'
import CustomersPage from '../pages/admin/CustomersPage.jsx'
import DispatchPage from '../pages/admin/DispatchPage.jsx'
import ShipmentsPage from '../pages/admin/ShipmentsPage.jsx'
import ShippingRequestsPage from '../pages/admin/ShippingRequestsPage.jsx'
import ClientShippingRequestPage from '../pages/client/ClientShippingRequestPage.jsx'
import { navigate, usePathname } from './navigation.js'

function AppRoutes() {
  const pathname = usePathname()

  if (pathname === '/') return <ClientLayout><ClientShippingRequestPage /></ClientLayout>
  if (pathname === '/admin' || pathname === '/admin/requests') {
    return <AdminLayout pathname={pathname}><ShippingRequestsPage /></AdminLayout>
  }
  if (pathname === '/admin/shipments') {
    return <AdminLayout pathname={pathname}><ShipmentsPage /></AdminLayout>
  }
  if (pathname === '/admin/dispatch') {
    return <AdminLayout pathname={pathname}><DispatchPage /></AdminLayout>
  }
  if (pathname === '/admin/customers') {
    return <AdminLayout pathname={pathname}><CustomersPage /></AdminLayout>
  }
  if (pathname.startsWith('/admin/')) {
    return <AdminLayout pathname={pathname}><main className="admin-content"><section className="admin-panel"><h1>Không tìm thấy trang quản trị</h1></section></main></AdminLayout>
  }

  return <ClientLayout><main className="page-content"><section className="admin-panel"><h1>Không tìm thấy trang</h1><button className="button button-primary" onClick={() => navigate('/')}>Về trang gửi hàng</button></section></main></ClientLayout>
}

export default AppRoutes
