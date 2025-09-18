<template>
    <div class="data-cell">{{ donationItems.userAccount }}</div>
    <div v-if="donationItems.demandName" class="data-cell">{{ donationItems.demandName }}</div>
    <div class="data-cell">{{ donationItems.demandItem }}</div>
    <div class="data-cell">{{ donationItems.quantity }}</div>
    <div class="data-cell">{{ donationItems.unit }}</div>
    <div class="data-cell">
        <img v-if="donationItems.photo" :src="`data:${donationItems.photoType};base64,${donationItems.photo}`"
            alt="捐贈圖片" class="item-image" @click="showImage = true" />
        <div v-if="showImage" class="image-modal" @click="showImage = false">
            <div class="image-modal-content" @click.stop>
                <img :src="`data:${donationItems.photoType};base64,${donationItems.photo}`" alt="大圖預覽" />
                <button class="close-btn" @click="showImage = false">×</button>
            </div>
        </div>
    </div>
    <div v-if="!donationItems.review" class="data-cell">
        <input type="text" v-model="opinion" placeholder="請輸入審核意見" class="opinion-input" />
    </div>
    <div v-if="donationItems.review" class="data-cell">
        {{ donationItems.opinion }}
    </div>
    <div v-if="!donationItems.review" class="data-cell actions">
        <button class="action-btn approve-btn" @click="emits('reviewDonation', donationItems.id, 1, opinion)">
            <i class="fa-solid fa-check"></i>
        </button>
        <button class="action-btn reject-btn" @click="showConfirmModal = true">
            <i class="fa-solid fa-xmark"></i>
        </button>
    </div>
    <div v-if="donationItems.review" class="data-cell actions">
        {{ donationItems.review }}
    </div>

    <div v-if="showConfirmModal" class="image-modal" @click="showConfirmModal = false">
        <div class="image-modal-content" @click.stop>
            <p>確定要拒絕這筆捐贈嗎？</p>
            <div class="actions">
                <button class="action-btn approve-btn" @click="confirmReject">確認</button>
                <button class="action-btn reject-btn" @click="showConfirmModal = false">取消</button>
            </div>
        </div>
    </div>
</template>


<script setup>
import { ref } from 'vue';
const props = defineProps(["donationItems"]);
const emits = defineEmits(["reviewDonation"]);
const opinion = ref('');
const showImage = ref(false);

const showConfirmModal = ref(false);

const confirmReject = () => {
    emits("reviewDonation", props.donationItems.id, 2, opinion.value);
    showConfirmModal.value = false;
};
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

.approve-btn {
    background: #28a745;
}

.approve-btn:hover {
    background: #218838;
    transform: translateY(-2px);
    box-shadow: 0 4px 10px rgba(40, 167, 69, 0.4);
}

.reject-btn {
    background: #dc3545;
}

.reject-btn:hover {
    background: #c82333;
    transform: translateY(-2px);
    box-shadow: 0 4px 10px rgba(220, 53, 69, 0.4);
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
}

@media (max-width: 480px) {
    .data-cell {
        flex-direction: column;
        align-items: flex-start;
        padding: 8px 0;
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
</style>
