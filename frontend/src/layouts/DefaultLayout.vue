<script setup>
import { RouterLink, useRoute } from 'vue-router'
import { Home, BedDouble, CalendarCheck, User, ChevronDown, LogOut, Ticket } from '@lucide/vue'
import { Button } from '@/shared/components/ui/button'
import { Avatar, AvatarFallback } from '@/shared/components/ui/avatar'
import {
  DropdownMenu,
  DropdownMenuTrigger,
  DropdownMenuContent,
  DropdownMenuItem,
  DropdownMenuSeparator,
  DropdownMenuLabel,
} from '@/shared/components/ui/dropdown-menu'
import LoginModal from '@/features/auth/components/LoginModal.vue'
import { useAuthStore } from '@/stores/auth.store'
import { useUiState } from '@/composables/useUiState'

const route = useRoute()
const authStore = useAuthStore()
const { openLoginModal } = useUiState()

const desktopNavItems = [
  { label: 'Beranda', to: '/', name: 'home' },
  { label: 'Semua Kamar', to: '/rooms', name: 'rooms' },
  { label: 'Booking Saya', to: '/bookings', name: 'booking-history' },
]

const mobileNavItems = [
  { label: 'Beranda', to: '/', name: 'home', icon: Home },
  { label: 'Kamar', to: '/rooms', name: 'rooms', icon: BedDouble },
  { label: 'Booking', to: '/bookings', name: 'booking-history', icon: CalendarCheck },
  { label: 'Akun', to: '/account', name: 'account', icon: User },
]

const isActiveTop = (name) =>
  route.name === name || (name === 'rooms' && route.name === 'room-detail')

function handleLogout() {
  authStore.logout()
}
</script>

<template>
  <div class="flex min-h-screen flex-col bg-background">
    <!-- Navbar Desktop (>=760px) -->
    <header
      class="sticky top-0 z-40 max-[759px]:hidden border-b border-border bg-white/90 backdrop-blur"
    >
      <div class="container flex h-16 items-center justify-between">
        <RouterLink to="/" class="flex items-center gap-2">
          <!-- <span
            class="flex h-9 w-9 items-center justify-center rounded-lg bg-primary text-primary-foreground font-black"
          >
            Y
          </span> -->

          <div class="rounded-full w-9 h-9 overflow-hidden shadow-md">
            <img class="h-full w-full object-cover" src="/logo.png" alt="" />
          </div>
          <span class="text-lg font-extrabold tracking-tight text-foreground"
            >Ya<span class="text-primary">Stay</span></span
          >
        </RouterLink>

        <nav class="flex items-center gap-1">
          <RouterLink
            v-for="item in desktopNavItems"
            :key="item.name"
            :to="item.to"
            class="rounded-lg px-4 py-2 text-sm font-semibold transition-colors"
            :class="
              isActiveTop(item.name)
                ? 'bg-primary/10 text-primary'
                : 'text-muted-foreground hover:bg-secondary hover:text-foreground'
            "
          >
            {{ item.label }}
          </RouterLink>
        </nav>

        <div>
          <DropdownMenu v-if="authStore.isLoggedIn">
            <DropdownMenuTrigger>
              <button
                class="flex items-center gap-2 rounded-full border border-border py-1 pl-1 pr-3 hover:bg-secondary"
              >
                <Avatar class="h-8 w-8">
                  <AvatarFallback class="text-xs">{{ authStore.userInitials }}</AvatarFallback>
                </Avatar>
                <span class="text-sm font-semibold text-foreground">{{
                  authStore.user?.name?.split(' ')[0]
                }}</span>
                <ChevronDown class="h-4 w-4 text-muted-foreground" />
              </button>
            </DropdownMenuTrigger>
            <DropdownMenuContent>
              <DropdownMenuLabel>{{ authStore.user?.email }}</DropdownMenuLabel>
              <DropdownMenuSeparator />
              <DropdownMenuItem as-child>
                <RouterLink to="/account" class="flex w-full items-center gap-2">
                  <User class="h-4 w-4" /> Akun Saya
                </RouterLink>
              </DropdownMenuItem>
              <DropdownMenuItem as-child>
                <RouterLink to="/bookings" class="flex w-full items-center gap-2">
                  <Ticket class="h-4 w-4" /> Booking Saya
                </RouterLink>
              </DropdownMenuItem>
              <DropdownMenuSeparator />
              <DropdownMenuItem class="text-destructive" @click="handleLogout">
                <LogOut class="h-4 w-4" /> Keluar
              </DropdownMenuItem>
            </DropdownMenuContent>
          </DropdownMenu>

          <Button v-else @click="openLoginModal({ mode: 'login' })"> Masuk </Button>
        </div>
      </div>
    </header>

    <!-- Header ringkas untuk mobile (logo saja, tanpa hamburger sesuai requirement) -->
    <header
      class="sticky top-0 z-40 min-[760px]:hidden flex h-14 items-center justify-between border-b border-border bg-white/90 px-4 backdrop-blur"
    >
      <RouterLink to="/" class="flex items-center gap-2">
        <!-- <span
          class="flex h-8 w-8 items-center justify-center rounded-lg bg-primary text-primary-foreground text-sm font-black"
        >
          H
        </span> -->

        <div class="rounded-full w-8 h-8 overflow-hidden shadow-md">
          <img class="h-full w-full object-cover" src="/logo.png" alt="" />
        </div>
        <span class="text-base font-extrabold tracking-tight text-foreground"
          >Ya<span class="text-primary">Stay</span></span
        >
      </RouterLink>
      <RouterLink v-if="authStore.isLoggedIn" to="/account">
        <Avatar class="h-8 w-8">
          <AvatarFallback class="text-xs">{{ authStore.userInitials }}</AvatarFallback>
        </Avatar>
      </RouterLink>
      <Button v-else size="sm" @click="openLoginModal({ mode: 'login' })"> Masuk </Button>
    </header>

    <main class="flex-1 min-[760px]:pb-0 pb-20">
      <slot />
    </main>

    <footer class="max-[759px]:hidden border-t border-border bg-secondary/60 py-8">
      <div
        class="container flex flex-col items-center justify-between gap-3 text-sm text-muted-foreground sm:flex-row"
      >
        <p>&copy; 2026 YaStay.</p>
      </div>
    </footer>

    <!-- Bottom Tab Bar Mobile (<760px) -->
    <nav
      class="fixed inset-x-0 bottom-0 z-40 min-[760px]:hidden grid grid-cols-4 border-t border-border bg-white/95 backdrop-blur"
      style="padding-bottom: env(safe-area-inset-bottom)"
    >
      <RouterLink
        v-for="item in mobileNavItems"
        :key="item.name"
        :to="item.to"
        class="flex flex-col items-center gap-1 py-2.5 text-[11px] font-semibold"
        :class="isActiveTop(item.name) ? 'text-primary' : 'text-muted-foreground'"
      >
        <component :is="item.icon" class="h-5 w-5" />
        {{ item.label }}
      </RouterLink>
    </nav>

    <LoginModal />
  </div>
</template>
