import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import { authApi } from '@/api'

export const useAuthStore = defineStore('auth', () => {
  const user = ref(null)
  const isAuthModalOpen = ref(false)
  const accessToken = ref(localStorage.getItem('accessToken') || null)

  const isLoggedIn = computed(() => !!accessToken.value)

  function openAuthModal() { isAuthModalOpen.value = true }
  function closeAuthModal() { isAuthModalOpen.value = false }

  async function sendOtp(email) {
    await authApi.sendOtp(email)
  }

  async function verifyOtp(email, code) {
    const { data } = await authApi.verifyOtp(email, code)
    accessToken.value = data.accessToken
    localStorage.setItem('accessToken', data.accessToken)
    localStorage.setItem('refreshToken', data.refreshToken)
    await fetchUser()
    closeAuthModal()
    return data
  }

  async function fetchUser() {
    if (!accessToken.value) return
    try {
      const { data } = await authApi.getMe()
      user.value = data
    } catch {
      logout()
    }
  }

  function logout() {
    user.value = null
    accessToken.value = null
    localStorage.removeItem('accessToken')
    localStorage.removeItem('refreshToken')
  }

  return { user, isLoggedIn, isAuthModalOpen, openAuthModal, closeAuthModal, sendOtp, verifyOtp, fetchUser, logout }
})
