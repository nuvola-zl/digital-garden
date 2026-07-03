import axios from 'axios'
import { useAuthStore } from '@/stores/authStore'
import router from '@/router'

const request = axios.create({
  baseURL: 'http://localhost:8080',
  timeout: 30000,
  headers: { 'Content-Type': 'application/json' },
})

let isRefreshing = false
let refreshQueue = []

function unwrap(response) {
  const body = response.data
  if (body && typeof body.code === 'number') {
    if (body.code !== 200) {
      return Promise.reject(new Error(body.message || '请求失败'))
    }
    return body.data
  }
  return body
}

request.interceptors.request.use((config) => {
  const token = localStorage.getItem('accessToken')
  if (token) {
    config.headers.Authorization = `Bearer ${token}`
  }
  if (config.data instanceof FormData) {
    delete config.headers['Content-Type']
  }
  return config
})

request.interceptors.response.use(
  (response) => unwrap(response),
  async (error) => {
    const { config, response } = error
    if (!response) {
      return Promise.reject(new Error('网络异常，请检查后端是否启动'))
    }

    if (response.status === 401 && config && !config.url?.includes('/auth/refresh')) {
      const refreshToken = localStorage.getItem('refreshToken')
      if (!refreshToken) {
        useAuthStore().clearToken()
        router.push('/login')
        return Promise.reject(error)
      }

      if (isRefreshing) {
        return new Promise((resolve, reject) => {
          refreshQueue.push((token) => {
            if (!token) reject(error)
            else {
              config.headers.Authorization = `Bearer ${token}`
              resolve(request(config))
            }
          })
        })
      }

      isRefreshing = true
      try {
        const res = await axios.post('http://localhost:8080/auth/refresh', null, {
          headers: { 'X-Refresh-Token': refreshToken },
        })
        const body = res.data
        if (body.code === 200) {
          const { accessToken, refreshToken: newRefresh } = body.data
          localStorage.setItem('accessToken', accessToken)
          localStorage.setItem('refreshToken', newRefresh)
          refreshQueue.forEach((cb) => cb(accessToken))
          refreshQueue = []
          config.headers.Authorization = `Bearer ${accessToken}`
          return request(config)
        }
      } catch {
        useAuthStore().clearToken()
        router.push('/login')
      } finally {
        isRefreshing = false
      }
    }

    const msg = response.data?.message || `请求失败: ${response.status}`
    return Promise.reject(new Error(msg))
  }
)

export default request
