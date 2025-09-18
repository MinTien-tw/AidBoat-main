<template>
    <div class="modal-overlay" @click.self="closeModal">
      <div class="modal-container" @click.stop>
        <!-- Modal Header -->
        <div class="modal-header">
          <h2 class="modal-title">編輯優惠券</h2>
          <button class="close-btn" @click="closeModal">&times;</button>
        </div>
  
        <!-- Modal Body -->
        <div class="modal-body">
          <form @submit.prevent="submitForm" class="coupon-form">
            <div class="form-row">
              <!-- Left Column -->
              <div class="form-column">
                <div class="form-group">
                  <label for="couponName">標題</label>
                  <input id="couponName" v-model="editableCoupon.name" type="text" required>
                </div>
  
                <div class="form-group">
                  <label for="couponContent">內容</label>
                  <textarea id="couponContent" v-model="editableCoupon.content" rows="3" required></textarea>
                </div>
  
                <div class="form-group">
                  <label for="couponLocation">使用地點</label>
                  <input id="couponLocation" v-model="editableCoupon.location" type="text">
                </div>
  
                <div class="form-group">
                  <label for="couponNotes">注意事項</label>
                  <textarea id="couponNotes" v-model="editableCoupon.notes" rows="3"></textarea>
                </div>
              </div>
  
              <!-- Right Column -->
              <div class="form-column">
                <div class="form-group">
                  <label for="couponLevel">所需等級</label>
                  <select id="couponLevel" v-model="editableCoupon.lv" required @change="logLevelChange">
                    <option disabled value="">請選擇等級</option>
                    <option v-for="level in levels" :key="level.id" :value="level.id">
                      {{ level.lv }}
                    </option>
                  </select>
                </div>
  
                <div class="form-group">
                  <label for="couponStatus">狀態</label>
                  <select id="couponStatus" v-model="editableCoupon.type" required>
                    <option value="1">啟用</option>
                    <option value="0">未啟用</option>
                  </select>
                </div>
  
                <div class="form-group">
                  <label for="couponExpiry">有效期限</label>
                  <input id="couponExpiry" v-model="editableCoupon.expiryAt" type="date" required>
                </div>
  
                <div class="form-group">
                  <label for="couponImage">圖片</label>
                  <div class="image-upload-container">
                    <img :src="imagePreview" alt="Image Preview" class="image-preview">
                    <input id="couponImage" type="file" @change="handleImageChange" accept="image/*">
                    <label for="couponImage" class="file-label">選擇圖片</label>
                  </div>
                </div>
              </div>
            </div>
  
            <!-- Modal Footer -->
            <div class="modal-footer">
              <button type="button" class="btn-cancel" @click="closeModal">取消</button>
              <button type="submit" class="btn-submit">儲存更新</button>
            </div>
          </form>
        </div>
      </div>
    </div>
  </template>
  
  <script setup>
  import { ref, watch, onMounted } from 'vue';
  import { adminFindAllLevel } from '@/services/level-api';
  import noImage from '@/assets/no_image_logo.png';
  
  const props = defineProps({
    coupon: {
      type: Object,
      default: null
    }
  });
  console.log(props.coupon)
  const emit = defineEmits(['close', 'update']);
  
  const editableCoupon = ref({});
  const imagePreview = ref(noImage);
  const selectedFile = ref(null);
  const levels = ref([]);

  // Fetch levels for the dropdown
  onMounted(async () => {
    try {
      const response = await adminFindAllLevel();
      console.log("API response for levels:", response);
      if (response.list) {
        levels.value = response.list;
      }
    } catch (error) {
      console.error('Failed to fetch levels:', error);
    }
  });
  
  // Watch for prop changes to update the form
  watch(() => props.coupon, (newCoupon) => {
  if (newCoupon) {
    // Create a temporary copy to modify before assigning to editableCoupon.value
    const tempCoupon = { ...newCoupon };

    // Ensure levelId is a number for v-model to match correctly
    if (tempCoupon.lv !== undefined && tempCoupon.lv !== null) {
      tempCoupon.lv = parseInt(tempCoupon.lv, 10);
    }
    console.log(tempCoupon.lv)

    // Assign the prepared temporary object to the reactive ref
    editableCoupon.value = tempCoupon;

    // Now, apply other formatting/preview logic using the assigned editableCoupon.value
    if (editableCoupon.value.expiryAt) {
      editableCoupon.value.expiryAt = new Date(editableCoupon.value.expiryAt).toISOString().split('T')[0];
    } else {
      editableCoupon.value.expiryAt = null; // Ensure it's null if not present
    }
    if (editableCoupon.value.photo) {
      imagePreview.value = `data:${editableCoupon.value.photoType};base64,${editableCoupon.value.photo}`;
    } else {
      imagePreview.value = noImage;
    }
    selectedFile.value = null;
  }
}, { immediate: true, deep: true });
  
  const handleImageChange = (event) => {
    const file = event.target.files[0];
    if (file) {
      selectedFile.value = file;
      const reader = new FileReader();
      reader.onload = (e) => {
        imagePreview.value = e.target.result;
      };
      reader.readAsDataURL(file);
    }
  };

  const logLevelChange = (event) => {
    const newLevelId = parseInt(event.target.value, 10);
    editableCoupon.value.lv = newLevelId;
  };

  const closeModal = () => {
    emit('close');
  };
  
  const submitForm = () => {
    console.log('Submitting form. Current editableCoupon state:', JSON.parse(JSON.stringify(editableCoupon.value)));

    const formData = new FormData();

    // 1. 建立一個不包含舊圖片資料的純資料物件
    const { photo, photoType, ...couponData } = editableCoupon.value;

    // 2. 將純資料物件轉為 JSON 字串，再建立為 Blob
    const jsonString = JSON.stringify(couponData);
    const jsonBlob = new Blob([jsonString], { type: 'application/json' });

    // 3. 將 JSON Blob 附加到 FormData
    formData.append('json', jsonBlob);

    // 4. 如果有選擇新圖片，則將圖片檔案附加到 FormData
    if (selectedFile.value) {
      formData.append('photo', selectedFile.value);
    }

    // 5. 透過 emit 將 ID 和組合好的 formData 回傳給父組件
    emit('update', { id: editableCoupon.value.couponId, formData });
  };
  
  </script>
  
  <style scoped>
  .modal-overlay {
    position: fixed;
    top: 0;
    left: 0;
    width: 100%;
    height: 100%;
    background-color: rgba(0, 0, 0, 0.6);
    display: flex;
    justify-content: center;
    align-items: center;
    z-index: 1050;
  }
  
  .modal-container {
    background: white;
    border-radius: 12px;
    box-shadow: 0 5px 20px rgba(0,0,0,0.2);
    width: 90%;
    max-width: 800px;
    max-height: 90vh;
    display: flex;
    flex-direction: column;
    animation: slide-down 0.3s ease-out;
  }
  
  .modal-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    padding: 20px 30px;
    border-bottom: 1px solid #e9ecef;
  }
  
  .modal-title {
    font-size: 22px;
    font-weight: 600;
    color: #343a40;
  }
  
  .close-btn {
    background: none;
    border: none;
    font-size: 28px;
    font-weight: 300;
    color: #6c757d;
    cursor: pointer;
    transition: color 0.2s;
  }
  
  .close-btn:hover {
    color: #343a40;
  }
  
  .modal-body {
    padding: 30px;
    overflow-y: auto;
  }
  
  .coupon-form {
    display: flex;
    flex-direction: column;
  }
  
  .form-row {
    display: flex;
    gap: 30px;
  }
  
  .form-column {
    flex: 1;
    display: flex;
    flex-direction: column;
    gap: 20px;
  }
  
  .form-group {
    display: flex;
    flex-direction: column;
  }
  
  .form-group label {
    margin-bottom: 8px;
    font-weight: 600;
    font-size: 14px;
    color: #495057;
  }
  
  .form-group input,
  .form-group textarea,
  .form-group select {
    width: 100%;
    padding: 12px 15px;
    border: 1px solid #ced4da;
    border-radius: 8px;
    font-size: 15px;
    transition: border-color 0.2s, box-shadow 0.2s;
  }
  
  .form-group input:focus,
  .form-group textarea:focus,
  .form-group select:focus {
    outline: none;
    border-color: #667eea;
    box-shadow: 0 0 0 3px rgba(102, 126, 234, 0.2);
  }
  
  .image-upload-container {
    display: flex;
    align-items: center;
    gap: 15px;
  }
  
  .image-preview {
    width: 210px;
    height: 80px;
    border-radius: 8px;
    object-fit: cover;
    border: 1px solid #dee2e6;
  }
  
  input[type="file"] {
    display: none;
  }
  
  .file-label {
    padding: 10px 15px;
    background-color: #f8f9fa;
    border: 1px dashed #ced4da;
    border-radius: 8px;
    cursor: pointer;
    transition: background-color 0.2s;
    font-size: 14px;
  }
  
  .file-label:hover {
    background-color: #e9ecef;
  }
  
  .modal-footer {
    padding: 20px 30px;
    border-top: 1px solid #e9ecef;
    display: flex;
    justify-content: flex-end;
    gap: 12px;
  }
  
  .btn-cancel, .btn-submit {
    padding: 12px 25px;
    border: none;
    border-radius: 8px;
    font-size: 15px;
    font-weight: 500;
    cursor: pointer;
    transition: all 0.3s ease;
  }
  
  .btn-cancel {
    background-color: #f1f3f5;
    color: #495057;
  }
  
  .btn-cancel:hover {
    background-color: #e9ecef;
  }
  
  .btn-submit {
    background-color: #667eea;
    color: white;
    box-shadow: 0 4px 10px rgba(102, 126, 234, 0.3);
  }
  
  .btn-submit:hover {
    transform: translateY(-2px);
    box-shadow: 0 6px 15px rgba(102, 126, 234, 0.4);
  }
  
  @keyframes slide-down {
    from {
      opacity: 0;
      transform: translateY(-30px);
    }
    to {
      opacity: 1;
      transform: translateY(0);
    }
  }
  </style>
  