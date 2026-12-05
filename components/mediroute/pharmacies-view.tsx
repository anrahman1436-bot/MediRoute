'use client'

import { AnimatePresence, motion } from 'framer-motion'
import { SearchX, Search, X } from 'lucide-react'
import { useDeferredValue, useMemo } from 'react'
import { useT } from '@/lib/mediroute/i18n'
import { normalizePhone } from '@/lib/mediroute/phone'
import { useAppData } from '@/lib/mediroute/store'
import { getStatus, type Pharmacy, type PharmacyStatus } from '@/lib/mediroute/types'
import { chipRailClass, fieldClass } from '@/lib/mediroute/ui'
import { cn } from '@/lib/utils'
import { PharmacyCard } from './pharmacy-card'

export type PharmacyFilter = {
  marketId: string | null
  status: PharmacyStatus | 'all'
  query: string
}

type Props = {
  filter: PharmacyFilter
  onFilterChange: (f: PharmacyFilter) => void
  onEdit: (p: Pharmacy) => void
  onAddNumber: (p: Pharmacy) => void
}

export function PharmaciesView({ filter, onFilterChange, onEdit, onAddNumber }: Props) {
  const { t, num } = useT()
  const data = useAppData()
  const query = useDeferredValue(filter.query)
  const marketNames = useMemo(() => new Map(data.markets.map((m) => [m.id, m.name])), [data.markets])

  const inMarket = useMemo(
    () => data.pharmacies.filter((p) => !filter.marketId || p.marketId === filter.marketId),
    [data.pharmacies, filter.marketId],
  )
  const counts = useMemo(() => {
    const taken = inMarket.filter((p) => getStatus(p) === 'taken').length
    return { all: inMarket.length, taken, pending: inMarket.length - taken }
  }, [inMarket])

  const list = useMemo(() => {
    const q = query.trim().toLocaleLowerCase()
    const qDigits = normalizePhone(q)
    return inMarket
      .filter((p) => filter.status === 'all' || getStatus(p) === filter.status)
      .filter((p) => {
        if (!q) return true
        return (
          p.name.toLocaleLowerCase().includes(q) ||
          p.owner.toLocaleLowerCase().includes(q) ||
          (qDigits.length > 2 && p.phone.includes(qDigits))
        )
      })
      .sort((a, b) => b.updatedAt - a.updatedAt)
  }, [inMarket, filter.status, query])

  const statusTabs: { key: PharmacyFilter['status']; label: string; count: number }[] = [
    { key: 'all', label: t('all'), count: counts.all },
    { key: 'taken', label: t('statusTaken'), count: counts.taken },
    { key: 'pending', label: t('statusPending'), count: counts.pending },
  ]

  return (
    <div className="flex flex-col gap-4">
      <div className="relative w-full min-w-0">
        <Search className="pointer-events-none absolute top-1/2 left-4 size-4 -translate-y-1/2 text-muted-foreground" aria-hidden="true" />
        <label htmlFor="search" className="sr-only">
          {t('search')}
        </label>
        <input
          id="search"
          type="search"
          value={filter.query}
          onChange={(e) => onFilterChange({ ...filter, query: e.target.value })}
          placeholder={t('search')}
          autoComplete="off"
          enterKeyHint="search"
          className={fieldClass(false, 'pr-11 pl-11 [&::-webkit-search-cancel-button]:hidden')}
        />
        {filter.query && (
          <button
            type="button"
            onClick={() => onFilterChange({ ...filter, query: '' })}
            className="absolute top-1/2 right-2.5 flex size-8 -translate-y-1/2 items-center justify-center rounded-full bg-muted text-muted-foreground transition-colors hover:text-foreground"
            aria-label={t('close')}
          >
            <X className="size-4" />
          </button>
        )}
      </div>

      <div className={chipRailClass('page')} role="group" aria-label={t('market')}>
        {[{ id: null as string | null, name: t('allMarkets') }, ...data.markets].map((m) => {
          const active = filter.marketId === m.id
          return (
            <button
              key={m.id ?? 'all'}
              type="button"
              aria-pressed={active}
              onClick={() => onFilterChange({ ...filter, marketId: m.id })}
              className={cn(
                'h-10 max-w-[14rem] shrink-0 truncate rounded-full border px-4 text-sm font-medium whitespace-nowrap transition-[background-color,border-color,color,transform] duration-200 active:scale-95',
                active ? 'border-foreground bg-foreground text-background' : 'border-border bg-card text-foreground',
              )}
            >
              {m.name}
            </button>
          )
        })}
      </div>

      <div className="grid grid-cols-3 gap-1 rounded-2xl bg-muted p-1" role="tablist" aria-label={t('pending')}>
        {statusTabs.map((tab) => {
          const active = filter.status === tab.key
          return (
            <button
              key={tab.key}
              type="button"
              role="tab"
              aria-selected={active}
              onClick={() => onFilterChange({ ...filter, status: tab.key })}
              className="relative flex min-h-11 min-w-0 items-center justify-center gap-1.5 rounded-xl px-1.5 py-1 text-xs font-semibold"
            >
              {active && (
                <motion.span
                  layoutId="status-tab"
                  className="absolute inset-0 rounded-xl bg-card shadow-sm"
                  transition={{ type: 'spring', damping: 30, stiffness: 420 }}
                />
              )}
              <span
                className={cn(
                  'relative min-w-0 text-center leading-tight text-balance transition-colors',
                  active ? 'text-foreground' : 'text-muted-foreground',
                )}
              >
                {tab.label}
              </span>
              <span
                className={cn(
                  'relative shrink-0 rounded-full px-1.5 tabular-nums',
                  tab.key === 'taken' && 'bg-secondary text-secondary-foreground',
                  tab.key === 'pending' && 'bg-accent-soft text-accent-foreground',
                  tab.key === 'all' && 'bg-background text-foreground',
                )}
              >
                {num(tab.count)}
              </span>
            </button>
          )
        })}
      </div>

      {list.length === 0 ? (
        <motion.div
          initial={{ opacity: 0 }}
          animate={{ opacity: 1 }}
          className="flex flex-col items-center gap-2 rounded-3xl border border-dashed border-border px-6 py-10 text-center"
        >
          <SearchX className="size-8 text-muted-foreground" aria-hidden="true" />
          <p className="font-semibold">{t('noResults')}</p>
          <p className="text-sm text-muted-foreground">{t('noResultsDesc')}</p>
        </motion.div>
      ) : (
        <ul className="flex flex-col gap-2.5">
          <AnimatePresence initial={false} mode="popLayout">
            {list.map((p, i) => (
              <PharmacyCard
                key={p.id}
                index={i}
                pharmacy={p}
                marketName={filter.marketId ? undefined : marketNames.get(p.marketId)}
                onEdit={onEdit}
                onAddNumber={onAddNumber}
              />
            ))}
          </AnimatePresence>
        </ul>
      )}
    </div>
  )
}
