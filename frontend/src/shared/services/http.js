import axios from 'axios'
import { getAccessToken, setAccessToken, clearAccessToken } from './token-manager'
import { useUiState } from '@/composables/useUiState'
import { API_PATHS } from '@/shared/constants/api'

/**
 * VITE_API_BASE_URL: base URL untuk semua endpoint ber-prefix /api.
 * Default langsung mengarah ke http://localhost:8000/api.
 */
const API_BASE_URL = import.meta.env.VITE_API_BASE_URL || 'http://localhost:8000/api'
export const API_ORIGIN = import.meta.env.VITE_API_ORIGIN || 'http://localhost:8000'

/**
 * Mengubah path relatif dari backend (mis. `/uploads/images/...` atau `/uploads/qrcodes/...`)
 * menjadi URL lengkap ke origin backend (`http://localhost:8000/...`).
 */
export function resolveBackendUrl(path) {
  if (!path) return ''
  const str = String(path)
  if (/^https?:\/\//i.test(str)) return str
  return `${API_ORIGIN.replace(/\/$/, '')}/${str.replace(/^\//, '')}`
}

/**
 * Instance utama dipakai oleh semua *.service.js. `withCredentials: true` WAJIB —
 * ini yang membuat cookie httpOnly `refreshToken` ikut terkirim/diterima browser
 * (lihat API Contract 1.2/1.3/1.5).
 */
export const apiClient = axios.create({
  baseURL: API_BASE_URL,
  withCredentials: true,
  timeout: 15000,
})

/**
 * Instance polos TANPA interceptor, khusus untuk memanggil /auth/refresh-token.
 * Sengaja dipisah supaya panggilan refresh tidak ikut lolos ke response interceptor
 * di bawah dan menyebabkan infinite loop saat refresh token sendiri juga 401.
 */
const rawClient = axios.create({
  baseURL: API_BASE_URL,
  withCredentials: true,
  timeout: 15000,
})

// --- Request interceptor: attach access token otomatis ---
apiClient.interceptors.request.use((config) => {
  const token = getAccessToken()
  if (token) {
    config.headers.Authorization = `Bearer ${token}`
  }
  return config
})

// --- Auto-refresh saat access token kedaluwarsa (401) ---
// Antrikan request yang gagal bersamaan supaya cuma ada 1 kali panggilan refresh,
// lalu semua request yang tadi gagal di-retry otomatis pakai token baru.
let isRefreshing = false
let pendingQueue = []

function resolveQueue(error, token) {
  pendingQueue.forEach(({ resolve, reject }) => (error ? reject(error) : resolve(token)))
  pendingQueue = []
}

/**
 * Dipakai oleh response interceptor di bawah, dan juga diekspor supaya
 * `auth.service.js` (refreshToken()) tidak perlu duplikasi logika.
 */
export async function refreshAccessToken() {
  const response = await rawClient.post(API_PATHS.AUTH.REFRESH_TOKEN)
  const token = response.data?.data?.token
  setAccessToken(token)
  return token
}

apiClient.interceptors.response.use(
  (response) => response,
  async (error) => {
    const originalRequest = error.config
    const status = error.response?.status
    const isRefreshCall = originalRequest?.url?.includes(API_PATHS.AUTH.REFRESH_TOKEN)

    // Bukan 401, atau request ini sudah pernah di-retry sekali, atau ini memang
    // panggilan refreshToken itu sendiri yang gagal -> jangan coba refresh lagi.
    if (status !== 401 || originalRequest._retry || isRefreshCall) {
      return Promise.reject(error)
    }

    originalRequest._retry = true

    // Kalau sedang ada proses refresh berjalan, antri saja sampai selesai.
    if (isRefreshing) {
      return new Promise((resolve, reject) => {
        pendingQueue.push({ resolve, reject })
      }).then((token) => {
        originalRequest.headers.Authorization = `Bearer ${token}`
        return apiClient(originalRequest)
      })
    }

    isRefreshing = true
    try {
      const token = await refreshAccessToken()
      resolveQueue(null, token)
      originalRequest.headers.Authorization = `Bearer ${token}`
      return apiClient(originalRequest)
    } catch (refreshError) {
      resolveQueue(refreshError, null)
      clearAccessToken()
      // "Redirect ke login" versi aplikasi ini: buka modal Login global
      // (tidak ada halaman /login terpisah — lihat STEP 3 DefaultLayout/LoginModal).
      const { openLoginModal } = useUiState()
      openLoginModal({ mode: 'login' })
      return Promise.reject(refreshError)
    } finally {
      isRefreshing = false
    }
  }
)

export default apiClient
