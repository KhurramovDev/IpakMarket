import axios from 'axios'

const api = axios.create({
  baseURL: '/api',
  timeout: 10000,
  headers: { 'Content-Type': 'application/json' }
})

// Har bir requestga token qo'shish
api.interceptors.request.use(config => {
  const token = localStorage.getItem('accessToken')
  if (token) config.headers.Authorization = `Bearer ${token}`
  const sessionId = localStorage.getItem('sessionId')
  if (sessionId) config.headers['X-Session-ID'] = sessionId
  return config
})

// Token muddati tugasa yangilash
api.interceptors.response.use(
  res => res,
  async err => {
    if (err.response?.status === 401) {
      localStorage.removeItem('accessToken')
    }
    return Promise.reject(err)
  }
)

export default api

// === Auth ===
export const authApi = {
  sendOtp: (email) => api.post('/auth/send-otp', { email }),
  verifyOtp: (email, code) => api.post('/auth/verify-otp', { email, code }),
  getMe: () => api.get('/auth/me')
}

// === Catalog ===
export const catalogApi = {
  getCategoryTree: () => api.get('/categories/tree'),
  getHomeGrid: () => api.get('/categories/home-grid'),
  getActiveBanners: () => api.get('/banners/active'),
  getProducts: (params) => api.get('/products', { params }),
  getProduct: (slug) => api.get(`/products/${slug}`),
  search: (q) => api.get('/products/search', { params: { q } }),
  addReview: (id, data) => api.post(`/products/${id}/reviews`, data)
}

// === Cart ===
export const cartApi = {
  getCart: () => api.get('/cart'),
  addItem: (data) => api.post('/cart/items', data),
  updateItem: (id, quantity) => api.patch(`/cart/items/${id}`, null, { params: { quantity } }),
  removeItem: (id) => api.delete(`/cart/items/${id}`),
  mergeCart: () => api.post('/cart/merge')
}

// === Orders ===
export const orderApi = {
  preview: () => api.post('/orders/preview'),
  place: (data) => api.post('/orders', data),
  getPickupPoints: () => api.get('/pickup-points')
}

// === Profile ===
export const profileApi = {
  getOrders: () => api.get('/profile/orders'),
  getOrder: (id) => api.get(`/profile/orders/${id}`),
  getWallet: () => api.get('/profile/wallet'),
  getTransactions: () => api.get('/profile/wallet/transactions'),
  getNotifications: () => api.get('/profile/notifications'),
  markAllRead: () => api.post('/profile/notifications/read-all'),
  updateSettings: (data) => api.put('/profile/settings', data),
  getAddresses: () => api.get('/addresses'),
  addAddress: (data) => api.post('/addresses', data),
  deleteAddress: (id) => api.delete(`/addresses/${id}`)
}

// === Favorites ===
export const favApi = {
  getAll: () => api.get('/favorites'),
  add: (id) => api.post(`/favorites/${id}`),
  remove: (id) => api.delete(`/favorites/${id}`)
}

// === Static ===
export const staticApi = {
  getPage: (slug) => api.get(`/pages/${slug}`),
  getFooter: () => api.get('/settings/footer')
}
