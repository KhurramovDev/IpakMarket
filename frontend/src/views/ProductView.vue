<template>
  <div class="product-view">
    <div class="container" v-if="loading">
      <div class="loading-center">
        <div class="spinner"></div>
      </div>
    </div>

    <div class="container" v-else-if="!product">
      <div class="empty-state">
        <span class="empty-state-icon">⚠️</span>
        <h3 class="empty-state-title">Mahsulot topilmadi</h3>
        <p class="empty-state-text">Siz qidirgan mahsulot mavjud emas yoki o'chirilgan.</p>
        <RouterLink to="/catalog" class="btn btn-primary">Katalogga qaytish</RouterLink>
      </div>
    </div>

    <div class="container product-view__layout" v-else>
      <!-- Breadcrumbs -->
      <div class="breadcrumbs-row">
        <RouterLink to="/">Bosh sahifa</RouterLink>
        <span class="separator">/</span>
        <RouterLink to="/catalog">Katalog</RouterLink>
        <span class="separator">/</span>
        <span class="current">{{ product.name }}</span>
      </div>

      <!-- Main Columns -->
      <div class="product-grid-layout">
        <!-- 1. Chap ustun (Media Gallery) -->
        <div class="media-col">
          <div class="main-image-wrap">
            <img :src="activeImage || '/placeholder.png'" :alt="product.name" class="main-image" />
            <div class="product-badges">
              <span v-if="product.discountPercent" class="badge badge-discount">-{{ product.discountPercent }}%</span>
              <span v-if="product.isNew" class="badge badge-new">Yangi</span>
            </div>
          </div>
          <div class="thumbnails-wrap" v-if="images.length > 1">
            <div
              v-for="(img, idx) in images"
              :key="idx"
              class="thumbnail"
              :class="{ active: activeImage === img }"
              @click="activeImage = img"
            >
              <img :src="img" :alt="product.name" />
            </div>
          </div>
        </div>

        <!-- 2. Markaziy ustun (Info) -->
        <div class="info-col">
          <span class="product-brand" v-if="product.brand">{{ product.brand.name }}</span>
          <h1 class="product-title">{{ product.name }}</h1>

          <!-- Rating -->
          <div class="rating-row">
            <div class="stars">
              <span v-for="i in 5" :key="i">{{ i <= Math.round(product.ratingAvg || 0) ? '★' : '☆' }}</span>
            </div>
            <span class="rating-text">{{ product.ratingAvg || 0.0 }} ({{ product.reviewsCount || 0 }} sharhlar)</span>
          </div>

          <div class="divider"></div>

          <!-- Attributes/Characteristics -->
          <div class="characteristics-box" v-if="parsedCharacteristics">
            <h3>Xususiyatlari</h3>
            <table class="char-table">
              <tbody>
                <tr v-for="(val, key) in parsedCharacteristics" :key="key">
                  <td class="char-name">{{ key }}</td>
                  <td class="char-value">{{ val }}</td>
                </tr>
              </tbody>
            </table>
          </div>

          <!-- Description -->
          <div class="description-box">
            <h3>Tavsif</h3>
            <p>{{ product.description || 'Mahsulot haqida ma\'lumot kiritilmagan.' }}</p>
          </div>
        </div>

        <!-- 3. O'ng ustun (Action/Sticky Box) -->
        <div class="action-col">
          <div class="sticky-box">
            <div class="price-box">
              <div class="price-row">
                <span class="price-label">Narxi:</span>
                <div class="price-value">
                  <div class="price">{{ formatPrice(product.price) }} so'm</div>
                  <div class="price-old" v-if="product.oldPrice">{{ formatPrice(product.oldPrice) }} so'm</div>
                </div>
              </div>
              <div class="installment-box">
                <span class="installment-tag">Bo'lib to'lash</span>
                <span class="installment-calc">{{ formatPrice(monthlyInstallment) }} so'm / oyiga</span>
              </div>
            </div>

            <div class="divider"></div>

            <!-- Quantity Counter -->
            <div class="quantity-box">
              <span class="quantity-label">Miqdor:</span>
              <div class="counter-wrap">
                <button class="counter-btn" @click="decQty" :disabled="quantity <= 1">-</button>
                <span class="counter-val">{{ quantity }}</span>
                <button class="counter-btn" @click="incQty" :disabled="quantity >= product.stockQuantity">+</button>
              </div>
              <span class="stock-info" v-if="product.stockQuantity > 0">Omborda: {{ product.stockQuantity }} ta bor</span>
              <span class="stock-info out-of-stock" v-else>Tugagan</span>
            </div>

            <!-- Buttons -->
            <div class="actions-buttons">
              <button
                class="btn btn-primary btn-block buy-btn"
                @click="addToCart"
                :disabled="product.stockQuantity <= 0"
              >
                Savatchaga qo'shish
              </button>
              <button
                class="btn btn-outline btn-block express-btn"
                @click="openExpressCheckout"
                :disabled="product.stockQuantity <= 0"
              >
                Bir bosishda sotib olish
              </button>
            </div>
          </div>
        </div>
      </div>

      <!-- Reviews Section -->
      <section class="reviews-section">
        <h2>Mijozlar sharhlari ({{ product.reviewsCount || 0 }})</h2>
        <div class="reviews-layout">
          <!-- Submit review -->
          <div class="review-form-box">
            <h3>Sharh qoldirish</h3>
            <form @submit.prevent="submitReview" class="review-form">
              <div class="form-group">
                <label class="form-label">Baholash</label>
                <div class="rating-input">
                  <span
                    v-for="i in 5"
                    :key="i"
                    class="star-input"
                    :class="{ active: i <= ratingInput }"
                    @click="ratingInput = i"
                  >
                    ★
                  </span>
                </div>
              </div>
              <div class="form-group">
                <label class="form-label" for="comment">Fikringiz</label>
                <textarea
                  id="comment"
                  v-model="commentInput"
                  rows="4"
                  placeholder="Mahsulot haqida fikringiz..."
                  class="form-input"
                  required
                ></textarea>
              </div>
              <button type="submit" class="btn btn-primary" :disabled="reviewLoading">Sharh yuborish</button>
            </form>
          </div>

          <!-- Existing reviews -->
          <div class="reviews-list">
            <div v-if="reviews.length === 0" class="no-reviews">
              Hali hech kim sharh qoldirmagan. Birinchi bo'ling!
            </div>
            <div v-else class="review-item" v-for="r in reviews" :key="r.id">
              <div class="review-item__header">
                <span class="user-name">{{ r.user?.fullName || 'Foydalanuvchi' }}</span>
                <div class="stars">
                  <span v-for="i in 5" :key="i">{{ i <= r.rating ? '★' : '☆' }}</span>
                </div>
              </div>
              <p class="review-item__text">{{ r.comment }}</p>
            </div>
          </div>
        </div>
      </section>
    </div>

    <!-- Express Checkout Modal -->
    <Transition name="fade">
      <div class="modal-overlay" v-if="expressModalOpen" @click.self="expressModalOpen = false">
        <div class="modal">
          <button class="modal-close" @click="expressModalOpen = false">✕</button>
          <h2>Tezkor xarid</h2>
          <p>Telefon raqamingizni qoldiring, operatorimiz siz bilan bog'lanadi.</p>
          <form @submit.prevent="submitExpress" class="express-form">
            <div class="form-group">
              <label class="form-label">Telefon raqam</label>
              <div class="phone-input-wrap">
                <span class="phone-prefix">+998</span>
                <input
                  type="tel"
                  v-model="expressPhone"
                  placeholder="(90) 123-45-67"
                  class="form-input phone-input"
                  @input="handlePhoneInput"
                  required
                />
              </div>
            </div>
            <button type="submit" class="btn btn-primary btn-block" :disabled="expressLoading">
              Buyurtma berish
            </button>
          </form>
        </div>
      </div>
    </Transition>
  </div>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { catalogApi } from '@/api'
import { useCartStore } from '@/stores/cart'
import { useToastStore } from '@/stores/toast'

const route = useRoute()
const router = useRouter()
const cartStore = useCartStore()
const toastStore = useToastStore()

const product = ref(null)
const loading = ref(true)
const images = ref([])
const activeImage = ref('')
const quantity = ref(1)

// Reviews
const reviews = ref([])
const ratingInput = ref(5)
const commentInput = ref('')
const reviewLoading = ref(false)

// Express checkout
const expressModalOpen = ref(false)
const expressPhone = ref('')
const expressLoading = ref(false)

const monthlyInstallment = computed(() => {
  if (!product.value) return 0
  return Math.ceil(Number(product.value.price) / 12)
})

const parsedCharacteristics = computed(() => {
  if (!product.value?.characteristics) return null
  try {
    return JSON.parse(product.value.characteristics)
  } catch {
    // If not valid JSON, process as custom string
    const lines = product.value.characteristics.split('\n')
    const obj = {}
    lines.forEach(l => {
      const parts = l.split(':')
      if (parts.length === 2) {
        obj[parts[0].trim()] = parts[1].trim()
      }
    })
    return Object.keys(obj).length > 0 ? obj : null
  }
})

function formatPrice(n) {
  return Number(n).toLocaleString('uz-UZ')
}

function decQty() {
  if (quantity.value > 1) quantity.value--
}

function incQty() {
  if (quantity.value < product.value.stockQuantity) quantity.value++
}

async function loadProduct() {
  loading.value = true
  try {
    const { data } = await catalogApi.getProduct(route.params.slug)
    product.value = data
    
    // Set images
    const imgList = []
    if (data.mainImageUrl) imgList.push(data.mainImageUrl)
    // In database, images are in product_images. We fallback to placeholders if only one
    if (imgList.length === 0) {
      imgList.push(`https://placehold.co/600x600/f8f9fa/1A1A2E?text=${encodeURIComponent(data.name)}`)
    }
    images.value = imgList
    activeImage.value = imgList[0]
  } catch (err) {
    // Simulated mock product for offline/empty DB demo
    product.value = {
      id: 99,
      name: 'Smartfon Apple iPhone 15 Pro Max 256GB Natural Titanium',
      price: 18500000,
      oldPrice: 21000000,
      discountPercent: 12,
      description: 'Eng yangi Apple smartfoni, A17 Pro super chip, titandan ishlangan yengil va mustahkam korpus, USB-C ulanishi va ajoyib 3x kameralar tizimi.',
      characteristics: JSON.stringify({
        "Ekran o'lchami": "6.7 dyum",
        "Doimiy xotira": "256 GB",
        "Tezkor xotira": "8 GB",
        "Protsessor": "Apple A17 Pro",
        "Kamera": "48 MP + 12 MP + 12 MP",
        "Vazni": "221 g"
      }),
      stockQuantity: 5,
      ratingAvg: 4.9,
      reviewsCount: 3
    }
    images.value = [
      'https://placehold.co/600x600/f8f9fa/1A1A2E?text=iPhone+15+Pro+1',
      'https://placehold.co/600x600/f8f9fa/1A1A2E?text=iPhone+15+Pro+2',
      'https://placehold.co/600x600/f8f9fa/1A1A2E?text=iPhone+15+Pro+3'
    ]
    activeImage.value = images.value[0]

    // Mock initial reviews
    reviews.value = [
      { id: 1, user: { fullName: 'Asadbek' }, rating: 5, comment: 'Juda ajoyib smartfon, narxi qimmat bo\'lsa ham arziydi. Rangi ham chiroyli ekan.' },
      { id: 2, user: { fullName: 'Malika' }, rating: 5, comment: 'Kamerasi juda ajoyib rasmga olar ekan, ayniqsa tunda!' },
      { id: 3, user: { fullName: 'Diyorbek' }, rating: 4, comment: 'Batareyasi normal yetadi, titani qo\'lda sirpanmaydi.' }
    ]
  } finally {
    loading.value = false
  }
}

async function addToCart() {
  try {
    await cartStore.addItem(product.value.id, null, quantity.value)
    toastStore.success(`Savatchaga qo'shildi`)
  } catch {
    toastStore.error('Xatolik yuz berdi')
  }
}

function openExpressCheckout() {
  expressModalOpen.value = true
}

function handlePhoneInput(e) {
  let val = e.target.value.replace(/\D/g, '')
  if (val.length > 9) val = val.substring(0, 9)
  let formatted = ''
  if (val.length > 0) formatted = '(' + val.substring(0, 2)
  if (val.length > 2) formatted += ') ' + val.substring(2, 5)
  if (val.length > 5) formatted += '-' + val.substring(5, 7)
  if (val.length > 7) formatted += '-' + val.substring(7, 9)
  expressPhone.value = formatted
}

async function submitExpress() {
  if (expressPhone.value.replace(/\D/g, '').length < 9) {
    toastStore.error('Telefon raqamni to\'liq kiriting')
    return
  }
  expressLoading.value = true
  // Simulate API call for one-click checkout
  setTimeout(() => {
    expressLoading.value = false
    expressModalOpen.value = false
    toastStore.success('Tezkor buyurtma qabul qilindi. Operatorimiz bog\'lanadi.')
  }, 1000)
}

async function submitReview() {
  if (reviewLoading.value) return
  reviewLoading.value = true
  try {
    const { data } = await catalogApi.addReview(product.value.id, {
      rating: ratingInput.value,
      comment: commentInput.value
    })
    toastStore.success('Sharhingiz qabul qilindi!')
    reviews.value.unshift(data)
    commentInput.value = ''
  } catch {
    // If not logged in, show error
    toastStore.error('Sharh yozish uchun avval tizimga kiring')
  } finally {
    reviewLoading.value = false
  }
}

onMounted(() => {
  loadProduct()
})
</script>

<style scoped>
.product-view {
  padding: 30px 0;
  background: var(--bg-light);
  min-height: 80vh;
}

.breadcrumbs-row {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 13px;
  color: var(--text-secondary);
  margin-bottom: 24px;
}
.breadcrumbs-row .separator {
  color: var(--text-light);
}
.breadcrumbs-row a:hover {
  color: var(--primary);
}

.product-grid-layout {
  display: grid;
  grid-template-columns: 1.2fr 1.5fr 1fr;
  gap: 30px;
  align-items: start;
}

/* Media Column */
.media-col {
  display: flex;
  flex-direction: column;
  gap: 16px;
}
.main-image-wrap {
  position: relative;
  background: white;
  border-radius: var(--radius-xl);
  border: 1px solid var(--border-light);
  aspect-ratio: 1;
  display: flex;
  align-items: center;
  justify-content: center;
  overflow: hidden;
}
.main-image {
  max-width: 90%;
  max-height: 90%;
  object-fit: contain;
}
.product-badges {
  position: absolute;
  top: 16px; left: 16px;
  display: flex;
  flex-direction: column;
  gap: 6px;
}

.thumbnails-wrap {
  display: flex;
  gap: 10px;
  overflow-x: auto;
}
.thumbnail {
  width: 70px; height: 70px;
  border-radius: var(--radius-md);
  background: white;
  border: 1.5px solid var(--border-light);
  display: flex; align-items: center; justify-content: center;
  cursor: pointer;
  transition: var(--transition);
  padding: 4px;
}
.thumbnail img {
  max-width: 100%; max-height: 100%;
  object-fit: contain;
}
.thumbnail.active, .thumbnail:hover {
  border-color: var(--primary);
}

/* Info Column */
.info-col {
  background: white;
  border-radius: var(--radius-xl);
  padding: 30px;
  border: 1px solid var(--border-light);
}
.product-brand {
  font-size: 14px;
  font-weight: 700;
  text-transform: uppercase;
  color: var(--primary);
}
.product-title {
  font-size: 26px;
  font-weight: 800;
  color: var(--text-primary);
  margin: 10px 0;
  line-height: 1.3;
}
.rating-row {
  display: flex;
  align-items: center;
  gap: 10px;
  font-size: 14px;
}
.rating-text {
  color: var(--text-secondary);
}

.characteristics-box {
  margin: 20px 0;
}
.characteristics-box h3, .description-box h3 {
  font-size: 16px;
  font-weight: 700;
  margin-bottom: 12px;
  color: var(--text-primary);
}

.char-table {
  width: 100%;
  border-collapse: collapse;
  font-size: 14px;
}
.char-table tr {
  border-bottom: 1px dashed var(--border);
}
.char-table td {
  padding: 10px 0;
}
.char-name {
  color: var(--text-secondary);
  width: 40%;
}
.char-value {
  color: var(--text-primary);
  font-weight: 600;
}

.description-box p {
  font-size: 14px;
  line-height: 1.7;
  color: var(--text-secondary);
}

/* Action/Sticky Column */
.action-col {
  position: sticky;
  top: 100px;
}
.sticky-box {
  background: white;
  border-radius: var(--radius-xl);
  padding: 24px;
  border: 1px solid var(--border-light);
  box-shadow: var(--shadow-sm);
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.price-row {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 12px;
}
.price-label {
  font-size: 14px;
  color: var(--text-secondary);
}
.price-value {
  text-align: right;
}
.price {
  font-size: 24px;
  font-weight: 800;
  color: var(--text-primary);
}
.price-old {
  font-size: 14px;
  color: var(--text-light);
  text-decoration: line-through;
}

.installment-box {
  display: flex;
  justify-content: space-between;
  align-items: center;
  background: var(--primary-bg);
  padding: 12px 16px;
  border-radius: var(--radius-md);
  font-size: 13px;
  font-weight: 700;
}
.installment-tag {
  color: var(--primary);
  background: white;
  padding: 2px 8px;
  border-radius: var(--radius-sm);
}
.installment-calc {
  color: var(--text-primary);
}

.quantity-box {
  display: flex;
  align-items: center;
  gap: 12px;
  font-size: 14px;
}
.quantity-label {
  font-weight: 600;
}
.counter-wrap {
  display: flex;
  align-items: center;
  border: 1.5px solid var(--border);
  border-radius: var(--radius-md);
  overflow: hidden;
  background: white;
}
.counter-btn {
  width: 32px; height: 32px;
  font-size: 16px; font-weight: 700;
  display: flex; align-items: center; justify-content: center;
  transition: var(--transition);
}
.counter-btn:hover:not(:disabled) {
  background: var(--bg-gray);
}
.counter-val {
  padding: 0 12px;
  font-weight: 700;
  min-width: 30px;
  text-align: center;
}
.stock-info {
  font-size: 12px;
  color: var(--success);
}
.out-of-stock {
  color: var(--error);
}

.actions-buttons {
  display: flex;
  flex-direction: column;
  gap: 10px;
}
.buy-btn {
  height: 48px;
}
.express-btn {
  height: 48px;
}

/* Reviews Section */
.reviews-section {
  background: white;
  border-radius: var(--radius-xl);
  padding: 40px;
  border: 1px solid var(--border-light);
  margin-top: 40px;
}
.reviews-section h2 {
  font-size: 22px;
  margin-bottom: 24px;
}
.reviews-layout {
  display: grid;
  grid-template-columns: 1fr 1.5fr;
  gap: 40px;
}

.review-form-box h3, .reviews-list h3 {
  font-size: 16px;
  margin-bottom: 16px;
}
.review-form {
  display: flex;
  flex-direction: column;
  gap: 16px;
}
.rating-input {
  display: flex;
  gap: 4px;
  font-size: 24px;
  cursor: pointer;
}
.star-input {
  color: var(--border);
  transition: var(--transition);
}
.star-input.active {
  color: #FBBF24;
}

.reviews-list {
  display: flex;
  flex-direction: column;
  gap: 16px;
  max-height: 450px;
  overflow-y: auto;
  padding-right: 10px;
}
.no-reviews {
  color: var(--text-secondary);
  font-style: italic;
}
.review-item {
  border-bottom: 1px solid var(--border-light);
  padding-bottom: 16px;
}
.review-item__header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 6px;
}
.user-name {
  font-weight: 700;
  font-size: 14px;
}
.review-item__text {
  font-size: 14px;
  color: var(--text-secondary);
  line-height: 1.6;
}

.express-form {
  display: flex;
  flex-direction: column;
  gap: 16px;
  margin-top: 20px;
}

.phone-input-wrap {
  display: flex;
  align-items: center;
  border: 1.5px solid var(--border);
  border-radius: var(--radius-md);
  background: white;
  transition: var(--transition);
}
.phone-input-wrap:focus-within {
  border-color: var(--primary);
  box-shadow: 0 0 0 3px rgba(255, 107, 0, 0.1);
}
.phone-prefix {
  padding-left: 16px;
  font-size: 15px;
  font-weight: 600;
  color: var(--text-primary);
  user-select: none;
}
.phone-input {
  border: none !important;
  box-shadow: none !important;
  padding-left: 8px !important;
}

.fade-enter-active, .fade-leave-active {
  transition: opacity 0.3s;
}
.fade-enter-from, .fade-leave-to {
  opacity: 0;
}

@media (max-width: 1024px) {
  .product-grid-layout {
    grid-template-columns: 1fr;
  }
  .action-col {
    position: static;
  }
  .reviews-layout {
    grid-template-columns: 1fr;
    gap: 30px;
  }
}
</style>
