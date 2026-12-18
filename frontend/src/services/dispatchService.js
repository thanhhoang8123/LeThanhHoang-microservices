import { dispatchClient } from './api.js'

const DRIVERS_ENDPOINT = '/api/v1/admin/drivers'
const TASKS_ENDPOINT = '/api/v1/admin/delivery-tasks'

export const dispatchService = {
  async searchDrivers(params = {}, signal) {
    const response = await dispatchClient.get(DRIVERS_ENDPOINT, { params, signal })
    return response.data
  },

  async createDriver(payload) {
    const response = await dispatchClient.post(DRIVERS_ENDPOINT, payload)
    return response.data
  },

  async updateDriver(id, payload) {
    const response = await dispatchClient.put(`${DRIVERS_ENDPOINT}/${id}`, payload)
    return response.data
  },

  async deleteDriver(id) {
    await dispatchClient.delete(`${DRIVERS_ENDPOINT}/${id}`)
  },

  async searchTasks(params = {}, signal) {
    const response = await dispatchClient.get(TASKS_ENDPOINT, { params, signal })
    return response.data
  },

  async assignDriver(taskId, payload) {
    const response = await dispatchClient.post(`${TASKS_ENDPOINT}/${taskId}/assign`, payload)
    return response.data
  },

  async updateTaskStatus(taskId, payload) {
    const response = await dispatchClient.patch(`${TASKS_ENDPOINT}/${taskId}/status`, payload)
    return response.data
  },
}
