import apiClient from '@/shared/services/http'
import { API_PATHS } from '@/shared/constants/api'
import { toLocalDateTimeParam } from '@/shared/utils/format'

export const bookingService = {
  /**
   * POST /api/bookings — Membuat booking baru sekaligus transaksi Midtrans Snap.
   * Request body sesuai RequestBooking.java di backend:
   * { id, checkIn, checkOut, guestName, guestEmail, guestPhone, guestIdNumber }
   * Response data berupa string snapToken langsung.
   */
  async create({ id, roomTypeId, checkIn, checkOut, checkInPlan, checkOutPlan, guestName, guestEmail, guestPhone, guestIdNumber }) {
    const { data } = await apiClient.post(API_PATHS.BOOKINGS.CREATE, {
      id: id || roomTypeId,
      checkIn: toLocalDateTimeParam(checkIn || checkInPlan, '14:00:00'),
      checkOut: toLocalDateTimeParam(checkOut || checkOutPlan, '12:00:00'),
      guestName,
      guestEmail,
      guestPhone,
      guestIdNumber,
    })
    return data.data // string snapToken
  },

  /** GET /api/bookings/{id} */
  async getDetail(id) {
    const { data } = await apiClient.get(API_PATHS.BOOKINGS.DETAIL(id))
    return data.data
  },

  /**
   * GET /api/bookings — Mengambil riwayat booking user (dengan pagination).
   * Parameter `status` di-convert ke UPPERCASE (PENDING, CONFIRMED, CANCELLED)
   * sesuai enum StatusBooking di Spring Boot.
   */
  async getHistory({ page = 1, limit = 10, status } = {}) {
    const { data } = await apiClient.get(API_PATHS.BOOKINGS.HISTORY, {
      params: {
        page,
        limit,
        status: status ? String(status).toUpperCase() : undefined,
      },
    })
    return { items: data.data || [], meta: data.meta }
  },

  /** PATCH /api/bookings/{id}/cancel */
  async cancel(id) {
    const { data } = await apiClient.patch(API_PATHS.BOOKINGS.CANCEL(id))
    return data.data
  },
}
