import axios from 'axios'
import { ElMessage } from 'element-plus'
import { BACKEND_BASE_URL } from '@/config/backend'

function normalizeUrlString(value) {
  if (typeof value !== 'string') return value
  return value
    .replaceAll('http://localhost:8123', BACKEND_BASE_URL)
    .replaceAll('http://127.0.0.1:8123', BACKEND_BASE_URL)
}

function normalizeResponseUrls(payload) {
  if (Array.isArray(payload)) {
    return payload.map(normalizeResponseUrls)
  }
  if (payload && typeof payload === 'object') {
    const normalized = {}
    Object.keys(payload).forEach((key) => {
      normalized[key] = normalizeResponseUrls(payload[key])
    })
    return normalized
  }
  return normalizeUrlString(payload)
}

const request = axios.create({
  baseURL: BACKEND_BASE_URL,
  timeout: 90000
})

request.interceptors.request.use(
  config => {
    const token = localStorage.getItem('token')
    if (token) {
      config.headers.Authorization = `Bearer ${token}`
    }
    return config
  },
  error => {
    console.error('请求错误:', error)
    return Promise.reject(error)
  }
)

request.interceptors.response.use(
  response => {
    const res = normalizeResponseUrls(response.data)
    if (res.code === 401) {
      ElMessage.error('登录已过期，请重新登录')
      localStorage.removeItem('token')
      localStorage.removeItem('role')
      localStorage.removeItem('userId')
      window.location.href = '/login'
      return Promise.reject(new Error('登录已过期'))
    }
    return res
  },
  error => {
    console.error('响应错误:', error)
    if (error.response?.status === 401) {
      ElMessage.error('登录已过期，请重新登录')
      localStorage.removeItem('token')
      localStorage.removeItem('role')
      localStorage.removeItem('userId')
      window.location.href = '/login'
    } else if (error.response?.status === 403) {
      ElMessage.error('无权限访问')
    } else if (error.response?.status === 404) {
      ElMessage.error('接口不存在，请确认后端已重启并更新到最新版本')
    } else if (error.code === 'ECONNABORTED') {
      ElMessage.error('请求超时，请稍后重试')
    } else {
      ElMessage.error(error.message || '网络错误')
    }
    return Promise.reject(error)
  }
)

export default request