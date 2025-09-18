<template>
    <div v-show="show" class="modal-backdrop">
        <div class="modal">
            <h2>{{ modalTitle }}</h2>
            <div v-if="error" class="text-danger">{{ error }}</div>
            <form @submit.prevent="submitAccident">
                <div>
                    <select id="demandItem" name="demandItem" v-model="inventoryId" required>
                        <option :value="null" disabled>請選擇一項物品</option>
                        <option v-for="inventoryItem in availableItems" :key="inventoryItem.id"
                            :value="inventoryItem.id">
                            {{ inventoryItem.itemName }}
                        </option>
                    </select>
                </div>
                <div>
                    <label>數量:</label>
                    <input v-if="editMode == false" type="number" v-model="quantity" :max="selectedItem?.stock"
                        :min="0">
                    <input v-if="editMode == true" type="number" v-model="quantity" :max="getQuantity" :min="0"></input>
                </div>
                <div>
                    <label v-if="editMode == false">庫存:{{ selectedItem?.stock || 0 }}</label>
                    <label v-if="editMode == true">庫存:{{ selectedItem?.stock + oldQuantity || 0 }}</label>
                </div>
                <div>
                    <label>意外狀況：</label>
                    <textarea v-model="accident" required></textarea>
                </div>
                <div class="modal-actions">
                    <button type="submit">新增意外</button>
                    <button @click.prevent="closeModal">取消</button>
                </div>
            </form>
        </div>
    </div>
</template>

<script setup>
import { findDistribution } from "@/services/demandDonation-api";
import { ref, defineExpose, computed } from "vue";

const props = defineProps(['inventoryItems']);
const emit = defineEmits(['update', 'edit'])
const show = ref(false);
const error = ref(null);
const modalTitle = ref("意外狀況");
const accident = ref('');
const inventoryId = ref(null);
const quantity = ref(0);
const distribution = ref({});
const editMode = ref(false);
const oldQuantity = ref(0);
const distributionItemsId = ref(null);
const getQuantity = ref(null);

const availableItems = computed(() => {
    if (editMode.value == false) {
        return props.inventoryItems.filter(item => item.stock > 0)
    } else {
        return props.inventoryItems
    }
});

const selectedItem = computed(() => {
    return props.inventoryItems.find(item => item.id == inventoryId.value);
});

// 開啟 Modal
const openModal = async (id = null) => {
    show.value = true;
    error.value = null;
    if (!id) {
        inventoryId.value = null;
        quantity.value = 0;
        accident.value = "";
    } else {
        editMode.value = true;
        distributionItemsId.value = id;
        const response = await findDistribution(id);
        console.log(response);
        inventoryId.value = response.inventoryId;
        quantity.value = response.quantity;
        oldQuantity.value = response.quantity;
        accident.value = response.accident;
        getQuantity.value = response.getQuantity;
    }
};

// 關閉 Modal
const closeModal = () => {
    show.value = false;
};

function submitAccident() {
    if (editMode.value == false) {
        distribution.value.inventoryId = inventoryId.value;
        distribution.value.quantity = quantity.value;
        distribution.value.accident = accident.value;
        const formData = new FormData();
        formData.append("data", new Blob([JSON.stringify(distribution.value)], { type: "application/json" }));
        emit("update", formData);
        closeModal();
    } else {
        distribution.value.inventoryId = inventoryId.value;
        distribution.value.distributionItemsId = distributionItemsId.value;
        distribution.value.oldQuantity = oldQuantity.value;
        distribution.value.quantity = quantity.value;
        distribution.value.accident = accident.value;
        const formData = new FormData();
        formData.append("data", new Blob([JSON.stringify(distribution.value)], { type: "application/json" }));
        emit('edit', formData);
        closeModal();
    }
}


defineExpose({ openModal });
</script>

<style scoped>
/* 背景遮罩 */
.modal-backdrop {
    position: fixed;
    top: 0;
    left: 0;
    width: 100%;
    height: 100%;
    background: rgba(0, 0, 0, 0.6);
    display: flex;
    justify-content: center;
    align-items: center;
    z-index: 999;
    animation: fadeIn 0.3s ease;
}

/* Modal 卡片 */
.modal {
    background: #fff;
    padding: 25px 30px;
    width: 500px;
    border-radius: 12px;
    box-shadow: 0 15px 35px rgba(0, 0, 0, 0.25);
    position: relative;
    max-height: 90vh;
    overflow-y: auto;
    animation: slideIn 0.3s ease;
}

/* 標題 */
.modal h2 {
    margin-bottom: 20px;
    font-size: 22px;
    font-weight: 600;
    color: #333;
    text-align: center;
}

/* 表單欄位 */
form div {
    margin-bottom: 15px;
    display: flex;
    flex-direction: column;
}

form label {
    margin-bottom: 5px;
    font-weight: 500;
    color: #555;
}

form input[type="text"],
form textarea,
form input[type="datetime-local"],
form input[type="file"] {
    padding: 10px 12px;
    border-radius: 8px;
    border: 1px solid #ddd;
    font-size: 14px;
    transition: all 0.3s ease;
}

form input:focus,
form textarea:focus {
    outline: none;
    border-color: #5a9bf6;
    box-shadow: 0 0 8px rgba(90, 155, 246, 0.3);
    background-color: #fff;
}

/* 文字錯誤提示 */
.text-danger {
    color: #e74c3c;
    font-size: 13px;
    margin-bottom: 10px;
}

/* 圖片預覽 */
.preview {
    margin-top: 10px;
    text-align: center;
}

.preview img {
    max-width: 100%;
    max-height: 180px;
    border-radius: 10px;
    border: 1px solid #ccc;
    object-fit: cover;
}

/* Modal 按鈕 */
.modal-actions {
    display: flex;
    justify-content: flex-end;
    gap: 12px;
    margin-top: 20px;
}

.modal-actions button {
    padding: 10px 20px;
    border-radius: 25px;
    border: none;
    font-size: 14px;
    font-weight: 500;
    cursor: pointer;
    transition: all 0.3s ease;
}

.modal-actions button[type="submit"] {
    background: linear-gradient(135deg, #6a11cb, #2575fc);
    color: #fff;
    box-shadow: 0 6px 15px rgba(37, 117, 252, 0.3);
}

.modal-actions button[type="submit"]:hover {
    transform: translateY(-2px);
    box-shadow: 0 10px 20px rgba(37, 117, 252, 0.4);
}

.modal-actions button[type="button"] {
    background: #f0f0f0;
    color: #555;
}

.modal-actions button[type="button"]:hover {
    background: #e0e0e0;
}

/* 動畫 */
@keyframes fadeIn {
    from {
        opacity: 0;
    }

    to {
        opacity: 1;
    }
}

@keyframes slideIn {
    from {
        transform: translateY(-20px);
        opacity: 0;
    }

    to {
        transform: translateY(0);
        opacity: 1;
    }
}
</style>
