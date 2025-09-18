<template>
  <div class="demand-page" style="padding: 20px;">
    <div class="container">
      <!-- 主要標題區塊 -->
      <div class="hero-section text-center mb-5">
        <div class="hero-icon mb-3">
          <i class="fas fa-heart"></i>
        </div>
        <h1 class="hero-title">關於愛心方舟</h1>
        <p class="hero-subtitle">讓每一份愛心都能找到正確的方向</p>
      </div>

      <!-- 核心價值區塊 -->
      <div class="value-section mb-5">
        <div class="row">
          <div class="col-lg-8 mx-auto">
            <div class="value-card">
              <p class="value-text">
                我們相信，真正的愛心需要被看見、被追蹤、被珍惜。
                透過透明的物資流向追蹤，讓捐贈者安心，
                讓受助者得到最及時的幫助。
              </p>
            </div>
          </div>
        </div>
      </div>

      <!-- 透明化特色區塊 -->
      <div class="features-section mb-5">
        <h2 class="section-title text-center mb-4">物資流向全程透明</h2>
        <div class="row">
          <div class="col-md-3 mb-4">
            <div class="feature-card text-center">
              <div class="feature-icon mb-3">
                <i class="fas fa-heart"></i>
              </div>
              <h5>從捐贈開始追蹤</h5>
              <p>每一份愛心從捐贈那一刻開始，我們就全程追蹤</p>
            </div>
          </div>
          <div class="col-md-3 mb-4">
            <div class="feature-card text-center">
              <div class="feature-icon mb-3">
                <i class="fas fa-box"></i>
              </div>
              <h5>數量品質把關</h5>
              <p>物資數量與品質嚴格把關，確保每一份愛心都完整</p>
            </div>
          </div>
          <div class="col-md-3 mb-4">
            <div class="feature-card text-center">
              <div class="feature-icon mb-3">
                <i class="fas fa-truck"></i>
              </div>
              <h5>運送過程更新</h5>
              <p>運送過程即時更新，讓您隨時掌握愛心動向</p>
            </div>
          </div>
          <div class="col-md-3 mb-4">
            <div class="feature-card text-center">
              <div class="feature-icon mb-3">
                <i class="fas fa-hands-helping"></i>
              </div>
              <h5>準確送達手中</h5>
              <p>準確送達需要幫助的人手中，讓愛心發揮最大價值</p>
            </div>
          </div>
        </div>
      </div>

      <!-- 使命區塊 -->
      <div class="mission-section mb-5">
        <div class="row">
          <div class="col-lg-8 mx-auto">
            <div class="mission-card text-center">
              <h2 class="section-title mb-4">我們的使命</h2>
              <div class="mission-items">
                <div class="mission-item">
                  <i class="fas fa-map-marker-alt"></i>
                  <span>讓愛心不再迷路</span>
                </div>
                <div class="mission-item">
                  <i class="fas fa-gift"></i>
                  <span>讓捐贈更有意義</span>
                </div>
                <div class="mission-item">
                  <i class="fas fa-bullseye"></i>
                  <span>讓幫助更加精準</span>
                </div>
                <div class="mission-item">
                  <i class="fas fa-globe-asia"></i>
                  <span>讓世界更加溫暖</span>
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>

      <!-- 邀請區塊 -->
      <div class="invitation-section text-center">
        <div class="invitation-card">
          <h3 class="invitation-title mb-3">加入我們，一起為這個世界帶來更多溫暖</h3>
          <p class="invitation-text">
            每一份愛心，都值得被好好珍惜
          </p>
          <div class="invitation-buttons mt-4">
            <button class="btn btn-primary btn-lg me-3" @click="scrollToTop">
              <i class="fas fa-arrow-up me-2"></i>回到頂部
            </button>
            <button class="btn btn-outline-primary btn-lg" @click="learnMore">
              <i class="fas fa-info-circle me-2"></i>了解更多
            </button>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
export default {
  name: 'AboutPlatform',
  methods: {
    scrollToTop() {
      window.scrollTo({
        top: 0,
        behavior: 'smooth'
      })
    },
    learnMore() {
      // 可以導航到更詳細的頁面或顯示更多資訊
      this.$emit('show-more-info')
    }
  }
}
</script>

<style scoped>
.about-platform {
  padding: 60px 0;
  background: linear-gradient(135deg, #f8f9fa 0%, #e9ecef 100%);
  min-height: 100vh;
}

/* 主要標題區塊 */
.hero-section {
  padding: 40px 0;
}

.hero-icon {
  font-size: 4rem;
  color: #e74c3c;
  animation: heartbeat 2s infinite;
}

.hero-title {
  font-size: 2.5rem;
  font-weight: 700;
  color: #2c3e50;
  margin-bottom: 1rem;
  text-shadow: 2px 2px 4px rgba(0,0,0,0.1);
}

.hero-subtitle {
  font-size: 1.3rem;
  color: #7f8c8d;
  font-weight: 300;
}

/* 核心價值區塊 */
.value-card {
  background: white;
  padding: 30px;
  border-radius: 20px;
  box-shadow: 0 10px 30px rgba(0,0,0,0.1);
  border-left: 5px solid #e74c3c;
}

.value-text {
  font-size: 1.2rem;
  line-height: 1.8;
  color: #34495e;
  margin: 0;
  text-align: center;
}

/* 特色區塊 */
.section-title {
  color: #2c3e50;
  font-weight: 600;
  font-size: 2rem;
}

.feature-card {
  background: white;
  padding: 25px;
  border-radius: 15px;
  box-shadow: 0 8px 25px rgba(0,0,0,0.08);
  height: 100%;
  transition: transform 0.3s ease, box-shadow 0.3s ease;
}

.feature-card:hover {
  transform: translateY(-5px);
  box-shadow: 0 15px 35px rgba(0,0,0,0.15);
}

.feature-icon {
  font-size: 2.5rem;
  color: #e74c3c;
}

.feature-card h5 {
  color: #2c3e50;
  font-weight: 600;
  margin-bottom: 1rem;
}

.feature-card p {
  color: #7f8c8d;
  line-height: 1.6;
  margin: 0;
}

/* 使命區塊 */
.mission-card {
  background: white;
  padding: 40px;
  border-radius: 20px;
  box-shadow: 0 10px 30px rgba(0,0,0,0.1);
}

.mission-items {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(200px, 1fr));
  gap: 20px;
  margin-top: 30px;
}

.mission-item {
  display: flex;
  align-items: center;
  padding: 15px;
  background: #f8f9fa;
  border-radius: 10px;
  transition: background-color 0.3s ease;
}

.mission-item:hover {
  background: #e9ecef;
}

.mission-item i {
  font-size: 1.5rem;
  color: #e74c3c;
  margin-right: 15px;
  width: 30px;
  text-align: center;
}

.mission-item span {
  color: #2c3e50;
  font-weight: 500;
}

/* 邀請區塊 */
.invitation-card {
  background: white;
  padding: 40px;
  border-radius: 20px;
  box-shadow: 0 10px 30px rgba(0,0,0,0.1);
}

.invitation-title {
  color: #2c3e50;
  font-weight: 600;
}

.invitation-text {
  font-size: 1.1rem;
  color: #7f8c8d;
  margin-bottom: 0;
}

.invitation-buttons .btn {
  padding: 12px 25px;
  border-radius: 25px;
  font-weight: 500;
  transition: all 0.3s ease;
}

.btn-primary {
  background: #e74c3c;
  border-color: #e74c3c;
}

.btn-primary:hover {
  background: #c0392b;
  border-color: #c0392b;
  transform: translateY(-2px);
}

.btn-outline-primary {
  color: #e74c3c;
  border-color: #e74c3c;
}

.btn-outline-primary:hover {
  background: #e74c3c;
  border-color: #e74c3c;
  transform: translateY(-2px);
}

/* 動畫效果 */
@keyframes heartbeat {
  0% { transform: scale(1); }
  50% { transform: scale(1.1); }
  100% { transform: scale(1); }
}

/* 響應式設計 */
@media (max-width: 768px) {
  .hero-title {
    font-size: 2rem;
  }
  
  .hero-subtitle {
    font-size: 1.1rem;
  }
  
  .mission-items {
    grid-template-columns: 1fr;
  }
  
  .invitation-buttons .btn {
    display: block;
    width: 100%;
    margin-bottom: 10px;
  }
}
</style>
