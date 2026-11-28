import { defineStore } from 'pinia'
import { bookingService } from '@/features/bookings/services/booking.service'

export const useBookingStore = defineStore('booking', {
  state: () => ({
    bookings: [], // riwayat booking (Booking Saya)
    bookingsMeta: null,

    currentBooking: null, // booking yang baru dibuat / sedang diproses (dipakai lintas
    // halaman: BookingPage -> PaymentCallbackPage -> InvoicePage)

    loading: {
      create: false,
      history: false,
      detail: false,
      cancel: false,
    },
    error: null,
  }),

  actions: {
    /** POST /api/bookings — API Contract 4.1 (gabungan booking + payment, dikonfirmasi) */
    async createBooking(payload) {
      this.loading.create = true
      this.error = null
      try {
        const booking = await bookingService.create(payload)
        this.currentBooking = booking
        return booking
      } catch (err) {
        this.error = err
        throw err
      } finally {
        this.loading.create = false
      }
    },

    /** GET /api/bookings/{id} — API Contract 4.2 */
    async fetchBookingDetail(id) {
      this.loading.detail = true
      try {
        const booking = await bookingService.getDetail(id)
        this.currentBooking = booking
        return booking
      } finally {
        this.loading.detail = false
      }
    },

    /** GET /api/bookings — API Contract 4.3, halaman Booking Saya (dengan pagination) */
    async fetchBookingHistory({ page = 1, limit = 10, status } = {}) {
      this.loading.history = true
      this.error = null
      try {
        const { items, meta } = await bookingService.getHistory({ page, limit, status })
        this.bookings = items
        this.bookingsMeta = meta
        return items
      } catch (err) {
        this.error = err
        throw err
      } finally {
        this.loading.history = false
      }
    },

    /** PATCH /api/bookings/{id}/cancel — API Contract 4.4 */
    async cancelBooking(id) {
      this.loading.cancel = true
      try {
        const updated = await bookingService.cancel(id)
        // update in-place di list lokal supaya UI langsung ikut berubah tanpa re-fetch
        const idx = this.bookings.findIndex((b) => b.id === id)
        if (idx !== -1) this.bookings[idx] = { ...this.bookings[idx], ...updated }
        if (this.currentBooking?.id === id) this.currentBooking = { ...this.currentBooking, ...updated }
        return updated
      } finally {
        this.loading.cancel = false
      }
    },
  },
})
