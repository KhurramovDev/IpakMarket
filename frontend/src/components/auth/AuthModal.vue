<template>
  <Transition name="fade">
    <div class="modal-overlay" @click.self="authStore.closeAuthModal">
      <div class="modal">
        <button class="modal-close" @click="authStore.closeAuthModal">✕</button>
        
        <div class="auth-box">
          <div class="auth-header">
            <img :src="logoImg" class="auth-logo-img" alt="IpakMarkt" />
            <h2>IpakMarket</h2>
            <p>{{ step === 'email' ? 'Tizimga kirish yoki ro\'yxatdan o\'tish' : 'Tasdiqlash kodini kiriting' }}</p>
          </div>

          <form @submit.prevent="handleSubmit" class="auth-form">
            <!-- Step 1: Email Input -->
            <div v-if="step === 'email'" class="form-group">
              <label class="form-label" for="email">Elektron pochta (Email)</label>
              <input
                id="email"
                ref="emailInputRef"
                v-model="email"
                type="email"
                placeholder="example@gmail.com"
                class="form-input"
                required
                :disabled="loading"
              />
              <p class="form-help">Tasdiqlash kodi elektron pochtangizga yuboriladi.</p>
            </div>

            <!-- Step 2: OTP Code Input -->
            <div v-else-if="step === 'otp'" class="form-group">
              <label class="form-label" for="code">Tasdiqlash kodi</label>
              <input
                id="code"
                ref="codeInputRef"
                v-model="code"
                type="text"
                maxlength="6"
                placeholder="000000"
                class="form-input code-input"
                required
                :disabled="loading"
              />
              <div class="otp-actions">
                <span class="otp-timer" v-if="timer > 0">Kodni qayta yuborish: {{ timer }}s</span>
                <button type="button" class="resend-btn" v-else @click="resendCode" :disabled="loading">
                  Kodni qayta yuborish
                </button>
                <button type="button" class="change-email-btn" @click="changeEmail" :disabled="loading">
                  Emailni o'zgartirish
                </button>
              </div>
            </div>

            <button type="submit" class="btn btn-primary btn-block submit-btn" :disabled="loading">
              <span v-if="loading" class="spinner-sm"></span>
              <span v-else>{{ step === 'email' ? 'Kodni olish' : 'Tasdiqlash' }}</span>
            </button>
          </form>
        </div>
      </div>
    </div>
  </Transition>
</template>

<script setup>
import { ref, onMounted, nextTick } from 'vue'
import { useAuthStore } from '@/stores/auth'
import { useToastStore } from '@/stores/toast'
import { useCartStore } from '@/stores/cart'
import logoImg from '@/assets/logo.png'

const authStore = useAuthStore()
const toastStore = useToastStore()
const cartStore = useCartStore()

const step = ref('email') // 'email' or 'otp'
const email = ref('')
const code = ref('')
const loading = ref(false)
const timer = ref(0)
let timerInterval = null

const emailInputRef = ref(null)
const codeInputRef = ref(null)

onMounted(() => {
  focusInput()
})

function focusInput() {
  nextTick(() => {
    if (step.value === 'email' && emailInputRef.value) {
      emailInputRef.value.focus()
    } else if (step.value === 'otp' && codeInputRef.value) {
      codeInputRef.value.focus()
    }
  })
}

function startTimer() {
  timer.value = 60
  clearInterval(timerInterval)
  timerInterval = setInterval(() => {
    if (timer.value > 0) {
      timer.value--
    } else {
      clearInterval(timerInterval)
    }
  }, 1000)
}

async function handleSubmit() {
  if (loading.value) return
  loading.value = true

  try {
    if (step.value === 'email') {
      if (!email.value || !email.value.includes('@')) {
        toastStore.error('Email manzilini to\'g\'ri kiriting')
        loading.value = false
        return
      }
      await authStore.sendOtp(email.value)
      toastStore.success('Tasdiqlash kodi yuborildi. Konsoldan ko\'ring.')
      step.value = 'otp'
      startTimer()
      focusInput()
    } else {
      await authStore.verifyOtp(email.value, code.value)
      toastStore.success('Muvaffaqiyatli kirdingiz!')
      // Merge guest cart on login
      try {
        await cartStore.fetchCart()
      } catch (e) {
        console.error('Cart fetch failed', e)
      }
    }
  } catch (err) {
    const errorMsg = err.response?.data || 'Xatolik yuz berdi'
    toastStore.error(errorMsg)
  } finally {
    loading.value = false
  }
}

async function resendCode() {
  if (loading.value) return
  loading.value = true
  try {
    await authStore.sendOtp(email.value)
    toastStore.success('Tasdiqlash kodi qayta yuborildi')
    startTimer()
    code.value = ''
    focusInput()
  } catch (err) {
    toastStore.error(err.response?.data || 'Xatolik yuz berdi')
  } finally {
    loading.value = false
  }
}

function changeEmail() {
  step.value = 'email'
  code.value = ''
  clearInterval(timerInterval)
  timer.value = 0
  focusInput()
}
</script>

<style scoped>
.modal-overlay {
  position: fixed;
  inset: 0;
  background: rgba(8, 6, 13, 0.4);
  backdrop-filter: blur(8px);
  z-index: 1000;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 20px;
}

.modal {
  background: rgba(255, 255, 255, 0.95);
  border-radius: var(--radius-xl);
  padding: 40px;
  width: 100%;
  max-width: 440px;
  position: relative;
  box-shadow: 0 20px 40px rgba(0,0,0,0.1);
  border: 1px solid rgba(255,255,255,0.6);
}

.modal-close {
  position: absolute;
  top: 20px;
  right: 20px;
  width: 32px;
  height: 32px;
  border-radius: 50%;
  background: var(--bg-gray);
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 14px;
  color: var(--text-secondary);
  transition: var(--transition);
}
.modal-close:hover {
  background: var(--border);
  color: var(--text-primary);
}

.auth-header {
  text-align: center;
  margin-bottom: 30px;
}
.auth-logo-img {
  height: 52px;
  width: auto;
  object-fit: contain;
  display: block;
  margin: 0 auto 12px;
}
.auth-header h2 {
  font-size: 24px;
  font-weight: 800;
  color: var(--text-primary);
  margin-bottom: 8px;
}
.auth-header p {
  color: var(--text-secondary);
  font-size: 14px;
}

.auth-form {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.phone-input-wrap {
  display: flex;
  align-items: center;
  border: 1.5px solid var(--border);
  border-radius: var(--radius-md);
  background: white;
  transition: var(--transition);
}
.phone-input-wrap:focus-within {
  border-color: var(--primary);
  box-shadow: 0 0 0 3px rgba(255, 107, 0, 0.1);
}

.phone-prefix {
  padding-left: 16px;
  font-size: 15px;
  font-weight: 600;
  color: var(--text-primary);
  user-select: none;
}

.phone-input {
  border: none !important;
  box-shadow: none !important;
  padding-left: 8px !important;
}

.form-help {
  font-size: 12px;
  color: var(--text-light);
  margin-top: 4px;
}

.code-input {
  text-align: center;
  font-size: 22px;
  font-weight: 700;
  letter-spacing: 4px;
  padding: 12px;
}

.otp-actions {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-top: 8px;
  font-size: 13px;
}
.otp-timer {
  color: var(--text-secondary);
}
.resend-btn {
  color: var(--primary);
  font-weight: 600;
}
.resend-btn:hover {
  text-decoration: underline;
}
.change-email-btn {
  color: var(--text-secondary);
}
.change-email-btn:hover {
  color: var(--text-primary);
}

.submit-btn {
  height: 48px;
}

.spinner-sm {
  width: 20px;
  height: 20px;
  border: 2px solid rgba(255,255,255,0.3);
  border-top-color: white;
  border-radius: 50%;
  animation: spin 0.8s linear infinite;
}

.fade-enter-active, .fade-leave-active {
  transition: opacity 0.3s;
}
.fade-enter-from, .fade-leave-to {
  opacity: 0;
}

@keyframes spin {
  to { transform: rotate(360deg); }
}
</style>
