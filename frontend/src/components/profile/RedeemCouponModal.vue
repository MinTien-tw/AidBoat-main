<template>
  <Teleport to="body">
    <div class="modal-backdrop" @click.self="$emit('close')">
      <div class="modal-panel">
        <div class="modal-header">
          <h4>核銷優惠券</h4>
          <button @click="$emit('close')" class="close-btn">&times;</button>
        </div>
        <div class="modal-body">
          <p v-if="coupon && coupon.couponInfoDTO">您正在使用：<strong>{{ coupon.couponInfoDTO.name }}</strong></p>
          <div class="form-group">
            <label for="postal-code">請輸入使用地區的郵遞區號：</label>
            <input type="text" id="postal-code" v-model="postalCode" placeholder="例如：100" class="form-control">
          </div>
          <p v-if="error" class="error-text">{{ error }}</p>
        </div>
        <div class="modal-footer">
          <button @click="$emit('close')" class="btn btn-secondary">取消</button>
          <button @click="submitRedemption" class="btn btn-primary">確認核銷</button>
        </div>
      </div>
    </div>
  </Teleport>
</template>

<script setup>
import { ref } from 'vue';

const props = defineProps({
  coupon: {
    type: Object,
    required: true
  }
});

const emit = defineEmits(['close', 'redeem']);

const postalCode = ref('');
const error = ref('');

const submitRedemption = () => {
  // Basic validation for postal code (e.g., 3 to 6 digits for Taiwan)
  if (!/^\d{3,6}$/.test(postalCode.value)) {
    error.value = '請輸入有效的郵遞區號。';
    return;
  }
  error.value = '';
  emit('redeem', {
    couponId: props.coupon.id,
    postalCode: postalCode.value
  });
};
</script>

<style scoped>
.modal-backdrop {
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

.modal-panel {
  background-color: #fff;
  border-radius: 8px;
  box-shadow: 0 5px 15px rgba(0, 0, 0, 0.5);
  width: 90%;
  max-width: 450px;
  display: flex;
  flex-direction: column;
}

.modal-header {
  padding: 15px 20px;
  border-bottom: 1px solid #dee2e6;
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.modal-header h4 {
  margin: 0;
  font-weight: 600;
}

.close-btn {
  border: none;
  background: none;
  font-size: 1.5rem;
  cursor: pointer;
  padding: 0;
  line-height: 1;
}

.modal-body {
  padding: 20px;
}

.form-group {
  margin-top: 15px;
}

.form-group label {
  display: block;
  margin-bottom: 8px;
  font-weight: 500;
}

.form-control {
  width: 100%;
  padding: 8px 12px;
  border: 1px solid #ced4da;
  border-radius: 4px;
  font-size: 1rem;
}

.error-text {
  color: #dc3545;
  font-size: 0.9rem;
  margin-top: 10px;
}

.modal-footer {
  padding: 15px 20px;
  border-top: 1px solid #dee2e6;
  display: flex;
  justify-content: flex-end;
  gap: 10px;
}

.btn {
  padding: 8px 16px;
  border-radius: 5px;
  border: 1px solid transparent;
  cursor: pointer;
  font-weight: 500;
}

.btn-secondary {
  background-color: #6c757d;
  color: white;
  border-color: #6c757d;
}

.btn-primary {
  background-color: #0d6efd;
  color: white;
  border-color: #0d6efd;
}
</style>
