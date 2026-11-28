import { clsx } from 'clsx'
import { twMerge } from 'tailwind-merge'

/**
 * Menggabungkan class Tailwind dengan aman (menghindari konflik utility class).
 * Konvensi standar shadcn-vue.
 */
export function cn(...inputs) {
  return twMerge(clsx(inputs))
}
