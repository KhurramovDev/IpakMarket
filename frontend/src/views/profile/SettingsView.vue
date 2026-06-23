<template>
  <div class="settings-view">
    <h2 class="sub-page-title">Profil sozlamalari</h2>

    <div class="settings-layout">
      <!-- 1. Form to update profile info -->
      <section class="settings-section">
        <h3>Shaxsiy ma'lumotlar</h3>
        <form @submit.prevent="updateProfile" class="settings-form">
          <div class="form-grid">
            <div class="form-group">
              <label class="form-label" for="fullname">Ism-familiya</label>
              <input
                type="text"
                id="fullname"
                v-model="fullName"
                class="form-input"
                required
              />
            </div>
            <div class="form-group">
              <label class="form-label" for="phone">Telefon raqam (O'zgartirib bo'lmaydi)</label>
              <input
                type="text"
                id="phone"
                :value="authStore.user?.phone"
                class="form-input"
                disabled
              />
            </div>
          </div>
          <div class="form-grid">
            <div class="form-group">
              <label class="form-label" for="email">E-mail (Ixtiyoriy)</label>
              <input
                type="email"
                id="email"
                v-model="email"
                placeholder="info@example.com"
                class="form-input"
              />
            </div>
            <div class="form-group">
              <label class="form-label" for="password">Yangi parol (Kiritilmasa o'zgarmaydi)</label>
              <input
                type="password"
                id="password"
                v-model="password"
                placeholder="******"
                class="form-input"
              />
            </div>
          </div>
          <button type="submit" class="btn btn-primary" :disabled="profileLoading">
            O'zgarishlarni saqlash
          </button>
        </form>
      </section>

      <div class="divider"></div>

      <!-- 2. Address management -->
      <section class="settings-section">
        <h3>Yetkazib berish manzillari</h3>
        
        <div v-if="addresses.length === 0" class="no-addresses">
          Hali hech qanday manzil qo'shmagansiz.
        </div>

        <div v-else class="addresses-list">
          <div v-for="addr in addresses" :key="addr.id" class="address-item-profile">
            <div class="address-details">
              <strong>{{ addr.region }}</strong>
              <span>{{ addr.city }}, {{ addr.street }}, {{ addr.house }}-uy</span>
            </div>
            <button class="delete-address-btn" @click="deleteAddress(addr.id)">
              O'chirish
            </button>
          </div>
        </div>

        <!-- Add Address Form -->
        <div class="add-address-box">
          <h4>Yangi manzil qo'shish</h4>
          <form @submit.prevent="addAddress" class="add-address-form">
            <div class="form-grid">
              <div class="form-group">
                <label class="form-label" for="new-region">Viloyat</label>
                <input type="text" id="new-region" v-model="newRegion" placeholder="Toshkent shahar" class="form-input" required />
              </div>
              <div class="form-group">
                <label class="form-label" for="new-city">Shahar / Tuman</label>
                <input type="text" id="new-city" v-model="newCity" placeholder="Chilonzor tumani" class="form-input" required />
              </div>
            </div>
            <div class="form-grid">
              <div class="form-group">
                <label class="form-label" for="new-street">Ko'cha / Mahalla</label>
                <input type="text" id="new-street" v-model="newStreet" placeholder="Lutfiy ko'chasi" class="form-input" required />
              </div>
              <div class="form-group">
                <label class="form-label" for="new-house">Uy / Xonadon</label>
                <input type="text" id="new-house" v-model="newHouse" placeholder="45-uy, 12-xonadon" class="form-input" required />
              </div>
            </div>
            <button type="submit" class="btn btn-outline" :disabled="addressLoading">
              Manzilni saqlash
            </button>
          </form>
        </div>
      </section>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { profileApi } from '@/api'
import { useAuthStore } from '@/stores/auth'
import { useToastStore } from '@/stores/toast'

const authStore = useAuthStore()
const toastStore = useToastStore()

// Profile Form
const fullName = ref(authStore.user?.fullName || '')
const email = ref(authStore.user?.email || '')
const password = ref('')
const profileLoading = ref(false)

// Addresses
const addresses = ref([])
const newRegion = ref('')
const newCity = ref('')
const newStreet = ref('')
const newHouse = ref('')
const addressLoading = ref(false)

async function loadAddresses() {
  try {
    const { data } = await profileApi.getAddresses()
    addresses.value = data || []
  } catch (err) {
    console.error('Failed to load addresses')
  }
}

async function updateProfile() {
  profileLoading.value = true
  try {
    const data = {
      fullName: fullName.value,
      email: email.value
    }
    if (password.value) {
      data.password = password.value
    }
    await profileApi.updateSettings(data)
    toastStore.success('Profil sozlamalari yangilandi')
    await authStore.fetchUser()
    password.value = ''
  } catch (err) {
    toastStore.error(err.response?.data || 'Xatolik yuz berdi')
  } finally {
    profileLoading.value = false
  }
}

async function addAddress() {
  addressLoading.value = true
  try {
    const data = {
      region: newRegion.value,
      city: newCity.value,
      street: newStreet.value,
      house: newHouse.value,
      isDefault: addresses.value.length === 0
    }
    await profileApi.addAddress(data)
    toastStore.success('Yangi manzil qo\'shildi')
    await loadAddresses()
    // Reset inputs
    newRegion.value = ''
    newCity.value = ''
    newStreet.value = ''
    newHouse.value = ''
  } catch (err) {
    toastStore.error('Manzilni saqlab bo\'lmadi')
  } finally {
    addressLoading.value = false
  }
}

async function deleteAddress(id) {
  try {
    await profileApi.deleteAddress(id)
    toastStore.info('Manzil o\'chirildi')
    await loadAddresses()
  } catch (err) {
    toastStore.error('Xatolik yuz berdi')
  }
}

onMounted(() => {
  loadAddresses()
})
</script>

<style scoped>
.sub-page-title {
  font-size: 20px;
  font-weight: 800;
  color: var(--text-primary);
  margin-bottom: 24px;
  border-bottom: 1.5px solid var(--border-light);
  padding-bottom: 12px;
}

.settings-section h3 {
  font-size: 16px;
  font-weight: 700;
  margin-bottom: 20px;
}

.settings-form {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.form-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 20px;
}

/* Addresses list */
.addresses-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
  margin-bottom: 30px;
}
.address-item-profile {
  display: flex;
  justify-content: space-between;
  align-items: center;
  border: 1px solid var(--border-light);
  border-radius: var(--radius-md);
  padding: 14px 20px;
  background: var(--bg-light);
}
.address-details {
  display: flex;
  flex-direction: column;
  gap: 4px;
  font-size: 13px;
}
.address-details strong {
  font-size: 14px;
  color: var(--text-primary);
}
.address-details span {
  color: var(--text-secondary);
}

.delete-address-btn {
  color: var(--error);
  font-size: 13px;
  font-weight: 600;
}
.delete-address-btn:hover {
  text-decoration: underline;
}

.no-addresses {
  color: var(--text-secondary);
  font-style: italic;
  margin-bottom: 24px;
}

.add-address-box {
  border: 1.5px dashed var(--border);
  border-radius: var(--radius-lg);
  padding: 24px;
  margin-top: 20px;
}
.add-address-box h4 {
  font-size: 14px;
  font-weight: 700;
  margin-bottom: 16px;
}
.add-address-form {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

@media (max-width: 768px) {
  .form-grid {
    grid-template-columns: 1fr;
    gap: 12px;
  }
}
</style>
