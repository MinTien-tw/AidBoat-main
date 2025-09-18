<template>
	<div>
		<h1>捐贈</h1>
		<div class="form-group">
			<label for="demandItem">捐贈物品</label>
			<select id="demandItem" name="demandItem" v-model="itemId" required>
				<option v-for="item in demandItem" :key="item.id" :value="item.itemId">{{ item.itemName }}
				</option>
			</select>
		</div>
		<br>
		<div class="form-group">
			<label for="quantity">數量</label>
			<input type="number" id="quantity" name="quantity" v-model="quantity" required>
		</div>
		<br>
		<div class="form-group">
			<label for="quantity">單位</label>
			<input type="text" id="unit" name="unit" v-model="unit" required>
		</div>
		<br>
		<div class="form-group">
			<input type="file" id="photo" accept="image/*" @change="choosePhoto($event)"><br>
			<label for="photo"><img v-if="previewUrl" :src="previewUrl" style="max-width:200px;"></label>
		</div>
		<br>
		<button type="submit" @click="submitForm">送出</button>
	</div>
</template>

<script setup>
import { onMounted, ref, watch } from 'vue';
import { addDistribution, getDemand } from '@/services/demandDonation-api';
import Swal from 'sweetalert2';

const type = ref(1);
const quantity = ref(0);
const photoFile = ref(null);
const previewUrl = ref(null);
const donation = ref({});
const unit = ref('');
const demand = ref({});
const demandItem = ref({});
const itemId = ref(null);


onMounted(() => {
	findDemand();
});

watch(itemId, () => {
	const selectedItem = demandItem.value.find(item => item.itemId === itemId.value);
	unit.value = selectedItem.unit;
});

async function findDemand() {
	Swal.fire({
		title: '載入中...',
		didOpen: () => {
			Swal.showLoading();
		},
		allowOutsideClick: false,
	});
	const response = await getDemand();
	demand.value = response;
	demandItem.value = response.demandItems;
	if (demandItem.value.length > 0) {
		itemId.value = demandItem.value[0].itemId;
		unit.value = demandItem.value[0].unit;
	}
	setTimeout(() => {
		Swal.close();
	}, 500);
	console.log(itemId.value);
}

function choosePhoto(event) {
	const file = event.target.files[0];
	if (file) {
		photoFile.value = file;
		previewUrl.value = URL.createObjectURL(file)
	}
}

function submitForm() {
	donation.value.demandId = demand.value.id;
	donation.value.type = type.value;
	donation.value.demandItemId = itemId.value;
	donation.value.quantity = quantity.value;
	donation.value.unit = unit.value;
	const request = donation.value;

	const formData = new FormData();
	formData.append('json', new Blob([JSON.stringify(request)], { type: "application/json" }));
	formData.append('photo', photoFile.value);
	const response = addDistribution(formData);

}
</script>
<style scoped></style>