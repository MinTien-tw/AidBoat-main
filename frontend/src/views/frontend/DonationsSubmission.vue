<template>
    <div class="donations-container">
        <h1>選擇捐贈類型</h1>
        <p class="subtitle">請根據您的捐贈方式，選擇對應的提交入口。</p>
        <div class="card-container">
            <!-- <router-link :to="{ name: 'DemandDonationNew' }" class="card">
                <div class="card-content">
                    <h2>需求捐贈新版</h2>
                    <p>我想提供募資的物資。</p>
                </div>
            </router-link> -->
            <!-- <router-link :to="{ name: 'demand-donation' }" class="card">
                <div class="card-content">
                    <h2>需求捐贈</h2>
                    <p>我想提供募資的物資。</p>
                </div>
            </router-link> -->
            <router-link :to="{ name: 'otherDonations' }" class="card">
                <div class="card-content">
                    <h2>自主捐贈</h2>
                    <p>我想主動提供募資外的物資。</p>
                </div>
            </router-link>
        </div>
    </div>
</template>

<script setup>

</script>

<style scoped>
.donations-container {
    max-width: 900px;
    margin: 40px auto;
    padding: 20px;
    text-align: center;
}

h1 {
    font-size: 2.5rem;
    margin-bottom: 10px;
    color: #333;
}

.subtitle {
    font-size: 1.1rem;
    color: #666;
    margin-bottom: 40px;
}

.card-container {
    display: flex;
    justify-content: center;
    gap: 40px;
    flex-wrap: wrap;
}

.card {
    background-color: #fff;
    border-radius: 12px;
    box-shadow: 0 8px 16px rgba(0, 0, 0, 0.1);
    text-decoration: none;
    color: inherit;
    width: 300px;
    transition: transform 0.3s ease, box-shadow 0.3s ease;
    overflow: hidden;
    border: 1px solid #eee;
}

.card:hover {
    transform: translateY(-10px);
    box-shadow: 0 12px 24px rgba(0, 0, 0, 0.15);
}

.card-content {
    padding: 30px;
}

.card-content h2 {
    font-size: 1.8rem;
    margin-bottom: 15px;
    color: #0056b3;
}

.card-content p {
    font-size: 1rem;
    line-height: 1.6;
    color: #555;
}
</style>