<template>
  <div class="favorites-page">
    <div class="container">
      <h1 class="favorites-title">Sevimlilar</h1>

      <div v-if="loading" class="loading-center">
        <div class="spinner"></div>
      </div>

      <!-- Empty state -->
      <div v-else-if="favoriteProducts.length === 0" class="empty-state">
        <span class="empty-state-icon">❤️</span>
        <h3 class="empty-state-title">Sevimlilar ro'yxati bo'sh</h3>
        <p class="empty-state-text">Sizga yoqqan mahsulotlarni keyinroq ko'rish yoki sotib olish uchun ularni sevimlilarga qo'shing.</p>
        <RouterLink to="/catalog" class="btn btn-primary">Xarid qilishni boshlash</RouterLink>
      </div>

      <!-- Products Grid -->
      <div v-else class="products-grid">
        <div v-for="fav in favoriteProducts" :key="fav.id" class="fav-card-wrap">
          <ProductCard :product="fav.product" />
          <button class="remove-fav-btn" @click="removeFavorite(fav.product.id)">
            O'chirish
          </button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { favApi } from '@/api'
import ProductCard from '@/components/product/ProductCard.vue'
import { useToastStore } from '@/stores/toast'
import { useAuthStore } from '@/stores/auth'

const toastStore = useToastStore()
const authStore = useAuthStore()

const favoriteProducts = ref([])
const loading = ref(true)

async function loadFavorites() {
  loading.value = true
  try {
    const { data } = await favApi.getAll()
    favoriteProducts.value = data || []
  } catch (err) {
    console.error('Failed to load favorites')
  } finally {
    loading.value = false
  }
}

async function removeFavorite(productId) {
  try {
    await favApi.remove(productId)
    toastStore.info('Sevimlilardan olib tashlandi')
    await loadFavorites()
  } catch {
    toastStore.error('Xatolik yuz berdi')
  }
}

onMounted(() => {
  if (!authStore.isLoggedIn) {
    toastStore.info('Sevimlilarni ko\'rish uchun avval tizimga kiring')
    authStore.openAuthModal()
    loading.value = false
    return
  }
  loadFavorites()
})
</script>

<style scoped>
.favorites-page {
  padding: 40px 0;
  background: var(--bg-light);
  min-height: 80vh;
}

.favorites-title {
  font-size: 28px;
  font-weight: 800;
  color: var(--text-primary);
  margin-bottom: 30px;
}

.fav-card-wrap {
  display: flex;
  flex-direction: column;
  position: relative;
}

.remove-fav-btn {
  margin-top: 10px;
  background: #fef2f2;
  color: var(--error);
  padding: 8px;
  border-radius: var(--radius-md);
  font-size: 13px;
  font-weight: 600;
  transition: var(--transition);
}
.remove-fav-btn:hover {
  background: var(--error);
  color: white;
}
</style>
