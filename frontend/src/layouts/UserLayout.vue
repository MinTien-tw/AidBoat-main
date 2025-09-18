<template>
  <div class="user-layout">
    <!-- 側邊欄 Header -->
    <header :class="['header-1', { 'blurred': isModalOpen }]">
      <!-- 歡迎用戶區塊 -->
      <div v-if="isLoggedIn" class="welcome-user">
        <i class="fas fa-user-circle"></i>
        <span class="welcome-text">歡迎，</span>
        <span class="user-name">{{ userName }}</span>
      </div>

      <div class="header-1_inner">
        <!-- Logo 區塊 -->
        <h1 class="header-1_logo">
          <router-link to="/" style="font-size: 40px">愛心方舟</router-link>
          <span style="font-size: 14px">啟動愛心方舟，守護每個需要溫暖的生命</span>
        </h1>

        <!-- 主要導覽連結 -->
        <nav class="header-1_nav">
          <ul>
            <li><a href="#" style="margin-left: 5px">最新消息</a></li>
            <li style="margin-top: 15px">
              <a href="#" style="margin-left: 5px">關於我</a>
            </li>
            <li style="margin-top: 15px">
              <a href="#" style="margin-left: 5px">聯絡我</a>
            </li>
          </ul>
        </nav>

        <!-- 主要功能按鈕 -->
        <nav class="header-1_button">
          <ul style="list-style-type: none; padding: 0">
            <li class="-recruit">
              <router-link to="/demand" class="c-gradation -accent button-3d" style="background-color: rgb(255 203 181)">
                募資需求清單
              </router-link>
            </li>
            <li>
              <router-link to="/otherDonations" class="c-gradation -accent button-3d"
                style="background-color: rgb(180 255 216)">
                自主捐贈提交
              </router-link>
            </li>
            <li>
              <router-link to="/donationManagement" class="c-gradation -accent button-3d"
                style="background-color: rgb(182 254 250)">
                捐贈紀錄
              </router-link>
            </li>
            <li>
              <router-link to="/user/activities" class="c-gradation -accent button-3d" style="background-color: rgb(255 223 114)">
                活動瀏覽
              </router-link>
            </li>
          </ul>
        </nav>

        <!-- 用戶相關導覽 -->
        <nav class="header-1_nav" style="margin-top: 2rem">
          <ul>
            <li v-if="isLoggedIn">
              <router-link class="nav-link" :to="`/user/profile/${userId}`">我的資訊</router-link>
            </li>
            <li v-if="!isLoggedIn">
              <router-link class="nav-link" to="/register/select_role">註冊</router-link>
            </li>
            <li v-if="!isLoggedIn">
              <router-link class="nav-link" to="/login">登入</router-link>
            </li>
            <li v-if="isLoggedIn">
              <a class="nav-link" href="#" @click="handleLogout">登出</a>
            </li>
          </ul>
        </nav>
      </div>
    </header>

    <!-- 內容區域 -->
    <div class="body-1">
      <div class="body__frame">
        <div class="body__content">
          <main>
            <div class="p-20">
              <div class="p-20__clip">
                <!-- 路由出口 -->
                <router-view />
              </div>
            </div>
          </main>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import { onMounted, ref } from "vue";
import { useRouter } from "vue-router";
import { logout } from "../services/auth-api";
import Swal from "sweetalert2";

export default {
  name: "UserLayout",
  setup() {
    const router = useRouter();

    // 用戶狀態管理
    const isLoggedIn = ref(false);
    const userName = ref("");
    const userId = ref(null);
    const userRole = ref("");

    // 彈窗狀態管理
    const isModalOpen = ref(false);

    // 檢查登入狀態
    const checkLoginStatus = () => {
      // 這裡可以從 localStorage、sessionStorage 或 Vuex store 獲取用戶信息
      const account = localStorage.getItem("user_account");
      const role = localStorage.getItem("user_role");
      if (account) {
        try {
          isLoggedIn.value = true;
          userName.value = account;
          userId.value = account;
          userRole.value = role || "";
        } catch (error) {
          console.error("解析用戶信息失敗:", error);
        }
      }
    };

    // 處理登出
    const handleLogout = async () => {
      try {
        // 確認登出
        const result = await Swal.fire({
          title: "確定要登出嗎？",
          icon: "question",
          showCancelButton: true,
          confirmButtonText: "確定",
          cancelButtonText: "取消",
          confirmButtonColor: "#3085d6",
          cancelButtonColor: "#d33",
        });
        if (result.isConfirmed) {
          // 顯示載入中
          Swal.fire({
            title: "登出中...",
            text: "正在處理登出請求",
            allowOutsideClick: false,
            didOpen: () => {
              Swal.showLoading();
            },
          });

          const response = await logout();
          console.log("登出結果:", response);
          if (response.success === true) {
            // 移除登入資訊
            localStorage.removeItem("jwt_token");
            localStorage.removeItem("user_account");
            localStorage.removeItem("user_role");
            localStorage.removeItem("user_id");

            // 顯示登出成功
            Swal.fire({
              title: "登出成功",
              icon: "success",
              text: "您已成功登出",
              timer: 1500,
              showConfirmButton: false,
            });
            // 跳轉到登入頁面
            router.push("/login");
          }
        } else {
          // 取消登出
          return;
        }
      } catch (error) {
        console.error("登出失敗:", error);
        Swal.fire({
          title: "登出失敗",
          icon: "error",
          timer: 1500,
        });
        // 如果登出失敗，則跳轉到登入頁面
        router.push("/login");
      }
    };

    onMounted(() => {
      checkLoginStatus();

      // 監聽彈窗狀態變化
      window.addEventListener('modal-state-change', (event) => {
        isModalOpen.value = event.detail.isOpen;
      });
    });

    return {
      isLoggedIn,
      userName,
      userId,
      userRole,
      isModalOpen,
      handleLogout,
    };
  },
};
</script>

<style scoped>
/* 整體佈局樣式 */
.user-layout {
  margin: 0;
  padding: 0;
  background-color: #FFE9EC !important;
  display: flex;
}

/* 側邊欄 Header 樣式 */
.header-1 {
  position: fixed;
  top: 0;
  left: 0;
  width: 17%;
  height: 100%;
  z-index: 1000;
  display: flex;
  flex-direction: column;
  transition: all 0.3s ease;
}

/* 當彈窗打開時，側邊欄的霧面效果 */
.header-1.blurred {
  backdrop-filter: blur(8px);
  -webkit-backdrop-filter: blur(8px);
  background-color: rgba(255, 233, 236, 0.8) !important;
}

.header-1_inner {
  width: 100%;
  height: 100%;
  display: flex;
  flex-direction: column;
  padding-top: 5rem;
  overflow-y: auto;
  box-sizing: border-box;
}

/* WebKit 瀏覽器捲軸樣式 */
.header-1_inner::-webkit-scrollbar {
  width: 8px;
}

.header-1_inner::-webkit-scrollbar-track {
  background-color: #f5f5f5;
  border-radius: 4px;
}

.header-1_inner::-webkit-scrollbar-thumb {
  background-color: #bbb;
  border-radius: 4px;
}

.header-1_inner::-webkit-scrollbar-thumb:hover {
  background-color: #b63838;
}

/* Firefox 瀏覽器捲軸樣式 */
.header-1_inner {
  scrollbar-color: #bbb #f5f5f5;
  scrollbar-width: thin;
}

/* Logo 區塊樣式 */
.header-1_logo {
  display: flex;
  flex-direction: column;
  margin-left: 3rem;
  padding-bottom: 20px;
  border-bottom: 1px solid #eee;
  margin-bottom: 30px;
}

.header-1_logo a {
  text-decoration: none;
  color: #e86b73;
  transition: color 0.3s ease;
  display: block;
  padding: 5px 0;
  font-weight: bold;
}

.header-1_logo a:hover {
  color: #e86b73;
}

.header-1_logo span:first-child {
  font-size: 40px;
  font-weight: bold;
  color: #e86b73;
}

.header-1_logo span:last-child {
  font-size: 14px;
  color: #e86b73;
  margin-top: 5px;
}

/* 主要導覽連結樣式 */
.header-1_nav {
  margin-left: 3rem;
  font-size: 20px;
}

.header-1_nav ul {
  list-style-type: none;
  padding: 0;
  margin: 0;
}

.header-1_nav li {
  margin-bottom: 15px;
}

.header-1_nav a {
  text-decoration: none;
  color: #736e6b;
  transition: color 0.3s ease;
  display: block;
  padding: 5px 0;
  font-weight: bold;
}

.header-1_nav a:hover {
  color: #007bff;
}

/* 底部按鈕區塊樣式 */
.header-1_button {
  margin-top: auto;
  width: 100%;
  padding-bottom: 30px;
}

.header-1_button ul {
  list-style-type: none;
  padding: 0;
  margin: 0;
}

.header-1_button li {
  height: 4rem;
  margin-bottom: 10px;
}

.header-1_button a {
  height: 100%;
  display: flex;
  align-items: center;
  justify-content: flex-start;
  text-align: left;
  text-transform: uppercase;
  font-size: 20px;
  font-weight: 600;
  color: #665f59;
  text-decoration: none;
  border-radius: 0 50px 50px 0;
  border: 2px solid rgba(0, 0, 0, 0.1);
  border-bottom: 4px solid rgba(0, 0, 0, 0.15);
  transition: all 0.3s ease;
  padding-left: 3rem;
}

.header-1_button a:hover {
  opacity: 0.85;
  border-color: rgba(0, 0, 0, 0.2);
  border-bottom: 4px solid rgba(0, 0, 0, 0.25);
}

.header-1_button a:hover::after {
  content: '→';
  position: absolute;
  right: 20px;
  top: 50%;
  transform: translateY(-50%);
  font-size: 18px;
  color: #333;
  font-weight: bold;
  transition: all 0.3s ease;
}

/* 立體按鈕效果 */
.button-3d {
  border-radius: 0 50px 50px 0 !important;
  position: relative;
  box-shadow: none;
  transition: all 0.2s ease;
}



.button-3d:hover {
  opacity: 0.9;
}

.button-3d:active {
  opacity: 0.8;
}

/* 主內容區塊樣式 */
.body-1 {
  margin-left: 17%;
  width: 83%;
  position: relative;
  background-color: #FFE9EC;
  box-sizing: border-box;
  min-height: 100vh;
}

.body__frame {
  width: 80%;
  position: fixed;
  top: 0;
  right: 0;
  height: 95%;
  background-color: #f8f2ee;
  box-sizing: border-box;
  border-radius: 25px;
  margin: 20px;
  overflow: hidden;
}

/* 添加頂部遮罩來保持圓角效果 */
.body__frame::before {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  height: 25px;
  background: #f8f2ee;
  z-index: 10;
  pointer-events: none;
  border-radius: 25px 25px 0 0;
}

.body__content {
  width: 100%;
  height: 100%;
  background-color: #FFE9EC;
  border-radius: 20px;
  /* 內容區塊圓角，這與 body__frame 的 overflow: hidden 可能有視覺衝突 */
  overflow-y: auto;
  /* 允許內容滾動 */
  box-sizing: border-box;
  overflow-x: hidden;
  /* 隱藏水平滾動條 */
  position: relative;
  z-index: 11;
}

/* WebKit 瀏覽器捲軸樣式 - 參考明照園網站 */
.body__content::-webkit-scrollbar {
  width: 8px;
  /* 更細的滾動條 */
}

.body__content::-webkit-scrollbar-track {
  background-color: transparent;
  /* 透明軌道 */
  border-radius: 4px;
}

.body__content::-webkit-scrollbar-thumb {
  background-color: rgba(0, 0, 0, 0.2);
  /* 半透明黑色 */
  border-radius: 4px;
  border: none;
  /* 移除邊框 */
  transition: background-color 0.3s ease;
  /* 平滑過渡 */
}

.body__content::-webkit-scrollbar-thumb:hover {
  background-color: rgba(0, 0, 0, 0.4);
  /* 懸停時更明顯 */
}

/* Firefox 瀏覽器捲軸樣式 */
.body__content {
  scrollbar-color: rgba(0, 0, 0, 0.2) transparent;
  /* 半透明滾動條 */
  scrollbar-width: thin;
  position: relative;
  z-index: 15;
  padding-top: 10px;
}


/* 讓 pseudo 能超出卡片 */
.p-20 {
  position: relative;
  overflow: visible;
  /* ← 不再裁掉超出的部分 */
  z-index: 16;
  /* 比 .body__content 再高一點，保險 */
}

/* 這層才負責白底 + 圓角裁切 */
.p-20__clip {
  background: #fff;
  border-radius: 25px;
  overflow: hidden;
  /* 只裁內部內容，不裁 ::before */
  padding: 28px 20px 20px;
  /* 原本 .p-20 的內距搬到這裡 */
}

/* 你的鉤子 / 圈圈：現在可以用負值往上長出白邊 */
.p-20::before {
  content: "";
  position: absolute;
  top: -11px;
  /* 想更高再負更多，比如 -10px */
  left: 24px;
  right: 24px;
  height: 140px;
  background-image: url('@/assets/lg-main_1.svg');
  background-repeat: repeat-x;
  background-position: top center;
  background-size: 70px 33px;
  pointer-events: none;
  opacity: .95;
  z-index: 17;
  /* 蓋在 clip 之上 */
}

/* 仍需保留頁框遮罩（圓角）就讓它比內容低一點即可 */
.body__frame::before {
  z-index: 10;
}


/* 歡迎用戶樣式 */
.welcome-user {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 12px 16px;
  background: #efb1b5;
  color: #ffffff;
  border-radius: 0 100px 100px 0;
  margin-top: 15px;
  box-shadow: 0 4px 15px rgba(232, 107, 115, 0.3);
  font-size: 14px;
  font-weight: 500;
  transition: all 0.3s ease;
  max-width: 60%;
}

.welcome-user:hover {
  transform: translateY(-2px);
  box-shadow: 0 6px 20px rgba(232, 107, 115, 0.4);
}

.welcome-user i {
  font-size: 18px;
  color: rgba(255, 255, 255, 0.9);
}

.welcome-text {
  color: rgba(255, 255, 255, 0.9);
  font-weight: 400;
}

.user-name {
  color: white;
  font-weight: 600;
  text-shadow: 0 1px 2px rgba(0, 0, 0, 0.1);
}
</style>
