import { createApp } from 'vue'
import { createPinia } from 'pinia'
import App from './app/App.vue'
import router from './router'
import { useAuthStore } from './stores/auth.store'
import './assets/global.css'

const app = createApp(App)
const pinia = createPinia()

app.use(pinia)
app.use(router)

// Coba pulihkan sesi (tukar cookie httpOnly refreshToken -> access token + data user)
// SEBELUM app di-mount, supaya router guard (lihat router/guards.js) tidak sempat
// salah kira user "belum login" pada render pertama — penting terutama setelah full
// page reload akibat redirect Midtrans/Google OAuth.
const authStore = useAuthStore()
authStore.restoreSession().finally(() => {
  app.mount('#app')
})
