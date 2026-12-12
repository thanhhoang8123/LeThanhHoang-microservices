import { useCallback, useEffect, useState } from 'react'
import { shipmentService } from '../../services/shipmentService.js'
import { getApiErrorMessage } from '../../utils/apiErrors.js'

const statuses = [
  'CREATED',
  'PICKUP_SCHEDULED',
  'PICKED_UP',
  'IN_TRANSIT',
  'OUT_FOR_DELIVERY',
  'DELIVERED',
  'FAILED_DELIVERY',
  'CANCELLED',
]

function ShipmentsPage() {
  const [page, setPage] = useState({ content: [], number: 0, totalPages: 0, totalElements: 0 })
  const [statusFilter, setStatusFilter] = useState('')
  const [appliedStatus, setAppliedStatus] = useState('')
  const [trackingQuery, setTrackingQuery] = useState('')
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')
  const [notice, setNotice] = useState('')
  const [selected, setSelected] = useState(null)
  const [nextStatus, setNextStatus] = useState('')

  const load = useCallback(async (pageNumber = 0) => {
    setLoading(true)
    setError('')
    try {
      const params = {
        page: pageNumber,
        size: 10,
        sort: 'createdAt,desc',
        ...(appliedStatus ? { status: appliedStatus } : {}),
      }
      const result = await shipmentService.search(params)
      setPage(result)
    } catch (e) {
      setError(getApiErrorMessage(e))
    } finally {
      setLoading(false)
    }
  }, [appliedStatus])

  useEffect(() => {
    let current = true
    const params = {
      page: 0,
      size: 10,
      sort: 'createdAt,desc',
      ...(appliedStatus ? { status: appliedStatus } : {}),
    }
    shipmentService.search(params)
      .then((result) => { if (current) setPage(result) })
      .catch((e) => { if (current) setError(getApiErrorMessage(e)) })
      .finally(() => { if (current) setLoading(false) })
    return () => { current = false }
  }, [appliedStatus])

  async function openDetail(id) {
    setLoading(true)
    setError('')
    try {
      const result = await shipmentService.getById(id)
      setSelected(result)
      setNextStatus(result.status)
    } catch (e) {
      setError(getApiErrorMessage(e))
    } finally {
      setLoading(false)
    }
  }

  async function searchByTracking(event) {
    event.preventDefault()
    if (!trackingQuery.trim()) return
    setLoading(true)
    setError('')
    try {
      const result = await shipmentService.getByTrackingNumber(trackingQuery.trim())
      setSelected(result)
      setNextStatus(result.status)
    } catch (e) {
      setError(getApiErrorMessage(e))
    } finally {
      setLoading(false)
    }
  }

  async function saveStatus() {
    if (!selected || !nextStatus || nextStatus === selected.status) return
    setLoading(true)
    setError('')
    try {
      const updated = await shipmentService.updateStatus(selected.id, nextStatus)
      setSelected(updated)
      setNextStatus(updated.status)
      await load(page.number)
      setNotice(`Đã cập nhật trạng thái vận đơn ${updated.shipmentCode} sang ${updated.status}.`)
    } catch (e) {
      setError(getApiErrorMessage(e))
    } finally {
      setLoading(false)
    }
  }

  const isTerminal = selected && ['DELIVERED', 'CANCELLED'].includes(selected.status)

  return (
    <main className="admin-content">
      <div className="admin-heading">
        <div>
          <span className="card-kicker">QUẢN LÝ VẬN ĐƠN</span>
          <h1>Shipments</h1>
          <p>Theo dõi vận đơn được tạo bất đồng bộ qua RabbitMQ từ Shipping Request đã chấp nhận.</p>
        </div>
        <button className="button button-secondary" disabled={loading} onClick={() => load(page.number)}>
          Làm mới danh sách
        </button>
      </div>

      {notice && (
        <div className="admin-alert success" role="status">
          {notice}
          <button onClick={() => setNotice('')} aria-label="Đóng">×</button>
        </div>
      )}
      {error && (
        <div className="admin-alert error" role="alert">
          {error}
          <button onClick={() => setError('')} aria-label="Đóng">×</button>
        </div>
      )}

      <div className="admin-filters">
        <form
          style={{ display: 'flex', gap: '0.75rem', alignItems: 'flex-end', flexWrap: 'wrap' }}
          onSubmit={(event) => {
            event.preventDefault()
            setLoading(true)
            setAppliedStatus(statusFilter)
          }}
        >
          <label>
            Trạng thái
            <select value={statusFilter} onChange={(e) => setStatusFilter(e.target.value)}>
              <option value="">Tất cả</option>
              {statuses.map((s) => <option key={s} value={s}>{s}</option>)}
            </select>
          </label>
          <button className="button button-secondary" type="submit">Lọc trạng thái</button>
        </form>

        <form
          style={{ display: 'flex', gap: '0.75rem', alignItems: 'flex-end', flexWrap: 'wrap' }}
          onSubmit={searchByTracking}
        >
          <label>
            Tra cứu mã Tracking
            <input
              type="text"
              value={trackingQuery}
              onChange={(e) => setTrackingQuery(e.target.value)}
              placeholder="VD: ATL..."
            />
          </label>
          <button className="button button-primary" type="submit" disabled={loading || !trackingQuery.trim()}>
            Tìm vận đơn
          </button>
        </form>
      </div>

      <section className="admin-panel">
        <div className="panel-heading">
          <h2>Danh sách vận đơn</h2>
          <span>{page.totalElements ?? 0} vận đơn</span>
        </div>
        {loading && <p className="admin-muted">Đang tải dữ liệu…</p>}
        <div className="table-scroll">
          <table className="admin-table">
            <thead>
              <tr>
                <th>Mã vận đơn / Tracking</th>
                <th>Nguồn yêu cầu</th>
                <th>Người gửi</th>
                <th>Người nhận</th>
                <th>Trạng thái</th>
                <th>Ngày tạo</th>
                <th>Thao tác</th>
              </tr>
            </thead>
            <tbody>
              {page.content?.map((shipment) => (
                <tr key={shipment.id}>
                  <td>
                    <strong>{shipment.shipmentCode}</strong>
                    <small className="table-subtitle">{shipment.trackingNumber}</small>
                  </td>
                  <td>
                    {shipment.sourceRequestCode}
                    <small className="table-subtitle">Request #{shipment.sourceRequestId}</small>
                  </td>
                  <td>
                    {shipment.senderName}
                    <small className="table-subtitle">{shipment.senderPhone}</small>
                  </td>
                  <td>
                    {shipment.receiverName}
                    <small className="table-subtitle">{shipment.receiverPhone}</small>
                  </td>
                  <td><span className="status-chip">{shipment.status}</span></td>
                  <td>{shipment.createdAt ? new Date(shipment.createdAt).toLocaleDateString('vi-VN') : '—'}</td>
                  <td>
                    <button className="text-action" onClick={() => openDetail(shipment.id)}>Chi tiết</button>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
        {!loading && page.content?.length === 0 && (
          <p className="empty-state">Chưa có vận đơn nào. Hãy chấp nhận một Shipping Request để RabbitMQ tạo vận đơn.</p>
        )}
        <div className="pagination">
          <button className="button button-secondary button-small" disabled={loading || page.number <= 0} onClick={() => load(page.number - 1)}>Trước</button>
          <span>Trang {(page.number ?? 0) + 1} / {Math.max(page.totalPages ?? 0, 1)}</span>
          <button className="button button-secondary button-small" disabled={loading || page.number + 1 >= page.totalPages} onClick={() => load(page.number + 1)}>Sau</button>
        </div>
      </section>

      {selected && (
        <div className="modal-backdrop" role="presentation" onMouseDown={(e) => { if (e.target === e.currentTarget) setSelected(null) }}>
          <section className="admin-modal admin-modal-wide" role="dialog" aria-modal="true" aria-labelledby="shipment-detail-title">
            <div className="panel-heading">
              <div>
                <span className="card-kicker">CHI TIẾT VẬN ĐƠN</span>
                <h2 id="shipment-detail-title">{selected.shipmentCode} · {selected.trackingNumber}</h2>
              </div>
              <button className="icon-button" onClick={() => setSelected(null)} aria-label="Đóng">×</button>
            </div>
            <dl className="detail-grid">
              <dt>Nguồn yêu cầu</dt>
              <dd>{selected.sourceRequestCode} (ID {selected.sourceRequestId})</dd>
              <dt>Trạng thái</dt>
              <dd><span className="status-chip">{selected.status}</span></dd>
              <dt>Người gửi</dt>
              <dd>{selected.senderName} · {selected.senderPhone}<br />{selected.senderAddress}</dd>
              <dt>Người nhận</dt>
              <dd>{selected.receiverName} · {selected.receiverPhone}<br />{selected.receiverAddress}</dd>
              <dt>COD</dt>
              <dd>{Number(selected.codAmount ?? 0).toLocaleString('vi-VN')} ₫</dd>
              <dt>Phí vận chuyển</dt>
              <dd>{Number(selected.shippingFee ?? 0).toLocaleString('vi-VN')} ₫</dd>
            </dl>

            {!isTerminal && (
              <div className="request-actions" style={{ alignItems: 'center' }}>
                <select value={nextStatus} onChange={(e) => setNextStatus(e.target.value)} aria-label="Trạng thái mới">
                  {statuses.map((s) => <option key={s} value={s}>{s}</option>)}
                </select>
                <button
                  className="button button-primary"
                  disabled={loading || nextStatus === selected.status}
                  onClick={saveStatus}
                >
                  Cập nhật trạng thái
                </button>
              </div>
            )}

            <div className="panel-heading parcel-panel-heading">
              <h3>Kiện hàng vận đơn</h3>
            </div>
            <div className="table-scroll">
              <table className="admin-table">
                <thead>
                  <tr>
                    <th>Mã kiện</th>
                    <th>Mô tả</th>
                    <th>Số lượng</th>
                    <th>Khối lượng</th>
                    <th>Kích thước (cm)</th>
                  </tr>
                </thead>
                <tbody>
                  {selected.parcels?.map((parcel) => (
                    <tr key={parcel.id}>
                      <td><strong>{parcel.trackingCode}</strong></td>
                      <td>{parcel.description}</td>
                      <td>{parcel.quantity}</td>
                      <td>{parcel.weightGram ? `${parcel.weightGram} g` : '—'}</td>
                      <td>{[parcel.lengthCm, parcel.widthCm, parcel.heightCm].filter((v) => v != null).join(' × ') || '—'}</td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          </section>
        </div>
      )}
    </main>
  )
}

export default ShipmentsPage
