<template>
    <div class="page-container">
        <h1 class="page-title">募資需求清單</h1>
        <div v-if="demands.length > 0" class="demands-grid">
            <div v-for="demand in demands" :key="demand.id" class="grid-item">
                <div class="demand-card">
                    <div class="card-content-wrapper">
                        <div class="card-image-container-floated">
                            <img :src="`data:${demand.imageType};base64,${demand.image}`" class="card-image"
                                alt="Demand Image" v-if="demand.image">
                            <img src="@/assets/no_image_logo.png" class="card-image" alt="Default Image" v-else>
                        </div>
                        <h5 class="card-title">{{ demand.title }}</h5>
                        <p class="card-description">{{ demand.description }}</p>
                        <div class="items-list">
                            <div v-for="item in demand.demandItems" :key="item.id" class="item-progress">
                                <div class="item-info">
                                    <span>{{ item.itemName }} ({{ item.unit }})</span>
                                    <span class="item-quantity">{{ item.receivedQuantity }} / {{ item.neededQuantity
                                    }}</span>
                                </div>
                                <div class="progress-bar-container">
                                    <div class="progress-bar-value"
                                        :style="{ width: (item.receivedQuantity / item.neededQuantity * 100) + '%' }">
                                    </div>
                                </div>
                            </div>
                        </div>
                    </div>
                    <div class="card-footer">
                        <p class="footer-period">
                            期間: {{ new Date(demand.start_date).toLocaleDateString() }} ~ {{ new
                                Date(demand.end_date).toLocaleDateString() }}
                        </p>

                        <router-link :to="{ name: 'DemandDonationNew', params: { demandId: demand.id } }"
                            class="action-button">
                            <span>前往支持</span>
                            <i class="fa-solid fa-hand-holding-heart"></i>
                        </router-link>
                    </div>
                </div>
            </div>
        </div>
        <div v-else class="no-demands-message">
            <p>目前沒有任何募資需求。</p>
        </div>
    </div>
</template>

<script setup>
import { getAllDemand } from '@/services/demandDonation-api';
import Swal from 'sweetalert2';
import { onMounted, ref } from 'vue';

const demands = ref([]);

onMounted(() => {
    findAllDemand();
})


async function findAllDemand() {
    Swal.fire({
        title: '載入中...',
        didOpen: () => {
            Swal.showLoading();
        },
        allowOutsideClick: false,
    });

    try {
        const response = await getAllDemand();
        demands.value = response;
        console.log(response);
    } catch (error) {
        console.error('Failed to fetch demands:', error);
        Swal.fire({
            icon: 'error',
            title: '錯誤',
            text: '無法載入募資需求清單',
        });
    } finally {
        Swal.close();
    }
}
</script>

<style scoped>
/* Page Layout */
.page-container {
    max-width: 1140px;
    margin-left: auto;
    margin-right: auto;
    padding-left: 15px;
    padding-right: 15px;
}

.page-title {
    margin-top: 1.5rem;
    margin-bottom: 1.5rem;
    font-size: 2.5rem;
}

/* Grid System */
.demands-grid {
    display: flex;
    flex-wrap: wrap;
    margin-left: -15px;
    margin-right: -15px;
}

.grid-item {
    width: 100%;
    padding-left: 15px;
    padding-right: 15px;
    margin-bottom: 1.5rem;
    display: flex;
}

@media (min-width: 768px) {
    .grid-item {
        flex: 0 0 50%;
        max-width: 50%;
    }
}

/* Card Styling */
.demand-card {
    width: 100%;
    background-color: #fff;
    border-radius: 0.75rem;
    box-shadow: 0 0.125rem 0.25rem rgba(0, 0, 0, 0.075);
    transition: transform 0.2s ease-in-out, box-shadow 0.2s ease-in-out;
    padding: 1rem;
    display: flex;
    flex-direction: column;
}

.card-content-wrapper {
    flex-grow: 1;
}

.card-content-wrapper::after {
    /* Clearfix for the float */
    content: "";
    display: table;
    clear: both;
}

.demand-card:hover {
    transform: translateY(-8px);
    box-shadow: 0 0.5rem 1rem rgba(0, 0, 0, 0.15);
}

/* Floated Image */
.card-image-container-floated {
    float: right;
    width: 40%;
    margin-left: 1rem;
    margin-bottom: 0.5rem;
}

.card-image {
    width: 100%;
    height: auto;
    aspect-ratio: 4 / 3;
    /* Rectangular 4:3 aspect ratio */
    object-fit: cover;
    border-radius: 0.5rem;
}

.card-title {
    font-weight: 700;
    font-size: 1.25rem;
    margin-bottom: 0.5rem;
}

.card-description {
    color: #6c757d;
    display: -webkit-box;
    -webkit-line-clamp: 2;
    -webkit-box-orient: vertical;
    overflow: hidden;
    text-overflow: ellipsis;
    min-height: 40px;
    margin-bottom: 1rem;
}

/* Items List & Progress Bar */
.items-list {
    margin-top: 1rem;
    max-height: 140px;
    overflow-y: auto;
    padding-right: 8px;
}

.item-progress {
    margin-bottom: 1rem;
}

.item-info {
    display: flex;
    justify-content: space-between;
    margin-bottom: 0.25rem;
}

.item-quantity {
    font-weight: 300;
}

.progress-bar-container {
    height: 8px;
    background-color: #e9ecef;
    border-radius: 0.25rem;
    overflow: hidden;
}

.progress-bar-value {
    height: 100%;
    background-color: #198754;
}

/* Card Footer */
.card-footer {
    padding-top: 1rem;
    border-top: 1px solid #efefef;
    margin-top: 1rem;
    display: flex;
    justify-content: space-between;
    align-items: center;
}

.footer-period {
    color: #6c757d;
    font-size: 0.875em;
    margin-bottom: 0;
}

/* Button */
.action-button {
    display: flex;
    align-items: center;
    justify-content: center;
    font-weight: 400;
    color: #A96A8D;
    background-color: #fff;
    border: 1px solid #F1C9D0;
    padding: 0.375rem 0.75rem;
    font-size: 1rem;
    line-height: 1.5;
    border-radius: 0.25rem;
    text-decoration: none;
    transition: all .15s ease-in-out;
    flex-shrink: 0;
}

.action-button:hover {
    background-color: #F1C9D0;
    color: #fff;
    border-color: #F1C9D0;
}

.heart-icon {
    width: 20px;
    height: 20px;
    fill: currentColor;
    margin-right: 8px;
}

/* Fallback Message */
.no-demands-message {
    text-align: center;
    margin-top: 3rem;
    color: #6c757d;
}

/* Custom Scrollbar */
.items-list::-webkit-scrollbar {
    width: 6px;
}

.items-list::-webkit-scrollbar-track {
    background: transparent;
}

.items-list::-webkit-scrollbar-thumb {
    background-color: #ccc;
    border-radius: 10px;
    border: 2px solid transparent;
    background-clip: content-box;
}

.items-list::-webkit-scrollbar-thumb:hover {
    background-color: #aaa;
}

.items-list {
    scrollbar-width: thin;
    scrollbar-color: #ccc transparent;
}
</style>