<template>
  <div class="event-management">
    <!-- 標頭 -->
    <div class="page-header">
      <h1>志工招募活動管理</h1>
      <p>管理您的志工活動與報名資訊</p>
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

      <button class="add-btn" @click="openAddModal">
        <i class="fas fa-plus"></i> 新增招募活動
      </button>
    </div>

    <!-- 標題列 -->
    <div class="table-title-section">
      <div class="table-title-header">
        <div class="title-cell">活動標題</div>
        <div class="title-cell">招募詳情</div>
        <div class="title-cell">地點</div>
        <div class="title-cell">招募人數</div>
        <div class="title-cell">報名進度</div>
        <div class="title-cell">開始時間</div>
        <div class="title-cell">結束時間</div>
        <div class="title-cell">狀態</div>
        <div class="title-cell">操作</div>
      </div>
    </div>

    <!-- 內容列 -->
    <div class="table-data-section">
      <!-- 載入中 -->
      <div v-if="loading" class="loading-data">
        <div class="loading-content">
          <div class="spinner"></div>
          <p>載入中...</p>
        </div>
      </div>

      <!-- 有資料 -->
      <template v-else-if="paginatedEvents.length > 0">
        <div v-for="event in paginatedEvents" :key="event.id" class="data-row">
          <div class="data-cell event-title">
            <strong>{{ event.title || "—" }}</strong>
          </div>

          <div class="data-cell">
            <span class="description-text" :title="event.description">
              {{ truncateText(event.description, 60) }}
            </span>
          </div>

          <div class="data-cell">{{ event.location || "N/A" }}</div>

          <!-- 招募人數（純數字徽章） -->
          <div class="data-cell">
            <span class="count-badge">{{ event.recruitNumber ?? 0 }}</span>
          </div>

          <!-- 報名進度（已報名 / 目標） -->
          <div class="data-cell">
            <div
              class="progress"
              role="progressbar"
              :aria-valuenow="getProgress(event)"
              aria-valuemin="0"
              aria-valuemax="100"
            >
              <div class="progress-track">
                <div
                  class="progress-fill"
                  :style="{ width: getProgress(event) + '%' }"
                ></div>
              </div>
              <span class="progress-text">
                {{ event.participantCount || 0 }} /
                {{ event.recruitNumber || 0 }}（{{ getProgress(event) }}%）
              </span>
            </div>
          </div>

          <div class="data-cell">{{ formatDate(event.startTime) }}</div>
          <div class="data-cell">{{ formatDate(event.endTime) }}</div>

          <div class="data-cell">
            <span
              :class="{
                'status-text status-not-start': getStatus(event) === '未開始',
                'status-text status-active': getStatus(event) === '進行中',
                'status-text status-inactive': getStatus(event) === '結束',
              }"
            >
              {{ getStatus(event) }}
            </span>
          </div>

          <!-- 操作：三點按鈕 + Teleport 下拉 -->
          <div class="data-cell actions">
            <button
              class="action-btn more-btn"
              @click="openDropdown(event.id, $event, event)"
              title="更多選項"
            >
              <i class="fas fa-ellipsis-h"></i>
            </button>
          </div>

          <teleport to="body">
            <div
              v-show="activeDropdownId === event.id"
              class="dropdown-content dropdown-floating"
              :style="dropdownPos"
            >
              <button
                class="dropdown-item edit-item"
                @click="handleEditFromDropdown"
              >
                <i class="fas fa-edit"></i> 編輯
              </button>
              <button
                class="dropdown-item delete-item"
                @click="handleDeleteFromDropdown"
              >
                <i class="fas fa-trash"></i> 刪除
              </button>
            </div>
          </teleport>
        </div>
      </template>

      <!-- 無資料 -->
      <div v-else class="empty-data">
        <div class="empty-content">
          <i class="fas fa-inbox"></i>
          <p>暫無活動資料</p>
          <button class="empty-add-btn" @click="openAddModal">
            新增第一個活動
          </button>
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

    <VolunteerRecruitmentModal ref="recruitmentModal" @insert="fetchEvents" />
  </div>
</template>

<script setup>
import Swal from "sweetalert2";
import { ref, onMounted, computed, onBeforeUnmount } from "vue";
import axios from "@/services/api";
import VolunteerRecruitmentModal from "@/components/volunteerRecruitment/VolunteerRecruitmentModal.vue";

const events = ref([]);
const loading = ref(false);
const searchQuery = ref("");
const recruitmentModal = ref(null);
const currentPage = ref(1);
const pageSize = 10;

const statusFilter = ref("all");
const statusOpen = ref(false);

const activeDropdownId = ref(null);
const activeDropdownEvent = ref(null);
const dropdownPos = ref({ top: "0px", left: "0px" });

const fetchEvents = async () => {
  loading.value = true;
  try {
    const res = await axios.get("/admin/volunteer-recruitments");
    events.value = Array.isArray(res.data) ? res.data : [];
  } catch (error) {
    Swal.fire("錯誤", "取得活動列表失敗", "error");
  } finally {
    loading.value = false;
  }
};

const filteredEvents = computed(() => {
  const q = (searchQuery.value || "").toLowerCase();
  return events.value.filter((e) => {
    const matchText =
      !q ||
      (e.title && e.title.toLowerCase().includes(q)) ||
      (e.location && e.location.toLowerCase().includes(q)) ||
      (e.description && e.description.toLowerCase().includes(q));
    const s = getStatus(e);
    return (
      (statusFilter.value === "all" || s === statusFilter.value) && matchText
    );
  });
});

const totalPages = computed(() =>
  Math.max(1, Math.ceil(filteredEvents.value.length / pageSize))
);
const paginatedEvents = computed(() => {
  const start = (currentPage.value - 1) * pageSize;
  return filteredEvents.value.slice(start, start + pageSize);
});

const goToPage = (p) => {
  if (p < 1 || p > totalPages.value) return;
  currentPage.value = p;
  closeDropdown();
};

const openAddModal = () => recruitmentModal.value?.openModal("insert");
const editEvent = (event) => recruitmentModal.value?.openModal("edit", event);

const deleteEvent = async (event) => {
  const result = await Swal.fire({
    title: "確認刪除",
    text: `確定要刪除「${event.title}」嗎？`,
    icon: "warning",
    showCancelButton: true,
    confirmButtonText: "刪除",
    cancelButtonText: "取消",
  });
  if (!result.isConfirmed) return;
  try {
    await axios.delete(`/admin/volunteer-recruitments/delete/${event.id}`);
    events.value = events.value.filter((e) => e.id !== event.id);
    Swal.fire("成功", "活動已刪除", "success");
  } catch (err) {
    Swal.fire("錯誤", "刪除失敗", "error");
  } finally {
    closeDropdown();
  }
};

const getStatus = (e) => {
  if (!e.startTime || !e.endTime) return "未知";
  const now = new Date();
  const s = new Date(String(e.startTime).replace(" ", "T"));
  const ed = new Date(String(e.endTime).replace(" ", "T"));
  if (now < s) return "未開始";
  if (now >= s && now <= ed) return "進行中";
  return "結束";
};

const getProgress = (e) => {
  const t = Number(e.recruitNumber) || 0;
  const j = Number(e.participantCount) || 0;
  if (t <= 0) return 0;
  return Math.min(100, Math.round((j / t) * 100));
};

const formatDate = (d) => {
  if (!d) return "N/A";
  const dt = new Date(String(d).replace(" ", "T"));
  return `${dt.getFullYear()}/${String(dt.getMonth() + 1).padStart(
    2,
    "0"
  )}/${String(dt.getDate()).padStart(2, "0")} ${String(dt.getHours()).padStart(
    2,
    "0"
  )}:${String(dt.getMinutes()).padStart(2, "0")}`;
};

const truncateText = (t, l) =>
  !t ? "" : t.length > l ? t.slice(0, l) + "..." : t;

/* 操作選單（Teleport） */
const openDropdown = (id, evt, e) => {
  if (activeDropdownId.value === id) return closeDropdown();
  const rect = evt.currentTarget.getBoundingClientRect();
  dropdownPos.value = {
    top: `${rect.bottom + window.scrollY}px`,
    left: `${rect.right - 180 + window.scrollX}px`, // 180 為選單寬度
  };
  activeDropdownId.value = id;
  activeDropdownEvent.value = e;
};
const closeDropdown = () => {
  activeDropdownId.value = null;
  activeDropdownEvent.value = null;
};
const handleEditFromDropdown = () =>
  activeDropdownEvent.value && editEvent(activeDropdownEvent.value);
const handleDeleteFromDropdown = () =>
  activeDropdownEvent.value && deleteEvent(activeDropdownEvent.value);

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
</script>

<style scoped>
/* ---- 整體與公益活動版面一致 ---- */
.event-management {
  padding: 0;
  background: transparent;
  width: 100%;
}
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

/* 搜尋列 */
.search-section {
  margin-bottom: 20px;
  display: flex;
  justify-content: space-between;
  align-items: center;
  background: #fff;
  border-radius: 12px;
  gap: 20px;
  padding: 16px 20px;
  position: relative;
  z-index: 5;
}
.filter-group {
  min-width: 180px;
}
.floating-label-container {
  position: relative;
  width: 100%;
  overflow: visible;
}
.search-select {
  position: relative;
  z-index: 2; /* 關鍵：高於 label */
  width: 100%;
  padding: 14px 40px 10px 20px;
  border: 2px solid #e1e8ed;
  border-radius: 8px;
  font-size: 14px;
  background: #fff;
  appearance: none;
  background-image: url("data:image/svg+xml,%3csvg xmlns='http://www.w3.org/2000/svg' fill='none' viewBox='0 0 20 20'%3e%3cpath stroke='%236b7280' stroke-linecap='round' stroke-linejoin='round' stroke-width='1.5' d='m6 8 4 4 4-4'/%3e%3c/svg%3e");
  background-repeat: no-repeat;
  background-position: right 12px center;
  background-size: 16px;
  transition: border-color 0.2s, box-shadow 0.2s;
}
.search-select:focus {
  border-color: #667eea;
  box-shadow: 0 0 0 4px rgba(102, 126, 234, 0.1);
  transform: none;
}
.floating-label {
  position: absolute;
  top: 6px;
  left: 20px;
  font-size: 11px;
  font-weight: 600;
  color: #667eea;
  background: white;
  padding: 0 6px;
  transition: all 0.3s ease;
  pointer-events: none;
  text-transform: uppercase;
  letter-spacing: 0.5px;
  z-index: 1;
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
  background: #f8f9fa;
  transition: 0.3s;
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
}
.search-btn-inside:hover {
  background: #5a6fd8;
  transform: translateY(-50%) scale(1.1);
  box-shadow: 0 4px 12px rgba(102, 126, 234, 0.4);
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
}
.add-btn:hover {
  transform: translateY(-2px);
  box-shadow: 0 6px 20px rgba(40, 167, 69, 0.4);
}

/* 表頭 + 資料列（固定欄寬比例） */
.table-title-section {
  background: #f8f9fa;
  border-radius: 12px;
  margin-bottom: 10px;
}
.table-title-header,
.data-row {
  display: grid;
  grid-template-columns: 1.2fr 1.6fr 1fr 0.7fr 1.3fr 1fr 1fr 0.8fr 0.6fr;
}
.title-cell {
  padding: 0 20px;
  font-weight: 600;
  color: #707070;
  font-size: 16px;
  background: #f9f9f9;
  display: flex;
  align-items: center;
}

.table-data-section {
  background: #fff;
  border-radius: 12px;
  margin-bottom: 24px;
  border: 1px solid #dee2e6;
  overflow: hidden;
}
.data-row {
  gap: 0;
  align-items: center;
  background: #fff;
  transition: background-color 0.2s ease;
  border-bottom: 1px solid #e6e6e6;
}
.data-row:hover {
  background: rgba(248, 249, 250, 0.8) !important;
}
.data-cell {
  padding: 16px 20px;
  color: #2c3e50;
  font-size: 14px;
  min-width: 0;
  display: flex;
  align-items: center;
}
.event-title {
  font-weight: 600;
  color: #2c3e50;
}
.description-text {
  cursor: help;
  color: #6c757d;
  font-size: 12px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

/* 招募人數徽章 */
.count-badge {
  background: #eef2f7;
  color: #475569;
  padding: 6px 10px;
  border-radius: 12px;
  font-weight: 700;
  font-size: 12px;
  min-width: 40px;
  text-align: center;
}

/* 報名進度條（綠色） */
.progress {
  display: flex;
  align-items: center;
  gap: 10px;
  width: 100%;
}
.progress-track {
  flex: 1;
  height: 12px;
  background: #e9ecef;
  border-radius: 6px;
  overflow: hidden;
}
.progress-fill {
  height: 100%;
  background: linear-gradient(135deg, #28a745, #20c997);
  width: 0%;
  transition: width 0.3s;
}
.progress-text {
  font-size: 12px;
  color: #2c3e50;
  white-space: nowrap;
}

/* 狀態膠囊 */
.status-text {
  padding: 6px 12px;
  border-radius: 20px;
  font-size: 12px;
  font-weight: 600;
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

/* 操作 + 下拉 */
.actions {
  display: flex;
  gap: 10px;
}
.action-btn {
  width: 36px;
  height: 36px;
  border-radius: 50%;
  border: none;
  cursor: pointer;
  display: flex;
  align-items: center;
  justify-content: center;
}
.more-btn {
  background: #6c757d;
  color: #fff;
  border-radius: 4px;
  width: 32px;
  height: 32px;
}
.dropdown-floating {
  position: absolute;
  z-index: 9999;
  width: 180px;
}
.dropdown-content {
  background: #fff;
  min-width: 120px;
  box-shadow: 0 8px 25px rgba(0, 0, 0, 0.15);
  border-radius: 8px;
  padding: 8px 0;
  border: 1px solid #e9ecef;
}
.dropdown-item {
  width: 100%;
  padding: 10px 16px;
  border: none;
  background: transparent;
  color: #2c3e50;
  font-size: 14px;
  text-align: left;
  cursor: pointer;
}
.dropdown-item:hover {
  background: #f8f9fa;
}

/* 載入 / 空狀態 / 分頁 */
.loading-data,
.empty-data {
  height: 200px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: #fff;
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
.pagination button:hover {
  background: #667eea;
  color: #fff;
  border-color: #667eea;
}
.pagination button.active {
  background: #667eea;
  color: #fff;
  border-color: #667eea;
}
.pagination button:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}

/* 響應式 */
@media (max-width: 1200px) {
  .search-section {
    flex-direction: column;
    align-items: stretch;
    gap: 15px;
  }
  .search-box {
    max-width: 100%;
  }
}
@media (max-width: 768px) {
  .table-title-section {
    display: none;
  }
  .data-row {
    grid-template-columns: 1fr;
    border: 1px solid #e9ecef;
    border-radius: 8px;
    margin-bottom: 12px;
    padding: 16px;
  }
  .data-cell {
    padding: 8px 0;
  }
  .progress {
    flex-direction: column;
    align-items: flex-start;
    gap: 6px;
  }
  .progress-text {
    white-space: normal;
  }
}
:root {
  scrollbar-gutter: stable both-edges;
}
</style>
