import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import { cartApi } from '@/api'

function ensureSessionId() {
  let id = localStorage.getItem('sessionId')
  if (!id) { id = crypto.randomUUID(); localStorage.setItem('sessionId', id) }
  return id
}

export const useCartStore = defineStore('cart', () => {
  const cart = ref({ id: null, items: [], totalAmount: 0, discountAmount: 0, finalAmount: 0 })
  const loading = ref(false)

  const itemCount = computed(() => cart.value.items?.reduce((s, i) => s + i.quantity, 0) || 0)

  ensureSessionId()

  async function fetchCart() {
    loading.value = true
    try {
      const { data } = await cartApi.getCart()
      cart.value = data
    } catch { /* guest cart empty */ }
    finally { loading.value = false }
  }

  async function addItem(productId, variantId = null, quantity = 1) {
    const { data } = await cartApi.addItem({ productId, variantId, quantity })
    cart.value = data
  }

  async function updateItem(id, quantity) {
    const { data } = await cartApi.updateItem(id, quantity)
    cart.value = data
  }

  async function removeItem(id) {
    const { data } = await cartApi.removeItem(id)
    cart.value = data
  }

  return { cart, loading, itemCount, fetchCart, addItem, updateItem, removeItem }
})
