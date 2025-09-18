<template>
  <div v-if="showModal" class="modal-overlay" @click.self="closeModal">
    <div class="modal-content">
      <span class="close-btn" @click="closeModal()">&times;</span>
      
      <h2>{{ isShowTitle }}</h2>
      
      <form @submit.prevent="submitForm">
        <!-- 基本資訊 -->
        <div class="form-section">
          <h3 class="section-title">基本資訊</h3>
          <div class="form-layout">
            <div class="left-column">
              <label for="itemName">需求名稱:</label>
              <input type="text" id="itemName" v-model="form.title" required>
              
              <label for="demandDescription">需求描述：</label>
              <textarea id="demandDescription" v-model="form.description" required></textarea>
              
              <label for="demandStatus">需求狀態: <span v-if="props.mode === 'insert'" style="color: #667eea; font-size: 14px;">(新增預設為啟用)</span></label>
              <select id="demandStatus" v-model="form.status" required :disabled="props.mode === 'insert'">
                <option :value="true">啟用</option>
                <option :value="false">停用</option>
              </select>
            </div>
            
            <div class="right-column">
              <label for="startDate">需求開始日期:</label>
              <input type="date" id="startDate" v-model="form.start_date" required>
              
              <label for="endDate">需求結束日期:</label>
              <input type="date" id="endDate" v-model="form.end_date" required>
            </div>
          </div>
        </div>

        <!-- 聯絡資訊 -->
        <div class="form-section">
          <h3 class="section-title">聯絡資訊</h3>
          <div class="form-layout">
            <div class="left-column">
              <label for="person">需求人:</label>
              <input type="text" id="person" v-model="form.person" required>
              
              <label for="phone">需求人電話:</label>
              <input type="text" id="phone" v-model="form.phone" required>
            </div>
            
            <div class="right-column">
              <label for="email">需求人信箱:</label>
              <input type="email" id="email" v-model="form.email" required>
              
              <label for="address">需求人地址:</label>
              <input type="text" id="address" v-model="form.address" required>
            </div>
          </div>
        </div>

        <!-- 需求項目 -->
        <div class="form-section">
          <h3 class="section-title">
            需求項目
            <button type="button" class="add-item-btn" @click="addDemandItem">
              <i class="fas fa-plus"></i>
              新增項目
            </button>
          </h3>
          <div class="demand-items-container">
            <div v-for="(item, index) in form.demandItems" :key="index" class="demand-item">
              <div class="item-header">
                <span class="item-number">項目 {{ index + 1 }}</span>
                <button type="button" class="remove-item-btn" @click="removeDemandItem(index)" v-if="form.demandItems.length > 1">
                  <i class="fas fa-trash"></i>
                </button>
              </div>
              <div class="item-fields">
                <div class="field-group">
                  <label :for="'itemId' + index">物資品項:</label>
                  <select :id="'itemId' + index" v-model="item.itemId" required>
                    <option value="">請選擇物資品項</option>
                    <option v-for="availableItem in availableItems" :key="availableItem.id" :value="availableItem.id">
                      {{ availableItem.name }} ({{ availableItem.unit }})
                    </option>
                  </select>
                </div>
                <div class="field-group">
                  <label :for="'neededQuantity' + index">需求數量:</label>
                  <input type="number" :id="'neededQuantity' + index" v-model="item.neededQuantity" min="1" required>
                </div>
              </div>
            </div>
          </div>
        </div>

        <!-- 相關圖片 -->
        <div class="form-section">
          <h3 class="section-title">相關圖片</h3>
          <div class="image-upload-section" @click="document.getElementById('itemImage').click()">
            <input type="file" id="itemImage" @change="handleFileChange" accept="image/*" class="file-input">
            <div class="image-preview-container">
              <img 
                v-if="form.image" 
                :src="form.image" 
                :alt="form.title || '需求圖片'"
                class="image-preview"
                @load="onImageLoad"
                @error="onImageError"
              />
              <div v-else class="no-image-placeholder">
                <i class="fas fa-cloud-upload-alt"></i>
                <span>點擊選擇圖片</span>
                <small>支援 JPG、PNG、GIF 格式</small>
              </div>
            </div>
          </div>
          <div v-if="form.image" class="image-actions">
            <button type="button" class="remove-image-btn" @click="removeImage">
              <i class="fas fa-trash"></i>
              移除圖片
            </button>
          </div>
        </div>
        
        <button type="submit" class="submit-btn">{{ buttonText }}</button>
      </form>
    </div>
  </div>
</template>
  
<script setup>
  import { ref, onMounted, watch } from 'vue';
  import { createDemand, updateDemand } from '@/services/demends-api';
  import { findAllItems } from '@/services/items-api';
  import Swal from 'sweetalert2';
  const emits = defineEmits(["insert", "edit", "close"]);

  // 接收父元件傳過來的資料
  const props = defineProps({
    visible: {
      type: Boolean,
      default: false
    },
    isShowTitle: String,
    buttonText: String,
    mode: {
      type: String,
      default: 'insert',
    },
    demand: {
      type: Object,
      default: null
    },
  });
  
  const showModal = ref(false);
  const availableItems = ref([]);
  
  // 監聽 visible prop 的變化
  watch(() => props.visible, (newVisible) => {
    if (newVisible) {
      openModal(props.mode, props.demand);
    } else {
      showModal.value = false;
    }
  });
  
  // 監聽 mode 和 demand 的變化
  watch([() => props.mode, () => props.demand], ([newMode, newDemand]) => {
    if (props.visible && showModal.value) {
      openModal(newMode, newDemand);
    }
  });
  
  onMounted( () => {
     loadAvailableItems();
  });
  
  const form = ref({
    title: "",
    description: "",
    start_date: "",
    end_date: "",
    status: true,
    person: "",
    phone: "",
    email: "",
    address: "",
    image: "",
    demandItems: [
      { itemId: "", neededQuantity: 1 }
    ]
  });

  // 載入可用的物資品項
  const loadAvailableItems = async () => {
    try {
      const response = await findAllItems();
      availableItems.value = response.items.filter(item => item.status === true);
      console.log('載入物資品項:', availableItems.value);
    } catch (error) {
      console.error('載入物資品項失敗:', error);
    }
  };
  
  const openModal = (mode = 'insert', demand = null) => {
    if(mode === 'edit' && demand) {
      console.log('編輯模式，準備填入資料:', demand);

      // 編輯模式下，將圖片資料轉換為base64
      let imageData = "";
      if(demand.image){
        imageData = `data:image/webp;base64,${demand.image}`;
      }
      
      // 處理日期格式，確保符合 HTML date input 的格式 (YYYY-MM-DD)
      const formatDate = (dateString) => {
        if (!dateString) return "";
        const date = new Date(dateString);
        if (isNaN(date.getTime())) return "";
        return date.toISOString().split('T')[0];
      };

      // 處理需求項目
      let demandItems = [{ itemId: "", neededQuantity: 1 }];
      if (demand.demandItems && demand.demandItems.length > 0) {
        demandItems = demand.demandItems.map(item => ({
          itemId: item.itemId || "",
          neededQuantity: item.neededQuantity || 1
        }));
      }

      form.value = {
        title: demand.title || "",
        description: demand.description || "",
        start_date: formatDate(demand.start_date),
        end_date: formatDate(demand.end_date),
        person: demand.person || "",
        phone: demand.phone || "",
        email: demand.email || "",
        address: demand.address || "",
        status: demand.status === true ? true : false,
        image: imageData,
        demandItems: demandItems
      }
      
      console.log('編輯模式表單資料已填入:', form.value);
    } else {
      resetForm();
    }

    showModal.value = true;
  };

  const closeModal = () => {
    showModal.value = false;
    resetForm();
    emits('close');
  };
  
  const resetForm = () => {
    form.value = {
      title: "",
      description: "",
      start_date: "",
      end_date: "",
      person: "",
      phone: "",
      email: "",
      address: "",
      status: true,
      image: "",
      demandItems: [
        { itemId: "", neededQuantity: 1 }
      ]
    };
  };

  // 新增需求項目
  const addDemandItem = () => {
    form.value.demandItems.push({
      itemId: "",
      neededQuantity: 1
    });
  };

  // 移除需求項目
  const removeDemandItem = (index) => {
    if (form.value.demandItems.length > 1) {
      form.value.demandItems.splice(index, 1);
    }
  };
  
  const handleFileChange = (e) => {
    // 取得選擇的檔案
    const file = e.target.files[0];
    if(file){
      const reader = new FileReader();
      reader.onload = (event) => {
        form.value.image = event.target.result;
        console.log(form.value.image);
      };
      reader.readAsDataURL(file);
    }
  };

  // 圖片載入成功
  const onImageLoad = () => {
    console.log('圖片載入成功');
  };

  // 圖片載入失敗
  const onImageError = () => {
    console.log('圖片載入失敗');
  };

  // 移除圖片
  const removeImage = () => {
    form.value.image = "";
    // 清空 file input
    const fileInput = document.getElementById('itemImage');
    if (fileInput) {
      fileInput.value = '';
    }
  };

  const submitForm = async () => {
    try {
      console.log('提交表單，模式:', props.mode);
      console.log('表單資料:', form.value);
      
      // 表單驗證
      if (!form.value.title || !form.value.description || !form.value.start_date || !form.value.end_date || !form.value.person || !form.value.email || !form.value.address) {
        Swal.fire({
          title: '表單驗證失敗',
          text: '請填寫所有必填欄位',
          icon: 'warning',
        });
        return;
      }

      // 驗證需求項目
      if (!form.value.demandItems || form.value.demandItems.length === 0) {
        Swal.fire({
          title: '表單驗證失敗',
          text: '至少需要一個需求項目',
          icon: 'warning',
        });
        return;
      }

      for (let i = 0; i < form.value.demandItems.length; i++) {
        const item = form.value.demandItems[i];
        if (!item.itemId || !item.neededQuantity || item.neededQuantity < 1) {
          Swal.fire({
            title: '表單驗證失敗',
            text: `請完整填寫第 ${i + 1} 個需求項目`,
            icon: 'warning',
          });
          return;
        }
      }
      
      if(props.mode === 'edit' && props.demand) {
        console.log('編輯模式，物品ID:', props.demand.id);
        console.log('編輯帶入', form.value);
        await updateDemand(props.demand.id, form.value);
        closeModal();
        resetForm();
        emits('edit', form.value);
        Swal.fire({
          title: '編輯成功',
          icon: 'success',
        });
      } else if(props.mode === 'insert') {
        console.log('新增模式，準備呼叫 createDemand');
        const result = await createDemand(form.value);
        console.log('新增結果:', result);
        closeModal();
        resetForm();
        emits('insert');
        Swal.fire({
          title: '新增成功',
          icon: 'success',
        });
      }
    } catch (error) {
      console.error(props.mode === 'edit' ? '編輯失敗' : '新增失敗', error);
      console.error('錯誤詳情:', error.response?.data || error.message);
      Swal.fire({
        title: '操作失敗',
        text: error.response?.data?.message || error.message || '請檢查資料是否正確',
        icon: 'error',
      });
    }
  };

  // 暴露openModal和closeModal方法，讓外部可以呼叫
  defineExpose({
    openModal,
    closeModal,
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
  padding: 20px 35px;
  border-radius: 24px;
  width: 90%;
  max-width: 800px;
  max-height: 90vh;
  position: relative;
  box-shadow: 0 20px 60px rgba(0, 0, 0, 0.15);
  border: 1px solid rgba(255, 255, 255, 0.2);
  backdrop-filter: blur(20px);
  animation: slideInUp 0.4s ease-out;
  overflow-y: auto;
}

/* 標題樣式 */
.modal-content h2 {
  color: #2c3e50;
  margin-bottom: 10px;
  font-size: 2rem;
  font-weight: 700;
  text-align: center;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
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

/* 懸停效果 */
input:hover, textarea:hover, select:hover {
  border-color: #bdc3c7;
  background: rgba(255, 255, 255, 0.9);
}

/* 焦點樣式增強 */
input:focus, textarea:focus, select:focus {
  border-color: #667eea;
  background: white;
  box-shadow: 0 0 0 4px rgba(102, 126, 234, 0.1), 0 8px 25px rgba(0, 0, 0, 0.1);
}

/* 表單驗證樣式 */
input:invalid, textarea:invalid, select:invalid {
  border-color: #e74c3c;
  background: rgba(231, 76, 60, 0.05);
}

input:valid, textarea:valid, select:valid {
  border-color: #27ae60;
  background: rgba(39, 174, 96, 0.05);
}

/* 載入狀態 */
.submit-btn:disabled {
  opacity: 0.6;
  cursor: not-allowed;
  transform: none;
}

/* 禁用狀態樣式 */
select:disabled {
  background-color: #f8f9fa;
  color: #6c757d;
  cursor: not-allowed;
  opacity: 0.7;
}

select:disabled:hover {
  border-color: #e1e8ed;
  background-color: #f8f9fa;
  transform: none;
  box-shadow: none;
}

/* 圖片上傳區域 */
.image-upload-section {
  position: relative;
  border: 2px dashed #e1e8ed;
  border-radius: 16px;
  padding: 15px;
  text-align: center;
  cursor: pointer;
  transition: all 0.3s ease;
  background: rgba(255, 255, 255, 0.8);
  box-sizing: border-box;
}

.image-upload-section:hover {
  border-color: #667eea;
  background: rgba(102, 126, 234, 0.05);
  transform: translateY(-2px);
  box-shadow: 0 8px 25px rgba(102, 126, 234, 0.1);
}

.file-input {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  opacity: 0;
  cursor: pointer;
  z-index: 1;
}

.image-preview-container {
  position: relative;
  width: 100%;
  height: 170px;
  border-radius: 12px;
  overflow: hidden;
  display: flex;
  justify-content: center;
  align-items: center;
  background: linear-gradient(135deg, #f8f9fa 0%, #e9ecef 100%);
  border: 1px solid rgba(102, 126, 234, 0.1);
  transition: all 0.3s ease;
}

.image-preview-container:hover {
  background: linear-gradient(135deg, #f1f5f9 0%, #e2e8f0 100%);
  border-color: rgba(102, 126, 234, 0.2);
}

.image-preview {
  display: block;
  max-width: 100%;
  max-height: 100%;
  object-fit: contain;
  border-radius: 12px;
  transition: all 0.3s ease;
  box-shadow: 0 4px 15px rgba(0, 0, 0, 0.1);
}

.image-preview:hover {
  transform: scale(1.02);
  box-shadow: 0 6px 20px rgba(0, 0, 0, 0.15);
}

.no-image-placeholder {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  color: #95a5a6;
  font-size: 13px;
  padding: 15px;
  text-align: center;
}

.no-image-placeholder i {
  font-size: 36px;
  margin-bottom: 8px;
  color: #cbd5e1;
  transition: all 0.3s ease;
}

.image-upload-section:hover .no-image-placeholder i {
  color: #667eea;
  transform: scale(1.1);
}

.no-image-placeholder span {
  font-weight: 600;
  margin-bottom: 4px;
  color: #64748b;
  font-size: 13px;
}

.no-image-placeholder small {
  color: #94a3b8;
  font-size: 11px;
}

.image-actions {
  margin-top: 12px;
  display: flex;
  justify-content: center;
  gap: 8px;
}

.remove-image-btn {
  padding: 8px 15px;
  background: linear-gradient(135deg, #e74c3c 0%, #c0392b 100%);
  color: white;
  border: none;
  border-radius: 12px;
  font-size: 13px;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.3s ease;
  box-shadow: 0 4px 15px rgba(231, 76, 60, 0.2);
  display: flex;
  align-items: center;
  gap: 6px;
}

.remove-image-btn:hover {
  background: linear-gradient(135deg, #c0392b 0%, #a93229 100%);
  transform: translateY(-2px);
  box-shadow: 0 6px 20px rgba(231, 76, 60, 0.3);
}

.remove-image-btn:active {
  transform: translateY(-1px);
}

.remove-image-btn i {
  font-size: 11px;
}

/* 圖片載入/錯誤處理 */
.image-preview-container img {
  transition: opacity 0.3s ease;
}

.image-preview-container img.loading {
  opacity: 0.5;
}

.image-preview-container img.error {
  opacity: 0.7;
  filter: grayscale(100%);
}

.image-preview-container img.loaded {
  opacity: 1;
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
    max-height: 95vh;
  }
  
  .modal-content h2 {
    font-size: 1.5rem;
    margin-bottom: 25px;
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
  
  .image-preview-container {
    height: 170px;
  }
  
  .no-image-placeholder i {
    font-size: 32px;
  }
  
  .remove-image-btn {
    padding: 6px 12px;
    font-size: 12px;
  }
}

@media (max-width: 480px) {
  .modal-content {
    padding: 25px 15px;
    margin: 15px;
    width: calc(100% - 30px);
    max-height: 98vh;
  }
  
  .modal-content h2 {
    font-size: 1.3rem;
    margin-bottom: 20px;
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
  
  .image-preview-container {
    height: 100px;
  }
  
  .no-image-placeholder {
    font-size: 12px;
  }
  
  .no-image-placeholder i {
    font-size: 28px;
  }
  
  .remove-image-btn {
    padding: 5px 10px;
    font-size: 11px;
  }
  
  /* 響應式圖片上傳 */
  .image-preview-container {
    height: 150px;
  }
  
  .no-image-placeholder i {
    font-size: 36px;
  }
  
  .remove-image-btn {
    padding: 8px 15px;
    font-size: 13px;
  }
}

@media (max-width: 480px) {
  .modal-content {
    padding: 25px 15px;
    margin: 15px;
    width: calc(100% - 30px);
    max-height: 98vh;
  }
  
  .modal-content h2 {
    font-size: 1.3rem;
    margin-bottom: 20px;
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
  
  .image-preview-container {
    height: 120px;
  }
  
  .no-image-placeholder {
    font-size: 13px;
  }
  
  .no-image-placeholder i {
    font-size: 32px;
  }
  
  .remove-image-btn {
    padding: 6px 12px;
    font-size: 12px;
  }
}

/* 新增的樣式：表單分區和需求項目 */
.form-section {
  margin-bottom: 30px;
  padding: 20px;
  background: rgba(255, 255, 255, 0.6);
  border-radius: 16px;
  border: 1px solid rgba(102, 126, 234, 0.1);
  backdrop-filter: blur(10px);
}

.section-title {
  color: #2c3e50;
  font-size: 1.3rem;
  font-weight: 600;
  margin-bottom: 20px;
  padding-bottom: 10px;
  border-bottom: 2px solid rgba(102, 126, 234, 0.2);
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.add-item-btn {
  padding: 8px 16px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
  border: none;
  border-radius: 12px;
  font-size: 13px;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.3s ease;
  box-shadow: 0 4px 15px rgba(102, 126, 234, 0.2);
  display: flex;
  align-items: center;
  gap: 6px;
}

.add-item-btn:hover {
  background: linear-gradient(135deg, #5a6fd8 0%, #6a4190 100%);
  transform: translateY(-2px);
  box-shadow: 0 6px 20px rgba(102, 126, 234, 0.3);
}

.add-item-btn i {
  font-size: 11px;
}

.demand-items-container {
  display: flex;
  flex-direction: column;
  gap: 15px;
}

.demand-item {
  padding: 20px;
  background: rgba(255, 255, 255, 0.8);
  border-radius: 12px;
  border: 1px solid rgba(102, 126, 234, 0.15);
  transition: all 0.3s ease;
}

.demand-item:hover {
  border-color: rgba(102, 126, 234, 0.3);
  box-shadow: 0 4px 15px rgba(102, 126, 234, 0.1);
  transform: translateY(-2px);
}

.item-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 15px;
  padding-bottom: 10px;
  border-bottom: 1px solid rgba(102, 126, 234, 0.1);
}

.item-number {
  color: #667eea;
  font-weight: 600;
  font-size: 14px;
}

.remove-item-btn {
  padding: 6px 12px;
  background: linear-gradient(135deg, #e74c3c 0%, #c0392b 100%);
  color: white;
  border: none;
  border-radius: 8px;
  font-size: 12px;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.3s ease;
  box-shadow: 0 2px 10px rgba(231, 76, 60, 0.2);
  display: flex;
  align-items: center;
  gap: 4px;
}

.remove-item-btn:hover {
  background: linear-gradient(135deg, #c0392b 0%, #a93229 100%);
  transform: translateY(-1px);
  box-shadow: 0 4px 15px rgba(231, 76, 60, 0.3);
}

.remove-item-btn i {
  font-size: 10px;
}

.item-fields {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 15px;
}

.field-group {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.field-group label {
  font-size: 14px;
  font-weight: 600;
  color: #2c3e50;
}

.field-group input,
.field-group select {
  padding: 12px 16px;
  font-size: 14px;
}

/* 響應式設計 - 需求項目 */
@media (max-width: 768px) {
  .form-section {
    padding: 15px;
    margin-bottom: 20px;
  }
  
  .section-title {
    font-size: 1.2rem;
    flex-direction: column;
    gap: 10px;
    align-items: flex-start;
  }
  
  .add-item-btn {
    padding: 6px 12px;
    font-size: 12px;
  }
  
  .demand-item {
    padding: 15px;
  }
  
  .item-fields {
    grid-template-columns: 1fr;
    gap: 12px;
  }
  
  .field-group input,
  .field-group select {
    padding: 10px 14px;
    font-size: 13px;
  }
}

@media (max-width: 480px) {
  .form-section {
    padding: 12px;
    margin-bottom: 15px;
  }
  
  .section-title {
    font-size: 1.1rem;
    margin-bottom: 15px;
  }
  
  .add-item-btn {
    padding: 5px 10px;
    font-size: 11px;
  }
  
  .demand-item {
    padding: 12px;
  }
  
  .item-header {
    margin-bottom: 12px;
  }
  
  .field-group input,
  .field-group select {
    padding: 8px 12px;
    font-size: 12px;
  }
}
</style>
