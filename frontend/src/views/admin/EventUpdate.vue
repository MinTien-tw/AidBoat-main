<template>
  <div class="event-edit">
    <h2>編輯活動</h2>

    <div v-if="loading">載入中...</div>
    <div v-if="error" class="text-danger">{{ error }}</div>

    <form v-if="!loading && event" @submit.prevent="updateEvent">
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
        <input type="text" v-model="event.eventLocation" />
      </div>

      <div>
        <label>開始時間：</label>
        <input type="datetime-local" v-model="formattedStartDate" />
      </div>

      <div>
        <label>結束時間：</label>
        <input type="datetime-local" v-model="formattedEndDate" />
      </div>

      <div>
        <label>活動圖片：</label>
        <!-- 顯示原本圖片或新預覽圖片 -->
        <div v-if="previewUrl">
          <img :src="previewUrl" alt="活動圖片" style="max-width: 300px; margin-bottom: 10px;" />
        </div>
        <div v-else-if="event.eventImage">
          <img :src="`data:image/jpeg;base64,${event.eventImage}`" alt="活動圖片"
            style="max-width: 300px; margin-bottom: 10px;" />
        </div>
        <input type="file" @change="handleFileChange" />
      </div>

      <button type="submit">更新活動</button>
      <button @click.prevent="$router.push('/admin/list')">取消</button>
    </form>
  </div>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import axios from 'axios'

const route = useRoute()
const router = useRouter()

const event = ref(null)
const loading = ref(false)
const error = ref(null)
let file = ref(null)
const previewUrl = ref(null)

// 取得活動 ID
const eventId = route.params.id

// 將 ISO datetime 轉成 input 可用的格式 YYYY-MM-DDTHH:mm
const formatForInput = (isoStr) => {
  if (!isoStr) return ''
  const d = new Date(isoStr)
  const pad = (n) => String(n).padStart(2, '0')
  return `${d.getFullYear()}-${pad(d.getMonth() + 1)}-${pad(d.getDate())}T${pad(d.getHours())}:${pad(d.getMinutes())}`
}

// 轉回 ISO 字串
const parseFromInput = (val) => val ? new Date(val).toISOString() : null

const formattedStartDate = computed({
  get: () => event.value ? formatForInput(event.value.eventStartDate) : '',
  set: (val) => { if (event.value) event.value.eventStartDate = parseFromInput(val) }
})

const formattedEndDate = computed({
  get: () => event.value ? formatForInput(event.value.eventEndDate) : '',
  set: (val) => { if (event.value) event.value.eventEndDate = parseFromInput(val) }
})

// 載入單一活動資料
const fetchEvent = async () => {
  loading.value = true
  error.value = null
  try {
    const res = await axios.get(`http://localhost:8080/api/admin/event/get/${eventId}`)
    event.value = res.data
  } catch (err) {
    error.value = '取得活動資料失敗'
    console.error(err)
  } finally {
    loading.value = false
  }
}

// 處理檔案選取
const handleFileChange = (e) => {
  file.value = e.target.files[0]
  if (file.value) {
    previewUrl.value = URL.createObjectURL(file.value)
  }
}

// 更新活動
const updateEvent = async () => {
  const formData = new FormData()
  formData.append('eventTitle', event.value.eventTitle)
  formData.append('eventDescription', event.value.eventDescription)
  formData.append('eventLocation', event.value.eventLocation)
  formData.append('eventStartDate', event.value.eventStartDate)
  formData.append('eventEndDate', event.value.eventEndDate)
  if (file.value) formData.append('eventImage', file.value)

  try {
    await axios.put(`http://localhost:8080/api/admin/event/update/${eventId}`, formData, {
      headers: { 'Content-Type': 'multipart/form-data' }
    })
    alert('活動更新成功!')
    router.push('/admin/list')
  } catch (err) {
    error.value = '活動更新失敗'
    console.error(err)
  }
}

onMounted(fetchEvent)
</script>

<style scoped>
.event-edit {
  padding: 20px;
}

.event-edit label {
  display: block;
  margin-top: 10px;
}

.event-edit input,
.event-edit textarea {
  width: 100%;
  padding: 5px;
}

.text-danger {
  color: red;
  margin-bottom: 10px;
}
</style>
