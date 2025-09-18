<template>
  <div class="charity-profile">
    <!-- 頁面標題區域 -->
    <div class="page-header">
      <div class="header-content">
        <div class="title-section">
          <h1><i class="fas fa-building"></i> 慈善團體個人設定</h1>
          <p>管理您的組織基本資訊、聯絡方式和簡介</p>
        </div>
      </div>
    </div>

    <!-- 主要內容區域 -->
    <div class="main-content">
      <!-- 載入中狀態 -->
      <div v-if="isLoading" class="loading-container">
        <div class="loading-spinner">
          <div class="spinner"></div>
          <p>載入個人資料中...</p>
        </div>
      </div>

      <!-- 表單內容 -->
      <form v-else @submit.prevent="saveProfile" class="profile-form">

                        <!-- 組織基本資訊 -->
        <div class="form-section">
          <div class="section-header">
            <h3><i class="fas fa-info-circle"></i> 基本資訊</h3>
          </div>
          
          <div class="form-grid">
            <div class="form-group">
              <label for="fullname" class="form-label">組織名稱 *</label>
              <input
                type="text"
                class="form-input"
                id="fullname"
                v-model="profile.fullname"
                required
                :class="{ 'error': errors.fullname }"
                placeholder="請輸入組織名稱"
              />
              <div class="error-message" v-if="errors.fullname">
                {{ errors.fullname }}
              </div>
            </div>
            
            <div class="form-group">
              <label for="no" class="form-label">統一編號</label>
              <input
                type="text"
                class="form-input"
                id="no"
                v-model="profile.no"
                placeholder="請輸入統一編號"
              />
            </div>
            
            <div class="form-group">
              <label for="email" class="form-label">聯絡郵箱 *</label>
              <input
                type="email"
                class="form-input"
                id="email"
                v-model="profile.email"
                required
                :class="{ 'error': errors.email }"
                placeholder="請輸入聯絡郵箱"
              />
              <div class="error-message" v-if="errors.email">
                {{ errors.email }}
              </div>
            </div>
            
            <div class="form-group">
              <label for="phone" class="form-label">聯絡電話 *</label>
              <input
                type="tel"
                class="form-input"
                id="phone"
                v-model="profile.phone"
                required
                :class="{ 'error': errors.phone }"
                placeholder="請輸入聯絡電話"
              />
              <div class="error-message" v-if="errors.phone">
                {{ errors.phone }}
              </div>
            </div>
            
            <div class="form-group full-width">
              <label for="address" class="form-label">地址</label>
              <input
                type="text"
                class="form-input"
                id="address"
                v-model="profile.address"
                placeholder="請輸入完整地址"
              />
            </div>
          </div>
        </div>

        <!-- 組織圖片 -->
        <div class="form-section">
          <div class="section-header">
            <h3><i class="fas fa-image"></i> 組織圖片</h3>
          </div>
          
          <div class="image-section">
            <div class="image-preview">
              <img
                v-if="imagePreview"
                :src="imagePreview"
                alt="組織圖片預覽"
                class="preview-image"
              />
              <div v-else class="no-image">
                <i class="fas fa-image"></i>
                <p>尚未上傳圖片</p>
              </div>
            </div>
            
            <div class="image-upload">
              <label for="picture" class="upload-label">
                <i class="fas fa-cloud-upload-alt"></i>
                選擇圖片檔案
              </label>
              <input
                type="file"
                class="file-input"
                id="picture"
                @change="handleImageUpload"
                accept="image/*"
              />
              <p class="upload-hint">支援 JPG、PNG、GIF 格式，建議尺寸 300x300 像素以上</p>
            </div>
          </div>
        </div>

        <!-- 組織簡介 -->
        <div class="form-section">
          <div class="section-header">
            <h3><i class="fas fa-file-alt"></i> 組織簡介</h3>
          </div>
          
          <div class="form-group">
            <label for="biotext" class="form-label">簡介內容</label>
            <textarea
              class="form-textarea"
              id="biotext"
              v-model="profile.biotext"
              rows="5"
              placeholder="請描述您的組織使命、服務項目、成立背景等資訊..."
              maxlength="1000"
            ></textarea>
            <div class="char-counter">
              {{ profile.biotext.length }}/1000 字
            </div>
          </div>
        </div>

        <!-- 按鈕區域 -->
        <div class="form-actions">
          <button
            type="button"
            class="btn btn-secondary"
            @click="resetForm"
          >
            <i class="fas fa-undo"></i>
            重置
          </button>
          
          <button
            type="submit"
            class="btn btn-primary"
            :disabled="isSaving"
          >
            <span v-if="isSaving">
              <i class="fas fa-spinner fa-spin"></i>
              儲存中...
            </span>
            <span v-else>
              <i class="fas fa-save"></i>
              儲存設定
            </span>
          </button>
        </div>
      </form>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import api from '@/services/api'

const router = useRouter()

// 響應式資料
const isLoading = ref(false)
const isSaving = ref(false)
const imagePreview = ref(null)
const originalProfile = ref(null)

const profile = reactive({
  fullname: '',
  email: '',
  phone: '',
  address: '',
  picture: '',
  no: '',
  biotext: ''
})

const errors = reactive({
  fullname: '',
  email: '',
  phone: ''
})

// 載入個人資料
const loadProfile = async () => {
  try {
    isLoading.value = true
    console.log('開始載入，isLoading 設置為:', isLoading.value)
    
         // 從 localStorage 取得用戶資訊
     const userId = localStorage.getItem('user_id')
     const userRole = localStorage.getItem('user_role')
     
     console.log('localStorage 中的值:')
     console.log('user_id:', userId)
     console.log('user_role:', userRole)
     console.log('jwt_token:', localStorage.getItem('jwt_token'))
     
     if (!userId) {
       showError('錯誤', '請先登入')
       router.push('/login')
       return
     }

     // 檢查用戶角色
     if (userRole !== 'CHARITY') {
       showError('權限不足', '此頁面僅供慈善團體使用')
       router.push('/')
       return
     }

          // 取得用戶詳細資料
     console.log('正在調用 API:', `/charity/profile/${userId}`)
     const response = await api.get(`/charity/profile/${userId}`)
     console.log('API 響應:', response)
     
          if (response.data.success) {
       const userData = response.data.data
       console.log('用戶資料:', userData)
       
       // 更新 profile 對象，處理 null 值
       profile.fullname = userData.fullname || ''
       profile.email = userData.email || ''
       profile.phone = userData.phone || ''
       profile.address = userData.address || ''
       profile.no = userData.no || ''
       profile.biotext = userData.biotext || ''
       profile.picture = userData.picture || ''
       
       console.log('更新後的 profile:', profile)
       
       // 如果有圖片，設定預覽
       if (userData.picture && userData.picture.trim() !== '') {
         // 檢查是否已經是完整的 URL 或 Base64
         if (userData.picture.startsWith('http') || userData.picture.startsWith('data:')) {
           imagePreview.value = userData.picture
         } else {
           // 如果是檔案名稱，構建完整的 URL
           imagePreview.value = `/api/charity/image/${userId}`
         }
       } else {
         // 沒有圖片時清空預覽
         imagePreview.value = null
       }
       
       // 儲存原始資料用於重置
       originalProfile.value = JSON.parse(JSON.stringify(profile))
     } else {
       console.error('API 返回失敗:', response.data)
       showError('載入失敗', response.data.message || '載入個人資料失敗')
     }
   } catch (error) {
     console.error('載入個人資料失敗:', error)
     console.error('錯誤詳情:', error.response || error.message)
     showError('載入失敗', '載入個人資料失敗，請稍後再試')
   } finally {
     isLoading.value = false
     console.log('載入完成，isLoading 設置為:', isLoading.value)
   }
}

// 處理圖片上傳
const handleImageUpload = (event) => {
  const file = event.target.files[0]
  if (!file) return

  // 驗證檔案類型
  if (!file.type.startsWith('image/')) {
         showError('檔案錯誤', '請選擇有效的圖片檔案')
    return
  }

  // 驗證檔案大小 (限制 5MB)
  if (file.size > 5 * 1024 * 1024) {
         showError('檔案過大', '圖片檔案大小不能超過 5MB')
    return
  }

  // 建立預覽
  const reader = new FileReader()
  reader.onload = (e) => {
    imagePreview.value = e.target.result
  }
  reader.readAsDataURL(file)

  // 儲存檔案到 profile
  profile.picture = file
}

// 驗證表單
const validateForm = () => {
  let isValid = true
  
  // 清除之前的錯誤
  Object.keys(errors).forEach(key => errors[key] = '')
  
  // 驗證組織名稱
  if (!profile.fullname.trim()) {
    errors.fullname = '請輸入組織名稱'
    isValid = false
  }
  
  // 驗證郵箱
  if (!profile.email.trim()) {
    errors.email = '請輸入聯絡郵箱'
    isValid = false
  } else if (!/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(profile.email)) {
    errors.email = '請輸入有效的郵箱格式'
    isValid = false
  }
  
  // 驗證電話
  if (!profile.phone.trim()) {
    errors.phone = '請輸入聯絡電話'
    isValid = false
  }
  
  return isValid
}

// 儲存個人資料
const saveProfile = async () => {
  if (!validateForm()) {
    return
  }

  try {
    isSaving.value = true
    
    // 準備要傳送的資料
    const formData = new FormData()
    formData.append('fullname', profile.fullname)
    formData.append('email', profile.email)
    formData.append('phone', profile.phone)
    formData.append('address', profile.address || '')
    formData.append('no', profile.no || '')
    formData.append('biotext', profile.biotext || '')
    
    // 如果有新的圖片檔案，加入表單資料
    if (profile.picture instanceof File) {
      formData.append('picture', profile.picture)
    }

         const userId = localStorage.getItem('user_id')
     const response = await api.put(`/charity/profile/${userId}`, formData, {
      headers: {
        'Content-Type': 'multipart/form-data'
      }
    })

    if (response.data.success) {
             showSuccess('成功', '個人資料更新成功！')
      
             // 更新 localStorage 中的用戶資訊
       const userAccount = localStorage.getItem('user_account')
       if (userAccount && userAccount !== profile.fullname) {
         localStorage.setItem('user_account', profile.fullname)
       }
      
      // 重新載入資料
      await loadProfile()
    } else {
             showError('更新失敗', response.data.message || '更新失敗')
    }
  } catch (error) {
    console.error('儲存個人資料失敗:', error)
         showError('儲存失敗', '儲存失敗，請稍後再試')
  } finally {
    isSaving.value = false
  }
}

// 重置表單
const resetForm = () => {
  if (originalProfile.value) {
    Object.assign(profile, originalProfile.value)
    
    // 重置圖片預覽
    if (originalProfile.value.picture && typeof originalProfile.value.picture === 'string') {
      imagePreview.value = originalProfile.value.picture
    } else {
      imagePreview.value = null
    }
  }
  
  // 清除錯誤訊息
  Object.keys(errors).forEach(key => errors[key] = '')
}

// 顯示成功訊息
const showSuccess = (title, message) => {
  // 使用 SweetAlert2 或自定義通知
  if (typeof Swal !== 'undefined') {
    Swal.fire({
      icon: 'success',
      title: title,
      text: message,
      timer: 3000,
      showConfirmButton: false
    })
  } else {
    alert(`${title}: ${message}`)
  }
}

// 顯示錯誤訊息
const showError = (title, message) => {
  // 使用 SweetAlert2 或自定義通知
  if (typeof Swal !== 'undefined') {
    Swal.fire({
      icon: 'error',
      title: title,
      text: message,
      confirmButtonText: '確定'
    })
  } else {
    alert(`${title}: ${message}`)
  }
}

// 頁面載入時取得資料
onMounted(() => {
  console.log('CharityProfile 組件已掛載')
  console.log('初始 profile 值:', profile)
  loadProfile()
})
</script>

<style scoped>
/* 主要容器樣式 */
.charity-profile {
  min-height: 100vh;
  background: #f8f9fc;
  font-family: 'Inter', 'Noto Sans', sans-serif;
}

/* 頁面標題區域 */
.page-header {
  background: white;
  padding: 40px 0;
  margin-bottom: 30px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);
}

.header-content {
  max-width: 1200px;
  margin: 0 auto;
  padding: 0 30px;
}

.title-section h1 {
  font-size: 2.5rem;
  font-weight: 700;
  color: #2c3e50;
  margin: 0 0 12px 0;
  display: flex;
  align-items: center;
  gap: 16px;
}

.title-section h1 i {
  color: #667eea;
  font-size: 2.2rem;
}

.title-section p {
  font-size: 1.1rem;
  color: #6c757d;
  margin: 0;
  font-weight: 400;
}

/* 主要內容區域 */
.main-content {
  max-width: 1200px;
  margin: 0 auto;
  padding: 0 30px;
}

/* 載入中狀態 */
.loading-container {
  display: flex;
  justify-content: center;
  align-items: center;
  min-height: 400px;
}

.loading-spinner {
  text-align: center;
}

.spinner {
  width: 60px;
  height: 60px;
  border: 4px solid #e1e8ed;
  border-top: 4px solid #667eea;
  border-radius: 50%;
  animation: spin 1s linear infinite;
  margin: 0 auto 20px;
}

@keyframes spin {
  0% { transform: rotate(0deg); }
  100% { transform: rotate(360deg); }
}

.loading-spinner p {
  color: #6c757d;
  font-size: 1.1rem;
  margin: 0;
}

/* 調試信息 */
.debug-info {
  background: #e3f2fd;
  border: 1px solid #2196f3;
  border-radius: 8px;
  padding: 16px;
  margin-bottom: 30px;
  font-size: 14px;
  color: #1976d2;
}

/* 表單樣式 */
.profile-form {
  background: white;
  border-radius: 16px;
  padding: 40px;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.08);
  margin-bottom: 30px;
}

.form-section {
  margin-bottom: 40px;
}

.form-section:last-child {
  margin-bottom: 0;
}

.section-header {
  margin-bottom: 24px;
  padding-bottom: 16px;
  border-bottom: 2px solid #f1f3f4;
}

.section-header h3 {
  font-size: 1.4rem;
  font-weight: 600;
  color: #2c3e50;
  margin: 0;
  display: flex;
  align-items: center;
  gap: 12px;
}

.section-header h3 i {
  color: #667eea;
  font-size: 1.2rem;
}

/* 表單網格 */
.form-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 24px;
}

.form-group {
  display: flex;
  flex-direction: column;
}

.form-group.full-width {
  grid-column: 1 / -1;
}

.form-label {
  font-weight: 600;
  color: #2c3e50;
  margin-bottom: 8px;
  font-size: 0.95rem;
}

.form-input,
.form-textarea {
  padding: 14px 16px;
  border: 2px solid #e1e8ed;
  border-radius: 8px;
  font-size: 15px;
  outline: none;
  transition: all 0.3s ease;
  background: #f8f9fa;
  font-family: inherit;
}

.form-input:focus,
.form-textarea:focus {
  border-color: #667eea;
  background: white;
  box-shadow: 0 0 0 4px rgba(102, 126, 234, 0.1);
  transform: translateY(-1px);
}

.form-input:hover,
.form-textarea:hover {
  border-color: #bdc3c7;
  background: white;
}

.form-input.error,
.form-textarea.error {
  border-color: #e74c3c;
  background: #fdf2f2;
}

.error-message {
  color: #e74c3c;
  font-size: 0.875rem;
  margin-top: 6px;
  font-weight: 500;
}

.form-textarea {
  resize: vertical;
  min-height: 120px;
}

.char-counter {
  text-align: right;
  font-size: 0.875rem;
  color: #6c757d;
  margin-top: 8px;
}

/* 圖片區域 */
.image-section {
  display: flex;
  flex-direction: column;
  gap: 20px;
  align-items: center;
}

.image-preview {
  width: 200px;
  height: 200px;
  border: 2px dashed #e1e8ed;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  overflow: hidden;
  background: #f8f9fa;
  transition: all 0.3s ease;
}

.image-preview:hover {
  border-color: #667eea;
  background: #f0f4ff;
}

.preview-image {
  width: 100%;
  height: 100%;
  object-fit: cover;
  border-radius: 10px;
}

.no-image {
  text-align: center;
  color: #6c757d;
}

.no-image i {
  font-size: 3rem;
  margin-bottom: 12px;
  color: #bdc3c7;
}

.no-image p {
  margin: 0;
  font-size: 0.9rem;
}

.image-upload {
  display: flex;
  flex-direction: column;
  gap: 12px;
  align-items: center;
}

.upload-label {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  padding: 8px 16px;
  background: #667eea;
  color: white;
  border-radius: 6px;
  cursor: pointer;
  font-weight: 500;
  font-size: 14px;
  transition: all 0.3s ease;
  text-align: center;
  justify-content: center;
  width: 200px;
}

.upload-label:hover {
  background: #5a6fd8;
  transform: translateY(-1px);
  box-shadow: 0 4px 12px rgba(102, 126, 234, 0.3);
}

.upload-label i {
  font-size: 0.9rem;
}

.file-input {
  display: none;
}

.upload-hint {
  color: #6c757d;
  font-size: 0.875rem;
  margin: 0;
  line-height: 1.5;
}

/* 按鈕區域 */
.form-actions {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding-top: 30px;
  border-top: 2px solid #f1f3f4;
  margin-top: 30px;
}

.btn {
  padding: 14px 28px;
  border: none;
  border-radius: 8px;
  font-size: 15px;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.3s ease;
  display: inline-flex;
  align-items: center;
  gap: 8px;
  text-decoration: none;
}

.btn:disabled {
  opacity: 0.6;
  cursor: not-allowed;
}

.btn-primary {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
}

.btn-primary:hover:not(:disabled) {
  transform: translateY(-2px);
  box-shadow: 0 6px 20px rgba(102, 126, 234, 0.4);
}

.btn-secondary {
  background: #6c757d;
  color: white;
}

.btn-secondary:hover {
  background: #5a6268;
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(108, 117, 125, 0.3);
}

/* 響應式設計 */
@media (max-width: 1024px) {
  .header-content,
  .main-content {
    padding: 0 20px;
  }
  
  .profile-form {
    padding: 30px;
  }
  
  .form-grid {
    gap: 20px;
  }
  
  .image-section {
    gap: 16px;
  }
  
  .image-preview {
    width: 180px;
    height: 180px;
  }
}

@media (max-width: 768px) {
  .page-header {
    padding: 30px 0;
  }
  
  .title-section h1 {
    font-size: 2rem;
  }
  
  .title-section p {
    font-size: 1rem;
  }
  
  .profile-form {
    padding: 20px;
    margin: 0 10px 20px;
  }
  
  .form-grid {
    grid-template-columns: 1fr;
    gap: 20px;
  }
  
  .form-actions {
    flex-direction: column;
    gap: 16px;
  }
  
  .btn {
    width: 100%;
    justify-content: center;
  }
}

@media (max-width: 480px) {
  .header-content,
  .main-content {
    padding: 0 15px;
  }
  
  .profile-form {
    padding: 16px;
    margin: 0 5px 15px;
  }
  
  .title-section h1 {
    font-size: 1.8rem;
  }
  
  .section-header h3 {
    font-size: 1.2rem;
  }
}

/* 動畫效果 */
@keyframes fadeInUp {
  from {
    opacity: 0;
    transform: translateY(30px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

.page-header {
  animation: fadeInUp 0.4s ease-out;
}

.profile-form {
  animation: fadeInUp 0.6s ease-out;
}

.form-section {
  animation: fadeInUp 0.8s ease-out;
}

/* 滾動條樣式 */
.profile-form::-webkit-scrollbar {
  width: 8px;
}

.profile-form::-webkit-scrollbar-track {
  background: #f1f1f1;
  border-radius: 4px;
}

.profile-form::-webkit-scrollbar-thumb {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border-radius: 4px;
}

.profile-form::-webkit-scrollbar-thumb:hover {
  background: linear-gradient(135deg, #5a6fd8 0%, #6a4190 100%);
}
</style>
