import apiClient from '@/shared/services/http'
import { API_PATHS } from '@/shared/constants/api'

export const paymentService = {
  /**
   * POST /api/payments — Retry/lanjutkan pembayaran pada booking yang statusnya masih `pending`.
   */
  async create({ bookingId }) {
    const { data } = await apiClient.post(API_PATHS.PAYMENTS.RETRY, { bookingId })
    return data.data // { id, bookingId, orderId, amount, status, snapToken, redirectUrl }
  },

  /** GET /api/payments/booking/{bookingId} — Status pembayaran terbaru. */
  async getByBookingId(bookingId) {
    const { data } = await apiClient.get(API_PATHS.PAYMENTS.BY_BOOKING(bookingId))
    return data.data
  },

  /**
   * GET /api/payments/order/{orderId} — Dipakai khusus di halaman PaymentCallbackPage
   * setelah Snap selesai (query param membawa `order_id`).
   */
  async getByOrderId(orderId) {
    const { data } = await apiClient.get(API_PATHS.PAYMENTS.BY_ORDER(orderId))
    return data.data
  },

  /** PATCH /api/payments/{id}/cancel */
  async cancelTransaction(paymentId) {
    const { data } = await apiClient.patch(API_PATHS.PAYMENTS.CANCEL(paymentId))
    return data.data
  },
}
