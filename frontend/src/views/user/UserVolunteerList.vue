<template>
  <div class="volunteer-list-container">
    <h2>志工招募</h2>

    <div v-if="loading" class="loading">載入中...</div>
    <div v-else-if="volunteerEvents.length === 0" class="no-data">
      暫無志工招募
    </div>

    <ul v-else>
      <li v-for="vol in volunteerEvents" :key="vol.id" class="volunteer-item">
        <strong>{{ vol.title }}</strong>
        <span> | 地點：{{ vol.location }} </span>
        <span>
          | 時間：{{ formatDate(vol.startTime) }} ~
          {{ formatDate(vol.endTime) }}
        </span>
        <button
          v-if="!vol.isJoined"
          @click="joinVolunteer(vol)"
          class="join-btn"
        >
          立即報名
        </button>
        <button v-else @click="cancelVolunteer(vol)" class="cancel-btn">
          取消報名
        </button>
      </li>
    </ul>
  </div>
</template>

<script setup>
import { ref, onMounted } from "vue";
import api from "@/services/api.js";

const volunteerEvents = ref([]);
const loading = ref(false);

const fetchVolunteers = async () => {
  loading.value = true;
  try {
    const res = await api.get("/user/volunteer/list");
    volunteerEvents.value = Array.isArray(res.data) ? res.data : [];
  } catch (err) {
    console.error("取得志工活動失敗:", err);
  } finally {
    loading.value = false;
  }
};

const formatDate = (d) => {
  if (!d) return "N/A";
  const date = new Date(d);
  return `${date.getFullYear()}/${String(date.getMonth() + 1).padStart(
    2,
    "0"
  )}/${String(date.getDate()).padStart(2, "0")} ${String(
    date.getHours()
  ).padStart(2, "0")}:${String(date.getMinutes()).padStart(2, "0")}`;
};

const joinVolunteer = async (vol) => {
  try {
    await api.post("/user/volunteer/join", null, { params: { id: vol.id } });
    vol.isJoined = true;
  } catch (err) {
    console.error("報名志工失敗:", err);
  }
};

const cancelVolunteer = async (vol) => {
  try {
    await api.post("/user/volunteer/cancel", null, { params: { id: vol.id } });
    vol.isJoined = false;
  } catch (err) {
    console.error("取消志工失敗:", err);
  }
};

onMounted(fetchVolunteers);
</script>
