import axios from './api'

// 災害資訊 API Service
export const disasterService = {
  // 取得所有災害資訊
  async getAllDisasters() {
    try {
      const response = await axios.get('/disasters')
      return response.data
    } catch (error) {
      console.error('取得災害資訊失敗:', error)
      throw error
    }
  },

  // 取得災害統計
  async getDisasterStatistics(params = {}) {
    try {
      const response = await axios.get('/disasters/statistics', { params })
      return response.data
    } catch (error) {
      console.error('取得災害統計失敗:', error)
      throw error
    }
  },

  // 取得地區統計
  async getRegionStatistics(params = {}) {
    try {
      const response = await axios.get('/disasters/region-statistics', { params })
      return response.data
    } catch (error) {
      console.error('取得地區統計失敗:', error)
      throw error
    }
  },

  // 從 API 更新災害資訊
  async updateFromApi() {
    try {
      const response = await axios.post('/disasters/update-from-api')
      return response.data
    } catch (error) {
      console.error('從API更新失敗:', error)
      throw error
    }
  },

  // 清理過期資料
  async cleanupExpired() {
    try {
      const response = await axios.post('/disasters/cleanup-expired')
      return response.data
    } catch (error) {
      console.error('清理過期資料失敗:', error)
      throw error
    }
  },

  // 更新災害資訊
  async updateDisaster(id, disasterData) {
    try {
      const response = await axios.put(`/disasters/${id}`, disasterData)
      return response.data
    } catch (error) {
      console.error('更新災害資訊失敗:', error)
      throw error
    }
  },

  // 切換災害狀態
  async toggleDisasterStatus(id) {
    try {
      const response = await axios.patch(`/disasters/${id}/toggle-status`)
      return response.data
    } catch (error) {
      console.error('切換災害狀態失敗:', error)
      throw error
    }
  },

  // 刪除災害資訊
  async deleteDisaster(id) {
    try {
      const response = await axios.delete(`/disasters/${id}`)
      return response.data
    } catch (error) {
      console.error('刪除災害資訊失敗:', error)
      throw error
    }
  },

  // 取得募資需求建議
  async getFundraisingNeeds(id) {
    try {
      const response = await axios.get(`/disasters/${id}/fundraising-needs`)
      return response.data
    } catch (error) {
      console.error('取得募資需求建議失敗:', error)
      throw error
    }
  }
}

export default disasterService
