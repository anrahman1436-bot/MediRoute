export type Market = {
  id: string
  name: string
  createdAt: number
  lastUsedAt: number
}

export type Pharmacy = {
  id: string
  marketId: string
  name: string
  owner: string
  phone: string
  createdAt: number
  updatedAt: number
}

export type PharmacyStatus = 'taken' | 'pending'

export type AppData = {
  version: 1
  markets: Market[]
  pharmacies: Pharmacy[]
}

export type Tab = 'home' | 'pharmacies' | 'markets' | 'backup'

export function getStatus(pharmacy: Pharmacy): PharmacyStatus {
  return pharmacy.phone.trim() ? 'taken' : 'pending'
}
