<template>
  <div class="style-example">
    <h1 class="page-title">樣式使用範例</h1>
    
    <!-- 首頁樣式範例 -->
    <section class="example-section">
      <h2>首頁樣式</h2>
      <div class="home-container" style="height: 300px; margin: 20px 0;">
        <div class="content-overlay">
          <h1 class="home-title">歡迎來到 愛心方舟</h1>
          <p class="home-subtitle">因為一份愛，我們在這裡守望相助</p>
          <button class="test-btn">查看需求</button>
          <button class="test-btn">我要捐贈</button>
        </div>
      </div>
    </section>

    <!-- 需求頁面樣式範例 -->
    <section class="example-section">
      <h2>需求頁面樣式</h2>
      <div class="demand-page" style="min-height: auto;">
        <div class="page-header" style="padding: 40px 0;">
          <div class="container">
            <h1 class="page-title">
              <span class="heart-icon">💝</span>
              愛心募資需求
            </h1>
            <p class="page-subtitle">讓我們一起幫助需要幫助的人</p>
          </div>
        </div>
        
        <div class="search-filter-section">
          <div class="container">
            <div class="search-box">
              <div class="search-input-wrapper">
                <i class="search-icon">🔍</i>
                <input type="text" placeholder="搜尋需求..." class="search-input">
              </div>
              <button class="search-btn">搜尋</button>
            </div>
            
            <div class="category-filters">
              <button class="category-btn active">🏠 居家用品</button>
              <button class="category-btn">👕 衣物</button>
              <button class="category-btn">📚 書籍</button>
            </div>
          </div>
        </div>
      </div>
    </section>

    <!-- 捐贈頁面樣式範例 -->
    <section class="example-section">
      <h2>捐贈頁面樣式</h2>
      <div class="donations-view-container">
        <div class="table-container">
          <table class="donation-table">
            <thead>
              <tr>
                <th class="col-serial">序號</th>
                <th class="col-item">捐贈物品</th>
                <th class="col-photo">圖片</th>
                <th class="col-quantity">數量</th>
                <th class="col-unit">單位</th>
                <th class="col-action">操作</th>
              </tr>
            </thead>
            <tbody>
              <tr>
                <td class="col-serial">1</td>
                <td class="col-item">
                  <input type="text" placeholder="物品名稱" value="毛毯">
                </td>
                <td class="col-photo">
                  <label class="photo-upload-label">
                    <span>選擇圖片</span>
                  </label>
                </td>
                <td class="col-quantity">
                  <input type="number" value="5" min="1">
                </td>
                <td class="col-unit">
                  <input type="text" placeholder="例如: 個, 箱" value="條">
                </td>
                <td class="col-action">
                  <button class="remove-button" title="移除此項">
                    <svg xmlns="http://www.w3.org/2000/svg" width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                      <polyline points="3 6 5 6 21 6"></polyline>
                      <path d="M19 6v14a2 2 0 0 1-2 2H7a2 2 0 0 1-2-2V6m3 0V4a2 2 0 0 1 2-2h4a2 2 0 0 1 2 2v2"></path>
                      <line x1="10" y1="11" x2="10" y2="17"></line>
                      <line x1="14" y1="11" x2="14" y2="17"></line>
                    </svg>
                  </button>
                </td>
              </tr>
            </tbody>
          </table>
        </div>
        
        <div class="action-buttons-container">
          <button class="add-button">新增一筆捐贈</button>
          <button class="submit-button">送出所有捐贈</button>
        </div>
      </div>
    </section>

    <!-- 通用工具類別範例 -->
    <section class="example-section">
      <h2>通用工具類別</h2>
      <div class="utility-examples">
        <div class="text-center mb-20">
          <h3>文字對齊與間距</h3>
          <p>這是一個置中對齊的文字，下方有 20px 的間距</p>
        </div>
        
        <div class="text-left mb-30">
          <h3>靠左對齊</h3>
          <p>這是靠左對齊的文字，下方有 30px 的間距</p>
        </div>
        
        <div class="text-right mb-40">
          <h3>靠右對齊</h3>
          <p>這是靠右對齊的文字，下方有 40px 的間距</p>
        </div>
        
        <div class="p-20 rounded shadow">
          <h3>內距、圓角與陰影</h3>
          <p>這個區塊有 20px 的內距、圓角邊框和陰影效果</p>
        </div>
        
        <div class="p-30 rounded-lg shadow-lg mt-20">
          <h3>中等樣式</h3>
          <p>這個區塊有 30px 的內距、較大的圓角和中等陰影</p>
        </div>
        
        <div class="p-40 rounded-xl shadow-xl mt-30">
          <h3>大型樣式</h3>
          <p>這個區塊有 40px 的內距、最大的圓角和重陰影</p>
        </div>
      </div>
    </section>
  </div>
</template>

<script setup>
// 這個組件展示如何使用統一的前台樣式
</script>

<style scoped>
.style-example {
  max-width: 1200px;
  margin: 0 auto;
  padding: 40px 20px;
}

.example-section {
  margin-bottom: 60px;
  padding: 30px;
  background: white;
  border-radius: 15px;
  box-shadow: 0 5px 20px rgba(0, 0, 0, 0.1);
}

.example-section h2 {
  color: #333;
  margin-bottom: 30px;
  font-size: 1.8rem;
  font-weight: 600;
  border-bottom: 2px solid #667eea;
  padding-bottom: 10px;
}

.utility-examples > div {
  background: #f8f9fa;
  border: 1px solid #e1e8ed;
  margin-bottom: 20px;
}

.utility-examples h3 {
  color: #667eea;
  margin-bottom: 10px;
  font-size: 1.2rem;
}

.utility-examples p {
  color: #666;
  line-height: 1.6;
}
</style>
