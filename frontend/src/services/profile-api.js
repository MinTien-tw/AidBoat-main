import api from './api'

/**
 * 取得用戶個人資料
 * @param {string} userId - 用戶ID
 * @returns {Promise} API 回應
 */
export const getProfile = async (userId) => {
  try {
    const response = await api.get(`/charity/profile/${userId}`)
    return response.data
  } catch (error) {
    console.error('取得個人資料失敗:', error)
    throw error
  }
}

/**
 * 更新用戶個人資料
 * @param {string} userId - 用戶ID
 * @param {FormData} formData - 表單資料
 * @returns {Promise} API 回應
 */
export const updateProfile = async (userId, formData) => {
  try {
    const response = await api.put(`/charity/profile/${userId}`, formData, {
      headers: {
        'Content-Type': 'multipart/form-data'
      }
    })
    return response.data
  } catch (error) {
    console.error('更新個人資料失敗:', error)
    throw error
  }
}

/**
 * 取得用戶基本資訊
 * @param {string} userId - 用戶ID
 * @returns {Promise} API 回應
 */
export const getUserInfo = async (userId) => {
  try {
    const response = await api.get(`/users/${userId}`)
    return response.data
  } catch (error) {
    console.error('取得用戶資訊失敗:', error)
    throw error
  }
}

/**
 * 取得用戶基本資訊(雨林新增)
 * @returns {Promise} API 回應
 */
export const getUserProfile = async () => {
  try {
    const response = await api.get(`/user/profile/`)
    return response.data
  } catch (error) {
    console.error('取得用戶資訊失敗:', error)
    throw error
  }
}