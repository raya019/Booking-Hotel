<script setup>
import { LogOut } from '@lucide/vue'
import GoogleIcon from '@/features/auth/components/GoogleIcon.vue'
import { Card, CardContent } from '@/shared/components/ui/card'
import { Button } from '@/shared/components/ui/button'
import { Avatar, AvatarFallback } from '@/shared/components/ui/avatar'
import { Badge } from '@/shared/components/ui/badge'
import { Separator } from '@/shared/components/ui/separator'
import { useAuthStore } from '@/stores/auth.store'

const authStore = useAuthStore()

function handleGoogleLogin() {
  authStore.redirectToGoogleLogin()
}
</script>

<template>
  <div class="container flex justify-center py-8 sm:py-10">
    <div class="w-full max-w-md">
      <h1 class="mb-6 text-2xl font-extrabold tracking-tight text-foreground sm:text-3xl">Akun</h1>

      <!-- Belum login: hanya opsi Google OAuth -->
      <Card v-if="!authStore.isLoggedIn">
        <CardContent class="space-y-4 p-6">
          <p class="text-sm text-muted-foreground">Masuk dengan akun Google Anda untuk mengelola profil dan melihat riwayat booking.</p>
          <Button variant="outline" size="lg" class="w-full" @click="handleGoogleLogin">
            <GoogleIcon /> Masuk dengan Google
          </Button>
        </CardContent>
      </Card>

      <!-- Sudah login -->
      <div v-else class="space-y-6">
        <Card>
          <CardContent class="flex items-center gap-4 p-6">
            <Avatar class="h-14 w-14">
              <AvatarFallback class="text-lg">{{ authStore.userInitials }}</AvatarFallback>
            </Avatar>
            <div class="min-w-0">
              <p class="truncate font-bold text-foreground">{{ authStore.user?.name }}</p>
              <p class="truncate text-sm text-muted-foreground">{{ authStore.user?.email }}</p>
              <Badge class="mt-1.5" variant="accent">Akun Google</Badge>
            </div>
          </CardContent>
        </Card>

        <Separator />

        <Button variant="outline" class="w-full text-destructive hover:bg-destructive/5" @click="authStore.logout">
          <LogOut class="h-4 w-4" /> Keluar
        </Button>
      </div>
    </div>
  </div>
</template>
