import axios from 'axios';

const request = axios.create({
    baseURL:'',//后端接口位置
    timeout: 5000,
})

//请求拦截器（比如添加token）
request.interceptors.request.use(
    config => {
        const token = localStorage.getItem('token')
        if(token) {
            config.headers.Authorization = `Bearer ${token}`
        }
        return config
    },
    error => Promise.reject(error)
)

//响应拦截器
request.interceptors.response.use(
    response => {
        return response.data
    },
    error => {
        console.error('❌ 请求失败',error)
        return Promise.reject(error)
    }
)

export default request