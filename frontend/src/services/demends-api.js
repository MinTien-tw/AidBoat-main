import axios from './api';



// 取得所有需求
export async function findAllDemands() {
    try {
        const response = await axios.get(`/demand/all`);
        return response.data;
    } catch (error) {
        console.error('Error fetching demands:', error);
        throw error;
    }
}

// 取得該慈善團體所有需求
export async function findDemandsByUser() {
    try {
        const response = await axios.get(`/admin/demand/list`);
        return response.data;
    } catch (error) {
        console.error('Error fetching demands:', error);
        throw error;
    }
}

// 取得單一需求
export async function getDemandById(id) {
    try {
        const response = await axios.get(`/admin/demand/${id}`);
        return response.data;
    } catch (error) {
        console.error('Error fetching demand by id:', error);
        throw error;
    }
}

// 新增需求 
export async function createDemand(demand) {
    try {
        const response = await axios.post(`/admin/demand/add`, demand);
        return response.data;
    } catch (error) {
        console.error('Error creating demand:', error);
        throw error;
    }
}

// 更新需求 
export async function updateDemand(id, demand) {
    try {
        const response = await axios.put(`/admin/demand/edit/${id}`, demand);
        return response.data;
    } catch (error) {
        console.error('Error updating demand:', error);
        throw error;
    }
}

// 刪除需求
export async function deleteDemand(id) {
    try {
        const response = await axios.delete(`/admin/demand/delete/${id}`);
        return response.data;
    } catch (error) {
        console.error('Error deleting demand:', error);
        throw error;
    }
}