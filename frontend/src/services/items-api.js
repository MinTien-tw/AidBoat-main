import axios from './api';

// 定義後端 API 的基礎 URL
const API_URL = '/admin/items';

// 取得所有物資並分組
export async function findAllItems() {
  try {
    const response = await axios.get(`${API_URL}/list`);
    return response.data;
  } catch (error) {
    console.error('Error fetching items grouped by category:', error);
    throw error;
  }
}

// 取得單一物資
export async function getItemById(itemId) {
  try {
    const response = await axios.get(`${API_URL}/${itemId}`);
    return response.data;
  } catch (error) {
    console.error(`Error fetching item with id ${itemId}:`, error);
    throw error;
  }
}

// 新增物資
export async function createItem(itemData) {
  try {
    // 這裡的 itemData 應該是我們討論的 ItemCreateDto 格式
    const response = await axios.post(`${API_URL}/add`, itemData);
    return response.data;
  } catch (error) {
    console.error('Error creating item:', error);
    throw error;
  }
}

// 更新物資
export async function updateItem(itemId, itemData) {
  try {
    // 這裡的 itemData 應該是我們討論的 ItemUpdateDto 格式
    const response = await axios.put(`${API_URL}/edit/${itemId}`, itemData);
    return response.data;
  } catch (error) {
    console.error(`Error updating item with id ${itemId}:`, error);
    throw error;
  }
}

// 刪除物資
export async function deleteItem(itemId) {
  try {
    const response = await axios.delete(`${API_URL}/delete/${itemId}`);
    return response.data;
  } catch (error) {
    console.error(`Error deleting item with id ${itemId}:`, error);
    throw error;
  }
}

// 取得所有類別
export async function getCategories() {
  try {
    const response = await axios.get(`${API_URL}/category`);
    return response.data;
  } catch (error) {
    console.error('Error fetching categories:', error);
    throw error;
  }
}