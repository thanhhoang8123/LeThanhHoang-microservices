import { useState } from 'react'
import { normalizeApiError } from '../../utils/apiErrors.js'
import { createShippingRequest } from '../../services/shippingRequestService.js'
import ShippingRequestForm from '../../components/ShippingRequestForm.jsx'
import ShippingRequestResult from '../../components/ShippingRequestResult.jsx'

function ClientShippingRequestPage() {
  const [isSubmitting, setIsSubmitting] = useState(false)
  const [result, setResult] = useState(null)
  const [submitError, setSubmitError] = useState(null)

  async function handleSubmit(payload) {
    setIsSubmitting(true)
    setSubmitError(null)
    try {
      setResult(await createShippingRequest(payload))
    } catch (error) {
      setSubmitError(normalizeApiError(error))
    } finally {
      setIsSubmitting(false)
    }
  }

  return (
    <main className="page-content">
      <section className="intro">
        <div className="eyebrow"><span /> TẠO YÊU CẦU VẬN CHUYỂN</div>
        <h1>Gửi hàng cùng ATL</h1>
        <p>Cung cấp thông tin người gửi, người nhận và kiện hàng. ATL sẽ xác minh hồ sơ người gửi trước khi tiếp nhận yêu cầu.</p>
        <div className="privacy-note"><span className="privacy-icon" aria-hidden="true">i</span><span>Thông tin được dùng để tạo yêu cầu này. Client chỉ xem kết quả vừa gửi.</span></div>
      </section>

      <section className="workspace" aria-label="Tạo yêu cầu giao hàng">
        <div className="form-column">
          {result ? <ShippingRequestResult response={result} onCreateAnother={() => { setResult(null); setSubmitError(null) }} /> : <>
            {submitError && <div className="alert alert-error" role="alert"><strong>Chưa thể tạo yêu cầu</strong><span>{submitError.message}</span></div>}
            <ShippingRequestForm isSubmitting={isSubmitting} serverFieldErrors={submitError?.fieldErrors ?? {}} onClearServerErrors={() => setSubmitError(null)} onSubmit={handleSubmit} />
          </>}
        </div>
        <aside className="side-column">
          <div className="side-card process-card"><span className="card-kicker">QUY TRÌNH</span><h2>Các bước tiếp theo</h2><ol className="process-list">
            <li className="process-item current"><span className="process-number">1</span><span><strong>Gửi yêu cầu</strong><small>Nhập thông tin vận chuyển</small></span></li>
            <li className="process-item"><span className="process-number">2</span><span><strong>ATL xác minh</strong><small>Kiểm tra hồ sơ người gửi</small></span></li>
            <li className="process-item"><span className="process-number">3</span><span><strong>Tiếp nhận vận chuyển</strong><small>Shipment được tạo ở bước xử lý sau</small></span></li>
          </ol><p className="side-footnote">Gửi yêu cầu chưa đồng nghĩa với việc Shipment hoặc mã theo dõi đã được tạo.</p></div>
          <div className="side-card help-card"><div className="help-icon" aria-hidden="true">?</div><div><h2>Lưu ý</h2><p>Hồ sơ Customer của người gửi cần tồn tại và đang hoạt động.</p></div></div>
        </aside>
      </section>
    </main>
  )
}

export default ClientShippingRequestPage
