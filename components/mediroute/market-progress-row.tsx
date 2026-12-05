'use client'

import { motion } from 'framer-motion'
import { ChevronRight, MapPin } from 'lucide-react'
import { useT } from '@/lib/mediroute/i18n'

export type MarketStats = {
  id: string
  name: string
  total: number
  taken: number
}

export function MarketProgressRow({
  market,
  onOpen,
  index,
}: {
  market: MarketStats
  onOpen: (id: string) => void
  index: number
}) {
  const { t, num } = useT()
  const pct = market.total ? Math.round((market.taken / market.total) * 100) : 0
  const done = market.total > 0 && market.taken === market.total

  return (
    <motion.li
      initial={{ opacity: 0, x: -10 }}
      animate={{ opacity: 1, x: 0 }}
      transition={{ duration: 0.3, delay: 0.2 + index * 0.05 }}
    >
      <button
        type="button"
        onClick={() => onOpen(market.id)}
        className="flex w-full items-center gap-3 rounded-2xl p-3 text-left transition-colors hover:bg-muted active:bg-muted"
      >
        <span className="flex size-10 shrink-0 items-center justify-center rounded-2xl bg-secondary text-secondary-foreground">
          <MapPin className="size-5" aria-hidden="true" />
        </span>
        <span className="flex min-w-0 flex-1 flex-col gap-1.5">
          <span className="flex items-baseline justify-between gap-2">
            <span className="truncate font-semibold">{market.name}</span>
            <span className="shrink-0 text-sm tabular-nums text-muted-foreground">
              {t('ofTotal', { taken: market.taken, total: market.total })}
            </span>
          </span>
          <span className="relative block h-2 overflow-hidden rounded-full bg-accent-soft">
            <motion.span
              className={done ? 'absolute inset-y-0 left-0 rounded-full bg-primary' : 'absolute inset-y-0 left-0 rounded-full bg-primary/85'}
              initial={{ width: 0 }}
              animate={{ width: `${pct}%` }}
              transition={{ type: 'spring', damping: 26, stiffness: 110, delay: 0.25 + index * 0.05 }}
            />
          </span>
          <span className="sr-only">{num(pct)}%</span>
        </span>
        <ChevronRight className="size-4 shrink-0 text-muted-foreground" aria-hidden="true" />
      </button>
    </motion.li>
  )
}
