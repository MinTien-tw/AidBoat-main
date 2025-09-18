import axios from '@/services/api';

const API_ADMIN_COUPONDETAIL_URL = '/admin/couponDetail';
const API_USER_COUPONDETAIL_URL = '/user/couponDetail';

// 前台查詢優惠券列表
export async function findByUser() {
    try {
        const response = await axios.get(`${API_USER_COUPONDETAIL_URL}`);
        return response.data;
    } catch (error) {
        console.error('Error:', error);
        throw error;
    }
}

// 前台核銷優惠券
export async function updateStatusByUser(id, payload) {
    try {
        const response = await axios.put(`${API_USER_COUPONDETAIL_URL}/${id}`, payload, {
            headers: { 'Content-Type': 'application/json' }
        });
        return response.data;
    } catch (error) {
        console.error('Error:', error);
        throw error;
    }
}

// 後臺手動新增優惠券
export async function createCouponDetail() {
    try {
        const response = await axios.post(`${API_ADMIN_COUPONDETAIL_URL}/add`);
        return response.data;
    } catch (error) {
        console.error('Error:', error);
        throw error;
    }
}