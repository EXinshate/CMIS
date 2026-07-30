import axios from 'axios'
import { ElMessage } from 'element-plus'

// 创建 Axios 实例
const service = axios.create({
  baseURL: '/api',
  timeout: 10000
})

// 1. Request 拦截器：自动注入 JWT Token Header
service.interceptors.request.use(
  config => {
    const token = localStorage.getItem('cmis_token')
    if (token) {
      config.headers['Authorization'] = `Bearer ${token}`
    }
    return config
  },
  error => {
    return Promise.reject(error)
  }
)

// 2. Response 拦截器：统一处理后端 Result 格式与错误码
service.interceptors.response.use(
  response => {
    const res = response.data
    // 如果后端返回 code 不是 200，弹出消息提醒
    if (res.code !== 200) {
      ElMessage.error(res.message || '系统业务处理异常')
      // 如果是 401 未登录或登录超时，清除 Token 并跳转到登录页
      if (res.code === 401) {
        localStorage.removeItem('cmis_token')
        window.location.href = '/login'
      }
      return Promise.reject(new Error(res.message || 'Error'))
    }
    return res
  },
  error => {
    if (error.response && error.response.status === 401) {
      ElMessage.error('登录状态失效，请重新登录')
      localStorage.removeItem('cmis_token')
      window.location.href = '/login'
    } else {
      ElMessage.error(error.message || '网络连接服务器失败')
    }
    return Promise.reject(error)
  }
)

export default service