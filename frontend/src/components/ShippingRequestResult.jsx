function ShippingRequestResult({ response, onCreateAnother }) {
  return (
    <section className="result-card" aria-live="polite">
      <div className="result-icon" aria-hidden="true">✓</div>
      <span className="card-kicker">ĐÃ GỬI THÀNH CÔNG</span>
      <h2>ATL đã tiếp nhận phản hồi</h2>
      <p className="result-lead">Kết quả bên dưới là phản hồi thực tế từ Shipping Request Service.</p>

      <dl className="result-details">
        {response.id != null && (
          <div>
            <dt>ID yêu cầu</dt>
            <dd>{response.id}</dd>
          </div>
        )}
        {response.requestCode && (
          <div>
            <dt>Mã yêu cầu</dt>
            <dd>{response.requestCode}</dd>
          </div>
        )}
        {response.status && (
          <div>
            <dt>Trạng thái</dt>
            <dd><span className="status-pill">{response.status}</span></dd>
          </div>
        )}
        {response.shipmentId == null && (
          <div className="result-note">
            <dt>Shipment</dt>
            <dd>Chưa được tạo ở bước này. Chưa có mã theo dõi.</dd>
          </div>
        )}
      </dl>

      <details className="response-details">
        <summary>Xem toàn bộ phản hồi từ máy chủ</summary>
        <pre>{JSON.stringify(response, null, 2)}</pre>
      </details>

      <button className="button button-primary result-action" type="button" onClick={onCreateAnother}>
        Tạo yêu cầu mới <span aria-hidden="true">→</span>
      </button>
    </section>
  )
}

export default ShippingRequestResult
