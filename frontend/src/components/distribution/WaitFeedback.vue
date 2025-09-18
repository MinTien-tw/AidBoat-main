<template>
    <div class="data-cell">{{ donationItems.userAccount }}</div>
    <div class="data-cell">{{ donationItems.demandItem }}</div>
    <div class="data-cell">{{ donationItems.quantity }}</div>
    <div class="data-cell">{{ donationItems.unit }}</div>
    <div class="data-cell"> <img v-if="donationItems.photo"
            :src="`data:${donationItems.photoType}; base64, ${donationItems.photo}`" alt="捐贈圖片" class="item-image"
            @click="showImage = true" />
        <div v-if="showImage" class="image-modal" @click="showImage = false">
            <div class="image-modal-content" @click.stop> <img
                    :src="`data:${donationItems.photoType}; base64, ${donationItems.photo}`" alt="大圖預覽" /> <button
                    class="close-btn" @click="showImage = false">×</button> </div>
        </div>
    </div>
    <div class="data-cell">
        <div class="search-filters">
            <div class="filter-group">
                <div class="floating-label-container">
                    <select class="search-select" v-model="status" required>
                        <option value="分發完畢">分發完畢</option>
                        <option value="發生意外">發生意外</option>
                    </select>
                </div>
            </div>
        </div>
    </div>
    <div class="data-cell">
        <button v-if="status === '發生意外' && complete !== '已回饋'" class="add-btn accident" @click="openAddAccidentModal">
            <i class="fas fa-plus"></i>新增意外狀況
        </button>
        <button v-if="status === '分發完畢' && complete !== '已回饋'" class="add-btn feedback" @click="openAddFeedbackModal">
            <i class="fas fa-plus"></i>新增回饋
        </button>
        <button v-if="status === '分發完畢' && complete === '已回饋'" class="add-btn feedback" @click="openAddFeedbackModal">
            查看詳細
        </button>
        <button v-if="status === '發生意外' && complete === '已回饋'" class="add-btn accident" @click="openAddAccidentModal">
            查看詳細
        </button>
    </div>

    <FeedbackModal ref="feedbackModal" @insert="updateFeedback" :donationItems="donationItems" :complete="complete">
    </FeedbackModal>
    <AccidentModal ref="accidentModal" @insert="updateAccident" :donationItems="donationItems" :complete="complete">
    </AccidentModal>
</template>
<script setup>import { ref, watch } from 'vue';
import FeedbackModal from './FeedbackModal.vue';
import AccidentModal from './AccidentModal.vue';
const props = defineProps(["donationItems", "complete"]);
const emits = defineEmits(["changeDistribution"]);
const photoFile = ref(null);
const status = ref(props.donationItems.distributionStatus);
const accident = ref('');
const feedback = ref('');
const request = ref({});
const showImage = ref(false);
const feedbackModal = ref(null);
const accidentModal = ref(null);
const complete = ref(props.complete);
const donationItems = ref(props.donationItems);

watch(status, () => {
    changeStatus();
});

const openAddFeedbackModal = () => {
    if (feedbackModal.value && feedbackModal.value.openModal) {
        feedbackModal.value.openModal();
    }
};

const openAddAccidentModal = () => {
    if (accidentModal.value && accidentModal.value.openModal) {
        accidentModal.value.openModal();
    }
};

function updateFeedback(text, photo) {
    request.value.id = props.donationItems.id;
    request.value.status = status.value;
    request.value.accident = accident.value;
    request.value.feedback = text;
    emits("changeDistribution", request.value, photo);
}

function updateAccident(text) {
    request.value.id = props.donationItems.id;
    request.value.status = status.value;
    request.value.accident = text;
    request.value.feedback = feedback.value;
    emits("changeDistribution", request.value, photoFile.value);
}

function changeStatus() {
    request.value.id = props.donationItems.id;
    request.value.status = status.value;
    emits("changeDistribution", request.value, photoFile.value);
}

</script>
<style scoped>
/* 圖片縮圖 */
.item-image {
    width: 70px;
    height: 50px;
    border-radius: 10px;
    object-fit: cover;
    border: 1px solid #e2e6ea;
    background: #f8f9fa;
    transition: all 0.3s ease;
}

.item-image:hover {
    transform: scale(1.08);
    border-color: #667eea;
}

/* 審核意見輸入框 */
.opinion-input {
    width: 100%;
    padding: 8px 12px;
    border: 1px solid #dee2e6;
    border-radius: 8px;
    transition: all 0.3s ease;
    font-family: var(--font-family);
    font-size: 14px;
    font-weight: 400;
}

.opinion-input:focus {
    outline: none;
    border-color: #667eea;
    box-shadow: 0 0 6px rgba(102, 126, 234, 0.3);
}

/* 動作按鈕 */
.actions {
    display: flex;
    gap: 10px;
}

.action-btn {
    width: 36px;
    height: 36px;
    border: none;
    border-radius: 50%;
    cursor: pointer;
    display: flex;
    align-items: center;
    justify-content: center;
    font-size: 15px;
    transition: all 0.3s ease;
    color: white;
    font-family: var(--font-family);
}

.edit-btn {
    background: #343a40;
    /* 深灰色 */
}

.edit-btn:hover {
    background: #23272b;
    /* 更深灰色，hover 效果 */
    transform: translateY(-2px);
    box-shadow: 0 4px 10px rgba(52, 58, 64, 0.6);
}

/* 表格格子 */
.data-cell {
    padding: 14px 18px;
    vertical-align: middle;
    display: flex;
    align-items: center;
    font-size: 14px;
    font-weight: 400;
    color: #2d3436;
}

.search-filters {
    display: flex;
    gap: 15px;
    align-items: flex-end;
}

.filter-group {
    min-width: 180px;
}

.floating-label-container {
    position: relative;
    width: 100%;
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

/* 小螢幕 → 卡片式 */
@media (max-width: 768px) {
    .data-cell {
        padding: 10px 8px;
        font-size: 13px;
    }

    .action-btn {
        width: 32px;
        height: 32px;
        font-size: 13px;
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
    .data-cell {
        flex-direction: column;
        align-items: flex-start;
        padding: 8px 0;
    }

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

.image-modal {
    position: fixed;
    top: 0;
    left: 0;
    width: 100%;
    height: 100%;
    background: rgba(0, 0, 0, 0.7);
    display: flex;
    justify-content: center;
    align-items: center;
    z-index: 2000;
}

/* Modal 內容 */
.image-modal-content {
    position: relative;
    background: #fff;
    padding: 12px;
    border-radius: 10px;
    max-width: 90%;
    max-height: 90%;
    display: flex;
    justify-content: center;
    align-items: center;
}

.image-modal-content img {
    max-width: 100%;
    max-height: 80vh;
    border-radius: 8px;
    object-fit: contain;
}

/* 關閉按鈕 */
.close-btn {
    position: absolute;
    top: -10px;
    right: -10px;
    background: #dc3545;
    color: white;
    border: none;
    font-size: 20px;
    width: 32px;
    height: 32px;
    border-radius: 50%;
    cursor: pointer;
}

.close-btn:hover {
    background: #c82333;
}

input[type="text"],
textarea.feedback-textarea {
    width: 100%;
    padding: 10px 14px;
    border-radius: 10px;
    border: 1px solid #dee2e6;
    font-size: 14px;
    font-weight: 400;
    transition: all 0.3s ease;
    background: #f8f9fa;
    resize: vertical;
    /* textarea 可調整高度 */
}

input[type="text"]:focus,
textarea.feedback-textarea:focus {
    outline: none;
    border-color: #667eea;
    box-shadow: 0 0 6px rgba(102, 126, 234, 0.25);
}

/* 檔案上傳區 */
input[type="file"] {
    display: none;
    /* 隱藏原生 input */
}

label[for="photo"] {
    display: inline-block;
    cursor: pointer;
    border: 1px dashed #adb5bd;
    border-radius: 10px;
    padding: 8px;
    width: 80px;
    height: 60px;
    background: #f8f9fa;
    display: flex;
    justify-content: center;
    align-items: center;
    transition: all 0.3s ease;
}

label[for="photo"]:hover {
    border-color: #667eea;
    background: #e9ecef;
}

/* 預覽圖片 */
.preview-img {
    max-width: 100%;
    max-height: 100%;
    border-radius: 10px;
    object-fit: cover;
    box-shadow: 0 2px 6px rgba(0, 0, 0, 0.1);
}

.add-btn {
    padding: 10px 18px;
    border: none;
    border-radius: 12px;
    font-size: 14px;
    font-weight: 600;
    cursor: pointer;
    transition: all 0.3s ease;
    color: white;
    background: linear-gradient(135deg, #6a11cb 0%, #2575fc 100%);
    box-shadow: 0 3px 6px rgba(0, 0, 0, 0.15);
}

.add-btn:hover {
    transform: translateY(-2px);
    box-shadow: 0 5px 12px rgba(0, 0, 0, 0.25);
    opacity: 0.95;
}

.add-btn:active {
    transform: translateY(1px);
    box-shadow: 0 2px 6px rgba(0, 0, 0, 0.2);
}

.add-btn.feedback {
    background: linear-gradient(135deg, #11998e 0%, #38ef7d 100%);
}

.add-btn.accident {
    background: linear-gradient(135deg, #ff416c 0%, #ff4b2b 100%);
}
</style>
