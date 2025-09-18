<template>
  <teleport to="body">
    <div v-if="show" class="modal-overlay">
      <transition name="slide-fade">
        <div class="modal-content">
          <h3 class="modal-title">{{ title }}</h3>
          <p class="modal-description">
            您正在報名參加「{{ itemTitle }}」的{{ typeText }}。
          </p>
          <p class="modal-note">請確認資料，若無誤即可送出</p>

          <!-- 表單欄位 -->
          <div class="form-group" v-for="(label, key) in fields" :key="key">
            <label :for="key">{{ label }}</label>
            <input
              v-if="key !== 'note'"
              :id="key"
              v-model="formData[key]"
              :type="key === 'email' ? 'email' : 'text'"
              :placeholder="key === 'address' ? '可填寫居住地' : ''"
            />
            <textarea
              v-else
              :id="key"
              v-model="formData[key]"
              placeholder="有什麼想補充的嗎？"
            ></textarea>
          </div>

          <!-- reCAPTCHA v2 勾選框 -->
          <div class="form-group">
            <label>驗證：</label>
            <div ref="recaptchaBox" class="recaptcha-box"></div>
            <small v-if="recaptchaError" class="error-text">
              {{ recaptchaError }}
            </small>
          </div>

          <!-- 按鈕 -->
          <div class="button-group">
            <button class="btn btn-confirm" @click="confirmJoin">
              確認報名
            </button>
            <button class="btn btn-cancel" @click="close">取消</button>
          </div>
        </div>
      </transition>
    </div>
  </teleport>
</template>

<script setup>
import { ref, watch, computed, onBeforeUnmount, nextTick } from "vue";

const props = defineProps({
  show: Boolean,
  itemTitle: String,
  title: { type: String, default: "立即報名" },
  type: { type: String, default: "event" },
  userData: {
    type: Object,
    default: () => ({ name: "", email: "", phone: "", address: "" }),
  },
});
const emit = defineEmits(["update:show", "joined"]);

const formData = ref({ name: "", email: "", phone: "", address: "", note: "" });

/** ✅ 使用同一組 reCAPTCHA v2 Checkbox Site Key（與後台網域白名單一致） */
const SITE_KEY = import.meta.env.VITE_RECAPTCHA_SITE_KEY || "";

const recaptchaBox = ref(null);
const recaptchaWidgetId = ref(null);
const recaptchaToken = ref("");
const recaptchaError = ref("");

function doRender() {
  if (!recaptchaBox.value || !window.grecaptcha) return;

  const renderNow = () => {
    recaptchaError.value = "";
    recaptchaToken.value = "";

    if (recaptchaWidgetId.value !== null) {
      window.grecaptcha.reset(recaptchaWidgetId.value);
      return;
    }

    recaptchaWidgetId.value = window.grecaptcha.render(recaptchaBox.value, {
      sitekey: SITE_KEY,
      theme: "light",
      size: "normal",
      callback: (t) => {
        recaptchaToken.value = t;
        recaptchaError.value = "";
      },
      "expired-callback": () => {
        recaptchaToken.value = "";
        recaptchaError.value = "驗證已過期，請重新勾選";
      },
      "error-callback": () => {
        recaptchaToken.value = "";
        recaptchaError.value = "驗證發生錯誤，請稍後重試";
      },
    });
  };

  try {
    window.grecaptcha.ready(renderNow);
  } catch {
    setTimeout(() => {
      if (window.grecaptcha?.ready) window.grecaptcha.ready(renderNow);
    }, 150);
  }
}

async function renderRecaptchaSafely() {
  await nextTick();

  // 確保容器不會被擠到 0 高
  if (recaptchaBox.value) recaptchaBox.value.style.minHeight = "86px";

  // ✅ 不再依賴 window.__recaptchaReady
  let tries = 0;
  const tryRender = () => {
    // 只要 SDK 載入（有 window.grecaptcha），真正的時機交給 doRender 內的 grecaptcha.ready(...)
    if (window.grecaptcha) {
      doRender();
      return;
    }
    if (tries < 40) {
      // 最多等 ~6 秒
      tries++;
      setTimeout(tryRender, 150);
    } else {
      // 最後保險再試一次（少數環境 ready 也會直接可用）
      try {
        doRender();
      } catch (e) {}
    }
  };
  tryRender();
}

watch(
  () => props.show,
  async (val) => {
    if (val) {
      Object.assign(formData.value, props.userData || {}, { note: "" });
      document.body.style.overflow = "hidden";
      await renderRecaptchaSafely();
    } else {
      document.body.style.overflow = "";
      recaptchaToken.value = "";
      recaptchaError.value = "";
    }
  }
);

const typeText = computed(() =>
  props.type === "volunteer" ? "志工活動" : "公益活動"
);

function confirmJoin() {
  if (!formData.value.name || !formData.value.email || !formData.value.phone) {
    recaptchaError.value = "姓名、Email、電話為必填欄位";
    return;
  }
  const emailRegex = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;
  if (!emailRegex.test(formData.value.email)) {
    recaptchaError.value = "Email 格式不正確";
    return;
  }
  if (!recaptchaToken.value) {
    recaptchaError.value = "請先完成「我不是機器人」驗證";
    return;
  }
  emit("joined", { ...formData.value, recaptchaToken: recaptchaToken.value });
  emit("update:show", false);
}

function close() {
  emit("update:show", false);
}

onBeforeUnmount(() => {
  document.body.style.overflow = "";
});

/* ✅ 表單欄位定義（缺這段就會整排不渲染） */
const fields = {
  name: "姓名：",
  email: "Email：",
  phone: "電話：",
  address: "地址（選填）：",
  note: "備註：",
};
</script>

<style scoped>
/* --- Modal Overlay & Content --- */
.modal-overlay {
  position: fixed;
  inset: 0;
  background: rgba(0, 0, 0, 0.45);
  display: flex;
  justify-content: center;
  align-items: center;
  z-index: 9999;
}
.modal-content {
  background: #fff;
  padding: 28px 32px;
  border-radius: 16px;
  width: 420px;
  max-width: 95%;
  box-shadow: 0 12px 24px rgba(0, 0, 0, 0.3);
  transform: translateY(-30px);
  transition: all 0.3s ease;
  overflow: visible; /* 防止 iframe 被裁切 */
}

/* --- Title & Texts --- */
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
.modal-note {
  font-size: 14px;
  color: #888;
  margin-bottom: 16px;
  font-style: italic;
}

/* --- Form Elements --- */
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

/* --- Buttons --- */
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

/* --- Animation --- */
.slide-fade-enter-active,
.slide-fade-leave-active {
  transition: all 0.3s ease;
}
.slide-fade-enter-from,
.slide-fade-leave-to {
  opacity: 0;
  transform: translateY(-40px);
}

/* --- reCAPTCHA --- */
.recaptcha-box {
  min-height: 86px;
} /* 保留版位，避免被壓掉 */
.error-text {
  color: #d33;
  font-size: 12px;
}
</style>
