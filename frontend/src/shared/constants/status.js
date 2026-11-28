export const BOOKING_STATUS = {
  pending: { label: 'Menunggu Pembayaran', badge: 'accent' },
  confirmed: { label: 'Terkonfirmasi', badge: 'success' },
  cancelled: { label: 'Dibatalkan', badge: 'destructive' },
}

export const PAYMENT_STATUS = {
  pending: { label: 'Menunggu Pembayaran', badge: 'accent' },
  paid: { label: 'Berhasil Dibayar', badge: 'success' },
  failed: { label: 'Gagal', badge: 'destructive' },
  refunded: { label: 'Dikembalikan', badge: 'outline' },
}
