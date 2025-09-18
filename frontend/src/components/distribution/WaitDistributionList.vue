<template>
    <div class="data-cell">{{ demands.demandName }}</div>
    <div class="data-cell">{{ demands.distributionStatus }}</div>
    <div class="data-cell actions">
        <button v-if="demands.distributionStatus !== '分發完畢'" class="btn-distribute" @click="openDistributionModal">
            <i class="fa-solid fa-plus"></i>
            進行分發
        </button>
        <button v-if="demands.distributionStatus !== '分發完畢'" class="btn-accident" @click="openAccidentModal">
            <i class="fa-solid fa-triangle-exclamation"></i>
            發生意外
        </button>
        <button class="expand-btn" @click="$emit('toggleExpand')">
            <i class="fa-solid" :class="expanded ? 'fa-chevron-up' : 'fa-chevron-down'"></i>
            {{ expanded ? '收合' : '展開' }}
        </button>
        <button v-if="demands.distributionStatus === '分發完畢'"
            @click="emit('exportAllCsv', demands.id, demands.demandName)" class="export-btn">匯出所有CSV</button>
    </div>

    <DistributionModal ref="distributionModal" :inventoryItems="inventoryItems" @update="updateDistribution">
    </DistributionModal>
    <AccidentModal ref="accidentModal" :inventoryItems="inventoryItems" @update="addAccident"></AccidentModal>
</template>

<script setup>
import { onMounted, ref } from 'vue';
import DistributionModal from './DistributionModal.vue';
import { findInventory, updateAccident, updateInventory } from '@/services/demandDonation-api';
import AccidentModal from './AccidentModal.vue';

const props = defineProps(['demands', 'expanded'])
const emit = defineEmits(['toggleExpand', 'updateDistribution', 'exportAllCsv'])

const distributionModal = ref(null);
const inventoryItems = ref([]);
const accidentModal = ref(null);

onMounted(async () => {
    findInventories(props.demands.id);
});

const openDistributionModal = () => {
    if (distributionModal.value && distributionModal.value.openModal) {
        findInventories(props.demands.id);
        distributionModal.value.openModal();
    }
};

const openAccidentModal = () => {
    if (accidentModal.value && accidentModal.value.openModal) {
        findInventories(props.demands.id);
        accidentModal.value.openModal();
    }
};

async function findInventories(id) {
    inventoryItems.value = await findInventory(id);
}

async function updateDistribution(formData) {
    await updateInventory(formData);
    await findInventories(props.demands.id);
    emit('updateDistribution');
}

async function addAccident(formData) {
    await updateAccident(formData);
    await findInventories(props.demands.id);
    emit('updateDistribution');
}

</script>

<style scoped>
.data-cell {
    padding: 14px 18px;
    vertical-align: middle;
    display: flex;
    align-items: center;
    font-size: 14px;
    font-weight: 400;
    color: #2d3436;
}

.pretty-btn {
    display: inline-flex;
    align-items: center;
    gap: 6px;
    padding: 8px 16px;
    font-size: 14px;
    font-weight: 600;
    color: #fff;
    background: linear-gradient(135deg, #28a745, #218838);
    border: none;
    border-radius: 20px;
    cursor: pointer;
    transition: all 0.25s ease;
    box-shadow: 0 4px 10px rgba(40, 167, 69, 0.25);
}

.pretty-btn i {
    font-size: 14px;
}

.pretty-btn:hover {
    background: linear-gradient(135deg, #34d058, #218838);
    transform: translateY(-2px);
    box-shadow: 0 6px 14px rgba(40, 167, 69, 0.35);
}

.pretty-btn:active {
    transform: scale(0.95);
    box-shadow: 0 2px 6px rgba(40, 167, 69, 0.3);
}

.actions {
    display: flex;
    gap: 10px;
}

.expand-btn {
    display: inline-flex;
    align-items: center;
    gap: 6px;
    padding: 8px 14px;
    font-size: 13px;
    font-weight: 600;
    color: #333;
    background: #f1f3f5;
    border: none;
    border-radius: 20px;
    cursor: pointer;
    transition: 0.25s;
}

.expand-btn:hover {
    background: #e9ecef;
}

.btn-distribute {
    display: inline-flex;
    align-items: center;
    gap: 6px;
    padding: 8px 16px;
    font-size: 14px;
    font-weight: 600;
    color: #fff;
    background: linear-gradient(135deg, #28a745, #218838);
    border: none;
    border-radius: 20px;
    cursor: pointer;
    transition: all 0.25s ease;
    box-shadow: 0 4px 10px rgba(40, 167, 69, 0.25);
}

.btn-distribute:hover {
    background: linear-gradient(135deg, #34d058, #218838);
    transform: translateY(-2px);
}

.btn-accident {
    display: inline-flex;
    align-items: center;
    gap: 6px;
    padding: 8px 16px;
    font-size: 14px;
    font-weight: 600;
    color: #fff;
    background: linear-gradient(135deg, #e67e22, #d35400);
    border: none;
    border-radius: 20px;
    cursor: pointer;
    transition: all 0.25s ease;
    box-shadow: 0 4px 10px rgba(230, 126, 34, 0.25);
}

.btn-accident:hover {
    background: linear-gradient(135deg, #f39c12, #d35400);
    transform: translateY(-2px);
}

.export-btn {
    padding: 8px 16px;
    background: #3498db;
    color: #fff;
    border: none;
    border-radius: 20px;
    cursor: pointer;
    font-weight: 600;
    transition: 0.25s;
}

.export-btn:hover {
    background: #2980b9;
}
</style>
