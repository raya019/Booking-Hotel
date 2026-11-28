<script setup>
import { Check } from '@lucide/vue'

defineProps({
  facilities: { type: Array, required: true },
})
</script>

<template>
  <ul class="grid grid-cols-1 gap-x-6 gap-y-3 sm:grid-cols-2">
    <li v-for="facility in facilities" :key="facility" class="flex items-center gap-2.5 text-sm text-foreground">
      <span class="flex h-5 w-5 shrink-0 items-center justify-center rounded-full bg-primary/10 text-primary">
        <Check class="h-3.5 w-3.5" />
      </span>
      {{ facility }}
    </li>
  </ul>
</template>
