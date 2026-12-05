'use client'

import { motion } from 'framer-motion'
import { DatabaseBackup, LayoutGrid, MapPinned, Plus, Store, type LucideIcon } from 'lucide-react'
import { useT, type TKey } from '@/lib/mediroute/i18n'
import type { Tab } from '@/lib/mediroute/types'
import { cn } from '@/lib/utils'

const items: { tab: Tab; icon: LucideIcon; label: TKey }[] = [
  { tab: 'home', icon: LayoutGrid, label: 'navHome' },
  { tab: 'pharmacies', icon: Store, label: 'navPharmacies' },
  { tab: 'markets', icon: MapPinned, label: 'navMarkets' },
  { tab: 'backup', icon: DatabaseBackup, label: 'navBackup' },
]

export function BottomNav({ tab, onTab, onAdd }: { tab: Tab; onTab: (t: Tab) => void; onAdd: () => void }) {
  const { t } = useT()

  const renderItem = (item: (typeof items)[number]) => {
    const active = tab === item.tab
    const Icon = item.icon
    return (
      <button
        key={item.tab}
        type="button"
        onClick={() => onTab(item.tab)}
        aria-current={active ? 'page' : undefined}
        className="relative flex min-w-0 flex-1 flex-col items-center justify-center gap-1 py-2 outline-none focus-visible:[&>svg]:text-primary"
      >
        {active && (
          <motion.span
            layoutId="nav-pill"
            className="absolute top-1.5 h-8 w-14 rounded-full bg-secondary"
            transition={{ type: 'spring', damping: 30, stiffness: 400 }}
          />
        )}
        <Icon
          className={cn('relative size-5 transition-colors', active ? 'text-secondary-foreground' : 'text-muted-foreground')}
          aria-hidden="true"
        />
        <span
          className={cn(
            'relative max-w-full truncate px-0.5 text-[0.7rem] font-medium transition-colors',
            active ? 'text-foreground' : 'text-muted-foreground',
          )}
        >
          {t(item.label)}
        </span>
      </button>
    )
  }

  return (
    <nav
      aria-label="Main"
      className="fixed inset-x-0 bottom-0 z-30 border-t border-border/60 bg-card/90 pb-[env(safe-area-inset-bottom)] backdrop-blur-xl"
    >
      <div className="mx-auto flex h-16 max-w-lg items-stretch px-2">
        {items.slice(0, 2).map(renderItem)}
        <div className="flex w-20 shrink-0 items-start justify-center">
          <motion.button
            type="button"
            onClick={onAdd}
            whileTap={{ scale: 0.88 }}
            whileHover={{ scale: 1.04 }}
            initial={{ scale: 0, rotate: -90 }}
            animate={{ scale: 1, rotate: 0 }}
            transition={{ type: 'spring', damping: 14, stiffness: 260, delay: 0.2 }}
            aria-label={t('addPharmacy')}
            className="-mt-6 flex size-16 items-center justify-center rounded-[1.4rem] bg-primary text-primary-foreground shadow-xl ring-4 shadow-primary/40 ring-background"
          >
            <Plus className="size-7" strokeWidth={2.5} aria-hidden="true" />
          </motion.button>
        </div>
        {items.slice(2).map(renderItem)}
      </div>
    </nav>
  )
}
