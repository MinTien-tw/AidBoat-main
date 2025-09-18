<template>
  <!-- 新增根節點 div -->
  <div>
    <teleport to="body">
      <transition name="slide-fade">
        <div v-if="show" class="modal-overlay">
          <div class="modal-content">
            <h3 class="modal-title">{{ title }}</h3>
            <p class="modal-description">
              您正在報名成為「{{ itemTitle }}」的志工。
            </p>
            <p class="modal-note">請確認資料，若無誤即可送出</p>

            <div class="form-group">
              <label for="name">姓名：</label>
              <input id="name" v-model="formData.name" type="text" />
            </div>

            <div class="form-group">
              <label for="email">Email：</label>
              <input id="email" v-model="formData.email" type="email" />
            </div>

            <div class="form-group">
              <label for="phone">電話：</label>
              <input id="phone" v-model="formData.phone" type="text" />
            </div>

            <div class="form-group">
              <label for="address">地址（選填）：</label>
              <input
                id="address"
                v-model="formData.address"
                type="text"
                placeholder="可填寫居住地"
              />
            </div>

            <div class="form-group">
              <label for="skills">專長 / 備註：</label>
              <textarea
                id="skills"
                v-model="formData.skills"
                placeholder="請輸入您希望提供的技能或其他備註"
              ></textarea>
            </div>

            <div class="button-group">
              <button class="btn btn-confirm" @click="confirmJoin">
                確認報名
              </button>
              <button class="btn btn-cancel" @click="close">取消</button>
            </div>
          </div>
        </div>
      </transition>
    </teleport>
  </div>
</template>

<script setup>
import { ref, watch, defineProps, defineEmits, onBeforeUnmount } from "vue";

const props = defineProps({
  show: Boolean,
  itemTitle: String,
  userData: Object,
  title: { type: String, default: "立即報名志工" },
});

const emit = defineEmits(["update:show", "joinedVolunteer"]);

const formData = ref({
  name: "",
  email: "",
  phone: "",
  address: "",
  skills: "",
});

watch(
  () => props.show,
  (val) => {
    if (val) {
      formData.value = {
        name: props.userData?.name || "",
        email: props.userData?.email || "",
        phone: props.userData?.phone || "",
        address: props.userData?.address || "",
        skills: "",
      };
      document.body.style.overflow = "hidden";
    } else {
      document.body.style.overflow = "";
    }
  }
);

const confirmJoin = () => {
  if (!formData.value.name || !formData.value.email || !formData.value.phone) {
    alert("姓名、Email、電話為必填欄位，請確認後再送出");
    return;
  }
  emit("joinedVolunteer", { ...formData.value });
  close();
};

const close = () => emit("update:show", false);

onBeforeUnmount(() => {
  document.body.style.overflow = "";
});
</script>

<style scoped>
/* 遮罩 */
.modal-overlay {
  position: fixed;
  inset: 0;
  background: rgba(0, 0, 0, 0.45);
  display: flex;
  justify-content: center;
  align-items: center;
  z-index: 9999;
}

/* Modal 主體 */
.modal-content {
  background: #fff;
  padding: 28px 32px;
  border-radius: 16px;
  width: 420px;
  max-width: 95%;
  box-shadow: 0 12px 24px rgba(0, 0, 0, 0.3);
  transform: translateY(-30px);
  transition: all 0.3s ease;
}

/* 標題與描述 */
.modal-title {
  font-size: 22px;
  font-weight: 600;
  margin-bottom: 10px;
}
.modal-description {
  font-size: 15px;
  color: #555;
  margin-bottom: 18px;
}

/* 表單 */
.form-group {
  margin-bottom: 14px;
}
input,
textarea {
  width: 100%;
  padding: 10px 12px;
  border-radius: 8px;
  border: 1px solid #ccc;
  font-size: 14px;
  transition: all 0.2s;
}
input:focus,
textarea:focus {
  outline: none;
  border-color: #4caf50;
  box-shadow: 0 0 6px rgba(76, 175, 80, 0.3);
}

/* 按鈕 */
.button-group {
  display: flex;
  justify-content: flex-end;
  gap: 12px;
  margin-top: 10px;
}
.btn {
  padding: 9px 18px;
  border-radius: 8px;
  font-size: 14px;
  font-weight: 500;
  cursor: pointer;
  border: none;
  transition: all 0.2s ease;
}
.btn-confirm {
  background: linear-gradient(135deg, #4caf50, #43a047);
  color: #fff;
}
.btn-confirm:hover {
  background: linear-gradient(135deg, #43a047, #388e3c);
}
.btn-cancel {
  background: #e0e0e0;
}
.btn-cancel:hover {
  background: #d5d5d5;
}

/* 動畫 */
.slide-fade-enter-active {
  transition: all 0.3s ease;
}
.slide-fade-leave-active {
  transition: all 0.25s ease;
}
.slide-fade-enter-from {
  opacity: 0;
  transform: translateY(-40px);
}
.slide-fade-leave-to {
  opacity: 0;
  transform: translateY(-40px);
}
.modal-note {
  font-size: 14px;
  color: #888;
  margin-bottom: 16px;
  font-style: italic;
}
</style>
