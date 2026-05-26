import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import request from '@/utils/request'

export const useUserStore = defineStore('user', () => {
  const token = ref(localStorage.getItem('token') || '')
  const userInfo = ref(null)

  const isAuthenticated = computed(() => !!token.value)

  // Login
  async function login(loginData) {
    const res = await request.post('/auth/login', loginData)
    token.value = res.data.token
    localStorage.setItem('token', res.data.token)
    await getUserInfo()
    return res
  }

  // Register
  async function register(registerData) {
    return await request.post('/auth/register', registerData)
  }

  // Get user info
  async function getUserInfo() {
    const res = await request.get('/auth/me')
    userInfo.value = res.data
    return res
  }

  // Logout
  function logout() {
    token.value = ''
    userInfo.value = null
    localStorage.removeItem('token')
  }

  return {
    token,
    userInfo,
    isAuthenticated,
    login,
    register,
    getUserInfo,
    logout
  }
})