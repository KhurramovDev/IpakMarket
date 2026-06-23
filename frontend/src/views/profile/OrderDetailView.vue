<template>
  <div class="order-detail-view">
    <div class="detail-header">
      <RouterLink to="/profile/orders" class="back-link">← Buyurtmalar ro'yxati</RouterLink>
      <h2 class="sub-page-title" v-if="order">Buyurtma #{{ order.orderNumber }}</h2>
    </div>

    <div v-if="loading" class="loading-center">
      <div class="spinner"></div>
    </div>

    <div v-else-if="!order" class="empty-state">
      <span class="empty-state-icon">⚠️</span>
      <h3 class="empty-state-title">Buyurtma topilmadi</h3>
    </div>

    <div v-else class="order-detail-content">
      <!-- 1. Grid of information blocks -->
      <div class="info-blocks-grid">
        <div class="info-block">
          <h4>Holat</h4>
          <span class="status" :class="`status-${order.status.toLowerCase()}`">
            {{ getStatusLabel(order.status) }}
          </span>
          <p class="date-info">Yaratilgan vaqt: {{ formatDate(order.createdAt) }}</p>
        </div>

        <div class="info-block">
          <h4>To'lov</h4>
          <div class="summary-line">
            <span>Usul:</span>
            <strong>{{ getPaymentMethodLabel(order.paymentMethod) }}</strong>
          </div>
          <div class="summary-line">
            <span>Holat:</span>
            <span class="payment-status-badge" :class="order.paymentStatus.toLowerCase()">
              {{ getPaymentStatusLabel(order.paymentStatus) }}
            </span>
          </div>
        </div>

        <div class="info-block">
          <h4>Yetkazib berish</h4>
          <div class="summary-line">
            <span>Usul:</span>
            <strong>{{ order.deliveryMethod === 'COURIER' ? 'Kuryer orqali' : 'Topshirish punktidan' }}</strong>
          </div>
          
          <div class="delivery-address-details" v-if="order.deliveryMethod === 'COURIER' && order.deliveryAddress">
            <p>{{ order.deliveryAddress.region }}, {{ order.deliveryAddress.city }}</p>
            <p>{{ order.deliveryAddress.street }}, {{ order.deliveryAddress.house }}</p>
          </div>
          <div class="delivery-address-details" v-else-if="order.deliveryMethod === 'PICKUP' && order.pickupPoint">
            <strong>{{ order.pickupPoint.name }}</strong>
            <p>{{ order.pickupPoint.city }}, {{ order.pickupPoint.address }}</p>
            <p class="working-hours" v-if="order.pickupPoint.workingHours">Ish vaqti: {{ order.pickupPoint.workingHours }}</p>
          </div>
        </div>
      </div>

      <!-- 2. Ordered Items Table -->
      <div class="items-section">
        <h3>Sotib olingan mahsulotlar</h3>
        <div class="items-list">
          <div v-for="item in order.items" :key="item.id" class="order-item-row">
            <div class="item-details">
              <span class="item-name">{{ item.productNameSnapshot }}</span>
              <span class="item-sku" v-if="item.product?.sku">Kod: {{ item.product.sku }}</span>
            </div>
            <div class="item-calc">
              <span>{{ formatPrice(item.priceSnapshot) }} so'm × {{ item.quantity }}</span>
            </div>
            <div class="item-total">
              <strong>{{ formatPrice(item.priceSnapshot * item.quantity) }} so'm</strong>
            </div>
          </div>
        </div>
      </div>

      <!-- 3. Final billing summary -->
      <div class="billing-summary">
        <div class="billing-box">
          <div class="summary-row">
            <span>Jami qiymat:</span>
            <span>{{ formatPrice(order.totalAmount) }} so'm</span>
          </div>
          <div class="summary-row discount" v-if="order.discountAmount > 0">
            <span>Chegirma:</span>
            <span>-{{ formatPrice(order.discountAmount) }} so'm</span>
          </div>
          <div class="summary-row total">
            <span>Yakuniy summa:</span>
            <span class="total-val">{{ formatPrice(order.finalAmount) }} so'm</span>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import { profileApi } from '@/api'

const route = useRoute()
const order = ref(null)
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

async function loadOrder() {
  loading.value = true
  try {
    const { data } = await profileApi.getOrder(route.params.id)
    order.value = data
  } catch (err) {
    console.error('Failed to load order details')
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  loadOrder()
})
</script>

<style scoped>
.back-link {
  display: inline-block;
  font-size: 13px;
  color: var(--primary);
  margin-bottom: 12px;
  text-decoration: none;
  font-weight: 600;
}
.back-link:hover {
  text-decoration: underline;
}

.sub-page-title {
  font-size: 20px;
  font-weight: 800;
  color: var(--text-primary);
  margin-bottom: 24px;
  border-bottom: 1.5px solid var(--border-light);
  padding-bottom: 12px;
}

.info-blocks-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(220px, 1fr));
  gap: 20px;
  margin-bottom: 30px;
}

.info-block {
  background: var(--bg-light);
  border-radius: var(--radius-md);
  padding: 16px;
  border: 1px solid var(--border-light);
}
.info-block h4 {
  font-size: 14px;
  color: var(--text-secondary);
  text-transform: uppercase;
  margin-bottom: 10px;
}
.date-info {
  font-size: 11px;
  color: var(--text-light);
  margin-top: 8px;
}

.summary-line {
  display: flex;
  justify-content: space-between;
  font-size: 13px;
  margin-bottom: 6px;
}

.payment-status-badge {
  font-weight: 700;
}
.payment-status-badge.paid {
  color: var(--success);
}
.payment-status-badge.unpaid {
  color: var(--warning);
}
.payment-status-badge.failed {
  color: var(--error);
}

.delivery-address-details {
  font-size: 13px;
  margin-top: 8px;
  line-height: 1.5;
}
.working-hours {
  font-size: 11px;
  color: var(--text-secondary);
  margin-top: 4px;
}

/* Purchased Items */
.items-section {
  margin-bottom: 30px;
}
.items-section h3 {
  font-size: 16px;
  font-weight: 700;
  margin-bottom: 14px;
  color: var(--text-primary);
}

.items-list {
  border: 1px solid var(--border-light);
  border-radius: var(--radius-md);
  background: white;
}
.order-item-row {
  display: grid;
  grid-template-columns: 2fr 1fr 1fr;
  padding: 16px 20px;
  border-bottom: 1px solid var(--border-light);
  align-items: center;
  font-size: 14px;
}
.order-item-row:last-child {
  border-bottom: none;
}
.item-details {
  display: flex;
  flex-direction: column;
  gap: 4px;
}
.item-name {
  font-weight: 600;
  color: var(--text-primary);
}
.item-sku {
  font-size: 11px;
  color: var(--text-light);
}
.item-calc {
  color: var(--text-secondary);
  text-align: center;
}
.item-total {
  text-align: right;
}

/* Billing */
.billing-summary {
  display: flex;
  justify-content: flex-end;
}
.billing-box {
  width: 320px;
  background: var(--bg-light);
  border-radius: var(--radius-md);
  padding: 16px;
  border: 1px solid var(--border-light);
  display: flex;
  flex-direction: column;
  gap: 10px;
  font-size: 14px;
}
.billing-box .summary-row {
  display: flex;
  justify-content: space-between;
  color: var(--text-secondary);
}
.billing-box .summary-row.discount {
  color: var(--error);
}
.billing-box .summary-row.total {
  font-weight: 800;
  color: var(--text-primary);
  margin-top: 8px;
  border-top: 1px dashed var(--border);
  padding-top: 8px;
}
.total-val {
  font-size: 18px;
  color: var(--primary);
  font-weight: 800;
}
</style>
