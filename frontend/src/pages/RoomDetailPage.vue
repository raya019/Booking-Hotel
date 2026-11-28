<script setup>
import { onMounted, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { Maximize, BedDouble, Users } from '@lucide/vue'
import RoomGallery from '@/features/rooms/components/RoomGallery.vue'
import FacilityList from '@/features/rooms/components/FacilityList.vue'
import { Card, CardContent } from '@/shared/components/ui/card'
import { Button } from '@/shared/components/ui/button'
import { Separator } from '@/shared/components/ui/separator'
import { LoadingSpinner, ErrorBanner } from '@/shared/components/common'
import { useRoomStore } from '@/stores/room.store'
import { formatCurrency } from '@/shared/utils/format'
import { getErrorMessage } from '@/shared/utils/error'

const props = defineProps({ id: { type: String, required: true } })
const route = useRoute()
const router = useRouter()
const roomStore = useRoomStore()

// GET /api/rooms/{id}
async function loadDetail() {
  try {
    await roomStore.fetchRoomDetail(props.id)
  } catch {
    // Error disimpan di roomStore.error dan ditampilkan lewat ErrorBanner
  }
}

onMounted(loadDetail)
watch(() => props.id, loadDetail)

function handleBookNow() {
  router.push({
    path: `/booking/${roomStore.currentRoom.id}`,
    query: {
      checkIn: route.query.checkIn,
      checkOut: route.query.checkOut,
      adults: route.query.adults,
      children: route.query.children,
    },
  })
}
</script>

<template>
  <div class="container py-8 sm:py-10">
    <LoadingSpinner v-if="roomStore.loading.detail" min-height="24rem" />

    <div v-else-if="roomStore.error" class="flex flex-col items-center gap-3 py-24 text-center">
      <ErrorBanner :message="getErrorMessage(roomStore.error)" />
      <Button variant="outline" @click="loadDetail">Coba Lagi</Button>
    </div>

    <div v-else-if="roomStore.currentRoom" class="grid grid-cols-1 gap-8 lg:grid-cols-[1.6fr_1fr] lg:items-start">
      <div class="space-y-8">
        <RoomGallery :images="roomStore.currentRoom.imageUrls" />

        <div>
          <h1 class="text-2xl font-extrabold tracking-tight text-foreground sm:text-3xl">{{ roomStore.currentRoom.name }}</h1>
          <div class="mt-2 flex flex-wrap items-center gap-4 text-sm text-muted-foreground">
            <span v-if="roomStore.currentRoom.roomSize" class="flex items-center gap-1.5">
              <Maximize class="h-4 w-4" /> {{ roomStore.currentRoom.roomSize }} m²
            </span>
            <span v-if="roomStore.currentRoom.bedType" class="flex items-center gap-1.5">
              <BedDouble class="h-4 w-4" /> {{ roomStore.currentRoom.bedType }}
            </span>
            <span class="flex items-center gap-1.5">
              <Users class="h-4 w-4" /> Maks {{ roomStore.currentRoom.capacity }} tamu
            </span>
          </div>
          <p class="mt-4 leading-relaxed text-foreground">{{ roomStore.currentRoom.description }}</p>
        </div>

        <Separator />

        <div>
          <h2 class="mb-4 text-lg font-bold text-foreground">Fasilitas Kamar</h2>
          <FacilityList :facilities="roomStore.currentRoom.facilities || []" />
        </div>
      </div>

      <!-- Kartu booking sticky -->
      <Card class="lg:sticky lg:top-24">
        <CardContent class="space-y-4 p-5">
          <div>
            <p class="text-sm text-muted-foreground">Mulai dari</p>
            <p class="text-2xl font-extrabold text-primary">
              {{ formatCurrency(roomStore.currentRoom.basePrice) }}
              <span class="text-sm font-medium text-muted-foreground">/ malam</span>
            </p>
          </div>
          <Separator />
          <dl class="space-y-2 text-sm">
            <div v-if="roomStore.currentRoom.bedType" class="flex justify-between">
              <dt class="text-muted-foreground">Tipe Ranjang</dt>
              <dd class="font-medium text-foreground">{{ roomStore.currentRoom.bedType }}</dd>
            </div>
            <div class="flex justify-between">
              <dt class="text-muted-foreground">Kapasitas</dt>
              <dd class="font-medium text-foreground">{{ roomStore.currentRoom.capacity }} Tamu</dd>
            </div>
          </dl>
          <Button size="lg" class="w-full" @click="handleBookNow">Pesan Sekarang</Button>
          <p class="text-center text-xs text-muted-foreground">Anda akan diminta masuk dengan Google sebelum melanjutkan.</p>
        </CardContent>
      </Card>
    </div>
  </div>
</template>
