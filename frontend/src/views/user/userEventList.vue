<template>
  <div class="event-list-container">
    <h2>志工招募</h2>

    <!-- 志工招募條列式 -->
    <div class="volunteer-list">
      <div v-if="loading" class="loading">載入中...</div>
      <div v-else-if="volunteerEvents.length === 0" class="no-data">
        暫無志工招募
      </div>
      <ul v-else>
        <li
          v-for="vol in volunteerEvents"
          :key="vol.eventId"
          class="volunteer-item"
        >
          <strong>{{ vol.eventTitle }}</strong>
          <span> | 地點：{{ vol.eventLocation }} </span>
          <span>
            | 時間：{{ formatDate(vol.eventStartDate) }} ~
            {{ formatDate(vol.eventEndDate) }}</span
          >
          <button v-if="!vol.isJoined" @click="joinEvent(vol)" class="join-btn">
            立即報名
          </button>
          <button v-else @click="cancelEvent(vol)" class="cancel-btn">
            取消報名
          </button>
        </li>
      </ul>
    </div>

    <hr />

    <h2>公益活動</h2>

    <!-- 搜尋欄 -->
    <div class="search-bar">
      <input
        type="text"
        v-model="keyword"
        placeholder="輸入活動關鍵字..."
        @keyup.enter="fetchEvents"
      />
      <button @click="fetchEvents">搜尋</button>
    </div>

    <!-- 活動卡片清單 -->
    <div class="card-container">
      <div v-if="loading" class="loading">載入中...</div>
      <div v-else-if="publicEvents.length === 0" class="no-data">
        暫無活動資料
      </div>

      <div
        v-else
        v-for="event in filteredPublicEvents"
        :key="event.eventId"
        class="event-card"
      >
        <!-- 活動圖片 -->
        <img
          v-if="event.photo"
          :src="`data:${event.photoType};base64,${event.photo}`"
          @error="onImageError($event)"
          alt="活動圖片"
          class="event-image"
        />

        <div class="card-content">
          <h3>活動名稱：{{ event.eventTitle }}</h3>
          <p>活動說明：{{ truncateText(event.eventDescription, 60) }}</p>
          <p>地點: {{ event.eventLocation }}</p>
          <p>開始: {{ formatDate(event.eventStartDate) }}</p>
          <p>結束: {{ formatDate(event.eventEndDate) }}</p>
          <p>主辦方: {{ event.userFullName }}</p>
          <p>報名人數: {{ event.participantCount }}</p>

          <!-- 參加 / 取消參加按鈕 -->
          <div class="button-group">
            <button
              v-if="!event.isJoined"
              @click="joinEvent(event)"
              class="join-btn"
            >
              立即參加
            </button>

            <button v-else @click="cancelEvent(event)" class="cancel-btn">
              取消參加
            </button>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, computed } from "vue";
import api from "@/services/api.js";

const events = ref([]);
const keyword = ref("");
const loading = ref(false);

// 抓取公益活動
const fetchPublicEvents = async () => {
  try {
    const res = await api.get("/user/event/list");
    return Array.isArray(res.data)
      ? res.data.map((e) => ({ ...e, eventType: "PUBLIC" }))
      : [];
  } catch (err) {
    console.error("取得公益活動失敗:", err);
    return [];
  }
};

// 抓取志工招募
const fetchVolunteerEvents = async () => {
  try {
    const res = await api.get("/user/volunteer/list");
    return Array.isArray(res.data)
      ? res.data.map((e) => ({ ...e, eventType: "VOLUNTEER" }))
      : [];
  } catch (err) {
    console.error("取得志工招募失敗:", err);
    return [];
  }
};

// 一次抓取兩種活動
const fetchEvents = async () => {
  loading.value = true;
  try {
    const [publicData, volunteerData] = await Promise.all([
      fetchPublicEvents(),
      fetchVolunteerEvents(),
    ]);
    events.value = [...publicData, ...volunteerData];
  } finally {
    loading.value = false;
  }
};

// 分類：志工招募 vs 公益活動
const volunteerEvents = computed(() =>
  events.value.filter((e) => e.eventType === "VOLUNTEER")
);
const publicEvents = computed(() =>
  events.value.filter((e) => e.eventType === "PUBLIC")
);

// 公益活動的搜尋
const filteredPublicEvents = computed(() => {
  if (!keyword.value) return publicEvents.value;
  const q = keyword.value.toLowerCase();
  return publicEvents.value.filter(
    (e) =>
      (e.eventTitle && e.eventTitle.toLowerCase().includes(q)) ||
      (e.eventLocation && e.eventLocation.toLowerCase().includes(q))
  );
});

// 其餘方法保持不變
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

const truncateText = (text, length) => {
  if (!text) return "";
  return text.length > length ? text.slice(0, length) + "..." : text;
};

const onImageError = (event) => {
  if (!event.target.dataset.fallback) {
    event.target.src = "/images/default-event.png";
    event.target.dataset.fallback = "true";
  }
};

const joinEvent = async (event) => {
  try {
    const url =
      event.eventType === "PUBLIC"
        ? "/user/event/join"
        : "/user/volunteer/join";
    await api.post(url, null, { params: { eventId: event.eventId } });
    event.isJoined = true;
    event.participantCount += 1;
  } catch (err) {
    console.error("報名失敗:", err);
  }
};

const cancelEvent = async (event) => {
  try {
    const url =
      event.eventType === "PUBLIC"
        ? "/user/event/cancel"
        : "/user/volunteer/cancel";
    await api.post(url, null, { params: { eventId: event.eventId } });
    event.isJoined = false;
    event.participantCount -= 1;
  } catch (err) {
    console.error("取消報名失敗:", err);
  }
};

onMounted(fetchEvents);
</script>

<style scoped>
/* 原本活動卡片 */
.event-card {
  display: flex;
  margin-bottom: 1rem;
  padding: 0.5rem;
  border: 1px solid #ccc;
  border-radius: 8px;
}
.event-image {
  width: 150px;
  height: 100px;
  object-fit: cover;
  margin-right: 1rem;
}
.card-content {
  flex: 1;
}

/* 條列式志工招募 */
.volunteer-list ul {
  list-style: none;
  padding: 0;
}
.volunteer-item {
  padding: 0.5rem 0;
  border-bottom: 1px solid #ddd;
  display: flex;
  align-items: center;
  justify-content: space-between;
}
</style>
