<template>
  <div>
    <!-- Modal -->
    <div v-if="visible" class="modal-overlay">
      <div class="modal-content">
        <h3>
          {{ mode === "insert" ? "新增志工招募活動" : "編輯志工招募活動" }}
        </h3>
        <div class="modal-body">
          <div class="form-group">
            <label>活動標題</label>
            <input
              type="text"
              v-model="form.title"
              placeholder="請輸入活動標題"
            />
          </div>
          <div class="form-group">
            <label>招募詳情</label>
            <textarea
              v-model="form.description"
              placeholder="請輸入招募詳情"
            ></textarea>
          </div>
          <div class="form-group">
            <label>活動地點</label>
            <input
              type="text"
              v-model="form.location"
              placeholder="請輸入活動地點"
            />
          </div>
          <div class="form-group">
            <label>招募人數</label>
            <input
              type="number"
              v-model.number="form.recruitNumber"
              placeholder="請輸入招募人數"
            />
          </div>
          <div class="form-group">
            <label>開始時間</label>
            <input type="datetime-local" v-model="form.startTime" />
          </div>
          <div class="form-group">
            <label>結束時間</label>
            <input type="datetime-local" v-model="form.endTime" />
          </div>
        </div>
        <div class="modal-footer">
          <button class="cancel-btn" @click="closeModal">取消</button>
          <button class="submit-btn" @click="submitForm">
            {{ mode === "insert" ? "新增" : "更新" }}
          </button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import Swal from "sweetalert2";
import { ref, reactive } from "vue";
import axios from "@/services/api";

const props = defineProps({});
const emits = defineEmits(["insert", "update"]);

const visible = ref(false);
const mode = ref("insert"); // insert / edit
const form = reactive({
  id: null,
  title: "",
  description: "",
  location: "",
  recruitNumber: 0,
  startTime: "",
  endTime: "",
});

const openModal = (m, data = null) => {
  mode.value = m;
  if (m === "edit" && data) {
    form.id = data.id;
    form.title = data.title;
    form.description = data.description;
    form.location = data.location;
    form.recruitNumber = data.recruitNumber;
    form.startTime = data.startTime.slice(0, 16);
    form.endTime = data.endTime.slice(0, 16);
  } else {
    form.id = null;
    form.title = "";
    form.description = "";
    form.location = "";
    form.recruitNumber = 0;
    form.startTime = "";
    form.endTime = "";
  }
  visible.value = true;
};

const closeModal = () => {
  visible.value = false;
};

const submitForm = async () => {
  if (
    !form.title ||
    !form.location ||
    !form.recruitNumber ||
    !form.startTime ||
    !form.endTime
  ) {
    Swal.fire("錯誤", "請填寫所有欄位", "error");
    return;
  }

  try {
    const payload = {
      title: form.title,
      description: form.description,
      location: form.location,
      recruitNumber: form.recruitNumber,
      startTime: form.startTime + ":00",
      endTime: form.endTime + ":00",
    };

    if (mode.value === "insert") {
      const res = await axios.post(
        "/admin/volunteer-recruitments/add",
        payload
      );
      emits("insert", res.data);
      Swal.fire("成功", "志工活動已新增", "success");
    } else {
      await axios.put(
        `/admin/volunteer-recruitments/update/${form.id}`,
        payload
      );
      emits("update", { ...payload, id: form.id });
      Swal.fire("成功", "志工活動已更新", "success");
    }

    closeModal();
  } catch (err) {
    console.error(err);
    Swal.fire("錯誤", "操作失敗，請檢查後端日誌", "error");
  }
};

defineExpose({ openModal });
</script>

<style scoped>
.modal-overlay {
  position: fixed;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  background: rgba(0, 0, 0, 0.5);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 999;
}

.modal-content {
  background: #fff;
  padding: 25px;
  border-radius: 12px;
  width: 450px;
  box-shadow: 0 8px 20px rgba(0, 0, 0, 0.2);
}

.modal-content h3 {
  margin-bottom: 20px;
  font-size: 1.5rem;
  color: #333;
}

.modal-body .form-group {
  display: flex;
  flex-direction: column;
  margin-bottom: 15px;
}

.modal-body label {
  margin-bottom: 5px;
  font-weight: 500;
  color: #555;
}

.modal-body input,
.modal-body textarea {
  padding: 10px;
  border: 1px solid #ccc;
  border-radius: 6px;
  font-size: 0.95rem;
  transition: border-color 0.2s, box-shadow 0.2s;
}

.modal-body input:focus,
.modal-body textarea:focus {
  border-color: #4e9af1;
  box-shadow: 0 0 5px rgba(78, 154, 241, 0.5);
  outline: none;
}

.modal-body textarea {
  resize: vertical;
  min-height: 80px;
}

.modal-footer {
  display: flex;
  justify-content: flex-end;
  margin-top: 15px;
}

.modal-footer button {
  padding: 8px 18px;
  border: none;
  border-radius: 6px;
  cursor: pointer;
  font-size: 0.95rem;
  transition: background-color 0.2s;
}

.cancel-btn {
  background-color: #e0e0e0;
  color: #555;
  margin-right: 10px;
}

.cancel-btn:hover {
  background-color: #d5d5d5;
}

.submit-btn {
  background-color: #4e9af1;
  color: #fff;
}

.submit-btn:hover {
  background-color: #3a7ed0;
}
</style>
