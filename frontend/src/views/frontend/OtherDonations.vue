<template>
    <div class="demand-page" style="padding: 20px;">
        <h1>自主捐贈</h1>

        <!-- Charity Selection -->
        <div class="charity-selection-container card">
            <div class="select-wrapper">
                <label for="charity-select">捐贈機構：</label>
                <select id="charity-select" v-model="selectedCharityAccount" class="charity-select">
                    <option :value="null" disabled>{{ dropdownPlaceholder }}</option>
                    <option v-for="charity in filteredCharities" :key="charity.account" :value="charity.account">
                        {{ charity.fullname }}
                    </option>
                </select>
            </div>
            <div class="search-wrapper">
                <label for="charity-search"></label>
                <input id="charity-search" type="text" v-model="searchQuery" placeholder="或輸入名稱搜尋..." class="charity-search">
            </div>
            <button v-if="searchQuery || selectedCharityAccount" @click="clearSelection" class="clear-search-button">清除篩選</button>
        </div>

        <div class="layout-container">
            <!-- Left Column: Charity Details -->
            <div v-if="selectedCharity" class="charity-details-container card">
                <h2>機構詳細資料</h2>
                <div class="details-content">
                    <div class="details-image">
                        <!-- 因DTO為其他組員製作，所以先暫時用這個方式讓瀏覽器容錯 -->
                        <img :src="`data:image/jpeg;base64,${selectedCharity.picture}`" alt="Charity Picture" v-if="selectedCharity.picture">
                        <div v-else class="no-image">無圖片</div>
                    </div>
                    <div class="details-text">
                        <p><strong>名稱:</strong> {{ selectedCharity.fullname }}</p>
                        <p><strong>Email:</strong> {{ selectedCharity.email }}</p>
                        <p><strong>電話:</strong> {{ selectedCharity.phone }}</p>
                        <p><strong>地址:</strong> {{ selectedCharity.address }}</p>
                        <p><strong>加入日期:</strong> {{ formattedCreatedAt }}</p>
                    </div>
                </div>
            </div>

            <!-- Right Column: Donation Cards and Actions -->
            <div class="right-column" v-if="selectedCharity">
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
                                    <input type="text" v-model="item.otherItem" placeholder="物品名稱" required>
                                </div>
                                <div class="form-group-inline">
                                    <div class="form-group">
                                        <label>數量</label>
                                        <input type="number" v-model.number="item.quantity" placeholder="數量" min="1" required>
                                    </div>
                                    <div class="form-group">
                                        <label>單位</label>
                                        <input type="text" v-model="item.unit" placeholder="例如: 個, 箱" required>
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
                    <button @click="addDonationItem" class="add-button">新增項目</button>
                    <button type="submit" @click="submitForm" class="submit-button">提交捐贈</button>
                    <p v-if="errorMessage" class="error-message">{{ errorMessage }}</p>
                    <p v-if="successMessage" class="success-message">{{ successMessage }}</p>
                </div>
            </div>
        </div>
    </div>
</template>

<script setup>
import { onMounted, ref, computed, watch } from 'vue';
import Swal from 'sweetalert2';
import { submitFullDonation,findAllCharity } from '@/services/otherDonations-api';
import VueTurnstile from 'vue-turnstile';


const donationList = ref([
    { id: Date.now(), otherItem: '', quantity: 1, unit: '', photoFile: null, previewUrl: null }
]);

const charities = ref([]);
const selectedCharityAccount = ref(null);
const searchQuery = ref('');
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


const filteredCharities = computed(() => {
    if (!searchQuery.value) {
        return charities.value;
    }
    return charities.value.filter(charity => {
        if (typeof charity.fullname !== 'string') {
            return false;
        }
        return charity.fullname.toLowerCase().includes(searchQuery.value.toLowerCase());
    });
});

const selectedCharity = computed(() => {
    return charities.value.find(c => c.account == selectedCharityAccount.value);
});

const dropdownPlaceholder = computed(() => {
    if (searchQuery.value) {
        return ` ${filteredCharities.value.length} 筆符合條件的資料，下拉選單選擇`;
    }
    return '-- 請選擇 --';
});

const formattedCreatedAt = computed(() => {
    if (selectedCharity.value && selectedCharity.value.createdAt) {
        return new Date(selectedCharity.value.createdAt).toISOString().split('T')[0];
    }
    return '';
});

watch(filteredCharities, (newList) => {
    if (selectedCharityAccount.value && !newList.some(c => c.account === selectedCharityAccount.value)) {
        selectedCharityAccount.value = null;
    }
});

onMounted(() => {
    findCharity();
});

function clearSelection() {
    searchQuery.value = '';
    selectedCharityAccount.value = null;
}

async function findCharity(){
    try{
    const response = await findAllCharity();
    charities.value = response;
    console.log(response);

    
    }catch(error ) {
        console.error("Error fetching charities:", error);
    };
}



function addDonationItem() {
    donationList.value.push({
        id: Date.now(),
        otherItem: '',
        quantity: 1,
        unit: '',
        photoFile: null,
        previewUrl: null
    });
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
    if (!selectedCharityAccount.value) {
        Swal.fire({
            title: "請選擇捐贈機構",
            text: "在提交之前，您必須選擇一個捐贈的機構。",
            icon: "warning"
        });
        return;
    }
    // 在提交前，檢查 Token 是否存在
    if (!turnstileToken.value) {
    errorMessage.value = '請等待 CAPTCHA 驗證完成。';
    return;
    }
    // 清空舊訊息
    errorMessage.value = '';
    successMessage.value = '';
    console.log('正在準備提交表單...');

    const formData = new FormData();
    const submissionRequest = donationList.value.map(item => {
        if (item.photoFile) {
            formData.append('photos', item.photoFile);
        }
        return {
            otherItem: item.otherItem,
            quantity: item.quantity,
            unit: item.unit,
        };
    });
    console.log(submissionRequest);

    const filteredRequest = submissionRequest.filter(Boolean);

    const finalPayload = {
        charityAccount: selectedCharityAccount.value,
        DonationsItemDetail: filteredRequest,
        'cf-turnstile-response': turnstileToken.value
    
    }
    console.log(finalPayload);


    const jsonString = JSON.stringify(finalPayload);
    const jsonBlob = new Blob([jsonString], { type: 'application/json' });
    formData.append('json', jsonBlob);

    try {
        const response = await submitFullDonation(formData);
        await Swal.fire({
            text: response.message || "提交成功！",
            icon: "success"
        });
        successMessage.value = '後端驗證成功！登入完成！';
        console.log(response);
        resetForm();
    } catch (error) {
        errorMessage = error.response?.data?.message || "請檢查你的網路連線或稍後再試。";
        await Swal.fire({
            title: "捐贈提交失敗",
            text: errorMessage,
            icon: "error"
        });
        turnstileToken.value = ''; 
    }
}

function resetForm() {
    donationList.value = [{ id: Date.now(), otherItem: '', quantity: 1, unit: '', photoFile: null, previewUrl: null }];
    selectedCharityAccount.value = null;
    searchQuery.value = ''; // Also reset search query
}
</script>

<style scoped>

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

.charity-selection-container {
    display: flex;
    flex-direction: row;
    align-items: center;
    gap: 15px;
}

.search-wrapper, .select-wrapper {
    display: flex;
    align-items: center;
    gap: 10px;
    flex-grow: 1;
}

.search-wrapper label,
.select-wrapper label {
    white-space: nowrap;
    flex-shrink: 0;
}

.charity-search,
.charity-select {
    flex-grow: 1;
    width: auto;
    padding: 10px;
    border-radius: 8px;
    border: 1px solid #ccc;
    font-size: 16px;
}

.clear-search-button {
    padding: 10px 15px;
    background-color: #6c757d;
    color: white;
    border: none;
    border-radius: 8px;
    cursor: pointer;
    font-size: 16px;
    transition: background-color 0.2s;
    flex-shrink: 0;
}

.clear-search-button:hover {
    background-color: #5a6268;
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

/* New Card Styles */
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

.form-group input {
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

.error-message {
    color: red;
    margin-top: 10px;
}
.success-message {
    color: green;
    margin-top: 10px;
}
</style>