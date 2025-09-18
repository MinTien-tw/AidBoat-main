<template>
  <div class="demand-page">
    <!-- 頁面標題 -->
    <div class="page-header">
      <div class="container">
        <h1 class="page-title">
          <span class="heart-icon">💝</span>
          愛心募資需求
        </h1>
        <p class="page-subtitle">讓我們一起幫助需要幫助的人</p>
      </div>
    </div>

    <!-- 搜尋和篩選區域 -->
    <div v-if="!isEmbedded" class="search-filter-section">
      <div class="container">
        <div class="search-box">
          <div class="search-input-wrapper">
            <i class="search-icon">🔍</i>
            <input v-model="searchQuery" type="text" placeholder="搜尋需求標題、描述或地點..." class="search-input"
              @keyup.enter="searchQuery = searchQuery">
          </div>
          <button class="search-btn" @click="searchQuery = searchQuery">搜尋</button>
        </div>

        <!-- 分類篩選 -->
        <div class="category-filters">
          <button v-for="category in categories" :key="category.id"
            :class="['category-btn', { active: selectedCategory === category.id }]"
            @click="selectedCategory = category.id">
            {{ category.icon }} {{ category.name }}
          </button>
          <button v-if="selectedCategory || selectedRegion || selectedTime || searchQuery"
            class="category-btn clear-filters" @click="clearAllFilters">
            🗑️ 清除篩選
          </button>
        </div>

        <!-- 其他篩選 -->
        <div class="other-filters">
          <div class="filter-group">
            <label class="filter-label">📍 地區：</label>
            <select v-model="selectedRegion" class="filter-select">
              <option value="">全部地區</option>
              <option value="north">北部</option>
              <option value="central">中部</option>
              <option value="south">南部</option>
              <option value="east">東部</option>
            </select>
          </div>

          <div class="filter-group">
            <label class="filter-label">⏰ 時間：</label>
            <select v-model="selectedTime" class="filter-select">
              <option value="">全部時間</option>
              <option value="urgent">緊急 (3天內)</option>
              <option value="soon">即將截止 (7天內)</option>
              <option value="normal">一般 (7天以上)</option>
            </select>
          </div>
        </div>
      </div>
    </div>

    <!-- 需求清單 -->
    <div class="demands-section">
      <div class="container">
        <!-- 載入中 -->
        <div v-if="loading" class="loading-container">
          <div class="loading-spinner"></div>
          <p>載入中...</p>
        </div>

        <!-- 無資料 -->
        <div v-else-if="filteredDemands.length === 0" class="no-data">
          <div class="no-data-icon">😔</div>
          <h3 v-if="demands.length === 0">目前沒有需求資料</h3>
          <h3 v-else>目前沒有符合條件的需求</h3>
          <p v-if="demands.length === 0">請稍後再來查看</p>
          <p v-else>請嘗試調整搜尋條件或稍後再來查看</p>
        </div>

        <!-- 需求卡片 -->
        <div v-else class="demands-grid">
          <div v-for="demand in filteredDemands.slice((currentPage - 1) * 3, currentPage * 3)" :key="demand.id"
            class="demand-card">
            <!-- 緊急標籤 -->
            <div v-if="isUrgent(demand)" class="urgent-badge">
              🚨 緊急需求
            </div>

            <!-- 需求圖片 -->
            <div class="demand-image">
              <img v-if="demand.image && demand.image.length > 0" :src="`data:image/jpeg;base64,${demand.image}`"
                :alt="demand.title || '需求圖片'" @error="handleImageError">
              <div v-else class="no-image">
                <span class="no-image-icon">📷</span>
                <span>無圖片</span>
              </div>
            </div>

            <!-- 需求內容 -->
            <div class="demand-content">
              <h3 class="demand-title">{{ demand.title || '未命名需求' }}</h3>

              <div class="demand-location">
                <span class="location-icon">📍</span>
                {{ demand.address || '未指定地點' }}
              </div>

              <div class="demand-organization">
                <span class="organization-icon">🏢</span>
                {{ demand.fullName || '未知組織' }}
              </div>

              <div class="demand-time">
                <span class="time-icon">⏰</span>
                <span v-if="getRemainingDays(demand) > 0">
                  剩餘 {{ getRemainingDays(demand) }} 天
                </span>
                <span v-else class="expired">
                  已截止
                </span>
              </div>

              <!-- 物資需求 -->
              <div class="demand-items" v-if="getUniqueDemandItems(demand).length > 0">
                <h4 class="items-title">🎯 需要物資：</h4>
                <div class="items-list">
                  <span v-for="(item, index) in getUniqueDemandItems(demand).slice(0, 2)"
                    :key="`${item.itemId}-${index}`" class="item-tag">
                    {{ item.itemName || '未知物資' }} ({{ item.neededQuantity || 0 }}{{ item.unit || '個' }})
                  </span>
                  <span class="more-items" v-if="getUniqueDemandItems(demand).length > 2">... 更多</span>
                </div>
              </div>
              <div v-else class="demand-items">
                <h4 class="items-title">🎯 需要物資：</h4>
                <div class="no-items">暫無物資需求</div>
              </div>

              <!-- 進度條 -->
              <div class="progress-section" v-if="getTotalNeeded(demand) > 0">
                <div class="progress-header">
                  <span class="progress-label">📊 捐贈進度</span>
                  <span class="progress-percentage">{{ getProgressPercentage(demand) }}%</span>
                </div>
                <div class="progress-bar">
                  <div class="progress-fill" :style="{ width: getProgressPercentage(demand) + '%' }"></div>
                </div>
                <div class="progress-text">
                  已收到 {{ getTotalReceived(demand) }} / {{ getTotalNeeded(demand) }} 項
                </div>
              </div>
              <div v-else class="progress-section">
                <div class="progress-header">
                  <span class="progress-label">📊 捐贈進度</span>
                  <span class="progress-percentage">0%</span>
                </div>
                <div class="progress-bar">
                  <div class="progress-fill" style="width: 0%"></div>
                </div>
                <div class="progress-text">暫無物資需求</div>
              </div>

              <!-- 操作按鈕 -->
              <div class="demand-actions">
                <button class="btn btn-outline" @click="viewDemandDetail(demand)">
                  👁️ 查看詳情
                </button>
                <!-- <button class="btn btn-primary" @click="handleDonate(demand)">
                  💝 立即捐贈
                </button> -->
                <router-link :to="{ name: 'DemandDonationNew', params: { demandId: demand.id } }">
                  <button class="btn btn-primary" @click="handleDonate(demand)">
                    💝 立即捐贈
                  </button>
                </router-link>
              </div>
            </div>
          </div>
        </div>

        <!-- 分頁 -->
        <div v-if="totalPages > 1 && filteredDemands.length > 0" class="pagination">
          <button :disabled="currentPage === 1" @click="currentPage--" class="page-btn">
            ← 上一頁
          </button>

          <span class="page-info">
            第 {{ currentPage }} 頁，共 {{ totalPages }} 頁
          </span>

          <button :disabled="currentPage === totalPages" @click="currentPage++" class="page-btn">
            下一頁 →
          </button>
        </div>
      </div>
    </div>

    <!-- 需求詳情彈窗 -->
    <DemandDetailModal
      :visible="showDetailModal"
      :demand="selectedDemand"
      @close="showDetailModal = false"
    />
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { findAllDemands } from '@/services/demends-api'
import DemandDetailModal from '@/components/demand/DemandDetailModal.vue'

const props = defineProps({
  isEmbedded: {
    type: Boolean,
    default: false
  }
})

const router = useRouter()

// 響應式資料
const demands = ref([])
const loading = ref(false)
const searchQuery = ref('')
const selectedCategory = ref('')
const selectedRegion = ref('')
const selectedTime = ref('')
const currentPage = ref(1)
const totalPages = ref(1)

// 彈窗相關
const showDetailModal = ref(false)
const selectedDemand = ref(null)

// 分類選項
const categories = ref([
  { id: '', name: '全部', icon: '🏠' },
  { id: 'medical', name: '醫療', icon: '🏥' },
  { id: 'education', name: '教育', icon: '📚' },
  { id: 'daily', name: '生活用品', icon: '🛍️' },
  { id: 'food', name: '食物', icon: '🍎' },
  { id: 'clothing', name: '衣物', icon: '👕' }
])

// 計算屬性
const filteredDemands = computed(() => {
  let filtered = demands.value

  // 資料驗證
  if (!Array.isArray(filtered)) return []

  // 搜尋篩選
  if (searchQuery.value) {
    const query = searchQuery.value.toLowerCase()
    filtered = filtered.filter(demand => {
      if (!demand || typeof demand !== 'object') return false

      const title = (demand.title || '').toLowerCase()
      const description = (demand.description || '').toLowerCase()
      const address = (demand.address || '').toLowerCase()

      return title.includes(query) || description.includes(query) || address.includes(query)
    })
  }

  // 分類篩選
  if (selectedCategory.value) {
    filtered = filtered.filter(demand => {
      if (!demand || typeof demand !== 'object') return false

      const title = (demand.title || '').toLowerCase()
      const description = (demand.description || '').toLowerCase()
      const content = title + ' ' + description

      switch (selectedCategory.value) {
        case 'medical':
          return content.includes('醫療') || content.includes('藥') || content.includes('急救') ||
            content.includes('衛生') || content.includes('保健')
        case 'education':
          return content.includes('教育') || content.includes('學校') || content.includes('文具') ||
            content.includes('書籍') || content.includes('繪本') || content.includes('學習') ||
            content.includes('筆電') || content.includes('平板') || content.includes('電腦')
        case 'daily':
          return content.includes('生活') || content.includes('用品') || content.includes('牙刷') ||
            content.includes('毛巾') || content.includes('肥皂') || content.includes('衛生紙')
        case 'food':
          return content.includes('食物') || content.includes('糧食') || content.includes('營養') ||
            content.includes('罐頭') || content.includes('乾糧') || content.includes('食品')
        case 'clothing':
          return content.includes('衣物') || content.includes('衣服') || content.includes('鞋') ||
            content.includes('外套') || content.includes('t恤') || content.includes('褲子')
        default:
          return true
      }
    })
  }

  // 地區篩選
  if (selectedRegion.value) {
    filtered = filtered.filter(demand => {
      if (!demand || typeof demand !== 'object') return false

      const address = demand.address || ''
      switch (selectedRegion.value) {
        case 'north':
          return address.includes('台北') || address.includes('新北') || address.includes('桃園')
        case 'central':
          return address.includes('台中') || address.includes('彰化') || address.includes('南投')
        case 'south':
          return address.includes('台南') || address.includes('高雄') || address.includes('屏東')
        case 'east':
          return address.includes('花蓮') || address.includes('台東')
        default:
          return true
      }
    })
  }

  // 時間篩選
  if (selectedTime.value) {
    filtered = filtered.filter(demand => {
      if (!demand || typeof demand !== 'object') return false

      try {
        const remainingDays = getRemainingDays(demand)
        switch (selectedTime.value) {
          case 'urgent':
            return remainingDays <= 3
          case 'soon':
            return remainingDays <= 7 && remainingDays > 3
          case 'normal':
            return remainingDays > 7
          default:
            return true
        }
      } catch (error) {
        console.error('時間篩選錯誤:', error)
        return false
      }
    })
  }

  return filtered
})

// 方法
const loadDemands = async () => {
  try {
    loading.value = true
    const response = await findAllDemands()
    // API 直接回傳陣列，不需要 .data
    demands.value = response || []
    totalPages.value = Math.ceil(demands.value.length / 3) // 每頁12個

    console.log('成功載入需求:', demands.value.length, '個')

    // 驗證資料完整性
    if (demands.value.length > 0) {
      const validDemands = demands.value.filter(demand =>
        demand && typeof demand === 'object' && demand.id && demand.title
      )
      if (validDemands.length !== demands.value.length) {
        console.warn('發現無效的需求資料，已過濾')
        demands.value = validDemands
        totalPages.value = Math.ceil(demands.value.length / 3) // 每頁12個
      }
    }
  } catch (error) {
    console.error('載入需求失敗:', error)
    demands.value = []
    totalPages.value = 1
  } finally {
    loading.value = false
  }
}

const isUrgent = (demand) => {
  try {
    return getRemainingDays(demand) <= 3
  } catch (error) {
    console.error('緊急需求判斷錯誤:', error)
    return false
  }
}

const getRemainingDays = (demand) => {
  if (!demand.end_date) return 0

  try {
    // 處理日期格式，可能包含時間部分
    const endDate = new Date(demand.end_date)

    // 檢查日期是否有效
    if (isNaN(endDate.getTime())) return 0

    const today = new Date()
    const diffTime = endDate - today
    const diffDays = Math.ceil(diffTime / (1000 * 60 * 60 * 24))
    return Math.max(0, diffDays)
  } catch (error) {
    console.error('日期處理錯誤:', error)
    return 0
  }
}

const getProgressPercentage = (demand) => {
  if (!demand.demandItems || demand.demandItems.length === 0) return 0

  try {
    const totalNeeded = getTotalNeeded(demand)
    const totalReceived = getTotalReceived(demand)

    if (totalNeeded === 0) return 0
    return Math.round((totalReceived / totalNeeded) * 100)
  } catch (error) {
    console.error('進度計算錯誤:', error)
    return 0
  }
}

const getTotalNeeded = (demand) => {
  if (!demand.demandItems) return 0
  // 使用合併後的物資項目計算總需求數量
  const uniqueItems = getUniqueDemandItems(demand)
  return uniqueItems.reduce((sum, item) => sum + (parseInt(item.neededQuantity) || 0), 0)
}

const getTotalReceived = (demand) => {
  if (!demand.demandItems) return 0
  // 使用合併後的物資項目計算總接收數量
  const uniqueItems = getUniqueDemandItems(demand)
  return uniqueItems.reduce((sum, item) => sum + (parseInt(item.receivedQuantity) || 0), 0)
}

// 新增：處理重複物資項目，合併相同物資的數量
const getUniqueDemandItems = (demand) => {
  if (!demand.demandItems || !Array.isArray(demand.demandItems)) return []

  const itemMap = new Map()

  demand.demandItems.forEach(item => {
    // 驗證物資項目資料
    if (!item || !item.itemId || !item.itemName) return

    const key = `${item.itemId}-${item.itemName}-${item.unit || '個'}`
    if (itemMap.has(key)) {
      // 合併相同物資的數量
      const existing = itemMap.get(key)
      existing.neededQuantity += parseInt(item.neededQuantity) || 0
      existing.receivedQuantity += parseInt(item.receivedQuantity) || 0
    } else {
      // 新增物資項目
      itemMap.set(key, {
        itemId: item.itemId,
        itemName: item.itemName,
        neededQuantity: parseInt(item.neededQuantity) || 0,
        receivedQuantity: parseInt(item.receivedQuantity) || 0,
        unit: item.unit || '個'
      })
    }
  })

  return Array.from(itemMap.values())
}

const handleImageError = (event) => {
  try {
    if (event.target && event.target.nextElementSibling) {
      event.target.style.display = 'none'
      event.target.nextElementSibling.style.display = 'flex'
    }
  } catch (error) {
    console.error('圖片錯誤處理失敗:', error)
  }
}

const viewDemandDetail = (demand) => {
  try {
    if (!demand || !demand.id) {
      console.error('需求資料不完整')
      return
    }
    // 開啟詳情彈窗
    selectedDemand.value = demand
    showDetailModal.value = true
  } catch (error) {
    console.error('開啟需求詳情失敗:', error)
  }
}

const handleDonate = (demand) => {
  try {
    if (!demand || !demand.id) {
      console.error('需求資料不完整')
      return
    }

    if (userStore.isLoggedIn) {
      // 已登入，跳轉到捐贈頁面
      router.push(`/donate/${demand.id}`)
    } else {
      // 未登入，跳轉到登入頁面
      router.push('/login?redirect=' + encodeURIComponent(`/donate/${demand.id}`))
    }
  } catch (error) {
    console.error('處理捐贈失敗:', error)
  }
}

const clearAllFilters = () => {
  searchQuery.value = ''
  selectedCategory.value = ''
  selectedRegion.value = ''
  selectedTime.value = ''
}

// 生命週期
onMounted(() => {
  loadDemands()
})
</script>

<style scoped>
.demand-page {
  min-height: 100vh;
  background-image: url('data:image/svg+xml;base64,PHN2ZyB3aWR0aD0iMTIwMCIgaGVpZ2h0PSI4MDAiIHZpZXdCb3g9IjAgMCAxMjAwIDgwMCIgZmlsbD0ibm9uZSIgeG1sbnM9Imh0dHA6Ly93d3cudzMub3JnLzIwMDAvc3ZnIj4KPHJlY3Qgd2lkdGg9IjEyMDAiIGhlaWdodD0iODAwIiBmaWxsPSIjRkZGRkZGIi8+CjxjaXJjbGUgY3g9IjMwMCIgY3k9IjQwMCIgcj0iMjAwIiBmaWxsPSIjRkY5QjlCIiBvcGFjaXR5PSIwLjEiLz4KPGNpcmNsZSBjeD0iOTAwIiBjeT0iMjAwIiByPSIxNTAiIGZpbGw9IiNGRTlDRkYiIG9wYWNpdHk9IjAuMSIvPgo8Y2lyY2xlIGN4PSI0MDAiIGN5PSI2MDAiIHI9IjEwMCIgZmlsbD0iIzc0QjlGRiIgb3BhY2l0eT0iMC4wNSIvPgo8L3N2Zz4K');
  background-size: cover;
  background-position: center;
  background-repeat: no-repeat;
  position: relative;
}

.demand-page::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: linear-gradient(135deg, rgba(255, 154, 158, 0.1) 0%, rgba(254, 207, 239, 0.1) 50%, rgba(116, 185, 255, 0.05) 100%);
  pointer-events: none;
  border-radius: 20px;
}

.container {
  max-width: 1200px;
  margin: 0 auto;
  padding: 0 20px;
  position: relative;
  z-index: 1;
}

/* 頁面標題 */
.page-header {
  padding: 20px 0 10px 0;
  color: white;
}

.page-title {
  font-size: 2.5rem;
  margin-bottom: 10px;
  font-weight: 700;
  color: #2c3e50;
}

.heart-icon {
  margin-right: 15px;
  animation: heartbeat 2s infinite;
}

.page-subtitle {
  font-size: 1.2rem;
  opacity: 0.9;
  color: #2c3e50;
}

@keyframes heartbeat {

  0%,
  100% {
    transform: scale(1);
  }

  50% {
    transform: scale(1.1);
  }
}

/* 搜尋和篩選區域 */
.search-filter-section {
  padding: 15px 0 10px 0;
  backdrop-filter: blur(10px);
}

.search-box {
  display: flex;
  gap: 15px;
  margin-bottom: 15px;
}

.search-input-wrapper {
  position: relative;
  flex: 1;
}

.search-icon {
  position: absolute;
  left: 15px;
  top: 50%;
  transform: translateY(-50%);
  font-size: 1.2rem;
}

.search-input {
  width: 100%;
  padding: 15px 15px 15px 45px;
  border: 2px solid rgba(225, 229, 233, 0.5);
  border-radius: 25px;
  font-size: 1rem;
  transition: all 0.3s ease;
  background: rgba(255, 255, 255, 0.9);
  backdrop-filter: blur(5px);
}

.search-input:focus {
  outline: none;
  border-color: #ff9a9e;
  box-shadow: 0 0 0 3px rgba(255, 154, 158, 0.2);
  background: rgba(255, 255, 255, 1);
}

.search-btn {
  padding: 15px 30px;
  background: linear-gradient(135deg, #ff9a9e 0%, #fecfef 100%);
  color: white;
  border: none;
  border-radius: 25px;
  font-size: 1rem;
  cursor: pointer;
  transition: all 0.3s ease;
}

.search-btn:hover {
  transform: translateY(-2px);
  box-shadow: 0 5px 15px rgba(255, 154, 158, 0.4);
}

/* 分類篩選 */
.category-filters {
  display: flex;
  gap: 10px;
  margin-bottom: 10px;
  flex-wrap: wrap;
}

.category-btn {
  padding: 10px 20px;
  border: 2px solid rgba(225, 229, 233, 0.5);
  background: rgba(255, 255, 255, 0.9);
  border-radius: 20px;
  cursor: pointer;
  transition: all 0.3s ease;
  font-size: 0.9rem;
  backdrop-filter: blur(5px);
}

.category-btn:hover {
  border-color: #ff9a9e;
  transform: translateY(-2px);
}

.category-btn.active {
  background: linear-gradient(135deg, #ff9a9e 0%, #fecfef 100%);
  color: white;
  border-color: #ff9a9e;
}

.category-btn.clear-filters {
  background: linear-gradient(135deg, #e74c3c 0%, #c0392b 100%);
  color: white;
  border-color: #e74c3c;
}

.category-btn.clear-filters:hover {
  background: linear-gradient(135deg, #c0392b 0%, #a93226 100%);
  transform: translateY(-2px);
}

/* 其他篩選 */
.other-filters {
  display: flex;
  gap: 20px;
  flex-wrap: wrap;
}

.filter-group {
  display: flex;
  align-items: center;
  gap: 10px;
}

.filter-label {
  font-weight: 600;
  color: #555;
}

.filter-select {
  padding: 8px 15px;
  border: 2px solid rgba(225, 229, 233, 0.5);
  border-radius: 15px;
  background: rgba(255, 255, 255, 0.9);
  font-size: 0.9rem;
  backdrop-filter: blur(5px);
}

/* 需求清單 */
.demands-section {
  padding: 20px 0 10px 0;
  background: rgba(255, 255, 255, 0.3);
  backdrop-filter: blur(5px);
}

.loading-container {
  text-align: center;
  padding: 60px 0;
  background: rgba(255, 255, 255, 0.3);
  border-radius: 20px;
  backdrop-filter: blur(5px);
}

.loading-spinner {
  width: 50px;
  height: 50px;
  border: 4px solid #f3f3f3;
  border-top: 4px solid #ff9a9e;
  border-radius: 50%;
  animation: spin 1s linear infinite;
  margin: 0 auto 20px;
}

@keyframes spin {
  0% {
    transform: rotate(0deg);
  }

  100% {
    transform: rotate(360deg);
  }
}

.no-data {
  text-align: center;
  padding: 60px 0;
  color: #666;
}

.no-data-icon {
  font-size: 4rem;
  margin-bottom: 20px;
}

/* 需求卡片網格 */
.demands-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(350px, 1fr));
  gap: 25px;
  margin-bottom: 40px;
}

/* 需求卡片 */
.demand-card {
  background: rgba(255, 255, 255, 0.95);
  border-radius: 20px;
  overflow: hidden;
  box-shadow: 0 8px 32px rgba(31, 38, 135, 0.15);
  backdrop-filter: blur(8px);
  border: 1px solid rgba(255, 255, 255, 0.18);
  transition: all 0.3s ease;
  position: relative;
  max-height: 650px;
}

.demand-card:hover {
  transform: translateY(-5px);
  box-shadow: 0 20px 40px rgba(31, 38, 135, 0.25);
  background: rgba(255, 255, 255, 1);
}

.urgent-badge {
  position: absolute;
  top: 15px;
  right: 15px;
  background: linear-gradient(135deg, #ff6b6b 0%, #ee5a24 100%);
  color: white;
  padding: 8px 15px;
  border-radius: 20px;
  font-size: 0.8rem;
  font-weight: 600;
  z-index: 10;
}

.status-badge {
  position: absolute;
  top: 15px;
  left: 15px;
  padding: 8px 15px;
  border-radius: 20px;
  font-size: 0.8rem;
  font-weight: 600;
  z-index: 10;
}

.status-badge.inactive {
  background: linear-gradient(135deg, #95a5a6 0%, #7f8c8d 100%);
  color: white;
}

.demand-image {
  height: 200px;
  overflow: hidden;
  position: relative;
}

.demand-image img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform 0.3s ease;
}

.demand-card:hover .demand-image img {
  transform: scale(1.05);
}

.no-image {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  height: 100%;
  background: linear-gradient(135deg, rgba(248, 249, 250, 0.8) 0%, rgba(233, 236, 239, 0.8) 100%);
  color: #6c757d;
  backdrop-filter: blur(5px);
}

.no-image-icon {
  font-size: 3rem;
  margin-bottom: 10px;
}

.demand-content {
  padding: 25px;
}

.demand-title {
  font-size: 1.3rem;
  font-weight: 700;
  margin-bottom: 15px;
  color: #2c3e50;
  line-height: 1.4;
}

.demand-location,
.demand-organization,
.demand-time {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 12px;
  color: #666;
  font-size: 0.9rem;
}

.expired {
  color: #e74c3c;
  font-weight: 600;
}

/* 物資需求 */
.demand-items {
  margin-bottom: 20px;
}

.items-title {
  font-size: 1rem;
  font-weight: 600;
  margin-bottom: 10px;
  color: #2c3e50;
}

.items-list {
  max-height: 80px;
  overflow-y: auto;
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
  padding-right: 4px;
}

.item-tag {
  background: linear-gradient(135deg, #74b9ff 0%, #0984e3 100%);
  color: white;
  padding: 5px 12px;
  border-radius: 15px;
  font-size: 0.8rem;
  font-weight: 500;
}

.no-items {
  color: #999;
  font-style: italic;
  text-align: center;
  padding: 20px;
  background: rgba(248, 249, 250, 0.8);
  border-radius: 10px;
  border: 2px dashed rgba(222, 226, 230, 0.6);
  backdrop-filter: blur(5px);
}

/* 進度條 */
.progress-section {
  margin-bottom: 25px;
}

.progress-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 10px;
}

.progress-label {
  font-weight: 600;
  color: #2c3e50;
}

.progress-percentage {
  font-weight: 700;
  color: #27ae60;
  font-size: 1.1rem;
}

.progress-bar {
  height: 12px;
  background: #e9ecef;
  border-radius: 6px;
  overflow: hidden;
  margin-bottom: 8px;
}

.progress-fill {
  height: 100%;
  background: linear-gradient(135deg, #27ae60 0%, #2ecc71 100%);
  border-radius: 6px;
  transition: width 0.5s ease;
}

.progress-text {
  text-align: center;
  font-size: 0.9rem;
  color: #666;
}

/* 操作按鈕 */
.demand-actions {
  display: flex;
  gap: 12px;
}

.btn {
  flex: 1;
  padding: 12px 20px;
  border-radius: 15px;
  font-size: 0.9rem;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.3s ease;
  border: none;
}

.btn-outline {
  background: rgba(255, 255, 255, 0.9);
  color: #ff9a9e;
  border: 2px solid #ff9a9e;
  backdrop-filter: blur(5px);
}

.btn-outline:hover {
  background: #ff9a9e;
  color: white;
  transform: translateY(-2px);
}

.btn-primary {
  background: linear-gradient(135deg, #ff9a9e 0%, #fecfef 100%);
  color: white;
}

.btn-primary:hover {
  transform: translateY(-2px);
  box-shadow: 0 5px 15px rgba(255, 154, 158, 0.4);
}

/* 分頁 */
.pagination {
  display: flex;
  justify-content: center;
  align-items: center;
  gap: 20px;
  margin-top: 40px;
}

.page-btn {
  padding: 10px 20px;
  background: rgba(255, 255, 255, 0.9);
  border: 2px solid rgba(225, 229, 233, 0.5);
  border-radius: 15px;
  cursor: pointer;
  transition: all 0.3s ease;
  backdrop-filter: blur(5px);
}

.page-btn:hover:not(:disabled) {
  border-color: #ff9a9e;
  transform: translateY(-2px);
  background: rgba(255, 255, 255, 1);
}

.page-btn:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}

.page-info {
  font-weight: 600;
  color: #666;
}

.more-items {
  color: #0984e3;
  cursor: pointer;
  font-size: 0.9rem;
}

/* 響應式設計 */
@media (max-width: 768px) {
  .container {
    padding: 0 15px;
  }

  .page-title {
    font-size: 2rem;
  }

  .search-box {
    flex-direction: column;
  }

  .demands-grid {
    grid-template-columns: 1fr;
  }

  .demand-card {
    margin: 0 10px;
  }

  .other-filters {
    flex-direction: column;
    gap: 15px;
  }

  .demand-actions {
    flex-direction: column;
  }

  .category-filters {
    justify-content: center;
  }

  .category-btn {
    font-size: 0.8rem;
    padding: 8px 15px;
  }
}

@media (max-width: 480px) {
  .page-header {
    padding: 40px 0;
  }

  .page-title {
    font-size: 1.8rem;
  }

  .demand-content {
    padding: 20px;
  }

  .demand-title {
    font-size: 1.2rem;
  }

  .search-box {
    gap: 10px;
  }

  .search-input {
    padding: 12px 12px 12px 40px;
    font-size: 0.9rem;
  }

  .search-btn {
    padding: 12px 20px;
    font-size: 0.9rem;
  }

  .category-filters {
    gap: 8px;
  }

  .category-btn {
    font-size: 0.75rem;
    padding: 6px 12px;
  }
}
</style>