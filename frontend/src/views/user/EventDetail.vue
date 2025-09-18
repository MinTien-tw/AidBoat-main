<template>
  <div class="demand-page">
    <!-- 返回按鈕 -->
    <button class="back-btn" @click="goBack">返回上一頁</button>

    <!-- 載入或不存在 -->
    <div v-if="loading" class="loading">載入中...</div>
    <div v-else-if="!event.eventId" class="no-data">活動不存在</div>

    <!-- 活動與主辦方資訊 -->
    <div v-else class="cards-wrapper">
      <!-- 左欄：主辦方 + 地圖 -->
      <div class="left-col">
        <!-- 主辦方 -->
        <div class="card organizer-card">
          <div v-if="organizerImage" class="organizer-image-wrapper">
            <img
              :src="organizerImage"
              alt="慈善團體圖片"
              class="organizer-image"
            />
          </div>
          <h3>主辦方資訊</h3>
          <p><strong>團體名稱：</strong>{{ event.organizerName || "未知" }}</p>
          <p><strong>Email：</strong>{{ event.organizerEmail || "N/A" }}</p>
          <p><strong>電話：</strong>{{ event.organizerPhone || "N/A" }}</p>
          <p><strong>地址：</strong>{{ event.organizerAddress || "N/A" }}</p>
        </div>

        <!-- 地圖（獨立卡片，顯示在主辦方下方） -->
        <div class="card map-card">
          <h3>活動地點</h3>
          <div ref="orgMapEl" class="map-box"></div>
          <small v-if="mapHint" class="map-hint">{{ mapHint }}</small>
        </div>
      </div>

      <!-- 右欄：活動 -->
      <div class="card event-card">
        <div v-if="eventImage" class="image-wrapper">
          <img :src="eventImage" alt="活動圖片" class="event-image" />
        </div>

        <h2 class="event-title">{{ event.eventTitle || "活動詳情" }}</h2>
        <p class="event-description">{{ event.eventDescription }}</p>

        <div class="event-info">
          <p><strong>地點：</strong>{{ event.eventLocation || "N/A" }}</p>
          <p><strong>報名開始：</strong>{{ formatDate(event.regStart) }}</p>
          <p><strong>報名截止：</strong>{{ formatDate(event.regEnd) }}</p>
          <p>
            <strong>活動開始：</strong>{{ formatDate(event.eventStartDate) }}
          </p>
          <p><strong>活動結束：</strong>{{ formatDate(event.eventEndDate) }}</p>
          <p>
            <strong>報名狀態：</strong>
            <span class="pill" :class="regStatusClass">{{
              regStatusText
            }}</span>
          </p>
          <p><strong>已報名：</strong>{{ event.joined ? "✅ 是" : "❌ 否" }}</p>
        </div>

        <div class="registration-wrapper">
          <p class="participant-count">
            已報名：{{ event.participantCount || 0 }}
            <template v-if="event.eventCapacity"
              >/ 上限 {{ event.eventCapacity }}</template
            >
            <template v-if="event.allowWaitlist">
              （候補：{{ event.waitingCount || 0 }}
              <template v-if="event.waitlistCapacity"
                >/ {{ event.waitlistCapacity }}</template
              >）
            </template>
          </p>

          <div class="button-group">
            <button
              v-if="!event.joined"
              @click="openJoinModal"
              class="join-btn"
              :disabled="joinDisabled"
              :class="{ disabled: joinDisabled }"
            >
              {{ joinCta }}
            </button>

            <button
              v-else
              @click="cancelEvent"
              class="cancel-btn"
              v-if="!isEventEnded"
            >
              取消參加
            </button>

            <JoinEventModal
              v-if="isLoggedIn"
              v-model:show="showJoinModal"
              :itemTitle="event.eventTitle"
              :user-data="userDetail"
              type="event"
              @joined="joinEvent"
            />
          </div>
        </div>
      </div>
    </div>

    <!-- 留言板 -->
    <div class="card comment-card">
      <h3 class="comment-title">留言板</h3>
      <div class="comment-form">
        <textarea
          v-model="commentText"
          placeholder="寫下你的留言..."
          class="comment-input"
        ></textarea>
        <button class="submit-comment-btn" @click="submitComment">
          送出留言
        </button>
      </div>

      <div class="comment-list" v-if="comments.length">
        <div class="comment-item" v-for="item in comments" :key="item.id">
          <div class="comment-header">
            <strong>{{ item.username }}</strong>
            <span class="comment-time">{{ formatDate(item.timestamp) }}</span>
          </div>
          <p class="comment-text">{{ item.text }}</p>
        </div>
      </div>
      <p v-else class="no-comment">尚無留言，快來留言吧！</p>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted, computed } from "vue";
import { useRoute, useRouter } from "vue-router";
import api from "@/services/api.js";
import JoinEventModal from "@/components/join/JoinEventModal.vue";

const route = useRoute();
const router = useRouter();

const event = ref({});
const eventImage = ref(null);
const organizerImage = ref(null);
const loading = ref(false);
const showJoinModal = ref(false);

/* ===== 留言 ===== */
const commentText = ref("");
const comments = ref([]);
const submitComment = () => {
  if (!commentText.value.trim()) return alert("留言內容不得為空");
  comments.value.unshift({
    id: Date.now(),
    username: userDetail.value.name || "匿名使用者",
    text: commentText.value,
    timestamp: new Date().toISOString(),
  });
  commentText.value = "";
};

/* ===== 登入 / 用戶資料 ===== */
const isLoggedIn = computed(() => !!localStorage.getItem("jwt_token"));
const goLogin = () => {
  router.push({ name: "login", query: { redirect: route.fullPath } });
};

const userDetail = ref({
  id: null,
  name: "",
  email: "",
  phone: "",
  address: "",
});

const fetchUserInfo = async () => {
  try {
    const res = await api.get("/user/event/user-info", {
      headers: {
        Authorization: "Bearer " + localStorage.getItem("jwt_token"),
      },
    });
    if (res && typeof res.data === "object") {
      userDetail.value = res.data; // 這裡就會有 id
    }
  } catch (error) {
    console.error("❌ 無法取得使用者資料", error);
  }
};

/* ===== 日期工具 ===== */
const fmt = (d) => {
  const pad = (n) => String(n).padStart(2, "0");
  return `${d.getFullYear()}/${pad(d.getMonth() + 1)}/${pad(d.getDate())} ${pad(
    d.getHours()
  )}:${pad(d.getMinutes())}`;
};
const normalizeToDate = (value) => {
  if (value == null) return null;
  if (Array.isArray(value)) {
    const [y, m, d, hh = 0, mm = 0, ss = 0] = value;
    const dt = new Date(y, (m || 1) - 1, d || 1, hh, mm, ss);
    return isNaN(dt.getTime()) ? null : dt;
  }
  if (typeof value === "number") {
    const dt = new Date(value);
    return isNaN(dt.getTime()) ? null : dt;
  }
  if (value instanceof Date) {
    return isNaN(value.getTime()) ? null : value;
  }
  const s = String(value).trim();
  const dt = new Date(s.includes("T") ? s : s.replace(" ", "T"));
  return isNaN(dt.getTime()) ? null : dt;
};
const formatDate = (value) => {
  const dt = normalizeToDate(value);
  return dt ? fmt(dt) : "N/A";
};

/* ===== 後端 DTO 對映（強化版） ===== */
const mapEventDetail = (raw) => {
  if (!raw || typeof raw !== "object") return {};

  const regStart = raw.eventRegistrationStartAt ?? raw.regStart ?? null;
  const regEnd = raw.eventRegistrationEndAt ?? raw.regEnd ?? null;

  const participantCount = raw.participantCount ?? 0;
  const waitingCount = raw.waitingCount ?? 0;
  const eventCapacity = raw.eventCapacity ?? null;
  const allowWaitlist = raw.allowWaitlist ?? false;
  const waitlistCapacity = raw.waitlistCapacity ?? null;

  // 活動圖（優先 photo+type）
  const img = raw.photo
    ? `data:${raw.photoType || "image/jpeg"};base64,${raw.photo}`
    : raw.imageUrl || null;

  // 主辦方圖（若 organizerPhoto 是 Base64）
  const orgImg = raw.organizerPhoto
    ? `data:${raw.organizerPhotoType || "image/jpeg"};base64,${
        raw.organizerPhoto
      }`
    : raw.organizerImageUrl || null;

  return {
    ...raw,
    regStart,
    regEnd,
    participantCount,
    waitingCount,
    eventCapacity,
    allowWaitlist,
    waitlistCapacity,
    _photoUrl: img,
    _organizerUrl: orgImg,
  };
};

const fetchEventDetail = async () => {
  loading.value = true;
  try {
    const eventId = route.params.id;
    const res = await api.get(`/user/event/${eventId}`);

    const mapped = mapEventDetail(res.data || {});
    event.value = mapped;

    eventImage.value = mapped._photoUrl || null;
    organizerImage.value = mapped._organizerUrl || null;

    if (mapped.userData) {
      userDetail.value = {
        name: mapped.userData.name || "",
        email: mapped.userData.email || "",
        phone: mapped.userData.phone || "",
        address: mapped.userData.address || "",
      };
    }
  } catch (err) {
    if (err?.response?.status === 401) {
      alert("請先登入才能查看活動詳情。");
      return goLogin();
    }
    console.error("取得活動詳情失敗:", err);
    event.value = {};
  } finally {
    loading.value = false;
  }
};

/* ===== 狀態判斷（報名/活動） ===== */
const now = () => new Date();
const isEventEnded = computed(() => {
  const end = normalizeToDate(event.value.eventEndDate);
  return end ? now() > end : false;
});

const isRegOpen = computed(() => {
  const start = normalizeToDate(event.value.regStart);
  const end = normalizeToDate(event.value.regEnd);
  const t = now();
  if (!start || !end) return false;
  return t >= start && t <= end;
});

const regStatusText = computed(() => {
  const start = normalizeToDate(event.value.regStart);
  const end = normalizeToDate(event.value.regEnd);
  const t = now();
  if (!start || !end) return "無報名資訊";
  if (t < start) return "尚未開始";
  if (t > end) return "已截止";
  return "進行中";
});

const regStatusClass = computed(() => {
  switch (regStatusText.value) {
    case "進行中":
      return "pill-green";
    case "尚未開始":
      return "pill-orange";
    case "已截止":
      return "pill-gray";
    default:
      return "pill-gray";
  }
});

/* ===== 容量 / 候補 ===== */
const capacityLeft = computed(() => {
  const cap = event.value.eventCapacity ?? null;
  if (!cap) return null;
  return Math.max(0, cap - (event.value.participantCount || 0));
});
const isFull = computed(() => {
  const cap = event.value.eventCapacity ?? null;
  if (!cap) return false;
  return (event.value.participantCount || 0) >= cap;
});
const canWaitlist = computed(() => {
  if (!event.value.allowWaitlist) return false;
  const cap = event.value.waitlistCapacity ?? null;
  if (!cap) return true; // 無候補上限則視為可候補
  return (event.value.waitingCount || 0) < cap;
});

/* ===== 24h 冷卻（前端提示） ===== */
const COOLDOWN_HOURS = 24;
const cooldownKey = (eventId) => {
  const userId = userDetail.value.id || "guest"; // 沒登入就 fallback "guest"
  return `event_${eventId}_cancelled_at__user_${userId}`;
};

// 每 30 秒重算倒數
const nowTick = ref(Date.now());
const tickTimer = setInterval(() => (nowTick.value = Date.now()), 30 * 1000);
onUnmounted(() => clearInterval(tickTimer));

const getCooldownLeftSec = (id) => {
  if (!id) return 0;
  const ts = Number(localStorage.getItem(cooldownKey(id)));
  if (!ts) return 0;
  const until = ts + COOLDOWN_HOURS * 3600 * 1000;
  const left = Math.max(0, Math.floor((until - nowTick.value) / 1000));
  if (left <= 0) localStorage.removeItem(cooldownKey(id));
  return left;
};

const isInCooldown = computed(
  () => getCooldownLeftSec(event.value.eventId) > 0
);

const rejoinLeftText = computed(() => {
  const left = getCooldownLeftSec(event.value.eventId);
  const h = Math.floor(left / 3600);
  const m = Math.floor((left % 3600) / 60);
  const s = left % 60;
  const pad = (n) => String(n).padStart(2, "0");
  return `${pad(h)}:${pad(m)}:${pad(s)}`;
});

/* ===== 按鈕可用與文案 ===== */
const joinDisabled = computed(() => {
  if (isEventEnded.value || isInCooldown.value || !isRegOpen.value) return true;
  if (!isFull.value) return false;
  if (isFull.value && canWaitlist.value) return false;
  return true;
});

const joinCta = computed(() => {
  if (isEventEnded.value) return "活動已結束";
  if (isInCooldown.value) return `暫不可報名（剩餘 ${rejoinLeftText.value}）`;
  if (!isRegOpen.value) {
    const start = normalizeToDate(event.value.regStart);
    const end = normalizeToDate(event.value.regEnd);
    if (!start || !end) return "暫不開放報名";
    return now() < start ? "報名尚未開始" : "報名已截止";
  }
  if (!isFull.value) return "立即報名";
  if (isFull.value && canWaitlist.value) return "加入候補";
  return "名額與候補皆滿";
});

/* ===== 互動 ===== */
const openJoinModal = () => {
  if (!isLoggedIn.value) {
    if (confirm("請先登入才能報名，是否前往登入頁？")) {
      goLogin();
    }
    return;
  }
  if (!userDetail.value.name) {
    alert("正在載入使用者資料，請稍後再試");
    return;
  }
  if (joinDisabled.value) return;
  showJoinModal.value = true;
};

const joinEvent = async (payload) => {
  if (isInCooldown.value) {
    alert(`你剛取消參加，需等待 ${rejoinLeftText.value} 後才能再次報名。`);
    return;
  }
  if (!payload.name || !payload.email || !payload.phone) {
    alert("請填寫必填欄位");
    return;
  }

  try {
    // 先立即更新前端狀態 & 顯示成功提示
    showJoinModal.value = false;
    event.value.joined = true;
    event.value.participantCount = (event.value.participantCount || 0) + 1;
    alert("報名成功 ✅");

    // 背景呼叫 API（不影響前端立即顯示）
    api
      .post("/user/event/join", {
        eventId: event.value.eventId,
        ...payload,
      })
      .then(() => {
        // 成功就同步最新狀態
        fetchEventDetail();
      })
      .catch((err) => {
        console.error("joinEvent error", err);
        alert(err?.response?.data?.message || "報名失敗，請稍後再試");
        // 如果真的失敗，把狀態回滾
        event.value.joined = false;
        event.value.participantCount = Math.max(
          0,
          (event.value.participantCount || 1) - 1
        );
      });
  } catch (err) {
    console.error("joinEvent unexpected error", err);
  }
};

const cancelEvent = async () => {
  const ok = confirm("確定要取消參加？取消後 24 小時內無法再次報名此活動。");
  if (!ok) return;

  try {
    await api.post(`/user/event/cancel/${event.value.eventId}`);
    localStorage.setItem(cooldownKey(event.value.eventId), String(Date.now()));
    alert("已取消參加，24 小時內不可再次報名。");
    await fetchEventDetail();
  } catch (err) {
    if (err?.response?.status === 401) {
      alert("請先登入再操作。");
      return goLogin();
    }
    console.error(err);
    alert(err?.response?.data?.message || "取消失敗，請稍後再試");
  }
};

// ===== Google Map for organizer =====
import { watch, nextTick } from "vue";

const orgMapEl = ref(null);
let orgMap = null;
let orgMarker = null;
let geocoder = null;
const mapHint = ref(""); // 顯示提示訊息（例如：找不到地址）

/** 等待 Google Maps 載入 */
function waitForGoogleMaps(maxWaitMs = 8000) {
  return new Promise((resolve, reject) => {
    const start = Date.now();
    const timer = setInterval(() => {
      if (window.google?.maps) {
        clearInterval(timer);
        resolve(window.google.maps);
      } else if (Date.now() - start > maxWaitMs) {
        clearInterval(timer);
        reject(new Error("Google Maps SDK 未在時限內載入"));
      }
    }, 100);
  });
}

/** 根據地址進行 Geocoding 並在地圖上顯示 */
async function renderOrganizerMap() {
  // 需要有容器、有地址、且頁面已完成渲染
  await nextTick();
  const addr =
    event.value?.eventLocation || event.value?.organizerAddress || "";
  if (!orgMapEl.value) return;
  if (!addr) {
    mapHint.value = "沒有可用的地址";
    ensureMapWithFallback(); // 仍顯示一張可拖拉的地圖
    return;
  }

  try {
    const gmaps = await waitForGoogleMaps();
    geocoder = geocoder || new gmaps.Geocoder();

    // 首次建圖
    if (!orgMap) {
      orgMap = new gmaps.Map(orgMapEl.value, {
        center: { lat: 23.6978, lng: 120.9605 }, // 台灣中心
        zoom: 7,
        mapTypeControl: false,
        streetViewControl: false,
      });
    }

    geocoder.geocode({ address: addr }, (results, status) => {
      if (status === "OK" && results?.length) {
        const loc = results[0].geometry.location;
        orgMap.setCenter(loc);
        orgMap.setZoom(15);

        if (!orgMarker) {
          orgMarker = new gmaps.Marker({
            map: orgMap,
            position: loc,
          });
        } else {
          orgMarker.setPosition(loc);
        }
        mapHint.value = "";
      } else {
        mapHint.value = "找不到該地址，已顯示預設地圖";
        ensureMapWithFallback();
      }
    });
  } catch (e) {
    console.warn("Map init error:", e);
    mapHint.value = "地圖載入失敗";
  }
}

/** 當沒有地址或 Geocode 失敗時，至少給一張地圖 */
async function ensureMapWithFallback() {
  const gmaps = await waitForGoogleMaps().catch(() => null);
  if (!gmaps || !orgMapEl.value) return;
  if (!orgMap) {
    orgMap = new gmaps.Map(orgMapEl.value, {
      center: { lat: 23.6978, lng: 120.9605 },
      zoom: 7,
      mapTypeControl: false,
      streetViewControl: false,
    });
  }
}

// 事件詳情載入完後，渲染地圖（你 fetchEventDetail 後已設定 event 值）
watch(
  () => event.value.organizerAddress,
  async (val) => {
    if (!loading.value) await renderOrganizerMap();
  }
);

// 若後端用的是 eventLocation，補一個監看
watch(
  () => event.value.eventLocation,
  async () => {
    if (!loading.value) await renderOrganizerMap();
  }
);

// 初始化時機：fetchEventDetail 完成後呼叫一次
// 在 fetchEventDetail() 的 try { … } finally { … } 之後可加：
//   await renderOrganizerMap();
// 但你已在 onMounted() 呼叫 fetchEventDetail()，所以我們這裡再監看 loading 切換：
watch(loading, async (isLoading, wasLoading) => {
  if (wasLoading && !isLoading) {
    await renderOrganizerMap();
  }
});

const goBack = () => router.back();

/* ===== 初始化 ===== */
onMounted(() => {
  fetchEventDetail();
  fetchUserInfo();
});
</script>

<style scoped>
/* 背景 + 頁面框架 */
.demand-page {
  min-height: 100vh;
  background-image: url("data:image/svg+xml;base64,PHN2ZyB3aWR0aD0iMTIwMCIgaGVpZ2h0PSI4MDAiIHZpZXdCb3g9IjAgMCAxMjAwIDgwMCIgZmlsbD0ibm9uZSIgeG1sbnM9Imh0dHA6Ly93d3cudzMub3JnLzIwMDAvc3ZnIj48cmVjdCB3aWR0aD0iMTIwMCIgaGVpZ2h0PSI4MDAiIGZpbGw9IiNGRkZGRkYiLz48Y2lyY2xlIGN4PSIzMDAiIGN5PSI0MDAiIHI9IjIwMCIgZmlsbD0iI0ZGOUI5QiIgb3BhY2l0eT0iMC4xIi8+PGNpcmNsZSBjeD0iOTAwIiBjeT0iMjAwIiByPSIxNTAiIGZpbGw9IiNGRTlDRkYiIG9wYWNpdHk9IjAuMSIvPjxjaXJjbGUgY3g9IjQwMCIgY3k9IjYwMCIgcj0iMTAwIiBmaWxsPSIjNzRCOUZGIiBvcGFjaXR5PSIwLjA1Ii8+PC9zdmc+");
  background-size: cover;
  background-position: center;
  padding-top: 76px; /* 讓內容與返回鈕錯開 */
  position: relative;
}

/* 返回按鈕 */
.back-btn {
  position: absolute;
  top: 10px;
  left: 10px;
  padding: 10px 18px;
  border-radius: 12px;
  border: none;
  background: linear-gradient(135deg, #ff8a65, #ff7043);
  color: #fff;
  font-weight: 600;
  font-size: 14px;
  cursor: pointer;
  box-shadow: 0 4px 14px rgba(0, 0, 0, 0.25);
  z-index: 10;
}
.back-btn:hover {
  transform: translateY(-2px);
  box-shadow: 0 6px 16px rgba(0, 0, 0, 0.3);
}

/* 兩欄版面：左 360px（主辦方+地圖），右自適應（活動） */
.cards-wrapper {
  display: grid;
  grid-template-columns: 360px 700px; /* 左欄固定 360px，右欄固定 700px */
  gap: 20px;
  justify-content: center; /* ⭐ 讓整個區塊置中 */
  margin: 0 auto; /* 保險：確保在容器中水平置中 */
}

/* 左欄垂直堆疊主辦方與地圖 */
.left-col {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

/* 卡片共用樣式 */
.card {
  background: #fff;
  border-radius: 20px;
  padding: 20px;
  box-shadow: 0 10px 24px rgba(0, 0, 0, 0.1);
}

/* 主辦方卡片 */
.organizer-card {
  background: linear-gradient(135deg, #ffe0e6, #ffd5cb);
  text-align: center;
}
.organizer-card h3 {
  font-size: 22px;
  color: #c94f4f;
  margin-bottom: 12px;
}
.organizer-image {
  max-width: 100%;
  max-height: 160px;
  object-fit: contain;
  margin-bottom: 12px;
}

/* 地圖卡片 */
.map-card h3 {
  margin: 0 0 10px;
  font-size: 18px;
}
.map-box {
  width: 100%;
  height: 220px;
  border-radius: 12px;
  border: 1px solid #e5e7eb;
  overflow: hidden;
}
.map-hint {
  display: inline-block;
  margin-top: 6px;
  color: #888;
  font-size: 12px;
}

/* 活動卡片 */
.event-card {
  flex: 1 1 600px; /* 基礎寬 600px */
  max-width: 700px; /* 不超過 700px */
  background: #fff;
  border-radius: 20px;
  padding: 25px;
  box-shadow: 0 10px 24px rgba(0, 0, 0, 0.1);
  order: 2;
  min-width: 0;
}
.image-wrapper {
  width: 100%;
  height: 420px;
  border-radius: 14px;
  margin-bottom: 16px;
  display: flex;
  align-items: center;
  justify-content: center;
  overflow: hidden;
  background: #fff;
}
.event-image {
  max-width: 100%;
  max-height: 100%;
  object-fit: contain;
}
.event-title {
  text-align: center;
  font-size: 26px;
  font-weight: 700;
  margin-bottom: 10px;
  color: #2e7d32;
}
.event-description {
  line-height: 1.7;
  margin-bottom: 20px;
  color: #555;
}

.event-info {
  background: #fafafa;
  padding: 16px;
  border-radius: 14px;
  margin-bottom: 20px;
}
.event-info p {
  margin: 8px 0;
  color: #444;
}

/* 報名區 */
.registration-wrapper {
  text-align: center;
}
.participant-count {
  font-weight: 600;
  margin-bottom: 10px;
}
.button-group {
  display: flex;
  justify-content: center;
  flex-wrap: wrap;
  gap: 15px;
}
.join-btn,
.cancel-btn {
  min-width: 130px;
  padding: 12px 20px;
  font-size: 15px;
  border-radius: 12px;
  border: none;
  cursor: pointer;
  font-weight: 600;
  transition: all 0.3s ease;
}
.join-btn {
  background: linear-gradient(to right, #4caf50, #81c784);
  color: #fff;
}
.cancel-btn {
  background: linear-gradient(to right, #f44336, #ef5350);
  color: #fff;
}
.join-btn:hover,
.cancel-btn:hover {
  transform: scale(1.05);
}
.join-btn.disabled {
  opacity: 0.6;
  cursor: not-allowed;
}

/* 狀態 pill */
.pill {
  padding: 4px 10px;
  border-radius: 999px;
  font-size: 12px;
  font-weight: 700;
}
.pill-green {
  background: #e6f4ea;
  color: #2e7d32;
  border: 1px solid #81c784;
}
.pill-orange {
  background: #fff8e1;
  color: #b26a00;
  border: 1px solid #ffcc80;
}
.pill-gray {
  background: #f3f4f6;
  color: #475569;
  border: 1px solid #e5e7eb;
}

/* 留言板 */
.comment-card {
  max-width: 1050px;
  margin: 40px auto;
}
.comment-title {
  text-align: center;
  font-size: 22px;
  margin-bottom: 16px;
}
.comment-form {
  display: flex;
  flex-direction: column;
  gap: 12px;
  margin-bottom: 30px;
}
.comment-input {
  min-height: 100px;
  border-radius: 10px;
  padding: 12px;
  font-size: 15px;
  border: 1px solid #ccc;
}
.submit-comment-btn {
  align-self: flex-end;
  background: linear-gradient(to right, #4caf50, #81c784);
  color: #fff;
  padding: 10px 20px;
  font-weight: 600;
  font-size: 14px;
  border-radius: 10px;
  cursor: pointer;
}
.comment-list {
  display: flex;
  flex-direction: column;
  gap: 16px;
}
.comment-item {
  background: #f9f9f9;
  border-radius: 10px;
  padding: 14px 18px;
}
.comment-header {
  display: flex;
  justify-content: space-between;
  margin-bottom: 6px;
}
.comment-time {
  font-size: 13px;
  color: #888;
}
.comment-text {
  font-size: 15px;
  color: #444;
}
.no-comment {
  text-align: center;
  color: #aaa;
  margin-top: 20px;
}

/* 小螢幕：改單欄 */
@media (max-width: 900px) {
  .cards-wrapper {
    grid-template-columns: 1fr;
  }
  .event-card .image-wrapper {
    height: 360px;
  }
}
</style>
