import { getStatus, type AppData } from './types'

export function computeStats(data: AppData) {
  const taken = data.pharmacies.filter((p) => getStatus(p) === 'taken').length
  const markets = data.markets
    .map((m) => {
      const list = data.pharmacies.filter((p) => p.marketId === m.id)
      return {
        id: m.id,
        name: m.name,
        total: list.length,
        taken: list.filter((p) => getStatus(p) === 'taken').length,
        lastUsedAt: m.lastUsedAt,
      }
    })
    .sort((a, b) => b.lastUsedAt - a.lastUsedAt)
  return {
    totalMarkets: data.markets.length,
    totalPharmacies: data.pharmacies.length,
    taken,
    pending: data.pharmacies.length - taken,
    markets,
  }
}
