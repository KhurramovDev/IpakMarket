<template>
  <div class="home">
    <!-- Hero Section -->
    <section class="hero">
      <div class="container hero__layout">
        <!-- Slider -->
        <div class="hero__slider" ref="sliderRef">
          <div class="slider__track" :style="{ transform: `translateX(-${currentSlide * 100}%)` }">
            <div v-for="(banner, i) in banners" :key="i" class="slide">
              <img :src="banner.imageUrl || bannerPlaceholders[i % 3]" :alt="banner.title" class="slide__img" />
              <div class="slide__overlay">
                <div class="slide__content">
                  <h1 class="slide__title">{{ banner.title || 'Katta chegirmalar' }}</h1>
                  <p class="slide__subtitle">Hoziroq buyurtma bering va tejang</p>
                  <RouterLink :to="banner.linkUrl || '/catalog'" class="btn btn-primary btn-lg">Xarid qilish</RouterLink>
                </div>
              </div>
            </div>
          </div>

          <!-- Arrows -->
          <button class="slider__arrow slider__arrow--prev" @click="prevSlide">‹</button>
          <button class="slider__arrow slider__arrow--next" @click="nextSlide">›</button>

          <!-- Dots -->
          <div class="slider__dots">
            <span v-for="(_, i) in banners" :key="i" class="slider__dot"
              :class="{ active: i === currentSlide }" @click="currentSlide = i"></span>
          </div>
        </div>
      </div>
    </section>

    <!-- Category Grid (3D) -->
    <section class="section">
      <div class="container">
        <div class="section-header">
          <h2 class="section-title">Kategoriyalar</h2>
          <RouterLink to="/catalog" class="view-all">Barchasi →</RouterLink>
        </div>
        <div v-if="categoriesLoading" class="loading-center"><div class="spinner"></div></div>
        <div v-else class="categories-grid">
          <RouterLink v-for="cat in homeCategories" :key="cat.id"
            :to="`/catalog/${cat.slug}`" class="category-card">
            <div class="category-card__bg"></div>
            <div class="category-card__content">
              <span class="category-card__name">{{ cat.nameUz }}</span>
            </div>
            <div class="category-card__icon">{{ cat.icon3dUrl || '📦' }}</div>
          </RouterLink>
        </div>
      </div>
    </section>

    <!-- Featured Products -->
    <section class="section section--gray">
      <div class="container">
        <div class="section-header">
          <div>
            <h2 class="section-title">Ommabop mahsulotlar</h2>
            <p class="section-subtitle">Eng ko'p sotib olinganlar</p>
          </div>
          <div class="filter-chips">
            <span class="chip" :class="{ active: activeTab === 'new' }" @click="activeTab = 'new'">Yangi</span>
            <span class="chip" :class="{ active: activeTab === 'discount' }" @click="activeTab = 'discount'">Chegirma</span>
          </div>
        </div>
        <div v-if="productsLoading" class="loading-center"><div class="spinner"></div></div>
        <div v-else class="products-grid">
          <ProductCard v-for="p in products" :key="p.id" :product="p" />
        </div>
        <div class="section-footer">
          <RouterLink to="/catalog" class="btn btn-outline btn-lg">Barcha mahsulotlar →</RouterLink>
        </div>
      </div>
    </section>

    <!-- Promo Banner -->
    <section class="section">
      <div class="container">
        <div class="promo-banner">
          <div class="promo-banner__content">
            <span class="promo-banner__tag">Maxsus taklif</span>
            <h2 class="promo-banner__title">Turon muddatli to'lov</h2>
            <p class="promo-banner__text">Xohlagan mahsulotni oylik to'lovlarga ajratib sotib oling</p>
            <RouterLink to="/catalog" class="btn btn-primary">Xarid qilish</RouterLink>
          </div>
          <div class="promo-banner__img">💳</div>
        </div>
      </div>
    </section>
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted, watch } from 'vue'
import { catalogApi } from '@/api'
import ProductCard from '@/components/product/ProductCard.vue'

const banners = ref([
  { title: 'Yozgi chegirmalar -40%', linkUrl: '/catalog', imageUrl: '' },
  { title: 'Yangi elektronika', linkUrl: '/catalog', imageUrl: '' },
  { title: 'Maishiy texnika', linkUrl: '/catalog', imageUrl: '' }
])
const bannerPlaceholders = [
  'https://placehold.co/1200x450/FF6B00/white?text=Yozgi+Chegirmalar',
  'https://placehold.co/1200x450/1A1A2E/white?text=Yangi+Elektronika',
  'https://placehold.co/1200x450/10B981/white?text=Maishiy+Texnika'
]

const currentSlide = ref(0)
let slideInterval = null

function nextSlide() { currentSlide.value = (currentSlide.value + 1) % banners.value.length }
function prevSlide() { currentSlide.value = (currentSlide.value - 1 + banners.value.length) % banners.value.length }

const homeCategories = ref([])
const categoriesLoading = ref(true)
const products = ref([])
const productsLoading = ref(true)
const activeTab = ref('new')

onMounted(async () => {
  slideInterval = setInterval(nextSlide, 5000)

  try {
    const [catRes, bannerRes, prodRes] = await Promise.all([
      catalogApi.getHomeGrid(),
      catalogApi.getActiveBanners(),
      catalogApi.getProducts({ size: 8, sort: 'createdAt,desc' })
    ])
    homeCategories.value = catRes.data || []
    if (bannerRes.data?.length) banners.value = bannerRes.data
    products.value = prodRes.data?.content || []
  } catch {
    // Mock data if backend offline
    homeCategories.value = [
      { id: 1, slug: 'elektronika', nameUz: 'Elektronika', icon3dUrl: '💻' },
      { id: 2, slug: 'kiyim', nameUz: 'Kiyim-kechak', icon3dUrl: '👗' },
      { id: 3, slug: 'oziq-ovqat', nameUz: 'Oziq-ovqat', icon3dUrl: '🍎' },
      { id: 4, slug: 'uy-jihozlari', nameUz: 'Uy jihozlari', icon3dUrl: '🛋️' },
      { id: 5, slug: 'sport', nameUz: 'Sport', icon3dUrl: '⚽' },
      { id: 6, slug: 'bolalar', nameUz: 'Bolalar', icon3dUrl: '🧸' }
    ]
    products.value = Array.from({ length: 8 }, (_, i) => ({
      id: i + 1, slug: `mahsulot-${i + 1}`,
      name: `Mahsulot nomi ${i + 1} — bu juda yaxshi mahsulot`,
      price: (100000 + i * 50000), oldPrice: i % 2 === 0 ? (150000 + i * 50000) : null,
      discountPercent: i % 2 === 0 ? 30 : null, isNew: i % 3 === 0,
      ratingAvg: (3.5 + (i % 15) / 10).toFixed(1), reviewsCount: 10 + i * 7,
      mainImageUrl: `https://placehold.co/400x400/f8f9fa/1A1A2E?text=Mahsulot+${i+1}`
    }))
  } finally {
    categoriesLoading.value = false
    productsLoading.value = false
  }
})

onUnmounted(() => clearInterval(slideInterval))

watch(activeTab, async (tab) => {
  productsLoading.value = true
  try {
    const { data } = await catalogApi.getProducts({
      size: 8, isNew: tab === 'new',
      sort: tab === 'discount' ? 'discountPercent,desc' : 'createdAt,desc'
    })
    products.value = data?.content || []
  } catch {} finally {
    productsLoading.value = false
  }
})
</script>

<style scoped>
/* Hero */
.hero { background: var(--bg-light); overflow: hidden; }
.hero__layout { padding-top: 24px; padding-bottom: 24px; }

.hero__slider {
  position: relative;
  border-radius: var(--radius-xl);
  overflow: hidden;
  aspect-ratio: 16/5;
  box-shadow: var(--shadow-md);
}
.slider__track { display: flex; height: 100%; transition: transform 0.5s cubic-bezier(0.25,0.46,0.45,0.94); }
.slide { position: relative; min-width: 100%; height: 100%; }
.slide__img { width: 100%; height: 100%; object-fit: cover; }
.slide__overlay {
  position: absolute; inset: 0;
  background: linear-gradient(90deg, rgba(0,0,0,0.55) 0%, rgba(0,0,0,0.1) 60%, transparent);
  display: flex; align-items: center;
}
.slide__content { padding: 0 60px; color: white; max-width: 500px; }
.slide__title { font-size: 36px; font-weight: 800; line-height: 1.2; margin-bottom: 8px; }
.slide__subtitle { font-size: 16px; opacity: 0.85; margin-bottom: 24px; }
.slider__arrow {
  position: absolute; top: 50%; transform: translateY(-50%);
  width: 44px; height: 44px;
  background: rgba(255,255,255,0.9);
  border-radius: 50%;
  font-size: 22px;
  display: flex; align-items: center; justify-content: center;
  box-shadow: var(--shadow-md);
  cursor: pointer;
  transition: var(--transition);
  z-index: 10;
}
.slider__arrow:hover { background: white; transform: translateY(-50%) scale(1.1); }
.slider__arrow--prev { left: 16px; }
.slider__arrow--next { right: 16px; }
.slider__dots { position: absolute; bottom: 16px; left: 50%; transform: translateX(-50%); display: flex; gap: 8px; }
.slider__dot {
  width: 8px; height: 8px;
  border-radius: 50%;
  background: rgba(255,255,255,0.5);
  cursor: pointer;
  transition: var(--transition);
}
.slider__dot.active { background: white; width: 24px; border-radius: 4px; }

/* Section header */
.section-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 28px;
  flex-wrap: wrap;
  gap: 12px;
}
.view-all { font-size: 14px; color: var(--primary); font-weight: 600; transition: var(--transition); }
.view-all:hover { opacity: 0.8; }
.filter-chips { display: flex; gap: 8px; }

.section--gray { background: var(--bg-light); }

/* Categories Grid */
.categories-grid {
  display: grid;
  grid-template-columns: repeat(6, 1fr);
  gap: 16px;
}
.category-card {
  position: relative;
  border-radius: var(--radius-lg);
  overflow: hidden;
  aspect-ratio: 4/3;
  cursor: pointer;
  text-decoration: none;
  transition: var(--transition);
  background: white;
  border: 1px solid var(--border-light);
  display: flex; align-items: flex-end;
}
.category-card:hover { transform: translateY(-4px); box-shadow: var(--shadow-hover); }
.category-card__bg {
  position: absolute; inset: 0;
  background: linear-gradient(135deg, var(--primary-bg) 0%, #fff 100%);
}
.category-card__content {
  position: relative; z-index: 2;
  padding: 12px;
}
.category-card__name { font-size: 13px; font-weight: 700; color: var(--text-primary); }
.category-card__icon {
  position: absolute;
  right: 8px; bottom: 8px;
  font-size: 40px;
  opacity: 0.9;
  transform: rotate(-10deg);
  transition: transform 0.3s ease;
}
.category-card:hover .category-card__icon { transform: rotate(0) scale(1.15); }

/* Promo */
.promo-banner {
  background: linear-gradient(135deg, var(--primary) 0%, #FF8C3A 100%);
  border-radius: var(--radius-xl);
  padding: 48px 60px;
  display: flex;
  align-items: center;
  justify-content: space-between;
  color: white;
  overflow: hidden;
  position: relative;
}
.promo-banner::before {
  content: '';
  position: absolute;
  top: -60px; right: -60px;
  width: 240px; height: 240px;
  border-radius: 50%;
  background: rgba(255,255,255,0.1);
}
.promo-banner__tag {
  display: inline-block;
  background: rgba(255,255,255,0.2);
  padding: 4px 14px;
  border-radius: var(--radius-full);
  font-size: 13px;
  font-weight: 600;
  margin-bottom: 12px;
}
.promo-banner__title { font-size: 32px; font-weight: 800; margin-bottom: 8px; }
.promo-banner__text { font-size: 15px; opacity: 0.85; margin-bottom: 24px; }
.promo-banner .btn-primary { background: white; color: var(--primary); }
.promo-banner .btn-primary:hover { background: var(--bg-light); }
.promo-banner__img { font-size: 80px; position: relative; z-index: 1; }

.section-footer { margin-top: 40px; text-align: center; }

@media (max-width: 1024px) {
  .categories-grid { grid-template-columns: repeat(3, 1fr); }
}
@media (max-width: 768px) {
  .hero__slider { aspect-ratio: 16/7; }
  .slide__title { font-size: 22px; }
  .slide__content { padding: 0 30px; }
  .categories-grid { grid-template-columns: repeat(3, 1fr); gap: 10px; }
  .promo-banner { padding: 32px 24px; }
  .promo-banner__title { font-size: 22px; }
  .promo-banner__img { font-size: 50px; }
}
@media (max-width: 480px) {
  .categories-grid { grid-template-columns: repeat(2, 1fr); }
}
</style>
