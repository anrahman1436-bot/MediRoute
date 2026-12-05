'use client'

import { Clock, MapPinned, PhoneCall, Store } from 'lucide-react'
import { useT } from '@/lib/mediroute/i18n'
import { computeStats } from '@/lib/mediroute/stats'
import { useAppData } from '@/lib/mediroute/store'
import type { Pharmacy, PharmacyStatus } from '@/lib/mediroute/types'
import { EmptyState } from './empty-state'
import { MarketProgressRow } from './market-progress-row'
import { PharmacyCard } from './pharmacy-card'
import { RouteProgress } from './route-progress'
import { StatCard } from './stat-card'

type Props = {
  onAdd: () => void
  onOpenPharmacies: (filter: { marketId?: string; status?: PharmacyStatus }) => void
  onOpenMarkets: () => void
  onEdit: (p: Pharmacy) => void
  onAddNumber: (p: Pharmacy) => void
}

export function DashboardView({ onAdd, onOpenPharmacies, onOpenMarkets, onEdit, onAddNumber }: Props) {
  const { t } = useT()
  const data = useAppData()
  const stats = computeStats(data)
  const marketNames = new Map(data.markets.map((m) => [m.id, m.name]))
  const recent = [...data.pharmacies].sort((a, b) => b.updatedAt - a.updatedAt).slice(0, 3)

  if (stats.totalPharmacies === 0 && stats.totalMarkets === 0) {
    return <EmptyState onAdd={onAdd} />
  }

  return (
    <div className="flex flex-col gap-6">
      <RouteProgress taken={stats.taken} total={stats.totalPharmacies} />

      <div className="grid grid-cols-2 gap-3">
        <StatCard index={0} label={t('totalMarkets')} value={stats.totalMarkets} icon={MapPinned} tone="ink" onClick={onOpenMarkets} />
        <StatCard index={1} label={t('totalPharmacies')} value={stats.totalPharmacies} icon={Store} tone="muted" onClick={() => onOpenPharmacies({})} />
        <StatCard index={2} label={t('numbersTaken')} value={stats.taken} icon={PhoneCall} tone="primary" onClick={() => onOpenPharmacies({ status: 'taken' })} />
        <StatCard index={3} label={t('pending')} value={stats.pending} icon={Clock} tone="accent" onClick={() => onOpenPharmacies({ status: 'pending' })} />
      </div>

      {stats.markets.length > 0 && (
        <section aria-labelledby="breakdown-heading" className="rounded-3xl border border-border bg-card p-2 shadow-sm">
          <div className="flex items-center justify-between gap-3 px-3 pt-2 pb-1">
            <h2 id="breakdown-heading" className="min-w-0 truncate font-heading text-lg font-semibold">
              {t('marketBreakdown')}
            </h2>
            <button type="button" onClick={onOpenMarkets} className="shrink-0 py-1 text-sm font-semibold whitespace-nowrap text-primary">

              {t('seeAll')}
            </button>
          </div>
          <ul className="flex flex-col">
            {stats.markets.slice(0, 5).map((m, i) => (
              <MarketProgressRow key={m.id} market={m} index={i} onOpen={(id) => onOpenPharmacies({ marketId: id })} />
            ))}
          </ul>
        </section>
      )}

      {recent.length > 0 && (
        <section aria-labelledby="recent-heading" className="flex flex-col gap-3">
          <div className="flex items-center justify-between gap-3 px-1">
            <h2 id="recent-heading" className="min-w-0 truncate font-heading text-lg font-semibold">
              {t('recent')}
            </h2>
            <button type="button" onClick={() => onOpenPharmacies({})} className="shrink-0 py-1 text-sm font-semibold whitespace-nowrap text-primary">
              {t('seeAll')}
            </button>
          </div>
          <ul className="flex flex-col gap-2.5">
            {recent.map((p, i) => (
              <PharmacyCard
                key={p.id}
                index={i}
                pharmacy={p}
                marketName={marketNames.get(p.marketId)}
                onEdit={onEdit}
                onAddNumber={onAddNumber}
              />
            ))}
          </ul>
        </section>
      )}
    </div>
  )
}
