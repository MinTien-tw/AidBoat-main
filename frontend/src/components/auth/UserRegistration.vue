<template>
  <div class="user-registration-container">
    <div class="user-registration">
      <!-- 返回按鈕 -->
      <div class="back-button-container">
        <button @click="goBackToLogin" class="back-button">
          <i class="fas fa-arrow-left"></i>
          返回登入
        </button>
      </div>

      <!-- 頁面標題 -->
      <div class="page-header">
        <h1>用戶註冊</h1>
        <p>歡迎加入愛心方舟，讓我們一起為社會公益努力</p>
      </div>

      <!-- 步驟導航 -->
      <div class="steps-navigation">
        <div class="step" :class="{ 'active': currentStep >= 1, 'completed': currentStep > 1 }">
          <div class="step-number">1</div>
          <div class="step-label">Email 驗證</div>
        </div>
        <div class="step-line" :class="{ 'completed': currentStep > 1 }"></div>
        <div class="step" :class="{ 'active': currentStep >= 2, 'completed': currentStep > 2 }">
          <div class="step-number">2</div>
          <div class="step-label">驗證碼確認</div>
        </div>
        <div class="step-line" :class="{ 'completed': currentStep > 2 }"></div>
        <div class="step" :class="{ 'active': currentStep >= 3, 'completed': currentStep > 3 }">
          <div class="step-number">3</div>
          <div class="step-label">完成註冊</div>
        </div>
      </div>

      <!-- 註冊表單 -->
      <form @submit.prevent="handleSubmit" class="registration-form">
        <!-- 第一步：Email 驗證 -->
        <div v-if="currentStep === 1" class="step-content">
          <div class="form-group">
            <label>電子郵件 *</label>
            <div class="email-input-group">
              <input 
                type="email" 
                v-model="form.email" 
                placeholder="請輸入您的電子郵件地址"
                :class="{ 'error': errors.email }"
                @blur="validateField('email')"
                required
              >
              <button 
                type="button" 
                class="send-code-btn"
                @click="sendVerification"
                :disabled="!canSendCode || sendingCode"
              >
                <span v-if="sendingCode">
                  <i class="fas fa-spinner fa-spin"></i>
                  發送中...
                </span>
                <span v-else>
                  <i class="fas fa-paper-plane"></i>
                  發送驗證碼
                </span>
              </button>
            </div>
            <span v-if="errors.email" class="error-message">{{ errors.email }}</span>
            <div v-if="codeSent" class="success-message">
              <i class="fas fa-check-circle"></i>
              驗證碼已發送到您的信箱，請查收
            </div>
          </div>
        </div>

        <!-- 第二步：驗證碼確認 -->
        <div v-if="currentStep === 2" class="step-content">
          <div class="form-group">
            <label>驗證碼 *</label>
            <div class="verification-input-group">
              <input 
                type="text" 
                v-model="form.verificationCode" 
                placeholder="請輸入6位數驗證碼"
                :class="{ 'error': errors.verificationCode }"
                @blur="validateField('verificationCode')"
                maxlength="6"
                required
              >
              <div class="code-info">
                <span>驗證碼已發送到：{{ form.email }}</span>
                <button type="button" class="resend-btn" @click="resendCode" :disabled="resendCountdown > 0">
                  {{ resendCountdown > 0 ? `${resendCountdown}秒後可重發` : '重新發送' }}
                </button>
              </div>
            </div>
            <span v-if="errors.verificationCode" class="error-message">{{ errors.verificationCode }}</span>
          </div>
        </div>

        <!-- 第三步：完整註冊 -->
        <div v-if="currentStep === 3" class="step-content">
          <div class="form-group">
            <label>帳號 *</label>
            <input 
              v-model="form.account" 
              type="text"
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
            <label>姓名 *</label>
            <input 
              v-model="form.fullname" 
              type="text"
              placeholder="請輸入您的姓名"
              :class="{ 'error': errors.fullname }"
              @blur="validateField('fullname')"
              required
            >
            <span v-if="errors.fullname" class="error-message">{{ errors.fullname }}</span>
          </div>

          <div class="form-group terms-group">
            <label class="checkbox-label">
              <input type="checkbox" v-model="form.agreeTerms" required/>
              我同意 <a href="#" @click.prevent="showTerms">服務條款</a> 和 <a href="#" @click.prevent="showPrivacy">隱私政策</a>
            </label>
            <span v-if="errors.agreeTerms" class="error-message">{{ errors.agreeTerms }}</span>
          </div>
        </div>

        <!-- 步驟按鈕 -->
        <div class="step-actions">
          <button 
            v-if="currentStep > 1" 
            type="button" 
            class="btn btn-secondary"
            @click="prevStep"
          >
            <i class="fas fa-arrow-left"></i>
            上一步
          </button>
          
          <button 
            v-if="currentStep === 2" 
            type="button" 
            class="btn btn-primary"
            @click="nextStep"
            :disabled="!canProceed"
          >
            下一步
            <i class="fas fa-arrow-right"></i>
          </button>
          
          <button 
            v-if="currentStep === 3" 
            type="submit" 
            class="btn btn-success"
            :disabled="!canSubmit || loading"
          >
            <span v-if="loading" class="loading-content">
              <i class="fas fa-spinner fa-spin"></i>
              註冊中...
            </span>
            <span v-else>
              <i class="fas fa-user-plus"></i>
              立即註冊
            </span>
          </button>
        </div>
      </form>

      <!-- 錯誤訊息 -->
      <div v-if="submitError" class="submit-error">
        <i class="fas fa-exclamation-triangle"></i>
        {{ submitError }}
      </div>

      <!-- 登入連結 -->
      <div class="login-link">
        已有帳號？ <a href="/login">立即登入</a>
      </div>
    </div>
  </div>
</template>

<script>
import { ref, reactive, computed } from 'vue'
import { useRouter } from 'vue-router'
import Swal from 'sweetalert2'
import { sendVerificationCode, verifyVerificationCode, register } from '../../services/auth-api'

export default {
  name: 'UserRegistration',
  setup() {
    const router = useRouter()
    
    // 狀態
    const currentStep = ref(1)
    const loading = ref(false)
    const passwordVisible = ref(false)
    const submitError = ref('')
    const sendingCode = ref(false)
    const codeSent = ref(false)
    const resendCountdown = ref(0)
    
    // 表單資料
    const form = reactive({
      email: '',
      verificationCode: '',
      account: '',
      password: '',
      confirmPassword: '',
      phone: '',
      fullname: '',
      agreeTerms: false
    })
    
    // 錯誤訊息
    const errors = reactive({
      email: '',
      verificationCode: '',
      account: '',
      password: '',
      confirmPassword: '',
      phone: '',
      fullname: '',
      agreeTerms: ''
    })
    
    // 計算屬性
    const canSendCode = computed(() => {
      return form.email && !errors.email
    })
    
    const canProceed = computed(() => {
      switch (currentStep.value) {
        case 1:
          return form.email && !errors.email && codeSent.value
        case 2:
          return form.verificationCode && !errors.verificationCode
        default:
          return false
      }
    })
    
    const canSubmit = computed(() => {
      return form.account && form.password && form.confirmPassword && 
             form.phone && form.fullname && form.agreeTerms &&
             !errors.account && !errors.password && !errors.confirmPassword &&
             !errors.phone && !errors.fullname
    })
    
    // 方法
    const validateField = (fieldName) => {
      errors[fieldName] = ''
      
      switch (fieldName) {
        case 'email':
          const emailRegex = /^[^\s@]+@[^\s@]+\.[^\s@]+$/
          if (!form.email) {
            errors.email = '電子郵件不能為空'
          } else if (!emailRegex.test(form.email)) {
            errors.email = '請輸入有效的電子郵件格式'
          }
          break
          
        case 'verificationCode':
          if (!form.verificationCode) {
            errors.verificationCode = '驗證碼不能為空'
          } else if (!/^\d{6}$/.test(form.verificationCode)) {
            errors.verificationCode = '請輸入6位數驗證碼'
          }
          break
          
        case 'account':
          if (!form.account.trim()) {
            errors.account = '帳號不能為空'
          } else if (form.account.length < 3) {
            errors.account = '帳號至少需要3個字元'
          } else if (!/^[a-zA-Z0-9_]+$/.test(form.account)) {
            errors.account = '帳號只能包含英文字母、數字和底線'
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
          
        case 'fullname':
          if (!form.fullname.trim()) {
            errors.fullname = '姓名不能為空'
          } else if (form.fullname.length < 2) {
            errors.fullname = '姓名至少需要2個字元'
          }
          break
      }
    }
    
    // 發送驗證碼
    const sendVerification = async () => {
      if (!canSendCode.value) return
      
      sendingCode.value = true
      try {
        const result = await sendVerificationCode(form.email)
        
        if (result.success) {
          codeSent.value = true
          startResendCountdown()
          
          // 自動跳轉到下一步
          currentStep.value = 2
          
          Swal.fire({
            icon: 'success',
            title: '驗證碼已發送',
            text: '請檢查您的信箱並輸入驗證碼',
            confirmButtonText: '確定'
          })

        } else {
          throw new Error(result.message)
        }
        
      } catch (error) {
        Swal.fire({
          icon: 'error',
          title: '發送失敗',
          text: error.message || '發送驗證碼失敗，請稍後再試',
          confirmButtonText: '確定'
        })
      } finally {
        sendingCode.value = false
      }
    }
    
    const startResendCountdown = () => {
      resendCountdown.value = 60
      const timer = setInterval(() => {
        resendCountdown.value--
        if (resendCountdown.value <= 0) {
          clearInterval(timer)
        }
      }, 1000)
    }
    
    const resendCode = () => {
      if (resendCountdown.value > 0) return
      sendVerification()
      Swal.fire({
        icon: 'success',
        title: '驗證碼已發送',
        text: '請檢查您的信箱並輸入驗證碼',
        confirmButtonText: '確定'
      })
    }
    
    const nextStep = async () => {
      if (currentStep.value === 2) {
        // 驗證驗證碼
        try {
          const response = await fetch('/api/email/verify-code', {
            method: 'POST',
            headers: {
              'Content-Type': 'application/json',
            },
            body: JSON.stringify({ 
              email: form.email, 
              code: form.verificationCode 
            })
          })
          
          const result = await response.json()
          
          if (result.success) {
            currentStep.value++
            Swal.fire({
              icon: 'success',
              title: '驗證成功',
              text: '驗證碼正確，請完成註冊',
              confirmButtonText: '確定'
            })
          } else {
            throw new Error(result.message)
          }
        } catch (error) {
          Swal.fire({
            icon: 'error',
            title: '驗證失敗',
            text: error.message || '驗證碼不正確，請重新輸入',
            confirmButtonText: '確定'
          })
          return
        }
      } else if (currentStep.value < 3 && canProceed.value) {
        currentStep.value++
      }
    }
    
    const prevStep = () => {
      if (currentStep.value > 1) {
        currentStep.value--
      }
    }
    
    const togglePassword = () => {
      passwordVisible.value = !passwordVisible.value
    }
    
    const showTerms = () => {
      Swal.fire('服務條款', '這裡是服務條款內容...', 'info')
    }
    
    const showPrivacy = () => {
      Swal.fire('隱私政策', '這裡是隱私政策內容...', 'info')
    }
    
    const handleSubmit = async () => {
      if (!form.agreeTerms) {
        errors.agreeTerms = '請同意服務條款和隱私政策'
        return
      }
      
      loading.value = true
      submitError.value = ''
      
      try {
        // 重新組織數據格式以符合後端期望
        const registerData = {
          account: form.account,
          password: form.password,
          usersDetail: {
            fullname: form.fullname,
            email: form.email,
            phone: form.phone
          }
        }
        
        console.log('發送的註冊數據:', registerData)
        const response = await register(registerData)
        console.log('後端回應:', response)
        
        if (response.success) {
          Swal.fire({
            icon: 'success',
            title: '註冊成功！',
            text: '歡迎加入愛心方舟，請使用您的帳號密碼登入。',
            confirmButtonText: '確定'
          }).then(() => {
            router.push('/login')
          })
        } else {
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
      sendingCode,
      codeSent,
      resendCountdown,
      form,
      errors,
      canSendCode,
      canProceed,
      canSubmit,
      validateField,
      sendVerification,
      resendCode,
      nextStep,
      prevStep,
      togglePassword,
      showTerms,
      showPrivacy,
      handleSubmit,
      goBackToLogin
    }
  }
}
</script>

<style scoped>
.user-registration {
  max-width: 600px;
  margin: 0 auto;
  padding: 40px 20px;
  background: rgba(255, 255, 255, 0.95);
  backdrop-filter: blur(10px);
  border-radius: 20px;
  box-shadow: 0 10px 30px rgba(0, 0, 0, 0.1);
  position: relative;
  z-index: 1;
  border: 1px solid rgba(255, 255, 255, 0.2);
}

/* 添加背景容器 */
.user-registration-container {
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  background: #FFE9EC;
  padding: 20px;
  position: relative;
  overflow: hidden;
}

.user-registration-container::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: url('data:image/svg+xml,<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 100 100"><defs><pattern id="hearts" x="0" y="0" width="20" height="20" patternUnits="userSpaceOnUse"><path d="M10 15c-2-3-4-6-4-8 0-3 3-5 4-5s4 2 4 5c0 2-2 5-4 8z" fill="rgba(0,0,0,0.05)"/></pattern></defs><rect width="100" height="100" fill="url(%23hearts)"/></svg>');
  opacity: 0.4;
}

.back-button-container {
  position: absolute;
  top: 20px;
  left: 20px;
  z-index: 10;
}

.back-button {
  background: linear-gradient(135deg, #ff69b4 0%, #ffb6c1 100%);
  color: white;
  padding: 8px 15px;
  border-radius: 12px;
  font-size: 14px;
  font-weight: 600;
  display: flex;
  align-items: center;
  gap: 8px;
  border: none;
  transition: all 0.3s ease;
  box-shadow: 0 3px 10px rgba(255, 105, 180, 0.3);
}

.back-button:hover {
  background: linear-gradient(135deg, #ff1493 0%, #ff69b4 100%);
  transform: translateY(-2px);
  box-shadow: 0 5px 15px rgba(255, 105, 180, 0.4);
}

.page-header {
  text-align: center;
  margin-bottom: 30px;
  margin-top: 20px;
}

.page-header h1 {
  color: #2c3e50;
  font-size: 2.5rem;
  margin-bottom: 10px;
  font-weight: 600;
}

.page-header p {
  color: #7f8c8d;
  font-size: 1.1rem;
  margin: 0;
}

/* 步驟導航樣式 */
.steps-navigation {
  display: flex;
  align-items: center;
  justify-content: center;
  margin-bottom: 40px;
  gap: 20px;
}

.step {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 8px;
}

.step-number {
  width: 40px;
  height: 40px;
  border-radius: 50%;
  background: #e1e8ed;
  color: #7f8c8d;
  display: flex;
  align-items: center;
  justify-content: center;
  font-weight: 600;
  font-size: 18px;
  transition: all 0.3s ease;
}

.step.active .step-number {
  background: #ff69b4;
  color: white;
}

.step.completed .step-number {
  background: #ff1493;
  color: white;
}

.step-label {
  font-size: 14px;
  color: #7f8c8d;
  font-weight: 500;
}

.step.active .step-label {
  color: #2c3e50;
  font-weight: 600;
}

.step.completed .step-label {
  color: #27ae60;
  font-weight: 600;
}

.step-line {
  width: 60px;
  height: 3px;
  background: #e1e8ed;
  border-radius: 2px;
  transition: background 0.3s ease;
}

.step-line.completed {
  background: #27ae60;
}

.registration-form {
  margin-bottom: 30px;
}

.step-content {
  min-height: 300px;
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

.form-group input {
  width: 100%;
  padding: 12px 15px;
  border: 2px solid #e1e8ed;
  border-radius: 8px;
  font-size: 16px;
  transition: all 0.3s ease;
  box-sizing: border-box;
}

.form-group input:focus {
  outline: none;
  border-color: #8bc34a;
  box-shadow: 0 0 0 3px rgba(139, 195, 74, 0.1);
}

.form-group input.error {
  border-color: #ff6b6b;
}

.error-message {
  color: #ff6b6b;
  font-size: 14px;
  margin-top: 5px;
  display: block;
}

.success-message {
  color: #27ae60;
  font-size: 14px;
  margin-top: 5px;
  display: flex;
  align-items: center;
  gap: 8px;
}

/* Email 輸入組樣式 */
.email-input-group {
  display: flex;
  gap: 10px;
}

.email-input-group input {
  flex: 1;
}

.send-code-btn {
  padding: 12px 20px;
  background: linear-gradient(135deg, #ff69b4 0%, #ffb6c1 100%);
  color: white;
  border: none;
  border-radius: 12px;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.3s ease;
  white-space: nowrap;
  min-width: 120px;
  box-shadow: 0 3px 10px rgba(255, 105, 180, 0.3);
}

.send-code-btn:hover:not(:disabled) {
  background: #7cb342;
}

.send-code-btn:disabled {
  background: #bdc3c7;
  cursor: not-allowed;
}

/* 驗證碼輸入組樣式 */
.verification-input-group {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.code-info {
  display: flex;
  justify-content: space-between;
  align-items: center;
  font-size: 14px;
  color: #7f8c8d;
}

.resend-btn {
  background: none;
  border: none;
  color: #ff69b4;
  cursor: pointer;
  font-size: 14px;
  text-decoration: underline;
  font-weight: 600;
}

.resend-btn:hover:not(:disabled) {
  color: #ff1493;
}

.resend-btn:disabled {
  color: #bdc3c7;
  cursor: not-allowed;
  text-decoration: none;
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

.terms-group {
  margin-top: 25px;
}

.checkbox-label {
  display: flex;
  align-items: center;
  cursor: pointer;
  font-size: 16px;
  color: #2c3e50;
  line-height: 1.4;
}

.checkbox-label input[type="checkbox"] {
  margin: 0;
  margin-right: 10px;
  width: 18px;
  height: 18px;
  flex-shrink: 0;
}

.checkbox-label a {
  color: #ff69b4;
  text-decoration: none;
  margin: 0 5px;
}

.checkbox-label a:hover {
  text-decoration: underline;
}

/* 步驟按鈕樣式 */
.step-actions {
  display: flex;
  justify-content: center;
  gap: 20px;
  margin-top: 40px;
}

.btn {
  padding: 15px 30px;
  border: none;
  border-radius: 8px;
  font-size: 16px;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.3s ease;
  display: inline-flex;
  align-items: center;
  gap: 8px;
  min-width: 140px;
  justify-content: center;
}

.btn:disabled {
  opacity: 0.6;
  cursor: not-allowed;
}

.btn-primary {
  background: linear-gradient(135deg, #ff69b4 0%, #ffb6c1 100%);
  color: white;
}

.btn-primary:hover:not(:disabled) {
  background: linear-gradient(135deg, #ff1493 0%, #ff69b4 100%);
  transform: translateY(-2px);
  box-shadow: 0 5px 15px rgba(255, 105, 180, 0.3);
}

.btn-secondary {
  background: #95a5a6;
  color: white;
}

.btn-secondary:hover:not(:disabled) {
  background: #7f8c8d;
  transform: translateY(-2px);
  box-shadow: 0 5px 15px rgba(149, 165, 166, 0.3);
}

.btn-success {
  background: linear-gradient(135deg, #ff1493 0%, #ff69b4 100%);
  color: white;
}

.btn-success:hover:not(:disabled) {
  background: linear-gradient(135deg, #c71585 0%, #ff1493 100%);
  transform: translateY(-2px);
  box-shadow: 0 5px 15px rgba(255, 20, 147, 0.3);
}

.loading-content {
  display: flex;
  align-items: center;
  gap: 8px;
}

.submit-error {
  background: #ff6b6b;
  color: white;
  padding: 15px;
  border-radius: 8px;
  text-align: center;
  margin-top: 20px;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 10px;
}

.login-link {
  text-align: center;
  margin-top: 20px;
  color: #7f8c8d;
  font-size: 14px;
}

.login-link a {
  color: #ff69b4;
  text-decoration: none;
  font-weight: 600;
}

.login-link a:hover {
  text-decoration: underline;
}

@media (max-width: 768px) {
  .user-registration {
    padding: 20px 15px;
    margin: 20px;
  }
  
  .page-header h1 {
    font-size: 2rem;
  }
  
  .steps-navigation {
    gap: 15px;
  }
  
  .step-line {
    width: 40px;
  }
  
  .email-input-group {
    flex-direction: column;
  }
  
  .send-code-btn {
    width: 100%;
  }
  
  .step-actions {
    flex-direction: column;
    align-items: center;
  }
  
  .btn {
    width: 100%;
    min-width: auto;
  }
}
</style>
