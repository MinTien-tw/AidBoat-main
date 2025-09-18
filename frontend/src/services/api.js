import axios from 'axios';

// 建立一個 axios 實例
const api = axios.create({
  baseURL: '/api', // 設定所有請求的基礎 URL
  headers: {
    'Content-Type': 'application/json'
  }
});

// 設定請求攔截器
api.interceptors.request.use(
  (config) => {
    // 從瀏覽器的儲存空間中取得 token
    const token = localStorage.getItem('jwt_token');

    // 如果 token 存在，就將它加入請求的 Authorization 標頭
    if (token) {
      config.headers['Authorization'] = `Bearer ${token}`;
    }

    return config;
  },
  (error) => {
    return Promise.reject(error);
  }
);

export default api;