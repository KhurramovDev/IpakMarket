<template>
  <div class="admin-page">
    <!-- Admin not logged in guard -->
    <div v-if="!adminStore.isAdminLoggedIn" class="admin-guard">
      <div class="guard-box">
        <div class="guard-icon">🔐</div>
        <h2>Admin Paneli</h2>
        <p>Bu sahifaga kirish uchun admin hisobingiz bilan tizimga kiring.</p>
        <button class="btn-primary-lg" @click="adminStore.openAdminModal()">Admin Kirish</button>
      </div>
    </div>

    <!-- Admin Panel -->
    <div v-else class="admin-panel">
      <!-- Sidebar -->
      <aside class="admin-sidebar">
        <div class="sidebar-header">
          <div class="sidebar-logo">
            <span class="admin-badge">ADMIN</span>
          </div>
          <div class="sidebar-user">
            <div class="sidebar-user__icon">👤</div>
            <div class="sidebar-user__info">
              <span class="sidebar-user__name">Administrator</span>
              <span class="sidebar-user__role">Admin</span>
            </div>
          </div>
        </div>

        <nav class="sidebar-nav">
          <button
            v-for="tab in tabs"
            :key="tab.id"
            class="sidebar-nav__item"
            :class="{ active: activeTab === tab.id }"
            @click="activeTab = tab.id"
          >
            <span class="sidebar-nav__icon">{{ tab.icon }}</span>
            <span>{{ tab.label }}</span>
          </button>
        </nav>

        <button class="sidebar-logout" @click="handleLogout">
          <span>🚪</span> Chiqish
        </button>
      </aside>

      <!-- Main Content -->
      <main class="admin-main">

        <!-- PRODUCTS TAB -->
        <div v-if="activeTab === 'products'" class="admin-section">
          <div class="section-header">
            <h1>Mahsulotlar</h1>
            <button class="btn-add" @click="openAddProduct">+ Mahsulot qo'shish</button>
          </div>

          <!-- Products Table -->
          <div class="admin-table-wrap">
            <div v-if="loadingProducts" class="loading-center"><div class="spinner"></div></div>
            <table v-else class="admin-table">
              <thead>
                <tr>
                  <th>ID</th>
                  <th>Nomi</th>
                  <th>Narxi</th>
                  <th>Zaxira</th>
                  <th>Holat</th>
                  <th>Amallar</th>
                </tr>
              </thead>
              <tbody>
                <tr v-for="p in products" :key="p.id">
                  <td>#{{ p.id }}</td>
                  <td>
                    <div class="product-name-cell">
                      <img v-if="p.images?.[0]?.imageUrl" :src="p.images[0].imageUrl" class="product-thumb" />
                      <span>{{ p.name }}</span>
                    </div>
                  </td>
                  <td>{{ formatPrice(p.price) }} so'm</td>
                  <td>{{ p.stockQuantity }}</td>
                  <td>
                    <span class="status-badge" :class="p.isActive ? 'active' : 'inactive'">
                      {{ p.isActive ? 'Faol' : 'Faol emas' }}
                    </span>
                  </td>
                  <td>
                    <div class="action-btns">
                      <button class="btn-edit" @click="openEditProduct(p)">✏️</button>
                      <button class="btn-delete" @click="deleteProduct(p.id)">🗑️</button>
                    </div>
                  </td>
                </tr>
              </tbody>
            </table>
          </div>
        </div>

        <!-- ORDERS TAB -->
        <div v-if="activeTab === 'orders'" class="admin-section">
          <div class="section-header">
            <h1>Buyurtmalar</h1>
          </div>
          <div class="admin-table-wrap">
            <div v-if="loadingOrders" class="loading-center"><div class="spinner"></div></div>
            <table v-else class="admin-table">
              <thead>
                <tr>
                  <th>Raqam</th>
                  <th>Mijoz</th>
                  <th>Summa</th>
                  <th>Holat</th>
                  <th>Sana</th>
                  <th>Amallar</th>
                </tr>
              </thead>
              <tbody>
                <tr v-for="o in orders" :key="o.id">
                  <td>{{ o.orderNumber }}</td>
                  <td>{{ o.user?.fullName || o.user?.email || '—' }}</td>
                  <td>{{ formatPrice(o.totalAmount) }} so'm</td>
                  <td>
                    <span class="status-badge" :class="getOrderStatusClass(o.status)">
                      {{ getOrderStatusLabel(o.status) }}
                    </span>
                  </td>
                  <td>{{ formatDate(o.createdAt) }}</td>
                  <td>
                    <select class="status-select" :value="o.status" @change="changeOrderStatus(o.id, $event.target.value)">
                      <option v-for="s in orderStatuses" :key="s.value" :value="s.value">{{ s.label }}</option>
                    </select>
                  </td>
                </tr>
              </tbody>
            </table>
          </div>
        </div>

      </main>
    </div>

    <!-- Add/Edit Product Modal -->
    <Transition name="fade">
      <div v-if="showProductModal" class="modal-overlay" @click.self="closeProductModal">
        <div class="product-modal">
          <div class="product-modal__header">
            <h2>{{ editingProduct ? 'Mahsulotni tahrirlash' : 'Yangi mahsulot qo\'shish' }}</h2>
            <button class="modal-close" @click="closeProductModal">✕</button>
          </div>

          <form @submit.prevent="saveProduct" class="product-form">
            <!-- Basic Info -->
            <div class="form-row">
              <div class="form-group">
                <label class="form-label">Nomi (Uzbekcha) *</label>
                <input v-model="form.name" type="text" class="form-input" required placeholder="Mahsulot nomi" />
              </div>
              <div class="form-group">
                <label class="form-label">SKU</label>
                <input v-model="form.sku" type="text" class="form-input" placeholder="SKU-001" />
              </div>
            </div>

            <div class="form-group">
              <label class="form-label">Tavsif</label>
              <textarea v-model="form.description" class="form-input form-textarea" rows="3" placeholder="Mahsulot haqida..."></textarea>
            </div>

            <div class="form-row">
              <div class="form-group">
                <label class="form-label">Narxi (so'm) *</label>
                <input v-model.number="form.price" type="number" class="form-input" required min="0" placeholder="0" />
              </div>
              <div class="form-group">
                <label class="form-label">Eski narxi (so'm)</label>
                <input v-model.number="form.oldPrice" type="number" class="form-input" min="0" placeholder="0" />
              </div>
              <div class="form-group">
                <label class="form-label">Zaxira *</label>
                <input v-model.number="form.stockQuantity" type="number" class="form-input" required min="0" placeholder="0" />
              </div>
            </div>

            <div class="form-row">
              <div class="form-group">
                <label class="form-label">Kategoriya *</label>
                <select v-model.number="form.categoryId" class="form-input" required>
                  <option value="">Tanlang...</option>
                  <option v-for="cat in allCategories" :key="cat.id" :value="cat.id">{{ cat.nameUz }}</option>
                </select>
              </div>
              <div class="form-group">
                <label class="form-label">Chegirma %</label>
                <input v-model.number="form.discountPercent" type="number" class="form-input" min="0" max="100" placeholder="0" />
              </div>
            </div>

            <!-- Images Section -->
            <div class="form-group">
              <label class="form-label">Rasm URL lari (kamida 1 ta, maksimum 5 ta)</label>
              <div class="image-urls">
                <div v-for="(img, idx) in form.imageUrls" :key="idx" class="image-url-row">
                  <div class="image-preview-wrap">
                    <img v-if="img" :src="img" class="img-preview" @error="onImgError($event)" />
                    <div v-else class="img-placeholder">📷</div>
                  </div>
                  <input
                    v-model="form.imageUrls[idx]"
                    type="url"
                    class="form-input"
                    :placeholder="`Rasm URL ${idx + 1}`"
                  />
                  <button type="button" class="btn-remove-img" @click="removeImageUrl(idx)" v-if="form.imageUrls.length > 1">✕</button>
                </div>
                <button type="button" class="btn-add-img" @click="addImageUrl" v-if="form.imageUrls.length < 5">
                  + Rasm URL qo'shish
                </button>
              </div>
            </div>

            <div class="form-group form-checkbox">
              <label>
                <input type="checkbox" v-model="form.isNew" />
                <span>Yangi mahsulot</span>
              </label>
            </div>

            <div v-if="formError" class="error-msg">⚠️ {{ formError }}</div>

            <div class="form-actions">
              <button type="button" class="btn-cancel" @click="closeProductModal">Bekor qilish</button>
              <button type="submit" class="btn-save" :disabled="savingProduct">
                <span v-if="savingProduct" class="spinner-sm"></span>
                <span v-else>{{ editingProduct ? 'Saqlash' : 'Qo\'shish' }}</span>
              </button>
            </div>
          </form>
        </div>
      </div>
    </Transition>
  </div>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue'
import { useAdminStore } from '@/stores/admin'
import { useToastStore } from '@/stores/toast'

const adminStore = useAdminStore()
const toastStore = useToastStore()

const activeTab = ref('products')
const tabs = [
  { id: 'products', label: 'Mahsulotlar', icon: '📦' },
  { id: 'orders', label: 'Buyurtmalar', icon: '🛒' },
]

// Products
const products = ref([])
const loadingProducts = ref(false)
const showProductModal = ref(false)
const editingProduct = ref(null)
const savingProduct = ref(false)
const formError = ref('')
const allCategories = ref([])

const form = ref({
  name: '',
  sku: '',
  description: '',
  price: 0,
  oldPrice: null,
  stockQuantity: 0,
  categoryId: '',
  discountPercent: null,
  isNew: false,
  imageUrls: ['', '', ''] // Start with 3 empty URL fields
})

// Orders
const orders = ref([])
const loadingOrders = ref(false)

const orderStatuses = [
  { value: 'PENDING', label: 'Kutilmoqda' },
  { value: 'CONFIRMED', label: 'Tasdiqlandi' },
  { value: 'PROCESSING', label: 'Jarayonda' },
  { value: 'SHIPPED', label: 'Yetkazilmoqda' },
  { value: 'DELIVERED', label: 'Yetkazildi' },
  { value: 'CANCELLED', label: 'Bekor qilindi' },
]

onMounted(async () => {
  if (adminStore.isAdminLoggedIn) {
    await Promise.all([loadProducts(), loadCategories()])
  }
})

async function loadProducts() {
  loadingProducts.value = true
  try {
    const api = adminStore.adminApi()
    const { data } = await api.getProducts({ size: 100 })
    products.value = data.content || data || []
  } catch (e) {
    toastStore.error('Mahsulotlarni yuklashda xatolik')
  } finally {
    loadingProducts.value = false
  }
}

async function loadCategories() {
  try {
    const api = adminStore.adminApi()
    const { data } = await api.getCategories()
    // Flatten the tree
    const flat = []
    function flatten(cats) {
      cats.forEach(c => {
        flat.push(c)
        if (c.children?.length) flatten(c.children)
      })
    }
    flatten(Array.isArray(data) ? data : [])
    allCategories.value = flat
  } catch (e) {
    console.error('Categories load failed', e)
  }
}

async function loadOrders() {
  loadingOrders.value = true
  try {
    const api = adminStore.adminApi()
    const { data } = await api.getOrders()
    orders.value = Array.isArray(data) ? data : []
  } catch (e) {
    toastStore.error('Buyurtmalarni yuklashda xatolik')
  } finally {
    loadingOrders.value = false
  }
}

// Watch tab change
import { watch } from 'vue'
watch(activeTab, (tab) => {
  if (tab === 'orders' && orders.value.length === 0) loadOrders()
  if (tab === 'products' && products.value.length === 0) loadProducts()
})

function openAddProduct() {
  editingProduct.value = null
  form.value = {
    name: '', sku: '', description: '',
    price: 0, oldPrice: null, stockQuantity: 0,
    categoryId: '', discountPercent: null, isNew: false,
    imageUrls: ['', '', '']
  }
  formError.value = ''
  showProductModal.value = true
}

function openEditProduct(product) {
  editingProduct.value = product
  const urls = product.images?.map(img => img.imageUrl) || []
  while (urls.length < 3) urls.push('')
  form.value = {
    name: product.name || '',
    sku: product.sku || '',
    description: product.description || '',
    price: product.price || 0,
    oldPrice: product.oldPrice || null,
    stockQuantity: product.stockQuantity || 0,
    categoryId: product.category?.id || '',
    discountPercent: product.discountPercent || null,
    isNew: product.isNew || false,
    imageUrls: urls.slice(0, 5)
  }
  formError.value = ''
  showProductModal.value = true
}

function closeProductModal() {
  showProductModal.value = false
  editingProduct.value = null
}

function addImageUrl() {
  if (form.value.imageUrls.length < 5) {
    form.value.imageUrls.push('')
  }
}

function removeImageUrl(idx) {
  form.value.imageUrls.splice(idx, 1)
}

function onImgError(e) {
  e.target.style.display = 'none'
}

async function saveProduct() {
  if (savingProduct.value) return
  savingProduct.value = true
  formError.value = ''

  const validUrls = form.value.imageUrls.filter(u => u.trim())
  if (validUrls.length === 0) {
    formError.value = 'Kamida 1 ta rasm URL kiriting'
    savingProduct.value = false
    return
  }

  const payload = {
    name: form.value.name,
    sku: form.value.sku || null,
    description: form.value.description || null,
    price: form.value.price,
    oldPrice: form.value.oldPrice || null,
    stockQuantity: form.value.stockQuantity,
    category: { id: form.value.categoryId },
    discountPercent: form.value.discountPercent || null,
    isNew: form.value.isNew,
    images: validUrls.map((url, idx) => ({ imageUrl: url, displayOrder: idx, isPrimary: idx === 0 }))
  }

  try {
    const api = adminStore.adminApi()
    if (editingProduct.value) {
      await api.updateProduct(editingProduct.value.id, payload)
      toastStore.success('Mahsulot yangilandi!')
    } else {
      await api.createProduct(payload)
      toastStore.success('Mahsulot qo\'shildi!')
    }
    closeProductModal()
    await loadProducts()
  } catch (e) {
    formError.value = e.response?.data?.message || e.response?.data || 'Xatolik yuz berdi'
  } finally {
    savingProduct.value = false
  }
}

async function deleteProduct(id) {
  if (!confirm('Mahsulotni o\'chirishni tasdiqlaysizmi?')) return
  try {
    const api = adminStore.adminApi()
    await api.deleteProduct(id)
    toastStore.success('Mahsulot o\'chirildi')
    await loadProducts()
  } catch (e) {
    toastStore.error('O\'chirishda xatolik')
  }
}

async function changeOrderStatus(orderId, status) {
  try {
    const api = adminStore.adminApi()
    await api.updateOrderStatus(orderId, status)
    toastStore.success('Buyurtma holati yangilandi')
    await loadOrders()
  } catch (e) {
    toastStore.error('Yangilashda xatolik')
  }
}

function handleLogout() {
  adminStore.adminLogout()
  toastStore.success('Admin panelindan chiqdingiz')
}

function formatPrice(price) {
  if (!price) return '0'
  return Number(price).toLocaleString('uz-UZ')
}

function formatDate(dateStr) {
  if (!dateStr) return '—'
  return new Date(dateStr).toLocaleDateString('uz-UZ')
}

function getOrderStatusLabel(status) {
  const found = orderStatuses.find(s => s.value === status)
  return found ? found.label : status
}

function getOrderStatusClass(status) {
  const map = {
    PENDING: 'pending',
    CONFIRMED: 'confirmed',
    PROCESSING: 'processing',
    SHIPPED: 'shipped',
    DELIVERED: 'active',
    CANCELLED: 'inactive'
  }
  return map[status] || ''
}
</script>

<style scoped>
.admin-page {
  min-height: 100vh;
  background: #f4f6fa;
}

/* Guard */
.admin-guard {
  min-height: 80vh;
  display: flex;
  align-items: center;
  justify-content: center;
}
.guard-box {
  text-align: center;
  background: white;
  border-radius: 20px;
  padding: 60px 40px;
  box-shadow: 0 4px 20px rgba(0,0,0,0.08);
  max-width: 420px;
  width: 100%;
}
.guard-icon { font-size: 64px; margin-bottom: 20px; }
.guard-box h2 { font-size: 24px; font-weight: 800; margin-bottom: 10px; }
.guard-box p { color: var(--text-secondary); margin-bottom: 24px; }
.btn-primary-lg {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  padding: 14px 32px;
  background: var(--primary);
  color: white;
  border-radius: 10px;
  font-size: 15px;
  font-weight: 700;
  cursor: pointer;
  transition: all 0.2s;
  border: none;
}
.btn-primary-lg:hover {
  background: var(--primary-dark);
  transform: translateY(-1px);
}

/* Panel Layout */
.admin-panel {
  display: flex;
  min-height: 100vh;
}

/* Sidebar */
.admin-sidebar {
  width: 240px;
  background: #0f0e1a;
  display: flex;
  flex-direction: column;
  flex-shrink: 0;
  position: sticky;
  top: 0;
  height: 100vh;
  overflow-y: auto;
}

.sidebar-header {
  padding: 24px 20px 20px;
  border-bottom: 1px solid rgba(255,255,255,0.06);
}
.admin-badge {
  background: var(--primary);
  color: white;
  font-size: 10px;
  font-weight: 800;
  padding: 3px 8px;
  border-radius: 4px;
  letter-spacing: 1px;
  margin-bottom: 16px;
  display: inline-block;
}
.sidebar-user {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-top: 16px;
}
.sidebar-user__icon {
  width: 36px; height: 36px;
  border-radius: 50%;
  background: rgba(255,255,255,0.08);
  display: flex; align-items: center; justify-content: center;
  font-size: 18px;
}
.sidebar-user__name {
  display: block;
  font-size: 13px;
  font-weight: 600;
  color: white;
}
.sidebar-user__role {
  display: block;
  font-size: 11px;
  color: rgba(255,255,255,0.4);
}

.sidebar-nav {
  flex: 1;
  padding: 16px 12px;
  display: flex;
  flex-direction: column;
  gap: 4px;
}
.sidebar-nav__item {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 12px 14px;
  border-radius: 10px;
  color: rgba(255,255,255,0.5);
  font-size: 14px;
  font-weight: 500;
  cursor: pointer;
  transition: all 0.2s;
  background: none;
  border: none;
  width: 100%;
  text-align: left;
}
.sidebar-nav__item:hover {
  background: rgba(255,255,255,0.06);
  color: white;
}
.sidebar-nav__item.active {
  background: rgba(255,107,0,0.15);
  color: var(--primary);
}
.sidebar-nav__icon { font-size: 18px; }

.sidebar-logout {
  margin: 12px;
  padding: 12px 14px;
  border-radius: 10px;
  color: rgba(255,255,255,0.3);
  font-size: 13px;
  cursor: pointer;
  transition: all 0.2s;
  background: none;
  border: 1px solid rgba(255,255,255,0.06);
  display: flex;
  align-items: center;
  gap: 8px;
}
.sidebar-logout:hover {
  border-color: rgba(239,68,68,0.4);
  color: #f87171;
}

/* Main Content */
.admin-main {
  flex: 1;
  padding: 32px;
  overflow-y: auto;
}

.admin-section { }

.section-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 24px;
}
.section-header h1 {
  font-size: 24px;
  font-weight: 800;
  color: #1a1a2e;
}

.btn-add {
  display: flex;
  align-items: center;
  gap: 6px;
  padding: 10px 20px;
  background: var(--primary);
  color: white;
  border-radius: 8px;
  font-size: 14px;
  font-weight: 700;
  cursor: pointer;
  transition: all 0.2s;
  border: none;
}
.btn-add:hover {
  background: var(--primary-dark);
  transform: translateY(-1px);
}

/* Table */
.admin-table-wrap {
  background: white;
  border-radius: 16px;
  box-shadow: 0 2px 12px rgba(0,0,0,0.06);
  overflow: hidden;
}
.admin-table {
  width: 100%;
  border-collapse: collapse;
}
.admin-table th {
  padding: 14px 16px;
  text-align: left;
  font-size: 12px;
  font-weight: 700;
  color: var(--text-secondary);
  text-transform: uppercase;
  letter-spacing: 0.5px;
  border-bottom: 1px solid var(--border);
  background: #f8f9fa;
}
.admin-table td {
  padding: 14px 16px;
  font-size: 14px;
  color: var(--text-primary);
  border-bottom: 1px solid var(--border);
}
.admin-table tr:last-child td { border-bottom: none; }
.admin-table tr:hover td { background: #f8f9fa; }

.product-name-cell {
  display: flex;
  align-items: center;
  gap: 10px;
}
.product-thumb {
  width: 40px; height: 40px;
  border-radius: 8px;
  object-fit: cover;
  flex-shrink: 0;
}

.status-badge {
  display: inline-flex;
  align-items: center;
  padding: 3px 10px;
  border-radius: 20px;
  font-size: 12px;
  font-weight: 600;
}
.status-badge.active { background: rgba(16,185,129,0.1); color: #059669; }
.status-badge.inactive { background: rgba(239,68,68,0.1); color: #dc2626; }
.status-badge.pending { background: rgba(245,158,11,0.1); color: #d97706; }
.status-badge.confirmed { background: rgba(59,130,246,0.1); color: #2563eb; }
.status-badge.processing { background: rgba(139,92,246,0.1); color: #7c3aed; }
.status-badge.shipped { background: rgba(20,184,166,0.1); color: #0d9488; }

.action-btns { display: flex; gap: 6px; }
.btn-edit, .btn-delete {
  width: 32px; height: 32px;
  border-radius: 8px;
  display: flex; align-items: center; justify-content: center;
  cursor: pointer;
  font-size: 15px;
  border: none;
  transition: all 0.2s;
}
.btn-edit { background: rgba(59,130,246,0.1); }
.btn-edit:hover { background: rgba(59,130,246,0.2); }
.btn-delete { background: rgba(239,68,68,0.1); }
.btn-delete:hover { background: rgba(239,68,68,0.2); }

.status-select {
  padding: 4px 8px;
  border: 1px solid var(--border);
  border-radius: 6px;
  font-size: 12px;
  cursor: pointer;
  outline: none;
}

/* Product Modal */
.modal-overlay {
  position: fixed;
  inset: 0;
  background: rgba(0,0,0,0.5);
  backdrop-filter: blur(6px);
  z-index: 1000;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 20px;
}

.product-modal {
  background: white;
  border-radius: 20px;
  width: 100%;
  max-width: 700px;
  max-height: 90vh;
  overflow-y: auto;
  box-shadow: 0 30px 60px rgba(0,0,0,0.2);
}

.product-modal__header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 24px 28px;
  border-bottom: 1px solid var(--border);
  position: sticky;
  top: 0;
  background: white;
  z-index: 1;
}
.product-modal__header h2 { font-size: 18px; font-weight: 700; }

.modal-close {
  width: 32px; height: 32px;
  border-radius: 50%;
  background: var(--bg-light);
  display: flex; align-items: center; justify-content: center;
  font-size: 14px;
  cursor: pointer;
  border: none;
  color: var(--text-secondary);
  transition: all 0.2s;
}
.modal-close:hover { background: var(--border); }

.product-form {
  padding: 24px 28px;
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.form-row {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(160px, 1fr));
  gap: 16px;
}

.form-group {
  display: flex;
  flex-direction: column;
  gap: 6px;
}

.form-label {
  font-size: 13px;
  font-weight: 600;
  color: var(--text-secondary);
}

.form-input {
  padding: 10px 14px;
  border: 1.5px solid var(--border);
  border-radius: 8px;
  font-size: 14px;
  color: var(--text-primary);
  outline: none;
  transition: border-color 0.2s;
  width: 100%;
  box-sizing: border-box;
  background: white;
}
.form-input:focus { border-color: var(--primary); }
.form-textarea { resize: vertical; font-family: inherit; }

/* Image URLs */
.image-urls {
  display: flex;
  flex-direction: column;
  gap: 10px;
}
.image-url-row {
  display: flex;
  align-items: center;
  gap: 10px;
}
.image-preview-wrap {
  width: 48px; height: 48px;
  border-radius: 8px;
  border: 1.5px solid var(--border);
  overflow: hidden;
  flex-shrink: 0;
  display: flex; align-items: center; justify-content: center;
  background: #f8f9fa;
}
.img-preview {
  width: 100%; height: 100%;
  object-fit: cover;
}
.img-placeholder {
  font-size: 20px;
  color: var(--text-light);
}
.btn-remove-img {
  width: 28px; height: 28px;
  border-radius: 50%;
  background: rgba(239,68,68,0.1);
  color: #dc2626;
  font-size: 12px;
  cursor: pointer;
  border: none;
  flex-shrink: 0;
  display: flex; align-items: center; justify-content: center;
  transition: background 0.2s;
}
.btn-remove-img:hover { background: rgba(239,68,68,0.2); }
.btn-add-img {
  align-self: flex-start;
  padding: 8px 14px;
  border: 1.5px dashed var(--border);
  border-radius: 8px;
  font-size: 13px;
  color: var(--primary);
  font-weight: 600;
  cursor: pointer;
  background: none;
  transition: all 0.2s;
}
.btn-add-img:hover { border-color: var(--primary); background: rgba(255,107,0,0.04); }

.form-checkbox label {
  display: flex;
  align-items: center;
  gap: 8px;
  cursor: pointer;
  font-size: 14px;
}

.error-msg {
  background: rgba(239,68,68,0.08);
  border: 1px solid rgba(239,68,68,0.25);
  border-radius: 8px;
  padding: 10px 14px;
  font-size: 13px;
  color: #dc2626;
}

.form-actions {
  display: flex;
  justify-content: flex-end;
  gap: 12px;
  padding-top: 8px;
  border-top: 1px solid var(--border);
}
.btn-cancel {
  padding: 10px 20px;
  border: 1.5px solid var(--border);
  border-radius: 8px;
  font-size: 14px;
  color: var(--text-secondary);
  cursor: pointer;
  background: none;
  transition: all 0.2s;
}
.btn-cancel:hover { border-color: var(--text-secondary); color: var(--text-primary); }
.btn-save {
  padding: 10px 24px;
  background: var(--primary);
  color: white;
  border-radius: 8px;
  font-size: 14px;
  font-weight: 700;
  cursor: pointer;
  border: none;
  display: flex; align-items: center; gap: 8px;
  transition: all 0.2s;
}
.btn-save:hover:not(:disabled) { background: var(--primary-dark); }
.btn-save:disabled { opacity: 0.6; cursor: not-allowed; }

/* Loading */
.loading-center {
  display: flex; align-items: center; justify-content: center;
  padding: 60px;
}
.spinner {
  width: 36px; height: 36px;
  border: 3px solid var(--border);
  border-top-color: var(--primary);
  border-radius: 50%;
  animation: spin 0.8s linear infinite;
}
.spinner-sm {
  width: 18px; height: 18px;
  border: 2px solid rgba(255,255,255,0.3);
  border-top-color: white;
  border-radius: 50%;
  animation: spin 0.8s linear infinite;
}

.fade-enter-active, .fade-leave-active { transition: opacity 0.25s; }
.fade-enter-from, .fade-leave-to { opacity: 0; }

@keyframes spin { to { transform: rotate(360deg); } }

@media (max-width: 768px) {
  .admin-sidebar { width: 200px; }
  .admin-main { padding: 16px; }
  .form-row { grid-template-columns: 1fr; }
}
</style>
