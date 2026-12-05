import { shippingRequestClient } from './api.js'

const clientBase = '/api/v1/shipping-requests'
const adminBase = '/api/v1/admin/shipping-requests'

export async function createShippingRequest(payload) {
  const response = await shippingRequestClient.post(clientBase, payload)
  return response.data
}

export const shippingRequestService = {
  search: (params) => shippingRequestClient.get(adminBase, { params }).then(({ data }) => data),
  getById: (id) => shippingRequestClient.get(`${adminBase}/${id}`).then(({ data }) => data),
  create: (payload) => shippingRequestClient.post(adminBase, payload).then(({ data }) => data),
  update: (id, payload) => shippingRequestClient.put(`${adminBase}/${id}`, payload).then(({ data }) => data),
  submit: (id) => shippingRequestClient.post(`${adminBase}/${id}/submit`).then(({ data }) => data),
  accept: (id) => shippingRequestClient.post(`${adminBase}/${id}/accept`).then(({ data }) => data),
  reject: (id, rejectionReason) => shippingRequestClient.post(`${adminBase}/${id}/reject`, { rejectionReason }).then(({ data }) => data),
  cancel: (id) => shippingRequestClient.post(`${adminBase}/${id}/cancel`).then(({ data }) => data),
  deleteDraft: (id) => shippingRequestClient.delete(`${adminBase}/${id}`),
  addParcel: (requestId, payload) => shippingRequestClient.post(`${adminBase}/${requestId}/parcels`, payload).then(({ data }) => data),
  updateParcel: (parcelId, payload) => shippingRequestClient.put(`/api/v1/admin/shipping-request-parcels/${parcelId}`, payload).then(({ data }) => data),
  deleteParcel: (parcelId) => shippingRequestClient.delete(`/api/v1/admin/shipping-request-parcels/${parcelId}`),
}
