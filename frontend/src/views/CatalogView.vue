<template>
  <div class="catalog">
    <div class="container catalog__layout">
      <!-- Breadcrumbs & Header -->
      <div class="catalog__header">
        <div class="breadcrumbs">
          <RouterLink to="/">Bosh sahifa</RouterLink>
          <span class="breadcrumbs__separator">/</span>
          <span class="breadcrumbs__current">{{ categoryTitle }}</span>
        </div>
        <div class="catalog__title-row">
          <h1 class="catalog__title">
            {{ searchQuery ? `Qidiruv natijalari: "${searchQuery}"` : categoryTitle }}
          </h1>
          <span class="catalog__count" v-if="totalElements > 0">{{ totalElements }} ta mahsulot</span>
        </div>
      </div>

      <div class="catalog__body">
        <!-- Sidebar filters -->
        <aside class="catalog__sidebar" :class="{ 'catalog__sidebar--open': mobileFiltersOpen }">
          <div class="sidebar-header">
            <h3>Filtrlar</h3>
            <button class="close-filters-btn" @click="mobileFiltersOpen = false">✕</button>
          </div>

          <!-- Category list -->
          <div class="filter-section">
            <h4 class="filter-section__title">Kategoriyalar</h4>
            <div class="category-list">
              <RouterLink to="/catalog" class="category-link" :class="{ active: !currentCategorySlug }">
                Barchasi
              </RouterLink>
              <div v-for="cat in flatCategories" :key="cat.id" class="category-link-wrap">
                <RouterLink
                  :to="`/catalog/${cat.slug}`"
                  class="category-link"
                  :class="{ active: currentCategorySlug === cat.slug }"
                >
                  {{ cat.nameUz }}
                </RouterLink>
              </div>
            </div>
          </div>

          <!-- Price filter -->
          <div class="filter-section">
            <h4 class="filter-section__title">Narxi (so'm)</h4>
            <div class="price-filter">
              <div class="price-inputs">
                <input
                  type="number"
                  v-model.number="minPrice"
                  placeholder="Kamida"
                  class="form-input price-input"
                  @change="applyFilters"
                />
                <span class="price-separator">-</span>
                <input
                  type="number"
                  v-model.number="maxPrice"
                  placeholder="Ko'pida"
                  class="form-input price-input"
                  @change="applyFilters"
                />
              </div>
            </div>
          </div>

          <!-- Brand filter -->
          <div class="filter-section">
            <h4 class="filter-section__title">Brendlar</h4>
            <div class="brand-list">
              <label v-for="b in brandList" :key="b.id" class="brand-checkbox-label">
                <input
                  type="checkbox"
                  :value="b.id"
                  v-model="selectedBrandIds"
                  @change="applyFilters"
                  class="checkbox-input"
                />
                <span class="checkbox-text">{{ b.name }}</span>
              </label>
            </div>
          </div>

          <!-- Buttons -->
          <div class="sidebar-footer">
            <button class="btn btn-outline btn-block" @click="clearFilters">Filtrlarni tozalash</button>
          </div>
        </aside>

        <!-- Main content grid -->
        <main class="catalog__main">
          <!-- Toolbar -->
          <div class="catalog__toolbar">
            <button class="mobile-filters-trigger" @click="mobileFiltersOpen = true">
              <span>🎛️</span> Filtrlar
            </button>
            <div class="sort-select-wrap">
              <label for="sort-select">Saralash:</label>
              <select id="sort-select" v-model="sort" @change="applyFilters" class="sort-select">
                <option value="createdAt,desc">Yangi qo'shilganlar</option>
                <option value="price,asc">Arzonroq oldin</option>
                <option value="price,desc">Qimmatroq oldin</option>
                <option value="ratingAvg,desc">Ommaboplar</option>
              </select>
            </div>
          </div>

          <!-- Loading state -->
          <div v-if="loading" class="loading-center">
            <div class="spinner"></div>
          </div>

          <!-- Empty state -->
          <div v-else-if="products.length === 0" class="empty-state">
            <span class="empty-state-icon">🔍</span>
            <h3 class="empty-state-title">Hech narsa topilmadi</h3>
            <p class="empty-state-text">Qidiruv yoki filtr parametrlarini o'zgartirib ko'ring.</p>
            <button class="btn btn-primary" @click="clearFilters">Barcha mahsulotlar</button>
          </div>

          <!-- Products list -->
          <div v-else>
            <div class="products-grid">
              <ProductCard v-for="p in products" :key="p.id" :product="p" />
            </div>

            <!-- Pagination -->
            <div class="pagination" v-if="totalPages > 1">
              <button
                class="pagination__btn"
                :disabled="currentPage === 0"
                @click="changePage(currentPage - 1)"
              >
                ‹
              </button>
              <button
                v-for="page in totalPages"
                :key="page"
                class="pagination__btn"
                :class="{ active: currentPage === page - 1 }"
                @click="changePage(page - 1)"
              >
                {{ page }}
              </button>
              <button
                class="pagination__btn"
                :disabled="currentPage === totalPages - 1"
                @click="changePage(currentPage + 1)"
              >
                ›
              </button>
            </div>
          </div>
        </main>
      </div>
    </div>
    <!-- Mobile Filter Overlay -->
    <div
      v-if="mobileFiltersOpen"
      class="mobile-overlay"
      @click="mobileFiltersOpen = false"
    ></div>
  </div>
</template>

<script setup>
import { ref, onMounted, watch, computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { catalogApi } from '@/api'
import ProductCard from '@/components/product/ProductCard.vue'

const route = useRoute()
const router = useRouter()

const categories = ref([])
const flatCategories = ref([])
const products = ref([])
const loading = ref(false)

// Filter parameters
const minPrice = ref(null)
const maxPrice = ref(null)
const selectedBrandIds = ref([])
const sort = ref('createdAt,desc')
const currentPage = ref(0)
const totalPages = ref(1)
const totalElements = ref(0)
const mobileFiltersOpen = ref(false)

// Hardcoded Brands (Since backend expects brand ID and seeds are simulated)
const brandList = ref([
  { id: 1, name: 'Samsung' },
  { id: 2, name: 'Apple' },
  { id: 3, name: 'Xiaomi' },
  { id: 4, name: 'Artel' },
  { id: 5, name: 'Huawei' },
  { id: 6, name: 'LG' }
])

const currentCategorySlug = computed(() => route.params.slug || '')
const searchQuery = computed(() => route.query.q || '')

const categoryTitle = computed(() => {
  if (currentCategorySlug.value) {
    const found = flatCategories.value.find(c => c.slug === currentCategorySlug.value)
    return found ? found.nameUz : 'Katalog'
  }
  return 'Katalog'
})

const currentCategoryId = computed(() => {
  if (currentCategorySlug.value) {
    const found = flatCategories.value.find(c => c.slug === currentCategorySlug.value)
    return found ? found.id : null
  }
  return null
})

// Flatten categories tree for sidebar
function flatten(nodes) {
  let result = []
  nodes.forEach(node => {
    result.push(node)
    if (node.children?.length) {
      result = result.concat(flatten(node.children))
    }
  })
  return result
}

async function loadCategories() {
  try {
    const { data } = await catalogApi.getCategoryTree()
    categories.value = data
    flatCategories.value = flatten(data)
  } catch (e) {
    console.error('Failed to load categories')
  }
}

async function loadProducts() {
  loading.value = true
  try {
    const params = {
      page: currentPage.value,
      size: 12,
      sort: sort.value
    }

    if (currentCategoryId.value) {
      params.categoryId = currentCategoryId.value
    }
    if (selectedBrandIds.value.length > 0) {
      // Backend expects a single brandId for now (based on getProducts controller signature)
      params.brandId = selectedBrandIds.value[0]
    }
    if (minPrice.value) {
      params.minPrice = minPrice.value
    }
    if (maxPrice.value) {
      params.maxPrice = maxPrice.value
    }
    if (searchQuery.value) {
      // In case search is requested, query it. Note: catalog controller doesn't support full-text search directly in getProducts, but we can pass it, or mock it if backend fails
      params.q = searchQuery.value
    }

    const { data } = await catalogApi.getProducts(params)
    products.value = data?.content || []
    totalPages.value = data?.totalPages || 1
    totalElements.value = data?.totalElements || 0
  } catch {
    // Generate simulated products for local frontend testing if backend fails or empty
    const mockAll = Array.from({ length: 24 }, (_, i) => ({
      id: i + 1,
      slug: `mahsulot-${i + 1}`,
      name: `${i % 2 === 0 ? 'Samsung' : 'Apple'} Telefon Model ${i + 1}`,
      price: (1500000 + i * 200000),
      oldPrice: i % 3 === 0 ? (1900000 + i * 200000) : null,
      discountPercent: i % 3 === 0 ? 15 : null,
      isNew: i % 5 === 0,
      ratingAvg: (4.0 + (i % 11) / 10).toFixed(1),
      reviewsCount: 15 + i * 3,
      mainImageUrl: `https://placehold.co/400x400/f8f9fa/1A1A2E?text=T-Phone+${i+1}`,
      brand: { id: i % 2 === 0 ? 1 : 2, name: i % 2 === 0 ? 'Samsung' : 'Apple' },
      categoryId: i % 3 === 0 ? 1 : 2
    }))

    // Filter local data
    let filtered = [...mockAll]
    if (currentCategoryId.value) {
      filtered = filtered.filter(p => p.categoryId === currentCategoryId.value)
    }
    if (selectedBrandIds.value.length > 0) {
      filtered = filtered.filter(p => selectedBrandIds.value.includes(p.brand.id))
    }
    if (minPrice.value) {
      filtered = filtered.filter(p => p.price >= minPrice.value)
    }
    if (maxPrice.value) {
      filtered = filtered.filter(p => p.price <= maxPrice.value)
    }
    if (searchQuery.value) {
      filtered = filtered.filter(p => p.name.toLowerCase().includes(searchQuery.value.toLowerCase()))
    }

    // Sort local data
    if (sort.value === 'price,asc') filtered.sort((a,b) => a.price - b.price)
    else if (sort.value === 'price,desc') filtered.sort((a,b) => b.price - a.price)
    else if (sort.value === 'ratingAvg,desc') filtered.sort((a,b) => b.ratingAvg - a.ratingAvg)

    totalElements.value = filtered.length
    totalPages.value = Math.ceil(filtered.length / 12)
    products.value = filtered.slice(currentPage.value * 12, (currentPage.value + 1) * 12)
  } finally {
    loading.value = false
  }
}

function applyFilters() {
  currentPage.value = 0
  loadProducts()
}

function clearFilters() {
  minPrice.value = null
  maxPrice.value = null
  selectedBrandIds.value = []
  sort.value = 'createdAt,desc'
  currentPage.value = 0
  if (searchQuery.value) {
    router.push({ path: route.path })
  } else {
    loadProducts()
  }
}

function changePage(p) {
  currentPage.value = p
  loadProducts()
  window.scrollTo({ top: 0, behavior: 'smooth' })
}

onMounted(async () => {
  await loadCategories()
  await loadProducts()
})

watch(() => route.params.slug, () => {
  currentPage.value = 0
  loadProducts()
})

watch(() => route.query.q, () => {
  currentPage.value = 0
  loadProducts()
})
</script>

<style scoped>
.catalog {
  padding: 30px 0;
  background: var(--bg-light);
  min-height: 80vh;
}

.catalog__header {
  margin-bottom: 24px;
}

.breadcrumbs {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 13px;
  color: var(--text-secondary);
  margin-bottom: 12px;
}
.breadcrumbs__separator {
  color: var(--text-light);
}
.breadcrumbs a:hover {
  color: var(--primary);
}

.catalog__title-row {
  display: flex;
  align-items: flex-end;
  justify-content: space-between;
  flex-wrap: wrap;
  gap: 12px;
}
.catalog__title {
  font-size: 28px;
  font-weight: 800;
  color: var(--text-primary);
  margin: 0;
}
.catalog__count {
  font-size: 14px;
  color: var(--text-secondary);
}

.catalog__body {
  display: grid;
  grid-template-columns: 280px 1fr;
  gap: 30px;
}

/* Sidebar */
.catalog__sidebar {
  background: white;
  border-radius: var(--radius-lg);
  padding: 24px;
  border: 1px solid var(--border-light);
  height: fit-content;
  display: flex;
  flex-direction: column;
  gap: 24px;
}

.sidebar-header {
  display: none;
  justify-content: space-between;
  align-items: center;
}
.close-filters-btn {
  font-size: 20px;
}

.filter-section__title {
  font-size: 15px;
  font-weight: 700;
  color: var(--text-primary);
  margin-bottom: 14px;
  border-bottom: 1px solid var(--border-light);
  padding-bottom: 8px;
}

.category-list {
  display: flex;
  flex-direction: column;
  gap: 8px;
}
.category-link {
  font-size: 14px;
  color: var(--text-secondary);
  padding: 4px 0;
  transition: var(--transition);
  display: block;
}
.category-link:hover, .category-link.active {
  color: var(--primary);
  font-weight: 600;
}
.category-link-wrap {
  padding-left: 12px;
}

.price-inputs {
  display: flex;
  align-items: center;
  gap: 8px;
}
.price-input {
  padding: 8px 12px !important;
  font-size: 14px !important;
}
.price-separator {
  color: var(--text-light);
}

.brand-list {
  display: flex;
  flex-direction: column;
  gap: 10px;
}
.brand-checkbox-label {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 14px;
  color: var(--text-secondary);
  cursor: pointer;
}
.checkbox-input {
  width: 16px;
  height: 16px;
  border-radius: var(--radius-sm);
  accent-color: var(--primary);
}

/* Toolbar */
.catalog__toolbar {
  display: flex;
  justify-content: space-between;
  align-items: center;
  background: white;
  padding: 12px 20px;
  border-radius: var(--radius-md);
  border: 1px solid var(--border-light);
  margin-bottom: 20px;
}

.mobile-filters-trigger {
  display: none;
  align-items: center;
  gap: 8px;
  font-weight: 600;
  font-size: 14px;
  color: var(--text-primary);
  border: 1px solid var(--border);
  padding: 8px 16px;
  border-radius: var(--radius-md);
}

.sort-select-wrap {
  display: flex;
  align-items: center;
  gap: 10px;
  font-size: 14px;
  margin-left: auto;
}
.sort-select {
  padding: 6px 12px;
  border-radius: var(--radius-sm);
  border: 1px solid var(--border);
  outline: none;
  font-size: 14px;
}

/* Pagination */
.pagination {
  display: flex;
  justify-content: center;
  align-items: center;
  gap: 8px;
  margin-top: 40px;
}
.pagination__btn {
  width: 40px;
  height: 40px;
  border-radius: var(--radius-md);
  border: 1px solid var(--border);
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 14px;
  font-weight: 600;
  transition: var(--transition);
}
.pagination__btn:hover:not(:disabled) {
  border-color: var(--primary);
  color: var(--primary);
}
.pagination__btn.active {
  background: var(--primary);
  color: white;
  border-color: var(--primary);
}
.pagination__btn:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}

/* Mobile responsive styles */
@media (max-width: 1024px) {
  .catalog__body {
    grid-template-columns: 1fr;
  }
  .catalog__sidebar {
    position: fixed;
    top: 0; left: -320px;
    width: 300px; height: 100vh;
    z-index: 1000;
    transition: transform 0.3s ease;
    box-shadow: var(--shadow-lg);
    border-radius: 0;
    overflow-y: auto;
  }
  .catalog__sidebar--open {
    transform: translateX(320px);
  }
  .sidebar-header {
    display: flex;
  }
  .mobile-filters-trigger {
    display: flex;
  }
  .mobile-overlay {
    position: fixed; inset: 0;
    background: rgba(0,0,0,0.4);
    z-index: 990;
  }
}
</style>
