<template>
  <div class="demand-page">
    <!-- 公益活動 -->
    <h2 class="section-title">🎉 公益活動</h2>
    <div class="search-row">
      <div class="search-box">
        <input
          type="text"
          v-model="publicEventSearch"
          placeholder="搜尋標題或地點..."
          class="search-input"
        />
      </div>
      <select v-model="statusFilter" class="status-select">
        <option value="all">全部狀態</option>
        <option value="ongoing">進行中</option>
        <option value="upcoming">尚未開始</option>
        <option value="ended">已結束</option>
      </select>
    </div>
    <div v-if="loading" class="loading">載入中...</div>
    <div v-else-if="filteredPublicEvents.length === 0" class="no-data">
      暫無活動資料
    </div>

    <div
      v-else
      class="event-carousel-wrapper"
      @mouseenter="pauseCarousel"
      @mouseleave="startCarousel"
    >
      <button
        class="arrow left"
        :disabled="publicEventPage === 1"
        @click="prevPage"
      >
        ‹
      </button>

      <transition-group
        name="slide"
        tag="div"
        class="event-card-container-wrapper"
        mode="out-in"
      >
        <div class="event-card-container" :key="publicEventPage">
          <div
            v-for="event in paginatedPublicEvents"
            :key="event.eventId"
            class="event-card"
          >
            <img
              v-if="event.photoUrl"
              :src="event.photoUrl"
              @error="onImageError($event)"
              alt="活動圖片"
              class="event-image"
            />
            <div class="card-content">
              <h3>活動名稱：{{ event.eventTitle }}</h3>

              <p class="event-status" :class="getStatusClass(event)">
                {{ getStatusText(event) }}
              </p>

              <p>活動內容：{{ truncateText(event.eventDescription, 80) }}</p>
              <p>地點：{{ event.eventLocation }}</p>

              <p>報名開始日期：{{ formatDate(event.regStart) }}</p>
              <p>報名截止日期：{{ formatDate(event.regEnd) }}</p>

              <p>活動開始：{{ formatDate(event.eventStartDate) }}</p>
              <p>活動結束：{{ formatDate(event.eventEndDate) }}</p>
              <p>主辦方：{{ event.userFullName }}</p>
              <p>報名人數：{{ event.participantCount }}</p>

              <div class="button-group">
                <button @click="goEventDetail(event)" class="join-btn">
                  查看詳情
                </button>
                <span v-if="event.isJoined" class="joined-badge">已報名</span>
              </div>
            </div>
          </div>
        </div>
      </transition-group>

      <button
        class="arrow right"
        :disabled="publicEventPage === publicEventTotalPages"
        @click="nextPage"
      >
        ›
      </button>

      <div class="pagination" v-if="publicEventTotalPages > 1">
        <button
          v-for="page in publicEventTotalPages"
          :key="page"
          @click="publicEventPage = page"
          :class="{ active: publicEventPage === page }"
        >
          {{ page }}
        </button>
      </div>
    </div>

    <hr />

    <!-- 志工招募 -->
    <h2 class="section-title">🌱 志工招募</h2>
    <div class="search-box">
      <input
        type="text"
        v-model="volunteerSearch"
        placeholder="搜尋標題或地點..."
        class="search-input"
      />
    </div>

    <div class="event-card-container-wrapper">
      <div class="event-card-container">
        <div
          v-for="vol in paginatedVolunteerEvents"
          :key="vol.id"
          class="event-card"
        >
          <div class="card-content">
            <h3>招募標題：{{ vol.title }}</h3>
            <p>招募內容：{{ truncateText(vol.description, 80) }}</p>

            <p class="event-status" :class="getStatusClass(vol)">
              {{ getStatusText(vol) }}
            </p>

            <p>地點：{{ vol.location }}</p>
            <p>開始：{{ formatDate(vol.startTime) }}</p>
            <p>結束：{{ formatDate(vol.endTime) }}</p>
            <p>主辦方：{{ vol.organizerName || "未知" }}</p>
            <p>招募人數：{{ vol.participantCount || 0 }}</p>

            <div class="button-group">
              <button @click="goVolunteerDetail(vol)" class="join-btn">
                查看詳情
              </button>
              <span v-if="vol.isJoined" class="joined-badge">已報名</span>
              <button
                v-if="vol.isJoined"
                @click="cancelVolunteer(vol)"
                class="cancel-btn"
              >
                取消參加
              </button>
            </div>
          </div>
        </div>
      </div>

      <div class="pagination" v-if="volunteerTotalPages > 1">
        <button :disabled="volunteerPage === 1" @click="volunteerPage--">
          上一頁
        </button>
        <button
          v-for="page in volunteerTotalPages"
          :key="page"
          @click="volunteerPage = page"
          :class="{ active: volunteerPage === page }"
        >
          {{ page }}
        </button>
        <button
          :disabled="volunteerPage === volunteerTotalPages"
          @click="volunteerPage++"
        >
          下一頁
        </button>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, onBeforeUnmount } from "vue";
import api from "@/services/api.js";
import { useRouter, useRoute } from "vue-router";

const router = useRouter();
const route = useRoute();
const loading = ref(false);

/* 狀態篩選：all | ongoing | upcoming | ended */
const statusFilter = ref("all");

/* ---------------- 志工活動 ---------------- */
const volunteerEvents = ref([]);
const volunteerSearch = ref("");
const volunteerPage = ref(1);
const volunteerPerPage = 4;

const filteredVolunteerEvents = computed(() => {
  const keyword = volunteerSearch.value.toLowerCase();
  return volunteerEvents.value.filter((e) => {
    const title = (e.title || "").toLowerCase();
    const loc = (e.location || "").toLowerCase();
    return title.includes(keyword) || loc.includes(keyword);
  });
});

const volunteerTotalPages = computed(() =>
  Math.ceil(filteredVolunteerEvents.value.length / volunteerPerPage)
);

const paginatedVolunteerEvents = computed(() => {
  const start = (volunteerPage.value - 1) * volunteerPerPage;
  return filteredVolunteerEvents.value.slice(start, start + volunteerPerPage);
});

/* ---------------- 公益活動 ---------------- */
const publicEvents = ref([]);
const publicEventSearch = ref("");
const publicEventPage = ref(1);
const publicEventPerPage = 6;

/* 小工具：把各種格式轉成 Date */
const toDate = (v) => {
  if (!v) return null;
  if (v instanceof Date) return isNaN(v) ? null : v;
  const s = String(v).trim().replace(" ", "T");
  const d = new Date(s);
  return isNaN(d) ? null : d;
};

/* 判斷活動狀態 */
const eventStatus = (ev) => {
  const start = toDate(ev.eventStartDate);
  const end = toDate(ev.eventEndDate);
  const now = new Date();
  if (!start || !end) return "unknown";
  if (now < start) return "upcoming";
  if (now > end) return "ended";
  return "ongoing";
};

/* ✅ 同時依關鍵字 + 狀態過濾 */
const filteredPublicEvents = computed(() => {
  const kw = publicEventSearch.value.trim().toLowerCase();
  const status = statusFilter.value;

  return publicEvents.value.filter((e) => {
    // 文字命中
    const title = (e.eventTitle || "").toLowerCase();
    const loc = (e.eventLocation || "").toLowerCase();
    const hitText = !kw || title.includes(kw) || loc.includes(kw);
    if (!hitText) return false;

    // 狀態命中
    if (status === "all") return true;
    const st = eventStatus(e); // ongoing | upcoming | ended | unknown
    return st === status;
  });
});

const publicEventTotalPages = computed(() =>
  Math.ceil(filteredPublicEvents.value.length / publicEventPerPage)
);

const paginatedPublicEvents = computed(() => {
  const start = (publicEventPage.value - 1) * publicEventPerPage;
  return filteredPublicEvents.value.slice(start, start + publicEventPerPage);
});

/* ---------------- API ---------------- */
const fetchVolunteerEvents = async () => {
  try {
    const res = await api.get("/user/volunteer/list");
    volunteerEvents.value = Array.isArray(res.data) ? res.data : [];
  } catch (err) {
    console.error("取得志工列表失敗:", err);
  }
};

const fetchPublicEvents = async () => {
  try {
    const res = await api.get("/user/event/list");
    const list = Array.isArray(res.data) ? res.data : [];

    publicEvents.value = list.map((e) => {
      const regStart =
        e.eventRegistrationStartAt ??
        e.registrationStartAt ??
        e.eventRegistrationStart ??
        e.registrationStart ??
        e.regStart ??
        null;

      const regEnd =
        e.eventRegistrationEndAt ??
        e.registrationEndAt ??
        e.eventRegistrationEnd ??
        e.registrationEnd ??
        e.regEnd ??
        null;

      const photoUrl =
        e.imageUrl ??
        (e.photo
          ? `data:${e.photoType || "image/jpeg"};base64,${e.photo}`
          : null);

      const isJoined = e.isJoined ?? e.joined ?? false;

      return { ...e, regStart, regEnd, photoUrl, isJoined };
    });
  } catch (err) {
    console.error("取得活動列表失敗:", err);
  }
};

/* ---------------- 導向 ---------------- */
const goVolunteerDetail = (vol) => {
  const id = vol.id || vol.volunteerId;
  if (!id) return console.error("無效的志工 id:", vol);
  router.push({ name: "volunteer-detail", params: { id } });
};

const goEventDetail = (event) => {
  const id = event.eventId;
  if (!id) return console.error("無效的活動 id:", event);
  router.push({ name: "event-detail", params: { id } });
};

const handleJoinClick = (vol) => {
  const token = localStorage.getItem("token");
  if (!token) {
    if (confirm("請先登入才能報名，是否前往登入頁？")) router.push("/login");
  }
};

/* ---------------- 報名/取消 ---------------- */
const cancelVolunteer = async (vol) => {
  try {
    const id = vol.id || vol.volunteerId;
    await api.post(`/user/volunteer/cancel/${id}`);
    vol.isJoined = false;
    vol.participantCount = Math.max(0, (vol.participantCount || 0) - 1);
  } catch (err) {
    console.error(err);
    alert("取消失敗");
  }
};

const cancelEvent = async (event) => {
  try {
    await api.post(`/user/event/cancel/${event.eventId}`);
    event.isJoined = false;
    event.participantCount = Math.max(0, event.participantCount - 1);
  } catch (err) {
    console.error(err);
    alert("取消失敗");
  }
};

/* ---------------- 工具 ---------------- */
const formatDate = (value) => {
  if (!value) return "N/A";
  const raw = typeof value === "string" ? value : value.toString();
  const date = new Date(raw.includes("T") ? raw : raw.replace(" ", "T"));
  if (isNaN(date.getTime())) return "N/A";
  const pad = (n) => String(n).padStart(2, "0");
  return `${date.getFullYear()}/${pad(date.getMonth() + 1)}/${pad(
    date.getDate()
  )} ${pad(date.getHours())}:${pad(date.getMinutes())}`;
};

const truncateText = (text, length) =>
  text && text.length > length ? text.slice(0, length) + "..." : text || "";

const onImageError = (e) => {
  if (!e.target.dataset.fallback) {
    e.target.src = "/images/default-event.png";
    e.target.dataset.fallback = "true";
  }
};

/* ---------------- 公益活動輪播 ---------------- */
let carouselInterval = null;

const nextPage = () => {
  publicEventPage.value =
    publicEventPage.value < publicEventTotalPages.value
      ? publicEventPage.value + 1
      : 1;
};

const prevPage = () => {
  publicEventPage.value =
    publicEventPage.value > 1
      ? publicEventPage.value - 1
      : publicEventTotalPages.value;
};

const startCarousel = () => {
  stopCarousel();
  carouselInterval = setInterval(() => nextPage(), 5000);
};

const pauseCarousel = () => stopCarousel();
const stopCarousel = () => {
  if (carouselInterval) clearInterval(carouselInterval);
};

const getStatusClass = (item) => {
  const now = new Date();
  const start = new Date(item.eventStartDate || item.startTime);
  const end = new Date(item.eventEndDate || item.endTime);
  if (now < start) return "upcoming";
  if (now >= start && now <= end) return "ongoing";
  return "ended";
};

const getStatusText = (item) => {
  const now = new Date();
  const start = new Date(item.eventStartDate || item.startTime);
  const end = new Date(item.eventEndDate || item.endTime);
  if (now < start) return "尚未開始";
  if (now >= start && now <= end) return "進行中";
  return "已結束";
};

/* ---------------- 初始化 ---------------- */
onMounted(async () => {
  loading.value = true;
  await Promise.all([fetchVolunteerEvents(), fetchPublicEvents()]);
  loading.value = false;
  startCarousel();

  if (route.query.refresh) {
    await fetchVolunteerEvents();
    router.replace({ query: {} });
  }
});

onBeforeUnmount(() => stopCarousel());
</script>

<style scoped>
/* 🌿 主要容器 */
.activities-container {
  padding: 20px;
  max-width: 1100px;
  margin: 0 auto;
}

/* ✅ 共用按鈕樣式 */
.join-btn {
  background: #4caf50;
  color: white;
  border: none;
  padding: 6px 12px;
  border-radius: 4px;
  cursor: pointer;
  font-weight: bold;
  transition: background 0.3s ease;
}
.join-btn:hover {
  background: #45a049;
}

.cancel-btn {
  background: #f44336;
  color: white;
  border: none;
  padding: 6px 12px;
  border-radius: 4px;
  cursor: pointer;
  font-weight: bold;
  transition: background 0.3s ease;
}
.cancel-btn:hover {
  background: #e53935;
}

/* 👥 志工活動卡片 */
.volunteer-list {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(320px, 1fr));
  gap: 20px;
  padding: 20px 0;
}
.volunteer-card {
  background-color: #fff;
  border-radius: 12px;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.08);
  padding: 20px;
  transition: transform 0.2s ease;
  display: flex;
  flex-direction: column;
  justify-content: space-between;
  min-height: 200px;
}
.volunteer-card:hover {
  transform: translateY(-4px);
}
.volunteer-card h3 {
  font-size: 20px;
  font-weight: bold;
  margin-bottom: 12px;
  color: #333;
}
.volunteer-card .card-content {
  display: flex;
  flex-direction: column;
  gap: 6px;
}

/* 📅 公益活動卡片 */
.event-card-container-wrapper {
  overflow: hidden;
  margin: 0 40px;
  position: relative;
}
.event-card-container {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  grid-auto-rows: auto;
  gap: 20px;
}
.event-card {
  border: 1px solid #ccc;
  border-radius: 12px;
  overflow: hidden;
  display: flex;
  flex-direction: column;
  background: #fff;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.08);
  justify-content: space-between;
  transition: transform 0.2s;
}
.event-card:hover {
  transform: translateY(-5px);
}
.event-image {
  width: 100%;
  max-height: 300px; /* 可調整為你想要的顯示大小 */
  object-fit: contain;
  display: block;
  margin: 0 auto;
}
.card-content {
  padding: 12px;
  display: flex;
  flex-direction: column;
  justify-content: space-between;
  gap: 8px;
  min-height: 260px;
}
.button-group {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-top: auto;
}

/* 🔍 搜尋欄 */
.search-box {
  position: relative;
  display: flex;
  justify-content: center;
  margin: 24px 0;
}

.search-icon {
  position: absolute;
  left: 18px;
  top: 50%;
  transform: translateY(-50%);
  font-size: 1.1rem;
  color: #888;
  pointer-events: none; /* 不擋住點擊輸入框 */
}

.search-input {
  width: 100%;
  max-width: 400px;
  padding: 10px 16px 10px 40px; /* 左邊空出來給 icon */
  border-radius: 30px;
  border: 1px solid #ccc;
  font-size: 1rem;
  outline: none;
  transition: all 0.3s ease;
  box-shadow: 0 4px 8px rgba(0, 0, 0, 0.05);
}
.search-input:focus {
  border-color: #4caf50;
  box-shadow: 0 0 6px rgba(76, 175, 80, 0.4);
}

/* 🔢 分頁按鈕 */
.pagination {
  margin-top: 12px;
  display: flex;
  gap: 6px;
  justify-content: center;
}
.pagination button {
  padding: 6px 12px;
  border: 1px solid #ccc;
  border-radius: 4px;
  cursor: pointer;
  background: white;
  font-weight: 500;
}
.pagination button.active {
  background: #4caf50;
  color: white;
}
.pagination button:disabled {
  background: #eee;
  cursor: not-allowed;
}

/* ▶️ 左右輪播箭頭 */
.arrow {
  position: absolute;
  top: 40%;
  transform: translateY(-50%);
  background: #4caf50;
  color: white;
  border: none;
  font-size: 28px;
  cursor: pointer;
  padding: 12px 18px;
  border-radius: 50%;
  box-shadow: 0 4px 8px rgba(0, 0, 0, 0.2);
  transition: background 0.3s, transform 0.3s;
}
.arrow:hover {
  background: #45a049;
  transform: translateY(-50%) scale(1.1);
}
.arrow.left {
  left: -20px;
}
.arrow.right {
  right: -20px;
}
.arrow:disabled {
  opacity: 0.4;
  cursor: not-allowed;
}
.event-carousel-wrapper {
  position: relative;
}

/* 🎞️ 輪播動畫效果 */
.slide-enter-active,
.slide-leave-active {
  transition: all 0.6s ease;
}
.slide-enter-from {
  transform: translateX(100%);
  opacity: 0;
}
.slide-leave-to {
  transform: translateX(-100%);
  opacity: 0;
}

/* 🎫 已報名徽章 */
.joined-badge {
  padding: 4px 10px;
  background-color: #4caf50;
  color: white;
  font-size: 0.85rem;
  font-weight: bold;
  border-radius: 12px;
  white-space: nowrap;
}
/* 🌟 區塊標題樣式 */
.section-title {
  font-size: 1.8rem;
  font-weight: 700;
  color: #388e3c; /* 深綠色 */
  margin-top: 40px;
  margin-bottom: 16px;
  position: relative;
  padding-left: 12px;
  text-align: center;
}

.section-title::before {
  content: "";
  position: absolute;
  left: 0;
  top: 8px;
  width: 6px;
  height: 24px;
  background-color: #66bb6a; /* 淺綠指示線 */
  border-radius: 4px;
  text-align: center;
}

.event-status {
  font-weight: bold;
  font-size: 14px;
  margin-bottom: 10px;
  padding: 4px 10px;
  border-radius: 20px;
  display: inline-block;
  width: fit-content; /* 防止背景延伸過長 */
  max-width: 100%;
  white-space: nowrap; /* 單行顯示，避免換行 */
  overflow: hidden;
  text-overflow: ellipsis;
}

.event-status.upcoming {
  background-color: #e8f5e9;
  color: #388e3c;
}

.event-status.ongoing {
  background-color: #fff3e0;
  color: #ef6c00;
}

.event-status.ended {
  background-color: #ffebee;
  color: #d32f2f;
}

.search-row {
  display: flex;
  gap: 12px;
  align-items: center;
}

.search-row .search-box {
  flex: 1; /* 讓輸入框吃滿剩餘空間 */
}

.status-select {
  min-width: 140px;
  height: 36px;
  padding: 6px 10px;
  border-radius: 8px;
  border: 1px solid #ddd;
  background: #fff;
}
/* 響應式卡片欄數設定 */
@media (max-width: 768px) {
  .event-card-container {
    grid-template-columns: 1fr;
  }
}

@media (min-width: 769px) and (max-width: 1024px) {
  .event-card-container {
    grid-template-columns: repeat(2, 1fr);
  }
}
</style>
