import axios from './api'

/**
 * 取得基本統計數據
 */
export async function getBasicStats() {
  try {
    const response = await axios.get('/admin/stats/basic')
    return response.data
  } catch (error) {
    console.error('取得統計數據失敗:', error)
    throw error
  }
}
