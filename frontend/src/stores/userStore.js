import { defineStore } from 'pinia'
import { ref } from 'vue'

export const useUserStore = defineStore('user', () => {
    // 只保留真正需要響應式的資料
    const account = ref('')
    const role = ref('')
    const userId = ref('')
    
    function login(userData) {
        account.value = userData.account
        role.value = userData.role
        userId.value = userData.id
        
        // Token 交給 localStorage 管理
        localStorage.setItem('jwt_token', userData.token)
    }
    
    function logout() {
        account.value = ''
        role.value = ''
        userId.value = ''
        
        // 清除 localStorage
        localStorage.removeItem('jwt_token')
    }
    
    return { account, role, userId, login, logout }
})