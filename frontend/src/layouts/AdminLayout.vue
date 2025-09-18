<template>
  <div>
    <!-- 側邊欄 -->
    <aside class="admin-sidebar">
      <div class="admin-sidebar_inner">
        <div class="admin-sidebar_logo">
          <h1>愛心方舟</h1>
          <span>慈善團體管理介面</span>
        </div>

        <nav class="admin-sidebar_nav">
          <ul>
            <li>
              <RouterLink to="/admin/dashboard" class="nav-link"
                @click="updateCurrentPage('儀表板', 'fas fa-tachometer-alt')"><i class="fas fa-tachometer-alt"></i>儀表板
              </RouterLink>
            </li>
            <li>
              <RouterLink to="/admin/items" class="nav-link" @click="updateCurrentPage('物資品項管理', 'fas fa-boxes')"><i
                  class="fas fa-boxes"></i>物資品項管理</RouterLink>
            </li>
            <li>
              <RouterLink to="/admin/demand" class="nav-link"
                @click="updateCurrentPage('募資需求管理', 'fas fa-hand-holding-heart')"><i
                  class="fas fa-hand-holding-heart"></i>募資需求管理</RouterLink>
            </li>
            <li>
              <RouterLink to="/admin/disasterInfoManagement" class="nav-link"
                @click="updateCurrentPage('智能募資助手', 'fas fa-exclamation-triangle')">
                <i class="fas fa-exclamation-triangle"></i>智能募資助手
              </RouterLink>
            </li>
            <li>
              <RouterLink to="/admin/review" class="nav-link" @click="updateCurrentPage('捐贈管理', 'fas fa-gift')"><i
                  class="fas fa-gift"></i>捐贈管理</RouterLink>
            </li>
            <li>
              <RouterLink to="/admin/distribution" class="nav-link" @click="updateCurrentPage('分發列表', 'fas fa-list')">
                <i class="fas fa-list"></i> 分發列表
              </RouterLink>
            </li>
            <li>
              <RouterLink to="/admin/volunteerrecruitments/list" class="nav-link"
                @click="updateCurrentPage('志工招募管理', 'fas fa-users')">
                <i class="fas fa-users"></i>志工招募管理
              </RouterLink>
            </li>
            <li>
              <RouterLink to="/admin/event/list" class="nav-link"
                @click="updateCurrentPage('活動發布管理', 'fas fa-calendar-alt')">
                <i class="fas fa-calendar-alt"></i>活動發布管理
              </RouterLink>
            </li>
            <li><a href="#" class="nav-link" @click="updateCurrentPage('用戶管理', 'fas fa-user-cog')"><i
                  class="fas fa-user-cog"></i>用戶管理</a></li>
            <li><a href="#" class="nav-link" @click="updateCurrentPage('系統設定', 'fas fa-cogs')"><i
                  class="fas fa-cogs"></i>系統設定</a></li>
          </ul>
        </nav>
      </div>
    </aside>

    <!-- 主要內容區域 -->
    <div class="admin-main-content-wrapper">
      <!-- 頂部導覽列 -->
      <nav class="admin-top-navbar">
        <div class="navbar-brand">
          <i :class="currentPageIcon" style="margin-right: 12px; color: #1978e5;"></i>
          {{ currentPageTitle }}
        </div>

        <div class="user-info">
          <div class="user-avatar">
            <i class="fas fa-user"></i>
          </div>
          <span class="user-name">{{ userDisplayName }}</span>
          <div class="nav-item">
            <RouterLink to="/admin/charity/profile" class="nav-link" @click="getProfileData">
              <i class="fas fa-user-cog"></i>
              {{ userRole === 'CHARITY' ? '慈善團體設定' : '個人設定' }}
            </RouterLink>
          </div>
          <div class="nav-item">
            <a href="#" class="nav-link" @click="handleLogout">
              <i class="fas fa-sign-out-alt"></i>
              登出
            </a>
          </div>
        </div>
      </nav>

      <!-- 內容區域 -->
      <div class="admin-content-area">
        <RouterView />
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, provide, onMounted } from 'vue'
import { logout } from '../services/auth-api'
import Swal from 'sweetalert2'
import { useRouter } from 'vue-router'
import { getProfile } from '../services/profile-api'
const currentPageTitle = ref('儀錶板')
const currentPageIcon = ref('fas fa-bars')
const userAccount = ref('')
const userRole = ref('')
const userDisplayName = ref('管理員')
const router = useRouter()


const updateCurrentPage = (title, icon) => {
  currentPageTitle.value = title
  currentPageIcon.value = icon
}


onMounted(() => {
  // 檢查登入狀態
  const token = localStorage.getItem('jwt_token')
  const role = localStorage.getItem('user_role')

  if (!token || (role !== 'ADMIN' && role !== 'CHARITY')) {
    // 未登入或權限不足，跳轉到登入頁面
    router.push('/login')
    return
  }

  // 設定用戶角色和顯示名稱
  userRole.value = role
  if (role === 'CHARITY') {
    userDisplayName.value = '慈善團體'
  } else if (role === 'ADMIN') {
    userDisplayName.value = '管理員'
  }

  // 響應式側邊欄切換
  const sidebarToggle = document.querySelector('.fa-bars')
  const sidebar = document.querySelector('.admin-sidebar')

  const account = localStorage.getItem('user_account')
  if (account) {
    userAccount.value = account
  }

  if (sidebarToggle && sidebar) {
    sidebarToggle.addEventListener('click', function () {
      sidebar.classList.toggle('show')
    })
  }
})

const getProfileData = async () => {
  try {
    // 從 localStorage 取得用戶 ID
    const userId = localStorage.getItem('user_id')
    if (!userId) {
      console.warn('未找到用戶 ID')
      return
    }

    const response = await getProfile(userId)
    if (response.success === true) {
      console.log('個人資料:', response.data)
      // 這裡可以將資料存儲到 store 或 state 中
      // 供其他組件使用
    }
  } catch (error) {
    console.error('取得個人資料失敗:', error)
  }
}

const handleLogout = async () => {
  try {
    // 確認登出
    const result = await Swal.fire({
      title: '確定要登出嗎？',
      icon: 'question',
      showCancelButton: true,
      confirmButtonText: '確定',
      cancelButtonText: '取消',
      confirmButtonColor: '#3085d6',
      cancelButtonColor: '#d33'
    })
    if (result.isConfirmed) {
      // 顯示載入中
      Swal.fire({
        title: '登出中...',
        text: '正在處理登出請求',
        allowOutsideClick: false,
        didOpen: () => {
          Swal.showLoading()
        }
      })


      const response = await logout()
      if (response.success === true) {
        // 移除登入資訊
        localStorage.removeItem('jwt_token')
        localStorage.removeItem('user_account')
        localStorage.removeItem('user_role')
        localStorage.removeItem('user_id')

        // 顯示登出成功
        Swal.fire({
          title: '登出成功',
          icon: 'success',
          text: '您已成功登出',
          timer: 1500,
          showConfirmButton: false,
        })
        // 跳轉到登入頁面
        router.push('/login')
      }
    } else {
      // 取消登出
      return
    }
  } catch (error) {
    console.error('登出失敗:', error)
    Swal.fire({
      title: '登出失敗',
      icon: 'error',
      timer: 1500,
    })
    // 如果登出失敗，則跳轉到登入頁面
    router.push('/login')
  }
}


provide('currentPageTitle', currentPageTitle)
provide('currentPageIcon', currentPageIcon)
provide('updateCurrentPage', updateCurrentPage)
provide('getProfileData', getProfileData)

</script>

<style scoped>
body {
  margin: 0;
  padding: 0;
  background-color: #f8f9fc;
  font-family: Inter, 'Noto Sans', sans-serif;
}

/* 側邊欄樣式 */
.admin-sidebar {
  position: fixed;
  top: 0;
  left: 0;
  width: 280px;
  height: 100vh;
  background: linear-gradient(180deg, #DD3F57 0%, #DD3F57 100%);
  box-shadow: 4px 0 20px rgba(0, 0, 0, 0.1);
  z-index: 1000;
  display: flex;
  flex-direction: column;
  color: white;
}

.admin-sidebar_inner {
  width: 100%;
  height: 100%;
  display: flex;
  flex-direction: column;
  padding: 0;
  overflow-y: auto;
  box-sizing: border-box;
}

.admin-sidebar_inner::-webkit-scrollbar {
  width: 6px;
}

.admin-sidebar_inner::-webkit-scrollbar-track {
  background-color: rgba(255, 255, 255, 0.1);
  border-radius: 3px;
}

.admin-sidebar_inner::-webkit-scrollbar-thumb {
  background-color: rgba(255, 255, 255, 0.3);
  border-radius: 3px;
}

.admin-sidebar_inner::-webkit-scrollbar-thumb:hover {
  background-color: rgba(255, 255, 255, 0.5);
}

/* Logo 區塊 */
.admin-sidebar_logo {
  padding: 30px 20px;
  border-bottom: 1px solid rgba(255, 255, 255, 0.1);
  background-color: rgba(255, 255, 255, 0.05);
}

.admin-sidebar_logo h1 {
  color: white;
  font-size: 24px;
  font-weight: 700;
  margin: 0 0 4px 0;
}

.admin-sidebar_logo span {
  color: rgba(255, 255, 255, 0.8);
  font-size: 13px;
  font-weight: 400;
}

/* 導覽選單 */
.admin-sidebar_nav {
  flex: 1;
  padding: 20px 0;
}

.admin-sidebar_nav ul {
  list-style-type: none;
  padding: 0;
  margin: 0;
}

.admin-sidebar_nav li {
  margin: 4px 0;
}

.admin-sidebar_nav li a,
.admin-sidebar_nav li .nav-link {
  display: flex;
  align-items: center;
  padding: 14px 25px;
  color: rgba(255, 255, 255, 0.9);
  text-decoration: none;
  transition: all 0.3s ease;
  font-size: 15px;
  font-weight: 500;
  border-left: 3px solid transparent;
}

.admin-sidebar_nav li a:hover,
.admin-sidebar_nav li a.active,
.admin-sidebar_nav li .nav-link:hover,
.admin-sidebar_nav li .nav-link.router-link-active {
  background-color: rgba(255, 255, 255, 0.1);
  color: white;
  border-left-color: rgba(255, 255, 255, 0.8);
}

.admin-sidebar_nav li a i,
.admin-sidebar_nav li .nav-link i {
  margin-right: 12px;
  width: 16px;
  text-align: center;
}

/* 主要內容區塊 */
.admin-main-content-wrapper {
  margin-left: 280px;
  width: calc(100% - 280px);
  display: flex;
  flex-direction: column;
  min-height: 100vh;
}

/* 頂部導覽列 */
.admin-top-navbar {
  background-color: white;
  padding: 0 30px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);
  display: flex;
  justify-content: space-between;
  align-items: center;
  height: 80px;
  z-index: 999;
  border-bottom: 1px solid #e9ecef;
}

.admin-top-navbar .navbar-brand {
  font-weight: 600;
  color: #111418;
  font-size: 18px;
}

.admin-top-navbar .nav-item {
  margin-left: 20px;
}

.admin-top-navbar .nav-link {
  color: #637488;
  padding: 8px 16px;
  border-radius: 8px;
  transition: all 0.3s ease;
  font-size: 14px;
  font-weight: 500;
  text-decoration: none;
  display: flex;
  align-items: center;
  gap: 8px;
}

.admin-top-navbar .nav-link:hover {
  background-color: #f8f9fc;
  color: #1978e5;
}

.admin-top-navbar .nav-link i {
  font-size: 16px;
}

.admin-top-navbar .user-info {
  display: flex;
  align-items: center;
  gap: 12px;
}

.admin-top-navbar .user-avatar {
  width: 36px;
  height: 36px;
  border-radius: 50%;
  background-color: #1978e5;
  display: flex;
  align-items: center;
  justify-content: center;
  color: white;
  font-weight: 600;
  font-size: 14px;
}

.admin-top-navbar .user-name {
  color: #111418;
  font-weight: 500;
  font-size: 14px;
}

/* 內容區域 */
.admin-content-area {
  padding: 30px;
  flex-grow: 1;
  background-color: #f8f9fc;
  overflow-y: auto;
}

.submenu {
  list-style-type: none;
  margin: 4px 0 0 0;
  padding-left: 20px;
  /* 往右縮排 */
  border-left: 2px solid rgba(255, 255, 255, 0.2);
  /* 左側層級線 */
}

.submenu .nav-link {
  font-size: 14px;
  padding: 10px 18px;
  margin: 4px 0;
  color: rgba(255, 255, 255, 0.85);
  border-radius: 6px;
  transition: all 0.2s ease;
}

.submenu .nav-link:hover,
.submenu .nav-link.router-link-active {
  background-color: rgba(255, 255, 255, 0.15);
  color: #fff;
}

/* 響應式設計 */
@media (max-width: 768px) {
  .admin-sidebar {
    transform: translateX(-100%);
    transition: transform 0.3s ease;
  }

  .admin-sidebar.show {
    transform: translateX(0);
  }

  .admin-main-content-wrapper {
    margin-left: 0;
    width: 100%;
  }

  .admin-top-navbar {
    padding: 0 20px;
  }
}
</style>