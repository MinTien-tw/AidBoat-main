<template>
  <div class="dashboard-container">
    <div class="dashboard-header">
      <h1 class="dashboard-title">
        <i class="fas fa-tachometer-alt"></i>
        慈善團體數據統計
      </h1>
      <p class="dashboard-subtitle">系統統計數據</p>
    </div>

    <!-- 載入狀態 -->
    <div v-if="loading" class="loading-container">
      <div class="spinner"></div>
      <p>載入統計數據中...</p>
    </div>

    <!-- 統計卡片區域 -->
    <div v-else class="stats-grid">
      <!-- 需求統計 -->
      <div class="stat-card demands-card">
        <div class="stat-icon">
          <i class="fas fa-clipboard-list"></i>
        </div>
        <div class="stat-content">
          <h3>需求統計</h3>
          <div class="stat-numbers">
            <div class="stat-item">
              <span class="stat-value">{{ stats.demands?.total || 0 }}</span>
              <span class="stat-label">總需求數</span>
            </div>
            <div class="stat-breakdown">
              <div class="breakdown-item">
                <span class="breakdown-value">{{ stats.demands?.active || 0 }}</span>
                <span class="breakdown-label">進行中</span>
              </div>
              <div class="breakdown-item">
                <span class="breakdown-value">{{ stats.demands?.completed || 0 }}</span>
                <span class="breakdown-label">已完成</span>
              </div>
              <div class="breakdown-item">
                <span class="breakdown-value">{{ stats.demands?.recent || 0 }}</span>
                <span class="breakdown-label">近7天</span>
              </div>
            </div>
          </div>
        </div>
      </div>

      <!-- 物資品項統計 -->
      <div class="stat-card items-card">
        <div class="stat-icon">
          <i class="fas fa-box"></i>
        </div>
        <div class="stat-content">
          <h3>物資品項統計</h3>
          <div class="stat-numbers">
            <div class="stat-item">
              <span class="stat-value">{{ stats.items?.total || 0 }}</span>
              <span class="stat-label">總物資數</span>
            </div>
            <div class="stat-breakdown">
              <div class="breakdown-item">
                <span class="breakdown-value">{{ stats.items?.active || 0 }}</span>
                <span class="breakdown-label">活躍物資</span>
              </div>
            </div>
          </div>
        </div>
      </div>

      <!-- 災害統計 -->
      <div class="stat-card disaster-card">
        <div class="stat-icon">
          <i class="fas fa-exclamation-triangle"></i>
        </div>
        <div class="stat-content">
          <h3>災害統計</h3>
          <div class="stat-numbers">
            <div class="stat-item">
              <span class="stat-value">{{ stats.disasters?.total || 0 }}</span>
              <span class="stat-label">總災害數</span>
            </div>
            <div class="stat-breakdown">
              <div class="breakdown-item">
                <span class="breakdown-value">{{ stats.disasters?.recent || 0 }}</span>
                <span class="breakdown-label">近30天</span>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { getBasicStats } from '@/services/stats-api'

const loading = ref(true)
const stats = ref({})

// 取得統計數據
const fetchStats = async () => {
  try {
    loading.value = true
    stats.value = await getBasicStats()
  } catch (error) {
    console.error('取得統計數據失敗:', error)
    // 設定預設值
    stats.value = {
      demands: { total: 0, active: 0, completed: 0, recent: 0 },
      items: { total: 0, active: 0 },
      disasters: { total: 0, recent: 0 }
    }
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  // 檢查登入狀態
  const token = localStorage.getItem('jwt_token')
  const role = localStorage.getItem('user_role')
  
  if (!token || !role) {
    console.error('登入資訊不完整，重定向到登入頁面')
    return
  }
  
  // 載入統計數據
  fetchStats()
})
</script>

<style scoped>
.dashboard-container {
  padding: 2rem;
  background-color: #f8f9fa;
  min-height: 100vh;
}

.dashboard-header {
  margin-bottom: 2rem;
  text-align: center;
}

.dashboard-title {
  font-size: 2.5rem;
  color: #2c3e50;
  margin-bottom: 0.5rem;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 1rem;
}

.dashboard-subtitle {
  color: #7f8c8d;
  font-size: 1.1rem;
}

.loading-container {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 4rem;
}

.spinner {
  width: 40px;
  height: 40px;
  border: 4px solid #f3f3f3;
  border-top: 4px solid #3498db;
  border-radius: 50%;
  animation: spin 1s linear infinite;
  margin-bottom: 1rem;
}

@keyframes spin {
  0% { transform: rotate(0deg); }
  100% { transform: rotate(360deg); }
}

.stats-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(300px, 1fr));
  gap: 1.5rem;
  margin-bottom: 2rem;
}

.stat-card {
  background: white;
  border-radius: 12px;
  padding: 1.5rem;
  box-shadow: 0 4px 6px rgba(0, 0, 0, 0.1);
  display: flex;
  align-items: center;
  gap: 1rem;
  transition: transform 0.2s ease, box-shadow 0.2s ease;
}

.stat-card:hover {
  transform: translateY(-2px);
  box-shadow: 0 8px 15px rgba(0, 0, 0, 0.15);
}

.stat-icon {
  width: 60px;
  height: 60px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 1.5rem;
  color: white;
}

.demands-card .stat-icon {
  background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%);
}

.items-card .stat-icon {
  background: linear-gradient(135deg, #a8edea 0%, #fed6e3 100%);
}

.disaster-card .stat-icon {
  background: linear-gradient(135deg, #ff9a9e 0%, #fecfef 100%);
}

.stat-content h3 {
  margin: 0 0 1rem 0;
  color: #2c3e50;
  font-size: 1.2rem;
}

.stat-numbers {
  display: flex;
  flex-direction: column;
  gap: 0.5rem;
}

.stat-item {
  display: flex;
  flex-direction: column;
  align-items: flex-start;
}

.stat-value {
  font-size: 2rem;
  font-weight: bold;
  color: #2c3e50;
  line-height: 1;
}

.stat-label {
  font-size: 0.9rem;
  color: #7f8c8d;
  margin-top: 0.25rem;
}

.stat-breakdown {
  display: flex;
  gap: 1rem;
  margin-top: 0.5rem;
}

.breakdown-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  text-align: center;
}

.breakdown-value {
  font-size: 1.2rem;
  font-weight: bold;
  color: #3498db;
}

.breakdown-label {
  font-size: 0.8rem;
  color: #7f8c8d;
}

.welcome-message {
  max-width: 800px;
  margin: 0 auto;
}

.alert {
  padding: 1.5rem;
  border-radius: 12px;
  border: none;
  box-shadow: 0 4px 6px rgba(0, 0, 0, 0.1);
}

.alert-info {
  background-color: #d1ecf1;
  color: #0c5460;
  border-left: 4px solid #17a2b8;
}

.alert-heading {
  color: #0c5460;
  margin-bottom: 1rem;
  display: flex;
  align-items: center;
  gap: 0.5rem;
}

.alert p {
  margin-bottom: 1rem;
  font-size: 1.1rem;
}

.alert hr {
  border-color: #bee5eb;
  margin: 1rem 0;
}

.alert .mb-0 {
  margin-bottom: 0;
  display: flex;
  align-items: center;
  gap: 0.5rem;
}

@media (max-width: 768px) {
  .dashboard-container {
    padding: 1rem;
  }
  
  .dashboard-title {
    font-size: 2rem;
    flex-direction: column;
    gap: 0.5rem;
  }
  
  .stats-grid {
    grid-template-columns: 1fr;
  }
  
  .stat-card {
    flex-direction: column;
    text-align: center;
  }
  
  .stat-breakdown {
    justify-content: center;
  }
}
</style>