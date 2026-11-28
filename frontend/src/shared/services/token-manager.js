/**
 * Penyimpan access token secara in-memory (variabel modul biasa, BUKAN Pinia store —
 * STEP 4 belum boleh pakai store). Sengaja tidak disimpan ke localStorage/sessionStorage
 * supaya tidak mudah dicuri lewat XSS; refresh token sendiri sudah aman di httpOnly cookie
 * (lihat API Contract 1.2/1.3), jadi access token cukup hidup di memori selama sesi tab ini.
 *
 * ⚠️ STEP 5: `stores/auth.store.js` (Pinia) akan membungkus/reactive-kan nilai ini —
 * http.js tetap memanggil fungsi-fungsi di sini, tidak perlu tahu soal Pinia sama sekali.
 */
let accessToken = null

export function getAccessToken() {
  return accessToken
}

export function setAccessToken(token) {
  accessToken = token
}

export function clearAccessToken() {
  accessToken = null
}
