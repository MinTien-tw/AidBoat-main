<template>
    <div class="other-donations-page">
        <div class="donor-info-card" v-if="donorInfo.fullname">
            <div class="donor-picture-section">
                <img v-if="donorInfo.picture" :src="`data:${donorInfo.pictureType};base64,${donorInfo.picture}`" class="donor-picture" alt="Donor Picture">
                <div v-else class="no-image-display donor-picture">
                    <span>無頭像</span>
                </div>
            </div>
            <h3>{{ donorInfo.fullname }}</h3>
            <p class="donor-detail-item" v-if="donorInfo.email"><strong>Email:</strong> {{ donorInfo.email }}</p>
            <p class="donor-detail-item" v-if="donorInfo.phone"><strong>電話:</strong> {{ donorInfo.phone }}</p>
            <p class="donor-detail-item" v-if="donorInfo.address"><strong>地址:</strong> {{ donorInfo.address }}</p>
            <p class="donor-detail-item" v-if="donorInfo.createdAt"><strong>加入時間:</strong> {{ new Date(donorInfo.createdAt).toLocaleString() }}</p>
        </div>

        <div class="donation-list-container">
            <div v-for="(item, index) in donationItems" :key="item.id" class="donation-card">
                <div class="card-content">
                    <div class="card-photo-section">
                        <img v-if="item.photo" :src="`data:${item.photoType};base64,${item.photo}`" class="photo-preview" alt="Donation Photo">
                        <div v-else class="no-image-display">
                            <span>無圖片</span>
                        </div>
                    </div>
                    <div class="card-details-section">
                        <h3>{{ item.otherItem }}</h3>
                        <p class="detail-item"><strong>數量</strong> {{ item.quantity }} {{ item.unit }}</p>
                        <p class="detail-item"><strong>狀態 </strong>  {{ formatReviewStatus(item.reviewStatus) }}
                            <!-- <span :class="['status-badge', getStatusClass(item.reviewStatus)]">
                                {{ formatReviewStatus(item.reviewStatus) }}
                            </span> -->
                        </p>
                        <p class="detail-item"><strong>審核意見</strong> {{ item.reviewOpinion || '-' }}</p>
                    </div>
                </div>
                <div class="card-actions" v-if="item.reviewStatus === 0">
                    <button @click="openUpdateModal(item)" class="action-btn edit-btn">編輯</button>
                    <button @click="deleteItem(item.id)" class="action-btn delete-btn">刪除</button>
                </div>
            </div>
            <div v-if="!donationItems.length" class="no-items">
                <p>沒有詳細的捐贈項目。</p>
            </div>
            <UpdateOtherDonations :update-data="selectedOtherDonation" :visible="isUpdateModalVisible" @close="closeModal"
                @save="handleUpate" />
        </div>
    </div>
</template>

<script setup>
import { defineProps, onMounted, watch, ref, defineEmits } from 'vue';
import { findOtherDonationsDetailsById, deleteOtherDonationsById, updateOtherDonationsById } from '@/services/otherDonations-api';
import UpdateOtherDonations from '@/components/Donations/UpdateOtherDonations.vue';
import Swal from 'sweetalert2';
import { jsx } from 'vue/jsx-runtime';

const props = defineProps({
    donationId: {
        type: Number,
        required: true
    }
})

const isUpdateModalVisible = ref(false);
const donationItems = ref([]);
const donorInfo = ref({}); // 新增 ref 來儲存捐贈者資訊
const error = ref(null);
const selectedOtherDonation = ref({}); // 存放正在update的資料
// 定義 'item-deleted' 事件，用於通知父元件
const emit = defineEmits(['item-deleted']);


const fetchDonationItems = async (id) => {
    if (!id) return;
    error.value = null;
    donationItems.value = [];
    donorInfo.value = {}; // 重置捐贈者資訊
    try {
        const response = await findOtherDonationsDetailsById(props.donationId);
        console.log("API Response:", response);

        if (response && response.userRoleResponseDTO) {
            const infoSource = response.userRoleResponseDTO;
            donorInfo.value = {
                address: infoSource.address,
                createdAt: infoSource.createdAt,
                email: infoSource.email,
                fullname: infoSource.fullname,
                phone: infoSource.phone,
                picture: infoSource.picture,
                pictureType: infoSource.pictureType,
            };
        }

        if (response && response.list) {
            donationItems.value = response.list;
        }

    } catch (err) {
        console.error('Failed to fetch donation items:', err);
        error.value = '載入失敗。';
    }
}

// 元件掛載時觸發
onMounted(() => {
    fetchDonationItems(props.donationId);

    console.log(props.donationId)
})

// 只要觀察到資料變化就會觸發
watch(() => props.donationId, (newId) => {
    fetchDonationItems(newId);
    console.log(newId);
})


// format狀態
const formatReviewStatus = (status) => {
    switch (status) {
        case 0:
            return '未審核'
        case 1:
            return '通過'
        case 2:
            return '未通過'
    }
}

// const getStatusClass = (status) => {
//   switch (status) {
//     case 0: return 'status-pending';
//     case 1: return 'status-approved';
//     case 2: return 'status-rejected';
//     default: return 'status-default';
//   }
// };

function openCreateModal() {
    selectedOtherDonation.value = {}; // 新增模式，傳入空物件
    isUpdateModalVisible.value = true;
}

function openUpdateModal(item) {
    selectedOtherDonation.value = { ...item }; // 編輯模式，傳入該筆活動的資料
    isUpdateModalVisible.value = true;
}


function closeModal() {
    isUpdateModalVisible.value = false;
}

// 更新資料
const handleUpate = async (payload) => {

    const response = await updateOtherDonationsById(payload.id, payload.formData);
    
    if (response.success) {
        Swal.fire({
            icon: 'success',
            title: '更新成功',
            showConfirmButton: false,
            timer: 1500
        });
        fetchDonationItems(props.donationId); // Refresh the list
    } else {
        Swal.fire({
            icon: 'error',
            title: '更新失敗',
            text: response.message || '發生未知錯誤',
            confirmButtonText: '確定'
        });
    }
}


// 刪除資料
const deleteItem = async (id) => {
    const initialResult = await Swal.fire({
        title: '確定要刪除嗎？',
        text: '此操作將無法復原！',
        icon: 'warning',
        showCancelButton: true,
        confirmButtonColor: '#3085d6',
        cancelButtonColor: '#d33',
        confirmButtonText: '確認',
        cancelButtonText: '取消'
    });

    if (!initialResult.isConfirmed) {
        return; // 點擊取消，停止執行
    };

    if (donationItems.value.length === 1 && initialResult.isConfirmed) {
        const lastItemResult = await Swal.fire({
            title: '這是最後一筆資料，確認刪除?',
            text: '刪除後須重建捐贈清單!',
            icon: 'warning',
            showCancelButton: true,
            confirmButtonColor: '#3085d6',
            cancelButtonColor: '#d33',
            confirmButtonText: '確認',
            cancelButtonText: '取消'
        });
        if (!lastItemResult.isConfirmed) {
            return; // 點擊取消，停止執行
        };
    }


    try {
        const response = await deleteOtherDonationsById(id);
        if (response.success) {
            Swal.fire({
                icon: 'success',
                title: '刪除成功',
                showConfirmButton: false,
                timer: 1500
            });
            await fetchDonationItems(props.donationId); // Refresh the list after deletion
            if (donationItems.value.length === 0) {
                emit('item-deleted', true); // Emit true to close modal
            } else {
                emit('item-deleted', false); // Emit false to keep modal open
            }        
        } else {
            Swal.fire({
                icon: 'error',
                title: '刪除失敗',
                text: response.message || '發生未知錯誤',
                confirmButtonText: '確定'
            });
        }
    } catch (err) {
        console.error('Failed to delete item:', err);
        Swal.fire({
            icon: 'error',
            title: '刪除失敗',
            text: '伺服器錯誤或網路問題',
            confirmButtonText: '確定'
        });
    }
}

</script>

<style scoped>
.other-donations-page {
    display: flex;
    gap: 20px;
    align-items: flex-start;
}

.donor-info-card {
    flex: 1;
    background: #fff;
    border-radius: 12px;
    box-shadow: 0 4px 15px rgba(0,0,0,0.07);
    border: 1px solid #e9ecef;
    padding: 20px;
    position: sticky;
    top: 20px;
}

.donor-picture-section {
    display: flex;
    justify-content: center;
    margin-bottom: 15px;
}

.donor-picture {
    width: 120px;
    height: 120px;
    object-fit: cover;
}

.donor-info-card .no-image-display {
    border: 1px dashed #ccc;
    display: flex;
    align-items: center;
    justify-content: center;
    color: #6c757d;
    background-color: #f8f9fa;
}

.donor-info-card h3 {
    text-align: center;
    margin: 0 0 15px 0;
    font-size: 1.4rem;
    color: #343a40;
}

.donor-detail-item {
    margin: 8px 0;
    color: #495057;
    font-size: 0.95rem;
    word-wrap: break-word;
}

.donor-detail-item strong {
    color: #007bff;
    margin-right: 8px;
}

.donation-list-container {
    flex: 1.5;
    display: flex;
    flex-direction: column;
    gap: 20px;
}

.donation-card {
    background: #fff;
    border-radius: 12px;
    box-shadow: 0 4px 15px rgba(0,0,0,0.07);
    border: 1px solid #e9ecef;
    padding: 20px;
    display: flex;
    flex-direction: column;
}

.card-content {
    display: flex;
    gap: 20px;
    flex-grow: 1;
}

.card-photo-section {
    flex-basis: 150px;
    flex-shrink: 0;
}

.photo-preview, .no-image-display {
    width: 100%;
    height: 150px;
    object-fit: cover;
}

.no-image-display {
    background-color: #f8f9fa;
    border: 1px dashed #ccc;
    display: flex;
    align-items: center;
    justify-content: center;
    color: #6c757d;
}

.card-details-section {
    flex-grow: 1;
    display: flex;
    flex-direction: column;
}

.card-details-section h3 {
    margin: 0 0 10px 0;
    font-size: 1.2rem;
    color: #343a40;
    text-align: center;
}

.detail-item {
    margin: 4px 0;
    color: #495057;
}

.detail-item strong {
    color: #007bff;
    margin-right: 8px;
}

.card-actions {
    margin-top: 15px;
    padding-top: 15px;
    border-top: 1px solid #e9ecef;
    display: flex;
    justify-content: flex-end;
    gap: 10px;
}

.action-btn {
    padding: 8px 16px;
    border: none;
    border-radius: 8px;
    cursor: pointer;
    font-size: 0.9rem;
    font-weight: 500;
    transition: all 0.2s ease;
}

.edit-btn {
    background-color: #007bff;
    color: white;
}

.edit-btn:hover {
    background-color: #0056b3;
}

.delete-btn {
    background-color: #dc3545;
    color: white;
}

.delete-btn:hover {
    background-color: #b02a37;
}

.no-items {
    text-align: center;
    padding: 40px;
    color: #6c757d;
}
</style>
