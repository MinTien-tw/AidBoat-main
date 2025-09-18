<template>
  <div class="disaster-info-display">
    <div class="container">
      <!-- 頁面標題 -->
      <div class="page-header text-center mb-5">
        <h1 class="page-title">
          <i class="fas fa-exclamation-triangle text-warning me-3"></i>
          即時災害資訊
        </h1>
        <p class="page-subtitle">掌握最新災害動態，及時準備救援物資</p>
      </div>

      <!-- 統計資訊卡片 -->
      <div class="stats-section mb-4">
        <div class="row">
          <div class="col-md-3 mb-3">
            <div class="stat-card stat-total">
              <div class="stat-icon">
                <i class="fas fa-list"></i>
              </div>
              <div class="stat-content">
                <div class="stat-number">{{ statistics.totalDisasters || 0 }}</div>
                <div class="stat-label">總災害數</div>
              </div>
            </div>
          </div>
          <div class="col-md-3 mb-3">
            <div class="stat-card stat-high-risk">
              <div class="stat-icon">
                <i class="fas fa-exclamation-circle"></i>
              </div>
              <div class="stat-content">
                <div class="stat-number">{{ statistics.highRiskCount || 0 }}</div>
                <div class="stat-label">高風險</div>
              </div>
            </div>
          </div>
          <div class="col-md-3 mb-3">
            <div class="stat-card stat-emergency">
              <div class="stat-icon">
                <i class="fas fa-fire"></i>
              </div>
              <div class="stat-content">
                <div class="stat-number">{{ statistics.emergencyCount || 0 }}</div>
                <div class="stat-label">緊急</div>
              </div>
            </div>
          </div>
          <div class="col-md-3 mb-3">
            <div class="stat-card stat-updated">
              <div class="stat-icon">
                <i class="fas fa-clock"></i>
              </div>
              <div class="stat-content">
                <div class="stat-number">{{ lastUpdateTime }}</div>
                <div class="stat-label">最後更新</div>
              </div>
            </div>
          </div>
        </div>
      </div>

      <!-- 篩選器 -->
      <div class="filter-section mb-4">
        <div class="row align-items-center">
          <div class="col-md-3 mb-2">
            <select v-model="selectedType" class="form-select" @change="filterDisasters">
              <option value="">所有災害類型</option>
              <option value="豪雨">豪雨</option>
              <option value="地震">地震</option>
              <option value="天氣預報">天氣預報</option>
            </select>
          </div>
          <div class="col-md-3 mb-2">
            <select v-model="selectedRisk" class="form-select" @change="filterDisasters">
              <option value="">所有風險等級</option>
              <option value="低">低</option>
              <option value="中">中</option>
              <option value="高">高</option>
              <option value="極高">極高</option>
            </select>
          </div>
          <div class="col-md-3 mb-2">
            <input 
              v-model="searchLocation" 
              type="text" 
              class="form-control" 
              placeholder="搜尋地區..."
              @input="filterDisasters"
            >
          </div>
          <div class="col-md-3 mb-2">
            <button @click="refreshData" class="btn btn-primary w-100" :disabled="isLoading">
              <i class="fas fa-sync-alt me-2" :class="{ 'fa-spin': isLoading }"></i>
              更新資料
            </button>
          </div>
        </div>
      </div>

      <!-- 災害資訊列表 -->
      <div class="disasters-section">
        <div v-if="isLoading" class="text-center py-5">
          <div class="spinner-border text-primary" role="status">
            <span class="visually-hidden">載入中...</span>
          </div>
          <p class="mt-3">正在載入最新災害資訊...</p>
        </div>

        <div v-else-if="filteredDisasters.length === 0" class="text-center py-5">
          <i class="fas fa-check-circle text-success fa-3x mb-3"></i>
          <h4>目前沒有災害資訊</h4>
          <p class="text-muted">這表示目前各地區都平安無事</p>
        </div>

        <div v-else class="row">
          <div 
            v-for="disaster in filteredDisasters" 
            :key="disaster.id" 
            class="col-lg-6 mb-4"
          >
            <div class="disaster-card" :class="getRiskClass(disaster.riskLevel)">
              <div class="disaster-header">
                <div class="disaster-type">
                  <i :class="getDisasterIcon(disaster.disasterType)" class="me-2"></i>
                  {{ disaster.disasterType }}
                </div>
                <div class="disaster-risk" :class="getRiskClass(disaster.riskLevel)">
                  {{ disaster.riskLevel }}
                </div>
              </div>
              
              <div class="disaster-content">
                <h5 class="disaster-title">{{ disaster.title }}</h5>
                <p class="disaster-description">{{ disaster.description }}</p>
                
                <div class="disaster-details">
                  <div class="detail-item">
                    <i class="fas fa-map-marker-alt text-primary me-2"></i>
                    <span>{{ disaster.location }}</span>
                  </div>
                  <div class="detail-item">
                    <i class="fas fa-exclamation-triangle text-warning me-2"></i>
                    <span>災害等級: {{ disaster.severityLevel }}</span>
                  </div>
                  <div class="detail-item">
                    <i class="fas fa-clock text-info me-2"></i>
                    <span>{{ formatTime(disaster.updatedAt) }}</span>
                  </div>
                </div>
              </div>
              
              <div class="disaster-footer">
                <button 
                  @click="showFundraisingNeeds(disaster)" 
                  class="btn btn-outline-primary btn-sm"
                >
                  <i class="fas fa-hand-holding-heart me-2"></i>
                  查看募資建議
                </button>
                <button 
                  @click="showDisasterDetail(disaster)" 
                  class="btn btn-outline-secondary btn-sm ms-2"
                >
                  <i class="fas fa-info-circle me-2"></i>
                  詳細資訊
                </button>
              </div>
            </div>
          </div>
        </div>
      </div>

      <!-- 募資建議模態框 -->
      <div class="modal fade" id="fundraisingModal" tabindex="-1">
        <div class="modal-dialog modal-lg">
          <div class="modal-content">
            <div class="modal-header">
              <h5 class="modal-title">
                <i class="fas fa-hand-holding-heart text-primary me-2"></i>
                募資建議 - {{ selectedDisaster?.title }}
              </h5>
              <button type="button" class="btn-close" data-bs-dismiss="modal"></button>
            </div>
            <div class="modal-body">
              <div v-if="fundraisingNeeds.length > 0">
                <h6 class="mb-3">建議募資物資：</h6>
                <div class="row">
                  <div 
                    v-for="(need, index) in fundraisingNeeds" 
                    :key="index"
                    class="col-md-6 mb-2"
                  >
                    <div class="need-item">
                      <i class="fas fa-check-circle text-success me-2"></i>
                      {{ need }}
                    </div>
                  </div>
                </div>
                
                <div class="alert alert-info mt-3">
                  <i class="fas fa-lightbulb me-2"></i>
                  <strong>小提醒：</strong>根據災害類型和風險等級，建議優先準備上述物資，以提供最及時的救援支援。
                </div>
              </div>
              <div v-else class="text-center py-3">
                <i class="fas fa-spinner fa-spin text-primary fa-2x mb-3"></i>
                <p>正在載入募資建議...</p>
              </div>
            </div>
            <div class="modal-footer">
              <button type="button" class="btn btn-secondary" data-bs-dismiss="modal">關閉</button>
              <button type="button" class="btn btn-primary" @click="createFundraising">
                <i class="fas fa-plus me-2"></i>
                建立募資需求
              </button>
            </div>
          </div>
        </div>
      </div>

      <!-- 災害詳細資訊模態框 -->
      <div class="modal fade" id="disasterDetailModal" tabindex="-1">
        <div class="modal-dialog modal-lg">
          <div class="modal-content">
            <div class="modal-header">
              <h5 class="modal-title">
                <i class="fas fa-info-circle text-info me-2"></i>
                災害詳細資訊
              </h5>
              <button type="button" class="btn-close" data-bs-dismiss="modal"></button>
            </div>
            <div class="modal-body">
              <div v-if="selectedDisaster">
                <div class="detail-section mb-3">
                  <h6>基本資訊</h6>
                  <div class="row">
                    <div class="col-md-6">
                      <p><strong>災害類型：</strong>{{ selectedDisaster.disasterType }}</p>
                      <p><strong>標題：</strong>{{ selectedDisaster.title }}</p>
                      <p><strong>地區：</strong>{{ selectedDisaster.location }}</p>
                    </div>
                    <div class="col-md-6">
                      <p><strong>風險等級：</strong>
                        <span :class="getRiskClass(selectedDisaster.riskLevel)">
                          {{ selectedDisaster.riskLevel }}
                        </span>
                      </p>
                      <p><strong>災害等級：</strong>{{ selectedDisaster.severityLevel }}</p>
                      <p><strong>資料來源：</strong>{{ selectedDisaster.dataSource }}</p>
                    </div>
                  </div>
                </div>
                
                <div class="detail-section mb-3">
                  <h6>詳細描述</h6>
                  <p>{{ selectedDisaster.description }}</p>
                </div>
                
                <div class="detail-section mb-3">
                  <h6>時間資訊</h6>
                  <div class="row">
                    <div class="col-md-6">
                      <p><strong>建立時間：</strong>{{ formatTime(selectedDisaster.createdAt) }}</p>
                    </div>
                    <div class="col-md-6">
                      <p><strong>更新時間：</strong>{{ formatTime(selectedDisaster.updatedAt) }}</p>
                    </div>
                  </div>
                  <p v-if="selectedDisaster.expiryDate">
                    <strong>失效時間：</strong>{{ formatTime(selectedDisaster.expiryDate) }}
                  </p>
                </div>
              </div>
            </div>
            <div class="modal-footer">
              <button type="button" class="btn btn-secondary" data-bs-dismiss="modal">關閉</button>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import { Modal } from 'bootstrap'

export default {
  name: 'DisasterInfoDisplay',
  data() {
    return {
      disasters: [],
      filteredDisasters: [],
      statistics: {},
      selectedType: '',
      selectedRisk: '',
      searchLocation: '',
      isLoading: false,
      selectedDisaster: null,
      fundraisingNeeds: [],
      lastUpdateTime: '--'
    }
  },
  mounted() {
    this.loadDisasterData()
    this.loadStatistics()
  },
  methods: {
    async loadDisasterData() {
      this.isLoading = true
      try {
        const response = await this.$http.get('/disasters')
        this.disasters = response.data
        this.filteredDisasters = [...this.disasters]
        this.lastUpdateTime = this.formatTime(new Date())
      } catch (error) {
        console.error('載入災害資訊失敗:', error)
        this.$swal.fire({
          icon: 'error',
          title: '載入失敗',
          text: '無法載入災害資訊，請稍後再試'
        })
      } finally {
        this.isLoading = false
      }
    },
    
    async loadStatistics() {
      try {
        const response = await this.$http.get('/disasters/statistics')
        this.statistics = response.data
      } catch (error) {
        console.error('載入統計資訊失敗:', error)
      }
    },
    
    async refreshData() {
      await this.loadDisasterData()
      await this.loadStatistics()
    },
    
    filterDisasters() {
      this.filteredDisasters = this.disasters.filter(disaster => {
        const typeMatch = !this.selectedType || disaster.disasterType === this.selectedType
        const riskMatch = !this.selectedRisk || disaster.riskLevel === this.selectedRisk
        const locationMatch = !this.searchLocation || 
          disaster.location.toLowerCase().includes(this.searchLocation.toLowerCase())
        
        return typeMatch && riskMatch && locationMatch
      })
    },
    
    async showFundraisingNeeds(disaster) {
      this.selectedDisaster = disaster
      this.fundraisingNeeds = []
      
      // 根據災害類型提供基本建議
      switch (disaster.disasterType) {
        case '豪雨':
          this.fundraisingNeeds = ['雨具、防水用品', '食物、飲用水', '保暖衣物', '醫療用品']
          break
        case '地震':
          this.fundraisingNeeds = ['救援工具', '醫療急救用品', '食物、飲用水', '帳篷、睡袋']
          break
        case '天氣預報':
          this.fundraisingNeeds = ['防災用品', '食物儲備', '保暖或防暑用品']
          break
        default:
          this.fundraisingNeeds = ['基本生活用品', '醫療用品']
          break
      }
      
      const modal = new Modal(document.getElementById('fundraisingModal'))
      modal.show()
    },
    
    showDisasterDetail(disaster) {
      this.selectedDisaster = disaster
      const modal = new Modal(document.getElementById('disasterDetailModal'))
      modal.show()
    },
    
    createFundraising() {
      // 導向到募資需求建立頁面
      this.$router.push('/demand-donation')
    },
    
    getDisasterIcon(type) {
      const icons = {
        '豪雨': 'fas fa-cloud-rain',
        '地震': 'fas fa-mountain',
        '天氣預報': 'fas fa-cloud-sun'
      }
      return icons[type] || 'fas fa-exclamation-triangle'
    },
    
    getRiskClass(risk) {
      const classes = {
        '低': 'risk-low',
        '中': 'risk-medium',
        '高': 'risk-high',
        '極高': 'risk-extreme'
      }
      return classes[risk] || 'risk-low'
    },
    
    formatTime(timeString) {
      if (!timeString) return '--'
      const date = new Date(timeString)
      return date.toLocaleString('zh-TW')
    }
  }
}
</script>

<style scoped>
.disaster-info-display {
  padding: 2rem 0;
  background: linear-gradient(135deg, #f5f7fa 0%, #c3cfe2 100%);
  min-height: 100vh;
}

.page-header {
  margin-bottom: 3rem;
}

.page-title {
  font-size: 2.5rem;
  font-weight: 700;
  color: #2c3e50;
  margin-bottom: 1rem;
}

.page-subtitle {
  font-size: 1.2rem;
  color: #7f8c8d;
}

/* 統計卡片樣式 */
.stat-card {
  background: white;
  border-radius: 15px;
  padding: 1.5rem;
  box-shadow: 0 4px 15px rgba(0, 0, 0, 0.1);
  display: flex;
  align-items: center;
  transition: transform 0.3s ease;
}

.stat-card:hover {
  transform: translateY(-5px);
}

.stat-icon {
  font-size: 2.5rem;
  margin-right: 1rem;
  width: 60px;
  text-align: center;
}

.stat-total .stat-icon { color: #3498db; }
.stat-high-risk .stat-icon { color: #e74c3c; }
.stat-emergency .stat-icon { color: #f39c12; }
.stat-updated .stat-icon { color: #27ae60; }

.stat-number {
  font-size: 2rem;
  font-weight: 700;
  color: #2c3e50;
}

.stat-label {
  color: #7f8c8d;
  font-size: 0.9rem;
}

/* 篩選器樣式 */
.filter-section {
  background: white;
  border-radius: 15px;
  padding: 1.5rem;
  box-shadow: 0 4px 15px rgba(0, 0, 0, 0.1);
}

/* 災害卡片樣式 */
.disaster-card {
  background: white;
  border-radius: 15px;
  box-shadow: 0 4px 15px rgba(0, 0, 0, 0.1);
  overflow: hidden;
  transition: transform 0.3s ease, box-shadow 0.3s ease;
  border-left: 5px solid;
}

.disaster-card:hover {
  transform: translateY(-5px);
  box-shadow: 0 8px 25px rgba(0, 0, 0, 0.15);
}

.disaster-card.risk-low { border-left-color: #27ae60; }
.disaster-card.risk-medium { border-left-color: #f39c12; }
.disaster-card.risk-high { border-left-color: #e74c3c; }
.disaster-card.risk-extreme { border-left-color: #8e44ad; }

.disaster-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 1rem 1.5rem;
  background: #f8f9fa;
  border-bottom: 1px solid #e9ecef;
}

.disaster-type {
  font-weight: 600;
  color: #2c3e50;
}

.disaster-risk {
  padding: 0.25rem 0.75rem;
  border-radius: 20px;
  font-size: 0.8rem;
  font-weight: 600;
  text-transform: uppercase;
}

.disaster-risk.risk-low { background: #d5f4e6; color: #27ae60; }
.disaster-risk.risk-medium { background: #fef9e7; color: #f39c12; }
.disaster-risk.risk-high { background: #fadbd8; color: #e74c3c; }
.disaster-risk.risk-extreme { background: #e8d5f0; color: #8e44ad; }

.disaster-content {
  padding: 1.5rem;
}

.disaster-title {
  font-size: 1.2rem;
  font-weight: 600;
  color: #2c3e50;
  margin-bottom: 1rem;
}

.disaster-description {
  color: #7f8c8d;
  margin-bottom: 1.5rem;
  line-height: 1.6;
}

.disaster-details {
  margin-bottom: 1.5rem;
}

.detail-item {
  display: flex;
  align-items: center;
  margin-bottom: 0.5rem;
  font-size: 0.9rem;
  color: #5a6c7d;
}

.disaster-footer {
  padding: 1rem 1.5rem;
  background: #f8f9fa;
  border-top: 1px solid #e9ecef;
  display: flex;
  justify-content: space-between;
}

/* 募資建議項目樣式 */
.need-item {
  background: #f8f9fa;
  padding: 0.75rem;
  border-radius: 8px;
  border-left: 3px solid #3498db;
}

/* 響應式設計 */
@media (max-width: 768px) {
  .page-title {
    font-size: 2rem;
  }
  
  .stat-card {
    padding: 1rem;
  }
  
  .stat-icon {
    font-size: 2rem;
    width: 50px;
  }
  
  .stat-number {
    font-size: 1.5rem;
  }
  
  .disaster-footer {
    flex-direction: column;
    gap: 0.5rem;
  }
  
  .disaster-footer .btn {
    width: 100%;
  }
}

/* 載入動畫 */
.spinner-border {
  width: 3rem;
  height: 3rem;
}

/* 模態框樣式 */
.modal-content {
  border-radius: 15px;
  border: none;
  box-shadow: 0 10px 30px rgba(0, 0, 0, 0.2);
}

.modal-header {
  border-bottom: 1px solid #e9ecef;
  background: #f8f9fa;
  border-radius: 15px 15px 0 0;
}

.detail-section {
  border-bottom: 1px solid #e9ecef;
  padding-bottom: 1rem;
}

.detail-section:last-child {
  border-bottom: none;
  padding-bottom: 0;
}
</style>
