<script setup>
import { computed, ref, watch, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import { CalendarDays, Users } from '@lucide/vue'
import RoomCard from '@/features/rooms/components/RoomCard.vue'
import RoomSearchBar from '@/features/rooms/components/RoomSearchBar.vue'
import { Badge } from '@/shared/components/ui/badge'
import { ScrollArea } from '@/shared/components/ui/scroll-area'
import { LoadingSpinner, ErrorBanner } from '@/shared/components/common'
import { useRoomStore } from '@/stores/room.store'
import { formatDate } from '@/shared/utils/format'
import { getErrorMessage } from '@/shared/utils/error'

const route = useRoute()
const roomStore = useRoomStore()

const isSearchMode = computed(() => Boolean(route.query.checkIn && route.query.checkOut))
const isLoading = computed(() => (isSearchMode.value ? roomStore.loading.search : roomStore.loading.list))
const rooms = computed(() => (isSearchMode.value ? roomStore.searchResults : roomStore.roomTypes))

const adultsCount = computed(() => Math.max(2, Number(route.query.adults) || 2))
const childrenCount = computed(() => Math.max(0, Number(route.query.children) || 0))

const activeFilter = ref('Semua')
const filterChips = computed(() => ['Semua', ...rooms.value.map((r) => r.name)])

const filteredRooms = computed(() => {
  if (activeFilter.value === 'Semua') return rooms.value
  return rooms.value.filter((r) => r.name === activeFilter.value)
})

async function loadRooms() {
  activeFilter.value = 'Semua'
  try {
    if (isSearchMode.value) {
      await roomStore.searchRooms({
        checkIn: route.query.checkIn,
        checkOut: route.query.checkOut,
        adults: adultsCount.value,
        children: childrenCount.value,
      })
    } else {
      await roomStore.fetchRoomList()
    }
  } catch {
    // Error disimpan di roomStore.error dan ditampilkan lewat ErrorBanner
  }
}

onMounted(loadRooms)
watch(
  () => [route.query.checkIn, route.query.checkOut, route.query.adults, route.query.children],
  loadRooms
)
</script>

<template>
  <div class="container py-8 sm:py-10">
    <div class="mb-6">
      <h1 class="text-2xl font-extrabold tracking-tight text-foreground sm:text-3xl">Semua Kamar</h1>
      <p class="mt-1 text-muted-foreground">Pilih tipe kamar yang sesuai kebutuhan Anda.</p>
    </div>

    <!-- Ringkasan pencarian, hanya tampil kalau datang dari search bar Beranda -->
    <div v-if="isSearchMode" class="mb-6 space-y-4">
      <div class="flex flex-wrap items-center gap-2 rounded-xl border border-primary/20 bg-primary/5 px-4 py-3">
        <Badge variant="default">
          <CalendarDays class="mr-1 h-3.5 w-3.5" />
          {{ formatDate(route.query.checkIn, { day: 'numeric', month: 'short' }) }} —
          {{ formatDate(route.query.checkOut, { day: 'numeric', month: 'short' }) }}
        </Badge>
        <Badge variant="default">
          <Users class="mr-1 h-3.5 w-3.5" />
          {{ adultsCount }} Dewasa<template v-if="childrenCount > 0">, {{ childrenCount }} Anak</template>
        </Badge>
        <span class="text-sm text-muted-foreground">Menampilkan kamar yang tersedia untuk tanggal ini.</span>
      </div>
      <RoomSearchBar variant="compact" />
    </div>

    <ErrorBanner v-if="roomStore.error" class="mb-6" :message="getErrorMessage(roomStore.error)" />

    <!-- Filter chip per tipe kamar (scroll horizontal di layar sempit) -->
    <ScrollArea v-if="rooms.length" orientation="horizontal" class="mb-6 w-full">
      <div class="flex w-max gap-2 pb-2">
        <button
          v-for="chip in filterChips"
          :key="chip"
          type="button"
          class="whitespace-nowrap rounded-full border px-4 py-1.5 text-sm font-semibold transition-colors"
          :class="
            activeFilter === chip
              ? 'border-primary bg-primary text-primary-foreground'
              : 'border-border bg-white text-muted-foreground hover:border-primary/40 hover:text-foreground'
          "
          @click="activeFilter = chip"
        >
          {{ chip }}
        </button>
      </div>
    </ScrollArea>

    <LoadingSpinner v-if="isLoading" />
    <div v-else-if="filteredRooms.length" class="grid grid-cols-1 gap-5 items-start sm:grid-cols-2 lg:grid-cols-3">
      <RoomCard
        v-for="room in filteredRooms"
        :key="room.id"
        :room="room"
        :clickable="true"
        :availability-badge="isSearchMode"
      />
    </div>
    <div v-else class="rounded-xl border border-dashed border-border py-16 text-center text-muted-foreground">
      {{ isSearchMode ? 'Tidak ada kamar tersedia untuk tanggal ini.' : 'Tidak ada kamar yang cocok dengan filter ini.' }}
    </div>
  </div>
</template>
