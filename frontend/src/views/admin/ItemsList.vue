<template>
  <div class="items-management">
    <!-- 頁面標題 -->
    <div class="page-header">
      <!-- 搜尋和新增區域 -->
      <div class="search-section">
        <!-- 搜尋過濾器 -->
        <div class="search-filters">
          <!-- 類別搜尋下拉選單 -->
          <div class="filter-group">
            <div class="floating-label-container">
              <select 
                id="searchCategory" 
                v-model="searchFilters.category_id"
                @change="onSearchChange"
                class="search-select"
              >
                <option value="">全部</option>
                <option v-for="category in categories" :key="category.id" :value="category.id">
                  {{ category.name }}
                </option>
              </select>
              <label for="searchCategory" class="floating-label">類別</label>
            </div>
          </div>
          
          <!-- 狀態搜尋下拉選單 -->
          <div class="filter-group">
            <div class="floating-label-container">
              <select 
                id="searchStatus" 
                v-model="searchFilters.status"
                @change="onSearchChange"
                class="search-select"
              >
                <option value="">全部</option>
                <option value="true">啟用</option>
                <option value="false">停用</option>
              </select>
              <label for="searchStatus" class="floating-label">狀態</label>
            </div>
          </div>
        </div>
        
        <div class="search-box">
          <input type="text" class="search-input" v-model="searchQuery" placeholder="搜尋物資名稱..."
            @keyup.enter="searchItems">
          <button class="search-btn-inside" @click="searchItems">
            <i class="fas fa-search"></i>
          </button>
        </div>
        <!-- 新增按鈕 -->
        <button class="add-btn" @click="openAddItemModal('insert')">
          <i class="fas fa-plus"></i> 新增物資
        </button>
      </div>

      <!-- 表格區域 -->
      <!-- 獨立的表格標題 -->
      <div class="table-title-section">
        <div class="table-title-header">
          <div class="title-cell">名稱</div>
          <div class="title-cell">類別</div>
          <div class="title-cell">說明</div>
          <div class="title-cell">單位</div>
          <div class="title-cell">狀態</div>
          <div class="title-cell">建立時間</div>
          <div class="title-cell">操作</div>
        </div>
      </div>

      <!-- 獨立的表格內容 -->
      <div class="table-data-section">
        <div v-for="item in items" :key="item.id" class="data-row">
          <div class="data-cell item-name">
            <div class="item-info">
              <img :src="getImageSrc(item)" alt="物資圖片" class="item-image" @error="handleImageError">
              <span>{{ item.name }}</span>
            </div>
          </div>
          <div class="data-cell item-category">{{ item.category_name }}</div>
          <div class="data-cell item-description">{{ item.description }}</div>
          <div class="data-cell item-quantity">{{ item.unit }}</div>
          <div class="data-cell item-status" v-html="getStatusText(item.status)"></div>
          <div class="data-cell item-time">{{ item.createdAt }}</div>
          <div class="data-cell actions">
            <button class="action-btn view-btn" @click="handleView(item.id)" title="查看">
              <i class="fas fa-eye"></i>
            </button>
            <div class="dropdown-menu">
              <button class="action-btn more-btn" @click="toggleDropdown(item.id)" title="更多選項">
                <i class="fas fa-ellipsis-h"></i>
              </button>
              <div class="dropdown-content" v-show="activeDropdown === item.id">
                <button class="dropdown-item edit-item" @click="handleEditClick(item.id)">
                  <i class="fas fa-edit"></i> 編輯
                </button>
                <button class="dropdown-item delete-item" @click="handleDeleteClick(item)">
                  <i class="fas fa-trash"></i> 刪除
                </button>
              </div>
            </div>
          </div>
        </div>

        <!-- 空資料狀態 -->
        <div v-if="items.length === 0" class="empty-data">
          <div class="empty-message">
            <div class="empty-content">
              <i class="fas fa-inbox"></i>
              <p>暫無資料</p>
            </div>
          </div>
        </div>
      </div>
    </div>

  </div>

  <!-- 分頁區域 -->
  <!-- <div class="pagination-container" v-if="totalPages > 1">
      <div class="pagination-info">
        顯示第 {{ (currentPage - 1) * pageSize + 1 }} - {{ Math.min(currentPage * pageSize, totalItems) }} 筆，
        共 {{ totalItems }} 筆資料
      </div>
      
      <div class="pagination-controls">
        <button 
          class="pagination-btn" 
          :disabled="currentPage === 1"
          @click="changePage(currentPage - 1)"
        >
          <i class="fas fa-chevron-left"></i>
        </button>
        
        <button 
          v-for="page in visiblePages" 
          :key="page"
          class="pagination-btn"
          :class="{ active: page === currentPage }"
          @click="changePage(page)"
        >
          {{ page }}
        </button>
        
        <button 
          class="pagination-btn" 
          :disabled="currentPage === totalPages"
          @click="changePage(currentPage + 1)"
        >
          <i class="fas fa-chevron-right"></i>
        </button>
      </div>
    </div> -->

  <AddItemModal ref="addItemModal" :mode="currentMode" :item="currentItem" @insert="handleItemAdded" @edit="handleEdit"
    :isShowTitle="isShowTitle" :buttonText="buttonText" />
  <ViewItemModal ref="viewItemModal" :item="currentItem" />
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { findAllItems, deleteItem, getCategories } from '@/services/items-api'
import Swal from 'sweetalert2'
import AddItemModal from '@/components/items/AddItemModal.vue'
import ViewItemModal from '@/components/items/ViewItemModal.vue'

// 預設items為空陣列
const items = ref([]);
const searchQuery = ref('');
const isShowTitle = ref('');
const buttonText = ref('');
const error = ref(null);
const addItemModal = ref(null);
const viewItemModal = ref(null);
const currentMode = ref('insert');
const currentItem = ref(null);

// 搜尋過濾器
const searchFilters = ref({
  category_id: "",
  status: ""
});

// 類別資料
const categories = ref([]);

// 下拉選單狀態
const activeDropdown = ref(null);

// 狀態數字轉換為文字
const getStatusText = (status) => {
  const statusNumber = Number(status);
  if (statusNumber === 1) {
    return '<span style="color: #30A858; background-color: #F0FFF5; padding: 5px 10px; border-radius: 5px;">已啟用</span>';
  } else if (statusNumber === 0) {
    return '<span style="color: #D9272A; background-color: #FFF0F0; padding: 5px 10px; border-radius: 5px;">已停用</span>';
  }
}

// 搜尋物資
function searchItems() {
  // TODO: 實作搜尋功能
  console.log('搜尋:', searchQuery.value);
  // 這裡可以實作根據名稱篩選的邏輯
}

// 搜尋變更處理
function onSearchChange() {
  console.log('搜尋條件變更:', searchFilters.value);
  // 這裡可以觸發搜尋事件或過濾資料
  filterItems();
}

// 過濾物資
function filterItems() {
  // TODO: 實作根據過濾器篩選的邏輯
  console.log('過濾條件:', searchFilters.value);
  // 這裡可以實作根據類別和狀態篩選的邏輯
}

// 獲取類別資料
async function fetchCategories() {
  try {
    const response = await getCategories();
    if (response) {
      categories.value = response;
    }
  } catch (error) {
    console.error('獲取類別失敗:', error);
  }
}

// 切換下拉選單
function toggleDropdown(itemId) {
  if (activeDropdown.value === itemId) {
    activeDropdown.value = null;
  } else {
    activeDropdown.value = itemId;
  }
}

// 處理編輯點擊
function handleEditClick(itemId) {
  activeDropdown.value = null; // 關閉下拉選單
  openAddItemModal('edit', itemId);
}

// 處理刪除點擊
function handleDeleteClick(item) {
  activeDropdown.value = null; // 關閉下拉選單
  handleDelete(item);
}

// 點擊外部關閉下拉選單
function closeDropdowns() {
  activeDropdown.value = null;
}

// 讀取畫面時取得所有物資
onMounted(async () => {
  await fetchItems();
  await fetchCategories(); // 在獲取類別資料後再調用
  
  // 添加點擊外部關閉下拉選單的監聽器
  document.addEventListener('click', (event) => {
    if (!event.target.closest('.dropdown-menu')) {
      closeDropdowns();
    }
  });
});

// 取得所有物資，使用findAllItems api
async function fetchItems() {
  try {
    const response = await findAllItems();
    if (response && response.items) {
      items.value = response.items;
      console.log(items.value);
    } else {
      items.value = [];
    }
    setTimeout(() => {
      Swal.close();
    }, 500);
  } catch (e) {
    error.value = e.message;
  }
}

// 新增物資後，重新開啟新增視窗，使用openAddItemModal api
// action: 'insert' 新增，'edit' 編輯
// itemId: 編輯時的物資id
function openAddItemModal(action, itemId = null) {
  if (action === 'insert') {
    currentMode.value = 'insert';
    currentItem.value = null;
    addItemModal.value.openModal();
    isShowTitle.value = '新增物資';
    buttonText.value = '新增';
  } else if (action === 'edit' && itemId) {
    currentMode.value = 'edit';
    const itemToEdit = items.value.find(item => item.id === itemId);
    console.log('點擊編輯', itemToEdit);
    isShowTitle.value = '編輯物資';
    currentItem.value = itemToEdit;
    buttonText.value = '完成編輯';
    addItemModal.value.openModal('edit', itemToEdit);
  }
}

// 新增物資後，重新取得所有物資
function handleItemAdded() {
  fetchItems();
}

// 編輯物資後，重新取得所有物資
function handleEdit(item) {
  fetchItems();
}

// 刪除物資後，重新取得所有物資
async function handleDelete(item) {
  const result = await Swal.fire({
    title: '確定要刪除嗎？',
    icon: 'warning',
    confirmButtonText: '確定',
    cancelButtonText: '取消',
    showCancelButton: true,
  });
  if (result.isConfirmed) {
    const response = await deleteItem(item.item_id);
    if (response && response.success) {
      Swal.fire({
        title: '刪除成功',
        icon: 'success',
      });
    }
  }
}

function handleView(itemId) {
  const itemToEdit = items.value.find(item => item.id === itemId);
  currentItem.value = itemToEdit;
  viewItemModal.value.openModal(itemToEdit);
}

// 處理圖片載入失敗
const handleImageError = (event) => {
  event.target.src = '/src/assets/placeholder.png'; // 設定預設圖片
};

// 根據 item 物件取得圖片來源
const getImageSrc = (item) => {
  if (item.image) {
    return `data:image/webp;base64,${item.image}`;
  }
  return '/src/assets/no_image_logo.png'; // 預設圖片
};
</script>

<style scoped>
.items-management {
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

.add-btn:hover {
  transform: translateY(-2px);
  box-shadow: 0 6px 20px rgba(40, 167, 69, 0.4);
}

.add-btn i {
  margin-right: 8px;
}



/* 表格基本樣式 - 完全穩定 */
.items-table {
  width: 100%;
  border-collapse: collapse;
  font-size: 14px;
  /* 確保表格完全穩定 */
  transform: none !important;
  transition: none !important;
  animation: none !important;
  position: static !important;
  /* 防止任何佈局變化 */
  box-sizing: border-box !important;
  table-layout: fixed !important;
}

/* 表格標題樣式 */
.items-table thead {
  background: #f8f9fa;
  /* 確保標題完全穩定 */
  transform: none !important;
  transition: none !important;
  animation: none !important;
  position: static !important;
  /* 防止任何佈局變化 */
  box-sizing: border-box !important;
}

.items-table thead th {
  background: #f8f9fa;
  padding: 16px 20px;
  text-align: left;
  font-weight: 600;
  color: #2c3e50;
  font-size: 14px;
  text-transform: none;
  letter-spacing: 0;
  white-space: nowrap;
  overflow: visible;
  box-sizing: border-box !important;
  position: static !important;
  border: none;
}

/* 表格內容行樣式 */
.items-table tbody tr {
  background: transparent;
  /* 完全移除所有動態效果 */
  transform: none !important;
  transition: none !important;
  animation: none !important;
  /* 防止任何佈局變化 */
  box-sizing: border-box !important;
  position: static !important;
}

/* 表格內容行懸停效果 - 只改變背景色 */
.items-table tbody tr:hover {
  background: rgba(248, 249, 250, 0.8) !important;
  /* 確保懸停時不會影響佈局 */
  transform: none !important;
  transition: none !important;
  animation: none !important;
}

/* 表格行交替顏色 */
.items-table tbody tr:nth-child(even) {
  background: rgba(248, 249, 250, 0.5);
}

.items-table tbody tr:nth-child(even):hover {
  background: rgba(248, 249, 250, 0.8) !important;
}

/* 表格單元格樣式 */
.items-table td {
  padding: 16px 20px;
  border-bottom: 1px solid #e9ecef;
  vertical-align: middle;
  color: #2c3e50;
  font-weight: 400;
  transform: none !important;
  transition: none !important;
  animation: none !important;
  white-space: nowrap;
  overflow: visible;
  box-sizing: border-box !important;
  position: static !important;
}

/* 表格容器樣式 */
.table-container {
  background: white;
  border-radius: 12px;
  box-shadow: 0 2px 10px rgba(0, 0, 0, 0.1);
  overflow: hidden;
  margin-bottom: 24px;
  margin-left: 0;
  margin-right: 0;
  border: 1px solid #e9ecef;
}

/* 空資料行樣式 */
.empty-data {
  grid-column: 1 / -1;
  height: 200px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: white;
}

.items-table .empty-row {
  height: 200px;
  /* 確保空行不會影響佈局 */
  transform: none !important;
  transition: none !important;
  animation: none !important;
  box-sizing: border-box !important;
  position: static !important;
}

.items-table .empty-row:hover {
  background: none !important;
  transform: none !important;
  box-shadow: none !important;
}

.items-table .empty-row:hover::before {
  display: none !important;
}

/* 分類標籤樣式 */
.category-badge {
  padding: 6px 12px;
  border-radius: 20px;
  font-size: 12px;
  font-weight: 600;
  color: white;
  text-transform: uppercase;
  letter-spacing: 0.5px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.15);
}

.category-clothing {
  background: linear-gradient(135deg, #17a2b8 0%, #20c997 100%);
}

.category-food {
  background: linear-gradient(135deg, #fd7e14 0%, #ffc107 100%);
}

.category-medical {
  background: linear-gradient(135deg, #dc3545 0%, #e83e8c 100%);
}

.category-books {
  background: linear-gradient(135deg, #6f42c1 0%, #9c27b0 100%);
}

.category-default {
  background: linear-gradient(135deg, #6c757d 0%, #495057 100%);
}

/* 狀態標籤樣式 */
.status-badge {
  padding: 6px 12px;
  border-radius: 20px;
  font-size: 12px;
  font-weight: 600;
  text-transform: uppercase;
  letter-spacing: 0.5px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.15);
}

.status-available {
  background: linear-gradient(135deg, #28a745 0%, #20c997 100%);
  color: white;
}

.status-donated {
  background: linear-gradient(135deg, #6c757d 0%, #495057 100%);
  color: white;
}

.status-needed {
  background: linear-gradient(135deg, #ffc107 0%, #fd7e14 100%);
  color: #2c3e50;
}

.status-processing {
  background: linear-gradient(135deg, #007bff 0%, #667eea 100%);
  color: white;
}

.status-default {
  background: linear-gradient(135deg, #6c757d 0%, #495057 100%);
  color: white;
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

.edit-btn {
  background: #17a2b8;
  color: white;
}

.edit-btn:hover {
  background: linear-gradient(135deg, #e0a800 0%, #e67e22 100%);
}

.delete-btn {
  background: #6c757d;
  color: white;
}

.delete-btn:hover {
  background: linear-gradient(135deg, #c82333 0%, #d63384 100%);
}

.view-btn {
  background: #28a745;
  color: white;
}

.view-btn:hover {
  background: linear-gradient(135deg, #138496 0%, #1ea085 100%);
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

/* 空資料樣式 */
.empty-row {
  height: 200px;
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

.pagination-controls {
  display: flex;
  gap: 6px;
}

.pagination-btn {
  padding: 8px 12px;
  border: 1px solid #dee2e6;
  background: white;
  color: #2c3e50;
  cursor: pointer;
  border-radius: 4px;
  transition: all 0.3s ease;
  font-weight: 500;
  min-width: 36px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.pagination-btn:hover:not(:disabled) {
  background: #E74C3C;
  color: white;
  border-color: transparent;
  transform: none;
  box-shadow: none;
}

.pagination-btn.active {
  background: #E74C3C;
  color: white;
  border-color: transparent;
  box-shadow: none;
}

.pagination-btn:disabled {
  opacity: 0.5;
  cursor: not-allowed;
  background: #f8f9fa;
  color: #adb5bd;
}

/* 響應式設計 */
@media (max-width: 768px) {
  .items-management {
    padding: 0;
  }

  .page-header {
    padding: 20px;
    margin-bottom: 20px;
  }

  .page-header h1 {
    font-size: 1.8rem;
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
    grid-template-columns: 1fr 1fr 1fr 1fr 1fr 1fr 1fr;
    width: 100%;
  }

  .data-row {
    grid-template-columns: 1fr 1fr 1fr 1fr 1fr 1fr 1fr;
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

  .item-info {
    flex-direction: column;
    text-align: center;
    gap: 8px;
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

/* 狀態文字樣式 */
.status-text {
  font-weight: 600;
  padding: 4px 8px;
  border-radius: 12px;
  font-size: 12px;
  text-transform: uppercase;
  letter-spacing: 0.5px;
}

.status-enabled {
  background: linear-gradient(135deg, #28a745 0%, #20c997 100%);
  color: white;
}

.status-disabled {
  background: linear-gradient(135deg, #dc3545 0%, #e83e8c 100%);
  color: white;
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
  grid-template-columns: 1.2fr 0.5fr 2.8fr 0.5fr 0.5fr 1fr 0.5fr;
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
}

@media (max-width: 480px) {
  .search-section {
    padding: 20px 15px;
  }
  
  .search-filters {
    gap: 10px;
  }
  
  .search-select {
    padding: 10px 14px 6px 14px;
    font-size: 12px;
  }
  
  .floating-label {
    font-size: 9px;
    top: 4px;
    left: 14px;
  }
  
  .search-select:focus + .floating-label,
  .search-select:not([value=""]) + .floating-label {
    top: -5px;
    font-size: 8px;
  }
}

.data-row {
  display: grid;
  grid-template-columns: 1.2fr 0.5fr 2.8fr 0.5fr 0.5fr 1fr 0.5fr;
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

/* 圖片樣式 */
.item-info {
  display: flex;
  align-items: center;
  gap: 12px;
}

.item-image {
  width: 65px;
  height: 40px;
  border-radius: 8px;
  object-fit: cover;
  border: 2px solid #e9ecef;
  background: #f8f9fa;
}

.item-image:hover {
  border-color: #667eea;
  transform: scale(1.05);
  transition: all 0.2s ease;
}
</style>