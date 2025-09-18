import { createApp } from "vue";
import { createPinia } from "pinia";
import piniaPluginPersistedstate from "pinia-plugin-persistedstate";
import App from "./App.vue";
import router from "./router";
import "@/assets/frontend-styles.css";
import "@fortawesome/fontawesome-free/css/all.css";

// reCAPTCHA v2：script 載完會呼叫這個 → 將等待中的渲染全部執行
window.__recaptchaReady = false;
window.__recaptchaQueue = [];
window.__recaptchaOnload = () => {
  window.__recaptchaReady = true;
  (window.__recaptchaQueue || []).forEach((fn) => {
    try {
      fn && fn();
    } catch (_) {}
  });
  window.__recaptchaQueue = [];
};

const pinia = createPinia();
pinia.use(piniaPluginPersistedstate);

const apiKey = import.meta.env.VITE_GOOGLE_MAPS_API_KEY;
if (apiKey) {
  const script = document.createElement("script");
  script.src = `https://maps.googleapis.com/maps/api/js?key=${apiKey}&libraries=places`;
  script.async = true;
  script.defer = true;
  document.head.appendChild(script);
} else {
  console.warn(
    "⚠️ Google Maps API key 未設定，請在 .env 設定 VITE_GOOGLE_MAPS_API_KEY"
  );
}

createApp(App).use(pinia).use(router).mount("#app");
