import { useCallback, useEffect, useState } from 'react'
import { customerService } from '../../services/customerService.js'
import { getApiErrorMessage } from '../../utils/apiErrors.js'

const emptyCustomer = { customerType: 'INDIVIDUAL', fullName: '', businessName: '', phone: '', email: '', taxCode: '' }
const emptyAddress = { recipientName: '', phone: '', province: '', district: '', ward: '', addressLine: '', addressType: 'PICKUP', isDefault: false }

function CustomersPage() {
  const [page, setPage] = useState({ content: [], number: 0, totalPages: 0, totalElements: 0 })
  const [keyword, setKeyword] = useState('')
  const [status, setStatus] = useState('')
  const [filters, setFilters] = useState({ keyword: '', status: '' })
  const [form, setForm] = useState(null)
  const [selected, setSelected] = useState(null)
  const [addresses, setAddresses] = useState([])
  const [addressForm, setAddressForm] = useState(null)
  const [error, setError] = useState('')
  const [notice, setNotice] = useState('')
  const [loading, setLoading] = useState(true)

  const load = useCallback(async (pageNumber = 0) => {
    setLoading(true)
    setError('')
    try {
      const result = await customerService.search({ page: pageNumber, size: 10, sort: 'id,desc', ...filters })
      setPage(result)
    } catch (e) {
      setError(getApiErrorMessage(e))
    } finally {
      setLoading(false)
    }
  }, [filters])

  useEffect(() => {
    let current = true
    customerService.search({ page: 0, size: 10, sort: 'id,desc', ...filters })
      .then((result) => { if (current) setPage(result) })
      .catch((e) => { if (current) setError(getApiErrorMessage(e)) })
      .finally(() => { if (current) setLoading(false) })
    return () => { current = false }
  }, [filters])

  function startEdit(customer) {
    setForm(customer ? { ...customer } : { ...emptyCustomer })
    setError('')
    setNotice('')
  }

  async function saveCustomer(event) {
    event.preventDefault()
    setLoading(true)
    setError('')
    try {
      const payload = {
        customerType: form.customerType,
        fullName: form.fullName.trim(),
        businessName: form.businessName.trim() || null,
        phone: form.phone.trim(),
        email: form.email.trim() || null,
        taxCode: form.taxCode.trim() || null,
      }
      if (form.id) await customerService.update(form.id, payload)
      else await customerService.create(payload)
      setForm(null)
      setNotice(form.id ? 'Đã cập nhật Customer.' : 'Đã tạo Customer.')
      await load(page.number)
    } catch (e) {
      setError(getApiErrorMessage(e))
    } finally {
      setLoading(false)
    }
  }

  async function toggleStatus(customer) {
    setLoading(true)
    setError('')
    try {
      await customerService.updateStatus(customer.id, customer.status === 'ACTIVE' ? 'INACTIVE' : 'ACTIVE')
      setNotice(customer.status === 'ACTIVE' ? 'Đã tạm ngưng Customer.' : 'Đã kích hoạt Customer.')
      await load(page.number)
      if (selected?.id === customer.id) setSelected(await customerService.getById(customer.id))
    } catch (e) {
      setError(getApiErrorMessage(e))
    } finally {
      setLoading(false)
    }
  }

  async function deactivate(customer) {
    if (!window.confirm(`Tạm ngưng hồ sơ ${customer.fullName}?`)) return
    setLoading(true)
    setError('')
    try {
      await customerService.deactivate(customer.id)
      setNotice('Đã tạm ngưng hồ sơ Customer.')
      setSelected(null)
      await load(page.number)
    } catch (e) {
      setError(getApiErrorMessage(e))
    } finally {
      setLoading(false)
    }
  }

  function applyFilters(event) {
    event.preventDefault()
    setLoading(true)
    setFilters({ keyword: keyword.trim(), status })
  }

  async function openDetails(customer) {
    setSelected(customer)
    setError('')
    try {
      const result = await customerService.addresses(customer.id)
      setAddresses(result)
    } catch (e) {
      setAddresses([])
      setError(getApiErrorMessage(e))
    }
  }

  async function saveAddress(event) {
    event.preventDefault()
    setLoading(true)
    setError('')
    try {
      const payload = { recipientName: addressForm.recipientName.trim(), phone: addressForm.phone.trim(), province: addressForm.province.trim(), district: addressForm.district.trim() || null, ward: addressForm.ward.trim() || null, addressLine: addressForm.addressLine.trim(), addressType: addressForm.addressType, isDefault: Boolean(addressForm.isDefault) }
      if (addressForm.id) await customerService.updateAddress(addressForm.id, payload)
      else await customerService.createAddress(selected.id, payload)
      setAddressForm(null)
      setAddresses(await customerService.addresses(selected.id))
      setNotice(addressForm.id ? 'Đã cập nhật địa chỉ.' : 'Đã thêm địa chỉ.')
    } catch (e) {
      setError(getApiErrorMessage(e))
    } finally {
      setLoading(false)
    }
  }

  async function deactivateAddress(address) {
    if (!window.confirm(`Ngưng sử dụng địa chỉ ${address.addressLine}?`)) return
    setLoading(true)
    setError('')
    try {
      await customerService.deactivateAddress(address.id)
      setAddresses(await customerService.addresses(selected.id))
      setNotice('Đã ngưng sử dụng địa chỉ.')
    } catch (e) {
      setError(getApiErrorMessage(e))
    } finally {
      setLoading(false)
    }
  }

  return (
    <main className="admin-content">
      <div className="admin-heading">
        <div><span className="card-kicker">HỒ SƠ KHÁCH HÀNG</span><h1>Customers</h1><p>Quản lý hồ sơ Customer cá nhân trong hệ thống giao nhận ATL.</p></div>
        <button className="button button-primary" onClick={() => startEdit(null)}>+ Thêm Customer</button>
      </div>

      {notice && <div className="admin-alert success" role="status">{notice}<button onClick={() => setNotice('')} aria-label="Đóng">×</button></div>}
      {error && <div className="admin-alert error" role="alert">{error}<button onClick={() => setError('')} aria-label="Đóng">×</button></div>}

      <form className="admin-filters" onSubmit={applyFilters}>
        <label>Tìm Customer<input value={keyword} onChange={(e) => setKeyword(e.target.value)} placeholder="Tên, mã hoặc số điện thoại" /></label>
        <label>Trạng thái<select value={status} onChange={(e) => setStatus(e.target.value)}><option value="">Tất cả</option><option value="ACTIVE">ACTIVE</option><option value="INACTIVE">INACTIVE</option></select></label>
        <button className="button button-secondary" type="submit">Lọc danh sách</button>
      </form>

      <section className="admin-panel">
        <div className="panel-heading"><h2>Danh sách Customer</h2><span>{page.totalElements ?? 0} hồ sơ</span></div>
        {loading && <p className="admin-muted">Đang tải dữ liệu…</p>}
        <div className="table-scroll"><table className="admin-table"><thead><tr><th>Mã</th><th>Họ tên</th><th>Điện thoại</th><th>Loại</th><th>Trạng thái</th><th>Thao tác</th></tr></thead>
          <tbody>{page.content?.map((customer) => <tr key={customer.id}>
            <td>{customer.customerCode}</td><td>{customer.fullName}</td><td>{customer.phone}</td><td>{customer.customerType}</td>
            <td><span className={`status-chip ${customer.status === 'ACTIVE' ? 'active' : 'inactive'}`}>{customer.status}</span></td>
            <td className="table-actions"><button className="text-action" onClick={() => openDetails(customer)}>Chi tiết</button><button className="text-action" onClick={() => startEdit(customer)}>Sửa</button><button className="text-action" onClick={() => toggleStatus(customer)} disabled={loading}>{customer.status === 'ACTIVE' ? 'Tạm ngưng' : 'Kích hoạt'}</button></td>
          </tr>)}</tbody>
        </table></div>
        {!loading && page.content?.length === 0 && <p className="empty-state">Chưa có Customer phù hợp.</p>}
        <div className="pagination"><button className="button button-secondary button-small" disabled={loading || page.number <= 0} onClick={() => load(page.number - 1)}>Trước</button><span>Trang {(page.number ?? 0) + 1} / {Math.max(page.totalPages ?? 0, 1)}</span><button className="button button-secondary button-small" disabled={loading || page.number + 1 >= page.totalPages} onClick={() => load(page.number + 1)}>Sau</button></div>
      </section>

      {form && <div className="modal-backdrop" role="presentation" onMouseDown={(e) => { if (e.target === e.currentTarget) setForm(null) }}><section className="admin-modal" role="dialog" aria-modal="true" aria-labelledby="customer-form-title">
        <div className="panel-heading"><h2 id="customer-form-title">{form.id ? 'Cập nhật Customer' : 'Thêm Customer'}</h2><button className="icon-button" onClick={() => setForm(null)} aria-label="Đóng">×</button></div>
        {error && <div className="admin-alert error" role="alert">{error}</div>}
        <form className="admin-form" onSubmit={saveCustomer}>
          <label>Loại Customer<select required value={form.customerType ?? 'INDIVIDUAL'} onChange={(e) => setForm({ ...form, customerType: e.target.value })}><option value="INDIVIDUAL">Cá nhân</option><option value="BUSINESS">Doanh nghiệp</option></select></label>
          <label>Họ tên<input required maxLength="150" value={form.fullName} onChange={(e) => setForm({ ...form, fullName: e.target.value })} /></label>
          <label>Số điện thoại<input required maxLength="20" pattern="[0-9+\-\s]{8,20}" value={form.phone} onChange={(e) => setForm({ ...form, phone: e.target.value })} /></label>
          <label>Email<input type="email" maxLength="150" value={form.email ?? ''} onChange={(e) => setForm({ ...form, email: e.target.value })} /></label>
          <label>Tên doanh nghiệp<input maxLength="200" value={form.businessName ?? ''} onChange={(e) => setForm({ ...form, businessName: e.target.value })} /></label>
          <label>Mã số thuế<input maxLength="50" value={form.taxCode ?? ''} onChange={(e) => setForm({ ...form, taxCode: e.target.value })} /></label>
          <div className="modal-actions"><button className="button button-secondary" type="button" onClick={() => setForm(null)}>Hủy</button><button className="button button-primary" disabled={loading}>{loading ? 'Đang lưu…' : 'Lưu Customer'}</button></div>
        </form>
      </section></div>}

      {selected && <div className="modal-backdrop" role="presentation" onMouseDown={(e) => { if (e.target === e.currentTarget) setSelected(null) }}><section className="admin-modal admin-modal-wide" role="dialog" aria-modal="true" aria-labelledby="customer-detail-title">
        <div className="panel-heading"><h2 id="customer-detail-title">Chi tiết Customer</h2><button className="icon-button" onClick={() => setSelected(null)} aria-label="Đóng">×</button></div>
        <dl className="detail-grid"><dt>Mã Customer</dt><dd>{selected.customerCode}</dd><dt>Họ tên</dt><dd>{selected.fullName}</dd><dt>Điện thoại</dt><dd>{selected.phone}</dd><dt>Email</dt><dd>{selected.email || '—'}</dd><dt>Loại</dt><dd>{selected.customerType}</dd><dt>Trạng thái</dt><dd>{selected.status}</dd><dt>Doanh nghiệp</dt><dd>{selected.businessName || '—'}</dd><dt>Mã số thuế</dt><dd>{selected.taxCode || '—'}</dd></dl>
        <div className="modal-actions"><button className="button button-secondary" onClick={() => { setSelected(null); startEdit(selected) }}>Sửa hồ sơ</button><button className="button button-secondary danger-button" onClick={() => deactivate(selected)}>Tạm ngưng hồ sơ</button></div>
        <div className="panel-heading parcel-panel-heading"><h3>Địa chỉ Customer</h3><button className="button button-secondary button-small" onClick={() => setAddressForm({ ...emptyAddress })}>+ Thêm địa chỉ</button></div>
        <div className="table-scroll"><table className="admin-table"><thead><tr><th>Người liên hệ</th><th>Địa chỉ</th><th>Loại</th><th>Mặc định</th><th>Thao tác</th></tr></thead><tbody>{addresses.map((address) => <tr key={address.id}><td>{address.recipientName}<small className="table-subtitle">{address.phone}</small></td><td>{[address.addressLine, address.ward, address.district, address.province].filter(Boolean).join(', ')}</td><td>{address.addressType}</td><td>{address.isDefault ? 'Có' : '—'}</td><td className="table-actions"><button className="text-action" onClick={() => setAddressForm({ ...address })}>Sửa</button><button className="text-action danger-text" onClick={() => deactivateAddress(address)}>Ngưng</button></td></tr>)}</tbody></table></div>
        {!addresses.length && <p className="empty-state">Chưa có địa chỉ đang hoạt động.</p>}
      </section></div>}

      {addressForm && selected && <div className="modal-backdrop"><section className="admin-modal" role="dialog" aria-modal="true" aria-labelledby="address-form-title"><div className="panel-heading"><h2 id="address-form-title">{addressForm.id ? 'Sửa địa chỉ' : 'Thêm địa chỉ'}</h2><button className="icon-button" onClick={() => setAddressForm(null)} aria-label="Đóng">×</button></div><form className="admin-form" onSubmit={saveAddress}>
        <label>Tên người liên hệ<input required maxLength="150" value={addressForm.recipientName} onChange={(e) => setAddressForm({ ...addressForm, recipientName: e.target.value })} /></label>
        <label>Số điện thoại<input required maxLength="20" pattern="[0-9+\-\s]{8,20}" value={addressForm.phone} onChange={(e) => setAddressForm({ ...addressForm, phone: e.target.value })} /></label>
        <label>Tỉnh/Thành phố<input required maxLength="100" value={addressForm.province} onChange={(e) => setAddressForm({ ...addressForm, province: e.target.value })} /></label>
        <label>Quận/Huyện<input maxLength="100" value={addressForm.district ?? ''} onChange={(e) => setAddressForm({ ...addressForm, district: e.target.value })} /></label>
        <label>Phường/Xã<input maxLength="100" value={addressForm.ward ?? ''} onChange={(e) => setAddressForm({ ...addressForm, ward: e.target.value })} /></label>
        <label>Địa chỉ chi tiết<input required maxLength="255" value={addressForm.addressLine} onChange={(e) => setAddressForm({ ...addressForm, addressLine: e.target.value })} /></label>
        <label>Loại địa chỉ<select value={addressForm.addressType ?? 'OTHER'} onChange={(e) => setAddressForm({ ...addressForm, addressType: e.target.value })}><option value="PICKUP">Lấy hàng</option><option value="RETURN">Hoàn hàng</option><option value="OTHER">Khác</option></select></label>
        <label className="checkbox-admin"><input type="checkbox" checked={Boolean(addressForm.isDefault)} onChange={(e) => setAddressForm({ ...addressForm, isDefault: e.target.checked })} /> Địa chỉ mặc định</label>
        <div className="modal-actions"><button type="button" className="button button-secondary" onClick={() => setAddressForm(null)}>Hủy</button><button className="button button-primary" disabled={loading}>Lưu địa chỉ</button></div>
      </form></section></div>}
    </main>
  )
}

export default CustomersPage
