# 愛心方舟 - 前台統一樣式表使用說明

## 🚀 快速使用指南（組員必看）

### 📁 要引用的 CSS 檔案
```
frontend/src/assets/frontend-styles.css
```

### 💡 一句話說明
**組員只需要引入這一個 CSS 檔案，就能獲得所有前台頁面的統一樣式！**

### 🔧 引用方式（選擇一種即可）

#### 方式 1：在 main.js 中全局引入（推薦）
```javascript
// 在 frontend/src/main.js 中添加
import '@/assets/frontend-styles.css'
```
**優點**：一次引入，所有組件都能使用

#### 方式 2：在個別組件中引入
```javascript
// 在 Vue 組件的 <script setup> 中添加
import '@/assets/frontend-styles.css'
```
**適用**：只需要特定組件使用樣式時

#### 方式 3：在 HTML 中直接引入
```html
<!-- 在 index.html 中添加 -->
<link rel="stylesheet" href="/src/assets/frontend-styles.css">
```

---

## 📁 檔案位置
```
frontend/src/assets/frontend-styles.css
```

## 🎨 包含的樣式

### 全局樣式
- 基礎重置樣式
- 字體設定
- 背景色設定
- 通用工具類別

### 首頁樣式 (HomeView)
- `.home-container` - 首頁容器
- `.home-title` - 主標題
- `.home-subtitle` - 副標題
- `.test-btn` - 按鈕樣式

### 需求頁面樣式 (Demand) ✅ **已與原本完全一致**
- `.demand-page` - 需求頁面容器（包含原本的 SVG 背景）
- `.page-header` - 頁面標題區域
- `.search-filter-section` - 搜尋篩選區域
- `.demands-grid` - 需求卡片網格
- `.demand-card` - 需求卡片（包含原本的毛玻璃效果）
- `.demand-content` - 需求內容區域
- `.demand-items` - 物資需求列表
- `.progress-section` - 進度條區域
- `.demand-actions` - 操作按鈕
- `.pagination` - 分頁控制

**重要說明**：需求頁面的樣式已經與原本的 `views/frontend/Demand.vue` 完全一致，包括：
- 相同的背景圖片和漸層效果
- 相同的毛玻璃效果和透明度
- 相同的按鈕樣式和懸停效果
- 相同的響應式設計

### 捐贈頁面樣式 (OtherDonations)
- `.donations-view-container` - 捐贈頁面容器
- `.donation-table` - 捐贈表格
- `.photo-upload-label` - 圖片上傳標籤
- `.add-button`, `.submit-button` - 按鈕樣式

## 🛠️ 通用工具類別

### 文字對齊
```css
.text-center  /* 置中對齊 */
.text-left    /* 靠左對齊 */
.text-right   /* 靠右對齊 */
```

### 間距
```css
.mb-20  /* margin-bottom: 20px */
.mb-30  /* margin-bottom: 30px */
.mb-40  /* margin-bottom: 40px */

.mt-20  /* margin-top: 20px */
.mt-30  /* margin-top: 30px */
.mt-40  /* margin-top: 40px */

.p-20   /* padding: 20px */
.p-30   /* padding: 30px */
.p-40   /* padding: 40px */
```

### 圓角
```css
.rounded     /* border-radius: 8px */
.rounded-lg  /* border-radius: 15px */
.rounded-xl  /* border-radius: 20px */
```

### 陰影
```css
.shadow     /* 輕微陰影 */
.shadow-lg  /* 中等陰影 */
.shadow-xl  /* 重陰影 */
```

## 📱 響應式設計

樣式表已包含完整的響應式設計：
- **768px 以下**: 平板和手機橫向
- **480px 以下**: 手機直向

**注意**：需求頁面的響應式設計與原本的 Demand.vue 完全一致

## 🎯 設計特色

### 色彩系統
- **需求頁面主色調**：粉紅色漸層 (#ff9a9e → #fecfef) - 與原本一致
- **首頁主色調**：紅紫色漸層 (#df4646 → #d779b9)
- **輔助色**：綠色 (#4ecdc4)、紅色 (#ff6b6b)
- **背景色**：淺黃綠色 (#efffa9)

### 動畫效果
- 按鈕懸停效果
- 卡片懸停效果
- 載入動畫
- 心跳動畫

### 字體
- 主要字體：Microsoft JhengHei (微軟正黑體)
- 備用字體：PingFang TC、Helvetica Neue、Arial

## 🔧 自訂樣式

如果需要修改樣式，建議：

1. **直接修改 CSS 檔案**：適用於全局樣式變更
2. **在組件中使用 scoped 樣式**：適用於組件特定樣式
3. **使用 CSS 變數**：在 `:root` 中定義顏色變數

## 📋 注意事項

1. **圖片路徑**：確保 `@/assets/` 路徑正確
2. **字體檔案**：確保字體檔案存在
3. **瀏覽器相容性**：支援現代瀏覽器 (IE 11+)
4. **CSS 優先級**：使用 `!important` 時要謹慎
5. **需求頁面樣式**：已與原本 Demand.vue 完全一致，無需額外修改