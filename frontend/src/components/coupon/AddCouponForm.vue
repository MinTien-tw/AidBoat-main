<template>
    <div class="coupon-form-container">
      <div class="form-header">
        <h2 class="form-title">新增優惠券</h2>
        <button class="back-btn" @click="cancelForm">
          <i class="fas fa-arrow-left"></i> 返回列表
        </button>
      </div>
  
      <form @submit.prevent="submitForm" class="coupon-form">
        <div class="form-row">
          <!-- Left Column -->
          <div class="form-column">
            <div class="form-group">
              <label for="couponName">標題</label>
              <input id="couponName" v-model="newCoupon.name" type="text" required>
            </div>
  
            <div class="form-group">
              <label for="couponContent">內容</label>
              <textarea id="couponContent" v-model="newCoupon.content" rows="3" required></textarea>
            </div>
  
            <div class="form-group">
              <label for="couponLocation">使用地點</label>
              <input id="couponLocation" v-model="newCoupon.location" type="text">
            </div>
  
            <div class="form-group">
              <label for="couponNotes">注意事項</label>
              <textarea id="couponNotes" v-model="newCoupon.notes" rows="3"></textarea>
            </div>
          </div>
  
          <!-- Right Column -->
          <div class="form-column">
            <div class="form-group">
              <label for="couponLevel">所需等級</label>
              <select id="couponLevel" v-model="newCoupon.lv" required>
                <option disabled value="">請選擇等級</option>
                <option v-for="level in levels" :key="level.id" :value="level.id">
                  {{ level.lv }}
                </option>
              </select>
            </div>
  
            <div class="form-group">
              <label for="couponStatus">狀態</label>
              <select id="couponStatus" v-model="newCoupon.type" required>
                <option value="1">啟用</option>
                <option value="0">未啟用</option>
              </select>
            </div>
  
            <div class="form-group">
              <label for="couponExpiry">有效期限</label>
              <input id="couponExpiry" v-model="newCoupon.expiryAt" type="date" required>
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
  
        <!-- Form Footer -->
        <div class="form-footer">
          <button type="button" class="btn-cancel" @click="cancelForm">取消</button>
          <button type="submit" class="btn-submit">新增優惠券</button>
        </div>
      </form>
    </div>
  </template>
  
  <script setup>
  import { ref, onMounted } from 'vue';
  import Swal from 'sweetalert2';
  import { createCoupon } from '@/services/coupon-api';
  import { adminFindAllLevel } from '@/services/level-api';
  import noImage from '@/assets/no_image_logo.png';
  
  const emit = defineEmits(['success', 'cancel']);
  
  const newCoupon = ref({
    name: '',
    content: '',
    location: '',
    notes: '',
    lv: '',
    type: 1, // Default to enabled
    expiryAt: '',
  });
  
  const imagePreview = ref(noImage);
  const selectedFile = ref(null);
  const levels = ref([]);
  
  onMounted(async () => {
    try {
      const response = await adminFindAllLevel();
      if (response.list) {
        levels.value = response.list;
      }
    } catch (error) {
      console.error('Failed to fetch levels:', error);
      Swal.fire('錯誤', '載入等級列表失敗', 'error');
    }
  });
  
  const handleImageChange = (event) => {
    const file = event.target.files[0];
    if (file) {
      selectedFile.value = file;
      const reader = new FileReader();
      reader.onload = (e) => {
        imagePreview.value = e.target.result;
      };
      reader.readAsDataURL(file);
    } else {
      selectedFile.value = null;
      imagePreview.value = noImage;
    }
  };
  
  const submitForm = async () => {
    try {
      const formData = new FormData();
  
      
      newCoupon.value.lv = parseInt(newCoupon.value.lv, 10);
      
  
      
      const { photo, photoType, ...couponData } = newCoupon.value;
      const jsonString = JSON.stringify(couponData);
      const jsonBlob = new Blob([jsonString], { type: 'application/json' });
  
      formData.append('json', jsonBlob);
  
      if (selectedFile.value) {
        formData.append('photo', selectedFile.value);
      }
  
      await createCoupon(formData);
      Swal.fire('成功', '優惠券新增成功！', 'success');
      emit('success'); 
    } catch (error) {
      console.error('新增優惠券失敗:', error);
      Swal.fire('錯誤', '新增優惠券失敗', 'error');
    }
  };
  
  const cancelForm = () => {
    emit('cancel');
  };
  </script>
  
  <style scoped>
  .coupon-form-container {
    background: white;
    padding: 30px;
    border-radius: 12px;
    box-shadow: 0 2px 10px rgba(0, 0, 0, 0.1);
    max-width: 900px;
    margin: 20px auto;
  }
  
  .form-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 25px;
    padding-bottom: 15px;
    border-bottom: 1px solid #eee;
  }
  
  .form-title {
    font-size: 24px;
    font-weight: 600;
    color: #343a40;
  }
  
  .back-btn {
    padding: 10px 15px;
    background: #6c757d;
    color: white;
    border: none;
    border-radius: 6px;
    cursor: pointer;
    font-size: 14px;
    display: flex;
    align-items: center;
    gap: 8px;
    transition: background-color 0.3s;
  }
  
  .back-btn:hover {
    background: #5a6268;
  }
  
  .coupon-form {
    display: flex;
    flex-direction: column;
  }
  
  .form-row {
    display: flex;
    gap: 30px;
    margin-bottom: 20px;
  }
  
  .form-column {
    flex: 1;
    display: flex;
    flex-direction: column;
    gap: 20px;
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
  
  .form-footer {
    display: flex;
    justify-content: flex-end;
    gap: 12px;
    margin-top: 30px;
    padding-top: 20px;
    border-top: 1px solid #eee;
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
    background-color: #28a745;
    color: white;
    box-shadow: 0 4px 10px rgba(40, 167, 69, 0.3);
  }
  
  .btn-submit:hover {
    transform: translateY(-2px);
    box-shadow: 0 6px 15px rgba(40, 167, 69, 0.4);
  }
  </style>