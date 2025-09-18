<template>
  <div class="error-container">
    <div class="error-content">
      <div class="error-icon">
        <i class="fas fa-exclamation-triangle"></i>
      </div>
      <h1 class="error-title">403</h1>
      <h2 class="error-subtitle">權限不足</h2>
      <p class="error-message">
        抱歉，您沒有權限訪問此頁面。<br>
        請確認您已登入並具有適當的權限。
      </p>
      <div class="error-actions">
        <button class="btn btn-primary" @click="goToLogin">
          <i class="fas fa-sign-in-alt"></i>
          前往登入
        </button>
        <button class="btn btn-secondary" @click="goHome">
          <i class="fas fa-home"></i>
          回到首頁
        </button>
      </div>
    </div>
  </div>
</template>

<script setup>
import { useRouter } from 'vue-router'

const router = useRouter()

const goToLogin = () => {
  router.push('/login')
}

const goHome = () => {
  router.push('/')
}
</script>

<style scoped>
.error-container {
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #f5f7fa 0%, #c3cfe2 100%);
  padding: 20px;
}

.error-content {
  text-align: center;
  background: white;
  padding: 60px 40px;
  border-radius: 20px;
  box-shadow: 0 20px 40px rgba(0, 0, 0, 0.1);
  max-width: 500px;
  width: 100%;
}

.error-icon {
  font-size: 4rem;
  color: #ff6b6b;
  margin-bottom: 20px;
  animation: bounce 2s infinite;
}

.error-title {
  font-size: 6rem;
  font-weight: 700;
  color: #ff6b6b;
  margin: 0 0 10px 0;
  line-height: 1;
}

.error-subtitle {
  font-size: 2rem;
  color: #2c3e50;
  margin: 0 0 20px 0;
  font-weight: 600;
}

.error-message {
  font-size: 1.1rem;
  color: #7f8c8d;
  margin: 0 0 40px 0;
  line-height: 1.6;
}

.error-actions {
  display: flex;
  gap: 20px;
  justify-content: center;
  flex-wrap: wrap;
}

.btn {
  padding: 12px 24px;
  border: none;
  border-radius: 8px;
  font-size: 1rem;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.3s ease;
  display: flex;
  align-items: center;
  gap: 8px;
  text-decoration: none;
}

.btn-primary {
  background: #3498db;
  color: white;
}

.btn-primary:hover {
  background: #2980b9;
  transform: translateY(-2px);
}

.btn-secondary {
  background: #95a5a6;
  color: white;
}

.btn-secondary:hover {
  background: #7f8c8d;
  transform: translateY(-2px);
}

@keyframes bounce {
  0%, 20%, 50%, 80%, 100% {
    transform: translateY(0);
  }
  40% {
    transform: translateY(-10px);
  }
  60% {
    transform: translateY(-5px);
  }
}

@media (max-width: 600px) {
  .error-content {
    padding: 40px 20px;
  }
  
  .error-title {
    font-size: 4rem;
  }
  
  .error-subtitle {
    font-size: 1.5rem;
  }
  
  .error-actions {
    flex-direction: column;
    align-items: center;
  }
  
  .btn {
    width: 100%;
    max-width: 200px;
    justify-content: center;
  }
}
</style>
