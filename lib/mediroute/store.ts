'use client'

import { useSyncExternalStore } from 'react'
import type { AppData, Market, Pharmacy } from './types'

const DATA_KEY = 'mediroute:data:v1'
const LAST_MARKET_KEY = 'mediroute:last-market'

const EMPTY: AppData = { version: 1, markets: [], pharmacies: [] }

let state: AppData = EMPTY
let loaded = false
const listeners = new Set<() => void>()

function uid() {
  if (typeof crypto !== 'undefined' && 'randomUUID' in crypto) return crypto.randomUUID()
  return `${Date.now().toString(36)}-${Math.random().toString(36).slice(2, 10)}`
}

export function isAppData(value: unknown): value is AppData {
  if (!value || typeof value !== 'object') return false
  const v = value as Partial<AppData>
  return v.version === 1 && Array.isArray(v.markets) && Array.isArray(v.pharmacies)
}

function sanitize(data: AppData): AppData {
  const now = Date.now()
  const seenMarketIds = new Set<string>()
  const markets: Market[] = data.markets
    .filter((m) => {
      if (!m || typeof m.id !== 'string' || typeof m.name !== 'string') return false
      const id = m.id.trim()
      const name = m.name.trim()
      if (!id || !name || seenMarketIds.has(id)) return false
      seenMarketIds.add(id)
      return true
    })
    .map((m) => ({
      id: m.id.trim(),
      name: m.name.trim(),
      createdAt: Number(m.createdAt) || now,
      lastUsedAt: Number(m.lastUsedAt) || Number(m.createdAt) || now,
    }))
  const marketIds = new Set(markets.map((m) => m.id))
  const seenPharmacyIds = new Set<string>()
  const pharmacies: Pharmacy[] = data.pharmacies
    .filter((p) => {
      if (!p || typeof p.id !== 'string' || typeof p.marketId !== 'string' || !marketIds.has(p.marketId)) return false
      const id = p.id.trim()
      const name = typeof p.name === 'string' ? p.name.trim() : ''
      if (!id || !name || seenPharmacyIds.has(id)) return false
      seenPharmacyIds.add(id)
      return true
    })
    .map((p) => ({
      id: p.id.trim(),
      marketId: p.marketId,
      name: String(p.name ?? '').trim(),
      owner: String(p.owner ?? '').trim(),
      phone: String(p.phone ?? '').trim(),
      createdAt: Number(p.createdAt) || now,
      updatedAt: Number(p.updatedAt) || now,
    }))
  return { version: 1, markets, pharmacies }
}

function load() {
  if (loaded || typeof window === 'undefined') return
  loaded = true
  try {
    const raw = window.localStorage.getItem(DATA_KEY)
    if (!raw) {
      state = EMPTY
      return
    }
    const parsed = JSON.parse(raw)
    if (isAppData(parsed)) state = sanitize(parsed)
    else state = EMPTY
  } catch {
    state = EMPTY
  }
}

function persist() {
  try {
    window.localStorage.setItem(DATA_KEY, JSON.stringify(state))
  } catch {
    // Storage can be full or disabled (private mode); the in-memory state still works for this session.
  }
}

function setState(updater: (prev: AppData) => AppData) {
  load()
  state = updater(state)
  persist()
  listeners.forEach((l) => l())
}

function subscribe(listener: () => void) {
  listeners.add(listener)
  const onStorage = (e: StorageEvent) => {
    if (e.key !== DATA_KEY) return
    loaded = false
    state = EMPTY
    load()
    listener()
  }
  window.addEventListener('storage', onStorage)
  return () => {
    listeners.delete(listener)
    window.removeEventListener('storage', onStorage)
  }
}

export function useAppData() {
  return useSyncExternalStore(
    subscribe,
    () => {
      load()
      return state
    },
    () => EMPTY,
  )
}

const noopSubscribe = () => () => {}
export function useIsClient() {
  return useSyncExternalStore(
    noopSubscribe,
    () => true,
    () => false,
  )
}

export function getData() {
  load()
  return state
}

export function getLastMarketId() {
  if (typeof window === 'undefined') return null
  try {
    return window.localStorage.getItem(LAST_MARKET_KEY)
  } catch {
    return null
  }
}

function rememberMarket(id: string) {
  try {
    window.localStorage.setItem(LAST_MARKET_KEY, id)
  } catch {}
}

export function findMarketByName(name: string) {
  const key = name.trim().toLocaleLowerCase()
  return getData().markets.find((m) => m.name.toLocaleLowerCase() === key)
}

export function addMarket(name: string): string {
  const trimmed = name.trim()
  if (!trimmed) return ''
  const existing = findMarketByName(trimmed)
  if (existing) return existing.id
  const now = Date.now()
  const market: Market = { id: uid(), name: trimmed, createdAt: now, lastUsedAt: now }
  setState((s) => ({ ...s, markets: [...s.markets, market] }))
  return market.id
}

export function renameMarket(id: string, name: string) {
  const trimmed = name.trim()
  if (!trimmed) return
  setState((s) => ({
    ...s,
    markets: s.markets.map((m) => (m.id === id ? { ...m, name: trimmed } : m)),
  }))
}

export function deleteMarket(id: string) {
  setState((s) => ({
    ...s,
    markets: s.markets.filter((m) => m.id !== id),
    pharmacies: s.pharmacies.filter((p) => p.marketId !== id),
  }))
}

type PharmacyInput = Pick<Pharmacy, 'marketId' | 'name' | 'owner' | 'phone'>

export function addPharmacy(input: PharmacyInput) {
  const now = Date.now()
  const pharmacy: Pharmacy = { id: uid(), ...input, createdAt: now, updatedAt: now }
  rememberMarket(input.marketId)
  setState((s) => ({
    ...s,
    markets: s.markets.map((m) => (m.id === input.marketId ? { ...m, lastUsedAt: now } : m)),
    pharmacies: [pharmacy, ...s.pharmacies],
  }))
  return pharmacy.id
}

export function updatePharmacy(id: string, patch: Partial<PharmacyInput>) {
  const now = Date.now()
  if (patch.marketId) rememberMarket(patch.marketId)
  setState((s) => ({
    ...s,
    pharmacies: s.pharmacies.map((p) => (p.id === id ? { ...p, ...patch, updatedAt: now } : p)),
  }))
}

export function deletePharmacy(id: string) {
  setState((s) => ({ ...s, pharmacies: s.pharmacies.filter((p) => p.id !== id) }))
}

export function replaceAllData(data: AppData) {
  setState(() => sanitize(data))
}

export function clearAllData() {
  setState(() => EMPTY)
}

export function loadSampleData() {
  const now = Date.now()
  const hour = 60 * 60 * 1000
  const m = (name: string, offset: number): Market => ({
    id: uid(),
    name,
    createdAt: now - offset,
    lastUsedAt: now - offset,
  })
  const mirpur = m('মিরপুর ১০', 1 * hour)
  const farmgate = m('ফার্মগেট', 3 * hour)
  const mohammadpur = m('মোহাম্মদপুর টাউন হল', 6 * hour)
  const p = (market: Market, name: string, owner: string, phone: string, offset: number): Pharmacy => ({
    id: uid(),
    marketId: market.id,
    name,
    owner,
    phone,
    createdAt: now - offset,
    updatedAt: now - offset,
  })
  const pharmacies = [
    p(mirpur, 'শিফা ফার্মেসি', 'রহিম উদ্দিন', '01711234567', 20 * 60 * 1000),
    p(mirpur, 'নিউ লাইফ মেডিকেল হল', 'করিম হোসেন', '', 35 * 60 * 1000),
    p(mirpur, 'আল-মদিনা ড্রাগস', 'জসিম মিয়া', '01819876543', 50 * 60 * 1000),
    p(farmgate, 'লাজ ফার্মা', 'সাইফুল ইসলাম', '01912345678', 2 * hour),
    p(farmgate, 'তাজমহল মেডিসিন কর্নার', 'নাসির আহমেদ', '', 2.5 * hour),
    p(mohammadpur, 'মা ফার্মেসি', 'আবুল কালাম', '01556789012', 5 * hour),
    p(mohammadpur, 'হেলথ কেয়ার ড্রাগস', 'শফিকুল আলম', '', 5.5 * hour),
    p(mohammadpur, 'সেবা মেডিকেল স্টোর', 'মনির হোসেন', '', 6 * hour),
  ]
  setState(() => ({ version: 1, markets: [mirpur, farmgate, mohammadpur], pharmacies }))
}
