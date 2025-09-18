<template>
  <div class="event-management">
    <!-- 標頭 -->
    <div class="page-header">
      <h1>活動 #{{ eventId }} 參加者清單</h1>
      <p>檢視目前已報名的參加者資料</p>
    </div>

    <!-- 搜尋 + 匯出 + 返回 -->
    <div class="search-section">
      <div class="search-box">
        <input
          v-model="searchQuery"
          type="text"
          class="search-input"
          placeholder="搜尋姓名、Email、電話、地址…"
          @keyup.enter="goToPage(1)"
        />
        <button class="search-btn-inside" @click="goToPage(1)">
          <i class="fas fa-search"></i>
        </button>
      </div>

      <div class="btn-group">
        <button
          class="btn export-btn"
          :disabled="filtered.length === 0"
          @click="exportCSV"
        >
          <i class="fas fa-file-export"></i> 匯出 CSV
        </button>
        <button class="btn back-btn" @click="goBack">
          <i class="fas fa-arrow-left"></i> 返回列表
        </button>
      </div>
    </div>

    <!-- 表頭 -->
    <div class="table-title-section">
      <div class="table-title-header">
        <div class="title-cell">姓名</div>
        <div class="title-cell">Email</div>
        <div class="title-cell">電話</div>
        <div class="title-cell">地址</div>
        <div class="title-cell">報名時間</div>
      </div>
    </div>

    <!-- 內容 -->
    <div class="table-data-section">
      <!-- 載入中 -->
      <div v-if="loading" class="loading-data">
        <div class="loading-content">
          <div class="spinner"></div>
          <p>載入中...</p>
        </div>
      </div>

      <!-- 失敗 -->
      <div v-else-if="error" class="empty-data">
        <div class="empty-message">
          <div class="empty-content">
            <i class="fas fa-triangle-exclamation"></i>
            <p>{{ error }}</p>
            <button class="empty-add-btn" @click="fetchParticipants">
              重試
            </button>
          </div>
        </div>
      </div>

      <!-- 有資料 -->
      <template v-else-if="paged.length > 0">
        <div v-for="p in paged" :key="p.id || p.userId" class="data-row">
          <div class="data-cell">
            <strong>{{
              pick(p, "fullname", "userDetail.fullname", "name") || "—"
            }}</strong>
          </div>
          <div class="data-cell">
            {{ pick(p, "email", "userDetail.email") || "—" }}
          </div>
          <div class="data-cell">
            {{ pick(p, "phone", "userDetail.phone") || "—" }}
          </div>
          <div class="data-cell">
            <span
              class="description-text"
              :title="pick(p, 'address', 'userDetail.address')"
            >
              {{
                truncate(pick(p, "address", "userDetail.address") || "", 28) ||
                "—"
              }}
            </span>
          </div>
          <div class="data-cell">
            {{ formatDateTime(p.participateTime) }}
          </div>
        </div>
      </template>

      <!-- 無資料 -->
      <div v-else class="empty-data">
        <div class="empty-message">
          <div class="empty-content">
            <i class="fas fa-inbox"></i>
            <p>目前尚無參加者</p>
          </div>
        </div>
      </div>
    </div>

    <!-- 分頁 -->
    <div v-if="totalPages > 1" class="pagination-container">
      <div class="pagination-info">
        共 {{ filtered.length }} 筆， 第 {{ currentPage }} / {{ totalPages }} 頁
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
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from "vue";
import { useRoute, useRouter } from "vue-router";
import api from "@/services/api"; // 你專案的 axios instance

const route = useRoute();
const router = useRouter();
const eventId = route.params.eventId;

const loading = ref(false);
const error = ref("");
const searchQuery = ref("");
const pageSize = 10;
const currentPage = ref(1);

const list = ref([]); // 由後端回傳的參加者陣列

// 從多個路徑安全取值（支援 userDetail.* 或扁平欄位）
const pick = (obj, ...paths) => {
  for (const p of paths) {
    const val = p
      .split(".")
      .reduce(
        (acc, key) => (acc && acc[key] != null ? acc[key] : undefined),
        obj
      );
    if (val != null && val !== "") return val;
  }
  return undefined;
};

const truncate = (text, n) =>
  text && text.length > n ? text.slice(0, n) + "..." : text;

const formatDateTime = (v) => {
  if (!v) return "—";
  // 支援 ISO 或 'yyyy-MM-dd HH:mm:ss'
  const d = new Date(String(v).replace(" ", "T"));
  if (isNaN(d)) return String(v);
  const y = d.getFullYear();
  const m = String(d.getMonth() + 1).padStart(2, "0");
  const dd = String(d.getDate()).padStart(2, "0");
  const h = String(d.getHours()).padStart(2, "0");
  const mm = String(d.getMinutes()).padStart(2, "0");
  return `${y}/${m}/${dd} ${h}:${mm}`;
};

const fetchParticipants = async () => {
  loading.value = true;
  error.value = "";
  try {
    // 後端請實作：GET /admin/event/{eventId}/participants
    const res = await api.get(`/admin/event/${eventId}/participants`);
    // 期望回傳陣列：[{ id, userId, participateTime, userDetail:{ fullname,email,phone,address } }, ...]
    list.value = Array.isArray(res.data) ? res.data : [];
    currentPage.value = 1;
  } catch (e) {
    console.error(e);
    error.value = "取得參加者清單失敗";
  } finally {
    loading.value = false;
  }
};

// 搜尋
const filtered = computed(() => {
  const q = (searchQuery.value || "").toLowerCase();
  if (!q) return list.value;
  return list.value.filter((p) => {
    const name = (
      pick(p, "fullname", "userDetail.fullname", "name") || ""
    ).toLowerCase();
    const email = (pick(p, "email", "userDetail.email") || "").toLowerCase();
    const phone = (pick(p, "phone", "userDetail.phone") || "").toLowerCase();
    const address = (
      pick(p, "address", "userDetail.address") || ""
    ).toLowerCase();
    return (
      name.includes(q) ||
      email.includes(q) ||
      phone.includes(q) ||
      address.includes(q)
    );
  });
});

// 分頁
const totalPages = computed(() =>
  Math.max(1, Math.ceil(filtered.value.length / pageSize))
);
const paged = computed(() => {
  const start = (currentPage.value - 1) * pageSize;
  return filtered.value.slice(start, start + pageSize);
});
const goToPage = (p) => {
  if (p < 1 || p > totalPages.value) return;
  currentPage.value = p;
};

// 匯出
const exportCSV = () => {
  const rows = filtered.value.map((p) => ({
    姓名: pick(p, "fullname", "userDetail.fullname", "name") || "",
    Email: pick(p, "email", "userDetail.email") || "",
    電話: pick(p, "phone", "userDetail.phone") || "",
    地址: pick(p, "address", "userDetail.address") || "",
    報名時間: formatDateTime(p.participateTime),
  }));

  const header = ["姓名", "Email", "電話", "地址", "報名時間"];
  const csv = [
    header.join(","),
    ...rows.map((r) =>
      header.map((h) => `"${(r[h] || "").replace(/"/g, '""')}"`).join(",")
    ),
  ].join("\n");

  const blob = new Blob([csv], { type: "text/csv;charset=utf-8;" });
  const link = document.createElement("a");
  const url = URL.createObjectURL(blob);
  link.href = url;
  link.download = `event_${eventId}_participants.csv`;
  link.click();
  URL.revokeObjectURL(url);
};

const goBack = () => {
  // 回到你的活動列表頁（或志工招募列表頁），依你的路由名稱調整
  router.push({ name: "admin-event-list" });
};

onMounted(fetchParticipants);
</script>

<style scoped>
.event-management {
  padding: 0;
  background: transparent;
  width: 100%;
}

/* 標頭 */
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
  font-size: 1.8rem;
  font-weight: 600;
}
.page-header p {
  color: #6c757d;
  font-size: 15px;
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
}
.search-box {
  display: flex;
  max-width: 420px;
  position: relative;
  flex: 1;
}
.search-input {
  flex: 1;
  padding: 12px 36px 12px 14px;
  border: 2px solid #e1e8ed;
  border-radius: 8px;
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

.btn-group {
  display: flex;
  gap: 10px;
}
.btn {
  padding: 10px 14px;
  border-radius: 8px;
  border: none;
  cursor: pointer;
  color: #fff;
  font-weight: 600;
}
.export-btn {
  background: #17a2b8;
}
.export-btn:hover {
  filter: brightness(0.95);
}
.back-btn {
  background: #6c757d;
}
.back-btn:hover {
  filter: brightness(0.95);
}

/* 表頭 */
.table-title-section {
  background: #f8f9fa;
  border-radius: 12px;
  margin-bottom: 10px;
}
.table-title-header {
  display: grid;
  grid-template-columns: 1fr 1fr 0.8fr 1.4fr 0.8fr;
  gap: 0;
  height: 50px;
}
.title-cell {
  padding: 0 20px;
  display: flex;
  align-items: center;
  font-weight: 600;
  color: #707070;
  font-size: 15px;
  background: #f9f9f9;
}

/* 內容 */
.table-data-section {
  background: #fff;
  border-radius: 12px;
  margin-bottom: 24px;
  border: 1px solid #dee2e6;
  overflow: hidden;
}
.data-row {
  display: grid;
  grid-template-columns: 1fr 1fr 0.8fr 1.4fr 0.8fr;
  gap: 0;
  align-items: center;
  border-bottom: 1px solid #e6e6e6;
}
.data-row:hover {
  background: rgba(248, 249, 250, 0.8);
}
.data-cell {
  padding: 14px 20px;
  color: #2c3e50;
  font-size: 14px;
  min-width: 0;
  display: flex;
  align-items: center;
}
.description-text {
  color: #6c757d;
  font-size: 12px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

/* 載入 / 空狀態 */
.loading-data,
.empty-data {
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
  gap: 12px;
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
  gap: 12px;
}
.empty-content i {
  font-size: 54px;
  color: #bdc3c7;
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
@media (max-width: 992px) {
  .table-title-header,
  .data-row {
    grid-template-columns: 1fr 1fr 1fr 1.2fr 1fr; /* 縮些 */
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
    padding: 10px 14px;
  }
  .data-cell {
    padding: 8px 0;
  }
}
</style>
