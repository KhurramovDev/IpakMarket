<template>
  <Transition name="fade">
    <div class="modal-overlay" @click.self="adminStore.closeAdminModal">
      <div class="modal">
        <button class="modal-close" @click="adminStore.closeAdminModal">✕</button>

        <div class="auth-box">
          <div class="auth-header">
            <div class="admin-icon">🔐</div>
            <h2>Admin Kirish</h2>
            <p>Faqat vakolatli shaxslar uchun</p>
          </div>

          <form @submit.prevent="handleLogin" class="auth-form">
            <div class="form-group">
              <label class="form-label" for="admin-email">Email</label>
              <input
                id="admin-email"
                v-model="email"
                type="email"
                placeholder="admin@ipakmarkt.uz"
                class="form-input"
                required
                :disabled="loading"
                autocomplete="username"
              />
            </div>

            <div class="form-group">
              <label class="form-label" for="admin-password">Parol</label>
              <div class="password-wrap">
                <input
                  id="admin-password"
                  v-model="password"
                  :type="showPassword ? 'text' : 'password'"
                  placeholder="••••••••"
                  class="form-input"
                  required
                  :disabled="loading"
                  autocomplete="current-password"
                />
                <button type="button" class="eye-btn" @click="showPassword = !showPassword">
                  {{ showPassword ? '🙈' : '👁️' }}
                </button>
              </div>
            </div>

            <div v-if="error" class="error-msg">⚠️ {{ error }}</div>

            <button type="submit" class="btn-admin-login" :disabled="loading">
              <span v-if="loading" class="spinner-sm"></span>
              <span v-else>Kirish</span>
            </button>
          </form>
        </div>
      </div>
    </div>
  </Transition>
</template>

<script setup>
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { useAdminStore } from '@/stores/admin'
import { useToastStore } from '@/stores/toast'

const adminStore = useAdminStore()
const toastStore = useToastStore()
const router = useRouter()

const email = ref('')
const password = ref('')
const loading = ref(false)
const error = ref('')
const showPassword = ref(false)

async function handleLogin() {
  if (loading.value) return
  loading.value = true
  error.value = ''

  try {
    await adminStore.adminLogin(email.value, password.value)
    toastStore.success('Admin paneliga xush kelibsiz!')
    router.push('/admin')
  } catch (err) {
    const msg = err.response?.data || err.message || 'Xatolik yuz berdi'
    error.value = typeof msg === 'string' ? msg : 'Login yoki parol noto\'g\'ri'
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.modal-overlay {
  position: fixed;
  inset: 0;
  background: rgba(8, 6, 13, 0.6);
  backdrop-filter: blur(10px);
  z-index: 2000;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 20px;
}

.modal {
  background: #0f0e1a;
  border: 1px solid rgba(255, 255, 255, 0.1);
  border-radius: 20px;
  padding: 40px;
  width: 100%;
  max-width: 420px;
  position: relative;
  box-shadow: 0 30px 60px rgba(0, 0, 0, 0.5);
}

.modal-close {
  position: absolute;
  top: 16px;
  right: 16px;
  width: 32px;
  height: 32px;
  border-radius: 50%;
  background: rgba(255, 255, 255, 0.08);
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 13px;
  color: rgba(255, 255, 255, 0.5);
  transition: all 0.2s;
}
.modal-close:hover {
  background: rgba(255, 255, 255, 0.15);
  color: white;
}

.auth-header {
  text-align: center;
  margin-bottom: 32px;
}

.admin-icon {
  font-size: 48px;
  margin-bottom: 12px;
  filter: drop-shadow(0 0 16px rgba(255, 107, 0, 0.4));
}

.auth-header h2 {
  font-size: 22px;
  font-weight: 800;
  color: white;
  margin-bottom: 6px;
}

.auth-header p {
  color: rgba(255, 255, 255, 0.4);
  font-size: 13px;
}

.auth-form {
  display: flex;
  flex-direction: column;
  gap: 18px;
}

.form-group {
  display: flex;
  flex-direction: column;
  gap: 6px;
}

.form-label {
  font-size: 13px;
  color: rgba(255, 255, 255, 0.6);
  font-weight: 500;
}

.form-input {
  padding: 12px 16px;
  border: 1.5px solid rgba(255, 255, 255, 0.12);
  border-radius: 10px;
  background: rgba(255, 255, 255, 0.05);
  color: white;
  font-size: 14px;
  outline: none;
  transition: all 0.2s;
  width: 100%;
  box-sizing: border-box;
}
.form-input:focus {
  border-color: var(--primary);
  box-shadow: 0 0 0 3px rgba(255, 107, 0, 0.15);
}
.form-input::placeholder {
  color: rgba(255, 255, 255, 0.2);
}

.password-wrap {
  position: relative;
}
.password-wrap .form-input {
  padding-right: 44px;
}
.eye-btn {
  position: absolute;
  right: 12px;
  top: 50%;
  transform: translateY(-50%);
  font-size: 16px;
  background: none;
  border: none;
  cursor: pointer;
  opacity: 0.6;
  transition: opacity 0.2s;
}
.eye-btn:hover { opacity: 1; }

.error-msg {
  background: rgba(239, 68, 68, 0.12);
  border: 1px solid rgba(239, 68, 68, 0.3);
  border-radius: 8px;
  padding: 10px 14px;
  font-size: 13px;
  color: #f87171;
}

.btn-admin-login {
  height: 48px;
  background: linear-gradient(135deg, var(--primary), #ff8c42);
  color: white;
  border-radius: 10px;
  font-size: 15px;
  font-weight: 700;
  cursor: pointer;
  transition: all 0.2s;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
  border: none;
  outline: none;
}
.btn-admin-login:hover:not(:disabled) {
  transform: translateY(-1px);
  box-shadow: 0 8px 20px rgba(255, 107, 0, 0.35);
}
.btn-admin-login:disabled {
  opacity: 0.6;
  cursor: not-allowed;
}

.spinner-sm {
  width: 20px;
  height: 20px;
  border: 2px solid rgba(255, 255, 255, 0.3);
  border-top-color: white;
  border-radius: 50%;
  animation: spin 0.8s linear infinite;
}

.fade-enter-active, .fade-leave-active { transition: opacity 0.25s; }
.fade-enter-from, .fade-leave-to { opacity: 0; }

@keyframes spin { to { transform: rotate(360deg); } }
</style>
