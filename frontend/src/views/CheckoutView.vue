<template>
  <div class="checkout-page">
    <div class="container">
      <div v-if="orderSuccess" class="success-screen">
        <div class="success-card">
          <span class="success-icon">🎉</span>
          <h2>Buyurtma muvaffaqiyatli qabul qilindi!</h2>
          <p class="order-number-text">Buyurtma raqami: <strong>{{ createdOrder.orderNumber }}</strong></p>
          <p class="success-desc">Tez orada operatorimiz siz bilan bog'lanadi va yetkazib berish tafsilotlarini tasdiqlaydi.</p>

          <div class="order-summary-card">
            <div class="summary-line">
              <span>Umumiy summa:</span>
              <strong>{{ formatPrice(createdOrder.finalAmount) }} so'm</strong>
            </div>
            <div class="summary-line">
              <span>Yetkazib berish:</span>
              <span>{{ createdOrder.deliveryMethod === 'COURIER' ? 'Kuryer orqali' : 'Topshirish punktidan olib ketish' }}</span>
            </div>
            <div class="summary-line">
              <span>To'lov turi:</span>
              <span>{{ getPaymentMethodLabel(createdOrder.paymentMethod) }}</span>
            </div>
          </div>

          <!-- Webhook Simulation for Online Payments -->
          <div class="payment-simulation" v-if="showPaymentSimulation">
            <h3>💳 To'lovni simulyatsiya qilish (Click/Payme)</h3>
            <p>Hozirgi to'lov holati: <span class="status status-pending">Kutilmoqda</span></p>
            <p class="sim-help">Lokal test qilish uchun quyidagi tugmani bosib to'lov webhookini chaqirishingiz mumkin.</p>
            <button class="btn btn-primary" @click="simulatePayment" :disabled="simulating">
              <span v-if="simulating" class="spinner-sm"></span>
              <span v-else>Muvaffaqiyatli to'lash (Simulyatsiya)</span>
            </button>
          </div>

          <div class="success-actions">
            <RouterLink to="/profile/orders" class="btn btn-primary">Buyurtmalar tarixi</RouterLink>
            <RouterLink to="/" class="btn btn-outline">Bosh sahifaga qaytish</RouterLink>
          </div>
        </div>
      </div>

      <div v-else class="checkout-layout">
        <!-- Main Form -->
        <div class="checkout-form">
          <h1 class="page-title">Buyurtmani rasmiylashtirish</h1>

          <!-- 1-Blok: Shaxsiy ma'lumotlar -->
          <section class="checkout-section">
            <h2 class="section-title">1. Shaxsiy ma'lumotlar</h2>
            <div class="form-grid">
              <div class="form-group">
                <label class="form-label">Foydalanuvchi</label>
                <input type="text" :value="authStore.user?.fullName || 'Mehmon'" class="form-input" disabled />
              </div>
              <div class="form-group">
                <label class="form-label">Telefon raqam</label>
                <input type="text" :value="authStore.user?.phone || ''" class="form-input" disabled />
              </div>
            </div>
          </section>

          <!-- 2-Blok: Yetkazib berish usuli -->
          <section class="checkout-section">
            <h2 class="section-title">2. Yetkazib berish usuli</h2>
            <div class="delivery-methods">
              <button 
                type="button" 
                class="delivery-method-card" 
                :class="{ active: deliveryMethod === 'COURIER' }"
                @click="setDeliveryMethod('COURIER')"
              >
                <span class="method-icon">🚚</span>
                <div class="method-info">
                  <strong>Kuryer orqali</strong>
                  <span>Manzilga yetkazib berish</span>
                </div>
              </button>
              <button 
                type="button" 
                class="delivery-method-card" 
                :class="{ active: deliveryMethod === 'PICKUP' }"
                @click="setDeliveryMethod('PICKUP')"
              >
                <span class="method-icon">📍</span>
                <div class="method-info">
                  <strong>Topshirish punkti</strong>
                  <span>O'zingiz olib ketasiz</span>
                </div>
              </button>
            </div>

            <!-- Courier Details -->
            <div v-if="deliveryMethod === 'COURIER'" class="courier-details-wrap">
              <div v-if="addresses.length > 0" class="saved-addresses">
                <label class="form-label">Saqlangan manzillar</label>
                <div class="address-cards-grid">
                  <div 
                    v-for="addr in addresses" 
                    :key="addr.id" 
                    class="address-card"
                    :class="{ active: selectedAddressId === addr.id }"
                    @click="selectedAddressId = addr.id"
                  >
                    <span class="address-text">{{ addr.region }}, {{ addr.city }}, {{ addr.street }}, {{ addr.house }}-uy</span>
                  </div>
                  <div 
                    class="address-card address-card--new"
                    :class="{ active: selectedAddressId === 'new' }"
                    @click="selectedAddressId = 'new'"
                  >
                    <span>+ Yangi manzil kiritish</span>
                  </div>
                </div>
              </div>

              <div v-if="selectedAddressId === 'new' || addresses.length === 0" class="new-address-form">
                <div class="form-grid">
                  <div class="form-group">
                    <label class="form-label" for="region">Viloyat / Hudud</label>
                    <input type="text" id="region" v-model="region" placeholder="Masalan: Toshkent shahar" class="form-input" required />
                  </div>
                  <div class="form-group">
                    <label class="form-label" for="city">Shahar / Tuman</label>
                    <input type="text" id="city" v-model="city" placeholder="Masalan: Chilonzor tumani" class="form-input" required />
                  </div>
                </div>
                <div class="form-grid">
                  <div class="form-group">
                    <label class="form-label" for="street">Ko'cha / Mahalla</label>
                    <input type="text" id="street" v-model="street" placeholder="Masalan: Lutfiy ko'chasi" class="form-input" required />
                  </div>
                  <div class="form-group">
                    <label class="form-label" for="house">Uy / Xonadon</label>
                    <input type="text" id="house" v-model="house" placeholder="Masalan: 45-uy, 12-xonadon" class="form-input" required />
                  </div>
                </div>
              </div>
            </div>

            <!-- Pickup Details -->
            <div v-if="deliveryMethod === 'PICKUP'" class="pickup-details-wrap">
              <div class="form-group">
                <label class="form-label" for="pickup">Topshirish punktini tanlang</label>
                <select id="pickup" v-model="selectedPickupId" class="form-input" required>
                  <option value="" disabled>Punktni tanlang...</option>
                  <option v-for="p in pickupPoints" :key="p.id" :value="p.id">
                    {{ p.name }} ({{ p.city }}, {{ p.address }})
                  </option>
                </select>
              </div>
            </div>
          </section>

          <!-- 3-Blok: To'lov turi -->
          <section class="checkout-section">
            <h2 class="section-title">3. To'lov turi</h2>
            <div class="payment-methods">
              <label class="payment-method-label" :class="{ active: paymentMethod === 'CASH' }">
                <input type="radio" value="CASH" v-model="paymentMethod" class="radio-input" />
                <span class="payment-icon-sm">💵</span>
                <span class="payment-name">Naqd pul / Terminal</span>
              </label>

              <label class="payment-method-label" :class="{ active: paymentMethod === 'CLICK' }">
                <input type="radio" value="CLICK" v-model="paymentMethod" class="radio-input" />
                <span class="payment-icon-sm">🔵</span>
                <span class="payment-name">Click</span>
              </label>

              <label class="payment-method-label" :class="{ active: paymentMethod === 'PAYME' }">
                <input type="radio" value="PAYME" v-model="paymentMethod" class="radio-input" />
                <span class="payment-icon-sm">🟢</span>
                <span class="payment-name">Payme</span>
              </label>

              <label class="payment-method-label" :class="{ active: paymentMethod === 'TURON_INSTALLMENT' }">
                <input type="radio" value="TURON_INSTALLMENT" v-model="paymentMethod" class="radio-input" />
                <span class="payment-icon-sm">💳</span>
                <span class="payment-name">Turon muddatli to'lov</span>
              </label>
            </div>

            <!-- Installment terms -->
            <div v-if="paymentMethod === 'TURON_INSTALLMENT'" class="installment-terms">
              <label class="form-label">Muddatni tanlang</label>
              <div class="chips-group">
                <span 
                  class="chip" 
                  :class="{ active: installmentMonths === 3 }"
                  @click="installmentMonths = 3"
                >
                  3 oy
                </span>
                <span 
                  class="chip" 
                  :class="{ active: installmentMonths === 6 }"
                  @click="installmentMonths = 6"
                >
                  6 oy
                </span>
                <span 
                  class="chip" 
                  :class="{ active: installmentMonths === 12 }"
                  @click="installmentMonths = 12"
                >
                  12 oy
                </span>
              </div>
              <p class="installment-calc-text">
                Oylik to'lov: <strong>{{ formatPrice(calculatedMonthlyPayment) }} so'm / oyiga</strong>
              </p>
            </div>
          </section>
        </div>

        <!-- Order Summary Column -->
        <div class="checkout-summary">
          <div class="summary-box">
            <h3>Buyurtmangiz</h3>
            <div class="summary-items">
              <div v-for="item in cartStore.cart.items" :key="item.id" class="summary-item">
                <span class="item-name">{{ item.product.name }} (x{{ item.quantity }})</span>
                <span class="item-price">{{ formatPrice(item.product.price * item.quantity) }} so'm</span>
              </div>
            </div>

            <div class="divider"></div>

            <div class="summary-row">
              <span>Mahsulotlar summasi:</span>
              <span>{{ formatPrice(previewData?.totalAmount || cartStore.cart.totalAmount) }} so'm</span>
            </div>

            <div class="summary-row discount" v-if="previewData?.discountAmount > 0 || cartStore.cart.discountAmount > 0">
              <span>Tejov (chegirma):</span>
              <span>-{{ formatPrice(previewData?.discountAmount || cartStore.cart.discountAmount) }} so'm</span>
            </div>

            <div class="summary-row">
              <span>Yetkazib berish:</span>
              <span>{{ previewData?.deliveryCost > 0 ? `${formatPrice(previewData.deliveryCost)} so'm` : 'Bepul' }}</span>
            </div>

            <div class="divider"></div>

            <div class="summary-row total">
              <span>Yakuniy to'lov:</span>
              <span class="total-val">{{ formatPrice(previewData?.finalAmount || cartStore.cart.finalAmount) }} so'm</span>
            </div>

            <button 
              class="btn btn-primary btn-block place-order-btn" 
              @click="submitOrder" 
              :disabled="placing"
            >
              <span v-if="placing" class="spinner-sm"></span>
              <span v-else>Buyurtmani tasdiqlash</span>
            </button>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, computed, watch } from 'vue'
import { useRouter } from 'vue-router'
import axios from 'axios'
import { orderApi, profileApi } from '@/api'
import { useCartStore } from '@/stores/cart'
import { useToastStore } from '@/stores/toast'
import { useAuthStore } from '@/stores/auth'

const router = useRouter()
const cartStore = useCartStore()
const toastStore = useToastStore()
const authStore = useAuthStore()

const deliveryMethod = ref('COURIER') // COURIER or PICKUP
const paymentMethod = ref('CASH') // CASH, CLICK, PAYME, TURON_INSTALLMENT

// Addresses
const addresses = ref([])
const selectedAddressId = ref('new')
const region = ref('')
const city = ref('')
const street = ref('')
const house = ref('')

// Pickup points
const pickupPoints = ref([])
const selectedPickupId = ref('')

// Installment
const installmentMonths = ref(6)

// Preview and placing status
const previewData = ref(null)
const placing = ref(false)
const orderSuccess = ref(false)
const createdOrder = ref(null)

// Webhook simulation
const simulating = ref(false)

const showPaymentSimulation = computed(() => {
  return createdOrder.value && 
    (createdOrder.value.paymentMethod === 'CLICK' || createdOrder.value.paymentMethod === 'PAYME') &&
    createdOrder.value.paymentStatus === 'UNPAID'
})

const calculatedMonthlyPayment = computed(() => {
  const final = previewData.value?.finalAmount || cartStore.cart.finalAmount || 0
  return Math.ceil(Number(final) / installmentMonths.value)
})

function formatPrice(n) {
  return Number(n || 0).toLocaleString('uz-UZ')
}

function getPaymentMethodLabel(method) {
  if (method === 'CASH') return 'Naqd pul / Terminal'
  if (method === 'CLICK') return 'Click'
  if (method === 'PAYME') return 'Payme'
  if (method === 'TURON_INSTALLMENT') return 'Turon muddatli to\'lov'
  return method
}

async function loadData() {
  try {
    const [addrRes, pickupRes, previewRes] = await Promise.all([
      profileApi.getAddresses(),
      orderApi.getPickupPoints(),
      orderApi.preview()
    ])
    addresses.value = addrRes.data || []
    pickupPoints.value = pickupRes.data || []
    previewData.value = previewRes.data
    
    if (addresses.value.length > 0) {
      selectedAddressId.value = addresses.value[0].id
    }
  } catch (err) {
    console.error('Failed to load checkout details, using placeholders.')
    // Placeholders if API offline
    pickupPoints.value = [
      { id: 1, name: 'Chilonzor Topshirish Punkti', city: 'Toshkent', address: 'Qatortol ko\'chasi, 23-uy' },
      { id: 2, name: 'Yunusobod Topshirish Punkti', city: 'Toshkent', address: 'Amir Temur ko\'chasi, 82-uy' }
    ]
  }
}

async function setDeliveryMethod(method) {
  deliveryMethod.value = method
  await triggerPreview()
}

async function triggerPreview() {
  try {
    const { data } = await orderApi.preview()
    previewData.value = data
  } catch (e) {
    console.error('Preview error')
  }
}

async function submitOrder() {
  if (placing.value) return

  // Validate inputs
  if (deliveryMethod.value === 'COURIER') {
    if (selectedAddressId.value === 'new') {
      if (!region.value || !city.value || !street.value || !house.value) {
        toastStore.error('Manzil ma\'lumotlarini to\'liq kiriting')
        return
      }
    }
  } else {
    if (!selectedPickupId.value) {
      toastStore.error('Iltimos, topshirish punktini tanlang')
      return
    }
  }

  placing.value = true
  try {
    const requestData = {
      deliveryMethod: deliveryMethod.value,
      paymentMethod: paymentMethod.value
    }

    if (deliveryMethod.value === 'COURIER') {
      if (selectedAddressId.value === 'new') {
        requestData.region = region.value
        requestData.city = city.value
        requestData.street = street.value
        requestData.house = house.value
      } else {
        requestData.deliveryAddressId = selectedAddressId.value
      }
    } else {
      requestData.pickupPointId = selectedPickupId.value
    }

    if (paymentMethod.value === 'TURON_INSTALLMENT') {
      requestData.installmentMonths = installmentMonths.value
    }

    const { data } = await orderApi.place(requestData)
    createdOrder.value = data
    orderSuccess.value = true
    toastStore.success('Buyurtmangiz muvaffaqiyatli rasmiylashtirildi!')
    
    // Clear local cart
    cartStore.cart = { id: null, items: [], totalAmount: 0, discountAmount: 0, finalAmount: 0 }
  } catch (err) {
    toastStore.error(err.response?.data || 'Buyurtma berishda xatolik yuz berdi')
  } finally {
    placing.value = false
  }
}

async function simulatePayment() {
  if (simulating.value) return
  simulating.value = true
  try {
    const providerPath = createdOrder.value.paymentMethod === 'CLICK' ? 'click' : 'payme'
    
    // Send simulated webhook directly to the backend
    await axios.post(`/api/webhooks/${providerPath}`, null, {
      params: {
        transactionId: 'TX-' + Date.now(),
        orderNumber: createdOrder.value.orderNumber,
        amount: createdOrder.value.finalAmount.toString(),
        status: providerPath === 'click' ? 'success' : 'success', // matches success checks
        signature: 'simulated-signature-hash'
      }
    })
    
    toastStore.success('To\'lov muvaffaqiyatli amalga oshirildi!')
    createdOrder.value.paymentStatus = 'PAID'
  } catch (e) {
    toastStore.error('To\'lov webhook simulyatsiyasida xatolik')
  } finally {
    simulating.value = false
  }
}

onMounted(() => {
  if (!authStore.isLoggedIn) {
    toastStore.info('Buyurtma berish uchun avval tizimga kiring')
    authStore.openAuthModal()
    router.push('/cart')
    return
  }
  loadData()
})

watch(paymentMethod, () => {
  triggerPreview()
})
</script>

<style scoped>
.checkout-page {
  padding: 40px 0;
  background: var(--bg-light);
  min-height: 80vh;
}

.page-title {
  font-size: 28px;
  font-weight: 800;
  color: var(--text-primary);
  margin-bottom: 30px;
}

.checkout-layout {
  display: grid;
  grid-template-columns: 1fr 360px;
  gap: 30px;
  align-items: start;
}

.checkout-form {
  display: flex;
  flex-direction: column;
  gap: 24px;
}

.checkout-section {
  background: white;
  border-radius: var(--radius-xl);
  padding: 24px;
  border: 1px solid var(--border-light);
}

.section-title {
  font-size: 18px;
  font-weight: 700;
  color: var(--text-primary);
  margin-bottom: 20px;
  border-bottom: 1px solid var(--border-light);
  padding-bottom: 10px;
}

.form-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 20px;
  margin-bottom: 16px;
}

/* Delivery choices */
.delivery-methods {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 16px;
  margin-bottom: 24px;
}
.delivery-method-card {
  border: 2px solid var(--border);
  border-radius: var(--radius-lg);
  padding: 16px;
  display: flex;
  align-items: center;
  gap: 16px;
  text-align: left;
  transition: var(--transition);
  background: white;
}
.delivery-method-card:hover {
  border-color: var(--primary-light);
}
.delivery-method-card.active {
  border-color: var(--primary);
  background: var(--primary-bg);
}
.method-icon {
  font-size: 32px;
}
.method-info {
  display: flex;
  flex-direction: column;
}
.method-info strong {
  font-size: 15px;
  color: var(--text-primary);
}
.method-info span {
  font-size: 12px;
  color: var(--text-secondary);
}

.address-cards-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(200px, 1fr));
  gap: 12px;
  margin-top: 10px;
  margin-bottom: 20px;
}
.address-card {
  border: 1.5px solid var(--border);
  border-radius: var(--radius-md);
  padding: 14px;
  cursor: pointer;
  transition: var(--transition);
  font-size: 13px;
  background: white;
}
.address-card:hover {
  border-color: var(--primary-light);
}
.address-card.active {
  border-color: var(--primary);
  background: var(--primary-bg);
  font-weight: 600;
}
.address-card--new {
  display: flex;
  align-items: center;
  justify-content: center;
  color: var(--text-secondary);
  border-style: dashed;
}

/* Payment choices */
.payment-methods {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(200px, 1fr));
  gap: 12px;
}
.payment-method-label {
  border: 1.5px solid var(--border);
  border-radius: var(--radius-md);
  padding: 14px;
  display: flex;
  align-items: center;
  gap: 10px;
  cursor: pointer;
  transition: var(--transition);
  background: white;
}
.payment-method-label:hover {
  border-color: var(--primary-light);
}
.payment-method-label.active {
  border-color: var(--primary);
  background: var(--primary-bg);
  font-weight: 600;
}
.radio-input {
  accent-color: var(--primary);
}

.installment-terms {
  margin-top: 20px;
  padding: 16px;
  background: var(--bg-light);
  border-radius: var(--radius-md);
}
.chips-group {
  display: flex;
  gap: 10px;
  margin: 10px 0;
}
.installment-calc-text {
  font-size: 14px;
  margin-top: 12px;
}

/* Summary Column */
.checkout-summary {
  position: sticky;
  top: 100px;
}
.summary-box {
  background: white;
  border-radius: var(--radius-xl);
  padding: 24px;
  border: 1px solid var(--border-light);
  box-shadow: var(--shadow-sm);
  display: flex;
  flex-direction: column;
  gap: 16px;
}
.summary-box h3 {
  font-size: 16px;
  font-weight: 700;
}

.summary-items {
  max-height: 200px;
  overflow-y: auto;
  display: flex;
  flex-direction: column;
  gap: 10px;
}
.summary-item {
  display: flex;
  justify-content: space-between;
  font-size: 13px;
  color: var(--text-secondary);
}
.item-name {
  max-width: 70%;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.summary-row {
  display: flex;
  justify-content: space-between;
  align-items: center;
  font-size: 14px;
  color: var(--text-secondary);
}
.summary-row.discount {
  color: var(--error);
}

.summary-row.total {
  font-size: 16px;
  font-weight: 800;
  color: var(--text-primary);
}
.total-val {
  font-size: 20px;
  color: var(--primary);
  font-weight: 800;
}

.place-order-btn {
  height: 48px;
  margin-top: 10px;
}

/* Success screen */
.success-screen {
  display: flex;
  justify-content: center;
  align-items: center;
  min-height: 70vh;
}
.success-card {
  background: white;
  border-radius: var(--radius-xl);
  padding: 40px;
  border: 1px solid var(--border-light);
  box-shadow: var(--shadow-md);
  max-width: 500px;
  width: 100%;
  text-align: center;
}
.success-icon {
  font-size: 64px;
  display: block;
  margin-bottom: 20px;
}
.success-card h2 {
  font-size: 24px;
  font-weight: 800;
  margin-bottom: 8px;
}
.order-number-text {
  font-size: 16px;
  margin-bottom: 12px;
}
.success-desc {
  font-size: 14px;
  color: var(--text-secondary);
  line-height: 1.6;
  margin-bottom: 24px;
}

.order-summary-card {
  background: var(--bg-light);
  border-radius: var(--radius-md);
  padding: 16px;
  display: flex;
  flex-direction: column;
  gap: 10px;
  text-align: left;
  margin-bottom: 24px;
  font-size: 14px;
}
.summary-line {
  display: flex;
  justify-content: space-between;
}

.payment-simulation {
  background: #f0fdf4;
  border: 1.5px dashed #bbf7d0;
  border-radius: var(--radius-md);
  padding: 20px;
  margin-bottom: 24px;
  text-align: left;
}
.payment-simulation h3 {
  font-size: 15px;
  font-weight: 700;
  color: #15803d;
  margin-bottom: 8px;
}
.payment-simulation p {
  font-size: 13px;
  color: #166534;
  margin-bottom: 12px;
}
.sim-help {
  font-style: italic;
  opacity: 0.85;
}

.success-actions {
  display: flex;
  gap: 12px;
}
.success-actions .btn {
  flex: 1;
}

@media (max-width: 1024px) {
  .checkout-layout {
    grid-template-columns: 1fr;
  }
  .checkout-summary {
    position: static;
  }
}
@media (max-width: 768px) {
  .form-grid {
    grid-template-columns: 1fr;
    gap: 10px;
  }
  .delivery-methods {
    grid-template-columns: 1fr;
    gap: 12px;
  }
  .success-actions {
    flex-direction: column;
  }
}
</style>
