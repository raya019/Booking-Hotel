import apiClient, { resolveBackendUrl } from '@/shared/services/http'
import { API_PATHS } from '@/shared/constants/api'

export const invoiceService = {
  /**
   * GET /api/invoices/booking/{bookingId} — Mengambil detail invoice (ResponseInvoiceDetail)
   * untuk booking berstatus `confirmed`.
   */
  async getByBookingId(bookingId) {
    const { data } = await apiClient.get(API_PATHS.INVOICES.BY_BOOKING(bookingId))
    const inv = data.data
    if (!inv) return null
    return {
      ...inv,
      qrCode: resolveBackendUrl(inv.qrCode),
    }
  },

  /**
   * GET /api/invoices/{fileName}/pdf — Mengunduh file PDF invoice (`application/pdf`).
   * `pdfUrlOrName` dapat berupa path lengkap `/uploads/invoices/INV-123.pdf` atau nama file `INV-123.pdf`.
   */
  async downloadPdf(pdfUrlOrName) {
    const fileName = String(pdfUrlOrName || '').split('/').filter(Boolean).pop()
    const response = await apiClient.get(API_PATHS.INVOICES.DOWNLOAD_PDF(fileName), {
      responseType: 'blob',
    })
    return response.data
  },
}
