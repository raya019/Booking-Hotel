<script setup>
import { onMounted } from 'vue'
import { ShieldCheck, QrCode, Wallet, Clock } from '@lucide/vue'
import RoomSearchBar from '@/features/rooms/components/RoomSearchBar.vue'
import RoomCard from '@/features/rooms/components/RoomCard.vue'
import { Button } from '@/shared/components/ui/button'
import { LoadingSpinner, ErrorBanner } from '@/shared/components/common'
import { useRoomStore } from '@/stores/room.store'
import { useOAuthCallback } from '@/features/auth/composables/useOAuthCallback'
import { getErrorMessage } from '@/shared/utils/error'

const roomStore = useRoomStore()

// Tangani redirect balik dari Google (?oauth2=success|failed) — API Contract 1.3 langkah 4.
// Google selalu redirect ke root, jadi ditangani di sini (Beranda).
useOAuthCallback()

// GET /api/rooms/search?limit=3 — section "Kamar Pilihan"
async function loadFeaturedRooms() {
  try {
    await roomStore.fetchFeaturedRooms()
  } catch {
    // Error disimpan di roomStore.error dan ditampilkan lewat ErrorBanner
  }
}

onMounted(loadFeaturedRooms)

const features = [
  { icon: Clock, title: 'Booking Instan', desc: 'Pesan kamar dalam hitungan menit, konfirmasi langsung tampil.' },
  { icon: Wallet, title: 'Pembayaran Aman', desc: 'Transaksi diproses lewat Midtrans, transparan dan terpantau.' },
  { icon: QrCode, title: 'E-tiket QR', desc: 'Cukup tunjukkan QR code ke resepsionis, tanpa antre cetak.' },
  { icon: ShieldCheck, title: 'Harga Transparan', desc: 'Subtotal, pajak, dan total ditampilkan jelas sebelum bayar.' },
]
</script>

<template>
  <div>
    <!-- Hero -->
    <section class="relative">
      <div class="relative h-[62vh] min-h-[420px] w-full overflow-hidden sm:h-[68vh]">
        <img
          src="https://picsum.photos/seed/hotel-hero/1600/1000"
          alt="Hotel"
          class="h-full w-full object-cover"
        />
        <div class="absolute inset-0 bg-gradient-to-t from-primary-strong/85 via-primary-strong/35 to-primary-strong/10" />
        <div class="container relative flex h-full flex-col justify-center pb-20 text-white sm:pb-24">
          <span class="mb-3 inline-flex w-fit items-center rounded-full bg-accent px-3 py-1 text-xs font-bold text-accent-foreground">
            Booking Online 24 Jam
          </span>
          <h1 class="max-w-xl text-4xl font-extrabold leading-tight tracking-tight sm:text-5xl">
            Menginap Nyaman, Tanpa Ribet
          </h1>
          <p class="mt-3 max-w-md text-white/90">
            Cari, pesan, dan bayar kamar hotel favorit Anda dalam satu tempat — e-tiket QR langsung siap ditunjukkan ke resepsionis.
          </p>
        </div>
      </div>

      <!-- Search bar melayang, menjembatani hero & konten (signature layout) -->
      <div class="container relative -mt-16 sm:-mt-14">
        <RoomSearchBar variant="hero" />
      </div>
    </section>

    <!-- Fitur singkat -->
    <section class="container mt-16 sm:mt-20">
      <div class="grid grid-cols-2 gap-4 sm:grid-cols-4 sm:gap-6">
        <div v-for="feature in features" :key="feature.title" class="rounded-xl border border-border p-4 sm:p-5">
          <span class="mb-3 flex h-10 w-10 items-center justify-center rounded-lg bg-primary/10 text-primary">
            <component :is="feature.icon" class="h-5 w-5" />
          </span>
          <h3 class="text-sm font-bold text-foreground sm:text-base">{{ feature.title }}</h3>
          <p class="mt-1 text-xs text-muted-foreground sm:text-sm">{{ feature.desc }}</p>
        </div>
      </div>
    </section>

    <!-- Kamar Pilihan (info saja, tidak bisa diklik, tanpa link "lihat semua kamar") -->
    <section class="container mt-16 sm:mt-20 mb-20">
      <div class="mb-6">
        <h2 class="text-2xl font-extrabold tracking-tight text-foreground sm:text-3xl">Kamar Pilihan</h2>
        <p class="mt-1 text-muted-foreground">Beberapa tipe kamar favorit tamu kami.</p>
      </div>

      <LoadingSpinner v-if="roomStore.loading.featured" />
      <div v-else-if="roomStore.error" class="flex flex-col items-center gap-3 rounded-xl border border-dashed border-border py-12 text-center">
        <ErrorBanner :message="getErrorMessage(roomStore.error)" />
        <Button variant="outline" @click="loadFeaturedRooms">Coba Lagi</Button>
      </div>
      <div v-else-if="roomStore.featuredRooms.length" class="grid grid-cols-1 gap-5 items-start sm:grid-cols-3">
        <RoomCard v-for="room in roomStore.featuredRooms" :key="room.id" :room="room" :clickable="false" />
      </div>
      <div v-else class="rounded-xl border border-dashed border-border py-12 text-center text-muted-foreground">
        Belum ada kamar tersedia saat ini.
      </div>
    </section>
  </div>
</template>
