<template>
  <div class="coupon-management">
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
                  <option value="inactive">未啟用</option>
                  <option value="expired">已過期</option>
                </select>
                <label for="searchStatus" class="floating-label">狀態</label>
              </div>
            </div>
          </div>

          <div class="search-box">
            <input type="text" class="search-input" v-model="searchQuery" placeholder="搜尋優惠券名稱或內容..."
              @keyup.enter="onSearchChange">
            <button class="search-btn-inside" @click="onSearchChange">
              <i class="fas fa-search"></i>
            </button>
          </div>
          
          <div class="action-buttons">
            <!-- 手動派發按鈕 -->
            <button class="distribute-btn" @click="openDistributionModal">
              <i class="fas fa-gift"></i> 手動派發
            </button>
            <!-- 新增按鈕 -->
            <button class="add-btn" @click="switchToForm('insert')">
              <i class="fas fa-plus"></i> 新增優惠券
            </button>
          </div>
        </div>

        <!-- 表格區域 -->
        <!-- 獨立的表格標題 -->
        <div class="table-title-section">
          <div class="table-title-header">
            <div class="title-cell">標題</div>
            <div class="title-cell">內容</div>
            <div class="title-cell">使用地點</div>
            <div class="title-cell">注意事項</div>
            <div class="title-cell">等級</div>
            <div class="title-cell">圖片</div>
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
          
          <!-- 優惠券資料 -->
          <div v-else-if="filteredCoupons.length > 0" 
              v-for="coupon in filteredCoupons" 
              :key="coupon.levelId" 
              class="data-row">
            <div class="data-cell coupon-title">
              <strong>{{ coupon.name }}</strong>
            </div>
            <div class="data-cell coupon-content">
              <span>{{ coupon.content }}</span>
            </div>
            <div class="data-cell coupon-location">
              <span>{{ coupon.location || 'N/A' }}</span>
            </div>
            <div class="data-cell coupon-notes">
              <span>{{ coupon.notes || 'N/A' }}</span>
            </div>
            <div class="data-cell coupon-level">
              <span>{{ coupon.lv }}</span>
            </div>
            <div class="data-cell coupon-image">
              <img :src="coupon.photo ? `data:${coupon.photoType};base64,${coupon.photo}` : noImage" alt="Coupon Image" class="coupon-photo">
            </div>
            <div class="data-cell coupon-status">
                <span :class="getCouponStatus(coupon).class">
                  {{ getCouponStatus(coupon).text }}
                </span>
            </div>
            <div class="data-cell coupon-validity">
              <div class="validity-info">
                <div class="start-date">{{ formatDate(coupon.createdAt) }}</div>
                <div class="date-separator">~</div>
                <div class="end-date">{{ formatDate(coupon.expiryAt) }}</div>
              </div>
            </div>
            
            <div class="data-cell actions">
              <div class="dropdown-menu">
                <button class="action-btn more-btn" @click="toggleDropdown(coupon.couponId)" title="更多選項">
                  <i class="fas fa-ellipsis-h"></i>
                </button>
                <div class="dropdown-content" v-show="activeDropdown === coupon.couponId">
                  <button class="dropdown-item edit-item" @click="switchToForm('edit', coupon)">
                    <i class="fas fa-edit"></i> 編輯
                  </button>
                  <button class="dropdown-item delete-item" @click="deleteCouponById(coupon)">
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
                <p>暫無優惠券資料</p>
                <button class="empty-add-btn"  @click="switchToForm('insert')">
                  新增第一個優惠券
                </button>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>

    <!-- 新增優惠券表單 -->
    <AddCouponForm
      v-if="currentView === 'add'"
      @success="handleAddSuccess"
      @cancel="handleAddCancel"
    />

    <!-- 編輯優惠券 Modal -->
    <UpdateCouponModal
      v-if="isEditModalVisible"
      :coupon="selectedCoupon"
      @close="closeEditModal"
      @update="handleUpdateCoupon"
    />
  </div>
</template>
  
<script setup>
import { ref, onMounted, computed } from 'vue';
import Swal from 'sweetalert2';
import { findAllCoupon, deleteCoupon, updateCoupon ,createCoupon } from '@/services/coupon-api';
import { createCouponDetail } from '@/services/couponDetail-api';
import noImage from '@/assets/no_image_logo.png';
import UpdateCouponModal from '@/components/coupon/UpdateCouponModal.vue';
import AddCouponForm from '@/components/coupon/AddCouponForm.vue'; // Import AddCouponForm


const coupons = ref([]);
const loading = ref(false);
const searchQuery = ref('');
const searchFilters = ref({ status: 'all' });
const activeDropdown = ref(null);
const currentView = ref('list'); // 'list' or 'add'
const isEditModalVisible = ref(false);
const selectedCoupon = ref(null);


const fetchAllCoupon = async () => {
  loading.value = true;
  try {
    const response = await findAllCoupon();
    console.log(response);
    if (response && response.list && Array.isArray(response.list)) {
      coupons.value = response.list;
    } else {
      coupons.value = [];
    }
  } catch (error) {
    console.error('取得優惠券列表失敗:', error);
    Swal.fire('錯誤', '取得優惠券列表失敗', 'error');
  } finally {
    loading.value = false;
  }
};

const getCouponStatus = (coupon) => {
  switch (coupon.type) {
    case 0:
      return { text: '未啟用', class: 'status-text status-inactive', key: 'inactive' };
    case 1:
      return { text: '啟用', class: 'status-text status-active', key: 'active' };
    case 2:
      return { text: '已過期', class: 'status-text status-inactive', key: 'expired' };
    default:
      return { text: '未知', class: 'status-text', key: 'unknown' };
  }
};

const onSearchChange = () => {
  // Search logic can be implemented here if needed, currently handled by computed property
};

const filteredCoupons = computed(() => {
  if (!coupons.value) return [];
  return coupons.value.filter(coupon => {
    const query = searchQuery.value.toLowerCase();
    
    const textMatch = !query ||
      (coupon.name && coupon.name.toLowerCase().includes(query)) ||
      (coupon.content && coupon.content.toLowerCase().includes(query));

    const statusKey = getCouponStatus(coupon).key;
    const statusMatch = searchFilters.value.status === 'all' || searchFilters.value.status === statusKey;
      
    return textMatch && statusMatch;
  });
});

const deleteCouponById = async (coupon) => {
  const result = await Swal.fire({
    title: '確認刪除',
    text: `確定要刪除「${coupon.name}」嗎？此操作無法復原。`,
    icon: 'warning',
    showCancelButton: true,
    confirmButtonColor: '#d33',
    cancelButtonColor: '#3085d6',
    confirmButtonText: '確定刪除',
    cancelButtonText: '取消'
  });

  if (result.isConfirmed) {
    try {
      await deleteCoupon(coupon.couponId); 
      coupons.value = coupons.value.filter(c => c.couponId !== coupon.couponId);
      Swal.fire('成功', '優惠券已刪除', 'success');
    } catch (error) {
      console.error('刪除優惠券失敗:', error);
      Swal.fire('錯誤', '刪除優惠券失敗', 'error');
    }
  }
};

const switchToForm = (action, coupon = null) => {
  if (action === 'edit') {
    selectedCoupon.value = coupon;
    isEditModalVisible.value = true;
  } else if (action === 'insert') {
    currentView.value = 'add'; // Switch to add form view
  }
};

const closeEditModal = () => {
  isEditModalVisible.value = false;
  selectedCoupon.value = null;
};

const handleUpdateCoupon = async ({ id, formData }) => {
  try {
    await updateCoupon(id, formData);
    Swal.fire('成功', '優惠券已更新', 'success');
    await fetchAllCoupon(); // Refresh the list
    closeEditModal();
  } catch (error) {
    console.error('更新優惠券失敗:', error);
    Swal.fire('錯誤', '更新優惠券失敗', 'error');
  }
};

const handleAddSuccess = () => {
  currentView.value = 'list'; 
  fetchAllCoupon(); 
};

const handleAddCancel = () => {
  currentView.value = 'list'; 
};

const openDistributionModal = async () => {
  const result = await Swal.fire({
    title: '提示',
    text: '執行手動派發每月優惠券嗎？',
    icon: 'info',
    showCancelButton: true,
    confirmButtonColor: '#3085d6',
    cancelButtonColor: '#d33',
    confirmButtonText: '確定派發',
    cancelButtonText: '取消'
  });

  if (result.isConfirmed) {
    try {
      await createCouponDetail();      
      Swal.fire('成功', '派發成功！', 'success');
    } catch (error) {
      console.error('派發失敗:', error);
      Swal.fire('錯誤', '派發失敗，請查看主控台以獲取更多資訊。', 'error');
    }
  }
};

const toggleDropdown = (id) => {
  activeDropdown.value = activeDropdown.value === id ? null : id;
};

const formatDate = (dateString) => {
  if (!dateString) return 'N/A';
  return new Date(dateString).toLocaleDateString('zh-TW');
};


onMounted(() => {
  fetchAllCoupon();
});
</script>
  
<style scoped>
.coupon-management {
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

.search-section {
  margin-bottom: 20px;
  display: flex;
  justify-content: space-between;
  align-items: center;
  background: white;
  border-radius: 12px;
  gap: 20px;
}

.search-filters {
  display: flex;
  gap: 15px;
  align-items: flex-end;
}

.filter-group {
  min-width: 180px;
}

.floating-label-container {
  position: relative;
  width: 100%;
}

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
  margin-left: auto;
}

.search-input {
  flex: 1;
  padding: 14px 35px;
  padding-right: 30px;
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

.action-buttons {
  display: flex;
  gap: 10px;
}

.distribute-btn {
  padding: 12px 20px;
  background: #667eea;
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

.distribute-btn:hover:not(:disabled) {
  transform: translateY(-2px);
  box-shadow: 0 6px 20px rgba(102, 126, 234, 0.4);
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
  grid-template-columns: 1fr 1.5fr 1.2fr 1.5fr 0.5fr 0.8fr 0.8fr 1.5fr 0.5fr;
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

.table-data-section {
  background: white;
  border-radius: 12px;
  margin-bottom: 24px;
  border: 1px solid #dee2e6;
  overflow: hidden;
}

.data-row {
  display: grid;
  grid-template-columns: 1fr 1.5fr 1.2fr 1.5fr 0.5fr 0.8fr 0.8fr 1.5fr 0.5fr;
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

.data-row:last-child {
  border-bottom: none;
}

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

.coupon-photo {
  width: 40px;
  height: 40px;
  object-fit: cover;
  border-radius: 4px;
}

.coupon-title {
  font-weight: 600;
  color: #2c3e50;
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

.loading-data, .empty-data {
  grid-column: 1 / -1;
  height: 200px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: white;
}

.loading-message, .empty-message {
  text-align: center;
  color: #7f8c8d;
}

.loading-content, .empty-content {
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

.page-header, .table-title-section, .table-data-section {
  animation: fadeInUp 0.5s ease-out;
}
</style>
