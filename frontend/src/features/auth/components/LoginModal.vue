<script setup>
import { Dialog, DialogContent, DialogHeader, DialogTitle, DialogDescription } from '@/shared/components/ui/dialog'
import { Button } from '@/shared/components/ui/button'
import { ErrorBanner } from '@/shared/components/common'
import { useUiState } from '@/composables/useUiState'
import { useAuthStore } from '@/stores/auth.store'
import GoogleIcon from '@/features/auth/components/GoogleIcon.vue'

const { uiState } = useUiState()
const authStore = useAuthStore()

function handleGoogleLogin() {
  authStore.redirectToGoogleLogin()
}
</script>

<template>
  <Dialog v-model:open="uiState.loginModalOpen">
    <DialogContent>
      <DialogHeader>
        <DialogTitle>Masuk ke Akun</DialogTitle>
        <DialogDescription>
          Masuk menggunakan akun Google Anda untuk melanjutkan booking dan melihat riwayat pesanan.
        </DialogDescription>
      </DialogHeader>

      <ErrorBanner v-if="uiState.loginErrorMessage" class="mb-4" :message="uiState.loginErrorMessage" />

      <div class="pt-2">
        <Button variant="outline" size="lg" class="w-full" @click="handleGoogleLogin">
          <GoogleIcon />
          Masuk dengan Google
        </Button>
      </div>
    </DialogContent>
  </Dialog>
</template>
