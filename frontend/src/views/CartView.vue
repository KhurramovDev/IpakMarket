<template>
  <div class="cart-page">
    <div class="container">
      <h1 class="cart-title">Savatcha</h1>

      <div v-if="cartStore.loading" class="loading-center">
        <div class="spinner"></div>
      </div>

      <!-- Empty state -->
      <div v-else-if="!cartStore.cart?.items || cartStore.cart.items.length === 0" class="empty-state">
        <span class="empty-state-icon">🛒</span>
        <h3 class="empty-state-title">Savatchangiz bo'sh</h3>
        <p class="empty-state-text">Savatchaga hali hech narsa qo'shmagansiz. Katalogga o'ting va o'zingizga yoqqan mahsulotni toping.</p>
        <RouterLink to="/catalog" class="btn btn-primary">Xarid qilishni boshlash</RouterLink>
      </div>

      <!-- Cart layout -->
      <div v-else class="cart-layout">
        <!-- 1. Chap ustun (Mahsulotlar ro'yxati) -->
        <div class="cart-list">
          <div v-for="item in cartStore.cart.items" :key="item.id" class="cart-item">
            <!-- Image -->
            <div class="cart-item__img-wrap">
              <img :src="item.product.mainImageUrl || 'https://placehold.co/100x100/f8f9fa/1A1A2E?text=Product'" :alt="item.product.name" class="cart-item__img" />
            </div>

            <!-- Info -->
            <div class="cart-item__info">
              <RouterLink :to="`/product/${item.product.slug}`" class="cart-item__name">
                {{ item.product.name }}
              </RouterLink>
              <span class="cart-item__sku" v-if="item.product.sku">Kod: {{ item.product.sku }}</span>
              <span class="cart-item__variant" v-if="item.variant">
                {{ item.variant.attributeName }}: {{ item.variant.attributeValue }}
              </span>
            </div>

            <!-- Counter -->
            <div class="cart-item__counter">
              <button class="counter-btn" @click="updateQty(item, item.quantity - 1)" :disabled="item.quantity <= 1">-</button>
              <span class="counter-val">{{ item.quantity }}</span>
              <button class="counter-btn" @click="updateQty(item, item.quantity + 1)" :disabled="item.quantity >= item.product.stockQuantity">+</button>
            </div>

            <!-- Price -->
            <div class="cart-item__price-box">
              <div class="price">{{ formatPrice(item.product.price * item.quantity) }} so'm</div>
              <div class="price-unit" v-if="item.quantity > 1">{{ formatPrice(item.product.price) }} so'm / dona</div>
            </div>

            <!-- Remove -->
            <button class="remove-btn" @click="removeItem(item.id)" title="O'chirish">
              ✕
            </button>
          </div>
        </div>

        <!-- 2. O'ng ustun (Buyurtma xulosasi - Sticky Summary) -->
        <div class="cart-summary">
          <div class="summary-box">
            <h3>Buyurtma tafsilotlari</h3>
            
            <div class="summary-row">
              <span>Mahsulotlar soni:</span>
              <span class="summary-val">{{ cartStore.itemCount }} ta</span>
            </div>
            
            <div class="summary-row">
              <span>Jami summa:</span>
              <span class="summary-val">{{ formatPrice(cartStore.cart.totalAmount) }} so'm</span>
            </div>

            <div class="summary-row discount" v-if="cartStore.cart.discountAmount > 0">
              <span>Chegirma:</span>
              <span class="summary-val">-{{ formatPrice(cartStore.cart.discountAmount) }} so'm</span>
            </div>

            <div class="divider"></div>

            <div class="summary-row total">
              <span>To'lov summasi:</span>
              <span class="summary-val">{{ formatPrice(cartStore.cart.finalAmount) }} so'm</span>
            </div>

            <button class="btn btn-primary btn-block checkout-btn" @click="goCheckout">
              Buyurtmani rasmiylashtirish
            </button>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { useCartStore } from '@/stores/cart'
import { useToastStore } from '@/stores/toast'
import { useAuthStore } from '@/stores/auth'

const router = useRouter()
const cartStore = useCartStore()
const toastStore = useToastStore()
const authStore = useAuthStore()

function formatPrice(n) {
  return Number(n).toLocaleString('uz-UZ')
}

async function updateQty(item, newQty) {
  try {
    await cartStore.updateItem(item.id, newQty)
  } catch (err) {
    toastStore.error('Miqdorni o\'zgartirib bo\'lmadi')
  }
}

async function removeItem(id) {
  try {
    await cartStore.removeItem(id)
    toastStore.info('Mahsulot savatchadan o\'chirildi')
  } catch (err) {
    toastStore.error('Xatolik yuz berdi')
  }
}

function goCheckout() {
  if (authStore.isLoggedIn) {
    router.push('/checkout')
  } else {
    toastStore.info('Buyurtma berish uchun avval tizimga kiring')
    authStore.openAuthModal()
  }
}
</script>

<style scoped>
.cart-page {
  padding: 40px 0;
  background: var(--bg-light);
  min-height: 80vh;
}

.cart-title {
  font-size: 28px;
  font-weight: 800;
  color: var(--text-primary);
  margin-bottom: 30px;
}

.cart-layout {
  display: grid;
  grid-template-columns: 1fr 340px;
  gap: 30px;
  align-items: start;
}

/* Cart List */
.cart-list {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.cart-item {
  background: white;
  border-radius: var(--radius-xl);
  padding: 20px;
  border: 1px solid var(--border-light);
  display: flex;
  align-items: center;
  gap: 20px;
  position: relative;
  transition: var(--transition);
}
.cart-item:hover {
  box-shadow: var(--shadow-sm);
}

.cart-item__img-wrap {
  width: 80px;
  height: 80px;
  background: var(--bg-light);
  border-radius: var(--radius-md);
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
  overflow: hidden;
  padding: 4px;
}
.cart-item__img {
  max-width: 100%;
  max-height: 100%;
  object-fit: contain;
}

.cart-item__info {
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: 4px;
}
.cart-item__name {
  font-size: 15px;
  font-weight: 600;
  color: var(--text-primary);
  line-height: 1.4;
  text-decoration: none;
}
.cart-item__name:hover {
  color: var(--primary);
}
.cart-item__sku {
  font-size: 12px;
  color: var(--text-light);
}
.cart-item__variant {
  font-size: 12px;
  background: var(--bg-gray);
  padding: 2px 8px;
  border-radius: var(--radius-sm);
  width: fit-content;
}

.cart-item__counter {
  display: flex;
  align-items: center;
  border: 1.5px solid var(--border);
  border-radius: var(--radius-md);
  overflow: hidden;
  background: white;
}
.counter-btn {
  width: 28px; height: 28px;
  font-size: 14px; font-weight: 700;
  display: flex; align-items: center; justify-content: center;
  transition: var(--transition);
}
.counter-btn:hover:not(:disabled) {
  background: var(--bg-gray);
}
.counter-val {
  padding: 0 10px;
  font-weight: 700;
  min-width: 20px;
  text-align: center;
  font-size: 14px;
}

.cart-item__price-box {
  text-align: right;
  min-width: 120px;
}
.price {
  font-size: 16px;
  font-weight: 800;
}
.price-unit {
  font-size: 12px;
  color: var(--text-secondary);
}

.remove-btn {
  color: var(--text-light);
  font-size: 16px;
  transition: var(--transition);
  padding: 4px;
}
.remove-btn:hover {
  color: var(--error);
  transform: scale(1.1);
}

/* Summary Column */
.cart-summary {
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

.summary-row {
  display: flex;
  justify-content: space-between;
  align-items: center;
  font-size: 14px;
  color: var(--text-secondary);
}
.summary-val {
  color: var(--text-primary);
  font-weight: 600;
}
.summary-row.discount {
  color: var(--error);
}
.summary-row.discount .summary-val {
  color: var(--error);
}

.summary-row.total {
  font-size: 16px;
  font-weight: 800;
  color: var(--text-primary);
}
.summary-row.total .summary-val {
  font-size: 20px;
  color: var(--primary);
  font-weight: 800;
}

.checkout-btn {
  height: 48px;
  margin-top: 10px;
}

@media (max-width: 1024px) {
  .cart-layout {
    grid-template-columns: 1fr;
  }
  .cart-summary {
    position: static;
  }
}

@media (max-width: 768px) {
  .cart-item {
    flex-wrap: wrap;
    gap: 12px;
  }
  .cart-item__info {
    width: calc(100% - 100px);
  }
  .cart-item__counter {
    margin-left: 100px;
  }
  .cart-item__price-box {
    margin-left: auto;
  }
}
</style>
