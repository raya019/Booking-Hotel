import { reactive } from 'vue'

/**
 * State UI lintas komponen yang sifatnya sementara/tidak perlu disimpan di Pinia
 * (mis. buka/tutup modal login global, pesan error OAuth gagal).
 */
const uiState = reactive({
  loginModalOpen: false,
  loginErrorMessage: '',
  /** route path yang akan dituju otomatis setelah login berhasil */
  pendingRedirect: null,
})

export function useUiState() {
  function openLoginModal({ redirectTo = null, errorMessage = '' } = {}) {
    uiState.pendingRedirect = redirectTo
    uiState.loginErrorMessage = errorMessage
    uiState.loginModalOpen = true
  }

  function closeLoginModal() {
    uiState.loginModalOpen = false
    uiState.loginErrorMessage = ''
  }

  return { uiState, openLoginModal, closeLoginModal }
}
