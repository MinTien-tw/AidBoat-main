import axios from './api'

const API_ADMIN_LEVEL_URL = '/admin/level';
const API_USER_LEVEL_URL = '/user/level';

// 前台尋找當前使用者等級
export async function findReviewCountByUser() {
    try {
        const response = await axios.get(`${API_USER_LEVEL_URL}/find`)
        return response.data;
    } catch (error) {
        console.error('errorFindReviewCountByUser', error);
        throw error;
    }
}

// 前台顯示所有等級
export async function findAllLevel() {
    try {
        const response = await axios.get(`${API_USER_LEVEL_URL}`)
        return response.data;
    } catch (error) {
        console.error('errorFindAllLevel', error);
        throw error;
    }
}

// 後台顯示所有等級
export async function adminFindAllLevel() {
    try {
        const response = await axios.get(`${API_ADMIN_LEVEL_URL}`)
        return response.data;
    } catch (error) {
        console.error('errorFindAllLevel', error);
        throw error;
    }
}

// 後台新增等級
export async function createLevel(formData) {
    try {
        const response = await axios.post(`${API_ADMIN_LEVEL_URL}/add`, formData, {
            headers: {
                'Content-Type': 'multipart/form-data'
            }
        })
        return response.data;
    } catch (error) {
        console.error('errorCreateLevel', error);
        throw error;
    }
}


// 後台修改等級
export async function updateLevel(id, updateData) {
    try {
        const response = await axios.put(`${API_ADMIN_LEVEL_URL}/${id}`, updateData, {
            headers: {
                'Content-Type': 'multipart/form-data'
            }
        })
        return response.data;
    } catch (error) {
        console.error('errorUpdateLevel', error);
        throw error;
    }
}

// 後臺刪除等級
export async function deleteLevel(id) {
    try {
        const response = await axios.get(`${API_ADMIN_LEVEL_URL}/${id}`)
        return response.data;
    } catch (error) {
        console.error('errorDeleteLevel', error);
        throw error;
    }
}