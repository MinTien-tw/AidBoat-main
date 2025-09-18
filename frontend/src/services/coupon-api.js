import axios from '@/services/api';

const API_ADMIN_COUPON_URL = '/admin/coupon';

// 後台查詢優惠券列表
export async function findAllCoupon() {
    try {
        const response = await axios.get(`${API_ADMIN_COUPON_URL}`);
        return response.data;
    } catch (error) {
        console.error('Error:', error);
        throw error;
    }
}

// 後台新增優惠券
export async function createCoupon(formData) {
    try {
        const response = await axios.post(`${API_ADMIN_COUPON_URL}/add`, formData, {
            headers: { 'Content-Type': 'multipart/form-data' }
        });
        return response.data;
    } catch (error) {
        console.error('Error:', error);
        throw error;
    }
}

// 後臺更新優惠券
export async function updateCoupon(id, updateData) {
    try {
        const response = await axios.put(`${API_ADMIN_COUPON_URL}/${id}`, updateData, {
            headers: { 'Content-Type': 'multipart/form-data' }
        });
        return response.data;
    } catch (error) {
        console.error('Error:', error);
        throw error;
    }
}

// 後臺刪除優惠券
export async function deleteCoupon(id) {
    try {
        const response = await axios.get(`${API_ADMIN_COUPON_URL}/delete/${id}`);
        return response.data;
    } catch (error) {
        console.error('Error:', error);
        throw error;
    }
}
