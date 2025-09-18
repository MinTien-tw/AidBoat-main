<template>
  <teleport to="body">
    <div v-if="visible" class="modal-overlay" @click="closeModal">
                   <div class="modal-content" @click.stop>
               <!-- 標題 -->
               <h2>建立募資需求</h2>
               
               <!-- 災害資訊顯示 -->
               <div v-if="disasterInfo" class="disaster-info">
                 <div class="disaster-header">
                   <i class="fas fa-exclamation-triangle text-warning me-2"></i>
                   <span class="disaster-type">{{ disasterInfo.type }}</span>
                   <span class="disaster-location">{{ disasterInfo.county || disasterInfo.location }}</span>
                 </div>
                 <div v-if="disasterInfo.description" class="disaster-description">
                   {{ disasterInfo.description }}
                 </div>
               </div>
        
        <!-- 表單 -->
        <form @submit.prevent="submitForm">
          <div class="form-layout">
            <!-- 左側：主要欄位 -->
            <div class="left-column">
              <label for="title">標題</label>
              <input 
                id="title"
                v-model="form.title" 
                type="text" 
                placeholder="請輸入標題"
                required
              >
              
              <label for="itemType">需求類型</label>
              <select id="itemType" v-model="form.itemType" required>
                <option value="">請選擇物資類型</option>
                <option value="帳篷">帳篷</option>
                <option value="毛毯">毛毯</option>
                <option value="雨衣">雨衣</option>
                <option value="食物">食物</option>
                <option value="飲用水">飲用水</option>
                <option value="手電筒">手電筒</option>
                <option value="急救包">急救包</option>
                <option value="睡袋">睡袋</option>
                <option value="收音機">收音機</option>
                <option value="保暖衣物">保暖衣物</option>
                <option value="其他">其他</option>
              </select>
              
              <label for="description">描述</label>
              <textarea 
                id="description"
                v-model="form.description" 
                rows="3" 
                placeholder="請描述物資的具體需求、規格或特殊要求..."
                required
              ></textarea>
            </div>
            
            <!-- 右側：數量、單位、日期和緊急程度 -->
            <div class="right-column">
              <label for="quantity">需求數量</label>
              <input 
                id="quantity"
                v-model="form.quantity" 
                type="number" 
                min="1" 
                required
              >
              
              <label for="unit">單位</label>
              <select id="unit" v-model="form.unit" required>
                <option value="">請選擇單位</option>
                <option value="個">個</option>
                <option value="件">件</option>
                <option value="包">包</option>
                <option value="箱">箱</option>
                <option value="瓶">瓶</option>
                <option value="套">套</option>
                <option value="組">組</option>
                <option value="公斤">公斤</option>
                <option value="公升">公升</option>
              </select>
              
              <label for="endDate">截止日期</label>
              <input 
                id="endDate"
                v-model="form.endDate" 
                type="date" 
                required
              >
              
              <label for="urgencyLevel">緊急程度</label>
              <select id="urgencyLevel" v-model="form.urgencyLevel" required>
                <option value="">請選擇緊急程度</option>
                <option value="緊急">緊急</option>
                <option value="高">高</option>
                <option value="中">中</option>
                <option value="低">低</option>
              </select>
            </div>
          </div>
          
          <!-- 提交按鈕 -->
          <button type="submit" class="submit-btn">
            <i class="fas fa-plus me-2"></i>建立需求
          </button>
        </form>
        
        <!-- 關閉按鈕 -->
        <button @click="closeModal" class="close-btn">
          <i class="fas fa-times"></i>
        </button>
      </div>
    </div>
  </teleport>
</template>

<script>
import { ref, watch } from 'vue'

export default {
  name: 'FundraisingModal',
  props: {
    visible: {
      type: Boolean,
      default: false
    },
    disasterInfo: {
      type: Object,
      default: null
    }
  },
  emits: ['close', 'submit'],
  setup(props, { emit }) {
    const form = ref({
      title: '',
      itemType: '',
      quantity: 1,
      unit: '',
      description: '',
      endDate: '',
      urgencyLevel: ''
    })

               // 監聽 visible 變化，重置表單或預填災害資訊
           watch(() => props.visible, (newVal) => {
             if (newVal) {
               if (props.disasterInfo) {
                 prefillFormWithDisasterInfo()
               } else {
                 resetForm()
               }
             }
           })

               const resetForm = () => {
             form.value = {
               title: '',
               itemType: '',
               quantity: 1,
               unit: '',
               description: '',
               endDate: '',
               urgencyLevel: ''
             }
           }
           
           // 根據災害資訊預填表單
           const prefillFormWithDisasterInfo = () => {
             if (!props.disasterInfo) return
             
             const disaster = props.disasterInfo
             
             // 根據災害類型預設物資類型
             let defaultItemType = ''
             let defaultUrgencyLevel = '中'
             
             if (disaster.type === '豪雨') {
               defaultItemType = '帳篷'
               defaultUrgencyLevel = '緊急'
             } else if (disaster.type === '地震') {
               defaultItemType = '帳篷'
               defaultUrgencyLevel = '緊急'
             } else if (disaster.type === '天氣預報') {
               defaultItemType = '保暖衣物'
               defaultUrgencyLevel = '中'
             }
             
             // 根據風險等級調整緊急程度
             if (disaster.riskLevel === '極高') {
               defaultUrgencyLevel = '緊急'
             } else if (disaster.riskLevel === '高') {
               defaultUrgencyLevel = '高'
             } else if (disaster.riskLevel === '低') {
               defaultUrgencyLevel = '低'
             }
             
             // 預填表單
             form.value = {
               title: `${disaster.county || disaster.location} ${disaster.type} 物資需求`,
               itemType: defaultItemType,
               quantity: 1,
               unit: '個',
               description: `基於${disaster.county || disaster.location}地區${disaster.type}災害的物資需求。${disaster.description || ''}`,
               endDate: getDefaultEndDate(),
               urgencyLevel: defaultUrgencyLevel
             }
           }
           
           // 獲取預設截止日期（7天後）
           const getDefaultEndDate = () => {
             const date = new Date()
             date.setDate(date.getDate() + 7)
             return date.toISOString().split('T')[0]
           }

    const closeModal = () => {
      emit('close')
    }

    const submitForm = () => {
      // 表單驗證
      if (!form.value.title || !form.value.itemType || !form.value.quantity || 
          !form.value.unit || !form.value.description || !form.value.endDate || 
          !form.value.urgencyLevel) {
        return
      }

      if (form.value.quantity <= 0) {
        return
      }

      // 發送表單資料
      emit('submit', { ...form.value })
      
      // 關閉彈窗
      closeModal()
    }

    return {
      form,
      closeModal,
      submitForm
    }
  }
}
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
  padding: 35px;
  border-radius: 24px;
  width: 90%;
  max-width: 800px;
  position: relative;
  box-shadow: 0 20px 60px rgba(0, 0, 0, 0.15);
  border: 1px solid rgba(255, 255, 255, 0.2);
  backdrop-filter: blur(20px);
  animation: slideInUp 0.4s ease-out;
}

       /* 標題樣式 */
       .modal-content h2 {
         color: #2c3e50;
         margin-bottom: 20px;
         font-size: 2rem;
         font-weight: 700;
         text-align: center;
         background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
         -webkit-background-clip: text;
         -webkit-text-fill-color: transparent;
         background-clip: text;
       }
       
       /* 災害資訊樣式 */
       .disaster-info {
         background: linear-gradient(135deg, #fff3cd 0%, #ffeaa7 100%);
         border: 1px solid #ffc107;
         border-radius: 16px;
         padding: 20px;
         margin-bottom: 25px;
         box-shadow: 0 4px 15px rgba(255, 193, 7, 0.2);
       }
       
       .disaster-header {
         display: flex;
         align-items: center;
         margin-bottom: 10px;
         font-size: 16px;
         font-weight: 600;
       }
       
       .disaster-type {
         background: linear-gradient(135deg, #ff6b6b 0%, #ee5a24 100%);
         color: white;
         padding: 6px 12px;
         border-radius: 20px;
         margin-right: 10px;
         font-size: 14px;
         font-weight: 600;
       }
       
       .disaster-location {
         background: linear-gradient(135deg, #4ecdc4 0%, #44a08d 100%);
         color: white;
         padding: 6px 12px;
         border-radius: 20px;
         font-size: 14px;
         font-weight: 600;
       }
       
       .disaster-description {
         color: #856404;
         font-size: 14px;
         line-height: 1.5;
         margin-top: 10px;
         padding: 10px;
         background: rgba(255, 255, 255, 0.6);
         border-radius: 8px;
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
  border: none;
}

.close-btn:hover {
  color: #e74c3c;
  background: rgba(231, 76, 60, 0.1);
  transform: rotate(90deg);
}

/* 表單樣式 */
form {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

/* 表單佈局 */
.form-layout {
  display: flex;
  gap: 20px;
  margin-bottom: 30px;
}

.left-column,
.right-column {
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: 10px;
}

/* 標籤樣式 */
label {
  display: block;
  margin-bottom: 8px;
  color: #2c3e50;
  font-size: 16px;
  font-weight: 600;
  letter-spacing: 0.5px;
}

/* 輸入框樣式 */
input, textarea, select {
  width: 100%;
  padding: 16px 20px;
  border: 2px solid #e1e8ed;
  border-radius: 16px;
  font-size: 15px;
  outline: none;
  transition: all 0.3s ease;
  background: rgba(255, 255, 255, 0.8);
  box-sizing: border-box;
  font-family: inherit;
}

input:focus, textarea:focus, select:focus {
  border-color: #667eea;
  background: white;
  box-shadow: 0 0 0 4px rgba(102, 126, 234, 0.1);
  transform: translateY(-2px);
}

/* 文字區域特殊樣式 */
textarea {
  min-height: 150px;
  resize: vertical;
  line-height: 1.5;
}

/* 提交按鈕樣式 */
.submit-btn {
  margin-top: 30px;
  padding: 16px 32px;
  background: linear-gradient(135deg, #56ab2f 0%, #a8e6cf 100%);
  color: white;
  border: none;
  cursor: pointer;
  border-radius: 16px;
  font-size: 16px;
  font-weight: 600;
  transition: all 0.3s ease;
  box-shadow: 0 8px 25px rgba(86, 171, 47, 0.3);
  text-transform: uppercase;
  letter-spacing: 1px;
}

.submit-btn:hover {
  transform: translateY(-3px);
  box-shadow: 0 12px 35px rgba(86, 171, 47, 0.4);
  background: linear-gradient(135deg, #4a9a25 0%, #96d4b8 100%);
}

.submit-btn:active {
  transform: translateY(-1px);
}

/* 動畫效果 */
@keyframes fadeIn {
  from {
    opacity: 0;
  }
  to {
    opacity: 1;
  }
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

/* 響應式設計 */
@media (max-width: 768px) {
  .modal-content {
    padding: 30px 20px;
    margin: 20px;
    width: calc(100% - 40px);
    max-width: none;
  }
  
           .modal-content h2 {
           font-size: 1.5rem;
           margin-bottom: 20px;
         }
         
         .disaster-info {
           padding: 15px;
           margin-bottom: 20px;
         }
         
         .disaster-header {
           font-size: 14px;
         }
         
         .disaster-type,
         .disaster-location {
           padding: 4px 8px;
           font-size: 12px;
         }
  
  .form-layout {
    flex-direction: column;
    gap: 15px;
  }

  .left-column,
  .right-column {
    width: 100%;
  }
  
  input, textarea, select {
    padding: 14px 16px;
    font-size: 14px;
  }
  
  .submit-btn {
    padding: 14px 24px;
    font-size: 14px;
  }
  
  .close-btn {
    top: 15px;
    right: 20px;
    width: 35px;
    height: 35px;
    font-size: 24px;
  }
}

@media (max-width: 480px) {
  .modal-content {
    padding: 25px 15px;
    margin: 15px;
    width: calc(100% - 30px);
  }
  
           .modal-content h2 {
           font-size: 1.3rem;
           margin-bottom: 15px;
         }
         
         .disaster-info {
           padding: 12px;
           margin-bottom: 15px;
         }
         
         .disaster-header {
           font-size: 13px;
         }
         
         .disaster-type,
         .disaster-location {
           padding: 3px 6px;
           font-size: 11px;
         }
  
  .form-layout {
    gap: 12px;
  }
  
  input, textarea, select {
    padding: 12px 14px;
    font-size: 13px;
  }
  
  .submit-btn {
    padding: 12px 20px;
    font-size: 13px;
  }
}
</style>

