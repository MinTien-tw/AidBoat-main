<template>
    <div v-if="visible" class="modal-overlay" @click="closeModal">
      <div class="modal-content" @click.stop>
        <div class="modal-header">
          <h3 class="modal-title">{{ demandTitle }}的物資項目</h3>
          <button class="close-btn" @click="closeModal">
            <span>&times;</span>
          </button>
        </div>
        
        <div class="modal-body">
          <div v-if="!items || items.length === 0" class="no-items">
            <div class="no-items-icon">
              <i class="fas fa-box-open"></i>
            </div>
            <p>此需求暫無物資項目</p>
          </div>
          
          <div v-else class="items-list">
            <div 
              v-for="(item, index) in items" 
              :key="index" 
              class="item-row"
            >
              <div class="item-info">
                <div class="item-name">{{ item.itemName }}</div>
              </div>
              
              <div class="item-quantities">
                <div class="quantity-item needed">
                  <span class="label">需求數量</span>
                  <span class="value">{{ item.neededQuantity || 0 }}</span>
                </div>
                <div class="quantity-item received">
                  <span class="label">已收到</span>
                  <span class="value">{{ item.receivedQuantity || 0 }}</span>
                </div>
                <div class="quantity-item remaining">
                  <span class="label">剩餘需求</span>
                  <span class="value">{{ getRemainingQuantity(item) }}</span>
                </div>
              </div>
            </div>
          </div>
        </div>
        
        <div class="modal-footer">
          <button class="btn btn-secondary" @click="closeModal">關閉</button>
        </div>
      </div>
    </div>
  </template>
  
  <script setup>
  import { computed } from 'vue'
  
  const props = defineProps({
    visible: {
      type: Boolean,
      default: false
    },
    demand: {
      type: Object,
      default: null
    }
  })
  const emit = defineEmits(['close'])
  
  // 計算屬性
  const demandTitle = computed(() => {
    return props.demand?.title || '需求'
  })
  
  // 取得物資項目
  const items = computed(() => {
    return props.demand?.demandItems || []
  })
  
  // 方法
  const closeModal = () => {
    emit('close')
  }
  
  
  const getRemainingQuantity = (item) => {
    const needed = item.neededQuantity || 0
    const received = item.receivedQuantity || 0
    return Math.max(0, needed - received)
  }
  </script>
  
  <style scoped>
  .modal-overlay {
    position: fixed;
    top: 0;
    left: 0;
    width: 100%;
    height: 100%;
    background: rgba(0, 0, 0, 0.5);
    display: flex;
    justify-content: center;
    align-items: center;
    z-index: 1000;
    animation: fadeIn 0.3s ease;
  }
  
  .modal-content {
    background: white;
    border-radius: 12px;
    width: 90%;
    max-width: 800px;
    max-height: 90vh;
    box-shadow: 0 20px 60px rgba(0, 0, 0, 0.3);
    animation: slideIn 0.3s ease;
    display: flex;
    flex-direction: column;
  }
  
  .modal-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    padding: 20px 24px;
    border-bottom: 1px solid #e9ecef;
    background: #f8f9fa;
  }
  
  .modal-title {
    margin: 0;
    font-size: 18px;
    font-weight: 600;
    color: #2c3e50;
  }
  
  .close-btn {
    background: none;
    border: none;
    font-size: 24px;
    cursor: pointer;
    color: #6c757d;
    padding: 0;
    width: 32px;
    height: 32px;
    display: flex;
    align-items: center;
    justify-content: center;
    border-radius: 50%;
    transition: all 0.2s ease;
  }
  
  .close-btn:hover {
    background: #e9ecef;
    color: #495057;
  }
  
  .modal-body {
    padding: 20px;
    flex: 1;
    overflow-y: auto;
    max-height: 50vh;
  }
  
  .no-items {
    text-align: center;
    padding: 40px 20px;
    color: #6c757d;
  }
  
  .no-items-icon {
    font-size: 48px;
    margin-bottom: 16px;
  }
  
  .items-list {
    display: flex;
    flex-direction: column;
    gap: 12px;
  }
  
  .item-row {
    background: #f8f9fa;
    border: 1px solid #e9ecef;
    border-radius: 8px;
    padding: 16px;
    transition: all 0.2s ease;
  }
  
  .item-row:hover {
    border-color: #667eea;
    box-shadow: 0 2px 8px rgba(102, 126, 234, 0.1);
  }
  
  .item-info {
    margin-bottom: 12px;
  }
  
  .item-name {
    font-weight: 600;
    color: #2c3e50;
    font-size: 16px;
    margin-bottom: 8px;
  }
  
  .item-category {
    font-size: 11px;
    color: #6c757d;
    background: #e9ecef;
    padding: 2px 6px;
    border-radius: 3px;
    display: inline-block;
  }
  
  .item-quantities {
    display: flex;
    gap: 8px;
  }
  
  .quantity-item {
    flex: 1;
    text-align: center;
    padding: 8px;
    background: white;
    border-radius: 4px;
    border: 1px solid #e9ecef;
  }
  
  .quantity-item .label {
    display: block;
    font-size: 10px;
    color: #6c757d;
    margin-bottom: 4px;
    font-weight: 500;
    text-transform: uppercase;
  }
  
  .quantity-item .value {
    display: block;
    font-size: 14px;
    font-weight: 700;
    padding: 4px 8px;
    border-radius: 3px;
  }
  
  .needed .value {
    background: #fff5f5;
    color: #e74c3c;
    border: 1px solid #fed7d7;
  }
  
  .received .value {
    background: #f0fff4;
    color: #27ae60;
    border: 1px solid #c6f6d5;
  }
  
  .remaining .value {
    background: #fffaf0;
    color: #f39c12;
    border: 1px solid #fbd38d;
  }
  
  .modal-footer {
    padding: 20px 24px;
    border-top: 1px solid #e9ecef;
    background: #f8f9fa;
    text-align: right;
  }
  
  .btn {
    padding: 10px 24px;
    border: none;
    border-radius: 6px;
    font-size: 14px;
    font-weight: 500;
    cursor: pointer;
    transition: all 0.2s ease;
  }
  
  .btn-secondary {
    background: #6c757d;
    color: white;
  }
  
  .btn-secondary:hover {
    background: #5a6268;
  }
  
  /* 動畫 */
  @keyframes fadeIn {
    from { opacity: 0; }
    to { opacity: 1; }
  }
  
  @keyframes slideIn {
    from { 
      opacity: 0;
      transform: translateY(-20px) scale(0.95);
    }
    to { 
      opacity: 1;
      transform: translateY(0) scale(1);
    }
  }
  

  
  /* 響應式設計 */
  @media (max-width: 768px) {
    .modal-content {
      width: 95%;
      margin: 20px;
      max-height: 85vh;
    }
    
    .item-row {
      padding: 12px;
    }
    
    .item-name {
      font-size: 14px;
    }
    
    .item-quantities {
      flex-direction: column;
      gap: 6px;
    }
    
    .quantity-item {
      padding: 6px;
    }
    
    .quantity-item .label {
      font-size: 9px;
    }
    
    .quantity-item .value {
      font-size: 12px;
      padding: 3px 6px;
    }
  }
  </style>