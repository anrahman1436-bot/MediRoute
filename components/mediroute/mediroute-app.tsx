'use client'

import { AnimatePresence, motion } from 'framer-motion'
import { useState } from 'react'
import { useT, type TKey } from '@/lib/mediroute/i18n'
import { deletePharmacy, useIsClient } from '@/lib/mediroute/store'
import { toast } from '@/lib/mediroute/toast'
import type { Pharmacy, PharmacyStatus, Tab } from '@/lib/mediroute/types'
import { AddNumberSheet } from './add-number-sheet'
import { AppHeader } from './app-header'
import { BackupView } from './backup-view'
import { BottomNav } from './bottom-nav'
import { ConfirmSheet } from './confirm-sheet'
import { DashboardView } from './dashboard-view'
import { EntrySheet } from './entry-sheet'
import { MarketsView } from './markets-view'
import { PharmaciesView, type PharmacyFilter } from './pharmacies-view'
import { Toaster } from './toaster'

const titles: Record<Tab, TKey> = {
  home: 'todayRoute',
  pharmacies: 'pharmaciesTitle',
  markets: 'marketsTitle',
  backup: 'backupTitle',
}

export function MediRouteApp() {
  const { t } = useT()
  const isClient = useIsClient()
  const [tab, setTab] = useState<Tab>('home')
  const [filter, setFilter] = useState<PharmacyFilter>({ marketId: null, status: 'all', query: '' })
  const [entry, setEntry] = useState<{ open: boolean; editing: Pharmacy | null; presetMarketId: string | null }>({
    open: false,
    editing: null,
    presetMarketId: null,
  })
  const [numberFor, setNumberFor] = useState<Pharmacy | null>(null)
  const [deleting, setDeleting] = useState<Pharmacy | null>(null)

  const goTab = (next: Tab) => {
    setTab(next)
    window.scrollTo({ top: 0, behavior: 'smooth' })
  }

  const openAdd = (presetMarketId: string | null = null) =>
    setEntry({ open: true, editing: null, presetMarketId: presetMarketId ?? filter.marketId })
  const openEdit = (p: Pharmacy) => setEntry({ open: true, editing: p, presetMarketId: null })

  const openPharmacies = (f: { marketId?: string; status?: PharmacyStatus }) => {
    setFilter({ marketId: f.marketId ?? null, status: f.status ?? 'all', query: '' })
    goTab('pharmacies')
  }

  return (
      <div className="min-h-dvh w-full overflow-x-clip bg-background">
      <AppHeader title={t(titles[tab])} />

        <main className="mx-auto w-full max-w-lg min-w-0 px-4 pt-5 pb-32">
        {isClient ? (
          <AnimatePresence mode="wait" initial={false}>
            <motion.div
              key={tab}
              initial={{ opacity: 0, y: 10 }}
              animate={{ opacity: 1, y: 0 }}
              exit={{ opacity: 0, y: -6 }}
              transition={{ duration: 0.2, ease: [0.22, 1, 0.36, 1] }}
            >
              {tab === 'home' && (
                <DashboardView
                  onAdd={() => openAdd()}
                  onOpenPharmacies={openPharmacies}
                  onOpenMarkets={() => goTab('markets')}
                  onEdit={openEdit}
                  onAddNumber={setNumberFor}
                />
              )}
              {tab === 'pharmacies' && (
                <PharmaciesView filter={filter} onFilterChange={setFilter} onEdit={openEdit} onAddNumber={setNumberFor} />
              )}
              {tab === 'markets' && (
                <MarketsView onOpenMarket={(id) => openPharmacies({ marketId: id })} onAddToMarket={(id) => openAdd(id)} />
              )}
              {tab === 'backup' && <BackupView />}
            </motion.div>
          </AnimatePresence>
        ) : (
          <div className="flex flex-col gap-4" aria-hidden="true">
            <div className="h-44 animate-pulse rounded-[1.75rem] bg-muted" />
            <div className="grid grid-cols-2 gap-3">
              {[0, 1, 2, 3].map((i) => (
                <div key={i} className="h-32 animate-pulse rounded-3xl bg-muted" />
              ))}
            </div>
          </div>
        )}
      </main>

      <BottomNav tab={tab} onTab={goTab} onAdd={() => openAdd()} />

      <EntrySheet
        open={entry.open}
        editing={entry.editing}
        presetMarketId={entry.presetMarketId}
        onClose={() => setEntry((e) => ({ ...e, open: false }))}
        onRequestDelete={(p) => {
          setEntry((e) => ({ ...e, open: false }))
          setDeleting(p)
        }}
      />
      <AddNumberSheet pharmacy={numberFor} onClose={() => setNumberFor(null)} />
      <ConfirmSheet
        open={!!deleting}
        title={deleting ? t('deletePharmacyTitle', { name: deleting.name }) : ''}
        description={t('deletePharmacyDesc')}
        confirmLabel={t('delete')}
        onClose={() => setDeleting(null)}
        onConfirm={() => {
          if (deleting) deletePharmacy(deleting.id)
          setDeleting(null)
          toast(t('toastDeleted'), 'info')
        }}
      />
      <Toaster />
    </div>
  )
}
