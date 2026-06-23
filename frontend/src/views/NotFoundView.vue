<template>
  <div class="not-found-page">
    <div class="container empty-state">
      <span class="empty-state-icon">404</span>
      <h2 class="empty-state-title">Sahifa topilmadi</h2>
      <p class="empty-state-text">Siz izlayotgan sahifa o'chirilgan, nomi o'zgartirilgan yoki vaqtincha mavjud emas.</p>
      <RouterLink to="/" class="btn btn-primary">Bosh sahifaga qaytish</RouterLink>
    </div>
  </div>
</template>

<style scoped>
.not-found-page {
  padding: 80px 0;
  display: flex;
  align-items: center;
  justify-content: center;
  min-height: 70vh;
  background: var(--bg-light);
}
.empty-state-icon {
  font-size: 80px;
  font-weight: 800;
  color: var(--primary);
  opacity: 0.8;
}
</style>
