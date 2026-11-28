<script setup>
import { ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { CalendarDays, Users, Search } from '@lucide/vue'
import { Button } from '@/shared/components/ui/button'
import { Input } from '@/shared/components/ui/input'
import { toLocalDateString } from '@/shared/utils/format'

const props = defineProps({
  /** 'hero' = kartu besar melayang di Beranda, 'compact' = strip filter di halaman Semua Kamar */
  variant: { type: String, default: 'hero' },
})

const route = useRoute()
const router = useRouter()

const now = new Date()
const today = toLocalDateString(now)
const tomorrow = toLocalDateString(new Date(now.getFullYear(), now.getMonth(), now.getDate() + 1))

const checkIn = ref(route.query.checkIn || today)
const checkOut = ref(route.query.checkOut || tomorrow)
const adults = ref(Math.max(2, Number(route.query.adults) || 2))
const children = ref(Math.max(0, Number(route.query.children) || 0))

watch(
  () => [route.query.checkIn, route.query.checkOut, route.query.adults, route.query.children],
  ([qIn, qOut, qAdults, qChildren]) => {
    if (qIn) checkIn.value = qIn
    if (qOut) checkOut.value = qOut
    if (qAdults !== undefined) adults.value = Math.max(2, Number(qAdults) || 2)
    if (qChildren !== undefined) children.value = Math.max(0, Number(qChildren) || 0)
  }
)

function handleSearch() {
  router.push({
    path: '/rooms',
    query: {
      checkIn: checkIn.value,
      checkOut: checkOut.value,
      adults: Math.max(2, Number(adults.value) || 2),
      children: Math.max(0, Number(children.value) || 0),
    },
  })
}
</script>

<template>
  <div
    :class="[
      'rounded-2xl border border-border bg-white shadow-xl',
      props.variant === 'hero' ? 'p-4 sm:p-5' : 'p-3',
    ]"
  >
    <form
      class="grid grid-cols-1 items-end gap-3 sm:grid-cols-2 lg:grid-cols-[1fr_1fr_0.55fr_0.55fr_auto]"
      @submit.prevent="handleSearch"
    >
      <div class="space-y-1.5">
        <label class="flex items-center gap-1.5 text-xs font-bold uppercase tracking-wide text-muted-foreground">
          <CalendarDays class="h-3.5 w-3.5" /> Check-in
        </label>
        <Input v-model="checkIn" type="date" :min="today" required />
      </div>
      <div class="space-y-1.5">
        <label class="flex items-center gap-1.5 text-xs font-bold uppercase tracking-wide text-muted-foreground">
          <CalendarDays class="h-3.5 w-3.5" /> Check-out
        </label>
        <Input v-model="checkOut" type="date" :min="checkIn" required />
      </div>
      <div class="space-y-1.5">
        <label class="flex items-center gap-1.5 text-xs font-bold uppercase tracking-wide text-muted-foreground">
          <Users class="h-3.5 w-3.5" /> Dewasa
        </label>
        <Input v-model.number="adults" type="number" min="2" max="10" required />
      </div>
      <div class="space-y-1.5">
        <label class="flex items-center gap-1.5 text-xs font-bold uppercase tracking-wide text-muted-foreground">
          <Users class="h-3.5 w-3.5" /> Anak-anak
        </label>
        <Input v-model.number="children" type="number" min="0" max="10" required />
      </div>
      <Button type="submit" size="lg" variant="accent" class="w-full lg:w-auto">
        <Search class="h-4 w-4" />
        Cari Kamar
      </Button>
    </form>
  </div>
</template>
