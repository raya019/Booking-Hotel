import { defineStore } from 'pinia'
import { authService } from '@/features/auth/services/auth.service'
import { userService } from '@/features/users/services/user.service'

export const useAuthStore = defineStore('auth', {
  state: () => ({
    user: null, // { id, name, email }
    isAuthenticated: false,
    /** true selama proses restoreSession() saat app pertama kali dibuka/direload */
    isRestoring: false,
  }),

  getters: {
    isLoggedIn: (state) => state.isAuthenticated && state.user !== null,
    userInitials: (state) => {
      if (!state.user?.name) return ''
      return state.user.name
        .trim()
        .split(/\s+/)
        .slice(0, 2)
        .map((part) => part[0]?.toUpperCase() ?? '')
        .join('')
    },
  },

  actions: {
    redirectToGoogleLogin() {
      authService.redirectToGoogleLogin()
    },

    async logout() {
      await authService.logout()
      this.user = null
      this.isAuthenticated = false
    },

    async fetchCurrentUser() {
      const user = await userService.getCurrentUser()
      this.user = user
      this.isAuthenticated = true
      return user
    },

    /**
     * Dipanggil sekali saat aplikasi pertama kali dibuka/direload (lihat main.js) DAN
     * di halaman callback yang bisa kena full page reload (PaymentCallbackPage setelah
     * redirect Midtrans, HomePage setelah redirect Google OAuth).
     */
    async restoreSession() {
      if (this.isRestoring) return this.isAuthenticated
      this.isRestoring = true
      try {
        await authService.refreshToken()
        await this.fetchCurrentUser()
        return true
      } catch {
        this.user = null
        this.isAuthenticated = false
        return false
      } finally {
        this.isRestoring = false
      }
    },
  },
})
