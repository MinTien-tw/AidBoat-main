<template>
  <div class="demand-page">
    <button class="back-btn" @click="goBack">返回上一頁</button>

    <div v-if="loading" class="loading">載入中...</div>
    <div v-else-if="!volunteer.id" class="no-data">活動不存在</div>

    <div v-else class="cards-wrapper">
      <!-- 主辦方資訊卡片 -->
      <div class="card organizer-card">
        <div v-if="volunteer.organizerPhoto" class="organizer-image-wrapper">
          <img
            :src="volunteer.organizerPhoto"
            alt="慈善團體圖片"
            class="organizer-image"
          />
        </div>
        <h3>主辦方資訊</h3>
        <p>
          <strong>團體名稱：</strong>{{ volunteer.organizerName || "未知" }}
        </p>
        <p><strong>Email：</strong>{{ volunteer.organizerEmail || "N/A" }}</p>
        <p><strong>電話：</strong>{{ volunteer.organizerPhone || "N/A" }}</p>
        <p><strong>地址：</strong>{{ volunteer.organizerAddress || "N/A" }}</p>
      </div>

      <!-- 志工招募資訊卡片 -->
      <div class="card volunteer-card">
        <h2 class="volunteer-title">{{ volunteer.title || "活動詳情" }}</h2>
        <p class="volunteer-description">{{ volunteer.description }}</p>
        <div class="volunteer-info">
          <p><strong>地點：</strong>{{ volunteer.location || "N/A" }}</p>
          <p><strong>開始：</strong>{{ formatDate(volunteer.startTime) }}</p>
          <p><strong>結束：</strong>{{ formatDate(volunteer.endTime) }}</p>
          <p><strong>招募人數：</strong>{{ volunteer.recruitNumber || 0 }}</p>
          <p>
            <strong>已報名：</strong>{{ volunteer.joined ? "✅ 是" : "❌ 否" }}
          </p>
        </div>

        <!-- 報名區 -->
        <div class="registration-wrapper">
          <p class="participant-count">
            報名人數：{{ volunteer.participantCount || 0 }}
          </p>
          <div class="button-group">
            <button
              v-if="!volunteer.joined"
              @click="checkLoginBeforeJoin"
              class="join-btn"
            >
              立即報名
            </button>
            <button
              v-else="volunteer.joined"
              @click="checkLoginBeforeCancel"
              class="cancel-btn"
            >
              取消參加
            </button>

            <transition name="fade">
              <JoinVolunteerModal
                v-show="showJoinModal"
                v-model:show="showJoinModal"
                :itemTitle="volunteer.title"
                :user-data="userDetail"
                @joinedVolunteer="joinVolunteer"
              />
            </transition>
          </div>
        </div>
      </div>
    </div>

    <!-- ✅ Toast 提示 -->
    <div v-if="toast.show" :class="['toast', toast.type]">
      {{ toast.message }}
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from "vue";
import { useRoute, useRouter } from "vue-router";
import api from "@/services/api.js";
import JoinVolunteerModal from "@/components/join/JoinVolunteerModal.vue";

const route = useRoute();
const router = useRouter();

const volunteer = ref({});
const loading = ref(false);
const showJoinModal = ref(false);

const userDetail = ref({});

const toast = ref({
  show: false,
  message: "",
  type: "success",
});

const showToast = (msg, type = "success") => {
  toast.value = { show: true, message: msg, type };
  setTimeout(() => {
    toast.value.show = false;
  }, 3000);
};

const formatDate = (dateString) => {
  if (!dateString) return "N/A";
  const date = new Date(dateString.replace(" ", "T"));
  return `${date.getFullYear()}/${String(date.getMonth() + 1).padStart(
    2,
    "0"
  )}/${String(date.getDate()).padStart(2, "0")} ${String(
    date.getHours()
  ).padStart(2, "0")}:${String(date.getMinutes()).padStart(2, "0")}`;
};

const fetchVolunteerDetail = async (id) => {
  loading.value = true;
  try {
    const res = await api.get(`/user/volunteer/${id}`);
    const data = res.data;
    volunteer.value = data;

    // 處理圖片
    if (data.organizerPhoto) {
      volunteer.value.organizerPhoto = `data:image/jpeg;base64,${data.organizerPhoto}`;
    }

    // 可選：處理使用者資料（若未登入可能為 null）
    if (data.userData) {
      userDetail.value = {
        id: data.userData.id || "",
        name: data.userData.name || "",
        email: data.userData.email || "",
        phone: data.userData.phone || "",
        address: data.userData.address || "",
      };
    }
  } catch (err) {
    // 重要！token 過期或無權限也會進來這邊
    console.error("取得志工招募詳情失敗:", err);

    // 如果是 401 未授權，重設 joined 狀態
    if (err.response && err.response.status === 401) {
      volunteer.value.joined = false;
    }

    volunteer.value = {};
  } finally {
    loading.value = false;
  }
};

onMounted(() => {
  const id = route.params.id;
  fetchVolunteerDetail(id);
});

const checkLogin = () => {
  const token = localStorage.getItem("jwt_token");
  return !!token;
};

const checkLoginBeforeJoin = () => {
  if (!checkLogin()) {
    showToast("請先登入才能報名", "error");
    return;
  }
  showJoinModal.value = true;
};

const checkLoginBeforeCancel = () => {
  if (!checkLogin()) {
    showToast("請先登入才能取消報名", "error");
    return;
  }
  cancelVolunteer();
};

const joinVolunteer = async (payload) => {
  try {
    const res = await api.post(`/user/volunteer/join/${volunteer.value.id}`, {
      volunteerId: volunteer.value.id,
      note: payload.skills || "",
    });
    volunteer.value = res.data;
    showToast("報名成功！", "success");
    showJoinModal.value = false;
  } catch (err) {
    console.error("joinVolunteer error", err);
    showToast("報名失敗，請稍後再試", "error");
  }
};

const cancelVolunteer = async () => {
  try {
    const res = await api.post(`/user/volunteer/cancel/${volunteer.value.id}`);
    volunteer.value = res.data;
    showToast("已取消報名", "success");
  } catch (err) {
    console.error("cancelVolunteer error", err);
    showToast("取消失敗，請稍後再試", "error");
  }
};

const goBack = () => {
  router.back();
};
</script>

<style scoped>
.volunteer-detail-container {
  max-width: 1200px;
  margin: 0 auto;
  padding: 40px 20px;
  font-family: "Noto Sans", sans-serif;
  min-height: 90vh;
  position: relative;
  background: #f5f7fa;
}

/* 返回 */
.back-btn {
  position: absolute;
  top: 10px;
  left: 10px;
  padding: 10px 18px;
  border-radius: 12px;
  background: linear-gradient(135deg, #ff8a65, #ff7043);
  color: #fff;
  font-weight: 600;
  font-size: 14px;
  border: none;
  cursor: pointer;
  box-shadow: 0 4px 14px rgba(0, 0, 0, 0.25);
  transition: all 0.3s ease;
  z-index: 10;
}
.back-btn:hover {
  transform: translateY(-2px);
  box-shadow: 0 6px 16px rgba(0, 0, 0, 0.3);
  background: linear-gradient(135deg, #ff7043, #ff8a65);
}

.cards-wrapper {
  display: flex;
  flex-wrap: wrap;
  gap: 30px;
  justify-content: center;
  margin-top: 50px;
}

.card {
  flex: 1 1 450px;
  max-width: 500px;
  background: #fff;
  border-radius: 20px;
  padding: 25px;
  box-shadow: 0 12px 30px rgba(0, 0, 0, 0.08);
  transition: transform 0.25s ease, box-shadow 0.25s ease;
}
.card:hover {
  transform: translateY(-8px);
  box-shadow: 0 20px 40px rgba(0, 0, 0, 0.12);
}

.organizer-card {
  background: linear-gradient(135deg, #e0f7fa, #b2ebf2);
  text-align: center;
}
.organizer-card h3 {
  margin-bottom: 15px;
  font-size: 22px;
  font-weight: 600;
}

/* 活動卡片 */
.volunteer-card h2 {
  font-size: 28px;
  font-weight: bold;
  margin-bottom: 12px;
  text-align: center;
  color: #333;
}
.volunteer-description {
  margin-bottom: 20px;
  line-height: 1.8;
  color: #555;
}
.organizer-image-wrapper,
.image-wrapper {
  text-align: center;
  margin-bottom: 20px;
}
.organizer-image {
  max-width: 100%;
  border-radius: 16px;
  border: 2px solid #eee;
  box-shadow: 0 8px 20px rgba(0, 0, 0, 0.08);
  transition: transform 0.3s ease;
}
.organizer-image:hover {
  transform: scale(1.03);
}

/* 資訊區 */
.volunteer-info {
  background: #fafafa;
  padding: 16px 20px;
  border-radius: 14px;
  margin-bottom: 18px;
  color: #444;
}
.volunteer-info p {
  margin: 8px 0;
  font-size: 15px;
}

/* 報名區 */
.registration-wrapper {
  display: flex;
  flex-direction: column;
  gap: 12px;
  align-items: center;
}
.participant-count {
  font-weight: 600;
  color: #333;
  margin-bottom: 8px;
}
.button-group {
  display: flex;
  gap: 15px;
  justify-content: center;
  flex-wrap: wrap;
}
.join-btn,
.cancel-btn {
  min-width: 130px;
  padding: 12px 22px;
  border-radius: 12px;
  cursor: pointer;
  font-weight: 600;
  font-size: 15px;
  border: none;
  transition: all 0.3s ease;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
}
.join-btn {
  background: linear-gradient(to right, #4caf50, #81c784);
  color: #fff;
}
.join-btn:hover {
  transform: scale(1.05);
  background: linear-gradient(to right, #43a047, #66bb6a);
}
.cancel-btn {
  background: linear-gradient(to right, #f44336, #ef5350);
  color: #fff;
}
.cancel-btn:hover {
  transform: scale(1.05);
  background: linear-gradient(to right, #e53935, #e57373);
}

.loading,
.no-data {
  text-align: center;
  margin: 60px 0;
  font-size: 20px;
  font-weight: 500;
  color: #777;
}

/* 動畫 */
.fade-enter-active,
.fade-leave-active {
  transition: opacity 0.25s ease;
}
.fade-enter-from,
.fade-leave-to {
  opacity: 0;
}

@media (max-width: 960px) {
  .cards-wrapper {
    flex-direction: column;
    align-items: center;
  }
}
/* Toast 樣式 */
.toast {
  position: fixed;
  top: 20px;
  right: 20px;
  padding: 14px 20px;
  border-radius: 8px;
  color: #fff;
  font-weight: 500;
  z-index: 10000;
  animation: fadeInOut 3s ease;
}
.toast.success {
  background: linear-gradient(135deg, #4caf50, #81c784);
}
.toast.error {
  background: linear-gradient(135deg, #f44336, #ef5350);
}

@keyframes fadeInOut {
  0% {
    opacity: 0;
    transform: translateY(-20px);
  }
  10% {
    opacity: 1;
    transform: translateY(0);
  }
  90% {
    opacity: 1;
    transform: translateY(0);
  }
  100% {
    opacity: 0;
    transform: translateY(-20px);
  }
}
</style>
