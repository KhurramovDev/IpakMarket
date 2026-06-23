import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import api from '@/api'

export const useAdminStore = defineStore('admin', () => {
  const adminToken = ref(localStorage.getItem('adminToken') || null)
  const isAdminModalOpen = ref(false)
  const adminUser = ref(null)

  const isAdminLoggedIn = computed(() => !!adminToken.value)

  function openAdminModal() { isAdminModalOpen.value = true }
  function closeAdminModal() { isAdminModalOpen.value = false }

  async function adminLogin(email, password) {
    const { data } = await api.post('/auth/admin-login', { email, password })
    adminToken.value = data.accessToken
    localStorage.setItem('adminToken', data.accessToken)
    localStorage.setItem('adminRefreshToken', data.refreshToken)
    closeAdminModal()
    return data
  }

  function adminLogout() {
    adminToken.value = null
    adminUser.value = null
    localStorage.removeItem('adminToken')
    localStorage.removeItem('adminRefreshToken')
  }

  // API helper with admin token
  function adminApi() {
    return {
      getHeaders: () => ({ Authorization: `Bearer ${adminToken.value}` }),
      getProducts: (params) => api.get('/products', { params }),
      getCategories: () => api.get('/categories/tree'),
      createProduct: (data) => api.post('/admin/products', data, {
        headers: { Authorization: `Bearer ${adminToken.value}` }
      }),
      updateProduct: (id, data) => api.put(`/admin/products/${id}`, data, {
        headers: { Authorization: `Bearer ${adminToken.value}` }
      }),
      deleteProduct: (id) => api.delete(`/admin/products/${id}`, {
        headers: { Authorization: `Bearer ${adminToken.value}` }
      }),
      getOrders: () => api.get('/admin/orders', {
        headers: { Authorization: `Bearer ${adminToken.value}` }
      }),
      updateOrderStatus: (id, status) => api.patch(`/admin/orders/${id}/status`, null, {
        params: { status },
        headers: { Authorization: `Bearer ${adminToken.value}` }
      }),
      createCategory: (data) => api.post('/admin/categories', data, {
        headers: { Authorization: `Bearer ${adminToken.value}` }
      }),
    }
  }

  return {
    adminToken, adminUser, isAdminLoggedIn, isAdminModalOpen,
    openAdminModal, closeAdminModal, adminLogin, adminLogout, adminApi
  }
})
