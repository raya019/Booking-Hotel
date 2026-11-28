<script setup>
import { AlertCircle } from '@lucide/vue'

defineProps({
  message: { type: String, required: true },
})
</script>

<template>
  <div class="flex items-start gap-2 rounded-lg border border-destructive/30 bg-destructive/5 p-3 text-sm text-destructive">
    <AlertCircle class="mt-0.5 h-4 w-4 shrink-0" />
    {{ message }}
  </div>
</template>
