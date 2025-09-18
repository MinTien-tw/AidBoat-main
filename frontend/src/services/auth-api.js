import axios from '@/services/api';

// 定義後端 API 的基礎 URL
const API_URL = '';

// 登入
export async function login(account, password, role) {
    try {
        const response = await axios.post(`${API_URL}/auth/login`, {
            account, password, role
        });
        return response.data;
    } catch (error) {
        if(error.response){
            return {
                success: false,
                message: error.response.data.message || '登入失敗',
                data: null
            }
        }
        throw error;
    }
}

// 登出
export async function logout() {
    try {
        const token = localStorage.getItem('jwt_token');
        if (!token) {
            throw new Error('沒有找到登入的 token');
        }
        const response = await axios.post(`${API_URL}/auth/logout`, {}, {
            headers: {
                Authorization: `Bearer ${token}`
            }
        });
        return response.data;
    } catch (error) {
        console.error('Error logging out:', error);
        throw error;
    }
}

// 發送驗證碼
export async function sendVerificationCode(email) {
    try {
        const response = await axios.post(`${API_URL}/email/send-code`, {
            email: email
        });
        return response.data;
    } catch (error) {
        throw error;
    }
}

// 驗證驗證碼
export async function verifyVerificationCode(email, code) {
    try {
        const response = await axios.post(`${API_URL}/email/verify-code`, {
            email: email,
            code: code
        });
        return response.data;
    } catch (error) {
        throw error;
    }
}

// 一般民眾註冊
export async function register(user) {
    try {
        const response = await axios.post(`${API_URL}/auth/register`, user);
        return response.data;
    } catch (error) {
        throw error;
    }
}

// 慈善團體註冊
export async function charityRegister(user) {
    try {
        const response = await axios.post(`${API_URL}/auth/charity-register`, user);
        return response.data;
    } catch (error) {
        throw error;
    }
}

// 生成驗證碼
export async function generateCaptcha(sessionId) {
    try {
        const response = await axios.post(`${API_URL}/captcha/generate`, {
            sessionId: sessionId
        });
        return response.data;
    } catch (error) {
        throw error;
    }
}

// 刷新驗證碼
export async function refreshCaptcha(sessionId) {
    try {
        const response = await axios.post(`${API_URL}/captcha/refresh`, {
            sessionId: sessionId
        });
        return response.data;
    } catch (error) {
        throw error;
    }
}

// 驗證驗證碼
export async function verifyCaptcha(sessionId, captcha) {
    try {
        const response = await axios.post(`${API_URL}/captcha/verify`, {
            sessionId: sessionId,
            captcha: captcha
        });
        return response.data;
    } catch (error) {
        throw error;
    }
}