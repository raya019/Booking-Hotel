/**
 * Membungkus integrasi Midtrans Snap POPUP (window.snap.pay), BUKAN pendekatan redirect
 * penuh. Snap.js dimuat sekali secara lazy (cuma saat pertama kali dibutuhkan), lalu
 * `pay(snapToken, callbacks)` membuka overlay pembayaran Midtrans di atas SPA — user
 * tidak pernah meninggalkan halaman.
 *
 * Env yang dibutuhkan (di luar `src`, taruh di `.env` root project):
 *   VITE_MIDTRANS_CLIENT_KEY=SB-Mid-client-xxxxxxxxxxxxxxxx   (client key SANDBOX)
 *   VITE_MIDTRANS_SNAP_URL=https://app.sandbox.midtrans.com/snap/snap.js
 *   (untuk production nanti tinggal ganti ke https://app.midtrans.com/snap/snap.js)
 */
const SNAP_URL =
  import.meta.env.VITE_MIDTRANS_SNAP_URL || 'https://app.sandbox.midtrans.com/snap/snap.js'
const CLIENT_KEY = import.meta.env.VITE_MIDTRANS_CLIENT_KEY || ''

let loadPromise = null

function loadSnapScript() {
  if (window.snap) return Promise.resolve()
  if (loadPromise) return loadPromise

  loadPromise = new Promise((resolve, reject) => {
    const script = document.createElement('script')
    script.src = SNAP_URL
    script.setAttribute('data-client-key', CLIENT_KEY)
    script.onload = () => resolve()
    script.onerror = () => reject(new Error('Gagal memuat Midtrans'))
    document.head.appendChild(script)
  })

  return loadPromise
}

export function useMidtransSnap() {
  /**
   * @param {string} snapToken - dari response POST /api/payments (field `snapToken`)
   * @param {{ onSuccess?: Function, onPending?: Function, onError?: Function, onClose?: Function }} callbacks
   *   - onSuccess: transaksi sukses (biasanya kartu kredit / instant payment)
   *   - onPending: transaksi dibuat tapi menunggu pembayaran (VA/transfer bank/dll)
   *   - onError: transaksi gagal di sisi Midtrans
   *   - onClose: user menutup popup TANPA transaksi selesai — status SEBENARNYA tidak
   *     pasti dari sini saja (bisa jadi sudah bayar tapi callback belum sempat jalan),
   *     jadi wajib dicek ulang ke backend (lihat `paymentService.getByBookingId`).
   */
  async function pay(snapToken, callbacks = {}) {
    await loadSnapScript()
    window.snap.pay(snapToken, callbacks)
  }

  return { pay }
}
