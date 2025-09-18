<template>
    <Teleport to="body">

        <div v-if="visible" class="modal-overlay">

            <div class="modal-content">
                <div class="update-form-container">
                    <h3>編輯捐贈項目</h3>
                    <form @submit.prevent="handleSubmit">
                        <div class="form-group">
                            <label for="otherItem">捐贈物品名稱</label>
                            <input type="text" id="otherItem" v-model="data.otherItem" required>
                        </div>

                        <div class="form-group">
                            <label for="quantity">數量</label>
                            <input type="number" id="quantity" v-model="data.quantity" min="1" required>
                        </div>

                        <div class="form-group">
                            <label for="unit">單位</label>
                            <input type="text" id="unit" v-model="data.unit" required>
                        </div>

                        <div class="form-group">
                            <label>圖片</label>
                            <input type="file" id="photo" accept="image/*" @change="choosePhoto($event)"
                                style="display: none;">
                            <label for="photo" class="photo-upload-label">
                                <img v-if="photoPreview" :src="photoPreview" class="photo-preview">
                                <img v-if="!photoPreview && data.photo"
                                    :src="`data:${data.photoType};base64,${data.photo}`" class="photo-preview">
                                <!-- <span v-else>選擇圖片</span> -->
                            </label>
                            <button type="button" class="remove-photo-btn">移除圖片</button>
                        </div>

                        <div class="form-actions">
                            <button type="submit" class="btn btn-primary">儲存變更</button>
                            <button type="button" class="btn btn-outline" @click="closeUpdateModal">取消</button>
                        </div>
                    </form>
                </div>
            </div>
        </div>
    </Teleport>
</template>

<script setup>
import { defineEmits, defineProps, ref, watch } from 'vue';
const props = defineProps({
    visible: {
        type: Boolean,
        required: true,
    },
    updateData: {
        type: Object,
        default: () => ({})
    }
});
const data = ref({});
const emit = defineEmits(['close', 'save']);
const photo = ref(null);
const photoPreview = ref(null);



watch(() => props.updateData, (newData) => {
    data.value = { ...newData };
}, { immediate: true });

console.log(data.value);
function closeUpdateModal() {
    emit('close');
}

function choosePhoto(event) {
    const file = event.target.files[0];
    if (file) {
        photo.value = file;
        photoPreview.value = URL.createObjectURL(file);
    }
}

function handleSubmit() {

    const fd = new FormData();
    const dataToProcess = { ...data.value };

    if (photo.value) {
        fd.append('photo', photo.value);
        delete dataToProcess.photo;
        delete dataToProcess.photoType;
    }


    fd.append('dto', new Blob([JSON.stringify(dataToProcess)], { type: 'application/json' }));

    emit('save', { id: data.value.id, formData: fd });
    closeUpdateModal();
}
</script>

<style scoped>
.modal-overlay {
    position: fixed;
    top: 0;
    left: 0;
    width: 100%;
    height: 100%;
    background-color: rgba(0, 0, 0, 0.5);
    display: flex;
    justify-content: center;
    align-items: center;
    z-index: 1000;
}

.modal-content {
    background-color: white;
    padding: 2rem;
    border-radius: 8px;
    width: 90%;
    max-width: 500px;
    box-shadow: 0 5px 15px rgba(0, 0, 0, .3);
}

.modal-title {
    margin-bottom: 1.5rem;
}

.form-group {
    margin-bottom: 1rem;
}

.modal-actions {
    margin-top: 1.5rem;
    display: flex;
    justify-content: flex-end;
    gap: 1rem;
}

.update-form-container {
    padding: 20px;
    background: #fff;
    border-radius: 10px;
    box-shadow: 0 4px 15px rgba(0, 0, 0, 0.1);
}

h3 {
    font-size: 1.5rem;
    color: #333;
    margin-bottom: 20px;
    text-align: center;
}

.form-group {
    margin-bottom: 15px;
}

label {
    display: block;
    margin-bottom: 5px;
    font-weight: bold;
    color: #555;
}

input[type="text"],
input[type="number"] {
    width: 100%;
    padding: 10px;
    border: 1px solid #ddd;
    border-radius: 5px;
    font-size: 1rem;
    box-sizing: border-box;
}

.photo-upload-label {
    display: block;
    width: 150px;
    height: 150px;
    border: 2px dashed #ccc;
    border-radius: 8px;
    display: flex;
    align-items: center;
    justify-content: center;
    cursor: pointer;
    margin-top: 10px;
    overflow: hidden;
    position: relative;
}

.photo-upload-label img.photo-preview {
    width: 100%;
    height: 100%;
    object-fit: cover;
}

.photo-upload-label span {
    color: #888;
}

.remove-photo-btn {
    background-color: #dc3545;
    color: white;
    border: none;
    padding: 8px 12px;
    border-radius: 5px;
    cursor: pointer;
    margin-top: 10px;
}

.form-actions {
    display: flex;
    justify-content: flex-end;
    gap: 10px;
    margin-top: 20px;
}

.btn {
    padding: 10px 20px;
    border-radius: 5px;
    cursor: pointer;
    font-weight: bold;
    transition: background-color 0.3s ease;
}

.btn-primary {
    background-color: #007bff;
    color: white;
    border: none;
}

.btn-primary:hover {
    background-color: #0056b3;
}

.btn-outline {
    background-color: transparent;
    color: #6c757d;
    border: 1px solid #6c757d;
}

.btn-outline:hover {
    background-color: #e2e6ea;
}
</style>