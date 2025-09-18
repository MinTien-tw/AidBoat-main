<template>
  <div class="demand-management">
    <!-- 列表模式 -->
    <div v-if="currentView === 'list'">
      <!-- 頁面標題 -->
      <div class="page-header">
        <!-- 搜尋和新增區域 -->
        <div class="search-section">
          <!-- 搜尋過濾器 -->
          <div class="search-filters">
            <!-- 狀態搜尋下拉選單 -->
            <div class="filter-group">
              <div class="floating-label-container">
                <select 
                  id="searchStatus" 
                  v-model="searchFilters.status"
                  @change="onSearchChange"
                  class="search-select"
                >
                  <option value="all">全部狀態</option>
                  <option value="active">啟用</option>
                  <option value="inactive">停用</option>
                </select>
                <label for="searchStatus" class="floating-label">狀態</label>
              </div>
            </div>
          </div>
          
          <div class="search-box">
            <input type="text" class="search-input" v-model="searchQuery" placeholder="搜尋需求標題..."
              @keyup.enter="onSearchChange">
            <button class="search-btn-inside" @click="onSearchChange">
              <i class="fas fa-search"></i>
            </button>
          </div>
          
          <!-- 新增按鈕 -->
          <button class="add-btn" @click="switchToForm('insert')">
            <i class="fas fa-plus"></i> 新增需求
          </button>
        </div>

        <!-- 表格區域 -->
        <!-- 獨立的表格標題 -->
        <div class="table-title-section">
          <div class="table-title-header">
            <div class="title-cell">需求標題</div>
            <div class="title-cell">描述</div>
            <div class="title-cell">達成進度</div>
            <div class="title-cell">物資項目數</div>
            <div class="title-cell">發起人</div>
            <div class="title-cell">狀態</div>
            <div class="title-cell">有效期限</div>
            <div class="title-cell">操作</div>
          </div>
        </div>

        <!-- 獨立的表格內容 -->
        <div class="table-data-section">
          <!-- 載入中狀態 -->
          <div v-if="loading" class="loading-data">
            <div class="loading-message">
              <div class="loading-content">
                <div class="spinner"></div>
                <p>載入中...</p>
              </div>
            </div>
          </div>
          
          <!-- 需求資料 -->
          <div v-else-if="demands.length > 0" 
              v-for="(demand, index) in filterDemands" 
              :key="demand.id" 
              class="data-row">
            <div class="data-cell demand-title">
              <strong>{{ demand.title }}</strong>
            </div>
            <div class="data-cell demand-title">
              <span :title="demand.description" class="description-text">
                {{ truncateText(demand.description, 60) }}
              </span>
            </div>
            <div class="data-cell demand-progress">
              <div class="progress-container">
                <div class="progress-bar">
                  <div class="progress-fill" :style="{ width: getProgressPercentage(demand) + '%' }"></div>
                </div>
                <span class="progress-text">{{ getProgressPercentage(demand) }}%</span>
              </div>
            </div>
            <div class="data-cell demand-items-count">
              <span class="items-count-badge" @click="openItemsModal(demand)">
                {{ getDemandItemsCount(demand) }}
              </span>
            </div>
            <div class="data-cell demand-person">
              <div class="person-info">
                <div class="person-name">{{ demand.person }}</div>
                <div class="person-contact">{{'0'+demand.phone }}</div>
              </div>
            </div>
            <div class="data-cell demand-status">
              <span :class="demand.status ? 'status-text status-active' : 'status-text status-inactive'">
                {{ demand.status ? '啟用' : '停用' }}
              </span>
            </div>
            <div class="data-cell demand-validity">
              <div class="validity-info">
                <div class="start-date">{{ formatDate(demand.start_date) }}</div>
                <div class="date-separator">~</div>
                <div class="end-date">{{ formatDate(demand.end_date) }}</div>
              </div>
            </div>
            
            <div class="data-cell actions">
              <div class="dropdown-menu">
                <button class="action-btn more-btn" @click="toggleDropdown(demand.id)" title="更多選項">
                  <i class="fas fa-ellipsis-h"></i>
                </button>
                <div class="dropdown-content" v-show="activeDropdown === demand.id">
                  <button class="dropdown-item edit-item" @click="switchToForm('edit', demand)">
                    <i class="fas fa-edit"></i> 編輯
                  </button>
                  <button class="dropdown-item delete-item" @click="deleteDemandbyId(demand)">
                    <i class="fas fa-trash"></i> 刪除
                  </button>
                </div>
              </div>
            </div>
          </div>

          <!-- 空資料狀態 -->
          <div v-else class="empty-data">
            <div class="empty-message">
              <div class="empty-content">
                <i class="fas fa-inbox"></i>
                <p>暫無需求資料</p>
                <button class="empty-add-btn"  @click="switchToForm('insert')">
                  新增第一個需求
                </button>
              </div>
            </div>
          </div>
        </div>
      </div>

      <!-- 分頁區域 (後續實作) -->
      
    </div>

    <!-- 表單模式 -->
    <div v-else-if="currentView === 'form'">
      <DemandForm
        :mode="currentMode"
        :demand="currentDemand"
        @back="switchToList"
        @submit="handleFormSubmit"
      />
    </div>
    <!-- 詳細資料 -->
    <ItemsDetailModal
      :visible="showItemsModal"
      :demand="selectedDemand"
      @close="closeItemsModal"
    />
  </div>
</template>
  
  <script setup>
  import { ref, onMounted } from 'vue'
  import Swal from 'sweetalert2'
  import { findDemandsByUser, deleteDemand } from '../../services/demends-api'
  import DemandForm from '@/components/demand/DemandForm.vue'
  import ItemsDetailModal from '@/components/demand/ItemDetailModal.vue'


      // 響應式資料
      const demands = ref([])
      const loading = ref(false)
      const searchQuery = ref('')
      const searchFilters = ref({ status: 'all' })
      const activeDropdown = ref(null)
      const currentMode = ref('insert');
      const currentDemand = ref(null);
      const currentView = ref('list');
      const filterDemands = ref([]);
      
      // 方法
      const fetchDemands = async () => {
        try {
          Swal.fire({
            title: '載入中...',
            didOpen: () => {
              Swal.showLoading();
            },
            allowOutsideClick: false,
          });
          const response = await findDemandsByUser();
          if (response && response.demands) {
            demands.value = response.demands;
          } else {
            demands.value = [];
          }
          setTimeout(() => {
            Swal.close();
          }, 500);
        } catch (error) {
          console.error('取得需求列表失敗:', error)
          Swal.fire('錯誤', '取得需求列表失敗', 'error')
        } finally {
          loading.value = false
        }
      }
      
      const searchDemands = () => {
        onSearchChange();
      }
      
      const deleteDemandbyId = async (demand) => {
        const result = await Swal.fire({
          title: '確認刪除',
          text: `確定要刪除「${demand.title}」嗎？此操作無法復原。`,
          icon: 'warning',
          showCancelButton: true,
          confirmButtonColor: '#d33',
          cancelButtonColor: '#3085d6',
          confirmButtonText: '確定刪除',
          cancelButtonText: '取消'
        })
        if (result.isConfirmed) {
          try {
            const response = await deleteDemand(demand.id);
            
            if (response && response.success) {
              // 從列表中移除
              demands.value = demands.value.filter(d => d.id !== demand.id)
              // 更新過濾後的列表
              onSearchChange();
              
              Swal.fire('成功', '需求已刪除', 'success')
            } else {
              Swal.fire('錯誤', response?.message || '刪除需求失敗', 'error')
            }
          } catch (error) {
            console.error('刪除需求失敗:', error)
            Swal.fire('錯誤', '刪除需求失敗', 'error')
          }
        }
      }
      
      const switchToForm = (action, demand = null) => {
        currentView.value = 'form';
        if(action === 'insert') {
          currentMode.value = 'insert';
          currentDemand.value = null;
        } else if(action === 'edit' && demand) {
          currentMode.value = 'edit';
          currentDemand.value = demand;
        }
      }

      const switchToList = () => {
        currentView.value = 'list';
      }

      const handleFormSubmit = async () => {
        try{
          await fetchDemands();
          onSearchChange();
          switchToList();
          Swal.fire('成功', '操作完成', 'success');
        }catch(error){
          console.error('載入需求列表失敗:', error);
          Swal.fire('錯誤', '載入需求列表失敗', 'error');
        }
      }

      // 切換下拉選單
      const toggleDropdown = (id) => {
        activeDropdown.value = activeDropdown.value === id ? null : id;
      };

      // 搜尋功能
      const onSearchChange = () => {
        if(searchQuery.value === '' && searchFilters.value.status === 'all'){
          filterDemands.value = demands.value;
        }else{
          filterDemands.value = demands.value.filter(demand => {
            // 文字搜尋
            const textMatch = !searchQuery.value ||
            demand.title.toLowerCase().includes(searchQuery.value.toLowerCase())||
            demand.description.toLowerCase().includes(searchQuery.value.toLowerCase())||
            demand.person.toLowerCase().includes(searchQuery.value.toLowerCase())||
            demand.phone.toLowerCase().includes(searchQuery.value.toLowerCase())
            // 狀態搜尋
            const statusMatch = searchFilters.value.status === 'all'||
            (searchFilters.value.status === 'active' && demand.status === true) ||
            (searchFilters.value.status === 'inactive' && demand.status === false)
            
            return textMatch && statusMatch;
          });
        }
      };
      
      // 截斷文字
      const truncateText = (text, maxLength) => {
        if (!text || text.length <= maxLength) return text
        return text.substring(0, maxLength) + '...'
      }
      
      // 格式化日期
      const formatDate = (dateString) => {
        if (!dateString) return 'N/A'
        return new Date(dateString).toLocaleDateString('zh-TW')
      }
      
      // 取得需求物資項目數
      const getDemandItemsCount = (demand) => {
        if (!demand.demandItems || demand.demandItems.length === 0) {
          return '0'
        }
        return demand.demandItems.length.toString()
      }
      
      // 取得達成進度
      const getProgressPercentage = (demand) => {
        if (!demand.demandItems || demand.demandItems.length === 0) {
          return 0
        }
        
        let totalNeeded = 0
        let totalReceived = 0
        
        demand.demandItems.forEach(item => {
          totalNeeded += item.neededQuantity || 0
          totalReceived += item.receivedQuantity || 0
        })
        
        if (totalNeeded === 0) return 0
        
        const percentage = Math.round((totalReceived / totalNeeded) * 100)
        return Math.min(percentage, 100)
      }

      const showItemsModal = ref(false);
      const selectedDemand = ref(null);

      const openItemsModal = (demand) => {
        selectedDemand.value = demand;
        showItemsModal.value = true;
      }
      
      const closeItemsModal = () => {
        showItemsModal.value = false;
        selectedDemand.value = null;
      }
      
      // 生命週期
      onMounted(async () => {
        // 載入資料
        await fetchDemands();
        onSearchChange();
      })
      
  </script>
  
  <style scoped>
.demand-management {
  padding: 0;
  background: transparent;
  min-height: auto;
  width: 100%;
}

.page-header {
  margin-bottom: 20px;
  text-align: left;
  background: white;
  padding: 25px 30px;
  border-radius: 12px;
  box-shadow: 0 2px 10px rgba(0, 0, 0, 0.1);
  width: 100%;
}

.page-header h1 {
  color: #2c3e50;
  margin-bottom: 8px;
  font-size: 2rem;
  font-weight: 600;
  color: #2c3e50;
}

.page-header p {
  color: #6c757d;
  font-size: 16px;
  margin: 0;
  font-weight: 400;
}

/* 搜尋區域樣式 */
.search-section {
  margin-bottom: 20px;
  display: flex;
  justify-content: space-between;
  align-items: center;
  background: white;
  border-radius: 12px;
  gap: 20px;
}

/* 搜尋過濾器樣式 */
.search-filters {
  display: flex;
  gap: 15px;
  align-items: flex-end;
}

.filter-group {
  min-width: 180px;
}

/* 懸浮標籤容器 */
.floating-label-container {
  position: relative;
  width: 100%;
}

/* 搜尋下拉選單樣式 */
.search-select {
  width: 100%;
  padding: 14px 20px 10px 20px;
  border: 2px solid #e1e8ed;
  border-radius: 8px;
  font-size: 14px;
  outline: none;
  transition: all 0.3s ease;
  background: white;
  box-sizing: border-box;
  font-family: inherit;
  appearance: none;
  background-image: url("data:image/svg+xml,%3csvg xmlns='http://www.w3.org/2000/svg' fill='none' viewBox='0 0 20 20'%3e%3cpath stroke='%236b7280' stroke-linecap='round' stroke-linejoin='round' stroke-width='1.5' d='m6 8 4 4 4-4'/%3e%3c/svg%3e");
  background-repeat: no-repeat;
  background-position: right 12px center;
  background-size: 16px;
  padding-right: 40px;
}

.search-select:focus {
  border-color: #667eea;
  box-shadow: 0 0 0 4px rgba(102, 126, 234, 0.1);
  transform: translateY(-2px);
}

.search-select:hover {
  border-color: #bdc3c7;
  background-color: #f8f9fa;
}

/* 懸浮標籤樣式 */
.floating-label {
  position: absolute;
  top: 6px;
  left: 20px;
  font-size: 11px;
  font-weight: 600;
  color: #667eea;
  background: white;
  padding: 0 6px;
  transition: all 0.3s ease;
  pointer-events: none;
  text-transform: uppercase;
  letter-spacing: 0.5px;
  z-index: 1;
}

.search-select:focus + .floating-label,
.search-select:not([value=""]) + .floating-label {
  top: -8px;
  font-size: 10px;
  color: #49454F;
  background: white;
  font-weight: 700;
  box-shadow: 0 0 0 3px white;
}

.search-box {
  display: flex;
  max-width: 400px;
  position: relative;
  margin-left: 45%;
}

.search-input {
  flex: 1;
  padding: 14px 35px;
  padding-right: 30px;
  /* 為右側按鈕留出空間 */
  border: 2px solid #e1e8ed;
  border-radius: 8px;
  font-size: 15px;
  outline: none;
  transition: all 0.3s ease;
  background: #f8f9fa;
}

.search-input:focus {
  border-color: #667eea;
  background: white;
  box-shadow: 0 0 0 4px rgba(102, 126, 234, 0.1);
}

.search-btn-inside {
  position: absolute;
  right: 8px;
  top: 50%;
  transform: translateY(-50%);
  width: 36px;
  height: 36px;
  color: #323232;
  border: none;
  border-radius: 50%;
  cursor: pointer;
  font-size: 14px;
  font-weight: 500;
  transition: all 0.3s ease;
  display: flex;
  align-items: center;
  justify-content: center;
}

.search-btn-inside:hover {
  background: #5a6fd8;
  transform: translateY(-50%) scale(1.1);
  box-shadow: 0 4px 12px rgba(102, 126, 234, 0.4);
}

.add-btn {
  padding: 12px 20px;
  margin-right: 0;
  background: #28a745;
  color: white;
  border: none;
  border-radius: 6px;
  cursor: pointer;
  font-size: 14px;
  font-weight: 500;
  transition: all 0.3s ease;
  box-shadow: none;
  display: flex;
  align-items: center;
  gap: 8px;
  white-space: nowrap;
}

.add-btn:hover:not(:disabled) {
  transform: translateY(-2px);
  box-shadow: 0 6px 20px rgba(40, 167, 69, 0.4);
}

.add-btn:disabled {
  opacity: 0.6;
  cursor: not-allowed;
}

.add-btn i {
  margin-right: 8px;
}

/* 表格標題區域樣式 - 完全獨立 */
.table-title-section {
  background: #f8f9fa;
  border-radius: 12px;
  margin-bottom: 10px;
  overflow: hidden;
  padding: 0;
  width: 100%;
}

.table-title-header {
  display: grid;
  grid-template-columns:0.8fr 1.5fr 1fr 0.5fr 0.5fr 0.5fr 0.5fr 0.3fr;
  gap: 0;
  padding: 0;
  width: 100%;
  height: 50px;
}

.title-cell {
  padding: 0 20px;
  text-align: left;
  font-weight: 600;
  color: #707070;
  font-size: 16px;
  background: #F9F9F9;
  display: flex;
  align-items: center;
}

.title-cell:last-child {
  border-right: none;
}

/* 表格內容區域樣式 - 完全獨立 */
.table-data-section {
  background: white;
  border-radius: 12px;
  margin-bottom: 24px;
  margin-left: 0;
  margin-right: 0;
  border: 1px solid #dee2e6;
  overflow: hidden;
}

.data-row {
  display: grid;
  grid-template-columns: 0.8fr 1.5fr 1fr 0.5fr 0.5fr 0.5fr 0.5fr 0.3fr;
  gap: 0;
  padding: 0;
  align-items: center;
  background: white;
  transition: background-color 0.2s ease;
  width: 100%;
  border-bottom: 1px solid #E6E6E6;
}

.data-row:hover {
  background: rgba(248, 249, 250, 0.8) !important;
}

.data-row:nth-child(even) {
  background: rgba(248, 249, 250, 0.3);
}

.data-row:nth-child(even):hover {
  background: rgba(248, 249, 250, 0.8) !important;
}

.data-row:last-child {
  border-bottom: none;
}

/* 表格單元格樣式 */
.data-cell {
  padding: 16px 20px;
  vertical-align: middle;
  color: #2c3e50;
  font-weight: 400;
  display: flex;
  align-items: center;
  min-height: 60px;
  font-size: 14px;
}

.data-cell:last-child {
  border-right: none;
}

/* 特殊欄位樣式 */
.demand-id {
  font-weight: 600;
  color: #667eea;
  font-size: 14px;
}

.demand-title {
  font-weight: 600;
  color: #2c3e50;
}

.demand-description {
  margin-top: 4px;
  max-width: 100%;
}

.description-text {
  cursor: help;
  color: #6c757d;
  font-size: 12px;
  font-weight: 400;
}

.person-info {
  display: flex;
  flex-direction: column;
  gap: 2px;
}

.person-name {
  font-weight: 600;
  color: #2c3e50;
}

.person-contact {
  font-size: 12px;
  color: #6c757d;
}

.items-count-badge {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
  padding: 6px 12px;
  border-radius: 20px;
  font-size: 12px;
  font-weight: 600;
  display: inline-block;
  text-align: center;
  min-width: 55px;
}

.progress-container {
  display: flex;
  flex-direction: column;
  gap: 6px;
  align-items: center;
}

.progress-bar {
  width: 200px;
  height: 12px;
  background: #e9ecef;
  border-radius: 4px;
  overflow: hidden;
  position: relative;
}

.progress-fill {
  height: 100%;
  background: linear-gradient(135deg, #28a745 0%, #20c997 100%);
  border-radius: 4px;
  transition: width 0.3s ease;
}

.progress-text {
  font-size: 11px;
  font-weight: 600;
  color: #28a745;
}

.validity-info {
  display: flex;
  flex-direction: column;
  gap: 2px;
  align-items: center;
  font-size: 12px;
}

.start-date, .end-date {
  color: #6c757d;
  font-weight: 500;
}

.date-separator {
  color: #bdc3c7;
  font-size: 10px;
}

.status-text {
  padding: 6px 12px;
  border-radius: 20px;
  font-size: 12px;
  font-weight: 600;
  text-transform: uppercase;
  letter-spacing: 0.5px;
}

.status-active {
  color: #30A858; background-color: #F0FFF5; padding: 5px 10px; border-radius: 5px;
}

.status-inactive {
  color: #D9272A; background-color: #FFF0F0; padding: 5px 10px; border-radius: 5px;
}

.user-badge {
  background: linear-gradient(135deg, #6c757d 0%, #495057 100%);
  color: white;
  padding: 6px 12px;
  border-radius: 15px;
  font-size: 12px;
  font-weight: 500;
}

/* 操作按鈕樣式 */
.actions {
  display: flex;
  gap: 8px;
  justify-content: start;
}

.action-btn {
  width: 32px;
  height: 32px;
  border: none;
  border-radius: 4px;
  cursor: pointer;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: all 0.3s ease;
  font-size: 14px;
  box-shadow: none;
}

.action-btn:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 15px rgba(0, 0, 0, 0.25);
}

/* 下拉選單樣式 */
.dropdown-menu {
  position: relative;
  display: inline-block;
}

.more-btn {
  background: #6c757d;
  color: white;
}

.more-btn:hover {
  background: linear-gradient(135deg, #5a6268 0%, #495057 100%);
}

.dropdown-content {
  position: absolute;
  right: 0;
  top: 100%;
  background: white;
  min-width: 120px;
  box-shadow: 0 8px 25px rgba(0, 0, 0, 0.15);
  border-radius: 8px;
  padding: 8px 0;
  z-index: 1000;
  border: 1px solid #e9ecef;
  animation: slideDown 0.2s ease-out;
}

.dropdown-item {
  display: flex;
  align-items: center;
  gap: 8px;
  width: 100%;
  padding: 10px 16px;
  border: none;
  background: transparent;
  color: #2c3e50;
  font-size: 14px;
  font-weight: 500;
  cursor: pointer;
  transition: all 0.2s ease;
  text-align: left;
}

.dropdown-item:hover {
  background: #f8f9fa;
  color: #667eea;
}

.dropdown-item.edit-item:hover {
  background: rgba(23, 162, 184, 0.1);
  color: #17a2b8;
}

.dropdown-item.delete-item:hover {
  background: rgba(220, 53, 69, 0.1);
  color: #dc3545;
}

.dropdown-item i {
  font-size: 12px;
  width: 16px;
  text-align: center;
}

/* 下拉選單動畫 */
@keyframes slideDown {
  from {
    opacity: 0;
    transform: translateY(-10px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

/* 載入狀態 */
.loading-data {
  grid-column: 1 / -1;
  height: 200px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: white;
}

.loading-message {
  text-align: center;
  color: #7f8c8d;
}

.loading-content {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 15px;
}

.spinner {
  width: 40px;
  height: 40px;
  border: 4px solid #f3f3f3;
  border-top: 4px solid #667eea;
  border-radius: 50%;
  animation: spin 1s linear infinite;
}

@keyframes spin {
  0% { transform: rotate(0deg); }
  100% { transform: rotate(360deg); }
}

/* 空資料樣式 */
.empty-data {
  grid-column: 1 / -1;
  height: 200px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: white;
}

.empty-message {
  text-align: center;
  color: #7f8c8d;
}

.empty-content {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 16px;
}

.empty-content i {
  font-size: 64px;
  color: #bdc3c7;
  opacity: 0.6;
}

.empty-content p {
  margin: 0;
  font-size: 18px;
  font-weight: 500;
  color: #95a5a6;
}

.empty-add-btn {
  padding: 10px 20px;
  background: #667eea;
  border: none;
  border-radius: 20px;
  color: white;
  font-weight: 500;
  cursor: pointer;
  transition: all 0.3s ease;
}

.empty-add-btn:hover:not(:disabled) {
  transform: translateY(-2px);
  box-shadow: 0 5px 15px rgba(102, 126, 234, 0.4);
}

.empty-add-btn:disabled {
  opacity: 0.6;
  cursor: not-allowed;
}

/* 分頁樣式 */
.pagination-container {
  display: flex;
  justify-content: space-between;
  align-items: center;
  background: white;
  padding: 20px 30px;
  border-radius: 12px;
  box-shadow: 0 2px 10px rgba(0, 0, 0, 0.1);
  margin-left: 0;
  margin-right: 0;
}

.pagination-info {
  color: #7f8c8d;
  font-size: 14px;
  font-weight: 500;
}

/* 響應式搜尋區域 */
@media (max-width: 1200px) {
  .search-section {
    flex-direction: column;
    align-items: stretch;
    gap: 15px;
  }
  
  .search-filters {
    justify-content: center;
  }
  
  .filter-group {
    min-width: 160px;
  }
}

@media (max-width: 768px) {
  .demand-management {
    padding: 0;
  }

  .page-header {
    padding: 20px;
    margin-bottom: 20px;
  }

  .page-header h1 {
    font-size: 1.8rem;
  }

  .search-filters {
    flex-direction: column;
    gap: 12px;
  }
  
  .filter-group {
    min-width: 100%;
  }
  
  .search-select {
    padding: 12px 16px 8px 16px;
    font-size: 13px;
  }
  
  .floating-label {
    font-size: 10px;
    top: 5px;
    left: 16px;
  }
  
  .search-select:focus + .floating-label,
  .search-select:not([value=""]) + .floating-label {
    top: -6px;
    font-size: 9px;
  }
  
  .search-box {
    max-width: 100%;
  }
  
  .search-input {
    padding: 12px 30px 12px 16px;
    font-size: 14px;
  }

  .pagination-container {
    flex-direction: column;
    gap: 16px;
    text-align: center;
    padding: 20px;
    margin-left: 0;
    margin-right: 0;
  }

  .table-title-section {
    margin-left: 0;
    margin-right: 0;
    width: 100%;
  }

  .table-data-section {
    margin-left: 0;
    margin-right: 0;
    width: 100%;
  }

  .table-title-header {
    grid-template-columns: 1fr 1fr 1fr 1fr 1fr 1fr 1fr 1fr;
    width: 100%;
  }

  .data-row {
    grid-template-columns: 1fr 1fr 1fr 1fr 1fr 1fr 1fr 1fr;
    width: 100%;
  }

  .title-cell {
    padding: 12px 8px;
    font-size: 12px;
  }

  .data-cell {
    padding: 12px 8px;
    font-size: 12px;
  }

  .actions {
    flex-direction: column;
    gap: 4px;
  }

  .action-btn {
    width: 28px;
    height: 28px;
  }
  
  .dropdown-content {
    right: auto;
    left: 0;
    min-width: 100px;
  }
  
  .dropdown-item {
    padding: 8px 12px;
    font-size: 13px;
  }
}

@media (max-width: 480px) {
  .page-header h1 {
    font-size: 1.5rem;
  }

  .page-header p {
    font-size: 14px;
  }

  .search-box input,
  .search-btn-inside,
  .add-btn {
    padding: 10px 14px;
    font-size: 13px;
  }

  .search-section,
  .table-title-section,
  .table-data-section,
  .pagination-container {
    margin-left: 0;
    margin-right: 0;
    width: 100%;
  }

  .table-title-section {
    grid-template-columns: 1fr;
    display: none;
    /* 在小螢幕上隱藏標題 */
    width: 100%;
  }

  .table-data-section {
    grid-template-columns: 1fr;
    width: 100%;
  }

  .data-row {
    grid-template-columns: 1fr;
    border: 1px solid #e9ecef;
    border-radius: 8px;
    margin-bottom: 12px;
    padding: 16px;
    width: 100%;
  }

  .data-cell {
    padding: 8px 0;
    min-height: auto;
  }

  .actions {
    justify-content: center;
    flex-direction: row;
  }
}

/* 動畫效果 */
@keyframes fadeInUp {
  from {
    opacity: 0;
    transform: translateY(30px);
  }

  to {
    opacity: 1;
    transform: translateY(0);
  }
}

.table-title-section {
  animation: fadeInUp 0.4s ease-out;
}

.table-data-section {
  animation: fadeInUp 0.6s ease-out;
}

.page-header {
  animation: fadeInUp 0.4s ease-out;
}

.pagination-container {
  animation: fadeInUp 0.7s ease-out;
}

/* 滾動條樣式 */
.table-data-section::-webkit-scrollbar {
  width: 8px;
}

.table-data-section::-webkit-scrollbar-track {
  background: #f1f1f1;
  border-radius: 4px;
}

.table-data-section::-webkit-scrollbar-thumb {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border-radius: 4px;
}

.table-data-section::-webkit-scrollbar-thumb:hover {
  background: linear-gradient(135deg, #5a6fd8 0%, #6a4190 100%);
}

/* 載入動畫 */
@keyframes pulse {
  0%,
  100% {
    opacity: 1;
  }

  50% {
    opacity: 0.5;
  }
}

.loading {
  animation: pulse 1.5s ease-in-out infinite;
}

/* 文字選擇樣式 */
.table-data-section ::selection {
  background: rgba(102, 126, 234, 0.3);
  color: #2c3e50;
}

/* 焦點樣式 */
.table-data-section th:focus,
.table-data-section td:focus {
  outline: 2px solid #667eea;
  outline-offset: 2px;
}

/* 表格邊框樣式 */
.table-data-section {
  border: 1px solid rgba(102, 126, 234, 0.1);
}

.table-title-section thead th:first-child {
  border-top-left-radius: 12px;
}

.table-title-section thead th:last-child {
  border-top-right-radius: 12px;
}

/* 按鈕群組樣式 */
.btn-group {
  display: flex;
  gap: 8px;
  flex-wrap: wrap;
}

/* 工具提示樣式 */
.tooltip {
  position: relative;
  cursor: help;
}

.tooltip:hover::after {
  content: attr(data-tooltip);
  position: absolute;
  bottom: 100%;
  left: 50%;
  transform: translateX(-50%);
  background: rgba(0, 0, 0, 0.8);
  color: white;
  padding: 8px 12px;
  border-radius: 6px;
  font-size: 12px;
  white-space: nowrap;
  z-index: 1000;
  margin-bottom: 8px;
}

.tooltip:hover::before {
  content: '';
  position: absolute;
  bottom: 100%;
  left: 50%;
  transform: translateX(-50%);
  border: 4px solid transparent;
  border-top-color: rgba(0, 0, 0, 0.8);
  margin-bottom: 4px;
}
</style>