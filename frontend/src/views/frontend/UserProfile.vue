<template>
  <div class="demand-page" style="padding: 20px;">

  <div class="user-profile-layout">
    
    <aside class="profile-sidebar">
      <div class="sidebar-content">
        <div class="text-center mb-4">
          <img :src="profileData?.picture || '/src/assets/user-type-A-01.png'" alt="Profile Picture" class="profile-img rounded-circle">
          <h5 class="mt-3">{{ profileData?.fullname }}</h5>
        </div>

        <hr>

        
        <div class="info-section">
          <h6>會員等級</h6>
          <div v-if="levelData" class="level-card">
            <div class="level-header">
              <img :src="`data:${levelData.iconType};base64,${levelData.icon}` || '/src/assets/no_image_logo.png'" alt="Level Icon" class="level-icon">
              <div class="level-name">Lv {{ levelData.lv }} {{ levelData.name }}</div>
            </div>
            <div class="level-description">{{ levelData.content }}</div>
            <div class="progress-wrapper mt-2">
              <div class="user-profile-progress">
                <div class="user-profile-progress-bar" role="progressbar" :style="{ width: (levelData.currentReviewCount / levelData.nextMinReviewCount * 100) + '%' }"></div>
              </div>
              <i v-if="levelData.nextMinReviewCount > 0" class="bi bi-heart-fill progress-heart" :style="{ left: (levelData.currentReviewCount / levelData.nextMinReviewCount * 100) + '%' }"></i>
            </div>
            <div class="level-stats mt-2 d-flex flex-column">
                <small class="text-muted align-self-end">審核數: {{ levelData.currentReviewCount }} / {{ levelData.nextMinReviewCount }}</small>
                <p class="text-muted">需求捐贈累積數量: {{ levelData.donationCount }}</p>
                <p class="text-muted">自主捐贈累積數量: {{ levelData.otherDonationCount }}</p>
            </div>
          </div>
          <div v-else class="level-card skeleton-card">
            <div class="level-header">
                <div class="skeleton skeleton-icon"></div>
                <div class="skeleton skeleton-title"></div>
            </div>
            <div class="skeleton skeleton-text mt-2"></div>
            <div class="skeleton skeleton-progress mt-2"></div>
            <div class="skeleton skeleton-text mt-2 w-50 ms-auto"></div>
            <div class="skeleton skeleton-text mt-1 w-75"></div>
            <div class="skeleton skeleton-text mt-1 w-75"></div>
          </div>
        </div>

        <hr>

        
        <div class="info-section">
          <h6>帳號資訊</h6>
          <div v-if="profileData">
            <p><i class="bi bi-person-badge"></i> {{ profileData.account || 'N/A' }}</p>
            <p><i class="bi bi-envelope-fill"></i> {{ profileData.email || 'N/A' }}</p>
            <p><i class="bi bi-calendar-check"></i> 註冊於 {{ formatDate(profileData.createdAt) }}</p>
            <p><i class="bi bi-telephone-fill"></i> {{ profileData.phone || 'N/A' }}</p>
            <p><i class="bi bi-geo-alt-fill"></i> {{ profileData.address || 'N/A' }}</p>
          </div>
          <div v-else>
             <div class="skeleton skeleton-text mb-2"></div>
             <div class="skeleton skeleton-text mb-2"></div>
             <div class="skeleton skeleton-text"></div>
          </div>
        </div>

        

        <div class="mt-auto text-center">
           <button class="btn btn-primary btn-sm w-100">編輯個人資料</button>
        </div>
      </div>
    </aside>

    <!-- Right Content Area -->
    <main class="main-content">
      <div class="tabs-navigation">
        <button 
          class="tab-button"
          :class="{ 'active': activeTab === 'levelInfo' }"
          @click="activeTab = 'levelInfo'"
        >
          <i class="bi bi-award-fill"></i> 等級說明
        </button>
        <button 
          class="tab-button"
          :class="{ 'active': activeTab === 'coupons' }"
          @click="activeTab = 'coupons'"
        >
          <i class="bi bi-ticket-detailed-fill"></i> 優惠券
        </button>
      </div>

      <div class="tab-content">
        <div v-if="activeTab === 'levelInfo'">
          <LevelInfoTab :levels="allLevel.list" :user-level="levelData" />
        </div>
        <div v-if="activeTab === 'coupons'">
          <UserCouponsTab />
        </div>
      </div>
    </main>
  </div>
  </div>
</template>

<script setup>
import { onMounted,ref } from 'vue';
import { findReviewCountByUser,findAllLevel } from '@/services/level-api';
import { getUserProfile } from '@/services/profile-api';
import LevelInfoTab from '@/components/profile/LevelInfoTab.vue';
import UserCouponsTab from '@/components/profile/UserCouponsTab.vue';

const error = ref(null);
const allLevel = ref([]);
const levelData = ref(null);
const profileData = ref(null);
const activeTab = ref('levelInfo');

const formatDate = (dateString) => {
  if (!dateString) return 'N/A';
  const date = new Date(dateString);
  return date.toLocaleDateString();
};

onMounted(()=>{
    fetchProfile();
    fetchLevel();
    fetchAllLevel();
})


const fetchLevel = async ()=>{
    error.value = null;

    try{
        const data = await findReviewCountByUser();
        levelData.value = data;
        console.log(levelData.value);

    }catch(err){
        error.value = err;
    }
    
}

const fetchAllLevel = async ()=>{
    error.value = null;
    try{
        const data = await findAllLevel();
        allLevel.value = data;
        console.log(allLevel.value);

    }catch(err){
        error.value = err;
    }
}

const fetchProfile = async ()=>{
    error.value = null;
    try{
        const data = await getUserProfile();
        profileData.value = data;
        console.log(profileData.value);
    }catch(err){
        error.value = err;
    }
}
</script>

<style scoped>
/* Import Bootstrap Icons */
@import url("https://cdn.jsdelivr.net/npm/bootstrap-icons@1.10.5/font/bootstrap-icons.css");

.user-profile-layout {
  display: flex;
  height: calc(100vh - 100px); 
  background-color: #f8f9fa;
}

.profile-sidebar {
  width: 320px;
  background-color: #fff;
  box-shadow: 2px 0 10px rgba(0, 0, 0, 0.05);
  padding: 30px;
  display: flex;
  flex-direction: column;
}

.sidebar-content {
  display: flex;
  flex-direction: column;
  height: 100%;
}

.main-content {
  flex-grow: 1;
  padding: 30px;
  overflow-y: auto;
}
/* WebKit 瀏覽器捲軸樣式 */
.main-content::-webkit-scrollbar {
  width: 4px; /* 更細的滾動條 */
}
.main-content::-webkit-scrollbar-track {
  background-color: transparent; /* 透明軌道 */
  border-radius: 4px;
}
.main-content::-webkit-scrollbar-thumb {
  background-color: rgba(0, 0, 0, 0.2); /* 半透明黑色 */
  border-radius: 4px;
  border: none; /* 移除邊框 */
  transition: background-color 0.3s ease; /* 平滑過渡 */
}
.main-content::-webkit-scrollbar-thumb:hover {
  background-color: rgba(0, 0, 0, 0.4); /* 懸停時更明顯 */
}
/* Firefox 瀏覽器捲軸樣式 */
.main-content {
  scrollbar-color: rgba(0, 0, 0, 0.2) transparent; /* 半透明滾動條 */
  scrollbar-width: thin;
}

.profile-img {
  width: 100px;
  height: 100px;
  object-fit: cover;
  /* border: 3px solid #e9ecef; */
}

.info-section h6 {
  font-weight: 600;
  color: #495057;
  margin-bottom: 1rem;
}

.info-section p {
  margin-bottom: 0.5rem;
  color: #6c757d;
  display: flex;
  align-items: center;
  font-size: 0.9rem;
}

.info-section i {
  margin-right: 10px;
  color: #adb5bd;
  font-size: 1.2rem;
}

.level-card {
  background-color: #f8f9fa;
  border-radius: 8px;
  padding: 15px;
  border: 1px solid #e9ecef;
}

.level-header {
  display: flex;
  align-items: center;
  margin-bottom: 0.5rem;
}

.level-icon {
  width: 32px;
  height: 32px;
  margin-right: 10px;
  object-fit: cover;
  border-radius: 50%;
}

.level-name {
  font-weight: bold;
  font-size: 1.1rem;
  color: #343a40;
}

.level-description {
  font-size: 0.9rem;
  color: #6c757d;
  margin-top: 5px;
}

.level-stats small,
.level-stats p {
    line-height: 1.5;
}

.progress-wrapper {
  position: relative;
  padding-top: 10px; /* Make space for the heart */
}

.progress-wrapper .progress-heart {
  position: absolute;
  top: 3px;
  transform: translateX(-50%);
  color: #e54b6b;
  font-size: 16px;
  transition: left 0.4s ease;
}

.user-profile-progress {
  height: 8px;
  border-radius: 4px;
  background-color: #e9ecef; /* Track color */
  overflow: hidden; 
}

.user-profile-progress-bar {
  height: 100%;
  background-color: #0d6efd; /* Fill color (Bootstrap blue) */
  border-radius: 4px;
  transition: width 0.4s ease;
}

.btn-primary {
    background-color: #4a90e2;
    border-color: #4a90e2;
}

.btn-primary:hover {
    background-color: #357abd;
    border-color: #357abd;
}

/* Tab Styles */
.tabs-navigation {
  display: flex;
  gap: 10px;
  border-bottom: 2px solid #dee2e6;
  margin-bottom: 20px;
}

.tab-button {
  padding: 10px 20px;
  border: none;
  background-color: transparent;
  cursor: pointer;
  font-size: 1rem;
  font-weight: 500;
  color: #6c757d;
  position: relative;
  transition: color 0.3s ease;
  display: flex;
  align-items: center;
  gap: 8px;
}

.tab-button.active {
  color: #4a90e2;
}

.tab-button::after {
  content: '';
  position: absolute;
  bottom: -2px;
  left: 0;
  right: 0;
  height: 2px;
  background-color: #4a90e2;
  transform: scaleX(0);
  transition: transform 0.3s ease;
}

.tab-button.active::after {
  transform: scaleX(1);
}

.tab-content {
  background-color: #fff;
  padding: 20px;
  border-radius: 8px;
  box-shadow: 0 2px 10px rgba(0, 0, 0, 0.05);
}

/* Skeleton Styles */
.skeleton {
  background-color: #e9ecef;
  border-radius: 4px;
}

.skeleton-card .skeleton-icon {
    width: 32px;
    height: 32px;
    border-radius: 50%;
    margin-right: 10px;
}

.skeleton-card .skeleton-title {
  width: 60%;
  height: 1.1rem;
}

.skeleton-card .skeleton-text {
  width: 100%;
  height: 0.9rem;
}

.skeleton-card .skeleton-progress {
  width: 100%;
  height: 8px;
}

.info-section .skeleton-text {
    height: 1rem;
    width: 80%;
}

</style>