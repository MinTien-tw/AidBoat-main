<template>
  <div class="disaster-management">
    <!-- 頁面標題 -->
    <div class="page-header">
      <h1 class="page-title">災害管理</h1>
      <div class="header-actions">
        <button class="refresh-btn" @click="refreshDisasters">
          <i class="fas fa-sync-alt"></i> 更新災害資訊
        </button>
      </div>
    </div>

    <!-- 統計資訊 -->
    <div class="stats-section">
      <div class="stat-card">
        <div class="stat-icon">
          <i class="fas fa-exclamation-triangle"></i>
        </div>
        <div class="stat-content">
          <div class="stat-number">{{ disasterStats.total }}</div>
          <div class="stat-label">總災害數</div>
        </div>
      </div>
      
      <div class="stat-card">
        <div class="stat-icon active">
          <i class="fas fa-fire"></i>
        </div>
        <div class="stat-content">
          <div class="stat-number">{{ disasterStats.active }}</div>
          <div class="stat-label">有效災害</div>
        </div>
      </div>
      
      <div class="stat-card">
        <div class="stat-icon urgent">
          <i class="fas fa-exclamation-circle"></i>
        </div>
        <div class="stat-content">
          <div class="stat-number">{{ disasterStats.urgent }}</div>
          <div class="stat-label">很緊急</div>
        </div>
      </div>
      
      <div class="stat-card">
        <div class="stat-icon high-risk">
          <i class="fas fa-radiation"></i>
        </div>
        <div class="stat-content">
          <div class="stat-number">{{ disasterStats.highRisk }}</div>
          <div class="stat-label">高風險</div>
        </div>
      </div>
    </div>

    <!-- 災害列表 -->
    <div class="disaster-list">
      <div class="list-header">
        <h2>災害列表</h2>
        <div class="filters">
          <select v-model="selectedDisasterType" @change="filterDisasters" class="filter-select">
            <option value="">全部類型</option>
            <option value="豪雨">豪雨</option>
            <option value="颱風">颱風</option>
            <option value="寒流">寒流</option>
            <option value="強風雷雨">強風雷雨</option>
            <option value="冰雪">冰雪</option>
            <option value="能見度不良">能見度不良</option>
            <option value="天氣預報">天氣預報</option>
          </select>
        </div>
      </div>

      <!-- 載入中狀態 -->
      <div v-if="loading" class="loading-state">
        <div class="spinner"></div>
        <p>載入中...</p>
      </div>

      <!-- 災害項目 -->
      <div v-else-if="filteredDisasters.length > 0" class="disaster-items">
        <div 
          v-for="disaster in paginatedDisasters" 
          :key="disaster.id" 
          class="disaster-item"
          :class="{ 'expanded': expandedDisasterId === disaster.id }"
        >
          <!-- 災害基本資訊 -->
          <div class="disaster-header" @click="toggleDisaster(disaster.id)">
            <div class="disaster-type-icon">
              <i :class="getDisasterIcon(disaster.disaster_type)"></i>
            </div>
            <div class="disaster-info">
                             <div class="disaster-title">
                 {{ disaster.disasterType || '未知類型' }}
                 <span class="disaster-location">{{ disaster.county || '未知地區' }}</span>
               </div>
               <div class="disaster-meta">
                 <span class="risk-level" :class="getRiskLevelClass(disaster.riskLevel)">
                   {{ disaster.riskLevel || '未知風險' }}
                 </span>
                 <span class="severity" :class="getSeverityClass(disaster.severityLevel)">
                   {{ disaster.severityLevel || '未知嚴重程度' }}
                 </span>
                 <span class="status" :class="disaster.isActive ? 'active' : 'inactive'">
                   {{ disaster.isActive ? '有效' : '無效' }}
                 </span>
               </div>
            </div>
            <div class="disaster-actions">
              <button 
                class="action-btn primary"
                @click.stop="showFundraisingModal(disaster)"
              >
                <i class="fas fa-plus"></i>
                建立募資需求
              </button>
              <button class="expand-btn">
                <i :class="expandedDisasterId === disaster.id ? 'fas fa-chevron-up' : 'fas fa-chevron-down'"></i>
              </button>
            </div>
          </div>

          <!-- 展開的詳細資訊 -->
          <div v-if="expandedDisasterId === disaster.id" class="disaster-details">
            <div class="details-grid">
                             <div class="detail-section">
                 <h4>基本資訊</h4>
                 <div class="detail-item">
                   <span class="label">災害類型：</span>
                   <span class="value">{{ disaster.disasterType || 'N/A' }}</span>
                 </div>
                 <div class="detail-item">
                   <span class="label">影響地區：</span>
                   <span class="value">{{ disaster.county || 'N/A' }}</span>
                 </div>
                 <div class="detail-item">
                   <span class="label">風險等級：</span>
                   <span class="value">{{ disaster.riskLevel || 'N/A' }}</span>
                 </div>
                 <div class="detail-item">
                   <span class="label">嚴重程度：</span>
                   <span class="value">{{ disaster.severityLevel || 'N/A' }}</span>
                 </div>
               </div>

                             <div class="detail-section">
                 <h4>時間資訊</h4>
                 <div class="detail-item">
                   <span class="label">建立時間：</span>
                   <span class="value">{{ formatDateTime(disaster.createdAt) }}</span>
                 </div>
                 <div class="detail-item">
                   <span class="label">更新時間：</span>
                   <span class="value">{{ formatDateTime(disaster.updatedAt) }}</span>
                 </div>
                 <div class="detail-item">
                   <span class="label">失效時間：</span>
                   <span class="value">{{ formatDateTime(disaster.expiryDate) }}</span>
                 </div>
                 <div class="detail-item">
                   <span class="label">狀態：</span>
                   <span class="value">{{ disaster.isActive ? '有效' : '無效' }}</span>
                 </div>
               </div>

              <div class="detail-section">
                <h4>建議物資</h4>
                <div class="suggested-items">
                  <div 
                    class="suggested-item" 
                    v-for="item in getSuggestedItems(disaster)" 
                    :key="item"
                  >
                    <i class="fas fa-box"></i>
                    <span>{{ item }}</span>
                  </div>
                  <div v-if="getSuggestedItems(disaster).length === 0" class="no-suggestions">
                    <i class="fas fa-info-circle"></i>
                    <span>暫無建議物資</span>
                  </div>
                </div>
              </div>

              <div class="detail-section full-width">
                <h4>詳細描述</h4>
                <div class="description-text">
                  {{ disaster.description || '無詳細描述' }}
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>

      <!-- 空狀態 -->
      <div v-else class="empty-state">
        <div class="empty-icon">
          <i class="fas fa-shield-alt"></i>
        </div>
        <h3>目前沒有災害資訊</h3>
        <p>點擊上方的「更新災害資訊」按鈕來獲取最新的災害資料</p>
      </div>
    </div>

    <!-- 分頁 -->
    <div v-if="totalPages > 1" class="pagination-container">
      <ul class="pagination">
        <li class="page-item" :class="{ disabled: currentPage === 1 }">
          <button class="page-link" @click="goToPage(currentPage - 1)" :disabled="currentPage === 1">
            <i class="fas fa-chevron-left"></i>
          </button>
        </li>
        
        <li 
          v-for="page in visiblePages" 
          :key="page" 
          class="page-item"
          :class="{ active: page === currentPage }"
        >
          <button class="page-link" @click="goToPage(page)">
            {{ page }}
          </button>
        </li>
        
        <li class="page-item" :class="{ disabled: currentPage === totalPages }">
          <button class="page-link" @click="goToPage(currentPage + 1)" :disabled="currentPage === totalPages">
            <i class="fas fa-chevron-right"></i>
          </button>
        </li>
      </ul>
    </div>

    <!-- 物資需求彈窗 -->
    <FundraisingModal
      :visible="showFundraisingModalFlag"
      :disaster-info="currentDisasterInfo"
      @close="closeFundraisingModal"
      @submit="handleFundraisingSubmit"
    />
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { disasterService } from '@/services/disasterService'
import { createDemand } from '@/services/demends-api'
import { findAllItems } from '@/services/items-api'
import { useUserStore } from '@/stores/userStore'
import Swal from 'sweetalert2'
import FundraisingModal from '@/components/disaster/FundraisingModal.vue'

// 響應式資料
const disasters = ref([])
const loading = ref(false)
const expandedDisasterId = ref(null)
const selectedDisasterType = ref('')
const currentPage = ref(1)
const itemsPerPage = ref(10)
const showFundraisingModalFlag = ref(false)
const currentDisasterInfo = ref(null)

// 用戶存儲
const userStore = useUserStore()

// 計算屬性
const disasterStats = computed(() => {
  const total = disasters.value.length
  const active = disasters.value.filter(d => d.isActive === true).length
  const urgent = disasters.value.filter(d => d.riskLevel === '很緊急').length
  const highRisk = disasters.value.filter(d => d.riskLevel === '高風險').length
  
  return { total, active, urgent, highRisk }
})

const filteredDisasters = computed(() => {
  if (!selectedDisasterType.value) {
    return disasters.value
  }
  return disasters.value.filter(d => d.disasterType === selectedDisasterType.value)
})

const totalPages = computed(() => {
  return Math.ceil(filteredDisasters.value.length / itemsPerPage.value)
})

const visiblePages = computed(() => {
  const pages = []
  const start = Math.max(1, currentPage.value - 2)
  const end = Math.min(totalPages.value, currentPage.value + 2)
  
  for (let i = start; i <= end; i++) {
    pages.push(i)
  }
  
  return pages
})

const paginatedDisasters = computed(() => {
  const start = (currentPage.value - 1) * itemsPerPage.value
  const end = start + itemsPerPage.value
  return filteredDisasters.value.slice(start, end)
})

// 方法
const fetchDisasters = async () => {
  try {
    loading.value = true
    const response = await disasterService.getAllDisasters()
    console.log('災害資料回應:', response)
    
    // 後端直接返回 List<DisasterInfo>，不是 { disasters: [...] } 格式
    if (Array.isArray(response)) {
      disasters.value = response
    } else if (response && Array.isArray(response.disasters)) {
      disasters.value = response.disasters
    } else {
      disasters.value = []
    }
    
    console.log('處理後的災害資料:', disasters.value)
  } catch (error) {
    console.error('取得災害列表失敗:', error)
    Swal.fire('錯誤', '取得災害列表失敗', 'error')
  } finally {
    loading.value = false
  }
}

const refreshDisasters = async () => {
  try {
    loading.value = true
    console.log('開始更新災害資訊...')
    
    // 先更新災害資訊
    const updateResponse = await disasterService.updateFromApi()
    console.log('更新災害資訊回應:', updateResponse)
    
    // 等待一下讓資料庫操作完成
    await new Promise(resolve => setTimeout(resolve, 1000))
    
    // 重新獲取災害列表
    await fetchDisasters()
    
    console.log('災害資訊更新完成，當前災害數量:', disasters.value.length)
    Swal.fire('成功', `災害資訊已更新，共 ${disasters.value.length} 筆資料`, 'success')
  } catch (error) {
    console.error('更新災害資訊失敗:', error)
    Swal.fire('錯誤', `更新災害資訊失敗: ${error.message}`, 'error')
  } finally {
    loading.value = false
  }
}

const toggleDisaster = (id) => {
  expandedDisasterId.value = expandedDisasterId.value === id ? null : id
}

const filterDisasters = () => {
  currentPage.value = 1
}

const goToPage = (page) => {
  if (page >= 1 && page <= totalPages.value) {
    currentPage.value = page
  }
}

const getDisasterIcon = (type) => {
  const iconMap = {
    '豪雨': 'fas fa-cloud-rain',
    '颱風': 'fas fa-hurricane',
    '寒流': 'fas fa-snowflake',
    '強風雷雨': 'fas fa-bolt',
    '冰雪': 'fas fa-icicles',
    '能見度不良': 'fas fa-eye-slash',
    '天氣預報': 'fas fa-cloud-sun'
  }
  return iconMap[type] || 'fas fa-exclamation-triangle'
}

const getRiskLevelClass = (level) => {
  if (!level) return ''
  if (level.includes('很緊急')) return 'urgent'
  if (level.includes('高風險')) return 'high-risk'
  if (level.includes('中風險')) return 'medium-risk'
  if (level.includes('低風險')) return 'low-risk'
  return ''
}

const getSeverityClass = (severity) => {
  if (!severity) return ''
  if (severity.includes('嚴重')) return 'severe'
  if (severity.includes('中等')) return 'medium'
  if (severity.includes('輕微')) return 'mild'
  return ''
}

const formatDateTime = (dateString) => {
  if (!dateString) return 'N/A'
  try {
    return new Date(dateString).toLocaleString('zh-TW')
  } catch (error) {
    return 'N/A'
  }
}

const showFundraisingModal = (disaster) => {
  console.log('災害資料:', disaster)
  
  // 檢查災害資料是否存在
  if (!disaster) {
    Swal.fire('錯誤', '災害資料不存在', 'error')
    return
  }
  
  currentDisasterInfo.value = {
    type: disaster.disasterType || disaster.disaster_type || '未知類型',
    county: disaster.county || '未知地區',
    location: disaster.location || disaster.county || '未知地區',
    description: disaster.description || '無詳細描述',
    riskLevel: disaster.riskLevel || disaster.risk_level || '未知風險',
    severity: disaster.severityLevel || disaster.severity_level || '未知嚴重程度'
  }
  
  console.log('設定的災害資訊:', currentDisasterInfo.value)
  showFundraisingModalFlag.value = true
}

const closeFundraisingModal = () => {
  showFundraisingModalFlag.value = false
  currentDisasterInfo.value = null
}

const handleFundraisingSubmit = async (formData) => {
  try {
    // 檢查災害資訊是否存在
    if (!currentDisasterInfo.value) {
      throw new Error('災害資訊不存在，請重新選擇災害')
    }
    
    console.log('當前災害資訊:', currentDisasterInfo.value)
    
    // 將災害資訊保存到本地變數，避免在異步操作中被清空
    const disasterInfo = {
      type: currentDisasterInfo.value.type || '未知類型',
      county: currentDisasterInfo.value.county || '未知地區',
      location: currentDisasterInfo.value.location || '未知地區',
      description: currentDisasterInfo.value.description || '無詳細描述',
      riskLevel: currentDisasterInfo.value.riskLevel || '未知風險',
      severity: currentDisasterInfo.value.severity || '未知嚴重程度'
    }
    
    console.log('保存的災害資訊:', disasterInfo)
    
    // 1. 查找現有物資
    const allItems = await findAllItems();
    console.log('所有物資:', allItems);
    console.log('要查找的物資類型:', formData.itemType);
    
    // 查找匹配的物資
    const existingItem = allItems.items?.find(item => {
      const itemName = item.name?.toLowerCase() || '';
      const searchType = formData.itemType?.toLowerCase() || '';
      
      console.log(`比較: "${itemName}" vs "${searchType}"`);
      
      // 完全匹配或包含匹配
      return itemName === searchType || 
             itemName.includes(searchType) || 
             searchType.includes(itemName);
    });
    
    if (!existingItem) {
      throw new Error(`找不到物資：${formData.itemType}。請先在物資管理中新增此物資。`);
    }
    
    console.log('找到物資:', existingItem.name, 'ID:', existingItem.id);
    
    // 2. 準備需求資料，符合 DemandRequest 格式
    const demandData = {
      title: formData.title,
      description: `${formData.description}\n\n災害資訊：${disasterInfo.type} - ${disasterInfo.county}\n緊急程度：${formData.urgencyLevel}`,
      status: true, // Boolean 類型，true 表示進行中
      start_date: new Date().toISOString().split('T')[0], // 今天開始
      end_date: formData.endDate,
      person: userStore.account || '慈善團體', // 使用當前用戶帳號
      phone: '0911512234', // 預設電話
      email: 'charity@aidlink.com', // 預設郵箱
      address: disasterInfo.county, // 使用災害地區
      demandItems: [
        {
          itemId: existingItem.id,
          neededQuantity: formData.quantity
        }
      ]
    }
    
    // 3. 使用 createDemand 創建需求
    await createDemand(demandData)
    Swal.fire('成功', '物資需求建立成功', 'success')
    
    // 關閉彈窗
    closeFundraisingModal()
  } catch (error) {
    console.error('建立物資需求失敗:', error)
    Swal.fire('錯誤', error.message || '建立物資需求失敗', 'error')
  }
}

// 根據災害類型獲取建議物資
const getSuggestedItems = (disaster) => {
  const suggestions = []
  
  if (!disaster) return suggestions
  
  const disasterType = disaster.disasterType || disaster.type || ''
  const riskLevel = disaster.riskLevel || ''
  
  // 根據災害類型推薦物資
  switch (disasterType) {
    case '豪雨':
    case '暴雨':
      suggestions.push('帳篷', '防水布', '雨衣', '手電筒', '急救包')
      break
    case '地震':
      suggestions.push('帳篷', '睡袋', '急救包', '手電筒', '飲用水', '乾糧')
      break
    case '颱風':
      suggestions.push('帳篷', '防水布', '手電筒', '急救包', '飲用水', '乾糧')
      break
    case '寒流':
      suggestions.push('保暖衣物', '毛毯', '睡袋', '暖爐', '熱水袋')
      break
    case '強風雷雨':
      suggestions.push('帳篷', '防水布', '手電筒', '急救包')
      break
    case '冰雪':
      suggestions.push('保暖衣物', '毛毯', '防滑鞋', '暖爐', '熱水袋')
      break
    case '能見度不良':
      suggestions.push('手電筒', '反光背心', '口罩', '護目鏡')
      break
    case '天氣預報':
      suggestions.push('保暖衣物', '雨具', '手電筒')
      break
    default:
      // 根據風險等級提供基本建議
      if (riskLevel === '高' || riskLevel === '極高') {
        suggestions.push('急救包', '手電筒', '飲用水', '乾糧')
      } else {
        suggestions.push('手電筒', '急救包')
      }
  }
  
  // 根據風險等級調整建議
  if (riskLevel === '極高' || riskLevel === '緊急') {
    suggestions.unshift('緊急救援包', '衛星電話')
  }
  
  return suggestions
}

// 生命週期
onMounted(() => {
  fetchDisasters()
})
</script>

<style scoped>
.disaster-management {
  padding: 20px;
  max-width: 1200px;
  margin: 0 auto;
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 30px;
  padding: 20px;
  background: white;
  border-radius: 16px;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.08);
}

.page-title {
  margin: 0;
  font-size: 2rem;
  font-weight: 700;
  color: #2c3e50;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
}

.refresh-btn {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 12px 20px;
  background: linear-gradient(135deg, #28a745 0%, #20c997 100%);
  color: white;
  border: none;
  border-radius: 12px;
  font-size: 14px;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.3s ease;
  box-shadow: 0 4px 15px rgba(40, 167, 69, 0.2);
}

.refresh-btn:hover {
  background: linear-gradient(135deg, #218838 0%, #1ea085 100%);
  transform: translateY(-2px);
  box-shadow: 0 6px 20px rgba(40, 167, 69, 0.3);
}

.stats-section {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(200px, 1fr));
  gap: 20px;
  margin-bottom: 30px;
}

.stat-card {
  display: flex;
  align-items: center;
  gap: 20px;
  padding: 20px;
  background: white;
  border-radius: 16px;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.08);
  transition: all 0.3s ease;
}

.stat-card:hover {
  transform: translateY(-5px);
  box-shadow: 0 8px 25px rgba(0, 0, 0, 0.12);
}

.stat-icon {
  width: 60px;
  height: 60px;
  border-radius: 50%;
  background: linear-gradient(135deg, #6c757d 0%, #495057 100%);
  display: flex;
  align-items: center;
  justify-content: center;
  color: white;
  font-size: 24px;
}

.stat-icon.active {
  background: linear-gradient(135deg, #28a745 0%, #20c997 100%);
}

.stat-icon.urgent {
  background: linear-gradient(135deg, #dc3545 0%, #fd7e14 100%);
}

.stat-icon.high-risk {
  background: linear-gradient(135deg, #6f42c1 0%, #e83e8c 100%);
}

.stat-content {
  flex: 1;
}

.stat-number {
  font-size: 2rem;
  font-weight: 700;
  color: #2c3e50;
  margin-bottom: 5px;
}

.stat-label {
  font-size: 14px;
  color: #6c757d;
  font-weight: 500;
}

.disaster-list {
  background: white;
  border-radius: 16px;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.08);
  overflow: hidden;
}

.list-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 20px;
  border-bottom: 1px solid #e9ecef;
}

.list-header h2 {
  margin: 0;
  font-size: 1.5rem;
  font-weight: 600;
  color: #2c3e50;
}

.filter-select {
  padding: 8px 16px;
  border: 1px solid #dee2e6;
  border-radius: 8px;
  font-size: 14px;
  background: white;
  cursor: pointer;
}

.loading-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 60px 20px;
  color: #6c757d;
}

.spinner {
  width: 40px;
  height: 40px;
  border: 4px solid #e9ecef;
  border-top: 4px solid #007bff;
  border-radius: 50%;
  animation: spin 1s linear infinite;
  margin-bottom: 20px;
}

@keyframes spin {
  0% { transform: rotate(0deg); }
  100% { transform: rotate(360deg); }
}

.disaster-items {
  padding: 0;
}

.disaster-item {
  border-bottom: 1px solid #e9ecef;
  transition: all 0.3s ease;
}

.disaster-item:last-child {
  border-bottom: none;
}

.disaster-item:hover {
  background: #f8f9fa;
}

.disaster-header {
  display: flex;
  align-items: center;
  gap: 20px;
  padding: 20px;
  cursor: pointer;
  transition: all 0.3s ease;
}

.disaster-header:hover {
  background: #f8f9fa;
}

.disaster-type-icon {
  width: 50px;
  height: 50px;
  border-radius: 50%;
  background: linear-gradient(135deg, #ff6b6b 0%, #ee5a24 100%);
  display: flex;
  align-items: center;
  justify-content: center;
  color: white;
  font-size: 20px;
}

.disaster-info {
  flex: 1;
}

.disaster-title {
  font-size: 18px;
  font-weight: 600;
  color: #2c3e50;
  margin-bottom: 8px;
}

.disaster-location {
  font-size: 14px;
  color: #6c757d;
  margin-left: 10px;
  font-weight: 400;
}

.disaster-meta {
  display: flex;
  gap: 15px;
  flex-wrap: wrap;
}

.risk-level, .severity, .status {
  padding: 4px 12px;
  border-radius: 20px;
  font-size: 12px;
  font-weight: 500;
  text-transform: uppercase;
}

.risk-level.urgent {
  background: #fff5f5;
  color: #dc3545;
}

.risk-level.high-risk {
  background: #fff0f6;
  color: #e83e8c;
}

.risk-level.medium-risk {
  background: #fff8e1;
  color: #ffc107;
}

.risk-level.low-risk {
  background: #f0f9ff;
  color: #17a2b8;
}

.severity.severe {
  background: #fff5f5;
  color: #dc3545;
}

.severity.medium {
  background: #fff8e1;
  color: #ffc107;
}

.severity.mild {
  background: #f0f9ff;
  color: #17a2b8;
}

.status.active {
  background: #f0fff4;
  color: #28a745;
}

.status.inactive {
  background: #fff5f5;
  color: #6c757d;
}

.disaster-actions {
  display: flex;
  align-items: center;
  gap: 10px;
}

.action-btn {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 10px 16px;
  border: none;
  border-radius: 8px;
  font-size: 14px;
  font-weight: 500;
  cursor: pointer;
  transition: all 0.3s ease;
}

.action-btn.primary {
  background: linear-gradient(135deg, #007bff 0%, #0056b3 100%);
  color: white;
}

.action-btn.primary:hover {
  background: linear-gradient(135deg, #0056b3 0%, #004085 100%);
  transform: translateY(-2px);
}

.expand-btn {
  width: 36px;
  height: 36px;
  border: 1px solid #dee2e6;
  border-radius: 8px;
  background: white;
  color: #6c757d;
  cursor: pointer;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: all 0.3s ease;
}

.expand-btn:hover {
  background: #f8f9fa;
  border-color: #adb5bd;
}

.disaster-details {
  padding: 0 20px 20px 90px;
  background: #f8f9fa;
}

.details-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(300px, 1fr));
  gap: 20px;
}

.detail-section {
  background: white;
  padding: 20px;
  border-radius: 12px;
  box-shadow: 0 2px 10px rgba(0, 0, 0, 0.05);
}

.detail-section.full-width {
  grid-column: 1 / -1;
}

.detail-section h4 {
  margin: 0 0 15px 0;
  font-size: 16px;
  font-weight: 600;
  color: #2c3e50;
}

.detail-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 8px 0;
  border-bottom: 1px solid #f1f3f4;
}

.detail-item:last-child {
  border-bottom: none;
}

.detail-item .label {
  font-weight: 500;
  color: #6c757d;
}

.detail-item .value {
  font-weight: 600;
  color: #2c3e50;
}

.description-text {
  line-height: 1.6;
  color: #495057;
  white-space: pre-wrap;
}

/* 建議物資樣式 */
.suggested-items {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
  margin-top: 10px;
}

.suggested-item {
  display: flex;
  align-items: center;
  gap: 6px;
  padding: 6px 12px;
  background: linear-gradient(135deg, #e3f2fd 0%, #f3e5f5 100%);
  border: 1px solid #e1bee7;
  border-radius: 20px;
  font-size: 0.85rem;
  color: #5e35b1;
  font-weight: 500;
  transition: all 0.3s ease;
}

.suggested-item:hover {
  background: linear-gradient(135deg, #bbdefb 0%, #e1bee7 100%);
  transform: translateY(-1px);
  box-shadow: 0 2px 8px rgba(94, 53, 177, 0.2);
}

.suggested-item i {
  font-size: 0.8rem;
  color: #7b1fa2;
}

.no-suggestions {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 12px;
  background: #f8f9fa;
  border: 1px dashed #dee2e6;
  border-radius: 8px;
  color: #6c757d;
  font-style: italic;
}

.no-suggestions i {
  color: #adb5bd;
}

.empty-state {
  text-align: center;
  padding: 60px 20px;
  color: #6c757d;
}

.empty-icon {
  font-size: 4rem;
  color: #dee2e6;
  margin-bottom: 20px;
}

.empty-state h3 {
  margin: 0 0 10px 0;
  color: #6c757d;
}

.empty-state p {
  margin: 0;
  color: #adb5bd;
}

.pagination-container {
  display: flex;
  justify-content: center;
  margin-top: 30px;
}

.pagination {
  display: flex;
  list-style: none;
  padding: 0;
  margin: 0;
  gap: 5px;
}

.page-item {
  list-style: none;
}

.page-link {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 40px;
  height: 40px;
  border: 1px solid #dee2e6;
  background: white;
  color: #007bff;
  text-decoration: none;
  border-radius: 8px;
  cursor: pointer;
  transition: all 0.3s ease;
  font-weight: 500;
}

.page-link:hover {
  background: #e9ecef;
  border-color: #adb5bd;
}

.page-item.active .page-link {
  background: #007bff;
  color: white;
  border-color: #007bff;
}

.page-item.disabled .page-link {
  background: #f8f9fa;
  color: #6c757d;
  cursor: not-allowed;
  border-color: #dee2e6;
}

/* 響應式設計 */
@media (max-width: 768px) {
  .page-header {
    flex-direction: column;
    gap: 20px;
    text-align: center;
  }
  
  .stats-section {
    grid-template-columns: 1fr;
  }
  
  .disaster-header {
    flex-direction: column;
    align-items: flex-start;
    gap: 15px;
  }
  
  .disaster-actions {
    width: 100%;
    justify-content: space-between;
  }
  
  .disaster-details {
    padding: 0 20px 20px 20px;
  }
  
  .details-grid {
    grid-template-columns: 1fr;
  }
  
  .disaster-meta {
    flex-direction: column;
    gap: 8px;
  }
}
</style>
