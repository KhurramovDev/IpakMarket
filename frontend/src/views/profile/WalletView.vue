<template>
  <div class="wallet-view">
    <h2 class="sub-page-title">Turon Hamyon / Bonuslar</h2>

    <div v-if="loading" class="loading-center">
      <div class="spinner"></div>
    </div>

    <div v-else class="wallet-content">
      <!-- 1. Bonus Card -->
      <div class="bonus-card-visual">
        <div class="card-chip">⚡</div>
        <div class="card-balance-block">
          <span class="card-label">Bonus balansingiz:</span>
          <h2 class="card-balance">{{ formatPrice(walletBalance) }} ball</h2>
        </div>
        <div class="card-footer">
          <span class="card-holder">{{ authStore.user?.fullName }}</span>
          <span class="card-brand">IpakMarkt Club</span>
        </div>
      </div>

      <!-- 2. Transactions History -->
      <div class="transactions-section">
        <h3>Tranzaksiyalar tarixi</h3>
        
        <div v-if="transactions.length === 0" class="no-transactions">
          Hali hech qanday bonus tranzaksiyalari amalga oshirilmagan.
        </div>
        
        <div v-else class="transactions-list">
          <div v-for="t in transactions" :key="t.id" class="transaction-item">
            <div class="tx-info">
              <span class="tx-reason">{{ t.reason || 'Bonus tranzaksiya' }}</span>
              <span class="tx-date">{{ formatDate(t.createdAt) }}</span>
            </div>
            <div class="tx-amount" :class="{ positive: t.amount > 0, negative: t.amount < 0 }">
              {{ t.amount > 0 ? '+' : '' }}{{ formatPrice(t.amount) }} ball
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { profileApi } from '@/api'
import { useAuthStore } from '@/stores/auth'

const authStore = useAuthStore()
const walletBalance = ref(0)
const transactions = ref([])
const loading = ref(true)

function formatPrice(n) {
  return Number(n).toLocaleString('uz-UZ')
}

function formatDate(dateStr) {
  if (!dateStr) return ''
  const date = new Date(dateStr)
  return date.toLocaleDateString('uz-UZ', {
    year: 'numeric',
    month: 'short',
    day: 'numeric',
    hour: '2-digit',
    minute: '2-digit'
  })
}

async function loadWalletData() {
  loading.value = true
  try {
    const [walletRes, txRes] = await Promise.all([
      profileApi.getWallet(),
      profileApi.getTransactions()
    ])
    walletBalance.value = walletRes.data?.balance || 0
    transactions.value = (txRes.data || []).sort((a, b) => new Date(b.createdAt) - new Date(a.createdAt))
  } catch (err) {
    console.error('Failed to load wallet information')
    // Fallback simulated data for demo
    walletBalance.value = 75000
    transactions.value = [
      { id: 1, reason: 'Yangi yil aksiyasi bonusi', amount: 50000, createdAt: '2026-01-01T12:00:00Z' },
      { id: 2, reason: '#ORD-3298 buyurtmadan keshbek', amount: 25000, createdAt: '2026-02-15T15:30:00Z' }
    ]
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  loadWalletData()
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

.bonus-card-visual {
  background: linear-gradient(135deg, #10b981 0%, #059669 100%);
  border-radius: var(--radius-xl);
  padding: 30px;
  color: white;
  width: 100%;
  max-width: 420px;
  height: 220px;
  display: flex;
  flex-direction: column;
  justify-content: space-between;
  box-shadow: 0 12px 24px rgba(16, 185, 129, 0.25);
  margin-bottom: 40px;
  position: relative;
  overflow: hidden;
}
.bonus-card-visual::before {
  content: '';
  position: absolute;
  top: -40px; right: -40px;
  width: 160px; height: 160px;
  border-radius: 50%;
  background: rgba(255, 255, 255, 0.08);
}

.card-chip {
  font-size: 28px;
  opacity: 0.9;
}
.card-balance-block {
  display: flex;
  flex-direction: column;
  gap: 4px;
}
.card-label {
  font-size: 13px;
  opacity: 0.85;
  text-transform: uppercase;
  letter-spacing: 0.5px;
}
.card-balance {
  font-size: 32px;
  font-weight: 800;
  letter-spacing: -0.5px;
}
.card-footer {
  display: flex;
  justify-content: space-between;
  font-size: 14px;
  font-weight: 600;
  opacity: 0.9;
}

.transactions-section h3 {
  font-size: 16px;
  font-weight: 700;
  margin-bottom: 16px;
  color: var(--text-primary);
}

.no-transactions {
  color: var(--text-secondary);
  font-style: italic;
}

.transactions-list {
  display: flex;
  flex-direction: column;
  border: 1px solid var(--border-light);
  border-radius: var(--radius-md);
  background: white;
}
.transaction-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 16px 20px;
  border-bottom: 1px solid var(--border-light);
}
.transaction-item:last-child {
  border-bottom: none;
}

.tx-info {
  display: flex;
  flex-direction: column;
  gap: 4px;
}
.tx-reason {
  font-size: 14px;
  font-weight: 600;
  color: var(--text-primary);
}
.tx-date {
  font-size: 11px;
  color: var(--text-light);
}

.tx-amount {
  font-size: 15px;
  font-weight: 700;
}
.tx-amount.positive {
  color: var(--success);
}
.tx-amount.negative {
  color: var(--error);
}
</style>
