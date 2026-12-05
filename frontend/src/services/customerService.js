import { customerClient } from './api.js'

const customerBase = '/api/v1/customers'

export const customerService = {
  search: (params) => customerClient.get(customerBase, { params }).then(({ data }) => data),
  getById: (id) => customerClient.get(`${customerBase}/${id}`).then(({ data }) => data),
  create: (payload) => customerClient.post(customerBase, payload).then(({ data }) => data),
  update: (id, payload) => customerClient.put(`${customerBase}/${id}`, payload).then(({ data }) => data),
  updateStatus: (id, status) => customerClient.patch(`${customerBase}/${id}/status`, { status }).then(({ data }) => data),
  deactivate: (id) => customerClient.delete(`${customerBase}/${id}`),
  addresses: (customerId, includeInactive = false) => customerClient.get(`${customerBase}/${customerId}/addresses`, { params: { includeInactive } }).then(({ data }) => data),
  createAddress: (customerId, payload) => customerClient.post(`${customerBase}/${customerId}/addresses`, payload).then(({ data }) => data),
  updateAddress: (id, payload) => customerClient.put(`/api/v1/addresses/${id}`, payload).then(({ data }) => data),
  deactivateAddress: (id) => customerClient.delete(`/api/v1/addresses/${id}`),
}
