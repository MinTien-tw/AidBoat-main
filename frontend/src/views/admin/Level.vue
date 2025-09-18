<template>
  <div class="level-management">
    <AddLevelModel
      :show="isModalVisible"
      @close="isModalVisible = false"
      @add-success="handleAdditionSuccess"
    />
    <UpdateLevelIconModal
      :show="isIconModalVisible"
      :level="selectedLevel"
      @close="isIconModalVisible = false"
      @icon-updated="handleIconUpdateSuccess"
    />
    <!-- 頁面標題 -->
    <div class="page-header">
      <!-- 搜尋和新增區域 -->
      <div class="search-section">
        <div class="search-box">
          <!-- 搜尋功能未來可擴充 -->
        </div>
        <!-- 新增按鈕 -->
        <button class="add-btn" @click="openAddLevelModal">
          <i class="fas fa-plus"></i> 新增等級
        </button>
      </div>

      <!-- 表格區域 -->
      <div class="table-title-section">
        <div class="table-title-header">
          <div class="title-cell icon-column">圖示</div>
          <div class="title-cell lv-column">等級</div>
          <div class="title-cell name-column">名稱</div>
          <div class="title-cell content-column">描述</div>
          <div class="title-cell reviewCount-column">達成條件(審核數)</div>
          <div class="title-cell">操作</div>
        </div>
      </div>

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

        <!-- 等級資料 -->
        <div v-else-if="allLevel.length > 0" v-for="level in allLevel" :key="level.id" class="data-row">
          <!-- Icon -->
          <div class="data-cell icon-column">
            <img 
              :src="level.icon ? `data:${level.iconType};base64,${level.icon}` : noImage" 
              class="level-icon"
              :class="{ 'clickable-icon': editingLevelId !== level.id }"
              @click="editingLevelId !== level.id ? openIconModal(level) : null"
              :title="editingLevelId !== level.id ? '點擊以更新圖示' : '請先完成或取消編輯'"
            />
          </div>
          <!-- LV -->
          <div class="data-cell lv-column">
            <template v-if="editingLevelId === level.id">
              <input type="number" v-model.number="editingLevelData.lv" class="inline-edit-input">
            </template>
            <template v-else>
              <strong>LV {{ level.lv }}</strong>
            </template>
          </div>
          <!-- Name -->
          <div class="data-cell name-column">
            <template v-if="editingLevelId === level.id">
              <input type="text" v-model="editingLevelData.name" class="inline-edit-input">
            </template>
            <template v-else>
              <strong>{{ level.name }}</strong>
            </template>
          </div>
          <!-- Content -->
          <div class="data-cell content-column">
            <template v-if="editingLevelId === level.id">
              <textarea v-model="editingLevelData.content" class="inline-edit-input"></textarea>
            </template>
            <template v-else>
              {{ level.content }}
            </template>
          </div>
          <!-- Review Count -->
          <div class="data-cell reviewCount-column">
            <template v-if="editingLevelId === level.id">
              <input type="number" v-model.number="editingLevelData.reviewCount" class="inline-edit-input">
            </template>
            <template v-else>
              {{ level.reviewCount }} 筆
            </template>
          </div>
          <!-- Actions -->
          <div class="data-cell actions">
            <template v-if="editingLevelId === level.id">
              <button class="action-btn save-btn" @click="saveEdit(level.id)" title="儲存">
                <i class="fas fa-save"></i>
              </button>
              <button class="action-btn cancel-btn" @click="cancelEdit" title="取消">
                <i class="fas fa-times"></i>
              </button>
            </template>
            <template v-else>
              <button class="action-btn edit-btn" @click="startEdit(level)" title="編輯">
                <i class="fas fa-edit"></i>
              </button>
              <button class="action-btn delete-btn" @click="confirmDelete(level)" title="刪除">
                <i class="fas fa-trash"></i>
              </button>
            </template>
          </div>
        </div>

        <!-- 空資料狀態 -->
        <div v-else class="empty-data">
          <div class="empty-message">
            <div class="empty-content">
              <i class="fas fa-inbox"></i>
              <p>暫無等級資料</p>
              <button class="empty-add-btn" @click="openAddLevelModal">
                新增第一個等級
              </button>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { onMounted, ref } from 'vue';
import { adminFindAllLevel, deleteLevel, updateLevel } from '@/services/level-api';
import Swal from 'sweetalert2';
import noImage from '@/assets/no_image_logo.png';
import AddLevelModel from '@/components/level/AddLevelModel.vue';
import UpdateLevelIconModal from '@/components/level/UpdateLevelIconModal.vue';

const allLevel = ref([]);
const loading = ref(false);
const error = ref(null);
const isModalVisible = ref(false);
const isIconModalVisible = ref(false);
const selectedLevel = ref(null);

const editingLevelId = ref(null);
const editingLevelData = ref({});

onMounted(() => {
  fetchAllLevel();
});

async function fetchAllLevel() {
  loading.value = true;
  error.value = null;
  try {
    const response = await adminFindAllLevel();
    allLevel.value = response.list;
  } catch (err) {
    error.value = err;
    Swal.fire('錯誤', '讀取等級資料失敗', 'error');
  } finally {
    loading.value = false;
  }
}

function openAddLevelModal() {
  isModalVisible.value = true;
}

function handleAdditionSuccess() {
  isModalVisible.value = false;
  fetchAllLevel();
}

function openIconModal(level) {
  selectedLevel.value = level;
  isIconModalVisible.value = true;
}

function handleIconUpdateSuccess() {
  isIconModalVisible.value = false;
  fetchAllLevel();
}

function startEdit(level) {
  editingLevelId.value = level.id;
  
  editingLevelData.value = JSON.parse(JSON.stringify(level));
}

function cancelEdit() {
  editingLevelId.value = null;
  editingLevelData.value = {};
}

async function saveEdit(id) {
  try {
    const formData = new FormData();
    
    const { icon, iconType, ...dataToUpdate } = editingLevelData.value;

    const jsonString = JSON.stringify(dataToUpdate);
    const jsonBlob = new Blob([jsonString], { type: 'application/json' });
    
    formData.append('json', jsonBlob);

    await updateLevel(id, formData);
    Swal.fire('成功', '等級資料已更新', 'success');
    editingLevelId.value = null;
    fetchAllLevel();
  } catch (err) {
    console.error('更新等級失敗:', err);
    Swal.fire('錯誤', '更新等級失敗，請稍後再試。', 'error');
  }
}

// --- Delete Logic ---
function confirmDelete(level) {
  Swal.fire({
    title: '確認刪除',
    text: `確定要刪除「${level.name}」嗎？此操作無法復原。`,
    icon: 'warning',
    showCancelButton: true,
    confirmButtonColor: '#d33',
    cancelButtonColor: '#3085d6',
    confirmButtonText: '確定刪除',
    cancelButtonText: '取消'
  }).then(async (result) => {
    if (result.isConfirmed) {
      try {
        await deleteLevel(level.id);
        Swal.fire('已刪除', `「${level.name}」已被刪除。`, 'success');
        fetchAllLevel();
      } catch (error) {
        console.error('刪除等級失敗:', error);
        Swal.fire('錯誤', '刪除等級失敗，請稍後再試。', 'error');
      }
    }
  });
}
</script>

<style scoped>
.level-icon.clickable-icon {
  cursor: pointer;
  transition: transform 0.2s ease, box-shadow 0.2s ease;
}

.level-icon.clickable-icon:hover {
  transform: scale(1.1);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.2);
}

.level-management {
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
}

.add-btn {
  padding: 12px 20px;
  background: #28a745;
  color: white;
  border: none;
  border-radius: 6px;
  cursor: pointer;
  font-size: 14px;
  font-weight: 500;
  transition: all 0.3s ease;
  display: flex;
  align-items: center;
  gap: 8px;
}

.add-btn:hover {
  transform: translateY(-2px);
  box-shadow: 0 6px 20px rgba(40, 167, 69, 0.4);
}

.table-title-section {
  background: #f8f9fa;
  border-radius: 8px;
  padding: 0 0px;
  border-bottom: 2px solid #e9ecef;
}

.table-title-header {
  display: flex;
  align-items: center;
  height: 50px;
  font-weight: 600;
  color: #495057;
  font-size: 14px;
}

.title-cell {
  padding: 0 15px;
  flex: 1;
}

.title-cell:last-child {
  text-align: center;
  flex: 0 0 120px;
}

.table-data-section {
  background: white;
}

.data-row {
  display: flex;
  align-items: center;
  border-bottom: 1px solid #e9ecef;
  transition: background-color 0.2s ease;
  min-height: 75px; /* give some space for inputs */
}

.data-row:hover {
  background-color: #f1f3f5;
}

.data-cell {
  padding: 10px 15px; /* Adjust padding for edit mode */
  flex: 1;
  font-size: 15px;
  color: #343a40;
  display: flex; 
  align-items: center;
}

.actions {
  text-align: center;
  flex: 0 0 120px;
  display: flex;
  justify-content: center;
  gap: 10px;
}

.action-btn {
  width: 36px;
  height: 36px;
  border: none;
  border-radius: 50%;
  cursor: pointer;
  font-size: 14px;
  transition: all 0.3s ease;
  display: flex;
  align-items: center;
  justify-content: center;
}

.edit-btn {
  background-color: #e9ecef;
  color: #495057;
}

.edit-btn:hover {
  background-color: #667eea;
  color: white;
}

.delete-btn {
  background-color: #e9ecef;
  color: #495057;
}

.delete-btn:hover {
  background-color: #dc3545;
  color: white;
}

/* New styles for inline editing */
.save-btn {
  background-color: #e9ecef;
  color: #28a745;
}
.save-btn:hover {
  background-color: #28a745;
  color: white;
}
.cancel-btn {
  background-color: #e9ecef;
  color: #dc3545;
}
.cancel-btn:hover {
  background-color: #dc3545;
  color: white;
}

.inline-edit-input {
  width: 100%;
  padding: 8px;
  font-size: 14px;
  border: 1px solid #667eea;
  border-radius: 4px;
  box-shadow: 0 0 0 2px rgba(102, 126, 234, 0.2);
  outline: none;
  background-color: #f8f9fa;
}
textarea.inline-edit-input {
  height: 60px;
  resize: vertical;
}


.loading-data, .empty-data {
  text-align: center;
  padding: 60px 20px;
  background: white;
  border-radius: 0 0 12px 12px;
}

.loading-content, .empty-content {
  display: inline-block;
}

.spinner {
  border: 4px solid rgba(0, 0, 0, 0.1);
  width: 36px;
  height: 36px;
  border-radius: 50%;
  border-left-color: #667eea;
  animation: spin 1s ease infinite;
  margin: 0 auto 15px;
}

@keyframes spin {
  0% { transform: rotate(0deg); }
  100% { transform: rotate(360deg); }
}

.empty-content i {
  font-size: 48px;
  color: #ced4da;
  margin-bottom: 15px;
}

.empty-content p {
  font-size: 18px;
  color: #6c757d;
  margin-bottom: 20px;
}

.empty-add-btn {
  padding: 10px 20px;
  background: #667eea;
  color: white;
  border: none;
  border-radius: 6px;
  cursor: pointer;
  font-size: 14px;
  transition: background-color 0.3s ease;
}

.empty-add-btn:hover {
  background: #5a6fd8;
}

.level-icon {
  width: 40px;
  height: 40px;
  object-fit: cover;
  border-radius: 4px;
}

.lv-column {
  flex: 0 0 80px; 
  max-width: 80px; 
  text-align: center; 
}

.name-column {
  flex: 0 0 100px; 
  max-width: 100px; 
  text-align: center; 
}
.icon-column {
  flex: 0 0 80px; 
  max-width: 80px; 
  text-align: center; 
}
.content-column {
  
  text-align: center; 
}
.reviewCount-column {
  flex: 0 0 150px; 
  max-width: 150px;
  text-align: center; 
}
</style>


