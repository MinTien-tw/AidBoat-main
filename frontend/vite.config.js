import { defineConfig } from 'vite'
import vue from '@vitejs/plugin-vue'
import { resolve } from 'path'

export default defineConfig({
  plugins: [vue()],
  resolve: {
    alias: {
      '@': resolve(__dirname, 'src')
    }
  },
  server: {
    allowedHosts: ['www.aid.com.tw'],
    port: 5173, // 本地前端開發伺服器連接埠（網址 http://localhost:5173）
    proxy: {
      '/api': {
        target: 'http://localhost:8080', // 後端 Spring Boot
        changeOrigin: true,               // 將請求 Host 
        // rewrite： 將 /api 前綴移除，直接轉發到後端 /api/*
        rewrite: (path) => path.replace(/^\/api/, '')
      }
    }
  }
})