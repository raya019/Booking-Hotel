import { createRouter, createWebHistory } from 'vue-router'
import { requireAuthGuard } from './guards'

const routes = [
  {
    path: '/',
    name: 'home',
    component: () => import('@/pages/HomePage.vue'),
    meta: { title: 'Beranda' },
  },
  {
    path: '/rooms',
    name: 'rooms',
    component: () => import('@/pages/RoomListPage.vue'),
    meta: { title: 'Semua Kamar' },
  },
  {
    path: '/room/:id',
    name: 'room-detail',
    component: () => import('@/pages/RoomDetailPage.vue'),
    props: true,
    meta: { title: 'Detail Kamar' },
  },
  {
    path: '/booking/:roomId',
    name: 'booking',
    component: () => import('@/pages/BookingPage.vue'),
    props: true,
    meta: { title: 'Booking & Pembayaran', requiresAuth: true },
  },
  {
    path: '/payment/callback',
    name: 'payment-callback',
    component: () => import('@/pages/PaymentCallbackPage.vue'),
    meta: { title: 'Status Pembayaran', requiresAuth: true },
  },
  {
    path: '/invoice/:bookingId',
    name: 'invoice',
    component: () => import('@/pages/InvoicePage.vue'),
    props: true,
    meta: { title: 'E-tiket & Invoice', requiresAuth: true },
  },
  {
    path: '/bookings',
    name: 'booking-history',
    component: () => import('@/pages/BookingHistoryPage.vue'),
    meta: { title: 'Booking Saya' },
  },
  {
    path: '/account',
    name: 'account',
    component: () => import('@/pages/AccountPage.vue'),
    meta: { title: 'Akun' },
  },
]

const router = createRouter({
  history: createWebHistory(),
  routes,
  scrollBehavior() {
    return { top: 0 }
  },
})

router.beforeEach(requireAuthGuard)

// router.afterEach((to) => {
//   document.title = to.meta?.title ? `${to.meta.title} — Hotel Booking` : 'Hotel Booking'
// })

export default router
