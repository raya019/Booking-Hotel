import { apiClient, refreshAccessToken } from '@/shared/services/http'
import { clearAccessToken } from '@/shared/services/token-manager'
import { API_PATHS } from '@/shared/constants/api'

/**
 * Origin backend Spring Boot — dipakai KHUSUS untuk redirect penuh ke alur Google OAuth
 * (di luar prefix /api). Tidak lewat `apiClient` karena ini navigasi browser
 * (`window.location.href`), bukan panggilan Axios/AJAX biasa.
 */
const API_ORIGIN = import.meta.env.VITE_API_ORIGIN || 'http://localhost:8080'

export const authService = {
  /**
   * Redirect penuh browser ke /oauth2/authorization/google.
   * Bukan AJAX — halaman akan pindah keluar dari SPA sampai Google selesai lalu
   * backend redirect balik ke `?oauth2=success|failed` (ditangani `useOAuthCallback`).
   */
  redirectToGoogleLogin() {
    window.location.href = `${API_ORIGIN}${API_PATHS.AUTH.OAUTH2_GOOGLE}`
  },

  /** POST /api/user/logout — Tanpa body, cookie refreshToken dibaca dari server. */
  async logout() {
    try {
      await apiClient.post(API_PATHS.USER.LOGOUT)
    } finally {
      clearAccessToken()
    }
  },

  /**
   * POST /api/auth/refreshToken — Tanpa body/param apa pun.
   * Reuse fungsi dari http.js (dipakai juga oleh response interceptor).
   */
  async refreshToken() {
    return refreshAccessToken()
  },
}
