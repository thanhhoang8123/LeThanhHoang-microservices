import axios from 'axios'

function createApiClient(environmentKey, fallbackUrl) {
  const configuredUrl = import.meta.env[environmentKey]?.trim()
  return axios.create({
    baseURL: (configuredUrl || fallbackUrl).replace(/\/+$/, ''),
    timeout: 15000,
    headers: { Accept: 'application/json', 'Content-Type': 'application/json' },
  })
}

export const shippingRequestClient = createApiClient('VITE_API_BASE_URL', 'http://localhost:8082')
export const customerClient = createApiClient('VITE_CUSTOMER_API_BASE_URL', 'http://localhost:8081')
export const shipmentClient = createApiClient('VITE_SHIPMENT_API_BASE_URL', 'http://localhost:8083')
export const dispatchClient = createApiClient('VITE_DISPATCH_API_BASE_URL', 'http://localhost:8084')
