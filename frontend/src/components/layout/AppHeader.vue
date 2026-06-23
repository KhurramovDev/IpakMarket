<template>
  <!-- Utility Bar -->
  <div class="utility-bar">
    <div class="container utility-bar__inner">
      <span class="utility-bar__city">📍 {{ langStore.t('city') }}</span>
      <div class="utility-bar__right">
        <span
          class="utility-bar__lang"
          :class="{ active: langStore.isUz }"
          @click="langStore.setLanguage('uz')"
        >O'zbekcha</span>
        <span class="utility-bar__sep">|</span>
        <span
          class="utility-bar__lang"
          :class="{ active: langStore.isRu }"
          @click="langStore.setLanguage('ru')"
        >Русский</span>
      </div>
    </div>
  </div>

  <!-- Main Header -->
  <header class="header" :class="{ 'header--scrolled': scrolled }">
    <div class="container header__inner">

      <!-- Logo + Catalog -->
      <div class="header__left">
        <RouterLink to="/" class="logo">
          <img :src="logoImg" class="logo__img" alt="IpakMarkt" />
        </RouterLink>
        <button class="catalog-btn" @click="toggleCatalog">
          <span class="catalog-btn__icon">
            <span></span><span></span><span></span>
          </span>
          {{ langStore.t('catalog') }}
        </button>
      </div>

      <!-- Search -->
      <div class="search-wrap" ref="searchRef">
        <div class="search-bar">
          <input
            v-model="query"
            type="text"
            :placeholder="langStore.t('searchPlaceholder')"
            class="search-bar__input"
            @input="onSearch"
            @focus="searchFocused = true"
            @keyup.enter="goSearch"
          />
          <button class="search-bar__btn" @click="goSearch">
            <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.5">
              <circle cx="11" cy="11" r="8"/><path d="M21 21l-4.35-4.35"/>
            </svg>
          </button>
        </div>
        <!-- Autocomplete -->
        <Transition name="dropdown">
          <div v-if="searchFocused && suggestions.length" class="search-dropdown">
            <div v-for="s in suggestions" :key="s" class="search-dropdown__item"
              @mousedown.prevent="selectSuggestion(s)">
              <svg width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                <circle cx="11" cy="11" r="8"/><path d="M21 21l-4.35-4.35"/>
              </svg>
              {{ s }}
            </div>
          </div>
        </Transition>
      </div>

      <!-- Actions -->
      <div class="header__actions">
        <RouterLink to="/favorites" class="action-btn" :title="langStore.t('favorites')">
          <svg width="22" height="22" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
            <path d="M20.84 4.61a5.5 5.5 0 0 0-7.78 0L12 5.67l-1.06-1.06a5.5 5.5 0 0 0-7.78 7.78l1.06 1.06L12 21.23l7.78-7.78 1.06-1.06a5.5 5.5 0 0 0 0-7.78z"/>
          </svg>
          <span class="action-btn__label">{{ langStore.t('favorites') }}</span>
        </RouterLink>

        <button class="action-btn" :title="langStore.t('compare')">
          <svg width="22" height="22" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
            <line x1="18" y1="20" x2="18" y2="10"/><line x1="12" y1="20" x2="12" y2="4"/>
            <line x1="6" y1="20" x2="6" y2="14"/>
          </svg>
          <span class="action-btn__label">{{ langStore.t('compare') }}</span>
        </button>

        <RouterLink to="/cart" class="action-btn action-btn--cart" :title="langStore.t('cart')">
          <div class="cart-icon-wrap">
            <svg width="22" height="22" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
              <circle cx="9" cy="21" r="1"/><circle cx="20" cy="21" r="1"/>
              <path d="M1 1h4l2.68 13.39a2 2 0 0 0 2 1.61h9.72a2 2 0 0 0 2-1.61L23 6H6"/>
            </svg>
            <span v-if="cartStore.itemCount > 0" class="cart-badge">{{ cartStore.itemCount }}</span>
          </div>
          <span class="action-btn__label">{{ langStore.t('cart') }}</span>
        </RouterLink>

        <button class="action-btn" @click="handleAuth" :title="langStore.t('login')">
          <template v-if="authStore.isLoggedIn">
            <img v-if="authStore.user?.avatar" :src="authStore.user.avatar" class="user-avatar" />
            <svg v-else width="22" height="22" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
              <path d="M20 21v-2a4 4 0 0 0-4-4H8a4 4 0 0 0-4 4v2"/>
              <circle cx="12" cy="7" r="4"/>
            </svg>
            <span class="action-btn__label">{{ langStore.t('profile') }}</span>
          </template>
          <template v-else>
            <svg width="22" height="22" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
              <path d="M20 21v-2a4 4 0 0 0-4-4H8a4 4 0 0 0-4 4v2"/>
              <circle cx="12" cy="7" r="4"/>
            </svg>
            <span class="action-btn__label">{{ langStore.t('login') }}</span>
          </template>
        </button>
      </div>
    </div>
  </header>

  <!-- Catalog Mega Menu -->
  <Transition name="dropdown">
    <div v-if="catalogOpen" class="catalog-menu" @mouseleave="catalogOpen = false">
      <div class="container catalog-menu__inner">
        <div v-if="loading" class="loading-center"><div class="spinner"></div></div>
        <div v-else class="catalog-menu__list">
          <div v-for="cat in categories" :key="cat.id" class="catalog-menu__item"
            @click="goCategory(cat.slug)">
            <span class="catalog-menu__icon">{{ cat.icon3dUrl || '📦' }}</span>
            <span>{{ langStore.isUz ? cat.nameUz : cat.nameRu }}</span>
            <span v-if="cat.children?.length" class="catalog-menu__arrow">›</span>
          </div>
        </div>
      </div>
    </div>
  </Transition>

  <!-- Overlay -->
  <div v-if="catalogOpen" class="overlay" @click="catalogOpen = false"></div>
</template>

<script setup>
import { ref, onMounted, onUnmounted } from 'vue'
import { useRouter } from 'vue-router'
import { useAuthStore } from '@/stores/auth'
import { useCartStore } from '@/stores/cart'
import { useLanguageStore } from '@/stores/language'
import { catalogApi } from '@/api'
import logoImg from '@/assets/logo.png'

const router = useRouter()
const authStore = useAuthStore()
const cartStore = useCartStore()
const langStore = useLanguageStore()

const scrolled = ref(false)
const catalogOpen = ref(false)
const categories = ref([])
const loading = ref(false)

const query = ref('')
const suggestions = ref([])
const searchFocused = ref(false)
let searchTimer = null

const handleScroll = () => { scrolled.value = window.scrollY > 60 }
onMounted(() => window.addEventListener('scroll', handleScroll))
onUnmounted(() => window.removeEventListener('scroll', handleScroll))

async function toggleCatalog() {
  catalogOpen.value = !catalogOpen.value
  if (catalogOpen.value && !categories.value.length) {
    loading.value = true
    try {
      const { data } = await catalogApi.getCategoryTree()
      categories.value = data
    } finally { loading.value = false }
  }
}

function goCategory(slug) {
  catalogOpen.value = false
  router.push(`/catalog/${slug}`)
}

function onSearch() {
  clearTimeout(searchTimer)
  if (query.value.length < 2) { suggestions.value = []; return }
  searchTimer = setTimeout(async () => {
    const { data } = await catalogApi.search(query.value)
    suggestions.value = Array.isArray(data) ? data.slice(0, 8) : []
  }, 300)
}

function goSearch() {
  searchFocused.value = false
  suggestions.value = []
  router.push({ path: '/catalog', query: { q: query.value } })
}

function selectSuggestion(s) {
  query.value = s
  goSearch()
}

function handleAuth() {
  if (authStore.isLoggedIn) router.push('/profile')
  else authStore.openAuthModal()
}

document.addEventListener('click', (e) => {
  if (!e.target.closest('.search-wrap')) searchFocused.value = false
})
</script>

<style scoped>
/* Utility Bar */
.utility-bar {
  background: #f8f9fa;
  border-bottom: 1px solid var(--border);
  padding: 6px 0;
}
.utility-bar__inner {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
.utility-bar__city { font-size: 12px; color: var(--text-secondary); }
.utility-bar__right { display: flex; align-items: center; gap: 8px; }
.utility-bar__lang {
  font-size: 12px;
  color: var(--text-secondary);
  cursor: pointer;
  transition: var(--transition);
}
.utility-bar__lang.active { color: var(--primary); font-weight: 600; }
.utility-bar__sep { color: var(--border); font-size: 12px; }

/* Header */
.header {
  position: sticky;
  top: 0;
  z-index: 100;
  background: white;
  border-bottom: 1px solid var(--border);
  transition: var(--transition);
}
.header--scrolled { box-shadow: 0 2px 20px rgba(0,0,0,0.08); }
.header__inner {
  display: flex;
  align-items: center;
  gap: 20px;
  padding: 14px 24px;
}
.header__left { display: flex; align-items: center; gap: 12px; flex-shrink: 0; }

/* Logo */
.logo {
  display: flex;
  align-items: center;
  text-decoration: none;
}
.logo__img {
  height: 44px;
  width: auto;
  object-fit: contain;
  display: block;
}

/* Catalog Button */
.catalog-btn {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 10px 18px;
  background: var(--primary);
  color: white;
  border-radius: var(--radius-md);
  font-size: 14px;
  font-weight: 600;
  cursor: pointer;
  transition: var(--transition);
  white-space: nowrap;
}
.catalog-btn:hover { background: var(--primary-dark); }
.catalog-btn__icon { display: flex; flex-direction: column; gap: 4px; }
.catalog-btn__icon span {
  display: block; width: 18px; height: 2px;
  background: white; border-radius: 2px;
}

/* Search */
.search-wrap { flex: 1; position: relative; max-width: 600px; }
.search-bar {
  display: flex;
  border: 2px solid var(--border);
  border-radius: var(--radius-md);
  overflow: hidden;
  transition: var(--transition);
}
.search-wrap:focus-within .search-bar { border-color: var(--primary); }
.search-bar__input {
  flex: 1;
  padding: 11px 16px;
  border: none;
  outline: none;
  font-size: 14px;
  color: var(--text-primary);
  background: transparent;
}
.search-bar__btn {
  padding: 0 18px;
  background: var(--primary);
  color: white;
  display: flex; align-items: center;
  transition: var(--transition);
}
.search-bar__btn:hover { background: var(--primary-dark); }

/* Dropdown */
.search-dropdown {
  position: absolute;
  top: calc(100% + 6px);
  left: 0; right: 0;
  background: white;
  border-radius: var(--radius-md);
  border: 1px solid var(--border);
  box-shadow: var(--shadow-lg);
  overflow: hidden;
  z-index: 200;
}
.search-dropdown__item {
  display: flex; align-items: center; gap: 10px;
  padding: 12px 16px;
  font-size: 14px;
  color: var(--text-secondary);
  cursor: pointer;
  transition: var(--transition);
}
.search-dropdown__item:hover { background: var(--bg-light); color: var(--primary); }

/* Actions */
.header__actions { display: flex; align-items: center; gap: 4px; flex-shrink: 0; }
.action-btn {
  display: flex; flex-direction: column; align-items: center; gap: 3px;
  padding: 8px 12px;
  border-radius: var(--radius-md);
  color: var(--text-secondary);
  transition: var(--transition);
  cursor: pointer;
  text-decoration: none;
  position: relative;
}
.action-btn:hover { color: var(--primary); background: var(--primary-bg); }
.action-btn__label { font-size: 11px; font-weight: 500; }
.cart-icon-wrap { position: relative; }
.cart-badge {
  position: absolute;
  top: -8px; right: -8px;
  background: var(--error);
  color: white;
  width: 18px; height: 18px;
  border-radius: 50%;
  font-size: 10px;
  font-weight: 700;
  display: flex; align-items: center; justify-content: center;
  border: 2px solid white;
}
.user-avatar { width: 24px; height: 24px; border-radius: 50%; object-fit: cover; }

/* Catalog mega menu */
.catalog-menu {
  position: fixed;
  top: 120px; left: 0; right: 0;
  background: white;
  border-bottom: 1px solid var(--border);
  box-shadow: var(--shadow-lg);
  z-index: 90;
  padding: 20px 0;
  max-height: 420px;
  overflow-y: auto;
}
.catalog-menu__inner { }
.catalog-menu__list {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(200px, 1fr));
  gap: 4px;
}
.catalog-menu__item {
  display: flex; align-items: center; gap: 10px;
  padding: 12px 16px;
  border-radius: var(--radius-md);
  cursor: pointer;
  transition: var(--transition);
  font-size: 14px;
}
.catalog-menu__item:hover { background: var(--primary-bg); color: var(--primary); }
.catalog-menu__icon { font-size: 20px; }
.catalog-menu__arrow { margin-left: auto; color: var(--text-light); }

/* Overlay */
.overlay {
  position: fixed; inset: 0;
  background: rgba(0,0,0,0.3);
  z-index: 80;
}

/* Transitions */
.dropdown-enter-active, .dropdown-leave-active { transition: all 0.2s ease; }
.dropdown-enter-from, .dropdown-leave-to { opacity: 0; transform: translateY(-8px); }

@media (max-width: 768px) {
  .header__inner { gap: 10px; padding: 10px 16px; }
  .logo__img { height: 34px; }
  .catalog-btn span:last-child { display: none; }
  .catalog-btn { padding: 10px 12px; }
  .action-btn__label { display: none; }
  .search-wrap { max-width: none; }
}
</style>
