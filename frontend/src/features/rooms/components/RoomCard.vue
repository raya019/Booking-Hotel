<script setup>
import { computed } from 'vue'
import { RouterLink, useRoute } from 'vue-router'
import { Card, CardContent } from '@/shared/components/ui/card'
import { Badge } from '@/shared/components/ui/badge'
import { formatCurrency } from '@/shared/utils/format'

const props = defineProps({
  room: { type: Object, required: true },
  clickable: { type: Boolean, default: true },
  /** hanya dipakai saat room berasal dari hasil search (GET /api/rooms/search) */
  availabilityBadge: { type: Boolean, default: false },
})

const route = useRoute()

const roomLink = computed(() => {
  if (!props.clickable) return undefined
  return {
    path: `/room/${props.room.id}`,
    query: route.query.checkIn
      ? {
          checkIn: route.query.checkIn,
          checkOut: route.query.checkOut,
          adults: route.query.adults,
          children: route.query.children,
        }
      : undefined,
  }
})
</script>

<template>
  <component :is="props.clickable ? RouterLink : 'div'" :to="roomLink">
    <Card
      class="group h-full overflow-hidden transition-shadow"
      :class="
        props.clickable
          ? 'cursor-pointer hover:shadow-lg hover:-translate-y-0.5 transition-transform'
          : ''
      "
    >
      <div class="relative aspect-4/3 w-full overflow-hidden bg-secondary">
        <img
          :src="room.coverUrl"
          :alt="room.name"
          class="h-full w-full object-cover"
          :class="props.clickable ? 'transition-transform duration-300 group-hover:scale-105' : ''"
          loading="lazy"
        />
        <Badge
          v-if="props.availabilityBadge"
          variant="success"
          class="absolute left-3 top-3 bg-white shadow-sm"
        >
          Tersedia<template v-if="room.avaibleRooms != null"> ({{ room.avaibleRooms }})</template>
        </Badge>
      </div>
      <CardContent class="space-y-1 p-4">
        <h3 class="font-bold text-foreground">{{ room.name }}</h3>
        <p class="text-sm text-muted-foreground">
          <span class="font-bold text-primary">{{ formatCurrency(room.basePrice) }}</span> / malam
        </p>
      </CardContent>
    </Card>
  </component>
</template>
