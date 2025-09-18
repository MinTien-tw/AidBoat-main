<template>
  <teleport to="body">
    <div v-if="visible" class="modal-overlay" @click="handleOverlayClick">
      <div class="modal-content" @click.stop>
        <!-- 關閉按鈕 -->
        <button class="close-btn" @click="$emit('close')">
          <span class="close-icon">✕</span>
        </button>

        <!-- 載入中狀態 -->
        <div v-if="loading" class="loading-container">
          <div class="loading-spinner"></div>
          <p>載入中...</p>
        </div>

        <!-- 需求詳情內容 -->
        <div v-else-if="demand" class="demand-detail">
          <!-- 緊急標籤 -->
          <div v-if="isUrgent(demand)" class="urgent-badge">🚨 緊急需求</div>

          <!-- 需求標題 -->
          <div class="detail-header">
            <h2 class="detail-title">{{ demand.title || "未命名需求" }}</h2>
            <div class="detail-meta">
              <span class="meta-item">
                <span class="meta-icon">🏢</span>
                {{ demand.fullName || "未知組織" }}
              </span>
              <span class="meta-item">
                <span class="meta-icon">👤</span>
                {{ demand.person || "未指定" }}
              </span>
              <span class="meta-item">
                <span class="meta-icon">📧</span>
                {{ demand.email || "未提供" }}
              </span>
              <span class="meta-item">
                <span class="meta-icon">📱</span>
                {{ demand.phone || "未提供" }}
              </span>
            </div>
          </div>

          <!-- 需求圖片 -->
          <div class="detail-image">
            <img
              v-if="demand.image && demand.image.length > 0"
              :src="`data:image/jpeg;base64,${demand.image}`"
              :alt="demand.title || '需求圖片'"
              @error="handleImageError"
            />
            <div v-else class="no-image">
              <span class="no-image-icon">📷</span>
              <span>無圖片</span>
            </div>
          </div>

          <!-- 需求描述 -->
          <div class="detail-section">
            <h3 class="section-title">📝 需求描述</h3>
            <p class="description-text">
              {{ demand.description || "暫無描述" }}
            </p>
          </div>

          <!-- 地點和時間 -->
          <div class="detail-section">
            <h3 class="section-title">📍 需求地點</h3>
            <p class="location-text">{{ demand.address || "未指定地點" }}</p>

            <h3 class="section-title">⏰ 有效期限</h3>
            <div class="time-info">
              <div class="time-item">
                <span class="time-label">開始日期：</span>
                <span class="time-value">{{
                  formatDate(demand.start_date)
                }}</span>
              </div>
              <div class="time-item">
                <span class="time-label">結束日期：</span>
                <span
                  class="time-value"
                  :class="{ expired: getRemainingDays(demand) <= 0 }"
                >
                  {{ formatDate(demand.end_date) }}
                </span>
              </div>
              <div class="time-item">
                <span class="time-label">剩餘時間：</span>
                <span
                  class="time-value"
                  :class="{
                    urgent: getRemainingDays(demand) <= 3,
                    warning: getRemainingDays(demand) <= 7,
                  }"
                >
                  {{
                    getRemainingDays(demand) > 0
                      ? `剩餘 ${getRemainingDays(demand)} 天`
                      : "已截止"
                  }}
                </span>
              </div>
            </div>
          </div>

          <!-- 物資需求 -->
          <div class="detail-section">
            <h3 class="section-title">🎯 需要物資</h3>
            <div
              v-if="getUniqueDemandItems(demand).length > 0"
              class="items-grid"
            >
              <div
                v-for="(item, index) in getUniqueDemandItems(demand)"
                :key="`${item.itemId}-${index}`"
                class="item-card"
              >
                <div class="item-header">
                  <h4 class="item-name">{{ item.itemName || "未知物資" }}</h4>
                  <span class="item-unit">{{ item.unit || "個" }}</span>
                </div>
                <div class="item-quantity">
                  <span class="quantity-label">需求數量：</span>
                  <span class="quantity-value">{{
                    item.neededQuantity || 0
                  }}</span>
                </div>
                <div class="item-quantity">
                  <span class="quantity-label">已收到：</span>
                  <span class="quantity-value received">{{
                    item.receivedQuantity || 0
                  }}</span>
                </div>
                <div class="item-progress">
                  <div class="progress-bar">
                    <div
                      class="progress-fill"
                      :style="{ width: getItemProgressPercentage(item) + '%' }"
                    ></div>
                  </div>
                  <span class="progress-text"
                    >{{ getItemProgressPercentage(item) }}%</span
                  >
                </div>
              </div>
            </div>
            <div v-else class="no-items">
              <span class="no-items-icon">📦</span>
              <p>暫無物資需求</p>
            </div>
          </div>

          <!-- 整體進度 -->
          <div class="detail-section" v-if="getTotalNeeded(demand) > 0">
            <h3 class="section-title">📊 整體捐贈進度</h3>
            <div class="overall-progress">
              <div class="progress-header">
                <span class="progress-label">總進度</span>
                <span class="progress-percentage"
                  >{{ getProgressPercentage(demand) }}%</span
                >
              </div>
              <div class="progress-bar large">
                <div
                  class="progress-fill"
                  :style="{ width: getProgressPercentage(demand) + '%' }"
                ></div>
              </div>
              <div class="progress-stats">
                <div class="stat-item">
                  <span class="stat-label">總需求：</span>
                  <span class="stat-value"
                    >{{ getTotalNeeded(demand) }} 項</span
                  >
                </div>
                <div class="stat-item">
                  <span class="stat-label">已收到：</span>
                  <span class="stat-value"
                    >{{ getTotalReceived(demand) }} 項</span
                  >
                </div>
                <div class="stat-item">
                  <span class="stat-label">還需要：</span>
                  <span class="stat-value"
                    >{{
                      getTotalNeeded(demand) - getTotalReceived(demand)
                    }}
                    項</span
                  >
                </div>
              </div>
            </div>
          </div>

          <!-- 操作按鈕 -->
          <div class="detail-actions">
            <button class="btn btn-outline" @click="$emit('close')">
              <span class="btn-icon">👁️</span>
              <span class="btn-text">關閉詳情</span>
            </button>
            <button class="btn btn-primary" @click="handleDonate">
              <span class="btn-icon">💝</span>
              <span class="btn-text">立即捐贈</span>
            </button>
          </div>
        </div>

        <!-- 錯誤狀態 -->
        <div v-else class="error-container">
          <div class="error-icon">❌</div>
          <h3>載入失敗</h3>
          <p>無法載入需求詳情，請稍後再試</p>
          <button class="btn btn-outline" @click="$emit('close')">關閉</button>
        </div>
      </div>
    </div>
  </teleport>
</template>

<script setup>
import { ref, computed, watch } from "vue";
import { useRouter } from "vue-router";

const props = defineProps({
  visible: {
    type: Boolean,
    default: false,
  },
  demand: {
    type: Object,
    default: null,
  },
});

const emit = defineEmits(["close"]);
const router = useRouter();

// 響應式資料
const loading = ref(false);

// 計算屬性
const isUrgent = (demand) => {
  try {
    return getRemainingDays(demand) <= 3;
  } catch (error) {
    console.error("緊急需求判斷錯誤:", error);
    return false;
  }
};

const getRemainingDays = (demand) => {
  if (!demand?.end_date) return 0;

  try {
    const endDate = new Date(demand.end_date);
    if (isNaN(endDate.getTime())) return 0;

    const today = new Date();
    const diffTime = endDate - today;
    const diffDays = Math.ceil(diffTime / (1000 * 60 * 60 * 24));
    return Math.max(0, diffDays);
  } catch (error) {
    console.error("日期處理錯誤:", error);
    return 0;
  }
};

const getProgressPercentage = (demand) => {
  if (!demand?.demandItems || demand.demandItems.length === 0) return 0;

  try {
    const totalNeeded = getTotalNeeded(demand);
    const totalReceived = getTotalReceived(demand);

    if (totalNeeded === 0) return 0;
    return Math.round((totalReceived / totalNeeded) * 100);
  } catch (error) {
    console.error("進度計算錯誤:", error);
    return 0;
  }
};

const getTotalNeeded = (demand) => {
  if (!demand?.demandItems) return 0;
  const uniqueItems = getUniqueDemandItems(demand);
  return uniqueItems.reduce(
    (sum, item) => sum + (parseInt(item.neededQuantity) || 0),
    0
  );
};

const getTotalReceived = (demand) => {
  if (!demand?.demandItems) return 0;
  const uniqueItems = getUniqueDemandItems(demand);
  return uniqueItems.reduce(
    (sum, item) => sum + (parseInt(item.receivedQuantity) || 0),
    0
  );
};

const getUniqueDemandItems = (demand) => {
  if (!demand?.demandItems || !Array.isArray(demand.demandItems)) return [];

  const itemMap = new Map();

  demand.demandItems.forEach((item) => {
    if (!item || !item.itemId || !item.itemName) return;

    const key = `${item.itemId}-${item.itemName}-${item.unit || "個"}`;
    if (itemMap.has(key)) {
      const existing = itemMap.get(key);
      existing.neededQuantity += parseInt(item.neededQuantity) || 0;
      existing.receivedQuantity += parseInt(item.receivedQuantity) || 0;
    } else {
      itemMap.set(key, {
        itemId: item.itemId,
        itemName: item.itemName,
        neededQuantity: parseInt(item.neededQuantity) || 0,
        receivedQuantity: parseInt(item.receivedQuantity) || 0,
        unit: item.unit || "個",
      });
    }
  });

  return Array.from(itemMap.values());
};

const getItemProgressPercentage = (item) => {
  if (!item.neededQuantity || item.neededQuantity === 0) return 0;
  return Math.round((item.receivedQuantity / item.neededQuantity) * 100);
};

// 方法
const formatDate = (dateString) => {
  if (!dateString) return "N/A";
  try {
    return new Date(dateString).toLocaleDateString("zh-TW");
  } catch (error) {
    return "N/A";
  }
};

const handleImageError = (event) => {
  try {
    if (event.target && event.target.nextElementSibling) {
      event.target.style.display = "none";
      event.target.nextElementSibling.style.display = "flex";
    }
  } catch (error) {
    console.error("圖片錯誤處理失敗:", error);
  }
};

const handleOverlayClick = () => {
  emit("close");
};

const handleDonate = () => {
  try {
    if (!props.demand?.id) {
      console.error("需求資料不完整");
      return;
    }

    // 關閉彈窗
    emit("close");

    // 跳轉到捐贈頁面
    router.push(`/donate/${props.demand.id}`);
  } catch (error) {
    console.error("處理捐贈失敗:", error);
  }
};

// 監聽彈窗開啟，重置載入狀態
watch(
  () => props.visible,
  (newVal) => {
    if (newVal) {
      loading.value = false;
    }
  }
);
</script>

<style scoped>
.modal-overlay {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(0, 0, 0, 0.6);
  backdrop-filter: blur(5px);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 1000;
  padding: 20px;
}

.modal-content {
  background: white;
  border-radius: 20px;
  max-width: 800px;
  width: 100%;
  max-height: 90vh;
  overflow-y: auto;
  position: relative;
  box-shadow: 0 20px 60px rgba(0, 0, 0, 0.3);
  animation: modalSlideIn 0.3s ease-out;
}

@keyframes modalSlideIn {
  from {
    opacity: 0;
    transform: translateY(-30px) scale(0.95);
  }
  to {
    opacity: 1;
    transform: translateY(0) scale(1);
  }
}

.close-btn {
  position: absolute;
  top: 20px;
  right: 20px;
  width: 40px;
  height: 40px;
  border: none;
  background: rgba(255, 255, 255, 0.9);
  border-radius: 50%;
  cursor: pointer;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 18px;
  color: #666;
  transition: all 0.3s ease;
  z-index: 10;
}

.close-btn:hover {
  background: #ff6b6b;
  color: white;
  transform: scale(1.1);
}

.loading-container {
  text-align: center;
  padding: 60px 20px;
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

.demand-detail {
  padding: 30px;
  position: relative;
}

.urgent-badge {
  position: absolute;
  top: 20px;
  left: 20px;
  background: linear-gradient(135deg, #ff6b6b 0%, #ee5a24 100%);
  color: white;
  padding: 8px 15px;
  border-radius: 20px;
  font-size: 0.8rem;
  font-weight: 600;
  z-index: 10;
}

.detail-header {
  margin-bottom: 25px;
  padding-top: 20px;
}

.detail-title {
  font-size: 1.8rem;
  font-weight: 700;
  color: #2c3e50;
  margin-bottom: 15px;
  line-height: 1.3;
}

.detail-meta {
  display: flex;
  flex-wrap: wrap;
  gap: 15px;
}

.meta-item {
  display: flex;
  align-items: center;
  gap: 5px;
  font-size: 0.9rem;
  color: #666;
}

.meta-icon {
  font-size: 1rem;
}

.detail-image {
  height: 250px;
  overflow: hidden;
  border-radius: 15px;
  margin-bottom: 25px;
  position: relative;
}

.detail-image img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.no-image {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  height: 100%;
  background: linear-gradient(135deg, #f8f9fa 0%, #e9ecef 100%);
  color: #6c757d;
}

.no-image-icon {
  font-size: 3rem;
  margin-bottom: 10px;
}

.detail-section {
  margin-bottom: 25px;
}

.section-title {
  font-size: 1.2rem;
  font-weight: 600;
  color: #2c3e50;
  margin-bottom: 12px;
  display: flex;
  align-items: center;
  gap: 8px;
}

.description-text {
  font-size: 1rem;
  line-height: 1.6;
  color: #555;
  background: #f8f9fa;
  padding: 15px;
  border-radius: 10px;
  border-left: 4px solid #ff9a9e;
}

.location-text {
  font-size: 1rem;
  color: #666;
  background: #f8f9fa;
  padding: 12px 15px;
  border-radius: 10px;
  margin-bottom: 15px;
}

.time-info {
  background: #f8f9fa;
  padding: 15px;
  border-radius: 10px;
}

.time-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 8px;
}

.time-item:last-child {
  margin-bottom: 0;
}

.time-label {
  font-weight: 500;
  color: #555;
}

.time-value {
  font-weight: 600;
  color: #2c3e50;
}

.time-value.expired {
  color: #e74c3c;
}

.time-value.urgent {
  color: #ff6b6b;
}

.time-value.warning {
  color: #f39c12;
}

.items-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(250px, 1fr));
  gap: 15px;
}

.item-card {
  background: #f8f9fa;
  border-radius: 12px;
  padding: 15px;
  border: 1px solid #e9ecef;
}

.item-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 10px;
}

.item-name {
  font-size: 1rem;
  font-weight: 600;
  color: #2c3e50;
  margin: 0;
}

.item-unit {
  background: #74b9ff;
  color: white;
  padding: 4px 8px;
  border-radius: 12px;
  font-size: 0.8rem;
  font-weight: 500;
}

.item-quantity {
  display: flex;
  justify-content: space-between;
  margin-bottom: 8px;
}

.quantity-label {
  color: #666;
  font-size: 0.9rem;
}

.quantity-value {
  font-weight: 600;
  color: #2c3e50;
}

.quantity-value.received {
  color: #27ae60;
}

.item-progress {
  margin-top: 10px;
}

.progress-bar {
  height: 8px;
  background: #e9ecef;
  border-radius: 4px;
  overflow: hidden;
  margin-bottom: 5px;
}

.progress-bar.large {
  height: 12px;
}

.progress-fill {
  height: 100%;
  background: linear-gradient(135deg, #27ae60 0%, #2ecc71 100%);
  border-radius: 4px;
  transition: width 0.5s ease;
}

.progress-text {
  text-align: center;
  font-size: 0.8rem;
  color: #666;
  font-weight: 500;
}

.no-items {
  text-align: center;
  padding: 40px 20px;
  color: #999;
  background: #f8f9fa;
  border-radius: 10px;
  border: 2px dashed #dee2e6;
}

.no-items-icon {
  font-size: 3rem;
  margin-bottom: 15px;
  display: block;
}

.overall-progress {
  background: #f8f9fa;
  padding: 20px;
  border-radius: 12px;
}

.progress-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 15px;
}

.progress-label {
  font-weight: 600;
  color: #2c3e50;
  font-size: 1.1rem;
}

.progress-percentage {
  font-weight: 700;
  color: #27ae60;
  font-size: 1.3rem;
}

.progress-stats {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(150px, 1fr));
  gap: 15px;
  margin-top: 15px;
}

.stat-item {
  text-align: center;
  padding: 10px;
  background: white;
  border-radius: 8px;
  border: 1px solid #e9ecef;
}

.stat-label {
  display: block;
  font-size: 0.8rem;
  color: #666;
  margin-bottom: 5px;
}

.stat-value {
  font-size: 1.1rem;
  font-weight: 700;
  color: #2c3e50;
}

.detail-actions {
  display: flex;
  gap: 15px;
  margin-top: 30px;
  padding-top: 20px;
  border-top: 1px solid #e9ecef;
}

.btn {
  flex: 1;
  padding: 16px 24px;
  border-radius: 12px;
  font-size: 1rem;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.3s ease;
  border: none;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
  min-height: 52px;
}

.btn-icon {
  font-size: 1.1rem;
  line-height: 1;
}

.btn-text {
  line-height: 1;
}

.btn-outline {
  background: white;
  color: #ff9a9e;
  border: 2px solid #ff9a9e;
}

.btn-outline:hover {
  background: #ff9a9e;
  color: white;
  transform: translateY(-2px);
}

.btn-primary {
  background: linear-gradient(135deg, #ff9a9e 0%, #fecfef 100%);
  color: white;
  max-width: none;
}

.btn-primary:hover {
  transform: translateY(-2px);
  box-shadow: 0 5px 15px rgba(255, 154, 158, 0.4);
}

.error-container {
  text-align: center;
  padding: 60px 20px;
  color: #666;
}

.error-icon {
  font-size: 4rem;
  margin-bottom: 20px;
}

.error-container h3 {
  margin-bottom: 15px;
  color: #e74c3c;
}

.error-container p {
  margin-bottom: 25px;
}

/* 響應式設計 */
@media (max-width: 768px) {
  .modal-overlay {
    padding: 10px;
  }

  .modal-content {
    max-height: 95vh;
  }

  .demand-detail {
    padding: 20px;
  }

  .detail-title {
    font-size: 1.5rem;
  }

  .detail-meta {
    flex-direction: column;
    gap: 10px;
  }

  .items-grid {
    grid-template-columns: 1fr;
  }

  .detail-actions {
    flex-direction: column;
    gap: 12px;
  }

  .btn {
    min-height: 48px;
    padding: 14px 20px;
  }

  .progress-stats {
    grid-template-columns: 1fr;
  }
}

@media (max-width: 480px) {
  .demand-detail {
    padding: 15px;
  }

  .detail-title {
    font-size: 1.3rem;
  }

  .detail-image {
    height: 200px;
  }

  .btn {
    padding: 12px 20px;
    font-size: 0.9rem;
  }
}
</style>
