import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import { login, getUserInfo } from '@/api'

const getStoredUserInfo = () => {
  try {
    const stored = localStorage.getItem('userInfo')
    if (!stored || stored === 'undefined' || stored === 'null') {
      return null
    }
    return JSON.parse(stored)
  } catch (e) {
    localStorage.removeItem('userInfo')
    return null
  }
}

export const useUserStore = defineStore('user', () => {
  const token = ref(localStorage.getItem('token') || '')
  const userInfo = ref(getStoredUserInfo())
  
  const isLoggedIn = computed(() => !!token.value)
  const isAdmin = computed(() => userInfo.value?.role === 'admin')
  
  const setToken = (newToken) => {
    token.value = newToken
    localStorage.setItem('token', newToken)
  }
  
  const setUserInfo = (info) => {
    userInfo.value = info
    localStorage.setItem('userInfo', JSON.stringify(info))
    localStorage.setItem('role', info.role)
    localStorage.setItem('userId', info.id)
  }
  
  const loginAction = async (phone, password) => {
    try {
      const res = await login({ phone, password })
      if (res.code === 200) {
        setToken(res.data.token)
        setUserInfo(res.data.user)
        return { success: true }
      }
      return { success: false, message: res.message }
    } catch (e) {
      console.error('登录失败', e)
      return { success: false, message: '网络错误，请稍后重试' }
    }
  }
  
  const logout = () => {
    token.value = ''
    userInfo.value = null
    localStorage.removeItem('token')
    localStorage.removeItem('userInfo')
    localStorage.removeItem('role')
  }
  
  const fetchUserInfo = async () => {
    if (!token.value) return
    try {
      const res = await getUserInfo()
      if (res.code === 200 && res.data) {
        setUserInfo(res.data)
        return
      }
    } catch (e) {
      // fallback to local storage cache
    }
    const storedUserInfo = getStoredUserInfo()
    if (storedUserInfo) {
      setUserInfo(storedUserInfo)
    } else {
      logout()
    }
  }
  
  return {
    token,
    userInfo,
    isLoggedIn,
    isAdmin,
    setToken,
    setUserInfo,
    loginAction,
    logout,
    fetchUserInfo
  }
})