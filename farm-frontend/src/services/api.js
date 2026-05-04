import axios from 'axios'

const api = axios.create({
  baseURL: '/api',
  timeout: 30000,
  headers: {
    'Content-Type': 'application/json',
  },
})

api.interceptors.request.use(
  (config) => {
    const token = localStorage.getItem('token')
    if (token) {
      config.headers.Authorization = `Bearer ${token}`
    }
    const userId = localStorage.getItem('userId')
    if (userId) {
      config.headers['X-User-Id'] = userId
    }
    return config
  },
  (error) => {
    return Promise.reject(error)
  }
)

api.interceptors.response.use(
  (response) => {
    const { data } = response
    if (data.code === 200) {
      return data
    }
    return Promise.reject(new Error(data.message || '请求失败'))
  },
  (error) => {
    return Promise.reject(error)
  }
)

export const farmApi = {
  getList: (params) => api.get('/farms', { params }),
  getById: (id) => api.get(`/farms/${id}`),
  create: (data) => api.post('/farms', data),
  update: (id, data) => api.put(`/farms/${id}`, data),
  approve: (id) => api.put(`/farms/${id}/approve`),
  suspend: (id) => api.put(`/farms/${id}/suspend`),
}

export const productApi = {
  getList: (params) => api.get('/products', { params }),
  getById: (id) => api.get(`/products/${id}`),
  create: (data, farmId) => api.post('/products', data, { params: { farmId } }),
  update: (id, data) => api.put(`/products/${id}`, data),
  list: (id) => api.put(`/products/${id}/list`),
  offShelf: (id) => api.put(`/products/${id}/off-shelf`),
  canList: (id) => api.get(`/products/${id}/can-list`),
}

export const traceApi = {
  getInfo: (code) => api.get(`/trace/${code}`),
  getTimeline: (code) => api.get(`/trace/${code}/timeline`),
}

export const traceCodeApi = {
  batchGenerate: (productId, data) => api.post(`/products/${productId}/trace-codes`, data),
  getList: (productId, params) => api.get(`/products/${productId}/trace-codes`, { params }),
  getByCode: (productId, code) => api.get(`/products/${productId}/trace-codes/code/${code}`),
  getQRCode: (productId, id) => api.get(`/products/${productId}/trace-codes/${id}/qrcode`),
  export: (productId, data) => api.post(`/products/${productId}/trace-codes/export`, data),
}

export const productionRecordApi = {
  create: (productId, data) => api.post(`/products/${productId}/production-records`, data),
  getList: (productId) => api.get(`/products/${productId}/production-records`),
  getById: (productId, id) => api.get(`/products/${productId}/production-records/${id}`),
  update: (productId, id, data) => api.put(`/products/${productId}/production-records/${id}`, data),
  delete: (productId, id) => api.delete(`/products/${productId}/production-records/${id}`),
}

export const qualityTestApi = {
  create: (productId, data) => api.post(`/products/${productId}/quality-tests`, data),
  getList: (productId) => api.get(`/products/${productId}/quality-tests`),
  getById: (productId, id) => api.get(`/products/${productId}/quality-tests/${id}`),
  update: (productId, id, data) => api.put(`/products/${productId}/quality-tests/${id}`, data),
  delete: (productId, id) => api.delete(`/products/${productId}/quality-tests/${id}`),
}

export const orderApi = {
  create: (data) => api.post('/orders', data),
  getMyList: (params) => api.get('/orders/mine', { params }),
  getById: (id) => api.get(`/orders/${id}`),
  confirm: (id) => api.put(`/orders/${id}/confirm`),
  ship: (id, data) => api.put(`/orders/${id}/ship`, data),
  deliver: (id) => api.put(`/orders/${id}/deliver`),
  cancel: (id) => api.put(`/orders/${id}/cancel`),
  review: (id, data) => api.post(`/orders/${id}/review`, data),
  getFarmOrders: (farmId, params) => api.get(`/farms/${farmId}/orders`, { params }),
}

export const statsApi = {
  getAll: () => api.get('/stats'),
  getProductSalesRank: (limit = 10) => api.get('/stats/products/sales-rank', { params: { limit } }),
  getFarmSalesRank: (limit = 10) => api.get('/stats/farms/sales-rank', { params: { limit } }),
  getTraceQueryStats: (params) => api.get('/stats/trace-queries', { params }),
  getCategoryDistribution: () => api.get('/stats/category-distribution'),
  getOrderStatusDistribution: () => api.get('/stats/orders/status-distribution'),
  getFarmStatusDistribution: () => api.get('/stats/farms/status-distribution'),
}

export default api
