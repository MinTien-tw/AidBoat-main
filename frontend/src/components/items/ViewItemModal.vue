<template>
  <div v-if="showModal" class="modal-overlay" @click.self="closeModal">
    <div class="modal-content">
      <span class="close-btn" @click="closeModal()">&times;</span>
      
      <div class="modal-header">
        <h2>物資詳情</h2>
      </div>
      
      <div class="item-details">
        <!-- 左側：主要欄位資訊 -->
        <div class="left-section">
          <div class="detail-section">
            <h3 class="section-title">
              <i class="fas fa-info-circle"></i>
              物資詳情
            </h3>
            
            <div class="detail-list">
              <div class="detail-item">
                <label>物資名稱</label>
                <span class="detail-value">{{ viewItem.item_name || '-' }}</span>
              </div>
              
              <div class="detail-item">
                <label>物資類別</label>
                <span class="detail-value category">{{ viewItem.category_name || '-' }}</span>
              </div>
              
              <div class="detail-item">
                <label>物資單位</label>
                <span class="detail-value">{{ viewItem.item_unit || '-' }}</span>
              </div>

              <div class="detail-item">
                <label>物資描述</label>
                <span class="detail-value description">{{ viewItem.item_description || '-' }}</span>
              </div>
              
            </div>
          </div>
        </div>
        
        <!-- 右側：圖片和狀態資訊 -->
        <div class="right-section">
          <!-- 商品圖片 -->
          <div class="image-section">
            <h3 class="section-title">
              <i class="fas fa-image"></i>
              物資圖片
            </h3>
            <div class="image-container">
              <img 
                v-if="viewItem.item_image" 
                :src="viewItem.item_image" 
                :alt="viewItem.item_name"
                class="item-image"
              />
              <div v-else class="no-image">
                <i class="fas fa-image"></i>
                <span>暫無圖片</span>
              </div>
            </div>
            
            <!-- 狀態標籤移到圖片下方 -->
            <div class="status-section">
              <div class="status-badge" 
                  :class="{ 'active': viewItem.item_status === true, 'inactive': viewItem.item_status === false }"
              >
                  {{ getStatusText(viewItem.item_status) }}
              </div>
            </div>
          </div>
        </div>
      </div>
      
      <!-- 時間資訊移到最下方，橫向排列 -->
      <div class="time-footer">
        <div class="time-section">
          <div class="time-grid">
            <div class="time-item">
              <label>建立時間</label>
              <span class="time-value">{{ formatDate(viewItem.item_created_at) || '-' }}</span>
            </div>
            
            <div class="time-item">
              <label>更新時間</label>
              <span class="time-value">{{ formatDate(viewItem.item_updated_at) || '-' }}</span>
            </div>
          </div>
        </div>
      </div>
      
      <div class="modal-footer">
        <button class="btn btn-secondary" @click="closeModal">關閉</button>
        <button class="btn btn-primary" @click="handleEdit" v-if="showEditButton">
          <i class="fas fa-edit"></i>
          編輯
        </button>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref } from 'vue';
const emits = defineEmits(['close', 'edit']);
const showModal = ref(false);

// 接收父元件傳過來的資料
const props = defineProps({
  item: {
    type: Object,
    default: null
  },
});

// 狀態數字轉換為文字
const getStatusText = (status) => {
  const statusNumber = Number(status);
  if(statusNumber === 1) {
    return '已啟用';
  } else if(statusNumber === 0) {
    return '已停用';
  }
}

// 格式化日期
const formatDate = (dateString) => {
  if (!dateString) return '-';
  try {
    const date = new Date(dateString);
    return date.toLocaleString('zh-TW', {
      year: 'numeric',
      month: '2-digit',
      day: '2-digit',
      hour: '2-digit',
      minute: '2-digit'
    });
  } catch (error) {
    return dateString;
  }
};

// 顯示物資資訊
const viewItem = ref({
        item_name: "",
        item_description: "",
        item_unit: "",
        category_name: "",
        item_status: "",
        item_image: "",
        item_created_at: "",
        item_updated_at: "",
    });

// 開啟視窗
const openModal = (item) => {
  showModal.value = true;

  // 編輯模式下，將圖片資料轉換為base64
  const imageData = ref("");
  if(item.image){
    imageData.value = `data:image/webp;base64,${item.image}`;
  }

  // 將父元件傳過來的資料填入viewItem
  viewItem.value = {
    item_name: item.name,
    item_description: item.description,
    item_unit: item.unit,
    category_name: item.category_name,
    item_status: item.status === true ? true : false,
    item_image: imageData.value,
    item_created_at: item.createdAt,
    item_updated_at: item.updatedAt,
  }
};

// 關閉視窗按鈕
const closeModal = () => {
  showModal.value = false;
  emits('close');
};

const handleEdit = () => {
    console.log(props.item);
  emits('edit', props.item);
};

defineExpose({
  openModal
});
</script>

<style scoped>
/* 彈出視窗背景遮罩 */
.modal-overlay {
  position: fixed;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  background: linear-gradient(135deg, rgba(0, 0, 0, 0.7) 0%, rgba(102, 126, 234, 0.3) 100%);
  display: flex;
  justify-content: center;
  align-items: center;
  z-index: 1000;
  backdrop-filter: blur(8px);
  animation: fadeIn 0.3s ease-out;
}

/* 彈出視窗內容 */
.modal-content {
  background: linear-gradient(135deg, #ffffff 0%, #f8f9fa 100%);
  padding: 0;
  border-radius: 24px;
  width: 90%;
  max-width: 800px;
  max-height: 90vh;
  position: relative;
  box-shadow: 0 20px 60px rgba(0, 0, 0, 0.15);
  border: 1px solid rgba(255, 255, 255, 0.2);
  backdrop-filter: blur(20px);
  animation: slideInUp 0.4s ease-out;
  overflow: hidden;
}

/* 關閉按鈕 */
.close-btn {
  position: absolute;
  top: 20px;
  right: 25px;
  font-size: 28px;
  cursor: pointer;
  color: #95a5a6;
  width: 40px;
  height: 40px;
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: 50%;
  transition: all 0.3s ease;
  background: rgba(149, 165, 166, 0.1);
  z-index: 10;
}

.close-btn:hover {
  color: #e74c3c;
  background: rgba(231, 76, 60, 0.1);
  transform: rotate(90deg);
}

/* 標題區域 */
.modal-header {
  background: linear-gradient(135deg, #df566a 0%, #da5266 100%);
  padding: 30px;
  text-align: center;
  position: relative;
}

.modal-header h2 {
  color: white;
  margin: 0;
  font-size: 2rem;
  font-weight: 700;
  text-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
}

/* 狀態標籤 */
.status-badge {
  padding: 10px 18px;
  border-radius: 25px;
  font-size: 13px;
  font-weight: 700;
  text-transform: uppercase;
  letter-spacing: 1px;
  box-shadow: 
    0 6px 20px rgba(0, 0, 0, 0.15),
    0 0 0 1px rgba(255, 255, 255, 0.2);
  backdrop-filter: blur(10px);
  border: 1px solid rgba(255, 255, 255, 0.2);
  text-align: center;
  margin: 0 auto;
}

.status-badge.active {
  background: linear-gradient(135deg, #00d4aa 0%, #00b894 100%);
  color: white;
  animation: pulse 2s infinite;
}

.status-badge.inactive {
  background: linear-gradient(135deg, #ff6b6b 0%, #ee5a52 100%);
  color: white;
}

/* 狀態區塊 */
.status-section {
  margin-top: 20px;
  text-align: center;
}

/* 內容區域 */
.item-details {
  padding: 30px;
  max-height: 60vh;
  overflow-y: auto;
  display: flex; /* Added for flexbox layout */
  gap: 30px; /* Space between left and right sections */
}

/* Left Section */
.left-section {
  flex: 1; /* Takes up available space */
  display: flex;
  flex-direction: column;
  gap: 30px; /* Space between detail sections */
}

/* Right Section */
.right-section {
  flex: 1; /* Takes up available space */
  display: flex;
  flex-direction: column;
  gap: 30px; /* Space between image and time sections */
}

/* 區塊樣式 */
.detail-section {
  margin-bottom: 0; /* Removed margin-bottom */
  background: rgba(255, 255, 255, 0.8);
  border-radius: 16px;
  padding: 20px;
  border: 1px solid rgba(102, 126, 234, 0.1);
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.05);
}

.detail-section:last-child {
  margin-bottom: 0;
}

/* 區塊標題 */
.section-title {
  color: #2c3e50;
  margin: 0 0 20px 0;
  font-size: 1.3rem;
  font-weight: 600;
  display: flex;
  align-items: center;
  gap: 10px;
  padding-bottom: 15px;
  border-bottom: 2px solid rgba(102, 126, 234, 0.1);
}

.section-title i {
  color: #667eea;
  font-size: 1.2rem;
}

/* 詳細資訊網格 */
.detail-list {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.detail-item {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.detail-item label {
  color: #7f8c8d;
  font-size: 14px;
  font-weight: 500;
  text-transform: uppercase;
  letter-spacing: 0.5px;
}

.detail-value {
  color: #2c3e50;
  font-size: 16px;
  font-weight: 600;
  padding: 12px 16px;
  background: rgba(255, 255, 255, 0.9);
  border-radius: 12px;
  border-left: 4px solid #667eea;
  min-height: 20px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.05);
}

.detail-value.description {
  min-height: 80px;
  line-height: 1.6;
  white-space: pre-wrap;
  background: rgba(102, 126, 234, 0.05);
}

.detail-value.category {
  background: rgba(46, 204, 113, 0.1);
  border-left-color: #2ecc71;
  color: #27ae60;
}

/* 圖片區塊 */
.image-section {
  background: rgba(255, 255, 255, 0.8);
  border-radius: 16px;
  padding: 25px;
  border: 1px solid rgba(102, 126, 234, 0.1);
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.05);
}

.image-container {
  display: flex;
  justify-content: center;
  align-items: center;
  height: 250px;
  background: linear-gradient(135deg, #f8f9fa 0%, #e9ecef 100%);
  border-radius: 12px;
  overflow: hidden;
  border: 2px dashed rgba(102, 126, 234, 0.3);
}

.item-image {
  max-width: 100%;
  max-height: 100%;
  object-fit: contain;
  border-radius: 8px;
}

.no-image {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  color: #7f8c8d;
  font-size: 1.2rem;
  text-align: center;
}

.no-image i {
  font-size: 3rem;
  margin-bottom: 15px;
  color: #bdc3c7;
}

/* 時間資訊區塊 - 移到最下方 */
.time-footer {
  padding: 0 35px 35px 35px;
  background: linear-gradient(145deg, #f8fafc 0%, #ffffff 100%);
}

.time-footer .time-section {
  background: rgba(255, 255, 255, 0.9);
  border-radius: 20px;
  padding: 28px;
  border: 1px solid rgba(102, 126, 234, 0.08);
  box-shadow: 
    0 8px 32px rgba(0, 0, 0, 0.06),
    0 0 0 1px rgba(102, 126, 234, 0.05),
    inset 0 1px 0 rgba(255, 255, 255, 0.8);
  backdrop-filter: blur(10px);
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
}

.time-footer .time-section:hover {
  transform: translateY(-2px);
  box-shadow: 
    0 12px 40px rgba(0, 0, 0, 0.08),
    0 0 0 1px rgba(102, 126, 234, 0.1);
}

/* 時間資訊網格 - 橫向排列 */
.time-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 30px;
}

.time-item {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.time-item label {
  color: #4a5568;
  font-size: 13px;
  font-weight: 600;
  text-transform: uppercase;
  letter-spacing: 1px;
  margin-left: 4px;
}

.time-value {
  color: #2d3748;
  font-size: 16px;
  font-weight: 600;
  padding: 16px 20px;
  background: linear-gradient(145deg, rgba(59, 130, 246, 0.05) 0%, rgba(37, 99, 235, 0.05) 100%);
  border-radius: 16px;
  border-left: 4px solid #3b82f6;
  min-height: 24px;
  font-family: 'SF Mono', 'Monaco', 'Inconsolata', 'Roboto Mono', 'Courier New', monospace;
  border: 1px solid rgba(59, 130, 246, 0.1);
  transition: all 0.3s ease;
}

.time-value:hover {
  transform: translateX(4px);
  background: linear-gradient(145deg, rgba(59, 130, 246, 0.08) 0%, rgba(37, 99, 235, 0.08) 100%);
}

/* 統計資訊網格 */
.stats-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(120px, 1fr));
  gap: 20px;
}

.stat-item {
  text-align: center;
  padding: 20px;
  background: linear-gradient(135deg, rgba(102, 126, 234, 0.1) 0%, rgba(118, 75, 162, 0.1) 100%);
  border-radius: 16px;
  border: 1px solid rgba(102, 126, 234, 0.2);
  transition: all 0.3s ease;
}

.stat-item:hover {
  transform: translateY(-5px);
  box-shadow: 0 8px 25px rgba(102, 126, 234, 0.2);
}

.stat-number {
  font-size: 2rem;
  font-weight: 700;
  color: #667eea;
  margin-bottom: 8px;
}

.stat-label {
  font-size: 14px;
  color: #7f8c8d;
  font-weight: 500;
  text-transform: uppercase;
  letter-spacing: 0.5px;
}

/* 底部按鈕區域 */
.modal-footer {
  padding: 25px 30px;
  background: rgba(248, 249, 250, 0.8);
  border-top: 1px solid rgba(102, 126, 234, 0.1);
  display: flex;
  justify-content: flex-end;
  gap: 15px;
}

/* 按鈕樣式 */
.btn {
  padding: 12px 24px;
  border: none;
  border-radius: 12px;
  font-size: 16px;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.3s ease;
  display: flex;
  align-items: center;
  gap: 8px;
  text-transform: uppercase;
  letter-spacing: 0.5px;
}

.btn-primary {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
  box-shadow: 0 4px 15px rgba(102, 126, 234, 0.3);
}

.btn-primary:hover {
  transform: translateY(-2px);
  box-shadow: 0 8px 25px rgba(102, 126, 234, 0.4);
}

.btn-secondary {
  background: rgba(149, 165, 166, 0.1);
  color: #7f8c8d;
  border: 2px solid rgba(149, 165, 166, 0.2);
}

.btn-secondary:hover {
  background: rgba(149, 165, 166, 0.2);
  border-color: rgba(149, 165, 166, 0.3);
}

/* 動畫效果 */
@keyframes fadeIn {
  from { opacity: 0; }
  to { opacity: 1; }
}

@keyframes slideInUp {
  from {
    opacity: 0;
    transform: translateY(50px) scale(0.9);
  }
  to {
    opacity: 1;
    transform: translateY(0) scale(1);
  }
}

@keyframes pulse {
  0%, 100% { transform: scale(1); }
  50% { transform: scale(1.05); }
}

/* 響應式設計 */
@media (max-width: 768px) {
  .modal-content {
    width: 95%;
    margin: 20px;
    max-height: 95vh;
  }
  
  .modal-header {
    padding: 25px 20px;
  }
  
  .modal-header h2 {
    font-size: 1.5rem;
  }
  
  .item-details {
    padding: 20px;
    flex-direction: column; /* 小螢幕上改為垂直排列 */
    gap: 20px;
  }
  
  .left-section, .right-section {
    flex: none; /* 取消 flex 屬性 */
    width: 100%; /* 佔滿寬度 */
  }
  
  .detail-section, .image-section, .time-section {
    padding: 20px;
  }
  
  .detail-list, .time-list {
    gap: 15px;
  }
  
  .image-container {
    height: 200px; /* 小螢幕上減少圖片高度 */
  }
  
  .modal-footer {
    padding: 20px;
    flex-direction: column;
  }
  
  .btn {
    width: 100%;
    justify-content: center;
  }
}

@media (max-width: 480px) {
  .modal-content {
    width: 98%;
    margin: 10px;
  }
  
  .modal-header {
    padding: 20px 15px;
  }
  
  .item-details {
    padding: 15px;
    gap: 15px;
  }
  
  .detail-section, .image-section, .time-section {
    padding: 15px;
  }
  
  .image-container {
    height: 180px;
  }
  
  .detail-value, .time-value {
    padding: 10px 12px;
    font-size: 14px;
  }
  
  .section-title {
    font-size: 1.1rem;
  }
}

/* 滾動條樣式 */
.item-details::-webkit-scrollbar {
  width: 8px;
}

.item-details::-webkit-scrollbar-track {
  background: rgba(102, 126, 234, 0.1);
  border-radius: 4px;
}

.item-details::-webkit-scrollbar-thumb {
  background: rgba(102, 126, 234, 0.3);
  border-radius: 4px;
}

.item-details::-webkit-scrollbar-thumb:hover {
  background: rgba(102, 126, 234, 0.5);
}
</style>