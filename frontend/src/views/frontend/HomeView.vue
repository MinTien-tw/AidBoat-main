<template>
  <div class="home-container">
    <div class="content-overlay">
      <h1 class="home-title">歡迎來到 愛心方舟</h1>
      <p class="home-subtitle">因為一份愛，我們在這裡守望相助</p>
      <button class="test-btn" @click="scrollToElement('demand-anchor')">查看需求</button>
      <button class="test-btn" to="/donate">我要捐贈</button>
    </div>
  </div>
  <div id="demand-anchor"></div>
  <div class="demand-section">
    <Demand :isEmbedded="true" />
  </div>
  <div class="demand-section">
    <AboutPlatform />
  </div>
</template>

<script setup>
import Demand from './Demand.vue';
import AboutPlatform from '@/components/AboutPlatform.vue';

const scrollToElement = (elementId) => {
  const element = document.getElementById(elementId);
  if (element) {
    element.scrollIntoView({ behavior: 'smooth' });
  }
};
</script>

<style scoped>
.home-container {
  min-height: 100vh;
  background-image: url('@/assets/Cover Background.png');
  background-size: cover;
  background-position: center;
  background-repeat: no-repeat;
  position: relative;
  display: flex;
  align-items: center;
  justify-content: end;
  border-radius: 30px;
}

.home-container::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  pointer-events: none;
}

.content-overlay {
  backdrop-filter: blur(10px);
  padding: 60px 40px;
  border-radius: 30px;
  text-align: center;
  position: relative;
  z-index: 1;
  max-width: 600px;
  margin-right: 12%;
}

.home-title {
  font-size: 3rem;
  font-weight: 700;
  color: #2c3e50;
  margin-bottom: 20px;
  background: linear-gradient(135deg, #df4646 0%, #d779b9 100%);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
}

.home-subtitle {
  font-size: 1.3rem;
  color: #666;
  margin-bottom: 40px;
  font-weight: 500;
}

.test-btn {
  background: linear-gradient(135deg, #e24e53 0%, #f0abda 100%);
  color: white;
  border: none;
  padding: 15px 30px;
  border-radius: 25px;
  font-size: 1.1rem;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.3s ease;
  margin-right: 30px;
}

.test-btn:hover {
  transform: translateY(-3px);
  box-shadow: 0 10px 25px rgba(255, 154, 158, 0.4);
}

.api-result {
  background: rgba(248, 249, 250, 0.9);
  border: 2px solid rgba(222, 226, 230, 0.6);
  border-radius: 15px;
  padding: 20px;
  text-align: left;
  font-family: 'Courier New', monospace;
  font-size: 0.9rem;
  color: #495057;
  max-height: 300px;
  overflow-y: auto;
  backdrop-filter: blur(5px);
}

@media (max-width: 768px) {
  .content-overlay {
    padding: 40px 20px;
    margin: 0 15px;
  }
  
  .home-title {
    font-size: 2.2rem;
  }
  
  .home-subtitle {
    font-size: 1.1rem;
  }
  
  .test-btn {
    padding: 12px 25px;
    font-size: 1rem;
  }
}

@media (max-width: 480px) {
  .home-title {
    font-size: 1.8rem;
  }
  
  .home-subtitle {
    font-size: 1rem;
  }
  
  .content-overlay {
    padding: 30px 15px;
  }
}

.demand-section {
  padding-top: 20px;
}
</style>