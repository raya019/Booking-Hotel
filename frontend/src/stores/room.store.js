import { defineStore } from 'pinia'
import { roomService } from '@/features/rooms/services/room.service'

export const useRoomStore = defineStore('room', {
  state: () => ({
    roomTypes: [], // untuk halaman Semua Kamar (mode polos)
    roomTypesMeta: null,

    featuredRooms: [], // untuk section "Kamar Pilihan" di Beranda (limit 3)

    searchResults: [], // untuk halaman Semua Kamar (mode hasil pencarian dari search bar)
    searchMeta: null,

    currentRoom: null, // untuk halaman Detail Kamar

    loading: {
      list: false,
      featured: false,
      search: false,
      detail: false,
    },
    error: null,
  }),

  getters: {
    roomById: (state) => (id) =>
      state.roomTypes.find((r) => r.id === id) ||
      state.searchResults.find((r) => r.id === id) ||
      state.featuredRooms.find((r) => r.id === id) ||
      null,
  },

  actions: {
    /** Halaman Semua Kamar (tanpa filter tanggal) */
    async fetchRoomList({ page = 1, limit = 10 } = {}) {
      this.loading.list = true
      this.error = null
      try {
        const { items, meta } = await roomService.getList({ page, limit })
        this.roomTypes = items
        this.roomTypesMeta = meta
        return items
      } catch (err) {
        this.error = err
        throw err
      } finally {
        this.loading.list = false
      }
    },

    /** Section "Kamar Pilihan" di Beranda (limit 3) */
    async fetchFeaturedRooms() {
      this.loading.featured = true
      this.error = null
      try {
        const { items } = await roomService.getList({ page: 1, limit: 3 })
        this.featuredRooms = items
        return items
      } catch (err) {
        this.error = err
        throw err
      } finally {
        this.loading.featured = false
      }
    },

    /** GET /api/rooms/search — hasil pencarian dari search bar */
    async searchRooms({ checkIn, checkOut, adults = 2, children = 0, page = 1, limit = 10 }) {
      this.loading.search = true
      this.error = null
      try {
        const { items, meta } = await roomService.search({
          checkIn,
          checkOut,
          adults,
          children,
          page,
          limit,
        })
        this.searchResults = items
        this.searchMeta = meta
        return items
      } catch (err) {
        this.error = err
        throw err
      } finally {
        this.loading.search = false
      }
    },

    /** GET /api/rooms/{id} — halaman Detail Kamar */
    async fetchRoomDetail(id) {
      this.loading.detail = true
      this.error = null
      try {
        const room = await roomService.getDetail(id)
        this.currentRoom = room
        return room
      } catch (err) {
        this.error = err
        throw err
      } finally {
        this.loading.detail = false
      }
    },
  },
})
