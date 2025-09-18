<template>
    <div class="distribution-list distribution-record-list">
        <!-- 標題列 -->
        <div class="distribution-header">
            <div class="header-cell">物資名稱</div>
            <div class="header-cell">數量</div>
            <div class="header-cell">分發地點</div>
            <div class="header-cell">操作</div>
        </div>

        <!-- 資料列 -->
        <div class="distribution-row" v-for="distributionItem in distributionItems" :key="distributionItem.id">
            <div class="data-cell">{{ distributionItem.item }}</div>
            <div class="data-cell">{{ distributionItem.quantity }}</div>
            <div class="data-cell">{{ distributionItem.destination }}</div>
            <div class="data-cell action-cell">
                <button class="btn-distribute" @click="openDistributionModal(distributionItem.distributionItemsId)">
                    <i class="fa-solid fa-pen"></i> 編輯
                </button>
                <button class="btn-accident" @click="deleteDistribution(distributionItem.distributionItemsId)">
                    <i class="fa-solid fa-trash"></i> 刪除
                </button>
            </div>
        </div>

        <!-- 空資料顯示 -->
        <div v-if="distributionItems.length === 0" class="empty-data">
            <p>暫無分發紀錄</p>
        </div>
    </div>
    <DistributionModal ref="distributionModal" :inventoryItems="inventoryItems" @edit="editDistribution">
    </DistributionModal>
</template>

<script setup>
import { onMounted, ref, watch } from 'vue';
import { deleteDistributionItem, editInventory, findDistributionList, findInventory } from '@/services/demandDonation-api';
import DistributionModal from './DistributionModal.vue';

const props = defineProps(['demands']);
const emit = defineEmits(['updateDistribution'])
const distributionModal = ref(null);
const distributionItems = ref([]);
const inventoryItems = ref([]);

onMounted(() => {
    findDistributionItems(props.demands.id);
    findInventories(props.demands.id);
});

watch(
    () => props.demands,
    (newDemands) => {
        if (newDemands?.id) findDistributionItems(newDemands.id);
    },
    { deep: true }
);

async function findDistributionItems(id) {
    distributionItems.value = await findDistributionList(id);
}

const openDistributionModal = (id) => {
    if (distributionModal.value && distributionModal.value.openModal) {
        findDistributionItems(props.demands.id);
        findInventories(props.demands.id);
        distributionModal.value.openModal(id);
    }
};

async function findInventories(id) {
    inventoryItems.value = await findInventory(id);
}

async function editDistribution(formData) {
    await editInventory(formData);
    await findDistributionItems(props.demands.id);
    await findInventories(props.demands.id);
    emit('updateDistribution');
}

async function deleteDistribution(id) {
    await deleteDistributionItem(id);
    await findDistributionItems(props.demands.id);
    await findInventories(props.demands.id);
    emit('updateDistribution');
}

</script>

<style scoped>
.distribution-list {
    margin-top: 10px;
    border: 1px solid #e6e6e6;
    border-radius: 10px;
    overflow: hidden;
    background: #f0f8ff;
    font-family: "Microsoft JhengHei", sans-serif;
}

.distribution-header {
    display: grid;
    grid-template-columns: 1fr 0.5fr 1fr 1fr;
    background: #d0ebff;
    font-weight: 600;
    color: #1e3a8a;
    padding: 10px 16px;
}

.distribution-row {
    display: grid;
    grid-template-columns: 1fr 0.5fr 1fr 1fr;
    align-items: center;
    padding: 10px 16px;
    border-top: 1px solid #e6e6e6;
    transition: background 0.2s;
}

.distribution-row:hover {
    background: #e0f0ff;
}

.data-cell {
    display: flex;
    align-items: center;
    font-size: 14px;
    color: #2d3436;
}

.action-cell {
    display: flex;
    gap: 10px;
    justify-content: flex-start;
}

.btn-distribute,
.btn-accident {
    padding: 5px 12px;
    font-size: 13px;
    border: none;
    border-radius: 6px;
    cursor: pointer;
    display: flex;
    align-items: center;
    gap: 5px;
    transition: background 0.2s, transform 0.1s;
}

.btn-distribute {
    background: #4dabf7;
    color: white;
}

.btn-distribute:hover {
    background: #339af0;
    transform: scale(1.05);
}

.btn-accident {
    background: #ff6b6b;
    color: white;
}

.btn-accident:hover {
    background: #fa5252;
    transform: scale(1.05);
}

.empty-data {
    text-align: center;
    padding: 15px;
    color: #1e3a8a;
    font-size: 14px;
}
</style>