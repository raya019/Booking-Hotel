<script setup>
import { onMounted, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { Clock, XCircle, Loader2 } from '@lucide/vue'
import { Card, CardContent } from '@/shared/components/ui/card'
import { Button } from '@/shared/components/ui/button'
import { ErrorBanner } from '@/shared/components/common'
import { paymentService } from '@/features/payments/services/payment.service'
import { getErrorMessage } from '@/shared/utils/error'

const route = useRoute()
const router = useRouter()

// 'checking' | 'pending' | 'failed' (kalau 'paid' langsung redirect, tidak pernah dirender)
const status = ref('checking')
const errorMessage = ref('')
const payment = ref(null)
const cancelling = ref(false)

/**
 * Halaman ini punya 2 cara masuk:
 *
 * 1) `?bookingId=...` — navigasi INTERNAL dari BookingPage/BookingHistoryPage setelah
 *    popup Snap ditutup/pending/error (lihat `onClose`/`onPending`/`onError` di
 *    `useMidtransSnap`). Ini jalur utama sekarang karena pakai Snap POPUP, bukan redirect.
 * 2) `?order_id=...&transaction_status=...` — fallback kalau Midtrans TETAP me-redirect
 *    top-level page (beberapa metode pembayaran di dalam popup, terutama di mobile,
 *    kadang tetap keluar dari overlay). Query param TIDAK dipercaya langsung — selalu
 *    diverifikasi ulang ke backend lewat `getByOrderId`.
 *
 * Catatan login: route ini `requiresAuth: true`, dan `main.js` sudah men-await
 * authStore.restoreSession() SEBELUM app di-mount, jadi walau jalur (2) menyebabkan
 * full page reload, status login sudah pasti benar sebelum komponen ini jalan.
 */
async function checkStatus() {
  status.value = 'checking'
  errorMessage.value = ''

  const bookingId = route.query.bookingId
  const orderId = route.query.order_id

  if (!bookingId && !orderId) {
    status.value = 'failed'
    errorMessage.value = 'Booking ID / Order ID tidak ditemukan di URL.'
    return
  }

  try {
    // GET /api/payments/booking/{bookingId} (5.2) atau
    // GET /api/payments/order/{orderId} (5.3) — tergantung jalur masuknya.
    payment.value = bookingId
      ? await paymentService.getByBookingId(bookingId)
      : await paymentService.getByOrderId(orderId)

    if (payment.value.status === 'paid') {
      router.replace(`/invoice/${payment.value.bookingId}`)
      return
    }
    if (payment.value.status === 'pending') {
      status.value = 'pending'
      return
    }
    status.value = 'failed'
  } catch (err) {
    status.value = 'failed'
    errorMessage.value = getErrorMessage(err)
  }
}

onMounted(checkStatus)

/**
 * ⚠️ ASUMSI endpoint — lihat catatan di `payment.service.js` (`cancelTransaction`).
 * Sesuaikan begitu endpoint cancel transaction asli di backend Anda siap.
 */
async function handleCancelTransaction() {
  if (!payment.value) return
  cancelling.value = true
  errorMessage.value = ''
  try {
    await paymentService.cancelTransaction(payment.value.id)
    status.value = 'failed'
    errorMessage.value = 'Transaksi dibatalkan.'
  } catch (err) {
    errorMessage.value = getErrorMessage(err)
  } finally {
    cancelling.value = false
  }
}
</script>

<template>
  <div class="container flex min-h-[70vh] items-center justify-center py-12">
    <Card class="w-full max-w-md text-center">
      <CardContent class="space-y-4 p-8">
        <template v-if="status === 'checking'">
          <Loader2 class="mx-auto h-10 w-10 animate-spin text-primary" />
          <h1 class="text-lg font-bold text-foreground">Memeriksa Status Pembayaran...</h1>
          <p class="text-sm text-muted-foreground">Mohon tunggu sebentar.</p>
        </template>

        <template v-else-if="status === 'pending'">
          <span class="mx-auto flex h-14 w-14 items-center justify-center rounded-full bg-accent/20 text-accent-hover">
            <Clock class="h-7 w-7" />
          </span>
          <h1 class="text-lg font-bold text-foreground">Menunggu Pembayaran</h1>
          <p class="text-sm text-muted-foreground">
            Kalau tadi popup pembayaran tertutup sebelum selesai, atau Anda pilih metode seperti transfer
            bank/VA, selesaikan dulu sesuai instruksi. Status di sini bisa dicek ulang kapan saja.
          </p>
          <div class="flex flex-col gap-2 pt-2 sm:flex-row">
            <Button class="flex-1" @click="checkStatus">Cek Ulang Status</Button>
            <Button variant="outline" class="flex-1" @click="router.push('/bookings')">Booking Saya</Button>
          </div>
          <Button
            variant="ghost"
            class="w-full text-destructive hover:bg-destructive/5"
            :disabled="cancelling"
            @click="handleCancelTransaction"
          >
            {{ cancelling ? 'Membatalkan...' : 'Batalkan Transaksi' }}
          </Button>
        </template>

        <template v-else-if="status === 'failed'">
          <span class="mx-auto flex h-14 w-14 items-center justify-center rounded-full bg-destructive/10 text-destructive">
            <XCircle class="h-7 w-7" />
          </span>
          <h1 class="text-lg font-bold text-foreground">
            {{ errorMessage === 'Transaksi dibatalkan.' ? 'Transaksi Dibatalkan' : 'Pembayaran Gagal' }}
          </h1>
          <ErrorBanner v-if="errorMessage" :message="errorMessage" />
          <p v-else class="text-sm text-muted-foreground">
            Transaksi dibatalkan, ditolak, atau kedaluwarsa. Anda bisa mencoba lagi dari halaman booking.
          </p>
          <div class="flex flex-col gap-2 pt-2 sm:flex-row">
            <Button class="flex-1" @click="router.push('/bookings')">Coba Lagi dari Booking Saya</Button>
            <Button variant="outline" class="flex-1" @click="router.push('/')">Kembali ke Beranda</Button>
          </div>
        </template>
      </CardContent>
    </Card>
  </div>
</template>
