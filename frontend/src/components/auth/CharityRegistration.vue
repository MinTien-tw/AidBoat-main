<template>
  <div class="charity-registration-container">
    <div class="charity-registration">
      <!-- 返回按鈕 -->
      <div class="back-button-container">
        <button @click="goBackToLogin" class="back-button">
          <i class="fas fa-arrow-left"></i>
          返回登入
        </button>
      </div>

      <!-- 頁面標題 -->
      <div class="page-header">
        <h1>慈善團體註冊</h1>
        <p>請填寫以下資訊完成慈善團體註冊</p>
      </div>

      <!-- 步驟導航 -->
      <div class="steps-navigation">
        <div class="step" :class="{ active: currentStep >= 1, completed: currentStep > 1 }">
          <div class="step-number">1</div>
          <div class="step-label">基本資料</div>
        </div>
        <div class="step" :class="{ active: currentStep >= 2, completed: currentStep > 2 }">
          <div class="step-number">2</div>
          <div class="step-label">聯絡資訊</div>
        </div>
        <div class="step" :class="{ active: currentStep >= 3, completed: currentStep > 3 }">
          <div class="step-number">3</div>
          <div class="step-label">團體資訊</div>
        </div>
        <div class="step" :class="{ active: currentStep >= 4, completed: currentStep > 4 }">
          <div class="step-number">4</div>
          <div class="step-label">文件上傳</div>
        </div>
        <div class="step" :class="{ active: currentStep >= 5, completed: currentStep > 5 }">
          <div class="step-number">5</div>
          <div class="step-label">確認提交</div>
        </div>
      </div>

      <!-- 表單內容 -->
      <form @submit.prevent="submitRegistration" class="registration-form">
        <!-- 步驟 1: 基本資料 -->
        <div v-if="currentStep === 1" class="step-content">
          <h3>基本資料</h3>
          <div class="form-group">
            <label>團體名稱 *</label>
            <input 
              v-model="form.groupname" 
              type="text"
              placeholder="請輸入團體完整名稱"
              :class="{ 'error': errors.groupname }"
              @blur="validateField('groupname')"
              required
            >
            <span v-if="errors.groupname" class="error-message">{{ errors.groupname }}</span>
          </div>
          <div class="form-group">
            <label>電子郵件 *</label>
            <input 
              type="email" 
              v-model="form.email" 
              placeholder="請輸入電子郵件地址"
              :class="{ 'error': errors.email }"
              @blur="validateField('email')"
              required
            >
            <span v-if="errors.email" class="error-message">{{ errors.email }}</span>
          </div>
          <div class="form-group">
            <label>帳號 *</label>
            <input 
              type="text" 
              v-model="form.account" 
              placeholder="請輸入帳號"
              :class="{ 'error': errors.account }"
              @blur="validateField('account')"
              required
            >
            <span v-if="errors.account" class="error-message">{{ errors.account }}</span>
          </div>
          <div class="form-group">
            <label>密碼 *</label>
            <div class="password-input">
              <input 
                :type="passwordVisible ? 'text' : 'password'" 
                v-model="form.password" 
                placeholder="請輸入密碼（至少8位）"
                :class="{ 'error': errors.password }"
                @blur="validateField('password')"
                required
              >
              <button type="button" class="password-toggle" @click="togglePassword">
                <i :class="passwordVisible ? 'fas fa-eye-slash' : 'fas fa-eye'"></i>
              </button>
            </div>
            <span v-if="errors.password" class="error-message">{{ errors.password }}</span>
          </div>
          <div class="form-group">
            <label>確認密碼 *</label>
            <div class="password-input">
              <input 
                :type="passwordVisible ? 'text' : 'password'" 
                v-model="form.confirmPassword" 
                placeholder="請再次輸入密碼"
                :class="{ 'error': errors.confirmPassword }"
                @blur="validateField('confirmPassword')"
                required
              >
            </div>
            <span v-if="errors.confirmPassword" class="error-message">{{ errors.confirmPassword }}</span>
          </div>
        </div>

        <!-- 步驟 2: 聯絡資訊 -->
        <div v-if="currentStep === 2" class="step-content">
          <h3>聯絡資訊</h3>
          <div class="form-group">
            <label>聯絡電話 *</label>
            <input 
              v-model="form.phone" 
              type="tel"
              placeholder="請輸入聯絡電話"
              :class="{ 'error': errors.phone }"
              @blur="validateField('phone')"
              required
            >
            <span v-if="errors.phone" class="error-message">{{ errors.phone }}</span>
          </div>
          <div class="form-group">
            <label>地址 *</label>
            <textarea 
              v-model="form.address" 
              placeholder="請輸入完整地址"
              :class="{ 'error': errors.address }"
              @blur="validateField('address')"
              rows="3"
              required
            ></textarea>
            <span v-if="errors.address" class="error-message">{{ errors.address }}</span>
          </div>
          <div class="form-group">
            <label>聯絡人姓名 *</label>
            <input 
              v-model="form.fullname" 
              type="text"
              placeholder="請輸入主要聯絡人姓名"
              :class="{ 'error': errors.fullname }"
              @blur="validateField('fullname')"
              required
            >
            <span v-if="errors.fullname" class="error-message">{{ errors.fullname }}</span>
          </div>
        </div>

        <!-- 步驟 3: 團體資訊 -->
        <div v-if="currentStep === 3" class="step-content">
          <h3>團體資訊</h3>
          <div class="form-group">
            <label>團體類型 *</label>
            <select 
              v-model="form.charityType" 
              :class="{ 'error': errors.charityType }"
              @blur="validateField('charityType')"
              required
            >
              <option value="">請選擇團體類型</option>
              <option value="foundation">財團法人基金會</option>
              <option value="association">社團法人協會</option>
              <option value="welfare">社會福利團體</option>
              <option value="other">其他</option>
            </select>
            <span v-if="errors.charityType" class="error-message">{{ errors.charityType }}</span>
          </div>
          <div class="form-group">
            <label>團體簡介</label>
            <textarea 
              v-model="form.biotext" 
              rows="4"
              placeholder="請簡介團體的宗旨、服務項目等（選填）"
              maxlength="500"
            ></textarea>
            <div class="char-counter">{{ form.biotext.length }}/500</div>
          </div>
          <div class="form-group">
            <label>官方網站</label>
            <input 
              v-model="form.website" 
              type="url"
              placeholder="https://example.com（選填）"
              :class="{ 'error': errors.website }"
              @blur="validateField('website')"
            >
            <span v-if="errors.website" class="error-message">{{ errors.website }}</span>
          </div>
        </div>

        <!-- 步驟 4: 文件上傳 -->
        <div v-if="currentStep === 4" class="step-content">
          <h3>文件上傳</h3>
          <div class="form-group">
            <label>團體Logo</label>
            <div class="file-upload">
              <input 
                type="file" 
                @change="handleLogoUpload" 
                accept="image/*"
                ref="logoInput"
              >
              <div class="upload-preview" v-if="form.logoPreview">
                <img :src="form.logoPreview" alt="Logo預覽">
                <button type="button" class="remove-file" @click="removeLogo">
                  <i class="fas fa-times"></i>
                </button>
              </div>
            </div>
            <small>建議尺寸：200x200px，支援 JPG、PNG 格式</small>
          </div>
          <div class="form-group">
            <label>認證文件 *</label>
            <div class="file-upload">
              <input 
                type="file" 
                @change="handleDocumentUpload" 
                accept=".pdf,.doc,.docx"
                ref="documentInput"
                required
              >
              <div class="upload-preview" v-if="form.documentName">
                <i class="fas fa-file-pdf"></i>
                <span>{{ form.documentName }}</span>
                <button type="button" class="remove-file" @click="removeDocument">
                  <i class="fas fa-times"></i>
                </button>
              </div>
            </div>
            <span v-if="errors.document" class="error-message">{{ errors.document }}</span>
            <small>請上傳政府認證文件或相關證明（PDF、Word 格式）</small>
          </div>
        </div>

        <!-- 步驟 5: 確認提交 -->
        <div v-if="currentStep === 5" class="step-content">
          <h3>確認提交</h3>
          <div class="confirmation-summary">
            <div class="summary-section">
              <h4>基本資料</h4>
              <div class="summary-item">
                <span class="label">團體名稱：</span>
                <span class="value">{{ form.groupname }}</span>
              </div>
              <div class="summary-item">
                <span class="label">電子郵件：</span>
                <span class="value">{{ form.email }}</span>
              </div>
            </div>
            
            <div class="summary-section">
              <h4>聯絡資訊</h4>
              <div class="summary-item">
                <span class="label">聯絡電話：</span>
                <span class="value">{{ form.phone }}</span>
              </div>
              <div class="summary-item">
                <span class="label">地址：</span>
                <span class="value">{{ form.address }}</span>
              </div>
              <div class="summary-item">
                <span class="label">聯絡人：</span>
                <span class="value">{{ form.fullname }}</span>
              </div>
            </div>
            
            <div class="summary-section">
              <h4>團體資訊</h4>
              <div class="summary-item">
                <span class="label">團體類型：</span>
                <span class="value">{{ getCharityTypeLabel(form.charityType) }}</span>
              </div>
              <div class="summary-item" v-if="form.biotext">
                <span class="label">團體簡介：</span>
                <span class="value">{{ form.biotext }}</span>
              </div>
              <div class="summary-item" v-if="form.website">
                <span class="label">官方網站：</span>
                <span class="value">{{ form.website }}</span>
              </div>
            </div>
          </div>
          
          <div class="form-group terms-group">
            <label class="checkbox-label">
              <input type="checkbox" v-model="form.agreeTerms" required>
              <span class="checkmark"></span>
              我同意 <a href="#" @click.prevent="showTerms">服務條款</a> 和 <a href="#" @click.prevent="showPrivacy">隱私政策</a>
            </label>
            <span v-if="errors.agreeTerms" class="error-message">{{ errors.agreeTerms }}</span>
          </div>
        </div>

        <!-- 步驟控制按鈕 -->
        <div class="step-actions">
          <button 
            type="button" 
            v-if="currentStep > 1" 
            @click="prevStep"
            class="btn btn-secondary"
          >
            <i class="fas fa-arrow-left"></i>
            上一步
          </button>
          <button 
            type="button" 
            v-if="currentStep < 5" 
            @click="nextStep"
            class="btn btn-primary"
            :disabled="!canProceed"
          >
            下一步
            <i class="fas fa-arrow-right"></i>
          </button>
          <button 
            type="submit" 
            v-if="currentStep === 5"
            class="btn btn-success"
            :disabled="!form.agreeTerms || loading"
          >
            <span v-if="loading" class="loading-content">
              <i class="fas fa-spinner fa-spin"></i>
              提交中...
            </span>
            <span v-else>
              <i class="fas fa-check"></i>
              提交註冊
            </span>
          </button>
        </div>
      </form>

      <!-- 錯誤訊息 -->
      <div v-if="submitError" class="submit-error">
        <i class="fas fa-exclamation-triangle"></i>
        {{ submitError }}
      </div>
    </div>
  </div>
</template>

<script>
import { ref, reactive, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { charityRegister } from '../../services/auth-api'
import Swal from 'sweetalert2'

export default {
  name: 'CharityRegistration',
  setup() {
    const router = useRouter()
    
    // 狀態
    const currentStep = ref(1)
    const loading = ref(false)
    const passwordVisible = ref(false)
    const submitError = ref('')
    
    // 表單資料
    const form = reactive({
      groupname: '',
      email: '',
      account: '',
      password: '',
      confirmPassword: '',
      phone: '',
      address: '',
      fullname: '',
      charityType: '',
      biotext: '',
      website: '',
      logo: null,
      logoPreview: '',
      document: null,
      documentName: '',
      agreeTerms: false
    })
    
    // 錯誤訊息
    const errors = reactive({
      groupname: '',
      email: '',
      account: '',
      password: '',
      confirmPassword: '',
      phone: '',
      address: '',
      fullname: '',
      charityType: '',
      website: '',
      document: '',
      agreeTerms: ''
    })
    
    // 計算屬性
    const canProceed = computed(() => {
      switch (currentStep.value) {
        case 1:
          return form.groupname && form.email && form.account && form.password && form.confirmPassword && 
                 !errors.groupname && !errors.email && !errors.account && !errors.password && !errors.confirmPassword
        case 2:
          return form.phone && form.address && form.fullname && 
                 !errors.phone && !errors.address && !errors.fullname
        case 3:
          return form.charityType && !errors.charityType
        case 4:
          return form.document && !errors.document
        default:
          return true
      }
    })
    
    // 方法
    const validateField = (fieldName) => {
      errors[fieldName] = ''
      
      switch (fieldName) {
        case 'groupname':
          if (!form.groupname.trim()) {
            errors.groupname = '團體名稱不能為空'
          } else if (form.groupname.length < 2) {
            errors.groupname = '團體名稱至少需要2個字元'
          }
          break
          
        case 'email':
          const emailRegex = /^[^\s@]+@[^\s@]+\.[^\s@]+$/
          if (!form.email) {
            errors.email = '電子郵件不能為空'
          } else if (!emailRegex.test(form.email)) {
            errors.email = '請輸入有效的電子郵件格式'
          }
          break
          
        case 'account':
          if (!form.account) {
            errors.account = '帳號不能為空'
          }
          break
          
        case 'password':
          if (!form.password) {
            errors.password = '密碼不能為空'
          } else if (form.password.length < 8) {
            errors.password = '密碼至少需要8個字元'
          } else if (!/(?=.*[a-z])(?=.*[A-Z])(?=.*\d)/.test(form.password)) {
            errors.password = '密碼需包含大小寫字母和數字'
          }
          break
          
        case 'confirmPassword':
          if (!form.confirmPassword) {
            errors.confirmPassword = '請確認密碼'
          } else if (form.password !== form.confirmPassword) {
            errors.confirmPassword = '兩次輸入的密碼不一致'
          }
          break
          
        case 'phone':
          if (!form.phone) {
            errors.phone = '聯絡電話不能為空'
          } else if (!/^[\d\-\+\(\)\s]+$/.test(form.phone)) {
            errors.phone = '請輸入有效的電話號碼'
          }
          break
          
        case 'address':
          if (!form.address.trim()) {
            errors.address = '地址不能為空'
          } 
          break
          
        case 'fullname':
          if (!form.fullname.trim()) {
            errors.fullname = '聯絡人姓名不能為空'
          }
          break
          
        case 'charityType':
          if (!form.charityType) {
            errors.charityType = '請選擇團體類型'
          }
          break
          
        case 'website':
          if (form.website && !/^https?:\/\/.+/.test(form.website)) {
            errors.website = '請輸入有效的網址格式'
          }
          break
          
        case 'document':
          if (!form.document) {
            errors.document = '請上傳認證文件'
          }
          break
      }
    }
    
    const nextStep = () => {
      if (canProceed.value) {
        currentStep.value++
        submitError.value = ''
      }
    }
    
    const prevStep = () => {
      currentStep.value--
      submitError.value = ''
    }
    
    const togglePassword = () => {
      passwordVisible.value = !passwordVisible.value
    }
    
    const handleLogoUpload = (event) => {
      const file = event.target.files[0]
      if (file) {
        if (file.size > 5 * 1024 * 1024) { // 5MB
          Swal.fire('錯誤', 'Logo檔案大小不能超過5MB', 'error')
          return
        }
        
        form.logo = file
        const reader = new FileReader()
        reader.onload = (e) => {
          form.logoPreview = e.target.result
        }
        reader.readAsDataURL(file)
      }
    }
    
    const removeLogo = () => {
      form.logo = null
      form.logoPreview = ''
      if (this.$refs.logoInput) {
        this.$refs.logoInput.value = ''
      }
    }
    
    const handleDocumentUpload = (event) => {
      const file = event.target.files[0]
      if (file) {
        if (file.size > 10 * 1024 * 1024) { // 10MB
          Swal.fire('錯誤', '文件大小不能超過10MB', 'error')
          return
        }
        
        form.document = file
        form.documentName = file.name
        errors.document = ''
      }
    }
    
    const removeDocument = () => {
      form.document = null
      form.documentName = ''
      if (this.$refs.documentInput) {
        this.$refs.documentInput.value = ''
      }
    }
    
    const getCharityTypeLabel = (value) => {
      const types = {
        foundation: '財團法人基金會',
        association: '社團法人協會',
        welfare: '社會福利團體',
        other: '其他'
      }
      return types[value] || value
    }
    
    const showTerms = () => {
      Swal.fire('服務條款', '這裡是服務條款內容...', 'info')
    }
    
    const showPrivacy = () => {
      Swal.fire('隱私政策', '這裡是隱私政策內容...', 'info')
    }
    
    const submitRegistration = async () => {
      if (!form.agreeTerms) {
        errors.agreeTerms = '請同意服務條款和隱私政策'
        return
      }
      
      loading.value = true
      submitError.value = ''
      
      try {
        // 準備註冊資料，符合後端 API 期望的格式
        const registerData = {
          account: form.account,
          password: form.password,
          usersDetail: {
            address: form.address,
            biotext: form.biotext || '',
            email: form.email,
            filePath: form.document ? form.document.name : '',
            fullname: form.fullname, // 聯絡人姓名
            groupname: form.groupname, // 團體名稱
            phone: form.phone,
            picture: form.logo ? form.logo.name : ''
          }
        }

        const response = await charityRegister(registerData)
        
        if(response.success){
        Swal.fire({
          icon: 'success',
          title: '註冊成功！',
          text: '您的慈善團體註冊申請已提交，我們會盡快審核並通知您。',
          confirmButtonText: '確定'
        }).then(() => {
          router.push('/login')
        })
        }else{
          throw new Error(response.message)
        }
      } catch (error) {
        submitError.value = error.message || '註冊失敗，請稍後再試'
      } finally {
        loading.value = false
      }
    }

    const goBackToLogin = () => {
      router.push('/login')
    }
    
    return {
      currentStep,
      loading,
      passwordVisible,
      submitError,
      form,
      errors,
      canProceed,
      validateField,
      nextStep,
      prevStep,
      togglePassword,
      handleLogoUpload,
      removeLogo,
      handleDocumentUpload,
      removeDocument,
      getCharityTypeLabel,
      showTerms,
      showPrivacy,
      submitRegistration,
      goBackToLogin
    }
  }
}
</script>

<style scoped>
.charity-registration {
  max-width: 800px;
  margin: 0 auto;
  padding: 40px 20px;
  background: rgba(255, 255, 255, 0.95);
  backdrop-filter: blur(8px);
  border-radius: 20px;
  box-shadow: 0 8px 32px rgba(31, 38, 135, 0.15);
  position: relative;
  z-index: 1;
  border: 1px solid rgba(255, 255, 255, 0.18);
  width: 100%;
}

/* 添加背景容器 */
.charity-registration-container {
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, rgba(255, 154, 158, 0.1) 0%, rgba(254, 207, 239, 0.1) 50%, rgba(116, 185, 255, 0.05) 100%);
  padding: 20px;
  position: relative;
  overflow: hidden;
}

.charity-registration-container::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: url('data:image/svg+xml,<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 100 100"><defs><pattern id="hearts" x="0" y="0" width="20" height="20" patternUnits="userSpaceOnUse"><path d="M10 15c-2-3-4-6-4-8 0-3 3-5 4-5s4 2 4 5c0 2-2 5-4 8z" fill="rgba(255,154,158,0.1)"/></pattern></defs><rect width="100" height="100" fill="url(%23hearts)"/></svg>');
  opacity: 0.6;
}

.back-button-container {
  position: absolute;
  top: 20px;
  left: 20px;
  z-index: 10;
}

.back-button {
  background: linear-gradient(135deg, #ff9a9e 0%, #fecfef 100%);
  color: white;
  padding: 10px 18px;
  border-radius: 15px;
  font-size: 14px;
  font-weight: 600;
  display: flex;
  align-items: center;
  gap: 8px;
  border: none;
  transition: all 0.3s ease;
  box-shadow: 0 4px 15px rgba(255, 154, 158, 0.3);
}

.back-button:hover {
  background: linear-gradient(135deg, #ff8a8e 0%, #febfdf 100%);
  transform: translateY(-2px);
  box-shadow: 0 6px 20px rgba(255, 154, 158, 0.4);
}

.page-header {
  text-align: center;
  margin-bottom: 40px;
}

.page-header h1 {
  color: #2c3e50;
  font-size: 2.5rem;
  margin-bottom: 10px;
  font-weight: 700;
  background: linear-gradient(135deg, #ff9a9e 0%, #fecfef 100%);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
}

.page-header p {
  color: #666;
  font-size: 1.1rem;
  margin: 0;
}

.steps-navigation {
  display: flex;
  justify-content: space-between;
  margin-bottom: 40px;
  position: relative;
}

.steps-navigation::before {
  content: '';
  position: absolute;
  top: 25px;
  left: 0;
  right: 0;
  height: 2px;
  background: rgba(225, 229, 233, 0.5);
  z-index: 1;
}

.step {
  display: flex;
  flex-direction: column;
  align-items: center;
  position: relative;
  z-index: 2;
  flex: 1;
}

.step-number {
  width: 50px;
  height: 50px;
  border-radius: 50%;
  background: rgba(255, 255, 255, 0.9);
  border: 2px solid rgba(225, 229, 233, 0.5);
  display: flex;
  align-items: center;
  justify-content: center;
  font-weight: 600;
  color: #7f8c8d;
  margin-bottom: 10px;
  transition: all 0.3s ease;
  backdrop-filter: blur(5px);
}

.step.active .step-number {
  border-color: #ff9a9e;
  background: linear-gradient(135deg, #ff9a9e 0%, #fecfef 100%);
  color: white;
}

.step.completed .step-number {
  border-color: #74b9ff;
  background: linear-gradient(135deg, #74b9ff 0%, #0984e3 100%);
  color: white;
}

.step-label {
  font-size: 14px;
  color: #7f8c8d;
  text-align: center;
  font-weight: 500;
}

.step.active .step-label,
.step.completed .step-label {
  color: #ff9a9e;
  font-weight: 600;
}

.registration-form {
  margin-bottom: 30px;
}

.step-content {
  margin-bottom: 30px;
}

.step-content h3 {
  color: #2c3e50;
  font-size: 1.8rem;
  margin-bottom: 25px;
  padding-bottom: 15px;
  border-bottom: 2px solid #ff9a9e;
}

.form-group {
  margin-bottom: 25px;
}

.form-group label {
  display: block;
  color: #2c3e50;
  font-weight: 600;
  margin-bottom: 8px;
  font-size: 16px;
}

.form-group input,
.form-group select,
.form-group textarea {
  width: 100%;
  padding: 12px 15px;
  border: 2px solid rgba(225, 229, 233, 0.5);
  border-radius: 15px;
  font-size: 16px;
  transition: all 0.3s ease;
  box-sizing: border-box;
  background: rgba(255, 255, 255, 0.9);
  backdrop-filter: blur(5px);
}

.form-group input:focus,
.form-group select:focus,
.form-group textarea:focus {
  outline: none;
  border-color: #ff9a9e;
  box-shadow: 0 0 0 3px rgba(255, 154, 158, 0.2);
  background: rgba(255, 255, 255, 1);
}

.form-group input.error,
.form-group select.error,
.form-group textarea.error {
  border-color: #ff6b6b;
}

.error-message {
  color: #ff6b6b;
  font-size: 14px;
  margin-top: 5px;
  display: block;
}

.password-input {
  position: relative;
}

.password-toggle {
  position: absolute;
  right: 15px;
  top: 50%;
  transform: translateY(-50%);
  background: none;
  border: none;
  color: #7f8c8d;
  cursor: pointer;
  padding: 5px;
}

.password-toggle:hover {
  color: #2c3e50;
}

.char-counter {
  text-align: right;
  color: #7f8c8d;
  font-size: 12px;
  margin-top: 5px;
}

.file-upload {
  position: relative;
}

.file-upload input[type="file"] {
  padding: 10px;
  border: 2px dashed rgba(255, 154, 158, 0.5);
  border-radius: 15px;
  background: rgba(248, 249, 250, 0.8);
  cursor: pointer;
  backdrop-filter: blur(5px);
}

.file-upload input[type="file"]:hover {
  border-color: #ff9a9e;
  background: rgba(255, 154, 158, 0.1);
}

.upload-preview {
  margin-top: 15px;
  padding: 15px;
  background: rgba(248, 249, 250, 0.8);
  border-radius: 15px;
  display: flex;
  align-items: center;
  gap: 10px;
  backdrop-filter: blur(5px);
}

.upload-preview img {
  width: 60px;
  height: 60px;
  object-fit: cover;
  border-radius: 10px;
}

.upload-preview i {
  font-size: 24px;
  color: #7f8c8d;
}

.remove-file {
  background: linear-gradient(135deg, #e74c3c 0%, #c0392b 100%);
  color: white;
  border: none;
  border-radius: 50%;
  width: 24px;
  height: 24px;
  cursor: pointer;
  margin-left: auto;
}

.remove-file:hover {
  background: linear-gradient(135deg, #c0392b 0%, #a93226 100%);
}

.confirmation-summary {
  background: rgba(248, 249, 250, 0.8);
  border-radius: 15px;
  padding: 25px;
  margin-bottom: 25px;
  backdrop-filter: blur(5px);
}

.summary-section {
  margin-bottom: 25px;
}

.summary-section:last-child {
  margin-bottom: 0;
}

.summary-section h4 {
  color: #ff9a9e;
  font-size: 1.2rem;
  margin-bottom: 15px;
  padding-bottom: 8px;
  border-bottom: 1px solid rgba(225, 229, 233, 0.5);
}

.summary-item {
  display: flex;
  margin-bottom: 10px;
  padding: 8px 0;
}

.summary-item .label {
  font-weight: 600;
  color: #2c3e50;
  min-width: 120px;
}

.summary-item .value {
  color: #7f8c8d;
  flex: 1;
}

.terms-group {
  margin-top: 25px;
}

.checkbox-label {
  display: flex;
  align-items: center;
  cursor: pointer;
  font-size: 16px;
  color: #2c3e50;
}

.checkbox-label input[type="checkbox"] {
  margin-right: 10px;
  transform: scale(1.2);
}

.checkbox-label a {
  color: #ff9a9e;
  text-decoration: none;
  margin: 0 5px;
}

.checkbox-label a:hover {
  text-decoration: underline;
}

.step-actions {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding-top: 30px;
  border-top: 1px solid rgba(225, 229, 233, 0.5);
}

.btn {
  padding: 12px 24px;
  border: none;
  border-radius: 15px;
  font-size: 16px;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.3s ease;
  display: flex;
  align-items: center;
  gap: 8px;
}

.btn:disabled {
  opacity: 0.6;
  cursor: not-allowed;
}

.btn-secondary {
  background: rgba(255, 255, 255, 0.9);
  color: #6c757d;
  border: 2px solid rgba(225, 229, 233, 0.5);
  backdrop-filter: blur(5px);
}

.btn-secondary:hover:not(:disabled) {
  background: rgba(255, 255, 255, 1);
  border-color: #6c757d;
  transform: translateY(-2px);
}

.btn-primary {
  background: linear-gradient(135deg, #ff9a9e 0%, #fecfef 100%);
  color: white;
}

.btn-primary:hover:not(:disabled) {
  background: linear-gradient(135deg, #ff8a8e 0%, #febfdf 100%);
  transform: translateY(-2px);
  box-shadow: 0 5px 15px rgba(255, 154, 158, 0.4);
}

.btn-success {
  background: linear-gradient(135deg, #74b9ff 0%, #0984e3 100%);
  color: white;
}

.btn-success:hover:not(:disabled) {
  background: linear-gradient(135deg, #0984e3 0%, #0652dd 100%);
  transform: translateY(-2px);
  box-shadow: 0 5px 15px rgba(116, 185, 255, 0.4);
}

.loading-content {
  display: flex;
  align-items: center;
  gap: 8px;
}

.submit-error {
  background: linear-gradient(135deg, #ff6b6b 0%, #ee5a24 100%);
  color: white;
  padding: 15px;
  border-radius: 15px;
  text-align: center;
  margin-top: 20px;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 10px;
}

small {
  color: #7f8c8d;
  font-size: 12px;
  margin-top: 5px;
  display: block;
}

@media (max-width: 768px) {
  .charity-registration {
    padding: 20px 15px;
    margin: 20px;
  }
  
  .steps-navigation {
    flex-direction: column;
    gap: 20px;
  }
  
  .steps-navigation::before {
    display: none;
  }
  
  .step {
    flex-direction: row;
    gap: 15px;
  }
  
  .step-number {
    margin-bottom: 0;
  }
  
  .step-actions {
    flex-direction: column;
    gap: 15px;
  }
  
  .btn {
    width: 100%;
    justify-content: center;
  }
  
  .summary-item {
    flex-direction: column;
    gap: 5px;
  }
  
  .summary-item .label {
    min-width: auto;
  }
}
</style>