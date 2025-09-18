<template>

    <div class="demand-page" style="padding: 20px;">

        <div class="container">
            <h2>捐贈紀錄查詢</h2>
            <div class="tabs">
                <button @click="activeTab = 'fundraising'"
                    :class="{ active: activeTab === 'fundraising' }">募資捐贈</button>
                <button @click="activeTab = 'other'" :class="{ active: activeTab === 'other' }">自主捐贈</button>
            </div>
            <div class="tab-content">
                <div v-if="activeTab === 'fundraising'">
                    <DonationsListByType1 />
                </div>
                <div v-if="activeTab === 'other'">
                    <DonationsListByType2 />
                </div>
            </div>
        </div>
    </div>

</template>

<script setup>
import { ref } from 'vue';
import DonationsListByType1 from '../../components/Donations/DonationsListByType1.vue';
import DonationsListByType2 from '../../components/Donations/DonationsListByType2.vue';

const activeTab = ref('fundraising'); // 預設顯示第一個頁籤

</script>

<style scoped>
.container {
    max-width: 800px;
    margin: 2rem auto;
    padding: 1rem;
}

h2 {
    text-align: center;
    margin-bottom: 2rem;
    color: #333;
}

.tabs {
    display: flex;
    justify-content: center;
    border-bottom: 2px solid #eee;
}

.tabs button {
    padding: 10px 20px;
    cursor: pointer;
    border: none;
    background-color: transparent;
    font-size: 1rem;
    color: #666;
    margin: 0 10px;
    border-bottom: 3px solid transparent;
    transition: color 0.3s ease, border-color 0.3s ease;
}

.tabs button:hover {
    color: #007bff;
}

.tabs button.active {
    color: #007bff;
    border-bottom-color: #007bff;
    font-weight: bold;
}

.tab-content {
    padding: 20px;
    margin-top: -2px;
    /* Align with the tabs border */
}
</style>