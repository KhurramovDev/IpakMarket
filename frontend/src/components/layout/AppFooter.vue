<template>
  <footer class="footer">
    <div class="container footer__inner">
      <!-- 1-ustun: Brend va aloqa -->
      <div class="footer__col">
        <RouterLink to="/" class="footer__logo">
          <img :src="logoImg" class="footer__logo-img" alt="IpakMarkt" />
        </RouterLink>
        <p class="footer__desc">
          {{ langStore.t('footerDesc') }}
        </p>
        <div class="footer__contacts">
          <a :href="`tel:${phone}`" class="footer__contact-link">📞 {{ formattedPhone }}</a>
          <a :href="`mailto:${email}`" class="footer__contact-link">✉️ {{ email }}</a>
        </div>
        <div class="footer__socials">
          <a :href="telegram" target="_blank" class="social-link" title="Telegram">
            <span>TG</span>
          </a>
          <a :href="instagram" target="_blank" class="social-link" title="Instagram">
            <span>IG</span>
          </a>
          <a :href="youtube" target="_blank" class="social-link" title="YouTube">
            <span>YT</span>
          </a>
        </div>
      </div>

      <!-- 2-ustun: Xaridorlarga -->
      <div class="footer__col">
        <h3>{{ langStore.t('buyers') }}</h3>
        <ul class="footer__links">
          <li><RouterLink to="/page/buyurtma-qilish">{{ langStore.t('howToOrder') }}</RouterLink></li>
          <li><RouterLink to="/page/yetkazib-berish">{{ langStore.t('deliveryAndPayment') }}</RouterLink></li>
          <li><RouterLink to="/page/qaytarish">{{ langStore.t('returns') }}</RouterLink></li>
        </ul>
      </div>

      <!-- 3-ustun: Kompaniya -->
      <div class="footer__col">
        <h3>{{ langStore.t('company') }}</h3>
        <ul class="footer__links">
          <li><RouterLink to="/page/biz-haqimizda">{{ langStore.t('aboutUs') }}</RouterLink></li>
          <li><RouterLink to="/page/ish-orinlari">{{ langStore.t('jobs') }}</RouterLink></li>
          <li><RouterLink to="/page/hamkorlik">{{ langStore.t('partnership') }}</RouterLink></li>
          <li><RouterLink to="/page/oferta">{{ langStore.t('oferta') }}</RouterLink></li>
        </ul>
      </div>

      <!-- 4-ustun: Ilovalar va To'lov -->
      <div class="footer__col">
        <h3>{{ langStore.t('appsAndPayments') }}</h3>
        <div class="footer__apps">
          <a href="#" class="app-badge" title="App Store">🍏 App Store</a>
          <a href="#" class="app-badge" title="Google Play">🤖 Google Play</a>
        </div>
        <div class="footer__payments">
          <span class="payment-icon" title="Visa">💳 Visa</span>
          <span class="payment-icon" title="MasterCard">💳 MC</span>
          <span class="payment-icon" title="Click">🔵 Click</span>
          <span class="payment-icon" title="Payme">🟢 Payme</span>
        </div>
      </div>
    </div>

    <!-- Copyright bar -->
    <div class="footer__bottom">
      <div class="container footer__bottom-inner">
        <p>© 2026 Ipakmarkt.uz. {{ langStore.t('rightsReserved') }}</p>
        <button class="admin-footer-link" @click="adminStore.openAdminModal()">{{ langStore.t('admin') }}</button>
      </div>
    </div>
  </footer>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue'
import { staticApi } from '@/api'
import { useAdminStore } from '@/stores/admin'
import { useLanguageStore } from '@/stores/language'
import logoImg from '@/assets/logo.png'

const adminStore = useAdminStore()
const langStore = useLanguageStore()

const phone = ref('+998 98 007 67 07')
const email = ref('info@ipakmarkt.uz')
const telegram = ref('https://t.me/ipakmarkt')
const instagram = ref('https://instagram.com/ipakmarkt')
const youtube = ref('https://youtube.com/ipakmarkt')

const formattedPhone = computed(() => {
  return phone.value
})

onMounted(async () => {
  try {
    const { data } = await staticApi.getFooter()
    if (data && Array.isArray(data)) {
      data.forEach(item => {
        if (item.key === 'contact_phone') phone.value = item.value
        if (item.key === 'contact_email') email.value = item.value
        if (item.key === 'social_telegram') telegram.value = item.value
        if (item.key === 'social_instagram') instagram.value = item.value
        if (item.key === 'social_youtube') youtube.value = item.value
      })
    }
  } catch (e) {
    console.error('Failed to load footer settings, using fallbacks.')
  }
})
</script>

<style scoped>
.footer {
  background: #1a1a2e;
  color: #a0aec0;
  padding: 60px 0 0 0;
  border-top: 1px solid var(--border);
  font-size: 14px;
}

.footer__inner {
  display: grid;
  grid-template-columns: 2fr 1fr 1fr 1.5fr;
  gap: 40px;
  padding-bottom: 40px;
}

.footer__col {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.footer__col h3 {
  color: white;
  font-size: 16px;
  font-weight: 700;
  position: relative;
  padding-bottom: 8px;
}
.footer__col h3::after {
  content: '';
  position: absolute;
  left: 0; bottom: 0;
  width: 30px; height: 2px;
  background: var(--primary);
}

.footer__logo {
  display: flex;
  align-items: center;
  text-decoration: none;
}
.footer__logo-img {
  height: 40px;
  width: auto;
  object-fit: contain;
  filter: brightness(0) invert(1);
}

.footer__desc {
  line-height: 1.6;
}

.footer__contacts {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.footer__contact-link {
  color: white;
  font-weight: 600;
  transition: var(--transition);
}
.footer__contact-link:hover {
  color: var(--primary);
}

.footer__socials {
  display: flex;
  gap: 12px;
}
.social-link {
  width: 36px; height: 36px;
  border-radius: var(--radius-md);
  background: rgba(255,255,255,0.05);
  display: flex; align-items: center; justify-content: center;
  color: white;
  transition: var(--transition);
  font-weight: 700;
  font-size: 12px;
}
.social-link:hover {
  background: var(--primary);
  color: white;
  transform: translateY(-2px);
}

.footer__links {
  list-style: none;
  display: flex;
  flex-direction: column;
  gap: 12px;
}
.footer__links a {
  transition: var(--transition);
}
.footer__links a:hover {
  color: var(--primary);
  padding-left: 4px;
}

.footer__apps {
  display: flex;
  flex-direction: column;
  gap: 10px;
}
.app-badge {
  display: inline-flex;
  align-items: center;
  gap: 8px;
  padding: 8px 16px;
  border-radius: var(--radius-md);
  background: rgba(255,255,255,0.05);
  color: white;
  font-weight: 600;
  transition: var(--transition);
}
.app-badge:hover {
  background: var(--primary);
  transform: translateY(-2px);
}

.footer__payments {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
  margin-top: 10px;
}
.payment-icon {
  padding: 4px 8px;
  border-radius: var(--radius-sm);
  background: rgba(255,255,255,0.08);
  color: white;
  font-size: 11px;
  font-weight: 600;
}

.footer__bottom {
  border-top: 1px solid rgba(255,255,255,0.05);
  padding: 24px 0;
  background: #111122;
}

.footer__bottom-inner {
  display: flex;
  justify-content: center;
  align-items: center;
  gap: 24px;
  flex-wrap: wrap;
  text-align: center;
}

.admin-footer-link {
  color: rgba(255,255,255,0.2);
  font-size: 11px;
  font-weight: 500;
  transition: color 0.2s;
  cursor: pointer;
  background: none;
  border: none;
  padding: 0;
}
.admin-footer-link:hover {
  color: rgba(255,255,255,0.6);
}

@media (max-width: 768px) {
  .footer__inner {
    grid-template-columns: 1fr;
    gap: 30px;
  }
}
</style>
