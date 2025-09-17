import { defineStore } from 'pinia'
import { ref } from 'vue'
import { authApi } from '@/api/auth'

interface User {
  id: number
  username: string
  email?: string
  phone?: string
}

export const useAuthStore = defineStore('auth', () => {
  const user = ref<User | null>(null)
  const token = ref<string | null>(localStorage.getItem('token'))
  const isAuthenticated = ref(!!token.value)

  const login = async (username: string, password: string) => {
    try {
      const response = await authApi.login({ username, password })
      if (response.data.token) {
        token.value = response.data.token
        localStorage.setItem('token', response.data.token)
        isAuthenticated.value = true
        await fetchUserInfo()
      }
      return response
    } catch (error) {
      throw error
    }
  }

  const register = async (userData: {
    username: string
    password: string
    email?: string
    phone?: string
  }) => {
    try {
      const response = await authApi.register(userData)
      return response
    } catch (error) {
      throw error
    }
  }

  const logout = () => {
    token.value = null
    user.value = null
    isAuthenticated.value = false
    localStorage.removeItem('token')
  }

  const fetchUserInfo = async () => {
    try {
      // 这里需要实现获取用户信息的API
      // const response = await userApi.getUserInfo()
      // user.value = response.data
    } catch (error) {
      console.error('获取用户信息失败:', error)
    }
  }

  return {
    user,
    token,
    isAuthenticated,
    login,
    register,
    logout,
    fetchUserInfo
  }
})