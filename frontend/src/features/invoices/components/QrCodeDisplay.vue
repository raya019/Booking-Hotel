<script setup>
defineProps({
  /** URL gambar QR code yang di-generate oleh backend (mis. /uploads/qrcodes/booking-xxx.png) */
  value: { type: String, required: true },
  /** Teks kode referensi opsional di bawah gambar QR */
  codeText: { type: String, default: '' },
  size: { type: Number, default: 176 },
})
</script>

<template>
  <div class="inline-flex flex-col items-center gap-3 rounded-2xl border-2 border-dashed border-primary/30 bg-white p-5">
    <img
      :src="value"
      alt="QR Code Check-in"
      :style="{ width: `${size}px`, height: `${size}px` }"
      class="object-contain"
    />
    <p v-if="codeText" class="font-mono text-xs tracking-widest text-muted-foreground">{{ codeText }}</p>
  </div>
</template>
