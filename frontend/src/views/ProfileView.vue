<template>
  <div class="profile-page">
    <div class="container profile__layout">
      <!-- Sidebar navigation -->
      <aside class="profile__sidebar">
        <div class="user-profile-card">
          <div class="avatar-circle">
            {{ userInitials }}
          </div>
          <div class="user-info">
            <h3 class="user-name">{{ authStore.user?.fullName || 'Foydalanuvchi' }}</h3>
            <span class="user-phone">{{ authStore.user?.phone || '' }}</span>
          </div>
        </div>

        <nav class="profile__nav">
          <RouterLink to="/profile/orders" class="profile__nav-link" active-class="active">
            <span class="nav-icon">📦</span>
            Mening buyurtmalarim
          </RouterLink>
          <RouterLink to="/profile/wallet" class="profile__nav-link" active-class="active">
            <span class="nav-icon">💳</span>
            Hamyon va bonuslar
          </RouterLink>
          <RouterLink to="/profile/settings" class="profile__nav-link" active-class="active">
            <span class="nav-icon">⚙️</span>
            Profil sozlamalari
          </RouterLink>
          <button class="profile__nav-link logout-btn" @click="handleLogout">
            <span class="nav-icon">🚪</span>
            Chiqish
          </button>
        </nav>
      </aside>

      <!-- Sub views -->
      <main class="profile__main">
        <RouterView />
      </main>
    </div>
  </div>
</template>

<script setup>
import { computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useAuthStore } from '@/stores/auth'
import { useToastStore } from '@/stores/toast'

const router = useRouter()
const authStore = useAuthStore()
const toastStore = useToastStore()

const userInitials = computed(() => {
  const name = authStore.user?.fullName || ''
  if (!name) return 'U'
  const parts = name.split(' ')
  if (parts.length >= 2) {
    return (parts[0][0] + parts[1][0]).toUpperCase()
  }
  return name.substring(0, 2).toUpperCase()
})

function handleLogout() {
  authStore.logout()
  toastStore.info('Tizimdan chiqdingiz')
  router.push('/')
}

onMounted(() => {
  if (!authStore.isLoggedIn) {
    toastStore.info('Profilni ko\'rish uchun avval tizimga kiring')
    authStore.openAuthModal()
    router.push('/')
  }
})
</script>

<style scoped>
.profile-page {
  padding: 40px 0;
  background: var(--bg-light);
  min-height: 80vh;
}

.profile__layout {
  display: grid;
  grid-template-columns: 280px 1fr;
  gap: 30px;
  align-items: start;
}

/* Sidebar Navigation */
.profile__sidebar {
  background: white;
  border-radius: var(--radius-xl);
  padding: 24px;
  border: 1px solid var(--border-light);
  display: flex;
  flex-direction: column;
  gap: 24px;
}

.user-profile-card {
  display: flex;
  align-items: center;
  gap: 16px;
  border-bottom: 1px solid var(--border-light);
  padding-bottom: 20px;
}

.avatar-circle {
  width: 54px;
  height: 54px;
  border-radius: 50%;
  background: var(--primary-bg);
  color: var(--primary);
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 18px;
  font-weight: 800;
  border: 2px solid var(--primary-light);
}

.user-info {
  display: flex;
  flex-direction: column;
  gap: 4px;
}
.user-name {
  font-size: 15px;
  font-weight: 700;
  color: var(--text-primary);
}
.user-phone {
  font-size: 12px;
  color: var(--text-secondary);
}

.profile__nav {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.profile__nav-link {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 12px 16px;
  border-radius: var(--radius-md);
  font-size: 14px;
  font-weight: 600;
  color: var(--text-secondary);
  transition: var(--transition);
  text-decoration: none;
  text-align: left;
}
.profile__nav-link:hover, .profile__nav-link.active {
  background: var(--primary-bg);
  color: var(--primary);
}
.logout-btn {
  width: 100%;
}
.logout-btn:hover {
  background: #fef2f2 !important;
  color: var(--error) !important;
}

/* Sub-views content */
.profile__main {
  background: white;
  border-radius: var(--radius-xl);
  padding: 30px;
  border: 1px solid var(--border-light);
  min-height: 500px;
}

@media (max-width: 768px) {
  .profile__layout {
    grid-template-columns: 1fr;
  }
}
</style>
