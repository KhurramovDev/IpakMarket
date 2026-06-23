<template>
  <div class="product-card" @click="goProduct">
    <!-- Image -->
    <div class="product-card__img-wrap">
      <img :src="product.mainImageUrl || '/placeholder.png'" :alt="product.name" class="product-card__img" />
      <!-- Badges -->
      <div class="product-card__badges">
        <span v-if="product.discountPercent" class="badge badge-discount">-{{ product.discountPercent }}%</span>
        <span v-if="product.isNew" class="badge badge-new">Yangi</span>
      </div>
      <!-- Quick Actions -->
      <div class="product-card__actions">
        <button class="product-card__action" @click.stop="toggleFav" :class="{ active: isFav }" title="Sevimlilar">
          <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
            <path d="M20.84 4.61a5.5 5.5 0 0 0-7.78 0L12 5.67l-1.06-1.06a5.5 5.5 0 0 0-7.78 7.78l1.06 1.06L12 21.23l7.78-7.78 1.06-1.06a5.5 5.5 0 0 0 0-7.78z"/>
          </svg>
        </button>
        <button class="product-card__action" @click.stop title="Taqqoslash">
          <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
            <polyline points="22 12 18 12 15 21 9 3 6 12 2 12"/>
          </svg>
        </button>
      </div>
    </div>

    <!-- Info -->
    <div class="product-card__body">
      <!-- Rating -->
      <div class="product-card__rating">
        <div class="stars">
          <span v-for="i in 5" :key="i">{{ i <= Math.round(product.ratingAvg || 0) ? '★' : '☆' }}</span>
        </div>
        <span class="stars-text">({{ product.reviewsCount || 0 }})</span>
      </div>

      <!-- Name -->
      <h3 class="product-card__name">{{ product.name }}</h3>

      <!-- Price -->
      <div class="product-card__price-row">
        <div>
          <div class="price">{{ formatPrice(product.price) }} so'm</div>
          <div v-if="product.oldPrice" class="price-old">{{ formatPrice(product.oldPrice) }} so'm</div>
        </div>
        <button class="add-to-cart-btn" @click.stop="addToCart" :class="{ added: justAdded }">
          <Transition name="cart-icon" mode="out-in">
            <svg v-if="!justAdded" width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.5">
              <circle cx="9" cy="21" r="1"/><circle cx="20" cy="21" r="1"/>
              <path d="M1 1h4l2.68 13.39a2 2 0 0 0 2 1.61h9.72a2 2 0 0 0 2-1.61L23 6H6"/>
            </svg>
            <svg v-else width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.5">
              <polyline points="20 6 9 17 4 12"/>
            </svg>
          </Transition>
        </button>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { useCartStore } from '@/stores/cart'
import { useToastStore } from '@/stores/toast'
import { favApi } from '@/api'

const props = defineProps({
  product: { type: Object, required: true }
})

const router = useRouter()
const cartStore = useCartStore()
const toastStore = useToastStore()

const justAdded = ref(false)
const isFav = ref(false)

function goProduct() {
  router.push(`/product/${props.product.slug}`)
}

function formatPrice(n) {
  return Number(n).toLocaleString('uz-UZ')
}

async function addToCart() {
  try {
    await cartStore.addItem(props.product.id)
    justAdded.value = true
    toastStore.success(`"${props.product.name}" savatchaga qo'shildi`)
    setTimeout(() => { justAdded.value = false }, 2000)
  } catch {
    toastStore.error('Xatolik yuz berdi')
  }
}

async function toggleFav() {
  try {
    if (isFav.value) {
      await favApi.remove(props.product.id)
      isFav.value = false
      toastStore.info('Sevimlilardan olib tashlandi')
    } else {
      await favApi.add(props.product.id)
      isFav.value = true
      toastStore.success('Sevimlilarga qo\'shildi')
    }
  } catch {
    toastStore.error('Avval tizimga kiring')
  }
}
</script>

<style scoped>
.product-card {
  background: white;
  border-radius: var(--radius-lg);
  border: 1px solid var(--border-light);
  overflow: hidden;
  cursor: pointer;
  transition: var(--transition);
  display: flex;
  flex-direction: column;
}
.product-card:hover {
  box-shadow: var(--shadow-md);
  transform: translateY(-3px);
}

.product-card__img-wrap {
  position: relative;
  aspect-ratio: 1;
  background: #f8f9fa;
  overflow: hidden;
}
.product-card__img {
  width: 100%; height: 100%;
  object-fit: contain;
  padding: 12px;
  transition: transform 0.35s ease;
}
.product-card:hover .product-card__img { transform: scale(1.05); }

.product-card__badges {
  position: absolute;
  top: 10px; left: 10px;
  display: flex; flex-direction: column; gap: 4px;
}

.product-card__actions {
  position: absolute;
  top: 10px; right: 10px;
  display: flex; flex-direction: column; gap: 6px;
  opacity: 0;
  transform: translateX(8px);
  transition: var(--transition);
}
.product-card:hover .product-card__actions { opacity: 1; transform: translateX(0); }
.product-card__action {
  width: 32px; height: 32px;
  background: white;
  border-radius: var(--radius-full);
  box-shadow: var(--shadow-sm);
  display: flex; align-items: center; justify-content: center;
  color: var(--text-secondary);
  transition: var(--transition);
  border: 1px solid var(--border);
}
.product-card__action:hover, .product-card__action.active {
  background: var(--primary);
  color: white;
  border-color: var(--primary);
}

.product-card__body {
  padding: 14px;
  display: flex;
  flex-direction: column;
  gap: 8px;
  flex: 1;
}

.product-card__rating { display: flex; align-items: center; gap: 6px; }

.product-card__name {
  font-size: 14px;
  font-weight: 500;
  color: var(--text-primary);
  line-height: 1.4;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
  flex: 1;
}

.product-card__price-row {
  display: flex;
  align-items: flex-end;
  justify-content: space-between;
  margin-top: auto;
}
.price { font-size: 16px; font-weight: 800; }
.price-old { font-size: 12px; }

.add-to-cart-btn {
  width: 36px; height: 36px;
  border-radius: var(--radius-md);
  background: var(--primary-bg);
  color: var(--primary);
  display: flex; align-items: center; justify-content: center;
  transition: var(--transition);
  flex-shrink: 0;
}
.add-to-cart-btn:hover, .add-to-cart-btn.added {
  background: var(--primary);
  color: white;
  transform: scale(1.1);
}

.cart-icon-enter-active, .cart-icon-leave-active { transition: all 0.2s; }
.cart-icon-enter-from { opacity: 0; transform: scale(0.6) rotate(-20deg); }
.cart-icon-leave-to { opacity: 0; transform: scale(0.6) rotate(20deg); }

@media (max-width: 480px) {
  .product-card__body { padding: 10px; }
  .price { font-size: 14px; }
  .product-card__name { font-size: 13px; }
}
</style>
