const clientStatusMessages = {
  404: 'Không tìm thấy hồ sơ Customer người gửi. Vui lòng kiểm tra lại mã Customer.',
  409: 'Hồ sơ Customer người gửi chưa ở trạng thái ACTIVE nên yêu cầu chưa được tạo.',
  502: 'Customer Service phản hồi không hợp lệ. Vui lòng thử lại sau.',
  503: 'Tạm thời không kết nối được Customer Service. Yêu cầu chưa được tạo; vui lòng thử lại sau.',
}

export function normalizeApiError(error) {
  const response = error?.response
  if (!response) return { message: 'Không thể kết nối Shipping Request Service. Vui lòng kiểm tra dịch vụ và thử lại.', fieldErrors: {} }

  const data = response.data ?? {}
  return {
    message: clientStatusMessages[response.status] ?? data.message ?? `Không thể tạo yêu cầu (HTTP ${response.status}). Vui lòng thử lại.`,
    fieldErrors: data.fieldErrors && typeof data.fieldErrors === 'object' ? data.fieldErrors : {},
  }
}

export function getApiErrorMessage(error) {
  const data = error?.response?.data
  if (data?.fieldErrors) return Object.values(data.fieldErrors).join(' ')
  return data?.message || error?.message || 'Không thể hoàn thành thao tác.'
}
