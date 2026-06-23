import { createRouter, createWebHistory } from 'vue-router'
import { useAuthStore } from '@/stores/auth'

const router = createRouter({
  history: createWebHistory(import.meta.env.BASE_URL),
  scrollBehavior: () => ({ top: 0 }),
  routes: [
    {
      path: '/',
      name: 'home',
      component: () => import('@/views/HomeView.vue')
    },
    {
      path: '/catalog',
      name: 'catalog',
      component: () => import('@/views/CatalogView.vue')
    },
    {
      path: '/catalog/:slug',
      name: 'category',
      component: () => import('@/views/CatalogView.vue')
    },
    {
      path: '/product/:slug',
      name: 'product',
      component: () => import('@/views/ProductView.vue')
    },
    {
      path: '/cart',
      name: 'cart',
      component: () => import('@/views/CartView.vue')
    },
    {
      path: '/checkout',
      name: 'checkout',
      component: () => import('@/views/CheckoutView.vue'),
      meta: { requiresAuth: true }
    },
    {
      path: '/profile',
      name: 'profile',
      component: () => import('@/views/ProfileView.vue'),
      meta: { requiresAuth: true },
      children: [
        { path: '', redirect: { name: 'profile-orders' } },
        { path: 'orders', name: 'profile-orders', component: () => import('@/views/profile/OrdersView.vue') },
        { path: 'orders/:id', name: 'profile-order-detail', component: () => import('@/views/profile/OrderDetailView.vue') },
        { path: 'wallet', name: 'profile-wallet', component: () => import('@/views/profile/WalletView.vue') },
        { path: 'settings', name: 'profile-settings', component: () => import('@/views/profile/SettingsView.vue') }
      ]
    },
    {
      path: '/favorites',
      name: 'favorites',
      component: () => import('@/views/FavoritesView.vue')
    },
    {
      path: '/page/:slug',
      name: 'static-page',
      component: () => import('@/views/StaticPageView.vue')
    },
    {
      path: '/admin',
      name: 'admin',
      component: () => import('@/views/AdminView.vue')
    },
    {
      path: '/:pathMatch(.*)*',
      name: 'not-found',
      component: () => import('@/views/NotFoundView.vue')
    }
  ]
})

router.beforeEach((to) => {
  const auth = useAuthStore()
  if (to.meta.requiresAuth && !auth.isLoggedIn) {
    auth.openAuthModal()
    return false
  }
})

export default router
