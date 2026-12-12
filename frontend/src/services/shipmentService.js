import { shipmentClient } from './api.js'

const ADMIN_SHIPMENTS_ENDPOINT = '/api/v1/admin/shipments'

export const shipmentService = {
  async search(params = {}) {
    const response = await shipmentClient.get(ADMIN_SHIPMENTS_ENDPOINT, { params })
    return response.data
  },

  async getById(id) {
    const response = await shipmentClient.get(`${ADMIN_SHIPMENTS_ENDPOINT}/${id}`)
    return response.data
  },

  async getBySourceRequest(requestId) {
    const response = await shipmentClient.get(`${ADMIN_SHIPMENTS_ENDPOINT}/by-source-request/${requestId}`)
    return response.data
  },

  async getByTrackingNumber(trackingNumber) {
    const response = await shipmentClient.get(`${ADMIN_SHIPMENTS_ENDPOINT}/by-tracking/${encodeURIComponent(trackingNumber)}`)
    return response.data
  },

  async updateStatus(id, status) {
    const response = await shipmentClient.patch(`${ADMIN_SHIPMENTS_ENDPOINT}/${id}/status`, { status })
    return response.data
  },
}
