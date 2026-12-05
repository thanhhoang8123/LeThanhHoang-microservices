import { useState } from 'react'
import FormField from './FormField.jsx'
import ParcelEditor from './ParcelEditor.jsx'

const PHONE_PATTERN = /^[0-9+\-\s]{8,20}$/

function createInitialForm() {
  return {
    customerId: '',
    senderName: '',
    senderPhone: '',
    senderAddress: '',
    receiverName: '',
    receiverPhone: '',
    receiverAddress: '',
    note: '',
    declaredValue: '',
    codAmount: '',
    estimatedFee: '',
    saveAsDraft: false,
    parcels: [{
      description: '',
      quantity: '1',
      weightGram: '',
      lengthCm: '',
      widthCm: '',
      heightCm: '',
    }],
  }
}

function optionalNumberIsValid(value, minimum = 0) {
  if (value === '') return true
  const number = Number(value)
  return Number.isFinite(number) && number >= minimum
}

function validateForm(form) {
  const errors = {}
  const customerId = Number(form.customerId)

  if (!Number.isSafeInteger(customerId) || customerId <= 0) {
    errors.customerId = 'Mã Customer phải là số nguyên lớn hơn 0.'
  }

  for (const [field, label] of [
    ['senderName', 'Tên người gửi'],
    ['receiverName', 'Tên người nhận'],
  ]) {
    if (!form[field].trim()) errors[field] = `${label} không được để trống.`
    else if (form[field].length > 150) errors[field] = `${label} tối đa 150 ký tự.`
  }

  for (const [field, label] of [
    ['senderPhone', 'Số điện thoại người gửi'],
    ['receiverPhone', 'Số điện thoại người nhận'],
  ]) {
    if (!form[field].trim()) errors[field] = `${label} không được để trống.`
    else if (!PHONE_PATTERN.test(form[field])) errors[field] = `${label} phải có 8-20 ký tự gồm số, dấu +, dấu - hoặc khoảng trắng.`
  }

  for (const [field, label] of [
    ['senderAddress', 'Địa chỉ lấy hàng'],
    ['receiverAddress', 'Địa chỉ giao hàng'],
  ]) {
    if (!form[field].trim()) errors[field] = `${label} không được để trống.`
    else if (form[field].length > 500) errors[field] = `${label} tối đa 500 ký tự.`
  }

  if (form.note.length > 500) errors.note = 'Ghi chú tối đa 500 ký tự.'

  for (const [field, label] of [
    ['declaredValue', 'Giá trị khai báo'],
    ['codAmount', 'Tiền thu hộ COD'],
    ['estimatedFee', 'Phí dự kiến'],
  ]) {
    if (!optionalNumberIsValid(form[field])) errors[field] = `${label} phải là số không âm.`
  }

  if (form.parcels.length === 0) errors.parcels = 'Yêu cầu cần có ít nhất một kiện hàng.'

  form.parcels.forEach((parcel, index) => {
    const prefix = `parcels[${index}]`
    if (!parcel.description.trim()) errors[`${prefix}.description`] = 'Mô tả kiện hàng không được để trống.'
    else if (parcel.description.length > 255) errors[`${prefix}.description`] = 'Mô tả kiện hàng tối đa 255 ký tự.'

    const quantity = Number(parcel.quantity)
    if (!Number.isInteger(quantity) || quantity < 1 || quantity > 2147483647) {
      errors[`${prefix}.quantity`] = 'Số lượng phải là số nguyên lớn hơn 0.'
    }

    const weight = parcel.weightGram === '' ? null : Number(parcel.weightGram)
    if (weight !== null && (!Number.isInteger(weight) || weight <= 0 || weight > 2147483647)) {
      errors[`${prefix}.weightGram`] = 'Khối lượng phải là số nguyên gram lớn hơn 0.'
    }

    for (const dimension of ['lengthCm', 'widthCm', 'heightCm']) {
      if (!optionalNumberIsValid(parcel[dimension], 0.01)) {
        errors[`${prefix}.${dimension}`] = 'Kích thước phải từ 0,01 cm trở lên.'
      }
    }
  })

  return errors
}

function toPayload(form) {
  const nullableNumber = (value) => value === '' ? null : Number(value)

  return {
    customerId: Number(form.customerId),
    senderName: form.senderName.trim(),
    senderPhone: form.senderPhone,
    senderAddress: form.senderAddress.trim(),
    receiverName: form.receiverName.trim(),
    receiverPhone: form.receiverPhone,
    receiverAddress: form.receiverAddress.trim(),
    note: form.note.trim() || null,
    declaredValue: nullableNumber(form.declaredValue),
    codAmount: nullableNumber(form.codAmount),
    estimatedFee: nullableNumber(form.estimatedFee),
    saveAsDraft: form.saveAsDraft,
    parcels: form.parcels.map((parcel) => ({
      description: parcel.description.trim(),
      quantity: Number(parcel.quantity),
      weightGram: nullableNumber(parcel.weightGram),
      lengthCm: nullableNumber(parcel.lengthCm),
      widthCm: nullableNumber(parcel.widthCm),
      heightCm: nullableNumber(parcel.heightCm),
    })),
  }
}

function ShippingRequestForm({
  isSubmitting,
  serverFieldErrors,
  onClearServerErrors,
  onSubmit,
}) {
  const [form, setForm] = useState(createInitialForm)
  const [clientErrors, setClientErrors] = useState({})
  const errors = { ...serverFieldErrors, ...clientErrors }

  function updateField(field, value) {
    setForm((current) => ({ ...current, [field]: value }))
    setClientErrors((current) => {
      const next = { ...current }
      delete next[field]
      return next
    })
    onClearServerErrors()
  }

  function updateParcel(index, field, value) {
    setForm((current) => ({
      ...current,
      parcels: current.parcels.map((parcel, parcelIndex) =>
        parcelIndex === index ? { ...parcel, [field]: value } : parcel,
      ),
    }))
    setClientErrors((current) => {
      const next = { ...current }
      delete next[`parcels[${index}].${field}`]
      return next
    })
    onClearServerErrors()
  }

  function handleSubmit(event) {
    event.preventDefault()
    const nextErrors = validateForm(form)
    setClientErrors(nextErrors)
    onClearServerErrors()
    if (Object.keys(nextErrors).length > 0) return
    onSubmit(toPayload(form))
  }

  function addParcel() {
    setForm((current) => ({
      ...current,
      parcels: [
        ...current.parcels,
        { description: '', quantity: '1', weightGram: '', lengthCm: '', widthCm: '', heightCm: '' },
      ],
    }))
    setClientErrors({})
    onClearServerErrors()
  }

  function removeParcel(index) {
    setForm((current) => ({
      ...current,
      parcels: current.parcels.filter((_, parcelIndex) => parcelIndex !== index),
    }))
    setClientErrors({})
    onClearServerErrors()
  }

  return (
    <form className="request-form" noValidate onSubmit={handleSubmit}>
      <section className="form-section">
        <div className="section-heading">
          <div>
            <span className="section-number">01</span>
            <h2>Thông tin người gửi</h2>
          </div>
          <span className="section-tag">Cá nhân</span>
        </div>
        <div className="field-grid">
          <FormField
            id="customerId"
            label="Mã Customer người gửi"
            required
            hint="Hồ sơ phải tồn tại và đang ACTIVE."
            error={errors.customerId}
          >
            {(describedBy, invalid) => (
              <input
                id="customerId"
                type="number"
                min="1"
                step="1"
                value={form.customerId}
                onChange={(event) => updateField('customerId', event.target.value)}
                aria-invalid={invalid}
                aria-describedby={describedBy}
                placeholder="Nhập mã Customer"
                disabled={isSubmitting}
              />
            )}
          </FormField>
          <FormField id="senderName" label="Họ và tên" required error={errors.senderName}>
            {(describedBy, invalid) => (
              <input
                id="senderName"
                type="text"
                maxLength="150"
                value={form.senderName}
                onChange={(event) => updateField('senderName', event.target.value)}
                aria-invalid={invalid}
                aria-describedby={describedBy}
                placeholder="Tên người gửi"
                disabled={isSubmitting}
              />
            )}
          </FormField>
          <FormField id="senderPhone" label="Số điện thoại" required error={errors.senderPhone}>
            {(describedBy, invalid) => (
              <input
                id="senderPhone"
                type="tel"
                maxLength="20"
                value={form.senderPhone}
                onChange={(event) => updateField('senderPhone', event.target.value)}
                aria-invalid={invalid}
                aria-describedby={describedBy}
                placeholder="Ví dụ: 090 123 4567"
                disabled={isSubmitting}
              />
            )}
          </FormField>
          <FormField id="senderAddress" label="Địa chỉ lấy hàng" required error={errors.senderAddress}>
            {(describedBy, invalid) => (
              <input
                id="senderAddress"
                type="text"
                maxLength="500"
                value={form.senderAddress}
                onChange={(event) => updateField('senderAddress', event.target.value)}
                aria-invalid={invalid}
                aria-describedby={describedBy}
                placeholder="Số nhà, đường, phường/xã, tỉnh/thành"
                disabled={isSubmitting}
              />
            )}
          </FormField>
        </div>
      </section>

      <section className="form-section">
        <div className="section-heading">
          <div>
            <span className="section-number">02</span>
            <h2>Thông tin người nhận</h2>
          </div>
          <span className="section-tag">Không cần tài khoản ATL</span>
        </div>
        <div className="field-grid">
          <FormField id="receiverName" label="Họ và tên" required error={errors.receiverName}>
            {(describedBy, invalid) => (
              <input
                id="receiverName"
                type="text"
                maxLength="150"
                value={form.receiverName}
                onChange={(event) => updateField('receiverName', event.target.value)}
                aria-invalid={invalid}
                aria-describedby={describedBy}
                placeholder="Tên người nhận"
                disabled={isSubmitting}
              />
            )}
          </FormField>
          <FormField id="receiverPhone" label="Số điện thoại" required error={errors.receiverPhone}>
            {(describedBy, invalid) => (
              <input
                id="receiverPhone"
                type="tel"
                maxLength="20"
                value={form.receiverPhone}
                onChange={(event) => updateField('receiverPhone', event.target.value)}
                aria-invalid={invalid}
                aria-describedby={describedBy}
                placeholder="Ví dụ: 091 234 5678"
                disabled={isSubmitting}
              />
            )}
          </FormField>
          <FormField id="receiverAddress" label="Địa chỉ giao hàng" required error={errors.receiverAddress}>
            {(describedBy, invalid) => (
              <input
                id="receiverAddress"
                type="text"
                maxLength="500"
                value={form.receiverAddress}
                onChange={(event) => updateField('receiverAddress', event.target.value)}
                aria-invalid={invalid}
                aria-describedby={describedBy}
                placeholder="Số nhà, đường, phường/xã, tỉnh/thành"
                disabled={isSubmitting}
              />
            )}
          </FormField>
        </div>
      </section>

      <ParcelEditor
        parcels={form.parcels}
        errors={errors}
        disabled={isSubmitting}
        onChange={updateParcel}
        onAdd={addParcel}
        onRemove={removeParcel}
      />

      <section className="form-section">
        <div className="section-heading">
          <div>
            <span className="section-number">04</span>
            <h2>Giá trị và ghi chú</h2>
          </div>
          <span className="optional-label">Không bắt buộc</span>
        </div>
        <div className="field-grid monetary-grid">
          {[
            { key: 'declaredValue', label: 'Giá trị khai báo (₫)' },
            { key: 'codAmount', label: 'Tiền thu hộ COD (₫)' },
            { key: 'estimatedFee', label: 'Phí dự kiến (₫)' },
          ].map(({ key, label }) => (
            <FormField key={key} id={key} label={label} error={errors[key]}>
              {(describedBy, invalid) => (
                <input
                  id={key}
                  type="number"
                  min="0"
                  step="0.01"
                  value={form[key]}
                  onChange={(event) => updateField(key, event.target.value)}
                  aria-invalid={invalid}
                  aria-describedby={describedBy}
                  placeholder="0"
                  disabled={isSubmitting}
                />
              )}
            </FormField>
          ))}
          <FormField id="note" label="Ghi chú" error={errors.note}>
            {(describedBy, invalid) => (
              <textarea
                id="note"
                rows="3"
                maxLength="500"
                value={form.note}
                onChange={(event) => updateField('note', event.target.value)}
                aria-invalid={invalid}
                aria-describedby={describedBy}
                placeholder="Hướng dẫn giao hàng (nếu có)"
                disabled={isSubmitting}
              />
            )}
          </FormField>
        </div>
        <label className="checkbox-field">
          <input
            type="checkbox"
            checked={form.saveAsDraft}
            onChange={(event) => updateField('saveAsDraft', event.target.checked)}
            disabled={isSubmitting}
          />
          <span>Lưu yêu cầu ở trạng thái nháp</span>
        </label>
      </section>

      {errors.parcels && <p className="field-error form-level-error" role="alert">{errors.parcels}</p>}

      <div className="form-actions">
        <p>Thông tin sẽ được gửi đến ATL để kiểm tra và tiếp nhận.</p>
        <button className="button button-primary submit-button" type="submit" disabled={isSubmitting}>
          {isSubmitting ? (
            <>
              <span className="spinner" aria-hidden="true" />
              Đang gửi yêu cầu...
            </>
          ) : (
            <>Gửi yêu cầu <span aria-hidden="true">→</span></>
          )}
        </button>
      </div>
    </form>
  )
}

export default ShippingRequestForm
