<template>
  <div class="level-info-tab">
    <h4 class="tab-title">等級說明</h4>
    <div v-if="levels && levels.length > 0" class="timeline-container">
      <div 
        v-for="level in sortedLevels" 
        :key="level.id" 
        class="timeline-item"
        :class="{ 
          'is-reached': userLevel && level.lv <= userLevel.lv,
          'is-current': userLevel && level.lv === userLevel.lv 
        }"
      >
        <!-- Marker: Use level icon for all items -->
        <img 
          :src="level.icon ? `data:${level.iconType};base64,${level.icon}` : noImage" 
          class="timeline-icon-marker"
          :alt="level.name"
        >

        <div class="timeline-content-card">
          <div class="level-item-header">
            <div class="level-item-name">Lv {{ level.lv }} - {{ level.name }}</div>
          </div>
          <div class="level-item-body">
            <p class="level-item-description">{{ level.content }}</p>
            <div class="level-item-requirement">
              <strong>達成條件：</strong> 審核數達到 {{ level.reviewCount }} 筆
            </div>
          </div>
        </div>
      </div>
    </div>
    <div v-else class="no-info">
      <p>暫無等級說明資料。</p>
    </div>
  </div>
</template>

<script setup>
import { computed } from 'vue';
import noImage from '@/assets/no_image_logo.png';

const props = defineProps({
  levels: {
    type: Array,
    required: true,
    default: () => []
  },
  userLevel: {
    type: Object,
    default: () => null
  }
});

// Sort levels by lv ascending
const sortedLevels = computed(() => {
  if (!props.levels) return [];
  return [...props.levels].sort((a, b) => a.lv - b.lv);
});
</script>

<style scoped>
.level-info-tab {
  padding: 10px;
}

.tab-title {
  font-weight: 600;
  margin-bottom: 25px;
  color: #343a40;
}

.timeline-container {
  position: relative;
  padding-left: 30px; 
}

/* The vertical line */
.timeline-container::before {
  content: '';
  position: absolute;
  left: 15px; /* Center of the icon marker */
  top: 15px;
  bottom: 15px;
  width: 4px;
  background-color: #e9ecef;
  border-radius: 2px;
}

.timeline-item {
  position: relative;
  padding-left: 25px;
  padding-bottom: 25px;
}

.timeline-item:last-child {
  padding-bottom: 0;
}

.timeline-icon-marker {
  position: absolute;
  left: 0px;
  top: 5px;
  width: 32px;
  height: 32px;
  border-radius: 50%;
  border: 3px solid #fff;
  box-shadow: 0 1px 3px rgba(0,0,0,0.1);
  object-fit: cover;
  z-index: 2;
  transition: all 0.3s ease;
  filter: grayscale(100%); /* Default to grayscale */
  opacity: 0.7;
}

.timeline-item.is-reached .timeline-icon-marker {
  filter: grayscale(0%);
  opacity: 1;
}

.timeline-item.is-current .timeline-icon-marker {
  transform: scale(1.3);
  border-color: #28a745;
  box-shadow: 0 2px 8px rgba(40, 167, 69, 0.4);
}

.timeline-content-card {
  background-color: #fff;
  border-radius: 8px;
  border: 1px solid #e9ecef;
  padding: 20px;
  transition: all 0.3s ease;
}

.timeline-item:not(.is-reached) .timeline-content-card {
  background-color: #f8f9fa;
}

.timeline-item.is-current .timeline-content-card {
  border-color: #28a745;
}

.level-item-header {
  display: flex;
  align-items: center;
  margin-bottom: 15px;
}

.level-item-name {
  font-size: 1.2rem;
  font-weight: bold;
  color: #495057;
}

.level-item-body p {
  margin-bottom: 10px;
  color: #6c757d;
}

.level-item-requirement {
  font-size: 0.9rem;
  color: #495057;
  background-color: #e9ecef;
  padding: 8px 12px;
  border-radius: 6px;
  display: inline-block;
}

.no-info {
  text-align: center;
  color: #6c757d;
  padding: 40px;
}
</style>
