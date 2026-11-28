<script setup>
import { ref, computed } from 'vue'

const props = defineProps({
  images: { type: Array, required: true }, // array of url string, urutan [0] dipakai sbg utama
})

const activeIndex = ref(0)
const activeImage = computed(() => props.images[activeIndex.value] ?? props.images[0])
</script>

<template>
  <div class="space-y-3">
    <div class="aspect-[16/10] w-full overflow-hidden rounded-2xl bg-secondary">
      <img :src="activeImage" alt="" class="h-full w-full object-cover" />
    </div>
    <div v-if="images.length > 1" class="grid grid-cols-4 gap-3 sm:grid-cols-5">
      <button
        v-for="(img, idx) in images"
        :key="idx"
        type="button"
        class="aspect-square overflow-hidden rounded-lg ring-2 transition-all"
        :class="idx === activeIndex ? 'ring-primary' : 'ring-transparent opacity-80 hover:opacity-100'"
        @click="activeIndex = idx"
      >
        <img :src="img" alt="" class="h-full w-full object-cover" />
      </button>
    </div>
  </div>
</template>
