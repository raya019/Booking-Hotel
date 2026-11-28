<script setup>
import { onMounted, ref, watch } from 'vue'
import { useRouter } from 'vue-router'
import { CalendarDays, Ticket, XCircle, LogIn } from '@lucide/vue'
import { Card, CardContent } from '@/shared/components/ui/card'
import { Button } from '@/shared/components/ui/button'
import { Badge } from '@/shared/components/ui/badge'
import { Separator } from '@/shared/components/ui/separator'
import { Tabs, TabsList, TabsTrigger } from '@/shared/components/ui/tabs'
import { LoadingSpinner, ErrorBanner } from '@/shared/components/common'
import { useAuthStore } from '@/stores/auth.store'
import { useBookingStore } from '@/stores/booking.store'
import { useUiState } from '@/composables/useUiState'
import { paymentService } from '@/features/payments/services/payment.service'
import { useMidtransSnap } from '@/features/payments/composables/useMidtransSnap'
import { BOOKING_STATUS } from '@/shared/constants/status'
import { formatCurrency, formatDate } from '@/shared/utils/format'
import { getErrorMessage } from '@/shared/utils/error'

const router = useRouter()
const authStore = useAuthStore()
const bookingStore = useBookingStore()
const { openLoginModal } = useUiState()
const { pay } = useMidtransSnap()

const statusFilter = ref('all')
const statusTabs = [
  { value: 'all', label: 'Semua' },
  { value: 'pending', label: 'Menunggu' },
  { value: 'confirmed', label: 'Terkonfirmasi' },
  { value: 'cancelled', label: 'Dibatalkan' },
]

const cancellingId = ref(null)
const continuingId = ref(null)
const actionError = ref('')

/** GET /api/bookings?status= — API Contract 4.3 */
async function loadHistory() {
  if (!authStore.isLoggedIn) return
  await bookingStore.fetchBookingHistory({ status: statusFilter.value === 'all' ? undefined : statusFilter.value })
}

onMounted(loadHistory)
watch(statusFilter, loadHistory)
watch(
  () => authStore.isLoggedIn,
  (loggedIn) => {
    if (loggedIn) loadHistory()
  }
)

/** PATCH /api/bookings/{id}/cancel — API Contract 4.4 */
async function handleCancel(booking) {
  cancellingId.value = booking.id
  actionError.value = ''
  try {
    await bookingStore.cancelBooking(booking.id)
  } catch (err) {
    actionError.value = getErrorMessage(err)
  } finally {
    cancellingId.value = null
  }
}

/**
 * Melanjutkan pembayaran booking yang masih `pending` — langsung buat transaksi
 * Midtrans baru untuk bookingId yang sudah ada (tanpa balik ke pemilihan kamar),
 * lalu buka POPUP Snap (API Contract 5.1 + `useMidtransSnap`, bukan redirect).
 */
async function handleContinuePayment(booking) {
  continuingId.value = booking.id
  actionError.value = ''
  try {
    const payment = await paymentService.create({ bookingId: booking.id })
    continuingId.value = null
    await pay(payment.snapToken, {
      onSuccess() {
        router.push(`/invoice/${booking.id}`)
      },
      onPending() {
        router.push({ path: '/payment/callback', query: { bookingId: booking.id } })
      },
      onError() {
        router.push({ path: '/payment/callback', query: { bookingId: booking.id } })
      },
      onClose() {
        router.push({ path: '/payment/callback', query: { bookingId: booking.id } })
      },
    })
  } catch (err) {
    actionError.value = getErrorMessage(err)
    continuingId.value = null
  }
}
</script>

<template>
  <div class="container py-8 sm:py-10">
    <h1 class="mb-6 text-2xl font-extrabold tracking-tight text-foreground sm:text-3xl">Booking Saya</h1>

    <!-- Belum login -->
    <div v-if="!authStore.isLoggedIn" class="flex flex-col items-center rounded-2xl border border-dashed border-border py-20 text-center">
      <span class="mb-4 flex h-14 w-14 items-center justify-center rounded-full bg-primary/10 text-primary">
        <LogIn class="h-7 w-7" />
      </span>
      <h2 class="text-lg font-bold text-foreground">Masuk untuk Melihat Booking Anda</h2>
      <p class="mt-1 max-w-sm text-sm text-muted-foreground">
        Riwayat booking dan e-tiket Anda akan muncul di sini setelah Anda masuk ke akun.
      </p>
      <Button class="mt-5" size="lg" @click="openLoginModal()">Masuk</Button>
    </div>

    <!-- Sudah login -->
    <div v-else>
      <Tabs v-model="statusFilter" class="mb-5">
        <TabsList>
          <TabsTrigger v-for="tab in statusTabs" :key="tab.value" :value="tab.value">
            {{ tab.label }}
          </TabsTrigger>
        </TabsList>
      </Tabs>

      <ErrorBanner v-if="actionError" class="mb-4" :message="actionError" />

      <!-- Loading -->
      <LoadingSpinner v-if="bookingStore.loading.history" />

      <!-- Belum pernah booking sama sekali -->
      <div v-else-if="!bookingStore.bookings.length" class="flex flex-col items-center rounded-2xl border border-dashed border-border py-20 text-center">
        <Ticket class="mb-4 h-10 w-10 text-muted-foreground" />
        <h2 class="text-lg font-bold text-foreground">
          {{ statusFilter === 'all' ? 'Belum Ada Booking' : 'Tidak Ada Booking dengan Status Ini' }}
        </h2>
        <p class="mt-1 text-sm text-muted-foreground">Yuk mulai cari kamar favorit Anda.</p>
        <Button class="mt-5" size="lg" @click="router.push('/rooms')">Cari Kamar</Button>
      </div>

      <!-- Daftar booking -->
      <div v-else class="space-y-4">
        <Card v-for="booking in bookingStore.bookings" :key="booking.id">
          <CardContent class="p-5">
            <div class="flex flex-wrap items-start justify-between gap-3">
              <div>
                <p class="font-bold text-foreground">{{ booking.roomTypeName }}</p>
                <p class="mt-1 flex items-center gap-1.5 text-sm text-muted-foreground">
                  <CalendarDays class="h-3.5 w-3.5" />
                  {{ formatDate(booking.checkInPlan, { day: 'numeric', month: 'short' }) }} —
                  {{ formatDate(booking.checkOutPlan, { day: 'numeric', month: 'short', year: 'numeric' }) }}
                </p>
              </div>
              <Badge :variant="BOOKING_STATUS[booking.status].badge">{{ BOOKING_STATUS[booking.status].label }}</Badge>
            </div>

            <Separator class="my-4" />

            <div class="flex flex-wrap items-center justify-between gap-3">
              <p class="text-sm text-muted-foreground">
                Total: <span class="font-bold text-foreground">{{ formatCurrency(booking.totalAmount) }}</span>
              </p>
              <div class="flex gap-2">
                <Button v-if="booking.status === 'confirmed'" size="sm" @click="router.push(`/invoice/${booking.id}`)">
                  Lihat E-tiket
                </Button>
                <template v-if="booking.status === 'pending'">
                  <Button size="sm" :disabled="continuingId === booking.id" @click="handleContinuePayment(booking)">
                    {{ continuingId === booking.id ? 'Memproses...' : 'Bayar Sekarang' }}
                  </Button>
                  <Button
                    size="sm"
                    variant="outline"
                    :disabled="cancellingId === booking.id"
                    @click="handleCancel(booking)"
                  >
                    <XCircle class="h-3.5 w-3.5" /> Batalkan
                  </Button>
                </template>
              </div>
            </div>
          </CardContent>
        </Card>
      </div>
    </div>
  </div>
</template>
