import { useCallback, useEffect, useState } from 'react'
import { dispatchService } from '../../services/dispatchService.js'
import { getCurrentUser } from '../../services/authService.js'
import { getApiErrorMessage } from '../../utils/apiErrors.js'

const nextStatuses = {
  ASSIGNED: ['PICKED_UP'],
  PICKED_UP: ['OUT_FOR_DELIVERY'],
  OUT_FOR_DELIVERY: ['DELIVERED', 'FAILED_DELIVERY'],
}

const taskStatuses = [
  'PENDING_ASSIGNMENT',
  'ASSIGNED',
  'PICKED_UP',
  'OUT_FOR_DELIVERY',
  'DELIVERED',
  'FAILED_DELIVERY',
]

const driverStatuses = ['AVAILABLE', 'BUSY', 'OFFLINE']

const emptyDriverForm = {
  fullName: '',
  phone: '',
  vehiclePlate: '',
  zone: '',
  status: 'AVAILABLE',
}

function DispatchPage() {
  const [tab, setTab] = useState('tasks')
  const [currentUser, setCurrentUser] = useState(getCurrentUser)

  // Tasks state
  const [tasksPage, setTasksPage] = useState({ content: [], number: 0, totalPages: 0, totalElements: 0 })
  const [taskStatusFilter, setTaskStatusFilter] = useState('')
  const [appliedTaskStatus, setAppliedTaskStatus] = useState('')
  const [assignModalTask, setAssignModalTask] = useState(null)
  const [selectedDriverId, setSelectedDriverId] = useState('')
  const [assignNote, setAssignNote] = useState('')
  const [statusModalTask, setStatusModalTask] = useState(null)
  const [nextTaskStatus, setNextTaskStatus] = useState('PICKED_UP')
  const [failureReason, setFailureReason] = useState('')
  const [statusNote, setStatusNote] = useState('')

  // Drivers state
  const [driversPage, setDriversPage] = useState({ content: [], number: 0, totalPages: 0, totalElements: 0 })
  const [availableDrivers, setAvailableDrivers] = useState([])
  const [driverStatusFilter, setDriverStatusFilter] = useState('')
  const [appliedDriverStatus, setAppliedDriverStatus] = useState('')
  const [driverForm, setDriverForm] = useState(null)

  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')
  const [notice, setNotice] = useState('')

  useEffect(() => {
    const onUserChanged = (event) => setCurrentUser(event.detail)
    window.addEventListener('atl-mock-user-changed', onUserChanged)
    return () => window.removeEventListener('atl-mock-user-changed', onUserChanged)
  }, [])

  const loadTasks = useCallback(async (pageNumber = 0) => {
    setLoading(true)
    setError('')
    try {
      const params = {
        page: pageNumber,
        size: 10,
        sort: 'createdAt,desc',
        ...(appliedTaskStatus ? { status: appliedTaskStatus } : {}),
      }
      const result = await dispatchService.searchTasks(params)
      setTasksPage(result)
    } catch (e) {
      setError(getApiErrorMessage(e))
    } finally {
      setLoading(false)
    }
  }, [appliedTaskStatus])

  const loadDrivers = useCallback(async (pageNumber = 0) => {
    setLoading(true)
    setError('')
    try {
      const params = {
        page: pageNumber,
        size: 10,
        sort: 'createdAt,desc',
        ...(appliedDriverStatus ? { status: appliedDriverStatus } : {}),
      }
      const result = await dispatchService.searchDrivers(params)
      setDriversPage(result)
    } catch (e) {
      setError(getApiErrorMessage(e))
    } finally {
      setLoading(false)
    }
  }, [appliedDriverStatus])

  async function openAssignment(task) {
    setError('')
    setSelectedDriverId('')
    setAssignNote(task.note || '')
    setAssignModalTask(task)
    setAvailableDrivers([])
    try {
      const result = await dispatchService.searchDrivers({ status: 'AVAILABLE', page: 0, size: 50 })
      setAvailableDrivers(result.content ?? [])
    } catch (e) {
      setAssignModalTask(null)
      setError(getApiErrorMessage(e))
    }
  }

  useEffect(() => {
    const controller = new AbortController()
    const signal = controller.signal
    const params = { page: 0, size: 10, sort: 'createdAt,desc' }
    const status = tab === 'tasks' ? appliedTaskStatus : appliedDriverStatus
    if (status) params.status = status
    const search = tab === 'tasks' ? dispatchService.searchTasks : dispatchService.searchDrivers
    const setPage = tab === 'tasks' ? setTasksPage : setDriversPage
    search(params, signal)
      .then((page) => { if (!signal.aborted) setPage(page) })
      .catch((e) => { if (!signal.aborted) setError(getApiErrorMessage(e)) })
      .finally(() => { if (!signal.aborted) setLoading(false) })
    return () => controller.abort()
  }, [tab, appliedTaskStatus, appliedDriverStatus])

  async function submitAssign(event) {
    event.preventDefault()
    if (!assignModalTask || !selectedDriverId) return
    setLoading(true)
    setError('')
    try {
      const updated = await dispatchService.assignDriver(assignModalTask.id, {
        driverId: Number(selectedDriverId),
        note: assignNote.trim() || null,
      })
      setAssignModalTask(null)
      setSelectedDriverId('')
      setAssignNote('')
      await loadTasks(tasksPage.number)
      setNotice(`Đã phân công tài xế ${updated.driverName} cho vận đơn ${updated.shipmentCode} (RestClient đã xác minh Shipment & RabbitMQ đã đồng bộ trạng thái).`)
    } catch (e) {
      setError(getApiErrorMessage(e))
    } finally {
      setLoading(false)
    }
  }

  async function submitTaskStatus(event) {
    event.preventDefault()
    if (!statusModalTask) return
    setLoading(true)
    setError('')
    try {
      const updated = await dispatchService.updateTaskStatus(statusModalTask.id, {
        status: nextTaskStatus,
        failureReason: nextTaskStatus === 'FAILED_DELIVERY' ? failureReason.trim() : null,
        note: statusNote.trim() || null,
      })
      setStatusModalTask(null)
      setFailureReason('')
      setStatusNote('')
      await loadTasks(tasksPage.number)
      setNotice(`Đã cập nhật nhiệm vụ ${updated.taskCode} -> ${updated.status}. Sự kiện delivery.status-updated đã gửi qua RabbitMQ để đồng bộ Shipment.`)
    } catch (e) {
      setError(getApiErrorMessage(e))
    } finally {
      setLoading(false)
    }
  }

  async function saveDriver(event) {
    event.preventDefault()
    setLoading(true)
    setError('')
    try {
      const payload = {
        fullName: driverForm.fullName.trim(),
        phone: driverForm.phone.trim(),
        vehiclePlate: driverForm.vehiclePlate.trim(),
        zone: driverForm.zone.trim(),
        status: driverForm.status,
      }
      if (driverForm.id) {
        await dispatchService.updateDriver(driverForm.id, payload)
        setNotice('Đã cập nhật hồ sơ tài xế.')
      } else {
        await dispatchService.createDriver(payload)
        setNotice('Đã thêm tài xế mới.')
      }
      setDriverForm(null)
      await loadDrivers(driversPage.number)
    } catch (e) {
      setError(getApiErrorMessage(e))
    } finally {
      setLoading(false)
    }
  }

  async function removeDriver(driver) {
    if (!window.confirm(`Xóa tài xế "${driver.fullName}" (${driver.driverCode})?`)) return
    setLoading(true)
    setError('')
    try {
      await dispatchService.deleteDriver(driver.id)
      await loadDrivers(driversPage.number)
      setNotice('Đã xóa tài xế.')
    } catch (e) {
      setError(getApiErrorMessage(e))
    } finally {
      setLoading(false)
    }
  }

  return (
    <main className="admin-content">
      <div className="admin-heading">
        <div>
          <span className="card-kicker">ĐIỀU PHỐI & TÀI XẾ (DISPATCH SERVICE · 8084)</span>
          <h1>Điều phối giao nhận</h1>
          <p>
            Nhiệm vụ được tự tạo từ RabbitMQ (<code>shipment.created</code>). Phân công gọi RestClient xác minh Shipment và đồng bộ ngược qua <code>delivery.status-updated</code>.
          </p>
        </div>
        <div style={{ display: 'flex', gap: '0.5rem' }}>
          <button
            className={`button ${tab === 'tasks' ? 'button-primary' : 'button-secondary'}`}
            onClick={() => setTab('tasks')}
          >
            Nhiệm vụ giao hàng ({tasksPage.totalElements ?? 0})
          </button>
          <button
            className={`button ${tab === 'drivers' ? 'button-primary' : 'button-secondary'}`}
            onClick={() => setTab('drivers')}
          >
            Danh sách Tài xế
          </button>
        </div>
      </div>

      <div className="admin-alert info" role="note">
        Vai trò Mock Auth hiện tại: <strong>{currentUser.fullName}</strong> ({currentUser.role}).
        {currentUser.role === 'DRIVER'
          ? ' Chế độ Tài xế: bạn có thể bấm "Cập nhật giao hàng" để báo đã lấy hàng / giao thành công / giao thất bại.'
          : ' Chế độ Quản trị / Điều phối: bạn có thể quản lý tài xế, phân công nhiệm vụ và theo dõi tiến độ.'}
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

      {tab === 'tasks' && (
        <>
          <form
            className="admin-filters"
            onSubmit={(event) => {
              event.preventDefault()
              setAppliedTaskStatus(taskStatusFilter)
            }}
          >
            <label>
              Trạng thái nhiệm vụ
              <select value={taskStatusFilter} onChange={(e) => setTaskStatusFilter(e.target.value)}>
                <option value="">Tất cả</option>
                {taskStatuses.map((s) => <option key={s} value={s}>{s}</option>)}
              </select>
            </label>
            <button className="button button-secondary" type="submit">Lọc nhiệm vụ</button>
            <button className="button button-secondary" type="button" onClick={() => loadTasks(tasksPage.number)}>
              Làm mới
            </button>
          </form>

          <section className="admin-panel">
            <div className="panel-heading">
              <h2>Danh sách nhiệm vụ giao nhận</h2>
              <span>{tasksPage.totalElements ?? 0} nhiệm vụ</span>
            </div>
            {loading && <p className="admin-muted">Đang tải dữ liệu…</p>}
            <div className="table-scroll">
              <table className="admin-table">
                <thead>
                  <tr>
                    <th>Mã nhiệm vụ</th>
                    <th>Vận đơn / Tracking</th>
                    <th>Tài xế phụ trách</th>
                    <th>Trạng thái</th>
                    <th>Ghi chú / Lý do</th>
                    <th>Thao tác</th>
                  </tr>
                </thead>
                <tbody>
                  {tasksPage.content?.map((task) => (
                    <tr key={task.id}>
                      <td>
                        <strong>{task.taskCode}</strong>
                        <small className="table-subtitle">Request #{task.sourceRequestId}</small>
                      </td>
                      <td>
                        <strong>{task.shipmentCode}</strong>
                        <small className="table-subtitle">{task.trackingNumber}</small>
                      </td>
                      <td>
                        {task.driverName ? (
                          <>
                            {task.driverName}
                            <small className="table-subtitle">{task.driverCode} · {task.driverPhone}</small>
                          </>
                        ) : (
                          <span className="admin-muted">Chưa phân công</span>
                        )}
                      </td>
                      <td><span className="status-chip">{task.status}</span></td>
                      <td>{task.failureReason || task.note || '—'}</td>
                      <td className="table-actions">
                        {task.status !== 'DELIVERED' && (
                          <>
                            {!nextStatuses[task.status] && <button
                              className="text-action"
                              onClick={() => openAssignment(task)}
                            >
                              Phân công
                            </button>}
                            {nextStatuses[task.status] && (
                              <button
                                className="text-action"
                                onClick={() => {
                                  setStatusModalTask(task)
                                  setNextTaskStatus(nextStatuses[task.status][0])
                                  setFailureReason('')
                                  setStatusNote('')
                                }}
                              >
                                Cập nhật giao hàng
                              </button>
                            )}
                          </>
                        )}
                      </td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
            {!loading && tasksPage.content?.length === 0 && (
              <p className="empty-state">Chưa có nhiệm vụ nào. Hãy chấp nhận một Shipping Request để tự sinh Shipment và Delivery Task.</p>
            )}
            <div className="pagination">
              <button className="button button-secondary button-small" disabled={loading || tasksPage.number <= 0} onClick={() => loadTasks(tasksPage.number - 1)}>Trước</button>
              <span>Trang {(tasksPage.number ?? 0) + 1} / {Math.max(tasksPage.totalPages ?? 0, 1)}</span>
              <button className="button button-secondary button-small" disabled={loading || tasksPage.number + 1 >= tasksPage.totalPages} onClick={() => loadTasks(tasksPage.number + 1)}>Sau</button>
            </div>
          </section>
        </>
      )}

      {tab === 'drivers' && (
        <>
          <div className="admin-filters">
            <form
              style={{ display: 'flex', gap: '0.75rem', alignItems: 'flex-end' }}
              onSubmit={(event) => {
                event.preventDefault()
                setAppliedDriverStatus(driverStatusFilter)
              }}
            >
              <label>
                Trạng thái tài xế
                <select value={driverStatusFilter} onChange={(e) => setDriverStatusFilter(e.target.value)}>
                  <option value="">Tất cả</option>
                  {driverStatuses.map((s) => <option key={s} value={s}>{s}</option>)}
                </select>
              </label>
              <button className="button button-secondary" type="submit">Lọc</button>
            </form>
            <button className="button button-primary" onClick={() => setDriverForm({ ...emptyDriverForm })}>
              + Thêm tài xế
            </button>
          </div>

          <section className="admin-panel">
            <div className="panel-heading">
              <h2>Đội ngũ Tài xế</h2>
              <span>{driversPage.totalElements ?? 0} tài xế</span>
            </div>
            {loading && <p className="admin-muted">Đang tải dữ liệu…</p>}
            <div className="table-scroll">
              <table className="admin-table">
                <thead>
                  <tr>
                    <th>Mã tài xế</th>
                    <th>Họ tên & SĐT</th>
                    <th>Biển số xe</th>
                    <th>Khu vực</th>
                    <th>Trạng thái</th>
                    <th>Thao tác</th>
                  </tr>
                </thead>
                <tbody>
                  {driversPage.content?.map((driver) => (
                    <tr key={driver.id}>
                      <td><strong>{driver.driverCode}</strong></td>
                      <td>
                        {driver.fullName}
                        <small className="table-subtitle">{driver.phone}</small>
                      </td>
                      <td>{driver.vehiclePlate}</td>
                      <td>{driver.zone}</td>
                      <td><span className="status-chip">{driver.status}</span></td>
                      <td className="table-actions">
                        <button
                          className="text-action"
                          onClick={() => setDriverForm({
                            id: driver.id,
                            fullName: driver.fullName,
                            phone: driver.phone,
                            vehiclePlate: driver.vehiclePlate,
                            zone: driver.zone,
                            status: driver.status,
                          })}
                        >
                          Sửa
                        </button>
                        <button className="text-action danger-text" onClick={() => removeDriver(driver)}>
                          Xóa
                        </button>
                      </td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
            {!loading && driversPage.content?.length === 0 && (
              <p className="empty-state">Chưa có tài xế nào. Bấm "+ Thêm tài xế" để tạo mới.</p>
            )}
            <div className="pagination">
              <button className="button button-secondary button-small" disabled={loading || driversPage.number <= 0} onClick={() => loadDrivers(driversPage.number - 1)}>Trước</button>
              <span>Trang {(driversPage.number ?? 0) + 1} / {Math.max(driversPage.totalPages ?? 0, 1)}</span>
              <button className="button button-secondary button-small" disabled={loading || driversPage.number + 1 >= driversPage.totalPages} onClick={() => loadDrivers(driversPage.number + 1)}>Sau</button>
            </div>
          </section>
        </>
      )}

      {assignModalTask && (
        <div className="modal-backdrop">
          <section className="admin-modal" role="dialog" aria-modal="true">
            <div className="panel-heading">
              <h2>Phân công tài xế · {assignModalTask.shipmentCode}</h2>
              <button className="icon-button" onClick={() => setAssignModalTask(null)} aria-label="Đóng">×</button>
            </div>
            <form className="admin-form" onSubmit={submitAssign}>
              <label>
                Chọn tài xế sẵn sàng (AVAILABLE)
                <select required value={selectedDriverId} onChange={(e) => setSelectedDriverId(e.target.value)}>
                  <option value="">-- Chọn tài xế --</option>
                  {availableDrivers.map((d) => (
                    <option key={d.id} value={d.id}>
                      {d.driverCode} · {d.fullName} ({d.zone} · {d.vehiclePlate})
                    </option>
                  ))}
                </select>
              </label>
              <label>
                Ghi chú điều phối
                <input type="text" value={assignNote} onChange={(e) => setAssignNote(e.target.value)} placeholder="VD: Lấy hàng trong sáng nay" />
              </label>
              <div className="modal-actions">
                <button type="button" className="button button-secondary" onClick={() => setAssignModalTask(null)}>Hủy</button>
                <button type="submit" className="button button-primary" disabled={loading || !selectedDriverId}>
                  Xác nhận phân công
                </button>
              </div>
            </form>
          </section>
        </div>
      )}

      {statusModalTask && (
        <div className="modal-backdrop">
          <section className="admin-modal" role="dialog" aria-modal="true">
            <div className="panel-heading">
              <h2>Cập nhật giao hàng · {statusModalTask.shipmentCode}</h2>
              <button className="icon-button" onClick={() => setStatusModalTask(null)} aria-label="Đóng">×</button>
            </div>
            <form className="admin-form" onSubmit={submitTaskStatus}>
              <label>
                Trạng thái mới
                <select value={nextTaskStatus} onChange={(e) => setNextTaskStatus(e.target.value)}>
                  {nextStatuses[statusModalTask.status].map((status) => (
                    <option key={status} value={status}>{status}</option>
                  ))}
                </select>
              </label>
              {nextTaskStatus === 'FAILED_DELIVERY' && (
                <label>
                  Lý do giao thất bại (bắt buộc)
                  <input required type="text" value={failureReason} onChange={(e) => setFailureReason(e.target.value)} placeholder="VD: Khách không nghe máy" />
                </label>
              )}
              <label>
                Ghi chú tài xế
                <input type="text" value={statusNote} onChange={(e) => setStatusNote(e.target.value)} placeholder="VD: Đã ký nhận" />
              </label>
              <div className="modal-actions">
                <button type="button" className="button button-secondary" onClick={() => setStatusModalTask(null)}>Hủy</button>
                <button type="submit" className="button button-primary" disabled={loading}>
                  Cập nhật & Đồng bộ Shipment
                </button>
              </div>
            </form>
          </section>
        </div>
      )}

      {driverForm && (
        <div className="modal-backdrop">
          <section className="admin-modal" role="dialog" aria-modal="true">
            <div className="panel-heading">
              <h2>{driverForm.id ? 'Sửa tài xế' : 'Thêm tài xế mới'}</h2>
              <button className="icon-button" onClick={() => setDriverForm(null)} aria-label="Đóng">×</button>
            </div>
            <form className="admin-form" onSubmit={saveDriver}>
              <label>
                Họ và tên
                <input required maxLength="150" value={driverForm.fullName} onChange={(e) => setDriverForm({ ...driverForm, fullName: e.target.value })} />
              </label>
              <label>
                Số điện thoại
                <input required maxLength="20" value={driverForm.phone} onChange={(e) => setDriverForm({ ...driverForm, phone: e.target.value })} />
              </label>
              <label>
                Biển số xe
                <input required maxLength="30" value={driverForm.vehiclePlate} onChange={(e) => setDriverForm({ ...driverForm, vehiclePlate: e.target.value })} placeholder="VD: 59X1-123.45" />
              </label>
              <label>
                Khu vực hoạt động
                <input required maxLength="100" value={driverForm.zone} onChange={(e) => setDriverForm({ ...driverForm, zone: e.target.value })} placeholder="VD: Quận 1 - TP.HCM" />
              </label>
              <label>
                Trạng thái
                <select disabled={driverForm.status === 'BUSY'} value={driverForm.status} onChange={(e) => setDriverForm({ ...driverForm, status: e.target.value })}>
                  {driverStatuses.filter((s) => s !== 'BUSY' || driverForm.status === 'BUSY').map((s) => <option key={s} value={s}>{s}</option>)}
                </select>
              </label>
              <div className="modal-actions">
                <button type="button" className="button button-secondary" onClick={() => setDriverForm(null)}>Hủy</button>
                <button type="submit" className="button button-primary" disabled={loading}>Lưu tài xế</button>
              </div>
            </form>
          </section>
        </div>
      )}
    </main>
  )
}

export default DispatchPage
