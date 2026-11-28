/**
 * Menormalkan error dari Axios sesuai format GlobalErrors.java di backend:
 * 1) ResponseStatusException / Auth / AccessDenied:
 *    { message: null, errors: "Pesan error string" }
 * 2) ConstraintViolationException (Bean Validation):
 *    { message: "Validation Failed", errors: { fieldName: ["pesan error"] } }
 */
export function getErrorMessage(error) {
  if (!error?.response) {
    if (error?.code === 'ECONNABORTED') {
      return 'Permintaan ke server melebihi batas waktu. Silakan coba lagi.'
    }
    return 'Tidak dapat terhubung ke server backend. Pastikan server Spring Boot sedang berjalan.'
  }
  const data = error.response.data
  if (typeof data?.errors === 'string' && data.errors) {
    return data.errors
  }
  return data?.message || 'Terjadi kesalahan. Silakan coba lagi.'
}

export function getFieldErrors(error) {
  const errors = error?.response?.data?.errors
  if (!errors || typeof errors !== 'object' || Array.isArray(errors)) {
    return {}
  }
  const normalized = {}
  for (const [key, val] of Object.entries(errors)) {
    const fieldName = key.includes('.') ? key.split('.').pop() : key
    normalized[fieldName] = Array.isArray(val) ? val[0] : String(val)
  }
  return normalized
}

export function getStatusCode(error) {
  return error?.response?.status ?? null
}
