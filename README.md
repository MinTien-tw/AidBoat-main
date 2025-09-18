# AidLink 物資管理系統

這是一個使用 Spring Boot 後端和 Vue.js 前端的物資管理系統，採用前後端分離架構。

## 專案結構

```
AidLink/
├── src/                    # Spring Boot 後端
│   ├── main/java/         # Java 源碼
│   │   └── com/example/AidLink/
│   │       ├── controller/        # 控制器層
│   │       │   ├── admin/         # 後台管理控制器
│   │       │   │   └── ItemsController.java    # 物資品項管理 API
│   │       │   └── frontend/      # 前台控制器
│   │       ├── service/           # 業務邏輯層
│   │       │   ├── ItemsService.java           # 物資品項服務
│   │       │   ├── ItemCategoriesService.java # 分類服務
│   │       │   └── UsersService.java          # 用戶服務
│   │       ├── repository/        # 資料存取層
│   │       │   ├── ItemsRepository.java       # 物資品項資料庫操作
│   │       │   ├── ItemCategoriesRepository.java # 分類資料庫操作
│   │       │   └── UsersRepository.java       # 用戶資料庫操作
│   │       ├── entity/            # 實體類別
│   │       │   ├── Items.java                 # 物資品項實體
│   │       │   ├── ItemCategories.java        # 分類實體
│   │       │   └── Users.java                 # 用戶實體
│   │       └── config/            # 配置類別
│   │           └── WebConfig.java             # Web 配置（攔截器設定）
│   ├── main/resources/    # 配置檔案
│   │   ├── application.properties # 資料庫連線設定
│   │   └── templates/     # Thymeleaf 模板（如果使用）
│   └── test/              # 測試檔案
├── frontend/              # Vue.js 前端
│   ├── src/               # Vue 源碼
│   │   ├── components/    # Vue 元件
│   │   │   └── AdminLayout.vue    # 後台佈局元件
│   │   ├── views/         # Vue 頁面
│   │   │   ├── HomeView.vue       # 首頁
│   │   │   └── admin/             # 後台頁面
│   │   │       └── ItemsList.vue  # 物資品項列表頁
│   │   ├── router/        # 路由配置
│   │   │   └── index.js           # 路由設定
│   │   ├── App.vue        # 主應用元件
│   │   └── main.js        # 應用入口
│   ├── package.json       # Node.js 依賴
│   ├── vite.config.js     # Vite 配置（包含 API 代理設定）
│   └── index.html         # HTML 入口檔案
├── pom.xml                # Maven 配置
└── README.md              # 專案說明
```


### 前端資料結構

#### 路由結構
- `/` - 首頁
- `/admin` - 後台管理 (需要驗證)
- `/admin/items` - 物資品項管理

#### 主要元件
- **AdminLayout.vue**: 後台佈局元件，包含側邊欄和頂部導航
- **ItemsList.vue**: 物資品項列表頁，顯示物資清單和操作按鈕

#### 狀態管理
- 使用 Vue 3 Composition API 管理元件狀態
- 透過 `ref()` 和 `reactive()` 管理響應式資料
- 使用 `fetch()` API 與後端進行資料交換

#### API 代理設定
在 `vite.config.js` 中設定代理，避免開發時的 CORS 問題：
```javascript
server: {
  proxy: {
    '/admin': {
      target: 'http://localhost:8080',
      changeOrigin: true
    }
  }
}
```

## 系統需求

- **Java**: 17 或以上版本
- **Node.js**: 18 或以上版本
- **Maven**: 3.6 或以上版本
- **資料庫**: MySQL 8.0 或以上版本

## 安裝步驟


### 1. 後端設定

#### 安裝 Java 依賴
```bash
# 在專案根目錄執行
./mvnw clean install
```

#### 設定資料庫
編輯 `src/main/resources/application.properties`，設定你的資料庫連線：

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/aidlink?useSSL=false&serverTimezone=UTC
spring.datasource.username=你的資料庫用戶名
spring.datasource.password=你的資料庫密碼
spring.datasource.driver-class-name=com.mysql.cj.jdbc.Driver
```

### 2. 前端設定

#### 安裝 Node.js 依賴
```bash
cd frontend
npm install
```

## 運行專案

### 1. 啟動後端

```bash
# 在專案根目錄執行
./mvnw spring-boot:run
```

後端將在 `http://localhost:8080` 運行

### 2. 啟動前端

```bash
# 新開一個終端，進入 frontend 目錄
cd frontend
npm run dev
```

前端將在 `http://localhost:5173` 運行

## API 文檔

啟動後端後，可以透過以下網址查看 API 文檔：
- Swagger UI: `http://localhost:8080/swagger-ui.html`


## 開發說明

### 後端開發
- 使用 Spring Boot 2.7+ 框架
- JPA 進行資料庫操作
- RESTful API 設計
- 使用 Swagger 進行 API 文檔管理

### 前端開發
- 使用 Vue 3 + Composition API
- Vite 作為建置工具
- Vue Router 進行路由管理
- 響應式設計，支援多種裝置

## JWT 認證系統架構

### 核心組件
- **JwtUtil.java** - JWT 工具類（生成、驗證、解析）
- **JwtInterceptor.java** - JWT 攔截器（API 權限驗證）
- **WebConfig.java** - 攔截器配置（路徑設定）
- **TokenBlacklistService.java** - 黑名單服務（登出管理）
## 問題

### 1. 若前端無法連接到後端
先確認後端是否已啟動，並檢查 `frontend/vite.config.js` 中的 proxy 設定。

### 2. 資料庫連線失敗
先檢查 `application.properties` 中的資料庫設定，確認資料庫服務是否運行。

### 3. 前端依賴安裝失敗
先確認 Node.js 版本，清除 npm cache：`npm cache clean --force`
