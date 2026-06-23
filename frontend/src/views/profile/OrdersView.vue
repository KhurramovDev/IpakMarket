<template>
  <div class="orders-view">
    <h2 class="sub-page-title">Mening buyurtmalarim</h2>

    <div v-if="loading" class="loading-center">
      <div class="spinner"></div>
    </div>

    <!-- Empty state -->
    <div v-else-if="orders.length === 0" class="empty-state">
      <span class="empty-state-icon">📦</span>
      <h3 class="empty-state-title">Buyurtmalar mavjud emas</h3>
      <p class="empty-state-text">Siz hali hech narsa buyurtma qilmadingiz.</p>
      <RouterLink to="/catalog" class="btn btn-primary">Xarid qilishni boshlash</RouterLink>
    </div>

    <!-- Orders list -->
    <div v-else class="orders-list">
      <div v-for="order in orders" :key="order.id" class="order-card-profile">
        <div class="order-card-profile__header">
          <div>
            <span class="order-num">Raqam: <strong>{{ order.orderNumber }}</strong></span>
            <span class="order-date">{{ formatDate(order.createdAt) }}</span>
          </div>
          <span class="status" :class="`status-${order.status.toLowerCase()}`">
            {{ getStatusLabel(order.status) }}
          </span>
        </div>

        <div class="order-card-profile__details">
          <div class="detail-item">
            <span>To'lov turi:</span>
            <strong>{{ getPaymentMethodLabel(order.paymentMethod) }}</strong>
          </div>
          <div class="detail-item">
            <span>To'lov holati:</span>
            <span class="payment-status-badge" :class="order.paymentStatus.toLowerCase()">
              {{ getPaymentStatusLabel(order.paymentStatus) }}
            </span>
          </div>
          <div class="detail-item">
            <span>Yetkazib berish:</span>
            <strong>{{ order.deliveryMethod === 'COURIER' ? 'Kuryer orqali' : 'Topshirish punktidan' }}</strong>
          </div>
          <div class="detail-item price-item">
            <span>Umumiy summa:</span>
            <strong class="order-total">{{ formatPrice(order.finalAmount) }} so'm</strong>
          </div>
        </div>

        <div class="order-card-profile__footer">
          <RouterLink :to="`/profile/orders/${order.id}`" class="btn btn-outline btn-sm">
            Tafsilotlar
          </RouterLink>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { profileApi } from '@/api'

const orders = ref([])
const loading = ref(true)

function formatPrice(n) {
  return Number(n).toLocaleString('uz-UZ')
}

function formatDate(dateStr) {
  if (!dateStr) return ''
  const date = new Date(dateStr)
  return date.toLocaleDateString('uz-UZ', {
    year: 'numeric',
    month: 'long',
    day: 'numeric',
    hour: '2-digit',
    minute: '2-digit'
  })
}

function getStatusLabel(status) {
  if (status === 'PENDING') return 'Kutilmoqda'
  if (status === 'PROCESSING') return 'Tayyorlanmoqda'
  if (status === 'SHIPPED') return 'Yo\'lda / Yetkazilmoqda'
  if (status === 'DELIVERED') return 'Yetkazib berildi'
  if (status === 'CANCELLED') return 'Bekor qilindi'
  return status
}

function getPaymentStatusLabel(status) {
  if (status === 'PAID') return 'To\'landi'
  if (status === 'UNPAID') return 'To\'lanmagan'
  if (status === 'FAILED') return 'Xato'
  return status
}

function getPaymentMethodLabel(method) {
  if (method === 'CASH') return 'Naqd pul / Terminal'
  if (method === 'CLICK') return 'Click'
  if (method === 'PAYME') return 'Payme'
  if (method === 'TURON_INSTALLMENT') return 'Turon muddatli to\'lov'
  return method
}

async function loadOrders() {
  loading.value = true
  try {
    const { data } = await profileApi.getOrders()
    // Sort descending by date
    orders.value = (data || []).sort((a, b) => new Date(b.createdAt) - new Date(a.createdAt))
  } catch (err) {
    console.error('Failed to load orders')
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  loadOrders()
})
</script>

<style scoped>
.sub-page-title {
  font-size: 20px;
  font-weight: 800;
  color: var(--text-primary);
  margin-bottom: 24px;
  border-bottom: 1.5px solid var(--border-light);
  padding-bottom: 12px;
}

.orders-list {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.order-card-profile {
  border: 1px solid var(--border-light);
  border-radius: var(--radius-lg);
  overflow: hidden;
  background: white;
  transition: var(--transition);
}
.order-card-profile:hover {
  border-color: var(--primary-light);
  box-shadow: var(--shadow-sm);
}

.order-card-profile__header {
  background: var(--bg-light);
  padding: 16px 20px;
  border-bottom: 1px solid var(--border-light);
  display: flex;
  justify-content: space-between;
  align-items: center;
  flex-wrap: wrap;
  gap: 12px;
}
.order-num {
  font-size: 14px;
}
.order-date {
  font-size: 12px;
  color: var(--text-secondary);
  margin-left: 12px;
}

.order-card-profile__details {
  padding: 20px;
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(180px, 1fr));
  gap: 16px;
  border-bottom: 1px solid var(--border-light);
}

.detail-item {
  display: flex;
  flex-direction: column;
  gap: 4px;
  font-size: 13px;
  color: var(--text-secondary);
}
.detail-item strong, .detail-item span.payment-status-badge {
  font-size: 14px;
  color: var(--text-primary);
}

.payment-status-badge {
  font-weight: 700;
}
.payment-status-badge.paid {
  color: var(--success) !important;
}
.payment-status-badge.unpaid {
  color: var(--warning) !important;
}
.payment-status-badge.failed {
  color: var(--error) !important;
}

.price-item {
  color: var(--text-primary);
}
.order-total {
  font-size: 18px !important;
  color: var(--primary) !important;
  font-weight: 800;
}

.order-card-profile__footer {
  padding: 12px 20px;
  display: flex;
  justify-content: flex-end;
}
</style>
