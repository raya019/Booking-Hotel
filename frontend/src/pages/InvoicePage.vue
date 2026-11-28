<script setup>
import { onMounted, ref } from 'vue'
import { Download, CheckCircle2 } from '@lucide/vue'
import { Card, CardContent } from '@/shared/components/ui/card'
import { Button } from '@/shared/components/ui/button'
import { Separator } from '@/shared/components/ui/separator'
import { LoadingSpinner, ErrorBanner } from '@/shared/components/common'
import QrCodeDisplay from '@/features/invoices/components/QrCodeDisplay.vue'
import { invoiceService } from '@/features/invoices/services/invoice.service'
import { formatCurrency, formatDate } from '@/shared/utils/format'
import { getErrorMessage } from '@/shared/utils/error'

const props = defineProps({ bookingId: { type: String, required: true } })

const invoice = ref(null)
const loading = ref(true)
const error = ref('')
const downloading = ref(false)

/** GET /api/invoices/booking/{bookingId} */
async function loadInvoice() {
  loading.value = true
  error.value = ''
  try {
    invoice.value = await invoiceService.getByBookingId(props.bookingId)
  } catch (err) {
    error.value = getErrorMessage(err)
  } finally {
    loading.value = false
  }
}

onMounted(loadInvoice)

/** GET /api/invoices/{fileName}/pdf (response Blob) */
async function handleDownloadPdf() {
  if (!invoice.value?.pdfUrl) return
  downloading.value = true
  try {
    const blob = await invoiceService.downloadPdf(invoice.value.pdfUrl)
    const url = URL.createObjectURL(blob)
    const link = document.createElement('a')
    link.href = url
    link.download = `${invoice.value.invoiceNumber || 'invoice'}.pdf`
    document.body.appendChild(link)
    link.click()
    link.remove()
    URL.revokeObjectURL(url)
  } catch (err) {
    error.value = getErrorMessage(err)
  } finally {
    downloading.value = false
  }
}
</script>

<template>
  <div class="container flex justify-center py-8 sm:py-12">
    <LoadingSpinner v-if="loading" min-height="50vh" />

    <div v-else-if="error && !invoice" class="flex min-h-[50vh] flex-col items-center justify-center gap-3 text-center">
      <ErrorBanner :message="error" />
      <Button variant="outline" @click="loadInvoice">Coba Lagi</Button>
    </div>

    <Card v-else-if="invoice" class="w-full max-w-lg overflow-hidden">
      <div class="bg-primary px-6 py-5 text-primary-foreground">
        <div class="flex items-center gap-2 text-sm font-semibold">
          <CheckCircle2 class="h-5 w-5 text-accent" />
          Booking Terkonfirmasi
        </div>
        <h1 class="mt-1 text-xl font-extrabold">E-tiket &amp; Invoice</h1>
      </div>

      <CardContent class="space-y-6 p-6">
        <ErrorBanner v-if="error" :message="error" />

        <div v-if="invoice.qrCode" class="flex justify-center">
          <QrCodeDisplay :value="invoice.qrCode" :code-text="`CHECKIN-${props.bookingId}`" />
        </div>
        <p class="text-center text-xs text-muted-foreground">
          Tunjukkan QR code ini ke resepsionis saat check-in.
        </p>

        <Separator />

        <dl class="space-y-2.5 text-sm">
          <div class="flex justify-between">
            <dt class="text-muted-foreground">No. Invoice</dt>
            <dd class="font-mono font-medium text-foreground">{{ invoice.invoiceNumber }}</dd>
          </div>
          <div class="flex justify-between">
            <dt class="text-muted-foreground">Nama Tamu</dt>
            <dd class="font-medium text-foreground">{{ invoice.name }}</dd>
          </div>
          <div class="flex justify-between">
            <dt class="text-muted-foreground">Tipe Kamar</dt>
            <dd class="font-medium text-foreground">{{ invoice.room }}</dd>
          </div>
          <div class="flex justify-between">
            <dt class="text-muted-foreground">Check-in</dt>
            <dd class="font-medium text-foreground">{{ formatDate(invoice.checkInPlan) }}</dd>
          </div>
          <div class="flex justify-between">
            <dt class="text-muted-foreground">Check-out</dt>
            <dd class="font-medium text-foreground">{{ formatDate(invoice.checkOutPlan) }}</dd>
          </div>
          <div v-if="invoice.betweenDays" class="flex justify-between">
            <dt class="text-muted-foreground">Durasi Menginap</dt>
            <dd class="font-medium text-foreground">{{ invoice.betweenDays }} malam</dd>
          </div>
        </dl>

        <Separator />

        <dl class="space-y-2 text-sm">
          <div class="flex justify-between">
            <dt class="text-muted-foreground">Subtotal</dt>
            <dd class="text-foreground">{{ formatCurrency(invoice.subTotal) }}</dd>
          </div>
          <div class="flex justify-between">
            <dt class="text-muted-foreground">Pajak (10%)</dt>
            <dd class="text-foreground">{{ formatCurrency(invoice.taxAmount) }}</dd>
          </div>
          <div class="flex justify-between text-base font-bold">
            <dt class="text-foreground">Total Dibayar</dt>
            <dd class="text-primary">{{ formatCurrency(invoice.totalAmount) }}</dd>
          </div>
        </dl>

        <Button size="lg" class="w-full" :disabled="downloading" @click="handleDownloadPdf">
          <Download class="h-4 w-4" />
          {{ downloading ? 'Menyiapkan PDF...' : 'Unduh Invoice (PDF)' }}
        </Button>
      </CardContent>
    </Card>
  </div>
</template>
