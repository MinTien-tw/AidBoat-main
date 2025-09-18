<template>
    <div class="review-management">
        <section class="review-section">
            <div class="review-header">
                <h1>募資需求</h1>
                <p>審核所有捐贈物資</p>
                <div class="search-filters">
                    <div class="filter-group">
                        <div class="floating-label-container">
                            <select class="search-select" v-model="status" required>
                                <option value="募資">募資捐贈</option>
                                <option value="自主">自主捐贈</option>
                            </select>
                        </div>
                    </div>

                    <div class="filter-group">
                        <div class="floating-label-container">
                            <select class="search-select" v-model="review" required>
                                <option value=0>未審核</option>
                                <option value=1>已審核</option>
                            </select>
                        </div>
                    </div>
                </div>
            </div>
            <!-- 表格區塊 -->
            <div class="table-wrapper">
                <!-- 標題列 -->
                <div class="table-title-header" :class="status === '募資' ? 'fundraising-grid' : 'self-grid'">
                    <div class="title-cell">捐贈人</div>
                    <div v-if="status === '募資'" class="title-cell">需求標題</div>
                    <div class="title-cell">捐贈物品</div>
                    <div class="title-cell">數量</div>
                    <div class="title-cell">單位</div>
                    <div class="title-cell">圖片</div>
                    <div class="title-cell">審核意見</div>
                    <div class="title-cell">審核狀態</div>
                </div>

                <!-- 資料列 -->
                <div class="table-data-section">
                    <div v-for="donationItems in waitingReview" :key="donationItems.id" class="data-row"
                        :class="status === '募資' ? 'fundraising-grid' : 'self-grid'">
                        <WaitReview :donationItems="donationItems" @review-donation="reviewDonation" />
                    </div>

                    <!-- 無資料顯示 -->
                    <div v-if="waitingReview.length === 0" class="empty-data">
                        <div class="empty-message">
                            <i class="fas fa-inbox"></i>
                            <p>暫無資料</p>
                        </div>
                    </div>
                </div>
            </div>
        </section>
    </div>
</template>

<script setup>
import WaitReview from '@/components/distribution/WaitReview.vue';
import { onMounted, ref, watch } from 'vue';
import { findAllWaitingReview, updateReview, findAllOtherWaitingReview } from '@/services/demandDonation-api';
import Swal from 'sweetalert2';

const waitingReview = ref([]);
const reviewcheck = ref({});
const status = ref('募資');
const review = ref(0);

onMounted(() => {
    findReview();
});

watch(status, () => {
    findReview();
});

watch(review, () => {
    findReview();
});

async function findReview() {
    Swal.fire({
        title: '載入中...',
        didOpen: () => {
            Swal.showLoading();
        },
        allowOutsideClick: false,
    });
    if (status.value === "募資") {
        const response = await findAllWaitingReview(review.value);
        waitingReview.value = response;
    } else {
        const response = await findAllOtherWaitingReview(review.value);
        waitingReview.value = response;
    }
    setTimeout(() => {
        Swal.close();
    }, 500);
}

function reviewDonation(id, review, opinion) {
    reviewcheck.value = {
        id: id,
        reviewOpinion: opinion,
        reviewStatus: review,
        status: status.value
    };
    updateReview(reviewcheck.value).then(() => findReview());

}
</script>

<style scoped>
body {
    background: #f5f6fa;
    color: #2c3e50;
    line-height: 1.6;
}

.filter-group {
    min-width: 180px;
}

.search-filters {
    display: flex;
    gap: 15px;
    align-items: flex-end;
}

.floating-label-container {
    position: relative;
    width: 100%;
}

.review-management {
    padding: 25px;
    background: #f5f6fa;
    min-height: 100vh;
}

.review-section {
    margin-bottom: 40px;
}

/* 標題區 */
.review-header {
    margin-bottom: 20px;
    background: white;
    padding: 25px 30px;
    border-radius: 12px;
    box-shadow: 0 2px 10px rgba(0, 0, 0, 0.08);
}

.review-header h1 {
    font-size: 1.9rem;
    font-weight: 700;
    color: #2d3436;
    letter-spacing: 0.5px;
}

.review-header p {
    font-size: 15px;
    font-weight: 400;
    color: #636e72;
}

/* 表格外框 */
.table-wrapper {
    background: white;
    border-radius: 12px;
    box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08);
    overflow: hidden;
}

/* 表格標題 */
.table-title-header {
    background: #f1f3f5;
    border-bottom: 1px solid #dee2e6;
    font-weight: 600;
    color: #495057;
    padding: 12px 20px;
}

.fundraising-grid {
    display: grid;
    grid-template-columns: 1fr 1.2fr 1fr 0.6fr 0.6fr 1fr 1.5fr 1fr;
}

.self-grid {
    display: grid;
    grid-template-columns: 1fr 1.5fr 1fr 0.7fr 0.7fr 2fr 1fr;
}

.title-cell {
    display: flex;
    align-items: center;
    font-size: 14px;
}

/* 資料列 */
.table-data-section {
    display: flex;
    flex-direction: column;
}

.data-row {
    align-items: center;
    border-bottom: 1px solid #E6E6E6;
    transition: background-color 0.2s ease;
}

.data-row:hover {
    background: #f8f9fa;
}

/* 空資料提示 */
.empty-data {
    display: flex;
    justify-content: center;
    align-items: center;
    height: 200px;
    background: #fff;
}

.empty-message {
    text-align: center;
    color: #95a5a6;
}

.empty-message i {
    font-size: 50px;
    opacity: 0.6;
    margin-bottom: 12px;
}

.search-select {
    width: 100%;
    padding: 14px 20px 10px 20px;
    border: 2px solid #e1e8ed;
    border-radius: 8px;
    font-size: 14px;
    outline: none;
    transition: all 0.3s ease;
    background: white;
    box-sizing: border-box;
    font-family: inherit;
    appearance: none;
    background-image: url("data:image/svg+xml,%3csvg xmlns='http://www.w3.org/2000/svg' fill='none' viewBox='0 0 20 20'%3e%3cpath stroke='%236b7280' stroke-linecap='round' stroke-linejoin='round' stroke-width='1.5' d='m6 8 4 4 4-4'/%3e%3c/svg%3e");
    background-repeat: no-repeat;
    background-position: right 12px center;
    background-size: 16px;
    padding-right: 40px;
}

.search-select:focus {
    border-color: #667eea;
    box-shadow: 0 0 0 4px rgba(102, 126, 234, 0.1);
    transform: translateY(-2px);
}

.search-select:hover {
    border-color: #bdc3c7;
    background-color: #f8f9fa;
}

.search-select:focus+.floating-label,
.search-select:not([value=""])+.floating-label {
    top: -8px;
    font-size: 10px;
    color: #49454F;
    background: white;
    font-weight: 700;
    box-shadow: 0 0 0 3px white;
}

/* RWD */
@media (max-width: 768px) {
    .table-title-header {
        display: none;
        /* 小螢幕隱藏標題 */
    }

    .data-row {
        grid-template-columns: 1fr;
        padding: 15px;
        border: 1px solid #e9ecef;
        border-radius: 8px;
        margin: 10px 15px;
        box-shadow: 0 2px 6px rgba(0, 0, 0, 0.05);
    }

    .data-cell {
        padding: 8px 0;
        display: flex;
        flex-direction: column;
        align-items: flex-start;
    }

    .search-filters {
        flex-direction: column;
        gap: 12px;
    }

    .filter-group {
        min-width: 100%;
    }

    .search-select {
        padding: 12px 16px 8px 16px;
        font-size: 13px;
    }

    .search-select:focus+.floating-label,
    .search-select:not([value=""])+.floating-label {
        top: -6px;
        font-size: 9px;
    }
}

@media (max-width: 1200px) {
    .search-filters {
        justify-content: center;
    }

    .filter-group {
        min-width: 160px;
    }
}

@media (max-width: 480px) {
    .search-filters {
        gap: 10px;
    }

    .search-select {
        padding: 10px 14px 6px 14px;
        font-size: 12px;
    }

    .search-select:focus+.floating-label,
    .search-select:not([value=""])+.floating-label {
        top: -5px;
        font-size: 8px;
    }
}
</style>
