<template>
    <div class="demand-page" style="padding: 20px;">
        <!-- <h1>捐贈物品</h1> -->

        <div v-if="demand.id" class="demand-items-summary card">
            <h2>需求項目總覽</h2>
            <div class="progress-grid">
                <div v-for="item in demand.demandItems" :key="item.id" class="progress-item">
                    <div class="item-name">{{ item.itemName }}</div>
                    <div class="progress-bar">
                        <div class="progress" :style="{ width: (item.receivedQuantity / item.neededQuantity * 100) + '%' }">
                            <span v-if="(item.receivedQuantity / item.neededQuantity * 100) > 10">{{ Math.round((item.receivedQuantity / item.neededQuantity) * 100) }}%</span>
                        </div>
                    </div>
                    <div class="item-quantities">{{ item.receivedQuantity }} / {{ item.neededQuantity }} {{ item.unit }}</div>
                    <button @click="quickAddItem(item)" class="quick-add-btn" title="快速新增">+</button>
                </div>
            </div>
        </div>

        <div class="layout-container">
            <!-- Left Column: Demand Details -->
            <div v-if="demand.id" class="charity-details-container card">
                <h2>需求詳細資料</h2>
                <div class="details-content">
                    <div class="details-image">
                        <!-- 因DTO為其他組員製作，所以先暫時用這個方式讓瀏覽器容錯 -->
                        <img :src="`data:image/jpeg;base64,${demand.image}`"
                         alt="Charity Picture" v-if="demand.image">
                        <div v-else class="no-image">無圖片</div>
                    </div>
                    <div class="details-text">
                        <p><strong>機構名稱</strong> {{ demand.fullName }}</p>
                        <p><strong>需求標題</strong> {{ demand.title }}</p>
                        <p><strong>需求說明</strong> {{ demand.description }}</p>
                        <p><strong>地址</strong> {{ demand.address }}</p>
                        <p><strong>發布日期</strong> {{ formattedCreatedAt }}</p>
                        <p><strong>結束日期</strong> {{ formattedEndDate }}</p>
                        <p><strong>負責人</strong> {{ demand.person }}</p>
                        <p><strong>電話</strong> {{ demand.phone }}</p>
                    </div>
                </div>
            </div>

            <!-- Right Column: Donation Cards and Actions -->
            <div class="right-column" v-if="demand.id">
                <div class="donation-list-container">
                    <div v-for="(item, index) in donationList" :key="item.id" class="donation-card">
                        <div class="card-header">
                            <h3>項目 #{{ index + 1 }}</h3>
                            <button v-if="donationList.length > 1" @click="removeDonationItem(item.id)"
                                class="remove-button" title="移除此項">
                                <svg xmlns="http://www.w3.org/2000/svg" width="24" height="24" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><line x1="18" y1="6" x2="6" y2="18"></line><line x1="6" y1="6" x2="18" y2="18"></line></svg>
                            </button>
                        </div>
                        <div class="card-content">
                            <div class="card-photo-section">
                                <input type="file" :id="'photo-' + item.id" accept="image/*" @change="choosePhoto($event, item)" style="display: none;">
                                <label :for="'photo-' + item.id" class="photo-upload-label">
                                    <img v-if="item.previewUrl" :src="item.previewUrl" class="photo-preview">
                                    <span v-else>
                                        <svg xmlns="http://www.w3.org/2000/svg" width="48" height="48" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5" stroke-linecap="round" stroke-linejoin="round"><rect x="3" y="3" width="18" height="18" rx="2" ry="2"></rect><circle cx="8.5" cy="8.5" r="1.5"></circle><polyline points="21 15 16 10 5 21"></polyline></svg>
                                        <p>上傳圖片</p>
                                    </span>
                                </label>
                            </div>
                            <div class="card-details-section">
                                <div class="form-group">
                                    <label>捐贈物品</label>
                                    <select v-model="item.itemId" @change="updateItemUnit(item)" required>
                                        <option :value="null" disabled>請選擇一項物品</option>
                                        <option v-for="demandItemOption in demandItems" :key="demandItemOption.id" :value="demandItemOption.itemId">
                                            {{ demandItemOption.itemName }}
                                        </option>
                                    </select>
                                </div>
                                <div class="form-group-inline">
                                    <div class="form-group">
                                        <label>數量 <span class="remaining-quantity">(可捐贈: {{ getRemainingQuantity(item.itemId) }})</span></label>
                                        <input type="number" v-model.number="item.quantity"  :max="getRemainingQuantity(item.itemId)" min="1" required>
                                    </div>
                                    <div class="form-group">
                                        <label>單位</label>
                                        <input type="text" v-model="item.unit" placeholder="單位" readonly style="background-color: #e9ecef;">
                                    </div>
                                </div>
                            </div>
                        </div>
                    </div>
                </div>

                <div class="action-buttons-container">
                    <VueTurnstile
                    site-key="0x4AAAAAABy797mVQxG2sIkj"
                    v-model="turnstileToken"
                    theme="light"
                    size="normal"
                    @verify="onVerify"
                    @expire="onExpire"
                    @fail="onFail"
                    />
                    <button @click="addDonationItem()" class="add-button">新增項目</button>
                    <button type="submit" @click="submitForm" class="submit-button">提交捐贈</button>
                    <p v-if="errorMessage" class="error-message">{{ errorMessage }}</p>
                    <p v-if="successMessage" class="success-message">{{ successMessage }}</p>
                </div>
            </div>
        </div>
    </div>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue';
import { useRoute } from 'vue-router';
import Swal from 'sweetalert2';
import { addDistributionNew, getDemand } from '@/services/demandDonation-api';
import VueTurnstile from 'vue-turnstile';

const route = useRoute();
const demand = ref({});
const demandItems = ref([]);
const donationList = ref([
    { id: Date.now(), itemId: null, quantity: 1, unit: '', photoFile: null, previewUrl: null}
]);
// 接收驗證成功後的 Token
const turnstileToken = ref('');
const errorMessage = ref('');
const successMessage = ref('');

// --- Turnstile 事件處理 (可選，但建議加上方便除錯) ---
const onVerify = (token) => {
    console.log('Turnstile 驗證成功 Token:', token);
  // 主要是用來 log
};

const onExpire = () => {
    console.warn(' Turnstile Token 已過期，元件會自動重試。');
    turnstileToken.value = ''; // 清空過期的 Token
};

const onFail = (error) => {
    console.error(' Turnstile 驗證失敗:', error);
    errorMessage.value = `CAPTCHA 驗證載入失敗，請重新整理頁面。`;
     turnstileToken.value = '';
};

const formattedCreatedAt = computed(() => {
    if (demand.value && demand.value.start_date) {
        return new Date(demand.value.start_date).toISOString().split('T')[0];
    }
    return '';
});

const formattedEndDate = computed(() => {
    if (demand.value && demand.value.end_date) {
        return new Date(demand.value.end_date).toISOString().split('T')[0];
    }
    return '';
});

function getRemainingQuantity(itemId) {
    if (!itemId) return 0;
    const demandItem = demandItems.value.find(dItem => dItem.itemId === itemId);
    if (demandItem) {
        return demandItem.neededQuantity - demandItem.receivedQuantity;
    }
    return 0;
}

onMounted(() => {
    const demandId = route.params.demandId;
    findDemand(demandId);
});

async function findDemand(demandId) {
    try {
        const response = await getDemand(demandId);
        demand.value = response;
        demandItems.value = response.demandItems;
		console.log(demandItems.value);
		console.log('詳細資料',response);
        Swal.close();
    } catch (error) {
        console.error("Error fetching demand:", error);
        Swal.fire('錯誤', '無法載入需求詳細資料', 'error');
    }
}

function updateItemUnit(item) {
    const selectedDemandItem = demandItems.value.find(dItem => dItem.itemId === item.itemId);
    if (selectedDemandItem) {
        item.unit = selectedDemandItem.unit;
    }
}

function addDonationItem() {
    donationList.value.push({
        id: Date.now(),
        itemId: null,
        quantity: 1,
        unit: '',
        photoFile: null,
        previewUrl: null
    });
}

function quickAddItem(demandItem) {
    const firstDonationItem = donationList.value[0];

    if (donationList.value.length === 1 && firstDonationItem.itemId === null) {
        // If there is only one item and it's empty, replace it
        firstDonationItem.itemId = demandItem.itemId;
        updateItemUnit(firstDonationItem);
    } else {
        // Otherwise, add a new item
        addDonationItem();
        const newItem = donationList.value[donationList.value.length - 1];
        newItem.itemId = demandItem.itemId;
        updateItemUnit(newItem);
    }
}

function removeDonationItem(id) {
    donationList.value = donationList.value.filter(item => item.id !== id);
}

function choosePhoto(event, item) {
    const file = event.target.files[0];
    if (file) {
        item.photoFile = file;
        item.previewUrl = URL.createObjectURL(file);
    }
}

async function submitForm() {
    const formData = new FormData();
    const submissionRequest = donationList.value.map(item => {
        if (!item.itemId || !item.quantity) {
            Swal.fire("資料不完整", "請確保所有項目的物品都已選擇且數量大於0", "warning");
            return null;
        }
        if (item.photoFile) {
            formData.append('photos', item.photoFile);
        }
        return {
            demandId: demand.value.id,
            demandItemId: item.itemId,
            quantity: item.quantity,
            unit: item.unit,
        };
    });
    // 在提交前，檢查 Token 是否存在
        if (!turnstileToken.value) {
        errorMessage.value = '請等待 CAPTCHA 驗證完成。';
        return;
        }
    // 清空舊訊息
        errorMessage.value = '';
        successMessage.value = '';
        console.log('正在準備提交表單...');

    

    const filteredRequest = submissionRequest.filter(Boolean);
    if (filteredRequest.length !== donationList.value.length) {
        return; // Stop submission if any item was invalid
    }

    const finalPayload = {
        DonationsDetail: filteredRequest,
        'cf-turnstile-response': turnstileToken.value
    }

    

    const jsonString = JSON.stringify(finalPayload);
    const jsonBlob = new Blob([jsonString], { type: 'application/json' });
    formData.append('json', jsonBlob);
    


    try {
        const response = await addDistributionNew(formData);
        await Swal.fire({
            text: response.message || "提交成功！",
            icon: "success"
        });
        resetForm();
    } catch (error) {
        const errorMessage = error.response?.data?.message || "請檢查你的網路連線或稍後再試。";
        await Swal.fire({
            title: "捐贈提交失敗",
            text: errorMessage,
            icon: "error"
        });
        turnstileToken.value = ''; 
    }
}

function resetForm() {
    donationList.value = [{ id: Date.now(), itemId: null, quantity: 1, unit: '', photoFile: null, previewUrl: null }];
}
</script>

<style scoped>
.remaining-quantity {
    color: red;
    font-size: 12px;
    margin-left: 5px;
}

h1 {
    text-align: center;
    margin-bottom: 30px;
    color: #2c3e50;
    font-weight: 600;
}

.card {
    background: white;
    border-radius: 12px;
    box-shadow: 0 6px 20px rgba(0, 0, 0, 0.08);
    border: 1px solid #e9ecef;
    margin-bottom: 30px;
    padding: 20px;
}

.demand-items-summary h2 {
    text-align: center;
    margin-bottom: 20px;
    color: #2c3e50;
}

.progress-grid {
    display: flex;
    flex-wrap: wrap;
    gap: 20px;
}

.progress-item {
    flex: 0 1 calc(50% - 20px);
    display: flex;
    align-items: baseline;
    gap: 10px;
    background-color: #f8f9fa;
    padding: 10px;
    border-radius: 8px;
}

.item-name {
    flex: 1;
    font-weight: 500;
}

.progress-bar {
    flex: 1.5;
    height: 14px; /* Slightly taller */
    background-color: #e9ecef;
    border-radius: 11px;
    overflow: hidden;
    box-shadow: inset 0 1px 3px rgba(0,0,0,0.1);
    position: relative;
    top: 2px;
}

.progress {
    height: 100%;
    background: linear-gradient(45deg, #007bff, #0056b3); /* Gradient color */
    border-radius: 11px;
    transition: width 0.6s ease;
    display: flex;
    align-items: center;
    justify-content: center;
    color: white;
    font-size: 12px;
    font-weight: bold;
}

.item-quantities {
    flex: 0 0 100px; /* Do not grow, do not shrink, basis of 100px */
    text-align: right;
    font-variant-numeric: tabular-nums;
}

.quick-add-btn {
    background-color: #28a745;
    color: white;
    border: none;
    border-radius: 50%;
    width: 22px;
    height: 22px;
    font-size: 16px;
    line-height: 22px;
    text-align: center;
    cursor: pointer;
    transition: background-color 0.2s;
    padding: 0;
}

.quick-add-btn:hover {
    background-color: #218838;
}

.layout-container {
    display: flex;
    gap: 30px;
    align-items: flex-start;
}

.charity-details-container {
    flex: 1;
    max-width: 400px;
}

.right-column {
    flex: 2;
    display: flex;
    flex-direction: column;
}

.charity-details-container h2 {
    text-align: center;
    margin-bottom: 20px;
    color: #2c3e50;
}

.details-content {
    display: flex;
    flex-direction: column;
    align-items: center;
    gap: 15px;
}

.details-text {
    width: 100%;
}

.details-text p {
    background-color: #f8f9fa;
    padding: 8px;
    border-radius: 8px;
    margin: 0 0 8px 0;
    word-wrap: break-word;
    font-size: 14px;
}

.details-text strong {
    color: #007bff;
    margin-right: 8px;
}

.details-image {
    flex-shrink: 0;
    width: 200px;
    height: 200px;
    margin-bottom: 15px;
}

.details-image img {
    width: 100%;
    height: 100%;
    object-fit: cover;
    border-radius: 8px;
}

.no-image {
    width: 100%;
    height: 100%;
    background-color: #f8f9fa;
    border: 1px dashed #ccc;
    border-radius: 8px;
    display: flex;
    align-items: center;
    justify-content: center;
    color: #6c757d;
}

.donation-list-container {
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
    position: relative;
}

.card-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 15px;
    padding-bottom: 10px;
    border-bottom: 1px solid #e9ecef;
}

.card-header h3 {
    margin: 0;
    color: #343a40;
    font-size: 18px;
}

.card-content {
    display: flex;
    gap: 20px;
}

.card-photo-section {
    flex-basis: 200px;
    flex-shrink: 0;
}

.photo-upload-label {
    width: 100%;
    height: 200px;
    border: 2px dashed #ccc;
    border-radius: 8px;
    background-color: #f8f9fa;
    cursor: pointer;
    display: flex;
    flex-direction: column;
    align-items: center;
    justify-content: center;
    color: #6c757d;
    transition: all 0.2s;
}

.photo-upload-label:hover {
    background-color: #e9ecef;
    border-color: #007bff;
}

.photo-upload-label span p {
    margin: 5px 0 0 0;
    font-size: 14px;
}

.photo-preview {
    width: 100%;
    height: 100%;
    border-radius: 6px;
    object-fit: cover;
}

.card-details-section {
    flex-grow: 1;
    display: flex;
    flex-direction: column;
    gap: 15px;
}

.form-group {
    display: flex;
    flex-direction: column;
}

.form-group label {
    margin-bottom: 5px;
    font-weight: 500;
    color: #495057;
    font-size: 14px;
}

.form-group input, .form-group select {
    width: 100%;
    padding: 10px;
    border: 1px solid #ccc;
    border-radius: 8px;
    font-size: 16px;
    box-sizing: border-box;
}

.form-group-inline {
    display: flex;
    gap: 15px;
}

.form-group-inline .form-group {
    flex: 1;
}

.remove-button {
    background: none;
    border: none;
    color: #adb5bd;
    padding: 0;
    cursor: pointer;
    transition: color 0.2s;
}

.remove-button:hover {
    color: #dc3545;
}

.action-buttons-container {
    display: flex;
    justify-content: center;
    gap: 20px;
    margin-top: 30px;
}

button {
    padding: 12px 25px;
    border: none;
    border-radius: 8px;
    cursor: pointer;
    font-size: 16px;
    font-weight: 500;
    transition: all 0.3s ease;
}

.add-button {
    background-color: #28a745;
    color: white;
}

.add-button:hover {
    background-color: #218838;
    transform: translateY(-2px);
    box-shadow: 0 4px 10px rgba(40, 167, 69, 0.3);
}

.submit-button {
    background-color: #007bff;
    color: white;
}

.submit-button:hover {
    background-color: #0069d9;
    transform: translateY(-2px);
    box-shadow: 0 4px 10px rgba(0, 123, 255, 0.3);
}
</style>