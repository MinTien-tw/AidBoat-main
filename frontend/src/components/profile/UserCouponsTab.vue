<template>
  <div class="user-coupons-tab">
    <!-- <h4 class="tab-title">我的優惠券</h4> -->

    <!-- Filter Buttons -->
    <div class="filter-controls">
      <div class="filter-buttons">
        <button @click="setFilter('unused')" :class="{ active: currentFilter === 'unused' }">未使用</button>
        <button @click="setFilter('expired')" :class="{ active: currentFilter === 'expired' }">已過期</button>
        <button @click="setFilter('used')" :class="{ active: currentFilter === 'used' }">已使用</button>
        <button @click="setFilter('all')" :class="{ active: currentFilter === 'all' }">全部</button>
      </div>
    </div>

    <div v-if="filteredCoupons.length > 0" class="coupons-grid">
      <div v-for="detail in filteredCoupons" :key="detail.id" class="coupon-card">
        <img 
          :src="detail.couponInfoDTO.photo ? `data:${detail.couponInfoDTO.photoType};base64,${detail.couponInfoDTO.photo}` : noImage" 
          class="coupon-image"
          alt="Coupon Image"
          >
        <div class="coupon-info">
          <div class="coupon-header">
            <h5>{{ detail.couponInfoDTO.name }}</h5>
            <button v-if="isUsable(detail)" @click="openRedeemModal(detail)" class="use-coupon-btn">使用</button>
          </div>
          <p class="coupon-condition">{{ detail.couponInfoDTO.content }}</p>
          <p class="coupon-location"><i class="bi bi-geo-alt"></i> {{ detail.couponInfoDTO.location }}</p>
          <p class="coupon-expiry">有效期限：{{ formatDate(detail.couponInfoDTO.expiryAt) }}</p>
          <details v-if="detail.couponInfoDTO.notes" class="coupon-notes-details">
            <summary>使用須知</summary>
            <p class="notes-text">{{ detail.couponInfoDTO.notes }}</p>
          </details>
        </div>
      </div>
    </div>
    <div v-else class="placeholder-content">
      <i class="bi bi-ticket-off"></i>
      <p>沒有符合篩選條件的優惠券。</p>
    </div>

    <RedeemCouponModal 
      v-if="showRedeemModal"
      :coupon="selectedCoupon"
      @close="closeRedeemModal"
      @redeem="handleRedeem"
    />
  </div>
</template>

<script setup>
import { onMounted, ref, computed } from 'vue';
import { findByUser, updateStatusByUser } from '@/services/couponDetail-api';
import noImage from '@/assets/no_image_logo.png';
import RedeemCouponModal from '@/components/profile/RedeemCouponModal.vue';
import Swal from 'sweetalert2';

const error = ref(null);
const CouponDetail = ref(null);
const currentFilter = ref('unused'); 

// Modal state
const showRedeemModal = ref(false);
const selectedCoupon = ref(null);

onMounted(()=>{
    fetchCouponDetail();
})

const fetchCouponDetail= async ()=>{
    error.value = null;
    try{
        const data = await findByUser();
        CouponDetail.value = data;
    }catch(err){
        error.value = err;
    }
}

const setFilter = (filter) => {
  currentFilter.value = filter;
};

const isUsable = (coupon) => {
  const now = new Date();
  now.setHours(0, 0, 0, 0);
  const expiryDate = coupon.couponInfoDTO.expiryAt ? new Date(coupon.couponInfoDTO.expiryAt) : null;
  return coupon.status === 0 && (!expiryDate || expiryDate >= now);
};

const filteredCoupons = computed(() => {
  if (!CouponDetail.value || !CouponDetail.value.list) {
    return [];
  }
  const now = new Date();
  now.setHours(0, 0, 0, 0);

  switch (currentFilter.value) {
    case 'used':
      return CouponDetail.value.list.filter(c => c.status === 1);
    case 'unused':
      return CouponDetail.value.list.filter(c => isUsable(c));
    case 'expired':
      return CouponDetail.value.list.filter(c => {
        const expiryDate = c.couponInfoDTO.expiryAt ? new Date(c.couponInfoDTO.expiryAt) : null;
        return c.status === 0 && expiryDate && expiryDate < now;
      });
    case 'all':
    default:
      return CouponDetail.value.list;
  }
});

const formatDate = (dateString) => {
  if (!dateString) return '無限制';
  return dateString.split('T')[0];
};

// Modal methods
const openRedeemModal = (coupon) => {
  selectedCoupon.value = coupon;
  showRedeemModal.value = true;
};

const closeRedeemModal = () => {
  showRedeemModal.value = false;
  selectedCoupon.value = null;
};

const handleRedeem = async (payload) => {
  // console.log('coupon:', payload.couponId, 'postalCode:', payload.postalCode);

  try {
    
    const redeemPayload = { usePostalCode: payload.postalCode };
    console.log('Redeem Payload:', redeemPayload)
    await updateStatusByUser(payload.couponId, redeemPayload);
    
    Swal.fire({
      title: '成功!',
      text: '優惠券已成功核銷。',
      icon: 'success',
      confirmButtonText: '確認'
    });
    
    closeRedeemModal();
    fetchCouponDetail(); 
  } catch (err) {
    const errorMessage = err.response?.data?.message || err.message || '核銷失敗，請稍後再試。';
    Swal.fire({
      title: '失敗!',
      text: errorMessage,
      icon: 'error',
      confirmButtonText: '關閉'
    });
  }
};

</script>

<style scoped>
@import url("https://cdn.jsdelivr.net/npm/bootstrap-icons@1.10.5/font/bootstrap-icons.css");

.user-coupons-tab {
  padding: 10px;
}

.tab-title {
  font-weight: 600;
  margin-bottom: 20px;
  color: #343a40;
}

.filter-controls {
  margin-bottom: 25px;
  display: flex;
  justify-content: center;
}

.filter-buttons {
  display: flex;
  gap: 10px;
  background-color: #f8f9fa;
  padding: 8px;
  border-radius: 30px;
  border: 1px solid #dee2e6;
}

.filter-buttons button {
  padding: 8px 20px;
  border: none;
  background-color: transparent;
  border-radius: 20px;
  cursor: pointer;
  font-weight: 500;
  transition: background-color 0.3s, color 0.3s;
}

.filter-buttons button.active {
  background-color: #0d6efd;
  color: #fff;
  box-shadow: 0 2px 4px rgba(0,0,0,0.1);
}

.placeholder-content {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  text-align: center;
  color: #6c757d;
  padding: 50px 20px;
  background-color: #f8f9fa;
  border: 1px dashed #dee2e6;
  border-radius: 8px;
  min-height: 300px;
}

.placeholder-content i {
  font-size: 4rem;
  color: #adb5bd;
  margin-bottom: 20px;
}

.placeholder-content p {
  font-size: 1.2rem;
  font-weight: 500;
  margin-bottom: 10px;
}

.coupons-grid {
  display: grid;
  grid-template-columns: 1fr; 
  gap: 20px;
  max-width: 800px; 
  margin: 0 auto; 
}

.coupon-card {
  display: flex;
  align-items: flex-start;
  border: 1px solid #e0e0e0;
  border-radius: 10px;
  overflow: hidden;
  background-color: #ffffff;
  box-shadow: 0 4px 8px rgba(0,0,0,0.05);
  transition: transform 0.3s ease, box-shadow 0.3s ease;
  padding: 20px;
}

.coupon-card:hover {
  transform: translateY(-5px);
  box-shadow: 0 6px 12px rgba(0,0,0,0.1);
}

.coupon-image {
  width: 420px; 
  height: 160px;
  object-fit: cover;
  margin-right: 20px;
  border-radius: 8px;
  flex-shrink: 0;
}

.coupon-info {
  display: flex;
  flex-direction: column;
  flex-grow: 1;
}

.coupon-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 8px;
}

.coupon-header h5 {
  margin: 0;
  font-size: 1.1rem;
  font-weight: 700;
  color: #333;
}

.use-coupon-btn {
  padding: 5px 12px;
  font-size: 0.85rem;
  font-weight: 600;
  color: #fff;
  background-color: #28a745;
  border: none;
  border-radius: 5px;
  cursor: pointer;
  transition: background-color 0.2s;
  flex-shrink: 0;
  margin-left: 10px;
}

.use-coupon-btn:hover {
  background-color: #218838;
}

.coupon-condition,
.coupon-location,
.coupon-expiry {
  font-size: 0.9rem;
  color: #555;
  margin: 0 0 8px 0;
}

.coupon-location {
  display: flex;
  align-items: center;
}

.coupon-location i {
  margin-right: 6px;
  color: #0d6efd;
}

.coupon-expiry {
  font-size: 0.85rem;
  color: #e74c3c;
  font-weight: 600;
}

.coupon-notes-details {
  margin-top: 8px;
}

.coupon-notes-details summary {
  cursor: pointer;
  font-weight: 600;
  font-size: 0.85rem;
  color: #6c757d;
  outline: none;
}

.coupon-notes-details summary::-webkit-details-marker {
  display: none;
}

.coupon-notes-details summary::before {
  /* content: '\f282'; Bootstrap Icon: chevron-down */
  font-family: 'bootstrap-icons';
  margin-right: 6px;
  display: inline-block;
  transition: transform 0.2s;
  font-size: 0.8rem;
}

.coupon-notes-details[open] summary::before {
  transform: rotate(180deg);
}

.notes-text {
  font-size: 0.8rem;
  color: #6c757d;
  padding: 8px 0 0 0;
  margin: 0;
  border-top: 1px solid #eee;
  margin-top: 6px;
  white-space: pre-wrap; 
}
</style>
