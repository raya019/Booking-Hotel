import apiClient, { resolveBackendUrl } from '@/shared/services/http'
import { API_PATHS } from '@/shared/constants/api'
import { toLocalDateString, toLocalDateTimeParam } from '@/shared/utils/format'

function getDefaultDates() {
  const now = new Date()
  const tomorrow = new Date(now.getFullYear(), now.getMonth(), now.getDate() + 1)
  return {
    checkIn: toLocalDateString(now),
    checkOut: toLocalDateString(tomorrow),
  }
}

export const roomService = {
  /**
   * GET /api/rooms/search — Mencari tipe kamar yang tersedia berdasarkan
   * checkIn (LocalDateTime), checkOut (LocalDateTime), adults (min 2), dan children (min 0).
   */
  async search({ checkIn, checkOut, adults = 2, children = 0, page = 1, limit = 10 }) {
    const defaults = getDefaultDates()
    const { data } = await apiClient.get(API_PATHS.ROOMS.SEARCH, {
      params: {
        checkIn: toLocalDateTimeParam(checkIn || defaults.checkIn, '14:00:00'),
        checkOut: toLocalDateTimeParam(checkOut || defaults.checkOut, '12:00:00'),
        adults: Math.max(2, Number(adults) || 2),
        children: Math.max(0, Number(children) || 0),
        page,
        limit,
      },
    })
    const items = (data.data || []).map((item) => ({
      ...item,
      coverUrl: resolveBackendUrl(item.coverUrl || item.cover),
    }))
    return { items, meta: data.meta }
  },

  /**
   * Memanggil GET /api/rooms/search dengan parameter default (hari ini - besok,
   * adults=2, children=0) untuk halaman Semua Kamar (tanpa filter) & Kamar Pilihan di Beranda.
   */
  async getList({ page = 1, limit = 10 } = {}) {
    const { checkIn, checkOut } = getDefaultDates()
    return this.search({ checkIn, checkOut, adults: 2, children: 0, page, limit })
  },

  /**
   * GET /api/rooms/{idRoom} — Mengambil detail tipe kamar.
   * Menormalisasi field `cover` dan `images` dari ResponseDetailRoom backend
   * menjadi `coverUrl` dan `imageUrls` agar siap dipakai RoomGallery & BookingPage.
   */
  async getDetail(id) {
    const { data } = await apiClient.get(API_PATHS.ROOMS.DETAIL(id))
    const room = data.data
    if (!room) return null
    const coverUrl = resolveBackendUrl(room.coverUrl || room.cover || '')
    const rawImages = (Array.isArray(room.imageUrls)
      ? room.imageUrls
      : Array.isArray(room.images)
        ? room.images
        : []
    ).map((u) => resolveBackendUrl(u))
    const imageUrls = coverUrl ? [coverUrl, ...rawImages.filter((u) => u && u !== coverUrl)] : rawImages
    return {
      ...room,
      coverUrl,
      imageUrls,
    }
  },
}
