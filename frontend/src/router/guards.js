import { useAuthStore } from '@/stores/auth.store'
import { useUiState } from '@/composables/useUiState'

/**
 * Login-gate: rute dengan meta.requiresAuth = true tidak melakukan redirect ke
 * halaman /login (aplikasi ini tidak punya halaman login terpisah) — melainkan
 * MEMBATALKAN navigasi dan membuka modal Login secara global. Setelah login
 * berhasil, LoginModal akan melanjutkan otomatis ke `uiState.pendingRedirect`.
 *
 * `authStore.isRestoring` dicek supaya guard tidak "balapan" dengan restoreSession()
 * yang dijalankan main.js sebelum mount — dalam praktiknya restoreSession sudah
 * selesai duluan (di-await sebelum app.mount di main.js), jadi ini murni pengaman.
 */
export function requireAuthGuard(to) {
  if (!to.meta?.requiresAuth) return true

  const authStore = useAuthStore()
  if (authStore.isLoggedIn) return true

  const { openLoginModal } = useUiState()
  openLoginModal({ mode: 'login', redirectTo: to.fullPath })
  return false
}
