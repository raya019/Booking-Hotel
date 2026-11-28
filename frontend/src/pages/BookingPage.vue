<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { CalendarDays, Users, ShieldCheck } from '@lucide/vue'
import { Card, CardContent, CardHeader, CardTitle } from '@/shared/components/ui/card'
import { Input } from '@/shared/components/ui/input'
import { Button } from '@/shared/components/ui/button'
import { Separator } from '@/shared/components/ui/separator'
import { LoadingSpinner, ErrorBanner } from '@/shared/components/common'
import { useRoomStore } from '@/stores/room.store'
import { useBookingStore } from '@/stores/booking.store'
import { useMidtransSnap } from '@/features/payments/composables/useMidtransSnap'
import { formatCurrency, formatDate, nightsBetween, toLocalDateString } from '@/shared/utils/format'
import { getErrorMessage, getFieldErrors } from '@/shared/utils/error'

const props = defineProps({ roomId: { type: String, required: true } })
const route = useRoute()
const router = useRouter()
const roomStore = useRoomStore()
const bookingStore = useBookingStore()
const { pay } = useMidtransSnap()

// GET /api/rooms/{id}
async function loadRoomDetail() {
  try {
    await roomStore.fetchRoomDetail(props.roomId)
  } catch {
    // Error disimpan di roomStore.error
  }
}

onMounted(loadRoomDetail)

const now = new Date()
const defaultCheckIn = toLocalDateString(now)
const defaultCheckOut = toLocalDateString(new Date(now.getFullYear(), now.getMonth(), now.getDate() + 1))

const checkIn = computed(() => route.query.checkIn || defaultCheckIn)
const checkOut = computed(() => route.query.checkOut || defaultCheckOut)
const adults = computed(() => Math.max(2, Number(route.query.adults) || 2))
const children = computed(() => Math.max(0, Number(route.query.children) || 0))
const totalGuests = computed(() => adults.value + children.value)
const nights = computed(() => nightsBetween(checkIn.value, checkOut.value))

const room = computed(() => roomStore.currentRoom)
const subTotal = computed(() => (room.value ? room.value.basePrice * nights.value : 0))
const taxAmount = computed(() => Math.round(subTotal.value * 0.1))
const totalAmount = computed(() => subTotal.value + taxAmount.value)

const guestForm = reactive({ guestName: '', guestEmail: '', guestPhone: '', guestIdNumber: '' })
const submitting = ref(false)
const errorMessage = ref('')
const fieldErrors = ref({})

/**
 * Alur: POST /api/bookings mengembalikan string `snapToken` langsung.
 * Saat transaksi selesai/pending/error di popup Snap, gunakan `result.order_id`
 * dari callback Midtrans untuk mengecek status pembayaran di `/payment/callback?order_id=...`.
 * Jika popup ditutup langsung (`onClose`), arahkan ke `/bookings`.
 */
async function handleSubmit() {
  submitting.value = true
  errorMessage.value = ''
  fieldErrors.value = {}

  try {
    const snapToken = await bookingStore.createBooking({
      id: props.roomId,
      checkIn: checkIn.value,
      checkOut: checkOut.value,
      ...guestForm,
    })

    submitting.value = false
    await pay(snapToken, {
      onSuccess(result) {
        if (result?.order_id) {
          router.push({ path: '/payment/callback', query: { order_id: result.order_id } })
        } else {
          router.push('/bookings')
        }
      },
      onPending(result) {
        if (result?.order_id) {
          router.push({ path: '/payment/callback', query: { order_id: result.order_id } })
        } else {
          router.push('/bookings')
        }
      },
      onError(result) {
        if (result?.order_id) {
          router.push({ path: '/payment/callback', query: { order_id: result.order_id } })
        } else {
          router.push('/bookings')
        }
      },
      onClose() {
        router.push('/bookings')
      },
    })
  } catch (err) {
    errorMessage.value = getErrorMessage(err)
    fieldErrors.value = getFieldErrors(err)
    submitting.value = false
  }
}
</script>

<template>
  <div class="container py-8 sm:py-10">
    <h1 class="mb-6 text-2xl font-extrabold tracking-tight text-foreground sm:text-3xl">Booking &amp; Pembayaran</h1>

    <LoadingSpinner v-if="roomStore.loading.detail" min-height="24rem" />

    <div v-else-if="roomStore.error" class="flex flex-col items-center gap-3 py-24 text-center">
      <ErrorBanner :message="getErrorMessage(roomStore.error)" />
      <Button variant="outline" @click="loadRoomDetail">Coba Lagi</Button>
    </div>

    <div v-else-if="room" class="grid grid-cols-1 gap-8 lg:grid-cols-[1.5fr_1fr] lg:items-start">
      <!-- Form Data Tamu -->
      <Card>
        <CardHeader>
          <CardTitle>Data Tamu</CardTitle>
        </CardHeader>
        <CardContent>
          <ErrorBanner v-if="errorMessage" class="mb-4" :message="errorMessage" />

          <form class="space-y-4" @submit.prevent="handleSubmit">
            <div class="space-y-1.5">
              <label class="text-sm font-medium text-foreground">Nama Lengkap Tamu</label>
              <Input v-model="guestForm.guestName" placeholder="Sesuai identitas" required />
              <p v-if="fieldErrors.guestName" class="text-xs text-destructive">{{ fieldErrors.guestName }}</p>
            </div>
            <div class="grid grid-cols-1 gap-4 sm:grid-cols-2">
              <div class="space-y-1.5">
                <label class="text-sm font-medium text-foreground">Email</label>
                <Input v-model="guestForm.guestEmail" type="email" placeholder="nama@email.com" required />
                <p v-if="fieldErrors.guestEmail" class="text-xs text-destructive">{{ fieldErrors.guestEmail }}</p>
              </div>
              <div class="space-y-1.5">
                <label class="text-sm font-medium text-foreground">Nomor Telepon</label>
                <Input v-model="guestForm.guestPhone" type="tel" placeholder="08xxxxxxxxxx" required />
                <p v-if="fieldErrors.guestPhone" class="text-xs text-destructive">{{ fieldErrors.guestPhone }}</p>
              </div>
            </div>
            <div class="space-y-1.5">
              <label class="text-sm font-medium text-foreground">Nomor Identitas (KTP/Paspor)</label>
              <Input v-model="guestForm.guestIdNumber" placeholder="Nomor identitas" required />
              <p v-if="fieldErrors.guestIdNumber" class="text-xs text-destructive">{{ fieldErrors.guestIdNumber }}</p>
            </div>

            <div class="flex items-start gap-2 rounded-lg bg-secondary/70 p-3 text-xs text-muted-foreground">
              <ShieldCheck class="mt-0.5 h-4 w-4 shrink-0 text-primary" />
              Jendela pembayaran Midtrans (sandbox) akan muncul di atas halaman ini setelah Anda menekan tombol di bawah.
            </div>

            <Button type="submit" size="lg" class="w-full" :disabled="submitting">
              {{ submitting ? 'Memproses...' : 'Lanjutkan ke Pembayaran' }}
            </Button>
          </form>
        </CardContent>
      </Card>

      <!-- Ringkasan Booking dinamis -->
      <Card class="lg:sticky lg:top-24">
        <CardHeader>
          <CardTitle>Ringkasan Booking</CardTitle>
        </CardHeader>
        <CardContent class="space-y-4">
          <div class="flex gap-3">
            <img :src="room.coverUrl" :alt="room.name" class="h-16 w-16 rounded-lg object-cover" />
            <div>
              <p class="font-bold text-foreground">{{ room.name }}</p>
              <p class="text-sm text-muted-foreground">{{ formatCurrency(room.basePrice) }} / malam</p>
            </div>
          </div>

          <Separator />

          <dl class="space-y-2 text-sm">
            <div class="flex justify-between">
              <dt class="flex items-center gap-1.5 text-muted-foreground"><CalendarDays class="h-4 w-4" /> Check-in</dt>
              <dd class="font-medium text-foreground">{{ formatDate(checkIn) }}</dd>
            </div>
            <div class="flex justify-between">
              <dt class="flex items-center gap-1.5 text-muted-foreground"><CalendarDays class="h-4 w-4" /> Check-out</dt>
              <dd class="font-medium text-foreground">{{ formatDate(checkOut) }}</dd>
            </div>
            <div class="flex justify-between">
              <dt class="flex items-center gap-1.5 text-muted-foreground"><Users class="h-4 w-4" /> Tamu</dt>
              <dd class="font-medium text-foreground">
                {{ totalGuests }} Orang ({{ adults }} Dewasa<template v-if="children > 0">, {{ children }} Anak</template>)
              </dd>
            </div>
            <div class="flex justify-between">
              <dt class="text-muted-foreground">Durasi</dt>
              <dd class="font-medium text-foreground">{{ nights }} malam</dd>
            </div>
          </dl>

          <Separator />

          <dl class="space-y-2 text-sm">
            <div class="flex justify-between">
              <dt class="text-muted-foreground">Subtotal (estimasi)</dt>
              <dd class="text-foreground">{{ formatCurrency(subTotal) }}</dd>
            </div>
            <div class="flex justify-between">
              <dt class="text-muted-foreground">Pajak (10%)</dt>
              <dd class="text-foreground">{{ formatCurrency(taxAmount) }}</dd>
            </div>
            <div class="flex justify-between text-base font-bold">
              <dt class="text-foreground">Total</dt>
              <dd class="text-primary">{{ formatCurrency(totalAmount) }}</dd>
            </div>
          </dl>
          <p class="text-xs text-muted-foreground">
            Jumlah final dihitung ulang &amp; dikonfirmasi oleh server saat booking dibuat.
          </p>
        </CardContent>
      </Card>
    </div>
  </div>
</template>
