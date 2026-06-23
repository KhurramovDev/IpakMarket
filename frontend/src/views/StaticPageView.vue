<template>
  <div class="static-page-view">
    <div class="container" v-if="loading">
      <div class="loading-center">
        <div class="spinner"></div>
      </div>
    </div>

    <div class="container" v-else-if="!page">
      <div class="empty-state">
        <span class="empty-state-icon">⚠️</span>
        <h3 class="empty-state-title">Sahifa topilmadi</h3>
        <p class="empty-state-text">Siz qidirayotgan sahifa mavjud emas yoki o'chirilgan.</p>
        <RouterLink to="/" class="btn btn-primary">Bosh sahifaga qaytish</RouterLink>
      </div>
    </div>

    <div class="container static-content-card" v-else>
      <h1 class="page-title">{{ page.title }}</h1>
      <div class="content-body" v-html="page.content"></div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, watch } from 'vue'
import { useRoute } from 'vue-router'
import { staticApi } from '@/api'

const route = useRoute()
const page = ref(null)
const loading = ref(true)

async function loadPage() {
  loading.value = true
  try {
    const { data } = await staticApi.getPage(route.params.slug)
    page.value = data
  } catch (err) {
    console.error('Failed to load page content')
    // Fallback static page mocks for offline/empty DB demo
    const mockPages = {
      'biz-haqimizda': { title: 'Biz haqimizda', content: '<p>IpakMarkt internet-do\'koni 2026-yilda asos solingan bo\'lib, sifatli va arzon mahsulotlarni tez va qulay yetkazib berish bilan shug\'ullanadi.</p>' },
      'oferta': { title: 'Ommaviy oferta (Shartnoma)', content: '<p>Ushbu ommaviy oferta shartnomasi do\'kon va xaridor o\'rtasidagi huquqiy munosabatlarni tartibga soladi. Xarid qilish orqali siz ofertaga rozilik bildirasiz.</p>' },
      'yetkazib-berish': { title: 'Yetkazib berish va to\'lov', content: '<p>Toshkent shahri bo\'ylab yetkazib berish 24 soat ichida, viloyatlarga esa 48 soat ichida amalga oshiriladi. To\'lovlarni Click, Payme yoki naqd pulda to\'lashingiz mumkin.</p>' }
    }
    page.value = mockPages[route.params.slug] || null
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  loadPage()
})

watch(() => route.params.slug, () => {
  loadPage()
})
</script>

<style scoped>
.static-page-view {
  padding: 50px 0;
  background: var(--bg-light);
  min-height: 80vh;
}

.static-content-card {
  background: white;
  border-radius: var(--radius-xl);
  padding: 40px;
  border: 1px solid var(--border-light);
  max-width: 800px;
  box-shadow: var(--shadow-sm);
}

.page-title {
  font-size: 28px;
  font-weight: 800;
  color: var(--text-primary);
  margin-bottom: 24px;
}

.content-body {
  font-size: 15px;
  line-height: 1.8;
  color: var(--text-secondary);
}
.content-body :deep(p) {
  margin-bottom: 16px;
}
.content-body :deep(h2), .content-body :deep(h3) {
  color: var(--text-primary);
  margin: 24px 0 12px 0;
  font-weight: 700;
}
</style>
