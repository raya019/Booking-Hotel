export function formatCurrency(value) {
  if (value === null || value === undefined) return '-'
  return new Intl.NumberFormat('id-ID', {
    style: 'currency',
    currency: 'IDR',
    maximumFractionDigits: 0,
  }).format(value)
}

export function formatDate(isoString, options = {}) {
  if (!isoString) return '-'
  return new Intl.DateTimeFormat('id-ID', {
    day: 'numeric',
    month: 'long',
    year: 'numeric',
    ...options,
  }).format(new Date(isoString))
}

export function nightsBetween(checkIn, checkOut) {
  if (!checkIn || !checkOut) return 0
  const start = new Date(String(checkIn).slice(0, 10))
  const end = new Date(String(checkOut).slice(0, 10))
  const ms = end.getTime() - start.getTime()
  return Math.max(1, Math.round(ms / (1000 * 60 * 60 * 24)))
}

/**
 * Memformat objek Date menjadi string tanggal lokal 'YYYY-MM-DD'
 * (menghindari pergeseran tanggal UTC saat menggunakan toISOString() di zona waktu WIB).
 */
export function toLocalDateString(date = new Date()) {
  const year = date.getFullYear()
  const month = String(date.getMonth() + 1).padStart(2, '0')
  const day = String(date.getDate()).padStart(2, '0')
  return `${year}-${month}-${day}`
}

/**
 * Mengonversi tanggal 'YYYY-MM-DD' dari <input type="date"> menjadi string
 * LocalDateTime ISO ('YYYY-MM-DDTHH:mm:ss') yang diterima Spring Boot.
 */
export function toLocalDateTimeParam(dateValue, time = '00:00:00') {
  if (!dateValue) return null
  const str = String(dateValue)
  if (str.includes('T')) return str.slice(0, 19)
  return `${str.slice(0, 10)}T${time}`
}

export function initialsFromName(name = '') {
  return name
    .trim()
    .split(/\s+/)
    .slice(0, 2)
    .map((part) => part[0]?.toUpperCase() ?? '')
    .join('')
}
