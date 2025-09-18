<template>
  <div class="demand-form-container">
    <!-- 頁面標題和返回按鈕 -->
    <div class="form-header">
      <button class="back-btn" @click="goBack">
        <i class="fas fa-arrow-left"></i>
        返回需求列表
      </button>
      <h1 class="form-title">{{ isEditMode ? '編輯需求' : '新增需求' }}</h1>
    </div>

    <!-- 步驟導航 -->
    <div v-if="!isEditMode" class="steps-navigation">
      <div 
        v-for="(step, index) in steps" 
        :key="index"
        :class="['step-item', { 
          'active': currentStep === index,
          'completed': currentStep > index,
          'disabled': currentStep < index
        }]"
        @click="goToStep(index)"
      >
        <div class="step-number">{{ index + 1 }}</div>
        <div class="step-label">{{ step.label }}</div>
      </div>
    </div>

    <!-- 表單內容 -->
    <div class="form-content">
      <!-- 範例資料按鈕 -->
      <div v-if="!isEditMode && currentStep < 3" class="demo-section">
        <button type="button" class="demo-btn" @click="fillDemoData">
          <i class="fas fa-magic"></i>
          {{ getDemoButtonText() }}
        </button>
        <p class="demo-hint">{{ getDemoHintText() }}</p>
      </div>
      
      <!-- 編輯模式：顯示所有步驟 -->
      <div v-if="isEditMode" class="edit-mode-content">
        <!-- 步驟 1：基本資訊 -->
        <div class="step-content">
          <h2 class="step-title">基本資訊</h2>
          <div class="form-grid">
            <div class="form-group">
              <label for="title">需求名稱 *</label>
              <input 
                type="text" 
                id="title" 
                v-model="form.title" 
                placeholder="請輸入需求名稱"
                required
              >
            </div>
            
            <div class="form-group">
              <label for="status">需求狀態 *</label>
              <select id="status" v-model="form.status" required>
                <option :value="true">啟用</option>
                <option :value="false">停用</option>
              </select>
            </div>
            
            <div class="form-group full-width">
              <label for="description">需求描述 *</label>
              <textarea 
                id="description" 
                v-model="form.description" 
                placeholder="請詳細描述需求內容..."
                rows="4"
                maxlength="500"
                required
              ></textarea>
              <div class="char-counter">
                <span :class="{ 'warning': form.description.length > 400, 'danger': form.description.length > 480 }">
                  {{ form.description.length }}/500 字
                </span>
                <small v-if="form.description.length > 400" class="char-warning">
                  ⚠️ 接近字數限制
                </small>
              </div>
            </div>
            
            <div class="form-group">
              <label for="start_date">開始日期 *</label>
              <input type="date" id="start_date" v-model="form.start_date" required>
            </div>
            
            <div class="form-group">
              <label for="end_date">結束日期 *</label>
              <input type="date" id="end_date" v-model="form.end_date" required>
            </div>
          </div>
        </div>

        <!-- 步驟 2：聯絡資訊 -->
        <div class="step-content">
          <h2 class="step-title">聯絡資訊</h2>
          <div class="form-grid">
            <div class="form-group">
              <label for="person">需求人 *</label>
              <input 
                type="text" 
                id="person" 
                v-model="form.person" 
                placeholder="請輸入需求人姓名"
                required
              >
            </div>
            
            <div class="form-group">
              <label for="phone">聯絡電話 *</label>
              <input 
                type="tel" 
                id="phone" 
                v-model="form.phone" 
                placeholder="請輸入聯絡電話"
                required
              >
            </div>
            
            <div class="form-group">
              <label for="email">電子信箱 *</label>
              <input 
                type="email" 
                id="email" 
                v-model="form.email" 
                placeholder="請輸入電子信箱"
                required
              >
            </div>
            
            <div class="form-group full-width">
              <label for="address">聯絡地址 *</label>
              <input 
                type="text" 
                id="address" 
                v-model="form.address" 
                placeholder="請輸入完整地址"
                required
              >
            </div>
          </div>
        </div>

        <!-- 步驟 3：需求項目 -->
        <div class="step-content">
          <h2 class="step-title">
            需求項目
            <button type="button" class="add-item-btn" @click="addDemandItem">
              <i class="fas fa-plus"></i>
              新增項目
            </button>
          </h2>
          
          <div class="demand-items-container">
            <div v-for="(item, index) in form.demandItems" :key="index" class="demand-item">
              <div class="item-header">
                <span class="item-number">項目 {{ index + 1 }}</span>
                <button 
                  type="button" 
                  class="remove-item-btn" 
                  @click="removeDemandItem(index)"
                  v-if="form.demandItems.length > 1"
                >
                  <i class="fas fa-trash"></i>
                </button>
              </div>
              
              <div class="item-fields">
                <div class="field-group">
                  <label :for="'itemId' + index">物資品項 *</label>
                  <select :id="'itemId' + index" v-model="item.itemId" required>
                    <option value="">請選擇物資品項</option>
                    <option 
                      v-for="availableItem in availableItems" 
                      :key="availableItem.id" 
                      :value="availableItem.id"
                    >
                      {{ availableItem.name }} ({{ availableItem.unit }})
                    </option>
                  </select>
                </div>
                
                <div class="field-group">
                  <label :for="'neededQuantity' + index">需求數量 *</label>
                  <input 
                    type="number" 
                    :id="'neededQuantity' + index" 
                    v-model="item.neededQuantity" 
                    min="1" 
                    required
                    placeholder="請輸入數量"
                  >
                </div>
              </div>
            </div>
          </div>
        </div>

        <!-- 步驟 4：相關圖片 -->
        <div class="step-content">
          <h2 class="step-title">相關圖片</h2>
          <div class="image-upload-section">
            <div class="upload-area" @click="triggerFileInput">
              <input 
                type="file" 
                ref="fileInput" 
                @change="handleFileChange" 
                accept="image/*" 
                class="file-input"
              >
              
              <div v-if="!form.image" class="upload-placeholder">
                <i class="fas fa-cloud-upload-alt"></i>
                <h3>點擊上傳圖片</h3>
                <p>支援 JPG、PNG、GIF 格式</p>
                <small>圖片大小建議不超過 5MB</small>
              </div>
              
              <div v-else class="image-preview">
                <img :src="form.image" :alt="form.title || '需求圖片'" />
                <div class="image-overlay">
                  <button type="button" class="remove-image-btn" @click="removeImage">
                    <i class="fas fa-trash"></i>
                    移除圖片
                  </button>
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>

      <!-- 新增模式：分步驟顯示 -->
      <div v-else>
        <!-- 步驟 1：基本資訊 -->
        <div v-if="currentStep === 0" class="step-content">
          <h2 class="step-title">基本資訊</h2>
          <div class="form-grid">
            <div class="form-group">
              <label for="title">需求名稱 *</label>
              <input 
                type="text" 
                id="title" 
                v-model="form.title" 
                placeholder="請輸入需求名稱"
                required
              >
            </div>
            
            <div class="form-group">
              <label for="status">需求狀態 *</label>
              <select id="status" v-model="form.status" required>
                <option :value="true">啟用</option>
                <option :value="false">停用</option>
              </select>
              <small class="form-hint">新增預設為啟用</small>
            </div>
            
            <div class="form-group full-width">
              <label for="description">需求描述 *</label>
              <textarea 
                id="description" 
                v-model="form.description" 
                placeholder="請詳細描述需求內容..."
                rows="4"
                maxlength="500"
                required
              ></textarea>
              <div class="char-counter">
                <span :class="{ 'warning': form.description.length > 400, 'danger': form.description.length > 480 }">
                  {{ form.description.length }}/500 字
                </span>
                <small v-if="form.description.length > 400" class="char-warning">
                  ⚠️ 接近字數限制
                </small>
              </div>
            </div>
            
            <div class="form-group">
              <label for="start_date">開始日期 *</label>
              <input type="date" id="start_date" v-model="form.start_date" required>
            </div>
            
            <div class="form-group">
              <label for="end_date">結束日期 *</label>
              <input type="date" id="end_date" v-model="form.end_date" required>
            </div>
          </div>
        </div>

        <!-- 步驟 2：聯絡資訊 -->
        <div v-if="currentStep === 1" class="step-content">
          <h2 class="step-title">聯絡資訊</h2>
          <div class="form-grid">
            <div class="form-group">
              <label for="person">需求人 *</label>
              <input 
                type="text" 
                id="person" 
                v-model="form.person" 
                placeholder="請輸入需求人姓名"
                required
              >
            </div>
            
            <div class="form-group">
              <label for="phone">聯絡電話 *</label>
              <input 
                type="tel" 
                id="phone" 
                v-model="form.phone" 
                placeholder="請輸入聯絡電話"
                required
              >
            </div>
            
            <div class="form-group">
              <label for="email">電子信箱 *</label>
              <input 
                type="email" 
                id="email" 
                v-model="form.email" 
                placeholder="請輸入電子信箱"
                required
              >
            </div>
            
            <div class="form-group full-width">
              <label for="address">聯絡地址 *</label>
              <input 
                type="text" 
                id="address" 
                v-model="form.address" 
                placeholder="請輸入完整地址"
                required
              >
            </div>
          </div>
        </div>

        <!-- 步驟 3：需求項目 -->
        <div v-if="currentStep === 2" class="step-content">
          <h2 class="step-title">
            需求項目
            <button type="button" class="add-item-btn" @click="addDemandItem">
              <i class="fas fa-plus"></i>
              新增項目
            </button>
          </h2>
          
          <div class="demand-items-container">
            <div v-for="(item, index) in form.demandItems" :key="index" class="demand-item">
              <div class="item-header">
                <span class="item-number">項目 {{ index + 1 }}</span>
                <button 
                  type="button" 
                  class="remove-item-btn" 
                  @click="removeDemandItem(index)"
                  v-if="form.demandItems.length > 1"
                >
                  <i class="fas fa-trash"></i>
                </button>
              </div>
              
              <div class="item-fields">
                <div class="field-group">
                  <label :for="'itemId' + index">物資品項 *</label>
                  <select :id="'itemId' + index" v-model="item.itemId" required>
                    <option value="">請選擇物資品項</option>
                    <option 
                      v-for="availableItem in availableItems" 
                      :key="availableItem.id" 
                      :value="availableItem.id"
                    >
                      {{ availableItem.name }} ({{ availableItem.unit }})
                    </option>
                  </select>
                </div>
                
                <div class="field-group">
                  <label :for="'neededQuantity' + index">需求數量 *</label>
                  <input 
                    type="number" 
                    :id="'neededQuantity' + index" 
                    v-model="item.neededQuantity" 
                    min="1" 
                    required
                    placeholder="請輸入數量"
                  >
                </div>
              </div>
            </div>
          </div>
        </div>

        <!-- 步驟 4：相關圖片 -->
        <div v-if="currentStep === 3" class="step-content">
          <h2 class="step-title">相關圖片</h2>
          <div class="image-upload-section">
            <div class="upload-area" @click="triggerFileInput">
              <input 
                type="file" 
                ref="fileInput" 
                @change="handleFileChange" 
                accept="image/*" 
                class="file-input"
              >
              
              <div v-if="!form.image" class="upload-placeholder">
                <i class="fas fa-cloud-upload-alt"></i>
                <h3>點擊上傳圖片</h3>
                <p>支援 JPG、PNG、GIF 格式</p>
                <small>圖片大小建議不超過 5MB</small>
              </div>
              
              <div v-else class="image-preview">
                <img :src="form.image" :alt="form.title || '需求圖片'" />
                <div class="image-overlay">
                  <button type="button" class="remove-image-btn" @click="removeImage">
                    <i class="fas fa-trash"></i>
                    移除圖片
                  </button>
                </div>
              </div>
            </div>
          </div>
        </div>

        <!-- 步驟 5：確認提交 -->
        <div v-if="currentStep === 4" class="step-content">
          <h2 class="step-title">確認資訊</h2>
          <div class="confirmation-summary">
            <div class="summary-section">
              <h3>基本資訊</h3>
              <div class="summary-item">
                <span class="label">需求名稱：</span>
                <span class="value">{{ form.title }}</span>
              </div>
              <div class="summary-item">
                <span class="label">需求描述：</span>
                <span class="value">{{ form.description }}</span>
              </div>
              <div class="summary-item">
                <span class="label">狀態：</span>
                <span class="value">{{ form.status ? '啟用' : '停用' }}</span>
              </div>
              <div class="summary-item">
                <span class="label">有效期限：</span>
                <span class="value">{{ form.start_date }} ~ {{ form.end_date }}</span>
              </div>
            </div>
            
            <div class="summary-section">
              <h3>聯絡資訊</h3>
              <div class="summary-item">
                <span class="label">需求人：</span>
                <span class="value">{{ form.person }}</span>
              </div>
              <div class="summary-item">
                <span class="label">聯絡電話：</span>
                <span class="value">{{ form.phone }}</span>
              </div>
              <div class="summary-item">
                <span class="label">電子信箱：</span>
                <span class="value">{{ form.email }}</span>
              </div>
              <div class="summary-item">
                <span class="label">聯絡地址：</span>
                <span class="value">{{ form.address }}</span>
              </div>
            </div>
            
            <div class="summary-section">
              <h3>需求項目 ({{ form.demandItems.length }} 項)</h3>
              <div v-for="(item, index) in form.demandItems" :key="index" class="summary-item">
                <span class="label">項目 {{ index + 1 }}：</span>
                <span class="value">
                  {{ getItemName(item.itemId) }} - {{ item.neededQuantity }} {{ getItemUnit(item.itemId) }}
                </span>
              </div>
            </div>
            
            <div class="summary-section" v-if="form.image">
              <h3>相關圖片</h3>
              <div class="summary-item">
                <span class="label">已上傳：</span>
                <span class="value">✓ 圖片已準備就緒</span>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>

    <!-- 步驟導航按鈕 -->
    <div class="step-actions">
      <!-- 編輯模式：直接顯示提交按鈕 -->
      <div v-if="isEditMode" class="edit-mode-actions">
        <button type="button" class="btn btn-secondary" @click="goBack">
          <i class="fas fa-times"></i>
          取消
        </button>
        <button type="button" class="btn btn-success" @click="submitForm" :disabled="!canSubmit">
          <i class="fas fa-check"></i>
          更新需求
        </button>
      </div>
      
      <!-- 新增模式：步驟導航按鈕 -->
      <div v-else class="insert-mode-actions">
        <button 
          v-if="currentStep > 0" 
          type="button" 
          class="btn btn-secondary" 
          @click="previousStep"
        >
          <i class="fas fa-arrow-left"></i>
          上一步
        </button>
        
        <button 
          v-if="currentStep < steps.length - 1" 
          type="button" 
          class="btn btn-primary" 
          @click="nextStep"
          :disabled="!canProceedToNext"
        >
          下一步
          <i class="fas fa-arrow-right"></i>
        </button>
        
        <button 
          v-if="currentStep === steps.length - 1" 
          type="button" 
          class="btn btn-success" 
          @click="submitForm"
          :disabled="!canSubmit"
        >
          <i class="fas fa-check"></i>
          建立需求
        </button>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, watch } from 'vue';
import { createDemand, updateDemand } from '@/services/demends-api';
import { findAllItems } from '@/services/items-api';
import Swal from 'sweetalert2';

const emits = defineEmits(['back', 'submit']);

// Props
const props = defineProps({
  mode: {
    type: String,
    default: 'insert',
    validator: (value) => ['insert', 'edit'].includes(value)
  },
  demand: {
    type: Object,
    default: null
  }
});

// 響應式資料
const currentStep = ref(0);
const availableItems = ref([]);
const fileInput = ref(null);

// 步驟定義
const steps = [
  { label: '基本資訊', key: 'basic' },
  { label: '聯絡資訊', key: 'contact' },
  { label: '需求項目', key: 'items' },
  { label: '相關圖片', key: 'image' },
  { label: '確認提交', key: 'confirm' }
];

// 表單資料
const form = ref({
  title: '',
  description: '',
  start_date: '',
  end_date: '',
  status: true,
  person: '',
  phone: '',
  email: '',
  address: '',
  image: '',
  demandItems: [
    { itemId: '', neededQuantity: 1 }
  ]
});

// 計算屬性
const isEditMode = computed(() => props.mode === 'edit');
const isShowTitle = computed(() => isEditMode.value ? '編輯需求' : '新增需求');
const buttonText = computed(() => isEditMode.value ? '更新需求' : '建立需求');

// 檢查是否可以進入下一步
const canProceedToNext = computed(() => {
  switch (currentStep.value) {
    case 0: // 基本資訊
      return form.value.title && 
             form.value.description && 
             form.value.description.length <= 500 &&
             form.value.start_date && 
             form.value.end_date;
    case 1: // 聯絡資訊
      return form.value.person && form.value.phone && form.value.email && form.value.address;
    case 2: // 需求項目
      return form.value.demandItems.every(item => item.itemId && item.neededQuantity > 0);
    case 3: // 相關圖片 (可選)
      return true;
    default:
      return false;
  }
});

// 檢查是否可以提交
const canSubmit = computed(() => {
  return form.value.title && 
         form.value.description && 
         form.value.description.length <= 500 &&
         form.value.start_date && 
         form.value.end_date && 
         form.value.person && 
         form.value.phone && 
         form.value.email && 
         form.value.address && 
         form.value.demandItems.every(item => item.itemId && item.neededQuantity > 0);
});

// 生命週期
onMounted(async () => {
  await loadAvailableItems();
  if (isEditMode.value && props.demand) {
    loadDemandData();
  }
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

// 填入範例資料
const fillDemoData = () => {
  // 根據當前步驟填入對應的範例資料
  switch (currentStep.value) {
    case 0: // 基本資訊
      form.value.title = "偏鄉教育設備募資";
      form.value.description = "為偏鄉學校募集平板電腦、投影機等數位教學設備，提升學生學習品質和數位素養。此專案將幫助偏鄉學生接觸現代化教學工具，縮短城鄉教育差距。";
      form.value.status = true;
      
      // 設定日期（今天開始，30天後結束）
      const today = new Date();
      const endDate = new Date(today.getTime() + 30 * 24 * 60 * 60 * 1000);
      form.value.start_date = today.toISOString().split('T')[0];
      form.value.end_date = endDate.toISOString().split('T')[0];
      
      
      
      break;
      
    case 1: // 聯絡資訊
      form.value.person = "李教育";
      form.value.phone = "099012345";
      form.value.email = "education@demo.com";
      form.value.address = "南投縣信義鄉信義路50號";
      
      
      break;
      
    case 2: // 需求項目
      // 清空現有需求項目
      form.value.demandItems = [];
      
      // 新增範例需求項目
      if (availableItems.value.length > 0) {
        // 選擇前兩個可用的物資作為範例
        const item1 = availableItems.value[0];
        const item2 = availableItems.value[1] || availableItems.value[0];
        
        form.value.demandItems.push({
          itemId: item1.id,
          neededQuantity: 200
        });
        
        if (item2.id !== item1.id) {
          form.value.demandItems.push({
            itemId: item2.id,
            neededQuantity: 100
          });
        }
      } else {
        // 如果沒有可用物資，使用預設值
        form.value.demandItems = [
          { itemId: '', neededQuantity: 200 },
          { itemId: '', neededQuantity: 100 }
        ];
      }
      

      break;
      
    case 3: // 相關圖片
      // 圖片步驟通常不需要預設值，但可以顯示提示
      
      break;
      
    default:
      
  }
};

// 取得範例按鈕文字
const getDemoButtonText = () => {
  switch (currentStep.value) {
    case 0: return '填入基本資訊';
    case 1: return '填入聯絡資訊';
    case 2: return '填入需求項目';
    case 3: return '圖片上傳提示';
    default: return '檢查確認資訊';
  }
};

// 取得範例提示文字
const getDemoHintText = () => {
  switch (currentStep.value) {
    case 0: return '點擊按鈕自動填入需求名稱、描述、狀態和日期';
    case 1: return '點擊按鈕自動填入需求人、電話、信箱和地址';
    case 2: return '點擊按鈕自動填入物資品項和數量';
    case 3: return '此步驟需要手動上傳圖片，或可以跳過';
    default: return '請檢查所有步驟的資料是否正確';
  }
};

// 載入需求資料 (編輯模式)
const loadDemandData = () => {
  const demand = props.demand;
  
  console.log('載入需求資料:', demand);
  console.log('需求項目:', demand.demandItems);
  
  // 處理圖片資料
  let imageData = '';
  if (demand.image) {
    imageData = `data:image/webp;base64,${demand.image}`;
  }
  
  // 處理日期格式
  const formatDate = (dateString) => {
    if (!dateString) return '';
    const date = new Date(dateString);
    if (isNaN(date.getTime())) return '';
    return date.toISOString().split('T')[0];
  };
  
  // 處理需求項目 - 修復資料結構問題
  let demandItems = [];
  if (demand.demandItems && demand.demandItems.length > 0) {
    demandItems = demand.demandItems.map(item => ({
      itemId: item.item?.id || item.itemId || '', // 支援兩種資料結構
      neededQuantity: item.neededQuantity || 1
    }));
    console.log('處理後的需求項目:', demandItems);
  }
  
  // 如果沒有項目，添加一個空的項目
  if (demandItems.length === 0) {
    demandItems = [{ itemId: '', neededQuantity: 1 }];
  }
  
  form.value = {
    title: demand.title || '',
    description: demand.description || '',
    start_date: formatDate(demand.start_date),
    end_date: formatDate(demand.end_date),
    person: demand.person || '',
    phone: demand.phone || '',
    email: demand.email || '',
    address: demand.address || '',
    status: demand.status === true ? true : false,
    image: imageData,
    demandItems: demandItems
  };
  
  console.log('表單資料已載入:', form.value);
};

// 步驟導航
const nextStep = () => {
  if (currentStep.value < steps.length - 1 && canProceedToNext.value) {
    currentStep.value++;
  }
};

const previousStep = () => {
  if (currentStep.value > 0) {
    currentStep.value--;
  }
};

const goToStep = (stepIndex) => {
  if (stepIndex <= currentStep.value) {
    currentStep.value = stepIndex;
  }
};

// 需求項目管理
const addDemandItem = () => {
  form.value.demandItems.push({
    itemId: '',
    neededQuantity: 1
  });
};

const removeDemandItem = (index) => {
  if (form.value.demandItems.length > 1) {
    form.value.demandItems.splice(index, 1);
  }
};

// 圖片處理
const triggerFileInput = () => {
  fileInput.value?.click();
};

const handleFileChange = (e) => {
  const file = e.target.files[0];
  if (file) {
    const reader = new FileReader();
    reader.onload = (event) => {
      form.value.image = event.target.result;
    };
    reader.readAsDataURL(file);
  }
};

const removeImage = () => {
  form.value.image = '';
  if (fileInput.value) {
    fileInput.value.value = '';
  }
};

// 工具方法
const getItemName = (itemId) => {
  const item = availableItems.value.find(i => i.id === itemId);
  return item ? item.name : '未知品項';
};

const getItemUnit = (itemId) => {
  const item = availableItems.value.find(i => i.id === itemId);
  return item ? item.unit : '';
};

// 返回列表
const goBack = () => {
  emits('back');
};

// 提交表單
const submitForm = async () => {
  try {
    if (isEditMode.value && props.demand) {
      await updateDemand(props.demand.id, form.value);
      Swal.fire('成功', '需求已更新', 'success');
    } else {
      await createDemand(form.value);
      Swal.fire('成功', '需求已建立', 'success');
    }
    
    emits('submit');
    // 等待一下再重整，確保資料庫操作完成
  } catch (error) {
    console.error('操作失敗:', error);
    Swal.fire('錯誤', error.response?.data?.message || error.message || '操作失敗', 'error');
  }
};
</script>

<style scoped>
/* 主要容器 */
.demand-form-container {
  max-width: 1200px;
  margin: 0 auto;
  padding: 20px;
  background: linear-gradient(135deg, #f8f9fa 0%, #e9ecef 100%);
  min-height: 100vh;
}

/* 頁面標題和返回按鈕 */
.form-header {
  display: flex;
  align-items: center;
  gap: 20px;
  margin-bottom: 30px;
  padding: 20px;
  background: white;
  border-radius: 16px;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.08);
}

.back-btn {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 12px 20px;
  background: linear-gradient(135deg, #6c757d 0%, #495057 100%);
  color: white;
  border: none;
  border-radius: 12px;
  font-size: 14px;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.3s ease;
  box-shadow: 0 4px 15px rgba(108, 117, 125, 0.2);
}

.back-btn:hover {
  background: linear-gradient(135deg, #5a6268 0%, #343a40 100%);
  transform: translateY(-2px);
  box-shadow: 0 6px 20px rgba(108, 117, 125, 0.3);
}

.form-title {
  margin: 0;
  font-size: 2rem;
  font-weight: 700;
  color: #2c3e50;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
}

/* 步驟導航 */
.steps-navigation {
  display: flex;
  justify-content: center;
  margin-bottom: 30px;
  padding: 20px;
  background: white;
  border-radius: 16px;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.08);
}

/* 範例資料按鈕 */
.demo-section {
  text-align: center;
  margin-bottom: 30px;
  padding: 20px;
  background: white;
  border-radius: 16px;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.08);
}

.demo-btn {
  background: linear-gradient(135deg, #ff69b4 0%, #ffb6c1 100%);
  color: white;
  border: none;
  padding: 15px 30px;
  border-radius: 12px;
  font-size: 16px;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.3s ease;
  box-shadow: 0 4px 15px rgba(255, 105, 180, 0.3);
  display: inline-flex;
  align-items: center;
  gap: 10px;
}

.demo-btn:hover {
  background: linear-gradient(135deg, #ff1493 0%, #ff69b4 100%);
  transform: translateY(-2px);
  box-shadow: 0 6px 20px rgba(255, 105, 180, 0.4);
}

.demo-btn i {
  font-size: 18px;
}

.demo-hint {
  margin-top: 15px;
  color: #6c757d;
  font-size: 14px;
  font-style: italic;
}

.step-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 8px;
  padding: 15px 20px;
  cursor: pointer;
  transition: all 0.3s ease;
  position: relative;
  min-width: 120px;
}

.step-item:not(:last-child)::after {
  content: '';
  position: absolute;
  right: -60px;
  top: 50%;
  transform: translateY(-50%);
  width: 40px;
  height: 2px;
  background: #e9ecef;
  transition: all 0.3s ease;
}

.step-item.completed:not(:last-child)::after {
  background: #28a745;
}

.step-number {
  width: 40px;
  height: 40px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-weight: 600;
  font-size: 16px;
  transition: all 0.3s ease;
}

.step-item.active .step-number {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
  box-shadow: 0 4px 15px rgba(102, 126, 234, 0.3);
}

.step-item.completed .step-number {
  background: linear-gradient(135deg, #28a745 0%, #20c997 100%);
  color: white;
}

.step-item.disabled .step-number {
  background: #e9ecef;
  color: #6c757d;
}

.step-label {
  font-size: 14px;
  font-weight: 600;
  color: #2c3e50;
  text-align: center;
}

.step-item.active .step-label {
  color: #667eea;
}

.step-item.completed .step-label {
  color: #28a745;
}

.step-item.disabled .step-label {
  color: #6c757d;
}

/* 表單內容 */
.form-content {
  margin-bottom: 30px;
}

.step-content {
  background: white;
  border-radius: 16px;
  padding: 30px;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.08);
}

.step-title {
  color: #2c3e50;
  font-size: 1.5rem;
  font-weight: 600;
  margin-bottom: 25px;
  padding-bottom: 15px;
  border-bottom: 2px solid rgba(102, 126, 234, 0.2);
  display: flex;
  justify-content: space-between;
  align-items: center;
}

/* 表單網格 */
.form-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 20px;
}

.form-group.full-width {
  grid-column: 1 / -1;
}

.form-group {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.form-group label {
  font-size: 14px;
  font-weight: 600;
  color: #2c3e50;
}

.form-group input,
.form-group select,
.form-group textarea {
  padding: 14px 16px;
  border: 2px solid #e1e8ed;
  border-radius: 12px;
  font-size: 14px;
  outline: none;
  transition: all 0.3s ease;
  background: rgba(255, 255, 255, 0.8);
}

.form-group input:focus,
.form-group select:focus,
.form-group textarea:focus {
  border-color: #667eea;
  background: white;
  box-shadow: 0 0 0 4px rgba(102, 126, 234, 0.1);
  transform: translateY(-2px);
}

.form-group textarea {
  resize: vertical;
  min-height: 100px;
  line-height: 1.5;
}

.form-hint {
  color: #6c757d;
  font-size: 12px;
  font-style: italic;
}

/* 字數計數器樣式 */
.char-counter {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-top: 4px;
  font-size: 12px;
}

.char-counter span {
  color: #6c757d;
  font-weight: 500;
}

.char-counter span.warning {
  color: #ffc107;
  font-weight: 600;
}

.char-counter span.danger {
  color: #dc3545;
  font-weight: 700;
}

.char-warning {
  color: #ffc107;
  font-weight: 600;
  animation: pulse 1.5s ease-in-out infinite;
}

@keyframes pulse {
  0%, 100% { opacity: 1; }
  50% { opacity: 0.7; }
}

/* 需求項目 */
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

.demand-items-container {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.demand-item {
  padding: 20px;
  background: rgba(248, 249, 250, 0.8);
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
  font-size: 13px;
  font-weight: 600;
  color: #2c3e50;
}

.field-group input,
.field-group select {
  padding: 12px 14px;
  font-size: 13px;
}

/* 圖片上傳 */
.image-upload-section {
  text-align: center;
}

.upload-area {
  border: 2px dashed #e1e8ed;
  border-radius: 16px;
  padding: 40px;
  cursor: pointer;
  transition: all 0.3s ease;
  background: rgba(255, 255, 255, 0.8);
  position: relative;
}

.upload-area:hover {
  border-color: #667eea;
  background: rgba(102, 126, 234, 0.05);
}

.file-input {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  opacity: 0;
  cursor: pointer;
}

.upload-placeholder {
  color: #6c757d;
}

.upload-placeholder i {
  font-size: 48px;
  margin-bottom: 16px;
  color: #cbd5e1;
}

.upload-placeholder h3 {
  margin: 0 0 8px 0;
  color: #2c3e50;
  font-size: 18px;
}

.upload-placeholder p {
  margin: 0 0 4px 0;
  color: #6c757d;
}

.upload-placeholder small {
  color: #adb5bd;
  font-size: 12px;
}

.image-preview {
  position: relative;
  display: inline-block;
}

.image-preview img {
  max-width: 300px;
  max-height: 200px;
  border-radius: 12px;
  box-shadow: 0 4px 15px rgba(0, 0, 0, 0.1);
}

.image-overlay {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(0, 0, 0, 0.5);
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  opacity: 0;
  transition: opacity 0.3s ease;
}

.image-preview:hover .image-overlay {
  opacity: 1;
}

.remove-image-btn {
  padding: 8px 16px;
  background: linear-gradient(135deg, #e74c3c 0%, #c0392b 100%);
  color: white;
  border: none;
  border-radius: 8px;
  font-size: 12px;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.3s ease;
  display: flex;
  align-items: center;
  gap: 6px;
}

.remove-image-btn:hover {
  background: linear-gradient(135deg, #c0392b 0%, #a93229 100%);
  transform: translateY(-1px);
}

/* 確認摘要 */
.confirmation-summary {
  display: flex;
  flex-direction: column;
  gap: 25px;
}

.summary-section {
  background: rgba(248, 249, 250, 0.8);
  padding: 20px;
  border-radius: 12px;
  border: 1px solid rgba(102, 126, 234, 0.1);
}

.summary-section h3 {
  color: #667eea;
  font-size: 16px;
  font-weight: 600;
  margin: 0 0 15px 0;
  padding-bottom: 8px;
  border-bottom: 1px solid rgba(102, 126, 234, 0.2);
}

.summary-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 8px 0;
  border-bottom: 1px solid rgba(0, 0, 0, 0.05);
}

.summary-item:last-child {
  border-bottom: none;
}

.summary-item .label {
  font-weight: 600;
  color: #2c3e50;
  font-size: 14px;
}

.summary-item .value {
  color: #6c757d;
  font-size: 14px;
  text-align: right;
  max-width: 60%;
  word-break: break-word;
}

/* 步驟導航按鈕 */
.step-actions {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 20px;
  background: white;
  border-radius: 16px;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.08);
}

/* 編輯模式按鈕樣式 */
.edit-mode-actions {
  display: flex;
  justify-content: space-between;
  align-items: center;
  width: 100%;
}

.insert-mode-actions {
  display: flex;
  justify-content: space-between;
  align-items: center;
  width: 100%;
}

.btn {
  padding: 12px 24px;
  border: none;
  border-radius: 12px;
  font-size: 14px;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.3s ease;
  display: flex;
  align-items: center;
  gap: 8px;
  box-shadow: 0 4px 15px rgba(0, 0, 0, 0.1);
}

.btn:disabled {
  opacity: 0.6;
  cursor: not-allowed;
  transform: none;
}



.btn-secondary:hover:not(:disabled) {
  background: linear-gradient(135deg, #5a6268 0%, #343a40 100%);
  transform: translateY(-2px);
  box-shadow: 0 6px 20px rgba(108, 117, 125, 0.3);
}



.btn-primary:hover:not(:disabled) {
  background: linear-gradient(135deg, #5a6fd8 0%, #6a4190 100%);
  transform: translateY(-2px);
  box-shadow: 0 6px 20px rgba(102, 126, 234, 0.3);
}



.btn-success:hover:not(:disabled) {
  background: linear-gradient(135deg, #218838 0%, #1ea085 100%);
  transform: translateY(-2px);
  box-shadow: 0 6px 20px rgba(40, 167, 69, 0.3);
}

/* 編輯模式內容樣式 */
.edit-mode-content {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.edit-mode-content .step-content {
  margin-bottom: 0;
}

.edit-mode-content .step-content:last-child {
  margin-bottom: 0;
}

/* 響應式設計 */
@media (max-width: 768px) {
  .demand-form-container {
    padding: 15px;
  }
  
  .form-header {
    flex-direction: column;
    gap: 15px;
    text-align: center;
  }
  
  .form-title {
    font-size: 1.5rem;
  }
  
  .steps-navigation {
    overflow-x: auto;
    padding: 15px;
  }
  
  .step-item {
    min-width: 100px;
    padding: 10px 15px;
  }
  
  .step-item:not(:last-child)::after {
    right: -30px;
    width: 20px;
  }
  
  .step-content {
    padding: 20px;
  }
  
  .form-grid {
    grid-template-columns: 1fr;
    gap: 15px;
  }
  
  .item-fields {
    grid-template-columns: 1fr;
    gap: 12px;
  }
  
  .step-actions {
    flex-direction: column;
    gap: 15px;
  }
  
  .btn {
    width: 100%;
    justify-content: center;
  }
}

@media (max-width: 480px) {
  .demand-form-container {
    padding: 10px;
  }
  
  .form-header {
    padding: 15px;
  }
  
  .form-title {
    font-size: 1.3rem;
  }
  
  .step-content {
    padding: 15px;
  }
  
  .step-title {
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
  
  .upload-area {
    padding: 20px;
  }
  
  .image-preview img {
    max-width: 250px;
    max-height: 150px;
  }
}
</style>
