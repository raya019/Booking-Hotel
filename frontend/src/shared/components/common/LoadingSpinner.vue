<script setup>
import { Loader2 } from '@lucide/vue'

defineProps({
  /** Tinggi container - dipakai supaya spinner tidak "loncat" ke tengah viewport di halaman pendek */
  minHeight: { type: String, default: '' },
})
</script>

<template>
  <div class="flex justify-center py-16" :style="minHeight ? { minHeight } : undefined">
    <Loader2 class="h-6 w-6 animate-spin text-primary" />
  </div>
</template>
