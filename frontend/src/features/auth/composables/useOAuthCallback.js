import { onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useAuthStore } from '@/stores/auth.store'
import { useUiState } from '@/composables/useUiState'

/**
 * Dipanggil di HomePage (karena redirect Google mengarah ke root:
 * `http://localhost:5173?oauth2=success|failed`).
 *
 * - `oauth2=success` -> refresh token cookie sudah ditanam server, tinggal tukar jadi
 *   access token (authStore.restoreSession()) lalu bersihkan query param dari URL.
 * - `oauth2=failed` -> buka modal Login dengan pesan error.
 */
export function useOAuthCallback() {
  const route = useRoute()
  const router = useRouter()
  const authStore = useAuthStore()
  const { openLoginModal } = useUiState()

  onMounted(async () => {
    const status = route.query.oauth2
    if (!status) return

    if (status === 'success') {
      await authStore.restoreSession()
    } else if (status === 'failed') {
      openLoginModal({
        errorMessage: 'Gagal masuk dengan akun Google. Silakan coba lagi.',
      })
    }

    // Bersihkan query param supaya tidak ke-trigger ulang saat halaman di-refresh manual
    const { oauth2: _oauth2, ...restQuery } = route.query
    router.replace({ path: route.path, query: restQuery })
  })
}
