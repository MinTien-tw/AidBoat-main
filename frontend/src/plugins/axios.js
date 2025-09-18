import axios from 'axios'
const instance = axios.create({
    baseURL: import.meta.env.VITE_API_URL,

});

instance.interceptors.response.use(function(response) {
        //呼叫then()之前呼叫
        return response;
    }, function(error) {
        //呼叫catch()之前呼叫
        if(error.response && error.response.status) {
            if(error.response.status === 401) {
                // 清除本地儲存的登入資訊
                localStorage.removeItem('jwt_token')
                localStorage.removeItem('user_role')
                localStorage.removeItem('user_account')
                
                // 跳轉到登入頁面
                window.location.href = '/login';
                return Promise.reject(error);
            } else if(error.response.status === 403) {
                window.location.href = '/403';
                return Promise.reject(error);
            }
        }
        return Promise.reject(error);
    }
);

export default instance;