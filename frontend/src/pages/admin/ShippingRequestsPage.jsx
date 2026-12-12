import { useCallback, useEffect, useState } from 'react'
import { shippingRequestService } from '../../services/shippingRequestService.js'
import { getApiErrorMessage } from '../../utils/apiErrors.js'
import ShippingRequestForm from '../../components/ShippingRequestForm.jsx'

const statuses = ['DRAFT', 'SUBMITTED', 'UNDER_REVIEW', 'ACCEPTED', 'REJECTED', 'CANCELLED']
const emptyParcel = { description: '', quantity: '1', weightGram: '', lengthCm: '', widthCm: '', heightCm: '' }

function ShippingRequestsPage() {
  const [page, setPage] = useState({ content: [], number: 0, totalPages: 0, totalElements: 0 })
  const [filters, setFilters] = useState({ customerId: '', status: '' })
  const [appliedFilters, setAppliedFilters] = useState({})
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')
  const [notice, setNotice] = useState('')
  const [creating, setCreating] = useState(false)
  const [createError, setCreateError] = useState(null)
  const [selected, setSelected] = useState(null)
  const [editing, setEditing] = useState(null)
  const [parcelForm, setParcelForm] = useState(null)

  const load = useCallback(async (pageNumber = 0) => {
    setLoading(true)
    setError('')
    try {
      const params = { page: pageNumber, size: 10, sort: 'createdAt,desc', ...appliedFilters }
      const result = await shippingRequestService.search(params)
      setPage(result)
    } catch (e) {
      setError(getApiErrorMessage(e))
    } finally {
      setLoading(false)
    }
  }, [appliedFilters])

  useEffect(() => {
    let current = true
    const params = { page: 0, size: 10, sort: 'createdAt,desc', ...appliedFilters }
    shippingRequestService.search(params)
      .then((result) => { if (current) setPage(result) })
      .catch((e) => { if (current) setError(getApiErrorMessage(e)) })
      .finally(() => { if (current) setLoading(false) })
    return () => { current = false }
  }, [appliedFilters])

  async function refreshSelected(id) {
      const result = await shippingRequestService.getById(id)
    setSelected(result)
  }

  async function createRequest(payload) {
    setLoading(true)
    setCreateError(null)
    try {
      await shippingRequestService.create(payload)
      setCreating(false)
      setNotice('Đã tạo Shipping Request.')
      await load(0)
    } catch (e) {
      setCreateError({ message: getApiErrorMessage(e), fieldErrors: e?.response?.data?.fieldErrors ?? {} })
    } finally {
      setLoading(false)
    }
  }

  async function performAction(label, action) {
    if (!selected) return
    setLoading(true)
    setError('')
    try {
      await action(selected.id)
      await refreshSelected(selected.id)
      await load(page.number)
      setNotice(label)
    } catch (e) {
      setError(getApiErrorMessage(e))
    } finally {
      setLoading(false)
    }
  }

  async function rejectSelected() {
    const reason = window.prompt('Nhập lý do từ chối (bắt buộc):')
    if (reason == null) return
    if (!reason.trim()) {
      setError('Lý do từ chối không được để trống.')
      return
    }
    await performAction('Đã từ chối yêu cầu.', (id) => shippingRequestService.reject(id, reason.trim()))
  }

  function beginEdit(request) {
    setEditing({
      id: request.id,
      senderName: request.senderName ?? '', senderPhone: request.senderPhone ?? '', senderAddress: request.senderAddress ?? '',
      receiverName: request.receiverName ?? '', receiverPhone: request.receiverPhone ?? '', receiverAddress: request.receiverAddress ?? '',
      note: request.note ?? '', declaredValue: request.declaredValue ?? 0, codAmount: request.codAmount ?? 0,
      estimatedFee: request.estimatedFee ?? 0,
    })
  }

  async function saveRequest(event) {
    event.preventDefault()
    setLoading(true)
    setError('')
    try {
      const { id, ...form } = editing
      const numericFields = ['declaredValue', 'codAmount', 'estimatedFee']
      const payload = { ...form }
      numericFields.forEach((field) => { payload[field] = payload[field] === '' ? null : Number(payload[field]) })
      await shippingRequestService.update(id, payload)
      setEditing(null)
      await refreshSelected(id)
      await load(page.number)
      setNotice('Đã cập nhật yêu cầu.')
    } catch (e) {
      setError(getApiErrorMessage(e))
    } finally {
      setLoading(false)
    }
  }

  async function saveParcel(event) {
    event.preventDefault()
    if (!selected) return
    setLoading(true)
    setError('')
    try {
      const payload = {
        description: parcelForm.description.trim(), quantity: Number(parcelForm.quantity),
        weightGram: parcelForm.weightGram === '' ? null : Number(parcelForm.weightGram),
        lengthCm: parcelForm.lengthCm === '' ? null : Number(parcelForm.lengthCm),
        widthCm: parcelForm.widthCm === '' ? null : Number(parcelForm.widthCm),
        heightCm: parcelForm.heightCm === '' ? null : Number(parcelForm.heightCm),
      }
      if (parcelForm.id) await shippingRequestService.updateParcel(parcelForm.id, payload)
      else await shippingRequestService.addParcel(selected.id, payload)
      setParcelForm(null)
      await refreshSelected(selected.id)
      await load(page.number)
      setNotice(parcelForm.id ? 'Đã cập nhật kiện.' : 'Đã thêm kiện.')
    } catch (e) {
      setError(getApiErrorMessage(e))
    } finally {
      setLoading(false)
    }
  }

  async function removeParcel(parcel) {
    if (!window.confirm(`Xóa kiện “${parcel.description}”?`)) return
    setLoading(true)
    setError('')
    try {
      await shippingRequestService.deleteParcel(parcel.id)
      await refreshSelected(selected.id)
      await load(page.number)
      setNotice('Đã xóa kiện.')
    } catch (e) {
      setError(getApiErrorMessage(e))
    } finally {
      setLoading(false)
    }
  }

  const canEdit = selected && ['DRAFT', 'SUBMITTED'].includes(selected.status)

  return (
    <main className="admin-content">
      <div className="admin-heading">
        <div><span className="card-kicker">ĐIỀU HÀNH VẬN CHUYỂN</span><h1>Shipping Requests</h1><p>Tiếp nhận, xem chi tiết và xử lý yêu cầu gửi hàng trước khi tạo Shipment.</p></div>
        <button className="button button-primary" onClick={() => { setCreating(true); setCreateError(null) }}>+ Tạo yêu cầu</button>
      </div>
      <div className="admin-alert info" role="note">Đây là Shipping Request. Shipment và mã theo dõi chỉ phát sinh ở quy trình xử lý sau.</div>
      {notice && <div className="admin-alert success" role="status">{notice}<button onClick={() => setNotice('')} aria-label="Đóng">×</button></div>}
      {error && <div className="admin-alert error" role="alert">{error}<button onClick={() => setError('')} aria-label="Đóng">×</button></div>}

      <form className="admin-filters" onSubmit={(event) => { event.preventDefault(); setLoading(true); setAppliedFilters({ ...(filters.customerId ? { customerId: filters.customerId } : {}), ...(filters.status ? { status: filters.status } : {}) }) }}>
        <label>Customer ID<input type="number" min="1" value={filters.customerId} onChange={(e) => setFilters({ ...filters, customerId: e.target.value })} placeholder="Tất cả" /></label>
        <label>Trạng thái<select value={filters.status} onChange={(e) => setFilters({ ...filters, status: e.target.value })}><option value="">Tất cả</option>{statuses.map((s) => <option key={s}>{s}</option>)}</select></label>
        <button className="button button-secondary" type="submit">Lọc danh sách</button>
      </form>

      <section className="admin-panel">
        <div className="panel-heading"><h2>Danh sách yêu cầu</h2><span>{page.totalElements ?? 0} yêu cầu</span></div>
        {loading && <p className="admin-muted">Đang tải dữ liệu…</p>}
        <div className="table-scroll"><table className="admin-table"><thead><tr><th>Mã yêu cầu</th><th>Người gửi</th><th>Người nhận</th><th>Trạng thái</th><th>Ngày tạo</th><th>Thao tác</th></tr></thead><tbody>
          {page.content?.map((request) => <tr key={request.id}><td><strong>{request.requestCode}</strong><small className="table-subtitle">ID {request.id} · Customer {request.customerId}</small></td><td>{request.senderName}<small className="table-subtitle">{request.senderPhone}</small></td><td>{request.receiverName}<small className="table-subtitle">{request.receiverPhone}</small></td><td><span className="status-chip">{request.status}</span></td><td>{request.createdAt ? new Date(request.createdAt).toLocaleDateString('vi-VN') : '—'}</td><td><button className="text-action" onClick={async () => { try { await refreshSelected(request.id) } catch (e) { setError(getApiErrorMessage(e)) } }}>Chi tiết</button></td></tr>)}
        </tbody></table></div>
        {!loading && page.content?.length === 0 && <p className="empty-state">Chưa có yêu cầu phù hợp.</p>}
        <div className="pagination"><button className="button button-secondary button-small" disabled={loading || page.number <= 0} onClick={() => load(page.number - 1)}>Trước</button><span>Trang {(page.number ?? 0) + 1} / {Math.max(page.totalPages ?? 0, 1)}</span><button className="button button-secondary button-small" disabled={loading || page.number + 1 >= page.totalPages} onClick={() => load(page.number + 1)}>Sau</button></div>
      </section>

      {creating && <div className="modal-backdrop"><section className="admin-modal admin-modal-wide" role="dialog" aria-modal="true" aria-labelledby="create-request-title"><div className="panel-heading"><h2 id="create-request-title">Tạo Shipping Request</h2><button className="icon-button" onClick={() => setCreating(false)} aria-label="Đóng">×</button></div>{createError && <div className="admin-alert error" role="alert">{createError.message}</div>}<ShippingRequestForm isSubmitting={loading} serverFieldErrors={createError?.fieldErrors ?? {}} onClearServerErrors={() => setCreateError(null)} onSubmit={createRequest} /><div className="modal-actions"><button className="button button-secondary" onClick={() => setCreating(false)}>Đóng</button></div></section></div>}

      {selected && <div className="modal-backdrop" role="presentation" onMouseDown={(e) => { if (e.target === e.currentTarget) setSelected(null) }}><section className="admin-modal admin-modal-wide" role="dialog" aria-modal="true" aria-labelledby="request-detail-title">
        <div className="panel-heading"><div><span className="card-kicker">CHI TIẾT YÊU CẦU</span><h2 id="request-detail-title">{selected.requestCode}</h2></div><button className="icon-button" onClick={() => setSelected(null)} aria-label="Đóng">×</button></div>
        <dl className="detail-grid"><dt>ID Customer</dt><dd>{selected.customerId}</dd><dt>Trạng thái</dt><dd><span className="status-chip">{selected.status}</span></dd><dt>Người gửi</dt><dd>{selected.senderName} · {selected.senderPhone}<br />{selected.senderAddress}</dd><dt>Người nhận</dt><dd>{selected.receiverName} · {selected.receiverPhone}<br />{selected.receiverAddress}</dd><dt>COD</dt><dd>{Number(selected.codAmount ?? 0).toLocaleString('vi-VN')} ₫</dd><dt>Phí dự kiến</dt><dd>{Number(selected.estimatedFee ?? 0).toLocaleString('vi-VN')} ₫</dd><dt>Ghi chú</dt><dd>{selected.note || '—'}</dd>{selected.rejectionReason && <><dt>Lý do từ chối</dt><dd>{selected.rejectionReason}</dd></>}</dl>
        {selected.status === 'ACCEPTED' && (
          <div className="admin-alert info" role="status">
            <span>
              {selected.shipmentId
                ? `Shipment đã tạo: ${selected.shipmentId}`
                : 'Shipment đang được tạo bất đồng bộ qua RabbitMQ. Nhấn làm mới để kiểm tra kết quả.'}
            </span>
            <button
              className="text-action"
              type="button"
              onClick={async () => {
                try {
                  await refreshSelected(selected.id)
                } catch (e) {
                  setError(getApiErrorMessage(e))
                }
              }}
            >
              Làm mới
            </button>
          </div>
        )}
        <div className="request-actions">
          {canEdit && <button className="button button-secondary" onClick={() => beginEdit(selected)}>Sửa thông tin</button>}
          {selected.status === 'DRAFT' && <button className="button button-secondary danger-button" disabled={loading} onClick={() => window.confirm('Xóa vĩnh viễn bản nháp này và các kiện dự kiến?') && performAction('Đã xóa bản nháp.', shippingRequestService.deleteDraft)}>Xóa bản nháp</button>}
          {selected.status === 'DRAFT' && <button className="button button-secondary" disabled={loading} onClick={() => performAction('Đã gửi yêu cầu vào quy trình xử lý.', shippingRequestService.submit)}>Gửi duyệt</button>}
          {['SUBMITTED', 'UNDER_REVIEW'].includes(selected.status) && <><button className="button button-primary" disabled={loading} onClick={() => performAction('Đã chấp nhận yêu cầu.', shippingRequestService.accept)}>Chấp nhận</button><button className="button button-secondary danger-button" disabled={loading} onClick={rejectSelected}>Từ chối</button></>}
          {!['ACCEPTED', 'REJECTED', 'CANCELLED'].includes(selected.status) && <button className="button button-secondary danger-button" disabled={loading} onClick={() => window.confirm('Hủy Shipping Request này?') && performAction('Đã hủy yêu cầu.', shippingRequestService.cancel)}>Hủy yêu cầu</button>}
        </div>
        <div className="panel-heading parcel-panel-heading"><h3>Kiện dự kiến</h3>{canEdit && <button className="button button-secondary button-small" onClick={() => setParcelForm({ ...emptyParcel })}>+ Thêm kiện</button>}</div>
        <div className="table-scroll"><table className="admin-table"><thead><tr><th>Mô tả</th><th>Số lượng</th><th>Khối lượng</th><th>Kích thước (cm)</th><th>Thao tác</th></tr></thead><tbody>
          {selected.parcels?.map((parcel) => <tr key={parcel.id}><td>{parcel.description}</td><td>{parcel.quantity}</td><td>{parcel.weightGram ? `${parcel.weightGram} g` : '—'}</td><td>{[parcel.lengthCm, parcel.widthCm, parcel.heightCm].filter((v) => v != null).join(' × ') || '—'}</td><td className="table-actions">{canEdit && <><button className="text-action" onClick={() => setParcelForm({ id: parcel.id, description: parcel.description, quantity: String(parcel.quantity), weightGram: parcel.weightGram ?? '', lengthCm: parcel.lengthCm ?? '', widthCm: parcel.widthCm ?? '', heightCm: parcel.heightCm ?? '' })}>Sửa</button><button className="text-action danger-text" disabled={loading} onClick={() => removeParcel(parcel)}>Xóa kiện</button></>}</td></tr>)}
        </tbody></table></div>
        {(!selected.parcels || selected.parcels.length === 0) && <p className="empty-state">Chưa có thông tin kiện.</p>}
      </section></div>}

      {editing && <div className="modal-backdrop"><section className="admin-modal admin-modal-wide" role="dialog" aria-modal="true" aria-labelledby="edit-request-title"><div className="panel-heading"><h2 id="edit-request-title">Sửa Shipping Request</h2><button className="icon-button" onClick={() => setEditing(null)} aria-label="Đóng">×</button></div><form className="admin-form two-column" onSubmit={saveRequest}>
        {[
          ['senderName', 'Tên người gửi', 'text'], ['senderPhone', 'Điện thoại người gửi', 'tel'], ['senderAddress', 'Địa chỉ lấy hàng', 'text'],
          ['receiverName', 'Tên người nhận', 'text'], ['receiverPhone', 'Điện thoại người nhận', 'tel'], ['receiverAddress', 'Địa chỉ giao hàng', 'text'],
          ['declaredValue', 'Giá trị khai báo', 'number'], ['codAmount', 'COD', 'number'], ['estimatedFee', 'Phí dự kiến', 'number'],
        ].map(([key, label, type]) => <label key={key}>{label}<input required={!['declaredValue', 'codAmount', 'estimatedFee'].includes(key)} type={type} min={type === 'number' ? '0' : undefined} value={editing[key]} onChange={(e) => setEditing({ ...editing, [key]: e.target.value })} /></label>)}
        <label className="full-width">Ghi chú<textarea maxLength="500" value={editing.note} onChange={(e) => setEditing({ ...editing, note: e.target.value })} /></label>
        <div className="modal-actions full-width"><button type="button" className="button button-secondary" onClick={() => setEditing(null)}>Hủy</button><button className="button button-primary" disabled={loading}>{loading ? 'Đang lưu…' : 'Lưu thay đổi'}</button></div>
      </form></section></div>}

      {parcelForm && <div className="modal-backdrop"><section className="admin-modal" role="dialog" aria-modal="true" aria-labelledby="parcel-form-title"><div className="panel-heading"><h2 id="parcel-form-title">{parcelForm.id ? 'Sửa kiện' : 'Thêm kiện'}</h2><button className="icon-button" onClick={() => setParcelForm(null)} aria-label="Đóng">×</button></div><form className="admin-form" onSubmit={saveParcel}>
        <label>Mô tả kiện<input required maxLength="255" value={parcelForm.description} onChange={(e) => setParcelForm({ ...parcelForm, description: e.target.value })} /></label>
        <label>Số lượng<input required type="number" min="1" step="1" value={parcelForm.quantity} onChange={(e) => setParcelForm({ ...parcelForm, quantity: e.target.value })} /></label>
        <label>Khối lượng (gram)<input type="number" min="1" step="1" value={parcelForm.weightGram} onChange={(e) => setParcelForm({ ...parcelForm, weightGram: e.target.value })} /></label>
        <div className="admin-form three-column">{[['lengthCm','Dài'],['widthCm','Rộng'],['heightCm','Cao']].map(([key,label]) => <label key={key}>{label} (cm)<input type="number" min="0.01" step="0.01" value={parcelForm[key]} onChange={(e) => setParcelForm({ ...parcelForm, [key]: e.target.value })} /></label>)}</div>
        <div className="modal-actions"><button type="button" className="button button-secondary" onClick={() => setParcelForm(null)}>Hủy</button><button className="button button-primary" disabled={loading}>Lưu kiện</button></div>
      </form></section></div>}
    </main>
  )
}

export default ShippingRequestsPage
