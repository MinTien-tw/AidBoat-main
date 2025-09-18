<template>
  <div v-if="show" class="modal-overlay" @click.self="closeModal">
    <div class="modal-content">
      <div class="modal-header">
        <h3>更新圖示</h3>
        <button class="close-btn" @click="closeModal">&times;</button>
      </div>
      <form @submit.prevent="submitForm">
        <div class="form-body">
          <div class="icon-comparison">
            <div class="current-icon-section">
              <p>目前圖示：</p>
              <img :src="level.icon ? `data:${level.iconType};base64,${level.icon}` : noImage" class="level-icon-large"/>
            </div>
            <div v-if="newIconPreview" class="icon-preview">
              <p>新圖示預覽：</p>
              <img :src="newIconPreview" alt="New Icon Preview" class="level-icon-large">
            </div>
          </div>
          <div class="form-group">
            <label for="new-icon">選擇新圖示</label>
            <input type="file" id="new-icon" @change="handleFileChange" accept="image/*" required>
          </div>
        </div>
        <div class="modal-footer">
          <button type="button" class="btn-cancel" @click="closeModal">取消</button>
          <button type="submit" class="btn-submit" :disabled="isSubmitting || !newIconFile">
            {{ isSubmitting ? '上傳中...' : '確認更新' }}
          </button>
        </div>
      </form>
    </div>
  </div>
</template>

<script setup>
import { ref, watch } from 'vue';
import { updateLevel } from '@/services/level-api';
import Swal from 'sweetalert2';
import noImage from '@/assets/no_image_logo.png';

const props = defineProps({
  show: {
    type: Boolean,
    required: true,
  },
  level: {
    type: Object,
    default: () => null
  }
});

const emit = defineEmits(['close', 'icon-updated']);

const newIconFile = ref(null);
const newIconPreview = ref('');
const isSubmitting = ref(false);

watch(() => props.show, (newVal) => {
  if (newVal) {
    newIconFile.value = null;
    newIconPreview.value = '';
    const iconInput = document.getElementById('new-icon');
    if(iconInput) {
        iconInput.value = '';
    }
  }
});

function handleFileChange(event) {
  const file = event.target.files[0];
  if (file) {
    newIconFile.value = file;
    const reader = new FileReader();
    reader.onload = (e) => {
      newIconPreview.value = e.target.result;
    };
    reader.readAsDataURL(file);
  }
}

function closeModal() {
  emit('close');
}

async function submitForm() {
  if (isSubmitting.value || !newIconFile.value) return;

  isSubmitting.value = true;

  const formData = new FormData();
  
  
  formData.append('photo', newIconFile.value);

  
  const { icon, iconType, ...dataForJson } = props.level; 
  const jsonString = JSON.stringify(dataForJson);
  const jsonBlob = new Blob([jsonString], { type: 'application/json' });
  formData.append('json', jsonBlob);

  try {
    await updateLevel(props.level.id, formData);
    Swal.fire('成功', '圖示已成功更新！', 'success');
    emit('icon-updated');
    closeModal();
  } catch (error) {
    console.error('更新圖示失敗:', error);
    Swal.fire('錯誤', error.message || '更新圖示失敗，請稍後再試。', 'error');
  } finally {
    isSubmitting.value = false;
  }
}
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
  z-index: 1000;
}

.modal-content {
  background: white;
  padding: 25px 30px;
  border-radius: 12px;
  box-shadow: 0 5px 15px rgba(0, 0, 0, 0.3);
  width: 100%;
  max-width: 500px; 
}

.modal-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  border-bottom: 1px solid #e9ecef;
  padding-bottom: 15px;
  margin-bottom: 20px;
}

.modal-header h3 {
  margin: 0;
  font-size: 20px;
  font-weight: 600;
}

.close-btn {
  border: none;
  background: transparent;
  font-size: 28px;
  cursor: pointer;
  color: #6c757d;
}

.form-body {
  padding-right: 5px;
}

.icon-comparison {
  display: flex;
  justify-content: space-around;
  align-items: flex-start;
  gap: 20px;
  margin-bottom: 25px;
}

.current-icon-section, .icon-preview {
    text-align: center;
    margin-bottom: 0;
    flex: 1;
}

.current-icon-section p, .icon-preview p {
    font-weight: 500;
    color: #495057;
    margin-bottom: 10px;
}

.level-icon-large {
    width: 120px;
    height: 120px;
    object-fit: cover;
    border-radius: 8px;
    border: 1px solid #e9ecef;
}

.form-group {
  margin-bottom: 20px;
}

.form-group label {
  display: block;
  margin-bottom: 8px;
  font-weight: 500;
  color: #495057;
}

.form-group input[type="file"] {
    font-size: 14px;
    width: 100%;
}

.modal-footer {
  display: flex;
  justify-content: flex-end;
  gap: 10px;
  border-top: 1px solid #e9ecef;
  padding-top: 20px;
  margin-top: 10px;
}

.btn-cancel, .btn-submit {
  padding: 10px 20px;
  border-radius: 6px;
  border: none;
  cursor: pointer;
  font-size: 15px;
  font-weight: 500;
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
}

.btn-submit:hover {
  background-color: #5a6fd8;
}

.btn-submit:disabled {
  background-color: #ced4da;
  cursor: not-allowed;
}
</style>
