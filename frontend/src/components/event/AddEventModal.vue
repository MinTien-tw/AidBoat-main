<template>
  <div v-show="show" class="modal-backdrop">
    <div class="modal">
      <h2>{{ modalTitle }}</h2>

      <div v-if="error" class="text-danger">{{ error }}</div>

      <form @submit.prevent="submitEvent">
        <div>
          <label>活動名稱：</label>
          <input type="text" v-model="event.eventTitle" required />
        </div>

        <div>
          <label>活動描述：</label>
          <textarea v-model="event.eventDescription"></textarea>
        </div>

        <div>
          <label>活動地點：</label>
          <textarea v-model="event.eventLocation"></textarea>
        </div>

        <!-- 報名開始 -->
        <div>
          <label>報名開始時間：</label>
          <input
            type="datetime-local"
            v-model="event.eventRegistrationStartAt"
            :max="event.eventRegistrationEndAt || undefined"
          />
        </div>

        <!-- 報名截止 -->
        <div>
          <label>報名截止時間：</label>
          <input
            type="datetime-local"
            v-model="event.eventRegistrationEndAt"
            :max="event.eventStartDate || undefined"
          />
          <small v-if="regError" class="text-danger">{{ regError }}</small>
        </div>

        <div>
          <label>開始時間：</label>
          <input
            type="datetime-local"
            v-model="event.eventStartDate"
            required
          />
        </div>

        <div>
          <label>結束時間：</label>
          <input
            type="datetime-local"
            v-model="event.eventEndDate"
            :min="event.eventStartDate || undefined"
            required
          />
        </div>

        <!-- ✅ 人數上限 -->
        <div>
          <label>活動人數上限：</label>
          <input
            type="number"
            min="1"
            step="1"
            v-model.number="event.eventCapacity"
            required
          />
          <small v-if="capError" class="text-danger">{{ capError }}</small>
        </div>

        <!-- ✅ 候補設定 -->
        <div>
          <label>
            <input type="checkbox" v-model="event.allowWaitlist" />
            開放候補
          </label>
        </div>

        <div v-if="event.allowWaitlist">
          <label>候補人數上限：</label>
          <input
            type="number"
            min="0"
            step="1"
            v-model.number="event.waitlistCapacity"
            placeholder="0 = 無限制"
          />
          <small v-if="waitlistError" class="text-danger">{{
            waitlistError
          }}</small>
        </div>

        <div>
          <label>上傳圖片：</label>
          <input type="file" accept="image/*" @change="handleFileChange" />
          <div
            v-if="previewUrl || existingImageUrl || event.photo"
            class="preview"
          >
            <p>圖片預覽：</p>
            <img v-if="previewUrl" :src="previewUrl" alt="活動圖片預覽" />
            <img
              v-else-if="existingImageUrl"
              :src="existingImageUrl"
              alt="活動圖片預覽"
            />
            <img
              v-else-if="event.photo"
              :src="`data:${event.photoType || 'image/jpeg'};base64,${
                event.photo
              }`"
              alt="活動圖片預覽"
            />
          </div>
        </div>

        <div class="modal-actions">
          <button
            type="submit"
            :disabled="
              submitting || !!regError || !!capError || !!waitlistError
            "
          >
            {{ submitting ? "處理中..." : buttonText }}
          </button>
          <button type="button" @click="closeModal">取消</button>
        </div>
      </form>
    </div>
  </div>
</template>

<script setup>
import { ref } from "vue";
import axios from "@/services/api";

const emit = defineEmits(["insert", "edit"]);
const show = ref(false);
const mode = ref("insert"); // 'insert' | 'edit'
const submitting = ref(false);

const error = ref(null);
const regError = ref(null);
const capError = ref(null);
const waitlistError = ref(null);
const modalTitle = ref("新增活動");
const buttonText = ref("新增");
const previewUrl = ref(null);
const existingImageUrl = ref(null);
const file = ref(null);

// 表單資料
const event = ref({
  eventId: null,
  eventTitle: "",
  eventDescription: "",
  eventLocation: "",
  eventStartDate: "", // 'YYYY-MM-DDTHH:mm'
  eventEndDate: "",
  eventRegistrationStartAt: "",
  eventRegistrationEndAt: "",
  eventCapacity: 1, // ✅ 新增
  allowWaitlist: true, // ✅ 新增
  waitlistCapacity: 0, // ✅ 新增（0 = 無限制）
  photo: null,
  photoType: null,
});

const handleFileChange = (e) => {
  const selectedFile = e.target.files?.[0];
  if (!selectedFile) return;
  file.value = selectedFile;
  previewUrl.value = URL.createObjectURL(selectedFile);
};

// 將任意日期字串轉成 <input type="datetime-local"> 可用格式
function toInputDT(v) {
  if (!v) return "";
  if (typeof v === "string" && v.length >= 16 && v[10] === "T") {
    return v.slice(0, 16);
  }
  const d = new Date(v);
  if (isNaN(d.getTime())) return "";
  const pad = (n) => String(n).padStart(2, "0");
  return `${d.getFullYear()}-${pad(d.getMonth() + 1)}-${pad(d.getDate())}T${pad(
    d.getHours()
  )}:${pad(d.getMinutes())}`;
}

// 前端時間檢核
function validateRegistrationWindow() {
  const s = event.value.eventStartDate;
  const e = event.value.eventEndDate;
  const rs = event.value.eventRegistrationStartAt;
  const re = event.value.eventRegistrationEndAt;

  if (s && e && !(s < e)) return "活動開始時間需早於活動結束時間";
  if (rs && re && !(rs < re)) return "報名開始時間需早於報名截止時間";
  if (re && s && !(re < s)) return "報名截止時間需早於活動開始時間";
  return null;
}

// 人數檢核
function validateCapacity() {
  const cap = Number(event.value.eventCapacity);
  if (!Number.isInteger(cap) || cap < 1) return "活動人數上限需為 ≥ 1 的整數";
  return null;
}

function validateWaitlist() {
  if (!event.value.allowWaitlist) return null; // 不開候補就不檢核
  const wl = Number(event.value.waitlistCapacity);
  if (!Number.isInteger(wl) || wl < 0)
    return "候補人數上限需為 ≥ 0 的整數（0=無限制）";
  return null;
}

// 開啟 Modal
const openModal = (openMode = "insert", eventData = null) => {
  show.value = true;
  mode.value = openMode;
  error.value = null;
  regError.value = null;
  capError.value = null;
  waitlistError.value = null;
  submitting.value = false;
  previewUrl.value = null;
  file.value = null;
  existingImageUrl.value = null;

  if (openMode === "insert") {
    modalTitle.value = "新增活動";
    buttonText.value = "新增";
    event.value = {
      eventId: null,
      eventTitle: "",
      eventDescription: "",
      eventLocation: "",
      eventStartDate: "",
      eventEndDate: "",
      eventRegistrationStartAt: "",
      eventRegistrationEndAt: "",
      eventCapacity: 1,
      allowWaitlist: true,
      waitlistCapacity: 0,
      photo: null,
      photoType: null,
    };
  } else if (openMode === "edit" && eventData) {
    modalTitle.value = "編輯活動";
    buttonText.value = "完成編輯";
    event.value = {
      eventId: eventData.eventId,
      eventTitle: eventData.eventTitle || "",
      eventDescription: eventData.eventDescription || "",
      eventLocation: eventData.eventLocation || "",
      eventStartDate: toInputDT(eventData.eventStartDate),
      eventEndDate: toInputDT(eventData.eventEndDate),
      eventRegistrationStartAt: toInputDT(eventData.eventRegistrationStartAt),
      eventRegistrationEndAt: toInputDT(eventData.eventRegistrationEndAt),
      eventCapacity: Number.isFinite(eventData.eventCapacity)
        ? eventData.eventCapacity
        : 1,
      allowWaitlist: eventData.allowWaitlist ?? true,
      waitlistCapacity: Number.isFinite(eventData.waitlistCapacity)
        ? eventData.waitlistCapacity
        : 0,
      photo: eventData.photo || null,
      photoType: eventData.photoType || null,
    };
    if (eventData.imageUrl) {
      existingImageUrl.value = eventData.imageUrl;
    }
  }
};

// 關閉 Modal
const closeModal = () => {
  show.value = false;
};

// 送出
const submitEvent = async () => {
  regError.value = validateRegistrationWindow();
  capError.value = validateCapacity();
  waitlistError.value = validateWaitlist();
  if (regError.value || capError.value || waitlistError.value) return;

  const payload = { ...event.value };

  // 空字串代表不限制（與後端約定用 null）
  if (!payload.eventRegistrationStartAt)
    payload.eventRegistrationStartAt = null;
  if (!payload.eventRegistrationEndAt) payload.eventRegistrationEndAt = null;

  // 組 FormData（只送必要欄位）
  const {
    eventId,
    eventTitle,
    eventDescription,
    eventLocation,
    eventStartDate,
    eventEndDate,
    eventRegistrationStartAt,
    eventRegistrationEndAt,
    eventCapacity,
    allowWaitlist,
    waitlistCapacity,
  } = payload;

  const formData = new FormData();
  formData.append(
    "eventData",
    JSON.stringify({
      eventId,
      eventTitle,
      eventDescription,
      eventLocation,
      eventStartDate,
      eventEndDate,
      eventRegistrationStartAt,
      eventRegistrationEndAt,
      eventCapacity, // ✅
      allowWaitlist, // ✅
      waitlistCapacity, // ✅
    })
  );
  if (file.value) formData.append("eventImage", file.value);

  submitting.value = true;
  error.value = null;

  try {
    if (mode.value === "edit" && event.value.eventId) {
      await axios.put(`/admin/event/update/${event.value.eventId}`, formData, {
        headers: { "Content-Type": "multipart/form-data" },
      });
      emit("edit");
      alert("活動更新成功！");
    } else {
      await axios.post(`/admin/event/add`, formData, {
        headers: { "Content-Type": "multipart/form-data" },
      });
      emit("insert");
      alert("活動新增成功！");
    }
    show.value = false;
  } catch (err) {
    const data = err?.response?.data;
    error.value =
      (Array.isArray(data?.errors) && data.errors.join("；")) ||
      data?.error ||
      data?.message ||
      "操作失敗";
    console.error(data || err);
  } finally {
    submitting.value = false;
  }
};

// 暴露給父層
defineExpose({ openModal });
</script>

<style scoped>
/* 背景遮罩 */
.modal-backdrop {
  position: fixed;
  inset: 0;
  background: rgba(0, 0, 0, 0.6);
  display: flex;
  justify-content: center;
  align-items: center;
  z-index: 999;
  animation: fadeIn 0.3s ease;
}

/* Modal 卡片 */
.modal {
  background: #fff;
  padding: 25px 30px;
  width: 520px;
  border-radius: 12px;
  box-shadow: 0 15px 35px rgba(0, 0, 0, 0.25);
  max-height: 90vh;
  overflow-y: auto;
  animation: slideIn 0.3s ease;
}

/* 標題 */
.modal h2 {
  margin-bottom: 20px;
  font-size: 22px;
  font-weight: 600;
  color: #333;
  text-align: center;
}

/* 表單欄位 */
form div {
  margin-bottom: 15px;
  display: flex;
  flex-direction: column;
}

form label {
  margin-bottom: 6px;
  font-weight: 600;
  color: #444;
}

form input[type="text"],
form textarea,
form input[type="datetime-local"],
form input[type="file"] {
  padding: 10px 12px;
  border-radius: 8px;
  border: 1px solid #ddd;
  font-size: 14px;
  transition: all 0.3s ease;
}

form input:focus,
form textarea:focus {
  outline: none;
  border-color: #5a9bf6;
  box-shadow: 0 0 8px rgba(90, 155, 246, 0.3);
  background-color: #fff;
}

/* 文字錯誤提示 */
.text-danger {
  color: #e74c3c;
  font-size: 13px;
  margin-top: 4px;
}

/* 圖片預覽 */
.preview {
  margin-top: 10px;
  text-align: center;
}
.preview img {
  max-width: 100%;
  max-height: 180px;
  border-radius: 10px;
  border: 1px solid #ccc;
  object-fit: cover;
}

/* 操作按鈕 */
.modal-actions {
  display: flex;
  justify-content: flex-end;
  gap: 12px;
  margin-top: 18px;
}
.modal-actions button {
  padding: 10px 20px;
  border-radius: 25px;
  border: none;
  font-size: 14px;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.2s ease;
}
.modal-actions button[type="submit"] {
  background: linear-gradient(135deg, #6a11cb, #2575fc);
  color: #fff;
  box-shadow: 0 6px 15px rgba(37, 117, 252, 0.3);
}
.modal-actions button[type="submit"]:disabled {
  opacity: 0.6;
  cursor: not-allowed;
}
.modal-actions button[type="submit"]:hover:enabled {
  transform: translateY(-2px);
  box-shadow: 0 10px 20px rgba(37, 117, 252, 0.4);
}
.modal-actions button[type="button"] {
  background: #f0f0f0;
  color: #555;
}
.modal-actions button[type="button"]:hover {
  background: #e0e0e0;
}
.modal-backdrop {
  position: fixed;
  inset: 0;
  background: rgba(0, 0, 0, 0.35);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 1000;
}
.modal {
  width: min(720px, 92vw);
  max-height: 90vh;
  overflow: auto;
  background: #fff;
  border-radius: 12px;
  padding: 20px;
  box-shadow: 0 10px 30px rgba(0, 0, 0, 0.2);
}
.modal > form > div {
  margin-bottom: 12px;
}
.preview img {
  max-width: 100%;
  height: auto;
  border-radius: 8px;
}
.text-danger {
  color: #c0392b;
}
.modal-actions {
  display: flex;
  gap: 8px;
  justify-content: flex-end;
}

/* 動畫 */
@keyframes fadeIn {
  from {
    opacity: 0;
  }
  to {
    opacity: 1;
  }
}
@keyframes slideIn {
  from {
    transform: translateY(-20px);
    opacity: 0;
  }
  to {
    transform: translateY(0);
    opacity: 1;
  }
}
</style>
