<template>
        <div class="review-management">
                <!-- 標題區 -->
                <div class="review-header">
                        <h1>分發管理</h1>
                        <p>管理物資的分發狀態</p>

                        <!-- 篩選區 -->
                        <div class="search-filters">
                                <div class="filter-group">
                                        <select class="search-select" v-model="status" required>
                                                <option :value="0">尚未分發完畢</option>
                                                <option :value="1">已分發完畢</option>
                                        </select>
                                </div>
                        </div>
                </div>

                <!-- 表格區 -->
                <div class="table-wrapper">
                        <div class="table-title-header">
                                <div class="title-cell">需求標題</div>
                                <div class="title-cell">分發狀態</div>
                                <div class="title-cell">操作</div>
                        </div>

                        <div class="table-data-section">
                                <div class="data-row" v-for="demands in waitingDistribution" :key="demands.id">
                                        <WaitDistributionList :demands="demands"
                                                @toggle-expand="toggleExpand(demands.id)"
                                                @update-distribution="updateDistribution" @export-all-csv="exportAllCSV"
                                                :expanded="expandedRow === demands.id" />

                                        <!-- 展開區域 -->
                                        <transition name="fade">
                                                <div v-if="expandedRow === demands.id"
                                                        class="expand-details distribution-card">
                                                        <h4>分發紀錄</h4>
                                                        <DistributionList :demands="demands"
                                                                @update-distribution="updateDistribution" />
                                                        <h4 class="mt-3">意外紀錄</h4>
                                                        <AccidentList :demands="demands"
                                                                @update-distribution="updateDistribution" />
                                                </div>
                                        </transition>
                                </div>

                                <div v-if="waitingDistribution.length === 0" class="empty-data">
                                        <div class="empty-message">
                                                <i class="fas fa-inbox"></i>
                                                <p>暫無資料</p>
                                        </div>
                                </div>
                        </div>
                </div>
        </div>
</template>

<script setup>
import WaitDistributionList from '@/components/distribution/WaitDistributionList.vue'
import DistributionList from '@/components/distribution/DistributionList.vue'
import AccidentList from '@/components/distribution/AccidentList.vue'
import { computed, onMounted, ref } from 'vue'
import { findAccidentList, findAllWaitingDistribution, findDistributionList } from '@/services/demandDonation-api'
import Swal from 'sweetalert2'

const allDistribution = ref([])
const status = ref(0)
const expandedRow = ref(null)

onMounted(() => findDistribution())

function toggleExpand(id) {
        expandedRow.value = expandedRow.value === id ? null : id
}

function updateDistribution() {
        findDistribution()
}

async function findDistribution() {
        Swal.fire({
                title: '載入中...',
                didOpen: () => Swal.showLoading(),
                allowOutsideClick: false,
        })
        const response = await findAllWaitingDistribution()
        allDistribution.value = response
        setTimeout(() => Swal.close(), 500)
}

const waitingDistribution = computed(() => {
        if (status.value == 0 && allDistribution.value) {
                return allDistribution.value.filter(
                        (item) =>
                                item.distributionStatus === '尚未分發' ||
                                item.distributionStatus === '分發中'
                )
        } else if (status.value == 1 && allDistribution.value) {
                return allDistribution.value.filter(
                        (item) =>
                                item.distributionStatus === '分發完畢' ||
                                item.distributionStatus === '發生意外'
                )
        }
        return []
})

// 匯出所有展開的需求
async function exportAllCSV(id, name) {
        const distributionItems = await findDistributionList(id);
        const accidentItems = await findAccidentList(id);

        // CSV 標題
        const headers = ['類型', '物資名稱', '數量', '地點/狀態'];

        // 一般分發紀錄，加一欄類型
        const distRows = distributionItems.map(item => [
                '分發',
                item.item,
                item.quantity,
                item.destination
        ]);

        // 意外紀錄，加一欄類型
        const accRows = accidentItems.map(item => [
                '意外',
                item.item,
                item.quantity,
                item.accident
        ]);

        // 合併兩個資料集，中間可以加空白列
        const allRows = [...distRows, [], ...accRows];

        // 產生 CSV
        const csvContent = [headers, ...allRows].map(e => e.join(',')).join('\n');

        // 下載 CSV
        const blob = new Blob([csvContent], { type: 'text/csv;charset=utf-8;' });
        const link = document.createElement("a");
        link.href = URL.createObjectURL(blob);
        link.setAttribute("download", `distribution_${name}.csv`);
        link.click();
}


</script>

<style scoped>
.review-management {
        padding: 20px;
        background: #f5f6fa;
        min-height: 100vh;
}

.review-header {
        margin-bottom: 20px;
        background: #fff;
        padding: 25px 30px;
        border-radius: 12px;
        box-shadow: 0 2px 10px rgba(0, 0, 0, 0.08);
}

.review-header h1 {
        font-size: 1.9rem;
        font-weight: 700;
        color: #2d3436;
}

.review-header p {
        font-size: 15px;
        color: #636e72;
}

.search-filters {
        display: flex;
        gap: 15px;
        margin-top: 15px;
}

.search-select {
        width: 200px;
        padding: 10px 16px;
        border: 2px solid #e1e8ed;
        border-radius: 8px;
        font-size: 14px;
        appearance: none;
        background: #fff url("data:image/svg+xml,%3csvg xmlns='http://www.w3.org/2000/svg' fill='none' viewBox='0 0 20 20'%3e%3cpath stroke='%236b7280' stroke-linecap='round' stroke-linejoin='round' stroke-width='1.5' d='m6 8 4 4 4-4'/%3e%3c/svg%3e") no-repeat right 12px center/16px;
}

.table-wrapper {
        background: #fff;
        border-radius: 12px;
        box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08);
        overflow: hidden;
}

.table-title-header {
        display: grid;
        grid-template-columns: 1fr 1fr 1fr;
        background: #f1f3f5;
        border-bottom: 1px solid #dee2e6;
        font-weight: 600;
        color: #495057;
        padding: 12px 20px;
}

.data-row {
        display: grid;
        grid-template-columns: 1fr 1fr 1fr;
        transition: background 0.2s ease;
}

.data-row:hover {
        background: #f8f9fa;
}

.expand-details {
        grid-column: 1 / -1;
        padding: 15px 20px;
        background: #fafafa;
        border-top: 1px solid #e6e6e6;
        border-radius: 0 0 12px 12px;
}

.distribution-card h4 {
        font-size: 14px;
        font-weight: 600;
        color: #2c3e50;
        margin-bottom: 8px;
}

.fade-enter-active,
.fade-leave-active {
        transition: all 0.3s ease;
}

.fade-enter-from,
.fade-leave-to {
        opacity: 0;
        transform: translateY(-5px);
}

/* 空資料 */
.empty-data {
        display: flex;
        justify-content: center;
        align-items: center;
        height: 180px;
        background: #fff;
}

.empty-message {
        text-align: center;
        color: #95a5a6;
}

.empty-message i {
        font-size: 48px;
        margin-bottom: 10px;
}
</style>
