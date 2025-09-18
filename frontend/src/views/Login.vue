<template>
  <div class="login-container">
    <div class="login-card">
      <!-- 動態標題 -->
      <div class="login-header">
        <div class="logo">
          <i class="fas fa-heart"></i>
        </div>
        <h1>{{ currentRoleInfo.title }}</h1>
        <p>{{ currentRoleInfo.subtitle }}</p>
      </div>

      <!-- 角色選擇按鈕 -->
      <div class="role-selection">
        <button
          v-for="role in roles"
          :key="role.value"
          :class="['role-btn', { active: selectedRole === role.value }]"
          @click="selectRole(role.value)"
        >
          <i :class="role.icon"></i>
          <span>{{ role.label }}</span>
        </button>
      </div>

      <!-- 訪客登入按鈕 -->
      <div class="guest-login-section">
        <button class="guest-btn" @click="guestLogin">
          <i class="fas fa-user-secret"></i>
          <span>訪客</span>
        </button>
      </div>

      <!-- 登入表單 -->
      <form @submit.prevent="handleLogin" class="login-form">
        <!-- 一般用戶登入欄位 -->
        <div v-if="selectedRole === 'USER'" class="user-login-fields">
          <div class="form-group">
            <label for="account">用戶帳號</label>
            <div class="input-wrapper">
              <i class="fas fa-user input-icon"></i>
              <input
                id="account"
                v-model="loginForm.account"
                type="text"
                placeholder="請輸入用戶帳號或電子郵件"
                required
              />
            </div>
            <small class="form-help">可使用帳號名稱或電子郵件登入</small>
          </div>
        </div>

        <!-- 慈善機構登入欄位 -->
        <div v-else-if="selectedRole === 'CHARITY'" class="charity-login-fields">
          <div class="form-group">
            <label for="account">機構帳號</label>
            <div class="input-wrapper">
              <i class="fas fa-building input-icon"></i>
              <input
                id="account"
                v-model="loginForm.account"
                type="text"
                placeholder="請輸入機構帳號"
                required
              />
            </div>
            <small class="form-help">請輸入您的機構帳號</small>
          </div>
        </div>

        <!-- 通用密碼欄位 -->
        <div class="form-group">
          <label for="password">密碼</label>
          <div class="input-wrapper">
            <i class="fas fa-lock input-icon"></i>
            <input
              id="password"
              v-model="loginForm.password"
              type="password"
              :placeholder="currentRoleInfo.passwordPlaceholder"
              required
            />
            <button type="button" class="password-toggle" @click="togglePassword">
              <i :class="passwordVisible ? 'fas fa-eye-slash' : 'fas fa-eye'"></i>
            </button>
          </div>
        </div>

        <!-- 驗證碼欄位 -->
        <div class="form-group">
          <label for="captcha">驗證碼</label>
          <div class="captcha-wrapper">
            <div class="input-wrapper captcha-input">
              <i class="fas fa-shield-alt input-icon"></i>
              <input
                id="captcha"
                v-model="loginForm.captcha"
                type="text"
                placeholder="請輸入驗證碼"
                maxlength="4"
                required
              />
            </div>
            <div class="captcha-image-container">
              <img 
                v-if="captchaImage" 
                :src="captchaImage" 
                alt="驗證碼" 
                class="captcha-image"
                @click="refreshCaptchaImage"
                title="點擊刷新驗證碼"
              />
              <div v-else class="captcha-placeholder" @click="generateCaptchaImage">
                <i class="fas fa-image"></i>
                <span>點擊生成驗證碼</span>
              </div>
            </div>
          </div>
          <small class="form-help">請輸入上方圖片中的驗證碼，點擊圖片可刷新</small>
        </div>

        
        <!-- 登入按鈕 -->
        <div class="login-button-wrapper">
          <button type="submit" class="login-btn" :disabled="loading">
            <span v-if="loading" class="loading-content">
              <i class="fas fa-spinner fa-spin"></i>
              登入中...
            </span>
            <span v-else class="btn-content">
              <i class="fas fa-sign-in-alt"></i>
              {{ currentRoleInfo.loginButtonText }}
            </span>
          </button>
        </div>
      </form>
      
      <!-- 註冊連結 -->
      <div class="register-section">
        
        <p><a class="forgot-password" href="#" @click.prevent="forgotPassword">忘記密碼？</a>還沒有帳號？</p>
        <div class="register-links">
          <a v-if="selectedRole === 'USER'" href="/user/register" class="register-link">
            註冊用戶帳號
          </a>
          <a v-else-if="selectedRole === 'CHARITY'" href="/charity/register" class="register-link">
            註冊慈善機構
          </a>
        </div>
      </div>

      <!-- 錯誤訊息 -->
      <div v-if="errorMessage" class="error-message">
        <i class="fas fa-exclamation-triangle"></i>
        {{ errorMessage }}
      </div>

      <!-- 頁腳資訊 -->
      <div class="login-footer">
        <p>愛心方舟 - 讓愛心傳遞到每個角落</p>
      </div>
    </div>
  </div>
</template>

<script>
import { ref, reactive, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { login, generateCaptcha, refreshCaptcha, verifyCaptcha } from '../services/auth-api'
import Swal from 'sweetalert2'

export default {
  name: 'Login',
  setup() {
    const router = useRouter()
    
    // 角色選項
    const roles = [
      { 
        value: 'USER', 
        label: '一般用戶', 
        icon: 'fas fa-user',
        title: '用戶登入',
        subtitle: '歡迎來到愛心方舟，請登入您的帳號',
        accountLabel: '用戶帳號',
        accountPlaceholder: '請輸入用戶帳號或電子郵件',
        passwordPlaceholder: '請輸入密碼',
        loginButtonText: '用戶登入'
      },
      { 
        value: 'CHARITY', 
        label: '慈善機構', 
        icon: 'fas fa-hands-helping',
        title: '慈善機構登入',
        subtitle: '歡迎來到愛心方舟，慈善機構後台管理系統',
        accountLabel: '機構帳號',
        accountPlaceholder: '請輸入機構統一編號或帳號',
        passwordPlaceholder: '請輸入機構密碼',
        loginButtonText: '機構登入'
      },
    ]

    // 狀態
    const selectedRole = ref('USER')
    const loading = ref(false)
    const errorMessage = ref('')
    const passwordVisible = ref(false)

         // 登入表單
     const loginForm = reactive({
       account: '',
       password: '',
       captcha: '',
       role: 'USER'
     })

    // 驗證碼相關
    const captchaImage = ref('')
    const captchaSessionId = ref('')

    // 計算當前角色的資訊
    const currentRoleInfo = computed(() => {
      return roles.find(role => role.value === selectedRole.value)
    })

         // 選擇角色
     const selectRole = (role) => {
       selectedRole.value = role
       loginForm.role = role
       // 清空表單和錯誤訊息
       loginForm.account = ''
       loginForm.password = ''
       loginForm.captcha = ''
       errorMessage.value = ''
       // 重新生成驗證碼
       generateCaptchaImage()
     }

    // 切換密碼顯示
    const togglePassword = () => {
      passwordVisible.value = !passwordVisible.value
      const passwordInput = document.getElementById('password')
      if (passwordInput) {
        passwordInput.type = passwordVisible.value ? 'text' : 'password'
      }
    }

    // 忘記密碼
    const forgotPassword = () => {
      Swal.fire('提示', '密碼重置功能開發中', 'info')
    }

    // 生成驗證碼
    const generateCaptchaImage = async () => {
      try {
        const response = await generateCaptcha(captchaSessionId.value || null)
        if (response.success) {
          captchaImage.value = response.captchaImage
          captchaSessionId.value = response.sessionId
        } else {
          console.error('生成驗證碼失敗:', response.message)
        }
      } catch (error) {
        console.error('生成驗證碼失敗:', error)
      }
    }

    // 刷新驗證碼
    const refreshCaptchaImage = async () => {
      if (!captchaSessionId.value) { await generateCaptchaImage(); return }
      try {
        const response = await refreshCaptcha(captchaSessionId.value)
        if (response.success) {
          captchaImage.value = response.captchaImage
          loginForm.captcha = '' // 清空輸入的驗證碼
        } else {
          console.error('刷新驗證碼失敗:', response.message)
        }
      } catch (error) {
        console.error('刷新驗證碼失敗:', error)
      }
    }

    // 訪客登入
    const guestLogin = () => {
      Swal.fire({
        title: '訪客模式',
        text: '您將以訪客身份進入前台首頁，可以瀏覽內容但無法進行捐贈等操作',
        icon: 'info',
        showCancelButton: true,
        confirmButtonText: '確定進入',
        cancelButtonText: '取消',
        confirmButtonColor: '#ff69b4',
        cancelButtonColor: '#6c757d'
      }).then((result) => {
        if (result.isConfirmed) {
          // 導向前台首頁
          router.push('/')
        }
      })
    }

    

    

    // 處理登入
    const handleLogin = async () => {
      // 驗證表單
      if (!loginForm.account || !loginForm.password || !loginForm.captcha) {
        errorMessage.value = '請填寫完整資訊'
        return
      }

      if (!captchaSessionId.value) {
        errorMessage.value = '請先生成驗證碼'
        return
      }

      loading.value = true
      errorMessage.value = ''

      try {
        // 先驗證驗證碼
        const captchaData = await verifyCaptcha(captchaSessionId.value, loginForm.captcha)
        if (!captchaData.success || !captchaData.valid) {
          errorMessage.value = '驗證碼錯誤，請重新輸入'
          await refreshCaptchaImage()
          loading.value = false
          return
        }

        // 驗證碼正確，進行登入
        const response = await login(loginForm.account, loginForm.password, selectedRole.value)
        
        if (response.success) {
          // 登入成功
          const { token, account, role, id } = response.data
          
          // 儲存登入資訊
          localStorage.setItem('jwt_token', token)
          localStorage.setItem('user_role', role)
          localStorage.setItem('user_account', account)
          localStorage.setItem('user_id', id)
          
          
          
          // 顯示成功訊息
          Swal.fire({
            icon: 'success',
            title: '登入成功',
            text: `歡迎回來，${account}`,
            timer: 1500,
            showConfirmButton: false
          })
          
          // 根據角色導向不同頁面
          if (role === 'ADMIN') {
            router.push('/superadmin/coupon')
          } else if (role === 'CHARITY') {
            router.push('/admin/dashboard')
          } else {
            router.push('/')
          }
        } else {
          errorMessage.value = response.message
          await refreshCaptchaImage() // 登入失敗時刷新驗證碼
        }
      } catch (error) {
        if (!errorMessage.value) {
          errorMessage.value = error.message
        } else {
          errorMessage.value = '登入失敗，請稍後再試'
        }
        await refreshCaptchaImage() // 登入失敗時刷新驗證碼
      } finally {
        loading.value = false
      }
    }

    // 生命週期
    onMounted(() => {
      // 組件掛載時生成驗證碼
      generateCaptchaImage()
    })

         return {
       roles,
       selectedRole,
       loading,
       errorMessage,
       passwordVisible,
       loginForm,
       captchaImage,
       captchaSessionId,
       currentRoleInfo,
       selectRole,
       handleLogin,
       togglePassword,
       forgotPassword,
       guestLogin,
       generateCaptchaImage,
       refreshCaptchaImage
     }
  }
}
</script>

<style scoped>
.login-container {
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  background: #FFE9EC;
  padding: 20px;
  position: relative;
  overflow: hidden;
}

.login-container::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: url('data:image/svg+xml,<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 100 100"><defs><pattern id="hearts" x="0" y="0" width="20" height="20" patternUnits="userSpaceOnUse"><path d="M10 15c-2-3-4-6-4-8 0-3 3-5 4-5s4 2 4 5c0 2-2 5-4 8z" fill="rgba(0,0,0,0.05)"/></pattern></defs><rect width="100" height="100" fill="url(%23hearts)"/></svg>');
  opacity: 0.4;
}

.login-card {
  background: rgba(255, 255, 255, 0.98);
  backdrop-filter: blur(15px);
  border-radius: 25px;
  padding: 40px;
  box-shadow: 0 15px 40px rgba(255, 105, 180, 0.15), 0 5px 15px rgba(0, 0, 0, 0.08);
  width: 100%;
  max-width: 450px;
  position: relative;
  z-index: 1;
  border: 2px solid rgba(255, 182, 193, 0.3);
}

.login-header {
  text-align: center;
  margin-bottom: 30px;
}

.logo {
  font-size: 3rem;
  color: #ff69b4;
  margin-bottom: 15px;
}

.login-header h1 {
  color: #2c3e50;
  margin-bottom: 10px;
  font-size: 2rem;
  font-weight: 600;
}

.login-header p {
  color: #7f8c8d;
  margin: 0;
  font-size: 1rem;
}

.role-selection {
  display: flex;
  gap: 15px;
  margin-bottom: 30px;
  justify-content: center;
}

.role-btn {
  padding: 12px 20px;
  border: 2px solid rgba(255, 182, 193, 0.4);
  border-radius: 15px;
  background: rgba(255, 255, 255, 0.9);
  color: #ff69b4;
  cursor: pointer;
  transition: all 0.3s ease;
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 8px;
  min-width: 100px;
  backdrop-filter: blur(5px);
}

.role-btn:hover {
  border-color: #ff69b4;
  color: #ff69b4;
  background: rgba(255, 255, 255, 1);
  transform: translateY(-2px);
  box-shadow: 0 5px 15px rgba(255, 105, 180, 0.2);
}

.role-btn.active {
  border-color: #ff69b4;
  background: linear-gradient(135deg, #ff69b4 0%, #ffb6c1 100%);
  color: white;
  box-shadow: 0 5px 15px rgba(255, 105, 180, 0.3);
}

.role-btn i {
  font-size: 20px;
}

.role-btn span {
  font-size: 12px;
  font-weight: 600;
}

/* 訪客登入按鈕 */
.guest-login-section {
  position: absolute;
  top: 20px;
  left: 20px;
  z-index: 10;
}

.guest-btn {
  padding: 8px 12px;
  border: 2px solid rgba(255, 105, 180, 0.4);
  border-radius: 20px;
  background: rgba(255, 255, 255, 0.9);
  color: #ff69b4;
  cursor: pointer;
  transition: all 0.3s ease;
  display: inline-flex;
  align-items: center;
  gap: 6px;
  backdrop-filter: blur(5px);
  font-weight: 600;
  font-size: 12px;
  box-shadow: 0 2px 8px rgba(255, 105, 180, 0.2);
}

.guest-btn:hover {
  border-color: #ff69b4;
  color: #ff69b4;
  background: rgba(255, 255, 255, 1);
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(255, 105, 180, 0.3);
}

.guest-btn i {
  font-size: 14px;
}

.guest-btn span {
  font-size: 12px;
  font-weight: 600;
}

.login-form {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.form-group {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.form-group label {
  color: #2c3e50;
  font-weight: 600;
  font-size: 14px;
}

.input-wrapper {
  position: relative;
}

.input-icon {
  position: absolute;
  left: 15px;
  top: 50%;
  transform: translateY(-50%);
  color: #ff69b4;
  font-size: 16px;
}

.form-group input {
  padding: 12px 15px 12px 45px;
  border: 2px solid #e1e8ed;
  border-radius: 8px;
  font-size: 16px;
  transition: border-color 0.3s ease;
  width: 100%;
  box-sizing: border-box;
}

.form-group input:focus {
  outline: none;
  border-color: #ff69b4;
  box-shadow: 0 0 0 3px rgba(255, 105, 180, 0.1);
}

.login-btn {
  width: 100%;
  padding: 15px;
  background: linear-gradient(135deg, #ff69b4 0%, #ffb6c1 100%);
  color: white;
  border: none;
  border-radius: 12px;
  font-size: 16px;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.3s ease;
  box-shadow: 0 5px 15px rgba(255, 105, 180, 0.3);
}

.login-btn:hover:not(:disabled) {
  background: linear-gradient(135deg, #ff1493 0%, #ff69b4 100%);
  transform: translateY(-2px);
  box-shadow: 0 8px 20px rgba(255, 105, 180, 0.4);
}

.login-btn:disabled {
  opacity: 0.7;
  cursor: not-allowed;
}

.loading-content, .btn-content {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
}

.error-message {
  margin-top: 20px;
  padding: 15px;
  background: #ff6b6b;
  border-radius: 8px;
  color: white;
  text-align: center;
  font-size: 14px;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
}

.login-footer {
  margin-top: 25px;
  text-align: center;
  padding-top: 20px;
  border-top: 1px solid #e1e8ed;
}

.login-footer p {
  color: #7f8c8d;
  font-size: 13px;
  margin: 0;
}

.form-help {
  color: #7f8c8d;
  font-size: 12px;
  margin-top: 4px;
}

.password-toggle {
  background: none;
  border: none;
  color: #7f8c8d;
  cursor: pointer;
  padding: 5px;
  position: absolute;
  right: 10px;
  top: 50%;
  transform: translateY(-50%);
}

.password-toggle:hover {
  color: #2c3e50;
}

/* 驗證碼樣式 */
.captcha-wrapper {
  display: flex;
  gap: 10px;
  align-items: flex-start;
}

.captcha-input {
  flex: 1;
}

.captcha-image-container {
  flex-shrink: 0;
}

.captcha-image {
  width: 110px;
  height: 40px;
  border: 1px solid #ddd;
  border-radius: 4px;
  cursor: pointer;
  transition: all 0.3s ease;
}

.captcha-image:hover {
  border-color: #667eea;
  box-shadow: 0 2px 8px rgba(102, 126, 234, 0.2);
}

.captcha-placeholder {
  width: 110px;
  height: 40px;
  border: 2px dashed #ddd;
  border-radius: 4px;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  transition: all 0.3s ease;
  background: #f8f9fa;
}

.captcha-placeholder:hover {
  border-color: #667eea;
  background: #e3f2fd;
}

.captcha-placeholder i {
  font-size: 16px;
  color: #667eea;
  margin-bottom: 2px;
}

.captcha-placeholder span {
  font-size: 10px;
  color: #667eea;
  text-align: center;
  line-height: 1.2;
}



.forgot-password {
  text-align: center;
  margin-bottom: 20px;
}

.forgot-password a {
  color: #ff69b4;
  text-decoration: none;
  font-size: 14px;
  font-weight: 600;
}

.forgot-password a:hover {
  text-decoration: underline;
  color: #ff1493;
}

.register-section {
  text-align: center;
  margin-top: 25px;
  padding-top: 20px;
  border-top: 1px solid #e1e8ed;
}

.register-section p {
  color: #7f8c8d;
  margin-bottom: 10px;
  font-size: 14px;
}

.register-links {
  display: flex;
  justify-content: center;
  gap: 15px;
}

.register-link {
  color: #ff69b4;
  text-decoration: none;
  font-weight: 600;
  padding: 8px 16px;
  border: 2px solid #ff69b4;
  border-radius: 20px;
  transition: all 0.3s ease;
  font-size: 14px;
}

.register-link:hover {
  background: linear-gradient(135deg, #ff69b4 0%, #ffb6c1 100%);
  color: white;
  transform: translateY(-2px);
  box-shadow: 0 5px 15px rgba(255, 105, 180, 0.3);
}

@media (max-width: 480px) {
  .login-card {
    padding: 30px 20px;
    margin: 20px;
  }
  
  .role-selection {
    flex-direction: column;
    align-items: center;
  }
  
  .role-btn {
    width: 100%;
    max-width: 200px;
  }
  
  .guest-login-section {
    top: 15px;
    left: 15px;
  }
  
  .guest-btn {
    padding: 6px 10px;
    font-size: 11px;
  }
  
  .guest-btn i {
    font-size: 12px;
  }
  
  .guest-btn span {
    font-size: 11px;
  }
  
  .login-header h1 {
    font-size: 1.8rem;
  }
  
  .logo {
    font-size: 2.5rem;
  }

  .register-links {
    flex-direction: column;
    align-items: center;
  }
  .forgot-password{
    margin-bottom: 10px;
  }
}
</style>