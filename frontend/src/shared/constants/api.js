/**
 * Daftar seluruh path endpoint API backend Spring Boot.
 * Path relatif terhadap `VITE_API_BASE_URL` (`http://localhost:8000/api`),
 * kecuali `AUTH.OAUTH2_GOOGLE` yang berada di root origin (`http://localhost:8000`).
 */
export const API_PATHS = {
  AUTH: {
    OAUTH2_GOOGLE: '/oauth2/authorization/google',
    REFRESH_TOKEN: '/auth/refreshToken',
  },
  USER: {
    CURRENT: '/user/current',
    LOGOUT: '/user/logout',
  },
  ROOMS: {
    SEARCH: '/rooms/search',
    DETAIL: (idRoom) => `/rooms/${idRoom}`,
  },
  BOOKINGS: {
    BASE: '/bookings',
    CREATE: '/bookings',
    HISTORY: '/bookings',
    DETAIL: (id) => `/bookings/${id}`,
    CANCEL: (id) => `/bookings/${id}/cancel`,
  },
  PAYMENTS: {
    BASE: '/payments',
    RETRY: '/payments',
    BY_BOOKING: (bookingId) => `/payments/booking/${bookingId}`,
    BY_ORDER: (orderId) => `/payments/order/${orderId}`,
    CANCEL: (id) => `/payments/${id}/cancel`,
    NOTIFICATION: '/payments/notification',
  },
  INVOICES: {
    BY_BOOKING: (bookingId) => `/invoices/booking/${bookingId}`,
    DOWNLOAD_PDF: (fileName) => `/invoices/${encodeURIComponent(fileName)}/pdf`,
  },
}
