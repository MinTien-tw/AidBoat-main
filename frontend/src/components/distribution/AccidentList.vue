<template>
    <div class="distribution-list accident-list">
        <div class="distribution-header">
            <div class="header-cell">物資名稱</div>
            <div class="header-cell">數量</div>
            <div class="header-cell">發生意外</div>
            <div class="header-cell">操作</div>
        </div>

        <div class="distribution-row" v-for="distributionItem in distributionItems" :key="distributionItem.id">
            <div class="data-cell">{{ distributionItem.item }}</div>
            <div class="data-cell">{{ distributionItem.quantity }}</div>
            <div class="data-cell">{{ distributionItem.accident }}</div>
            <div class="data-cell action-cell">
                <button class="btn-distribute" @click="openAccidentModal(distributionItem.distributionItemsId)">
                    <i class="fa-solid fa-pen"></i> 編輯
                </button>
                <button class="btn-accident" @click="deleteAccident(distributionItem.distributionItemsId)">
                    <i class="fa-solid fa-trash"></i> 刪除
                </button>
            </div>
        </div>

        <div v-if="distributionItems.length === 0" class="empty-data">
            <p>暫無分發紀錄</p>
        </div>
    </div>
    <AccidentModal ref="accidentModal" :inventoryItems="inventoryItems" @edit="editAccident">
    </AccidentModal>
</template>

<script setup>
import { onMounted, ref, watch } from 'vue';
import { deleteDistributionItem, editInventory, findAccidentList, findInventory } from '@/services/demandDonation-api';
import AccidentModal from './AccidentModal.vue';

const props = defineProps(['demands']);
const emit = defineEmits(['updateDistribution'])
const distributionItems = ref([]);
const accidentModal = ref(null);
const inventoryItems = ref([]);

onMounted(() => {
    findAccidentItems(props.demands.id)
    findInventories(props.demands.id);
});

watch(
    () => props.demands,
    (newDemands) => {
        if (newDemands?.id) findAccidentItems(newDemands.id);
    },
    { deep: true }
);

async function findAccidentItems(id) {
    distributionItems.value = await findAccidentList(id);
}

const openAccidentModal = (id) => {
    if (accidentModal.value && accidentModal.value.openModal) {
        findInventories(props.demands.id);
        accidentModal.value.openModal(id);
    }
};

async function findInventories(id) {
    inventoryItems.value = await findInventory(id);
}

async function editAccident(formData) {
    await editInventory(formData);
    await findAccidentItems(props.demands.id);
    await findInventories(props.demands.id);
    emit('updateDistribution');
}

async function deleteAccident(id) {
    await deleteDistributionItem(id);
    await findAccidentItems(props.demands.id);
    await findInventories(props.demands.id);
    emit('updateDistribution');
}
</script>

<style scoped>
.distribution-list {
    margin-top: 10px;
    border: 1px solid #f5c2c7;
    border-radius: 10px;
    overflow: hidden;
    background: #fff5f5;
    /* 背景淡紅 */
    font-family: "Microsoft JhengHei", sans-serif;
}

.distribution-header {
    display: grid;
    grid-template-columns: 1fr 0.5fr 1fr 1fr;
    background: #f8d7da;
    /* 淺紅 */
    font-weight: 600;
    color: #842029;
    /* 深紅字體 */
    padding: 10px 16px;
}

.distribution-row {
    display: grid;
    grid-template-columns: 1fr 0.5fr 1fr 1fr;
    align-items: center;
    padding: 10px 16px;
    border-top: 1px solid #f5c2c7;
    transition: background 0.2s;
}

.distribution-row:hover {
    background: #fbeaea;
    /* hover 更明顯淡紅 */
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

/* 編輯維持藍色，避免跟刪除混淆 */
.btn-distribute {
    background: #4dabf7;
    color: white;
}

.btn-distribute:hover {
    background: #339af0;
    transform: scale(1.05);
}

/* 刪除維持紅色 */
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
    color: #842029;
    /* 深紅字體 */
    font-size: 14px;
}
</style>