<template>
  <div class="event-management">
    <!-- 標頭 -->
    <div class="page-header">
      <h1>公益活動管理</h1>
      <p>管理您的活動與報名資訊</p>
    </div>

    <!-- 搜尋 + 狀態過濾 + 新增 -->
    <div class="search-section">
      <!-- 狀態下拉 -->
      <div class="filter-group">
        <div class="floating-label-container">
          <select
            id="statusFilter"
            v-model="statusFilter"
            class="search-select"
            @change="goToPage(1)"
            @focus="statusOpen = true"
            @blur="statusOpen = false"
          >
            <option value="all">全部狀態</option>
            <option value="未開始">未開始</option>
            <option value="進行中">進行中</option>
            <option value="結束">已結束</option>
          </select>
        </div>
      </div>

      <!-- 文字搜尋 -->
      <div class="search-box">
        <input
          type="text"
          class="search-input"
          v-model="searchQuery"
          placeholder="搜尋活動標題或地點..."
          @keyup.enter="goToPage(1)"
        />
        <button class="search-btn-inside" @click="goToPage(1)">
          <i class="fas fa-search"></i>
        </button>
      </div>

      <button class="add-btn" @click="openAddEventModal">
        <i class="fas fa-plus"></i> 新增公益活動
      </button>
    </div>

    <!-- 表格（表頭＋內容列） -->
    <div class="table-wrapper">
      <!-- 標題列 -->
      <div class="table-title-section">
        <div class="table-title-header">
          <div class="title-cell">圖片</div>
          <div class="title-cell">活動標題</div>
          <div class="title-cell">活動內容</div>
          <div class="title-cell">地點</div>
          <div class="title-cell">報名開始時間</div>
          <div class="title-cell">報名截止時間</div>
          <div class="title-cell">開始時間</div>
          <div class="title-cell">結束時間</div>
          <div class="title-cell">名額/已報名</div>
          <!-- ✅ 新增 -->
          <div class="title-cell">候補</div>
          <!-- ✅ 新增 -->
          <div class="title-cell">狀態</div>
          <div class="title-cell">操作</div>
        </div>
      </div>

      <!-- 內容列 -->
      <div class="table-data-section">
        <!-- 載入中 -->
        <div v-if="loading" class="loading-data">
          <div class="loading-message">
            <div class="loading-content">
              <div class="spinner"></div>
              <p>載入中...</p>
            </div>
          </div>
        </div>

        <!-- 有資料 -->
        <template v-else-if="paginatedEvents.length > 0">
          <div
            v-for="event in paginatedEvents"
            :key="event.eventId"
            class="data-row"
          >
            <!-- 圖片 -->
            <div class="data-cell cell-image">
              <img
                v-if="event.photo"
                class="event-thumb"
                :src="`data:${event.photoType};base64,${event.photo}`"
                alt="活動圖片"
                @error="onImgError"
              />
              <span v-else class="no-image">無圖片</span>
            </div>

            <!-- 標題 -->
            <div class="data-cell cell-title event-title cell-text">
              <strong>{{ event.eventTitle }}</strong>
            </div>

            <!-- 描述 -->
            <div class="data-cell cell-desc cell-text">
              <span :title="event.eventDescription" class="description-text">
                {{ truncateText(event.eventDescription, 60) }}
              </span>
            </div>

            <!-- 地點 -->
            <div class="data-cell cell-location">
              {{ event.eventLocation || "N/A" }}
            </div>

            <!-- 報名開始 -->
            <div class="data-cell cell-reg-start cell-datetime">
              {{ formatDate(event.eventRegistrationStartAt) }}
            </div>

            <!-- 報名截止 -->
            <div class="data-cell cell-reg-end cell-datetime">
              {{ formatDate(event.eventRegistrationEndAt) }}
            </div>

            <!-- 開始 -->
            <div class="data-cell cell-start cell-datetime">
              {{ formatDate(event.eventStartDate) }}
            </div>

            <!-- 結束 -->
            <div class="data-cell cell-end cell-datetime">
              {{ formatDate(event.eventEndDate) }}
            </div>

            <!-- 名額/已報名（capacity / joined） -->
            <div class="data-cell cell-capacity cell-num">
              <span class="mono">
                {{ event.participantCount ?? 0 }} /
                {{ event.eventCapacity ?? "—" }}
              </span>
              <span
                class="pill"
                :class="capacityClass(event)"
                v-if="Number.isFinite(event.eventCapacity)"
              >
                {{ capacityPercent(event) }}%
              </span>
            </div>

            <!-- 候補（waitingCount / waitlistCapacity 或 不限） -->
            <div class="data-cell cell-waitlist cell-num">
              <template v-if="event.allowWaitlist">
                <span class="mono">
                  {{ event.waitingCount ?? 0 }} /
                  {{
                    event.waitlistCapacity === 0 ||
                    event.waitlistCapacity == null
                      ? "不限"
                      : event.waitlistCapacity
                  }}
                </span>
              </template>
              <template v-else>—</template>
            </div>

            <!-- 狀態 -->
            <div class="data-cell cell-status">
              <span
                :class="{
                  'status-text status-not-start':
                    getEventStatus(event) === '未開始',
                  'status-text status-active':
                    getEventStatus(event) === '進行中',
                  'status-text status-inactive':
                    getEventStatus(event) === '結束',
                }"
              >
                {{ getEventStatus(event) }}
              </span>
            </div>

            <!-- 操作 -->
            <div class="data-cell cell-actions actions">
              <div class="dropdown-menu">
                <button
                  class="action-btn more-btn"
                  @click="openDropdown(event.eventId, $event, event)"
                  title="更多選項"
                >
                  <i class="fas fa-ellipsis-h"></i>
                </button>
              </div>
            </div>

            <!-- 浮動選單（Teleport） -->
            <teleport to="body">
              <div
                v-show="activeDropdownId === event.eventId"
                class="dropdown-content dropdown-floating"
                :style="dropdownPos"
              >
                <button
                  class="dropdown-item view-item"
                  @click="handleViewFromDropdown()"
                >
                  <i class="fas fa-user-friends"></i> 檢視報名名單
                </button>
                <button
                  class="dropdown-item edit-item"
                  @click="handleEditFromDropdown()"
                >
                  <i class="fas fa-edit"></i> 編輯
                </button>
                <button
                  class="dropdown-item delete-item"
                  @click="handleDeleteFromDropdown()"
                >
                  <i class="fas fa-trash"></i> 刪除
                </button>
              </div>
            </teleport>
          </div>
        </template>

        <!-- 無資料 -->
        <div v-else class="empty-data">
          <div class="empty-message">
            <div class="empty-content">
              <i class="fas fa-inbox"></i>
              <p>暫無活動資料</p>
              <button class="empty-add-btn" @click="openAddEventModal">
                新增第一個活動
              </button>
            </div>
          </div>
        </div>
      </div>
    </div>

    <!-- 分頁 -->
    <div v-if="totalPages > 1" class="pagination-container">
      <div class="pagination-info">
        第 {{ currentPage }} / {{ totalPages }} 頁
      </div>
      <div class="pagination">
        <button
          :disabled="currentPage === 1"
          @click="goToPage(currentPage - 1)"
        >
          &laquo; 上一頁
        </button>
        <button
          v-for="page in totalPages"
          :key="page"
          :class="{ active: page === currentPage }"
          @click="goToPage(page)"
        >
          {{ page }}
        </button>
        <button
          :disabled="currentPage === totalPages"
          @click="goToPage(currentPage + 1)"
        >
          下一頁 &raquo;
        </button>
      </div>
    </div>

    <!-- Modal：報名名單 -->
    <teleport to="body">
      <div
        v-if="showParticipants"
        class="modal-backdrop"
        @click.self="closeParticipants"
      >
        <div class="modal-card">
          <div class="modal-header">
            <h3>報名名單｜{{ selectedEvent?.eventTitle || "—" }}</h3>
            <div class="header-actions">
              <label class="toggle">
                <input type="checkbox" v-model="onlyWaitlist" />
                <span>只看候補</span>
              </label>
              <button
                class="btn btn-secondary"
                @click="() => exportCSV(selectedEvent?.eventId)"
              >
                匯出報名 CSV
              </button>
              <button
                class="icon-btn"
                @click="closeParticipants"
                aria-label="關閉"
              >
                <i class="fas fa-times"></i>
              </button>
            </div>
          </div>

          <div class="modal-body">
            <div v-if="participantsLoading" class="participants-loading">
              <div class="spinner"></div>
              <span>載入名單中…</span>
            </div>

            <template v-else>
              <div
                v-if="filteredParticipants.length === 0"
                class="participants-empty"
              >
                目前沒有報名紀錄
              </div>

              <table v-else class="participants-table">
                <thead>
                  <tr>
                    <th>姓名</th>
                    <th>電話</th>
                    <th>Email</th>
                    <th>狀態</th>
                    <th>報名時間</th>
                  </tr>
                </thead>
                <tbody>
                  <tr v-for="p in filteredParticipants" :key="p.id || p.email">
                    <td>{{ p.fullname }}</td>
                    <td>{{ p.phone || p.mobile || "—" }}</td>
                    <td>{{ p.email || "—" }}</td>
                    <td>
                      <span :class="['pill', mapStatusClass(p)]">
                        {{ mapStatus(p.status, p.waiting) }}
                      </span>
                    </td>
                    <td>{{ formatDate(p.joinTime) }}</td>
                  </tr>
                </tbody>
              </table>
            </template>
          </div>

          <div class="modal-footer">
            <button class="btn" @click="closeParticipants">關閉</button>
          </div>
        </div>
      </div>
    </teleport>

    <!-- Modal：新增/編輯活動 -->
    <AddEventModal
      ref="addEventModal"
      @insert="fetchEvents"
      @edit="fetchEvents"
    />
  </div>
</template>

<script setup>
import { ref, onMounted, onBeforeUnmount, computed } from "vue";
import AddEventModal from "@/components/event/AddEventModal.vue";
import api from "@/services/api.js";

const addEventModal = ref(null);
const events = ref([]);
const loading = ref(false);
const error = ref(null);
const searchQuery = ref("");
const statusFilter = ref("all");
const statusOpen = ref(false);

const currentPage = ref(1);
const pageSize = 10;

// 三點式
const activeDropdownId = ref(null);
const activeDropdownEvent = ref(null);
const dropdownPos = ref({ top: "0px", left: "0px" });

// ▼ 參加者 Modal 狀態
const showParticipants = ref(false);
const participantsLoading = ref(false);
const participants = ref([]);
const selectedEvent = ref(null);
const onlyWaitlist = ref(false); // ✅ 只看候補

// 抓活動列表
const fetchEvents = async () => {
  loading.value = true;
  error.value = null;
  try {
    const res = await api.get("/admin/event/list");
    // 後端若未提供以下欄位，這裡先補預設，避免顯示 NaN/undefined
    events.value = (Array.isArray(res.data) ? res.data : []).map((e) => ({
      ...e,
      eventCapacity: e.eventCapacity ?? null,
      allowWaitlist: e.allowWaitlist ?? false,
      waitlistCapacity: e.waitlistCapacity ?? 0,
      participantCount: e.participantCount ?? 0,
      waitingCount: e.waitingCount ?? 0,
    }));
  } catch (err) {
    error.value = "抓取活動失敗";
    console.error(err);
  } finally {
    loading.value = false;
  }
};

// 搜尋 + 狀態過濾
const filteredEvents = computed(() => {
  const q = (searchQuery.value || "").toLowerCase();
  return events.value.filter((e) => {
    const matchText =
      !q ||
      (e.eventTitle && e.eventTitle.toLowerCase().includes(q)) ||
      (e.eventLocation && e.eventLocation.toLowerCase().includes(q));

    const status = getEventStatus(e);
    const matchStatus =
      statusFilter.value === "all" || status === statusFilter.value;

    return matchText && matchStatus;
  });
});

const totalPages = computed(() =>
  Math.ceil(filteredEvents.value.length / pageSize)
);
const paginatedEvents = computed(() => {
  const start = (currentPage.value - 1) * pageSize;
  return filteredEvents.value.slice(start, start + pageSize);
});

const goToPage = (page) => {
  if (page < 1 || page > totalPages.value) return;
  currentPage.value = page;
  closeDropdown();
};

const openAddEventModal = () => addEventModal.value?.openModal("insert");

const editEvent = (eventData) => {
  addEventModal.value?.openModal("edit", eventData);
  closeDropdown();
};

const deleteEvent = async (id) => {
  if (!confirm("確定要刪除此活動嗎？")) return;
  try {
    await api.delete(`/admin/event/delete/${id}`);
    events.value = events.value.filter((e) => e.eventId !== id);
  } catch (err) {
    console.error("刪除失敗", err);
    alert("刪除活動失敗");
  } finally {
    closeDropdown();
  }
};

// —— 三點式浮層 —— //
const openDropdown = (id, evt, eventObj) => {
  if (activeDropdownId.value === id) {
    closeDropdown();
    return;
  }
  const rect = evt.currentTarget.getBoundingClientRect();
  const width = 220;
  dropdownPos.value = {
    top: `${rect.bottom + window.scrollY}px`,
    left: `${rect.right - width + window.scrollX}px`,
  };
  activeDropdownId.value = id;
  activeDropdownEvent.value = eventObj;
};
const closeDropdown = () => {
  activeDropdownId.value = null;
  activeDropdownEvent.value = null;
};
const onDocClick = (e) => {
  if (
    !e.target.closest(".more-btn") &&
    !e.target.closest(".dropdown-floating")
  ) {
    closeDropdown();
  }
};
onMounted(() => {
  document.addEventListener("click", onDocClick);
  fetchEvents();
});
onBeforeUnmount(() => document.removeEventListener("click", onDocClick));

// 從下拉選單觸發
const handleEditFromDropdown = () => {
  if (activeDropdownEvent.value) editEvent(activeDropdownEvent.value);
};
const handleDeleteFromDropdown = () => {
  if (activeDropdownEvent.value) deleteEvent(activeDropdownEvent.value.eventId);
};
const handleViewFromDropdown = () => {
  if (activeDropdownEvent.value) {
    openParticipants(activeDropdownEvent.value);
  }
};

// —— 報名名單 —— //
const openParticipants = async (eventObj) => {
  selectedEvent.value = eventObj;
  participants.value = [];
  participantsLoading.value = true;
  onlyWaitlist.value = false;
  showParticipants.value = true;

  try {
    const res = await api.get(`/admin/event/participants/${eventObj.eventId}`);
    const list = Array.isArray(res.data) ? res.data : res.data?.list || [];
    // 若後端有 waiting 欄位最好，沒有就先預設 false
    participants.value = list.map((p) => ({ waiting: false, ...p }));
  } catch (err) {
    console.error("取得報名名單失敗:", err);
    participants.value = [];
  } finally {
    participantsLoading.value = false;
    closeDropdown();
  }
};
const closeParticipants = () => {
  showParticipants.value = false;
  selectedEvent.value = null;
  participants.value = [];
};

// 只看候補：若後端提供 waiting=true 的欄位會更準；否則以 status 包含 waiting / 候補 判斷
const filteredParticipants = computed(() => {
  if (!onlyWaitlist.value) return participants.value;
  return participants.value.filter((p) => {
    if (typeof p.waiting === "boolean") return p.waiting;
    const s = String(p.status || "").toLowerCase();
    return s.includes("wait") || s.includes("候補");
  });
});

const mapStatus = (s, waiting = false) => {
  if (waiting === true) return "候補";
  if (!s) return "待確認";
  const t = String(s).toLowerCase();
  if (t.includes("wait")) return "候補";
  if (t.includes("approve") || t.includes("confirm")) return "已確認";
  if (t.includes("cancel")) return "取消";
  return "待確認";
};
const mapStatusClass = (p) => {
  const label = mapStatus(p.status, p.waiting);
  if (label === "已確認") return "pill-green";
  if (label === "取消") return "pill-red";
  if (label === "候補") return "pill-orange";
  return "pill-gray";
};

// 工具
const formatDate = (dateString) => {
  if (!dateString) return "—";
  const date = new Date(String(dateString).replace(" ", "T"));
  if (isNaN(+date)) return "—";
  const y = date.getFullYear();
  const m = String(date.getMonth() + 1).padStart(2, "0");
  const d = String(date.getDate()).padStart(2, "0");
  const h = String(date.getHours()).padStart(2, "0");
  const min = String(date.getMinutes()).padStart(2, "0");
  return `${y}/${m}/${d} ${h}:${min}`;
};
const truncateText = (text, length) =>
  text && text.length > length ? text.slice(0, length) + "..." : text || "";
const getEventStatus = (event) => {
  if (!event.eventStartDate || !event.eventEndDate) return "未知";
  const now = new Date();
  const start = new Date(String(event.eventStartDate).replace(" ", "T"));
  const end = new Date(String(event.eventEndDate).replace(" ", "T"));
  if (now < start) return "未開始";
  if (now >= start && now <= end) return "進行中";
  return "結束";
};

// 顯示使用率與色階
const capacityPercent = (e) => {
  const cap = Number(e.eventCapacity);
  const joined = Number(e.participantCount ?? 0);
  if (!Number.isFinite(cap) || cap <= 0) return 0;
  return Math.min(100, Math.round((joined / cap) * 100));
};
const capacityClass = (e) => {
  const p = capacityPercent(e);
  if (p >= 100) return "pill-red";
  if (p >= 80) return "pill-orange";
  return "pill-green";
};

const exportCSV = async (eventId) => {
  const token = localStorage.getItem("jwt_token");
  if (!token) {
    alert("請先登入！");
    return;
  }

  try {
    const response = await fetch(
      `http://localhost:8080/admin/event/${eventId}/export`,
      {
        method: "GET",
        headers: { Authorization: `Bearer ${token}` },
      }
    );

    if (!response.ok) throw new Error("下載失敗：" + response.statusText);

    const blob = await response.blob();
    const downloadUrl = window.URL.createObjectURL(blob);
    const link = document.createElement("a");
    link.href = downloadUrl;
    link.download = `event_${eventId}_participants.csv`;
    document.body.appendChild(link);
    link.click();
    document.body.removeChild(link);
    window.URL.revokeObjectURL(downloadUrl);
  } catch (err) {
    console.error(err);
    alert("發生錯誤：" + err.message);
  }
};

const onImgError = (e) => (e.target.src = "/img/placeholder-event.png");
</script>

<style scoped>
/* ====== 欄寬變數（表頭與資料列共用） ====== */
.event-management {
  --col-img: 96px;
  --col-title: 180px;
  --col-desc: 260px; /* 描述最小寬 */
  --col-loc: 150px;
  --col-rstart: 150px; /* 報名開始 */
  --col-rend: 150px; /* 報名截止 */
  --col-start: 150px; /* 活動開始 */
  --col-end: 150px; /* 活動結束 */
  --col-cap: 140px; /* 名額/已報名 */
  --col-wait: 120px; /* 候補 */
  --col-status: 110px;
  --col-act: 80px;

  /* 最小總寬（避免擠壓換行）*/
  --min-table-width: 1500px;

  width: 100%;
  background: transparent;
}

/* ====== 頁首 ====== */
.page-header {
  margin-bottom: 20px;
  background: #fff;
  padding: 25px 30px;
  border-radius: 12px;
  box-shadow: 0 2px 10px rgba(0, 0, 0, 0.1);
}
.page-header h1 {
  color: #2c3e50;
  margin-bottom: 8px;
  font-size: 2rem;
  font-weight: 600;
}
.page-header p {
  color: #6c757d;
  font-size: 16px;
  margin: 0;
}

/* ====== 搜尋列 ====== */
.search-section {
  margin-bottom: 12px;
  display: flex;
  justify-content: space-between;
  align-items: center;
  background: #fff;
  border-radius: 12px;
  gap: 20px;
  padding: 16px 20px;
}
.filter-group {
  min-width: 180px;
}
.floating-label-container {
  position: relative;
  width: 100%;
}
.search-select {
  width: 100%;
  padding: 14px 40px 10px 20px;
  border: 2px solid #e1e8ed;
  border-radius: 8px;
  font-size: 14px;
  outline: none;
  transition: 0.3s;
  background: #fff;
  appearance: none;
  background-image: url("data:image/svg+xml,%3csvg xmlns='http://www.w3.org/2000/svg' fill='none' viewBox='0 0 20 20'%3e%3cpath stroke='%236b7280' stroke-linecap='round' stroke-linejoin='round' stroke-width='1.5' d='m6 8 4 4 4-4'/%3e%3c/svg%3e");
  background-repeat: no-repeat;
  background-position: right 12px center;
  background-size: 16px;
}
.search-select:focus {
  border-color: #667eea;
  box-shadow: 0 0 0 4px rgba(102, 126, 234, 0.1);
}
.search-box {
  display: flex;
  max-width: 400px;
  position: relative;
  flex: 1;
}
.search-input {
  flex: 1;
  padding: 14px 35px;
  border: 2px solid #e1e8ed;
  border-radius: 8px;
  font-size: 15px;
  outline: none;
  transition: 0.3s;
  background: #f8f9fa;
}
.search-input:focus {
  border-color: #667eea;
  background: #fff;
  box-shadow: 0 0 0 4px rgba(102, 126, 234, 0.1);
}
.search-btn-inside {
  position: absolute;
  right: 8px;
  top: 50%;
  transform: translateY(-50%);
  width: 36px;
  height: 36px;
  color: #323232;
  border: none;
  border-radius: 50%;
  cursor: pointer;
  display: flex;
  align-items: center;
  justify-content: center;
}
.add-btn {
  padding: 12px 20px;
  background: #28a745;
  color: #fff;
  border: none;
  border-radius: 6px;
  cursor: pointer;
  font-size: 14px;
  font-weight: 500;
  display: flex;
  align-items: center;
  gap: 8px;
}
.add-btn:hover {
  transform: translateY(-2px);
  box-shadow: 0 6px 20px rgba(40, 167, 69, 0.4);
}
.add-btn i {
  margin-right: 8px;
}

/* ====== 表格外層（支援橫向捲動） ====== */
.table-wrapper {
  overflow-x: auto;
}

/* ====== 共用欄配置（表頭 + 每列） ====== */
.table-title-header,
.table-data-section .data-row {
  display: grid;
  align-items: center;
  column-gap: 12px;
  grid-template-columns:
    var(--col-img)
    var(--col-title)
    minmax(var(--col-desc), 1fr)
    var(--col-loc)
    var(--col-rstart)
    var(--col-rend)
    var(--col-start)
    var(--col-end)
    var(--col-cap)
    var(--col-wait)
    var(--col-status)
    var(--col-act);
  min-width: var(--min-table-width);
}

/* ====== 表頭 ====== */
.table-title-section {
  background: #f8f9fa;
  border-radius: 12px;
  margin-bottom: 6px;
}
.table-title-header {
  height: 50px;
}
.title-cell {
  padding: 0 20px;
  text-align: left;
  font-weight: 600;
  color: #707070;
  font-size: 16px;
  background: #f9f9f9;
  display: flex;
  align-items: center;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

/* ====== 內容列 ====== */
.table-data-section {
  background: #fff;
  border-radius: 12px;
  border: 1px solid #dee2e6;
}
.data-row {
  gap: 0;
  background: #fff;
  transition: background-color 0.2s ease;
  width: 100%;
  border-bottom: 1px solid #e6e6e6;
  min-height: 64px;
}
.data-row:hover {
  background: rgba(248, 249, 250, 0.8);
}
.data-row:last-child {
  border-bottom: none;
}
.data-cell {
  padding: 16px 20px;
  color: #2c3e50;
  font-weight: 400;
  display: flex;
  align-items: center;
  font-size: 14px;
}
.event-title {
  font-weight: 600;
  color: #2c3e50;
}

/* 文字欄 */
.description-text {
  display: block;
  white-space: normal;
  overflow-wrap: anywhere;
  line-height: 1.5;
  font-size: 13px;
  color: #6c757d;
}
.cell-location {
  white-space: normal;
  overflow-wrap: anywhere;
}

/* 圖片欄 */
.event-thumb {
  width: 90px;
  height: 60px;
  object-fit: cover;
  border-radius: 10px;
  box-shadow: 0 4px 10px rgba(0, 0, 0, 0.08);
}
.no-image {
  color: #95a5a6;
}

/* 日期／數字欄：等寬數字 + 不換行 */
.cell-datetime,
.cell-num,
.mono {
  font-family: ui-monospace, SFMono-Regular, Menlo, Consolas, monospace;
  font-variant-numeric: tabular-nums;
  font-feature-settings: "tnum";
}
.cell-datetime {
  white-space: nowrap;
  text-align: center;
}
.cell-num {
  white-space: nowrap;
  text-align: right;
}

/* 狀態 pill（單一定義） */
.pill {
  display: inline-block;
  padding: 2px 8px;
  border-radius: 999px;
  font-size: 12px;
  line-height: 1;
  white-space: nowrap;
  margin-left: 6px;
  border: 1px solid transparent;
}
.pill-green {
  background: #e8f7ee;
  color: #1e7e34;
  border-color: #c6ead3;
}
.pill-orange {
  background: #fff6e9;
  color: #9a5a00;
  border-color: #fde4bc;
}
.pill-red {
  background: #fdecec;
  color: #b00020;
  border-color: #f6c6c6;
}
.pill-gray {
  background: #f3f4f6;
  color: #555;
  border-color: #e5e7eb;
}

/* 狀態欄/操作欄 */
.status-text {
  padding: 6px 12px;
  border-radius: 20px;
  font-size: 12px;
  font-weight: 600;
  letter-spacing: 0.5px;
  text-transform: uppercase;
}
.status-not-start {
  color: #ff9800;
  background: #fff8e1;
  border: 1px solid #ffe0b2;
}
.status-active {
  color: #2e7d32;
  background: #e6f4ea;
  border: 1px solid #81c784;
}
.status-inactive {
  color: #c62828;
  background: #fdecea;
  border: 1px solid #e57373;
}
.cell-status {
  text-align: center;
}
.actions {
  display: flex;
  gap: 8px;
  justify-content: center;
}
.more-btn {
  background: #6c757d;
  color: #fff;
  width: 32px;
  height: 32px;
  border: none;
  border-radius: 4px;
  display: flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
}
.more-btn:hover {
  background: linear-gradient(135deg, #5a6268, #495057);
}
.dropdown-menu {
  position: relative;
  display: inline-block;
}
.dropdown-floating {
  position: absolute;
  z-index: 9999;
  width: 220px;
}
.dropdown-content {
  background: #fff;
  min-width: 120px;
  box-shadow: 0 8px 25px rgba(0, 0, 0, 0.15);
  border-radius: 8px;
  padding: 8px 0;
  border: 1px solid #e9ecef;
  animation: slideDown 0.2s ease-out;
}
.dropdown-item {
  display: flex;
  align-items: center;
  gap: 8px;
  width: 100%;
  padding: 10px 16px;
  border: none;
  background: transparent;
  color: #2c3e50;
  font-size: 14px;
  font-weight: 500;
  cursor: pointer;
  transition: 0.2s;
  text-align: left;
}
.dropdown-item:hover {
  background: #f8f9fa;
  color: #667eea;
}
.dropdown-item.edit-item:hover {
  background: rgba(23, 162, 184, 0.1);
  color: #17a2b8;
}
.dropdown-item.delete-item:hover {
  background: rgba(220, 53, 69, 0.1);
  color: #dc3545;
}

/* 載入 / 空狀態 */
.loading-data,
.empty-data {
  grid-column: 1 / -1;
  height: 200px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: #fff;
}
.loading-content {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 15px;
}
.spinner {
  width: 40px;
  height: 40px;
  border: 4px solid #f3f3f3;
  border-top: 4px solid #667eea;
  border-radius: 50%;
  animation: spin 1s linear infinite;
}
@keyframes spin {
  to {
    transform: rotate(360deg);
  }
}
.empty-content {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 16px;
}
.empty-content i {
  font-size: 64px;
  color: #bdc3c7;
  opacity: 0.6;
}
.empty-add-btn {
  padding: 10px 20px;
  background: #667eea;
  border: none;
  border-radius: 20px;
  color: #fff;
  font-weight: 500;
  cursor: pointer;
  transition: 0.3s;
}
.empty-add-btn:hover {
  transform: translateY(-2px);
  box-shadow: 0 5px 15px rgba(102, 126, 234, 0.4);
}

/* 分頁 */
.pagination-container {
  display: flex;
  justify-content: space-between;
  align-items: center;
  background: #fff;
  padding: 20px 30px;
  border-radius: 12px;
  box-shadow: 0 2px 10px rgba(0, 0, 0, 0.1);
}
.pagination-info {
  color: #7f8c8d;
  font-size: 14px;
  font-weight: 500;
}
.pagination {
  display: flex;
  gap: 8px;
  flex-wrap: wrap;
}
.pagination button {
  background: #fff;
  border: 1px solid #ccc;
  padding: 6px 12px;
  border-radius: 6px;
  cursor: pointer;
  transition: 0.2s;
}
.pagination button:hover,
.pagination button.active {
  background: #667eea;
  color: #fff;
  border-color: #667eea;
}
.pagination button:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}

/* Modal（保留原樣縮減重複） */
.modal-backdrop {
  position: fixed;
  inset: 0;
  background: rgba(0, 0, 0, 0.35);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 10000;
}
.modal-card {
  width: min(900px, 92vw);
  background: #fff;
  border-radius: 12px;
  box-shadow: 0 10px 30px rgba(0, 0, 0, 0.2);
  overflow: hidden;
}
.modal-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 16px 20px;
  border-bottom: 1px solid #eef2f7;
  background: #f9fafb;
  gap: 12px;
}
.modal-header h3 {
  margin: 0;
  font-size: 18px;
  color: #2c3e50;
  font-weight: 700;
}
.icon-btn {
  background: transparent;
  border: none;
  cursor: pointer;
  color: #6b7280;
  font-size: 18px;
}
.icon-btn:hover {
  color: #111827;
}
.modal-body {
  padding: 16px 20px;
  max-height: 60vh;
  overflow: auto;
}
.participants-loading {
  display: flex;
  align-items: center;
  gap: 12px;
  color: #6b7280;
}
.participants-empty {
  color: #6b7280;
  text-align: center;
  padding: 32px 0;
}
.participants-table {
  width: 100%;
  border-collapse: collapse;
}
.participants-table th,
.participants-table td {
  padding: 10px 12px;
  border-bottom: 1px solid #f1f3f5;
  text-align: left;
  font-size: 14px;
  color: #2c3e50;
}
.participants-table th {
  background: #f9fafb;
  color: #6b7280;
  font-weight: 700;
}
.modal-footer {
  padding: 12px 20px;
  border-top: 1px solid #eef2f7;
  background: #fafbfc;
  display: flex;
  justify-content: flex-end;
}
.btn {
  padding: 8px 14px;
  border-radius: 8px;
  border: 1px solid #d1d5db;
  background: #fff;
  cursor: pointer;
}
.btn:hover {
  background: #f3f4f6;
}
.btn.btn-secondary {
  background: #17a2b8;
  color: #fff;
  font-weight: 700;
  padding: 10px 20px;
  font-size: 16px;
  border: none;
  border-radius: 6px;
  box-shadow: 0 4px 8px rgba(0, 0, 0, 0.2);
  transition: 0.2s;
}
.btn.btn-secondary:hover {
  background: #138496;
  transform: translateY(-2px);
  box-shadow: 0 6px 12px rgba(0, 0, 0, 0.3);
}

/* 動畫 */
@keyframes slideDown {
  from {
    opacity: 0;
    transform: translateY(-10px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

/* 手機：保留橫向捲動，縮小 padding */
@media (max-width: 768px) {
  .table-title-section {
    display: none;
  }
  .table-wrapper {
    overflow-x: auto;
  }
  .data-cell {
    padding: 10px 12px;
    min-height: auto;
  }
}
</style>
