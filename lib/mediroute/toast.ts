'use client'

import { useSyncExternalStore } from 'react'

export type ToastTone = 'success' | 'pending' | 'error' | 'info'
export type ToastItem = { id: number; message: string; tone: ToastTone }

let toasts: ToastItem[] = []
let counter = 0
const listeners = new Set<() => void>()
const EMPTY: ToastItem[] = []

function emit() {
  listeners.forEach((l) => l())
}

export function toast(message: string, tone: ToastTone = 'success') {
  const id = ++counter
  toasts = [...toasts.slice(-2), { id, message, tone }]
  emit()
  setTimeout(() => dismissToast(id), 2600)
}

export function dismissToast(id: number) {
  toasts = toasts.filter((t) => t.id !== id)
  emit()
}

export function useToasts() {
  return useSyncExternalStore(
    (l) => {
      listeners.add(l)
      return () => listeners.delete(l)
    },
    () => toasts,
    () => EMPTY,
  )
}
