<template>
  <div>
    <h3>共{{ totalCount }}筆</h3>
    <div class="controls-wrapper">
      <div class="filter-buttons">
        <button @click="setFilter('all')" :class="{ active: filterStatus === 'all' }">全部</button>
        <button @click="setFilter('pending')" :class="{ active: filterStatus === 'pending' }">未審核</button>
        <button @click="setFilter('approved')" :class="{ active: filterStatus === 'approved' }">已審核</button>
      </div>
      <div class="date-filters">
        <label for="startDate">開始日期:</label>
        <input type="date" id="startDate" v-model="startDate">
        <label for="endDate">結束日期:</label>
        <input type="date" id="endDate" v-model="endDate">
        <button @click="clearDates">清除日期</button>
      </div>
    </div>
    <div v-if="error" class="error">{{ error }}</div>

    <!-- Table-based layout -->
    <div v-else-if="filteredDonations.length" class="table-container">
      <table class="donations-table">
        <thead>
          <tr>
            <th>提交時間（由近到遠）</th>
            <th>審核狀態</th>
            <th>操作</th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="donation in filteredDonations" :key="donation.id">
            <td>{{ donation.continentTime }}</td>
            <td>
              <div class="status-wrapper">
                <span :class="['status-badge', getStatusClass(donation.aggregatedStatus)]">
                  {{ donation.aggregatedStatus }}
                </span>
                <small class="status-note" v-if="donation.aggregatedStatus === '審核中'">預計 {{ donation.deteline }}
                  前完成審核。</small>
                <small class="status-note" v-else-if="donation.aggregatedStatus === '已完成'">已完成審核，請前往查看結果。</small>
              </div>
            </td>
            <td>
              <button @click="openModal(donation.id)" class="details-btn">查看詳情</button>
            </td>
          </tr>
        </tbody>
      </table>
    </div>

    <div v-else>
      沒有找到符合條件的捐贈紀錄。
    </div>

    <!-- Modal -->
    <Teleport to="body">
      <div v-if="isModalOpen" class="modal-overlay" @click.self="closeModal">
        <div class="modal-content">
          <div class="modal-header">
            <h4 class="text-center">捐贈詳情</h4>
            <button @click="closeModal" class="close-btn">×</button>
          </div>
          <div class="modal-body">
            <OtherDonationsList v-if="selectDonationId" :donationId="selectDonationId"
              @item-deleted="handleItemDeleted" />
          </div>
        </div>
      </div>
    </Teleport>
  </div>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue';
import { findDonationsByUserAndType } from '@/services/otherDonations-api.js';
import OtherDonationsList from './OtherDonationsList.vue';

const selectDonationId = ref(null);
const isModalOpen = ref(false);
const donations = ref([]);
const error = ref(null);
const totalCount = ref(0);
const filterStatus = ref('all'); // 'all', 'approved', 'pending'
const startDate = ref('');
const endDate = ref('');

const setFilter = (status) => {
  filterStatus.value = status;
};

const clearDates = () => {
  startDate.value = '';
  endDate.value = '';
};

const filteredDonations = computed(() => {
  let filtered = donations.value;

  // Status filter
  if (filterStatus.value === 'approved') {
    filtered = filtered.filter(d => d.aggregatedStatus === '已完成審核，請前往查看結果。');
  } else if (filterStatus.value === 'pending') {
    filtered = filtered.filter(d => d.aggregatedStatus === '審核中');
  }

  // Date filter
  if (startDate.value) {
    const start = new Date(startDate.value);
    start.setHours(0, 0, 0, 0);
    filtered = filtered.filter(d => {
      const itemDate = new Date(d.continentTime);
      return itemDate >= start;
    });
  }
  if (endDate.value) {
    const end = new Date(endDate.value);
    end.setHours(23, 59, 59, 999);
    filtered = filtered.filter(d => {
      const itemDate = new Date(d.continentTime);
      return itemDate <= end;
    });
  }

  return filtered;
});

const getStatusClass = (status) => {
  switch (status) {
    case '審核中':
      return 'status-pending';
    case '已完成':
      return 'status-approved';
    case '已拒絕':
    case '已取消':
      return 'status-rejected';
    default:
      return 'status-default';
  }
};

const openModal = (donationId) => {
  selectDonationId.value = donationId;
  isModalOpen.value = true;
};

const closeModal = () => {
  isModalOpen.value = false;
  selectDonationId.value = null;
};

const fetchDonations = async () => {
  error.value = null;
  try {
    const data = await findDonationsByUserAndType();
    if (data && data.list) {
      // Sort by submission time, newest first
      data.list.sort((a, b) => new Date(b.continentTime) - new Date(a.continentTime));
      donations.value = data.list;
      totalCount.value = data.totalCount;
    } else {
      donations.value = [];
      console.warn('API 回傳的格式不符預期。');
    }
  } catch (err) {
    console.error('Failed to fetch donations:', err);
    error.value = '無法載入捐贈紀錄。';
  }
};

const handleItemDeleted = (shouldCloseModal) => {
  fetchDonations();
  if (shouldCloseModal) {
    closeModal();
  }
};


onMounted(() => {
  fetchDonations();
});
</script>

<style scoped>
.controls-wrapper {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 1rem;
  flex-wrap: wrap;
  gap: 1rem;
}

.filter-buttons {
  display: flex;
  gap: 0.5rem;
}

.date-filters {
  display: flex;
  align-items: center;
  gap: 0.5rem;
}

.date-filters label {
  font-size: 0.9rem;
  color: #495057;
}

.date-filters input[type="date"] {
  padding: 0.4rem;
  border-radius: 5px;
  border: 1px solid #ccc;
}

.date-filters button {
  padding: 0.5rem 1rem;
  border: 1px solid #ccc;
  background-color: #f0f0f0;
  cursor: pointer;
  border-radius: 5px;
  transition: background-color 0.2s, color 0.2s;
}

.date-filters button:hover {
  background-color: #e0e0e0;
}

.filter-buttons button {
  margin-right: 0.5rem;
  padding: 0.5rem 1rem;
  border: 1px solid #ccc;
  background-color: #f0f0f0;
  cursor: pointer;
  border-radius: 5px;
  transition: background-color 0.2s, color 0.2s;
}

.filter-buttons button.active {
  background-color: #007bff;
  color: white;
  border-color: #007bff;
}

.error {
  color: red;
}

.table-container {
  margin-top: 1.5rem;
  background-color: #fff;
  border-radius: 12px;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.08);
  overflow: hidden;
  /* Ensures the child table respects the border radius */
}

.donations-table {
  width: 100%;
  border-collapse: collapse;
  text-align: left;
}

.donations-table th,
.donations-table td {
  padding: 1rem 1.25rem;
  vertical-align: middle;
}

.donations-table thead {
  background-color: #f8f9fa;
}

.donations-table th {
  font-weight: 600;
  font-size: 0.9rem;
  color: #495057;
  text-transform: uppercase;
  letter-spacing: 0.5px;
}

.donations-table tbody tr {
  border-bottom: 1px solid #e9ecef;
  transition: background-color 0.2s ease;
}

.donations-table tbody tr:last-child {
  border-bottom: none;
}

.donations-table tbody tr:hover {
  background-color: #f1f3f5;
}

.donations-table td {
  color: #495057;
}

.status-wrapper {
  position: relative;
  display: flex;
  flex-direction: column;
  align-items: flex-start;
}

.status-note {
  margin-top: 0.5rem;
  font-size: 0.85rem;
  color: #6c757d;
}

.status-badge {
  position: static;
  padding: 0.4em 0.8em;
  border-radius: 20px;
  font-size: 0.85rem;
  font-weight: 600;
  color: #fff;
  display: inline-block;
  text-align: center;
  min-width: 60px;
}

.status-pending {
  background-color: #ffc107;
  /* Amber */
  color: #212529;
}

.status-approved {
  background-color: #28a745;
  /* Green */
}

.status-rejected {
  background-color: #dc3545;
  /* Red */
}

.status-default {
  background-color: #6c757d;
  /* Gray */
}

.details-btn {
  background-color: transparent;
  color: #007bff;
  border: 1px solid #007bff;
  border-radius: 8px;
  padding: 0.5rem 1rem;
  cursor: pointer;
  font-size: 0.9rem;
  font-weight: 500;
  transition: all 0.2s ease;
}

.details-btn:hover {
  background-color: #007bff;
  color: white;
}

/* Modal Styles */
.modal-overlay {
  position: fixed;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  background-color: rgba(0, 0, 0, 0.6);
  z-index: 1000;
  display: flex;
  justify-content: center;
  align-items: center;
}

.modal-content {
  background-color: #fff;
  border-radius: 15px;
  box-shadow: 0 5px 20px rgba(0, 0, 0, 0.25);
  width: 90%;
  max-width: 900px;
  /* Adjust width as needed */
  max-height: 90vh;
  display: flex;
  flex-direction: column;
  overflow: hidden;
}

.modal-header {
  display: flex;
  justify-content: center;
  align-items: center;
  padding: 1rem 1.5rem;
  border-bottom: 1px solid #e0e0e0;
  position: relative;
}

.modal-header h4 {
  margin: 0;
  font-size: 1.2rem;
  font-weight: 600;
  color: #333;
}

.close-btn {
  background: transparent;
  border: none;
  font-size: 1.8rem;
  line-height: 1;
  cursor: pointer;
  color: #888;
  transition: color 0.2s ease;
  position: absolute;
  right: 1.5rem;
}

.close-btn:hover {
  color: #333;
}

.modal-body {
  padding: 1.5rem;
  overflow-y: auto;
  flex-grow: 1;
}
</style>
