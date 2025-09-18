<template>
    <div v-show="show" class="modal-backdrop">
        <div class="modal">
            <h2>分發物資</h2>
            <form @submit.prevent="submitDistribution">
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
                    <label>目的地:</label>
                    <input type="text" v-model="destination" readonly placeholder="請在地圖上點選" />
                    <!-- 搜尋框 -->
                    <input ref="searchInput" v-model="inputDestination" class="map-search" type="text"
                        placeholder="搜尋地址或地點" />
                    <div ref="mapContainer" class="map-container"></div>
                </div>
                <div class="modal-actions">
                    <button type="submit">分發</button>
                    <button @click.prevent="closeModal">取消</button>
                </div>
            </form>
        </div>
    </div>
</template>

<script setup>
import { findDistribution } from "@/services/demandDonation-api";
import { ref, defineExpose, computed, nextTick } from "vue";

const props = defineProps(['inventoryItems']);
const emit = defineEmits(['update', 'edit'])
const show = ref(false);
const error = ref(null);
const inventoryId = ref(null);
const quantity = ref(0);
const destination = ref("");
const distribution = ref({});
const editMode = ref(false);
const oldQuantity = ref(0);
const distributionItemsId = ref(null);
const getQuantity = ref(null);
const selectedLatLng = ref(null);
const map = ref(null);
const marker = ref(null);
const inputDestination = ref("");
const mapContainer = ref(null);
const searchInput = ref(null);
const geocoder = ref(null);

const initMap = (center) => {
    if (!window.google || !window.google.maps) {
        console.error("Google Maps API 尚未載入！");
        return;
    }
    map.value = new google.maps.Map(mapContainer.value, {
        center: center || { lat: 25.033964, lng: 121.564468 },
        zoom: 12,
    });

    geocoder.value = new google.maps.Geocoder();

    // 綁定搜尋框
    const autocomplete = new google.maps.places.Autocomplete(searchInput.value);
    autocomplete.bindTo("bounds", map.value);

    autocomplete.addListener("place_changed", () => {
        const place = autocomplete.getPlace();
        if (!place.geometry || !place.geometry.location) {
            alert("找不到這個地點，請再試一次");
            return;
        }

        // 移動地圖中心
        if (place.geometry.viewport) {
            map.value.fitBounds(place.geometry.viewport);
        } else {
            map.value.setCenter(place.geometry.location);
            map.value.setZoom(17);
        }

        // 放置或移動 marker
        if (marker.value) {
            marker.value.setPosition(place.geometry.location);
        } else {
            marker.value = new google.maps.Marker({
                map: map.value,
                position: place.geometry.location,
            });
        }

        // 更新目的地文字
        destination.value = place.formatted_address || place.name;
        inputDestination.value = place.name;
        selectedLatLng.value = {
            lat: place.geometry.location.lat(),
            lng: place.geometry.location.lng(),
        };
    });

    // 點擊地圖事件（保留原有）
    map.value.addListener("click", (e) => {
        const lat = e.latLng.lat();
        const lng = e.latLng.lng();

        if (marker.value) {
            marker.value.setPosition(e.latLng);
        } else {
            marker.value = new google.maps.Marker({
                position: e.latLng,
                map: map.value,
            });
        }

        selectedLatLng.value = { lat, lng };

        geocoder.value.geocode({ location: { lat, lng } }, (results, status) => {
            if (status === "OK" && results[0]) {
                destination.value = results[0].formatted_address;
            } else {
                destination.value = `${lat}, ${lng}`;
            }
        });
    });
};

const availableItems = computed(() => {
    if (editMode.value == false) {
        return props.inventoryItems.filter(item => item.stock > 0)
    } else {
        return props.inventoryItems
    }
}
);

const selectedItem = computed(() => {
    return props.inventoryItems.find(item => item.id == inventoryId.value);
});

function submitDistribution() {
    if (editMode.value == false) {
        distribution.value.inventoryId = inventoryId.value;
        distribution.value.quantity = quantity.value;
        distribution.value.destination = destination.value;
        const formData = new FormData();
        formData.append("data", new Blob([JSON.stringify(distribution.value)], { type: "application/json" }));
        emit('update', formData);
        closeModal();
    } else {
        distribution.value.inventoryId = inventoryId.value;
        distribution.value.distributionItemsId = distributionItemsId.value;
        distribution.value.oldQuantity = oldQuantity.value;
        distribution.value.quantity = quantity.value;
        distribution.value.destination = destination.value;
        const formData = new FormData();
        formData.append("data", new Blob([JSON.stringify(distribution.value)], { type: "application/json" }));
        emit('edit', formData);
        closeModal();
    }
}

// 開啟 Modal
const openModal = async (id = null) => {
    show.value = true;
    error.value = null;

    if (!id) {
        // 新增模式
        editMode.value = false;
        inventoryId.value = null;
        quantity.value = 0;
        destination.value = "";
        selectedLatLng.value = null;
        await nextTick(); // 等 DOM 渲染
        initMap();
    } else {
        // 編輯模式
        editMode.value = true;
        distributionItemsId.value = id;
        const response = await findDistribution(id);

        inventoryId.value = response.inventoryId;
        quantity.value = response.quantity;
        oldQuantity.value = response.quantity;
        destination.value = response.destination;
        getQuantity.value = response.getQuantity;
        inputDestination.value = response.destination;
        marker.value = null;

        await nextTick(); // 等 modal DOM 出現
        initMap(); // ⚡ 這裡一定要加

        geocoder.value.geocode({ address: response.destination }, (results, status) => {
            if (status === "OK" && results[0]) {
                const location = results[0].geometry.location;
                map.value.setCenter(location);
                map.value.setZoom(17);

                if (marker.value) {
                    marker.value.setPosition(location);
                } else {
                    marker.value = new google.maps.Marker({
                        map: map.value,
                        position: location,
                        animation: google.maps.Animation.DROP, // 讓紅點有掉下來效果
                    });
                }

                // 把 selectedLatLng 也更新，方便後續 submit
                selectedLatLng.value = {
                    lat: location.lat(),
                    lng: location.lng()
                };
            } else {
                console.warn("找不到地址:", response.destination);
            }
        });
    }
};

// 關閉 Modal
const closeModal = () => {
    show.value = false;
};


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

.map-container {
    width: 100%;
    height: 300px;
    border-radius: 10px;
    margin-top: 10px;
}

.map-search {
    margin-top: 8px;
    margin-bottom: 8px;
    padding: 8px 12px;
    width: 100%;
    border: 1px solid #ddd;
    border-radius: 8px;
    font-size: 14px;
    box-shadow: 0 2px 6px rgba(0, 0, 0, 0.2);
}
</style>
