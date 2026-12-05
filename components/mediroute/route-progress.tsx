'use client'

import { motion } from 'framer-motion'
import { Flag, Navigation } from 'lucide-react'
import { useT } from '@/lib/mediroute/i18n'

export function RouteProgress({ taken, total }: { taken: number; total: number }) {
  const { t, num } = useT()
  const pct = total ? Math.round((taken / total) * 100) : 0
  const pending = total - taken

  return (
    <section
      aria-label={t('overallProgress')}
      className="relative overflow-hidden rounded-[1.75rem] bg-foreground p-5 text-background shadow-xl shadow-foreground/20"
    >
      <div className="flex items-start justify-between gap-4">
        <div className="flex min-w-0 flex-col gap-1">
          <p className="text-sm text-background/70">{t('overallProgress')}</p>
          <p className="font-heading text-5xl font-semibold leading-none tracking-tight">
            {num(pct)}
            <span className="text-2xl text-primary">%</span>
          </p>
        </div>
        <span className="shrink-0 rounded-full bg-background/10 px-3 py-1 text-xs font-medium whitespace-nowrap text-background/80">
          {pending > 0 ? t('remaining', { n: pending }) : t('allDone')}
        </span>
      </div>

      <div className="mt-7 flex items-center gap-3">
        <span className="flex size-8 shrink-0 items-center justify-center rounded-full bg-background/10">
          <Navigation className="size-4 text-primary" aria-hidden="true" />
        </span>
        <div
          className="relative h-3 min-w-0 flex-1 rounded-full bg-[repeating-linear-gradient(90deg,color-mix(in_oklch,var(--background)_22%,transparent)_0_8px,transparent_8px_14px)]"
          role="progressbar"
          aria-valuemin={0}
          aria-valuemax={100}
          aria-valuenow={pct}
          aria-label={t('progressOf', { taken, total })}
        >
          <motion.div
            className="absolute inset-y-0 left-0 rounded-full bg-primary"
            initial={{ width: 0 }}
            animate={{ width: `${pct}%` }}
            transition={{ type: 'spring', damping: 24, stiffness: 90, delay: 0.15 }}
          />
          <motion.span
            className="absolute top-1/2 size-5 -translate-x-1/2 -translate-y-1/2 rounded-full border-4 border-foreground bg-primary shadow-[0_0_0_4px_color-mix(in_oklch,var(--primary)_35%,transparent)]"
            initial={{ left: '0%' }}
            animate={{ left: `${pct}%` }}
            transition={{ type: 'spring', damping: 24, stiffness: 90, delay: 0.15 }}
            aria-hidden="true"
          />
        </div>
        <span className="flex size-8 shrink-0 items-center justify-center rounded-full bg-background/10">
          <Flag className="size-4 text-accent" aria-hidden="true" />
        </span>
      </div>

      <p className="mt-4 text-sm text-background/75">{t('progressOf', { taken, total })}</p>
    </section>
  )
}
