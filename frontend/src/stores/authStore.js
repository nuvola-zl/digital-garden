import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import { authApi } from '@/api/auth'

export const useAuthStore = defineStore('auth', () => {
  const token = ref(localStorage.getItem('accessToken') || '')
  const refreshToken = ref(localStorage.getItem('refreshToken') || '')
  const user = ref(null)
  const loading = ref(false)

  const isAuthenticated = computed(() => Boolean(token.value))

  function setToken(access, refresh) {
    token.value = access
    refreshToken.value = refresh || ''
    localStorage.setItem('accessToken', access)
    if (refresh) localStorage.setItem('refreshToken', refresh)
  }

  function clearToken() {
    token.value = ''
    refreshToken.value = ''
    user.value = null
    localStorage.removeItem('accessToken')
    localStorage.removeItem('refreshToken')
  }

  async function fetchProfile() {
    if (!token.value) return null
    loading.value = true
    try {
      user.value = await authApi.me()
      return user.value
    } catch {
      clearToken()
      return null
    } finally {
      loading.value = false
    }
  }

  async function login(credentials) {
    loading.value = true
    try {
      const data = await authApi.login(credentials)
      setToken(data.accessToken, data.refreshToken)
      await fetchProfile()
      return data
    } finally {
      loading.value = false
    }
  }

  async function register(payload) {
    await authApi.register(payload)
  }

  function logout() {
    clearToken()
    window.location.href = '/login'
  }

  return {
    token,
    refreshToken,
    user,
    loading,
    isAuthenticated,
    setToken,
    clearToken,
    fetchProfile,
    login,
    register,
    logout,
  }
})
