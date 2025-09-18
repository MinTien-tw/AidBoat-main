<template>
  <div v-if="show" class="modal-overlay" @click.self="closeModal">
    <div class="modal-content">
      <div class="modal-header">
        <h3>新增等級</h3>
        <button class="close-btn" @click="closeModal">&times;</button>
      </div>
      <form @submit.prevent="submitForm">
        <div class="form-body">
          <div class="form-group">
            <label for="lv">等級 (LV)</label>
            <input type="number" id="lv" v-model.number="form.lv" required>
          </div>
          <div class="form-group">
            <label for="name">名稱</label>
            <input type="text" id="name" v-model.trim="form.name" required>
          </div>
          <div class="form-group">
            <label for="content">描述</label>
            <textarea id="content" v-model.trim="form.content" rows="3"></textarea>
          </div>
          <div class="form-group">
            <label for="reviewCount">升級要求 (審核數)</label>
            <input type="number" id="reviewCount" v-model.number="form.reviewCount" required>
          </div>
          <div class="form-group">
            <label for="icon">圖示</label>
            <input type="file" id="icon" @change="handleFileChange" accept="image/*">
            <div v-if="iconPreview" class="icon-preview">
              <img :src="iconPreview" alt="Icon Preview">
            </div>
          </div>
        </div>
        <div class="modal-footer">
          <button type="button" class="btn-cancel" @click="closeModal">取消</button>
          <button type="submit" class="btn-submit" :disabled="isSubmitting">
            {{ isSubmitting ? '提交中...' : '確認新增' }}
          </button>
        </div>
      </form>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, watch } from 'vue';
import { createLevel } from '@/services/level-api';
import Swal from 'sweetalert2';

const props = defineProps({
  show: {
    type: Boolean,
    required: true,
  }
});

const emit = defineEmits(['close', 'add-success']);

const form = reactive({
  lv: null,
  name: '',
  content: '',
  reviewCount: null,
  iconFile: null,
});

const iconPreview = ref('');
const isSubmitting = ref(false);

// Reset form when modal opens
watch(() => props.show, (newVal) => {
  if (newVal) {
    resetForm();
  }
});

function handleFileChange(event) {
    const file = event.target.files[0];
    if (file) {
        form.iconFile = file;
        const reader = new FileReader();
        reader.onload = (e) => {
        iconPreview.value = e.target.result;
    };
    reader.readAsDataURL(file);
    }
}

function closeModal() {
    emit('close');
}

function resetForm() {
    form.lv = null;
    form.name = '';
    form.content = '';
    form.reviewCount = null;
    form.iconFile = null;
    iconPreview.value = '';
    isSubmitting.value = false;
    // also reset the file input element
    const iconInput = document.getElementById('icon');
    if(iconInput) {
        iconInput.value = '';
    }
}

async function submitForm() {
    if (isSubmitting.value) return;

     // Basic Validation
    if (form.lv === null || form.name === '' || form.reviewCount === null) {
    Swal.fire('錯誤', '等級、名稱、升級要求為必填項目', 'error');
    return;
    }

    isSubmitting.value = true;

    const formData = new FormData();

    
    const finalPayload = {
        lv: form.lv,
        name: form.name,
        content: form.content,
        reviewCount: form.reviewCount,
    }
    
    const jsonString = JSON.stringify(finalPayload);
    const jsonBlob = new Blob([jsonString], { type: 'application/json' });
    formData.append('json', jsonBlob);
    
    if (form.iconFile) {
        formData.append('photo', form.iconFile);
    }
    try {
        await createLevel(formData);
    Swal.fire('成功', '新等級已成功新增！', 'success');
    emit('add-success');
    closeModal();
    } catch (error) {
    console.error('新增等級失敗:', error);
    Swal.fire('錯誤', error.message || '新增等級失敗，請稍後再試。', 'error');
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
    max-height: 90vh;
    display: flex;
    flex-direction: column;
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
    overflow-y: auto;
    padding-right: 15px; /* for scrollbar */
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

.form-group input[type="text"],
.form-group input[type="number"],
.form-group textarea {
    width: 100%;
    padding: 10px;
    border: 1px solid #ced4da;
    border-radius: 6px;
    font-size: 15px;
    transition: border-color 0.2s, box-shadow 0.2s;
}

.form-group input:focus,
.form-group textarea:focus {
    outline: none;
    border-color: #667eea;
    box-shadow: 0 0 0 2px rgba(102, 126, 234, 0.2);
}

.form-group input[type="file"] {
    font-size: 14px;
}

.icon-preview {
    margin-top: 15px;
}

.icon-preview img {
    max-width: 100px;
    max-height: 100px;
    border-radius: 6px;
    border: 1px solid #e9ecef;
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
