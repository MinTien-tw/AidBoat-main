<template>
    <div v-show="show" class="modal-backdrop">
        <div class="modal">
            <h2>{{ modalTitle }}</h2>

            <div v-if="error" class="text-danger">{{ error }}</div>

            <form @submit.prevent="submitFeedback">
                <div>
                    <label>感謝話：</label>
                    <textarea v-model="feedback" required></textarea>
                </div>
                <div>
                    <label>回饋圖片：</label>
                    <input type="file" id="photo" accept="image/*" @change="choosePthoto($event)"> <br> <label
                        for="photo">
                        <img v-if="previewUrl" :src="previewUrl" class="preview-img">
                        <img v-if="!previewUrl && feedbackPhoto"
                            :src="`data:${donationItems.photoType}; base64, ${donationItems.feedbackPhoto}`"
                            class="preview-img">
                    </label>
                </div>

                <div v-if="complete === '尚未回饋'" class="modal-actions">
                    <button type="submit">{{ buttonText }}</button>
                    <button @click.prevent="closeModal">取消</button>
                </div>
                <div v-if="complete === '已回饋'" class="modal-actions">
                    <button @click.prevent="closeModal">關閉</button>
                </div>
            </form>
        </div>
    </div>
</template>

<script setup>
import { ref, defineExpose } from "vue";

const props = defineProps(["donationItems", "complete"]);
const emit = defineEmits(["insert"]);
const show = ref(false);
const photoFile = ref('');
const feedbackPhoto = ref(props.donationItems.feedbackPhoto);
const previewUrl = ref(null);
const error = ref(null);
const modalTitle = ref("新增回饋");
const buttonText = ref("新增回饋");
const feedback = ref(props.donationItems.feedback);
const complete = ref(props.complete);

function choosePthoto(event) {
    const file = event.target.files[0];
    if (file) {
        photoFile.value = file;
        previewUrl.value = URL.createObjectURL(file)
    }
}

// 開啟 Modal
const openModal = () => {
    show.value = true;
    error.value = null;
};

// 關閉 Modal
const closeModal = () => {
    show.value = false;
};

const submitFeedback = async () => {
    emit("insert", feedback.value, photoFile.value);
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

.preview-img {
    max-width: 100%;
    max-height: 100%;
    border-radius: 10px;
    object-fit: cover;
    box-shadow: 0 2px 6px rgba(0, 0, 0, 0.1);
}
</style>
