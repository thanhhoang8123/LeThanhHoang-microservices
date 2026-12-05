import FormField from './FormField.jsx'

const parcelFields = [
  { key: 'description', label: 'Mô tả kiện hàng', type: 'text', required: true, maxLength: 255 },
  { key: 'quantity', label: 'Số lượng', type: 'number', required: true, min: 1, max: 2147483647, step: 1 },
  { key: 'weightGram', label: 'Khối lượng (gram)', type: 'number', min: 1, step: 1 },
  { key: 'lengthCm', label: 'Dài (cm)', type: 'number', min: 0.01, step: 0.01 },
  { key: 'widthCm', label: 'Rộng (cm)', type: 'number', min: 0.01, step: 0.01 },
  { key: 'heightCm', label: 'Cao (cm)', type: 'number', min: 0.01, step: 0.01 },
]

function ParcelEditor({ parcels, errors, disabled, onChange, onAdd, onRemove }) {
  return (
    <section className="form-section">
      <div className="section-heading">
        <div>
          <span className="section-number">03</span>
          <h2>Thông tin kiện hàng</h2>
        </div>
        <button className="button button-secondary button-small" type="button" onClick={onAdd} disabled={disabled}>
          <span aria-hidden="true">+</span> Thêm kiện
        </button>
      </div>

      <div className="parcel-list">
        {parcels.map((parcel, index) => (
          <fieldset className="parcel-card" key={index} disabled={disabled}>
            <div className="parcel-heading">
              <legend>Kiện {index + 1}</legend>
              {parcels.length > 1 && (
                <button
                  className="text-button"
                  type="button"
                  onClick={() => onRemove(index)}
                  aria-label={`Xóa kiện ${index + 1}`}
                >
                  Xóa kiện
                </button>
              )}
            </div>
            <div className="field-grid parcel-grid">
              {parcelFields.map((field) => {
                const errorKey = `parcels[${index}].${field.key}`
                const id = `parcel-${index}-${field.key}`
                return (
                  <FormField
                    key={field.key}
                    id={id}
                    label={field.label}
                    required={field.required}
                    error={errors[errorKey]}
                  >
                    {(describedBy, invalid) => (
                      <input
                        id={id}
                        type={field.type}
                        min={field.min}
                        step={field.step}
                        maxLength={field.maxLength}
                        value={parcel[field.key]}
                        onChange={(event) => onChange(index, field.key, event.target.value)}
                        aria-invalid={invalid}
                        aria-describedby={describedBy}
                        placeholder={field.type === 'text' ? 'Ví dụ: Quần áo, tài liệu...' : ''}
                      />
                    )}
                  </FormField>
                )
              })}
            </div>
          </fieldset>
        ))}
      </div>
    </section>
  )
}

export default ParcelEditor
