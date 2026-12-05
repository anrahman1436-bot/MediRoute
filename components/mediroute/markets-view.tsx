'use client'

import { AnimatePresence, motion } from 'framer-motion'
import { MapPin, Pencil, Plus, Trash2 } from 'lucide-react'
import { useId, useState } from 'react'
import { useT } from '@/lib/mediroute/i18n'
import { computeStats } from '@/lib/mediroute/stats'
import { addMarket, deleteMarket, renameMarket, useAppData } from '@/lib/mediroute/store'
import { toast } from '@/lib/mediroute/toast'
import { fieldClass } from '@/lib/mediroute/ui'
import { BottomSheet } from './bottom-sheet'
import { ConfirmSheet } from './confirm-sheet'

type Props = {
  onOpenMarket: (id: string) => void
  onAddToMarket: (id: string) => void
}

export function MarketsView({ onOpenMarket, onAddToMarket }: Props) {
  const { t, num } = useT()
  const newMarketInputId = useId()
  const data = useAppData()
  const { markets } = computeStats(data)
  const [newName, setNewName] = useState('')
  const [renaming, setRenaming] = useState<{ id: string; name: string } | null>(null)
  const [deleting, setDeleting] = useState<{ id: string; name: string; total: number } | null>(null)

  const submitNew = (e: React.FormEvent) => {
    e.preventDefault()
    if (!newName.trim()) return
    addMarket(newName)
    setNewName('')
    toast(t('toastUpdated'))
  }

  return (
    <div className="flex flex-col gap-4">
      <form onSubmit={submitNew} className="grid w-full min-w-0 grid-cols-[minmax(0,1fr)_auto] gap-2">
        <label htmlFor={newMarketInputId} className="sr-only">
          {t('newMarket')}
        </label>
        <input
          id={newMarketInputId}
          value={newName}
          onChange={(e) => setNewName(e.target.value)}
          placeholder={t('marketPlaceholder')}
          autoComplete="off"
          enterKeyHint="done"
          className={fieldClass(false, 'w-full min-w-0 max-w-full')}
        />
        <button
          type="submit"
          disabled={!newName.trim()}
          className="flex h-13 shrink-0 items-center gap-1.5 rounded-2xl bg-foreground px-4 font-semibold whitespace-nowrap text-background transition-[transform,opacity] active:scale-95 disabled:opacity-40"
        >
          <Plus className="size-4" aria-hidden="true" />
          {t('add')}
        </button>
      </form>

      {markets.length === 0 ? (
        <p className="rounded-3xl border border-dashed border-border px-6 py-10 text-center leading-relaxed text-muted-foreground">
          {t('marketsEmpty')}
        </p>
      ) : (
        <ul className="flex flex-col gap-2.5">
          <AnimatePresence initial={false}>
            {markets.map((m, i) => {
              const pct = m.total ? Math.round((m.taken / m.total) * 100) : 0
              return (
                <motion.li
                  key={m.id}
                  layout
                  initial={{ opacity: 0, y: 12 }}
                  animate={{ opacity: 1, y: 0, transition: { delay: Math.min(i, 6) * 0.04 } }}
                  exit={{ opacity: 0, scale: 0.95 }}
                  className="min-w-0 rounded-3xl border border-border bg-card p-4 shadow-sm"
                >
                  <button
                    type="button"
                    onClick={() => onOpenMarket(m.id)}
                    className="flex w-full min-w-0 items-center gap-3 rounded-2xl text-left outline-none focus-visible:ring-4 focus-visible:ring-primary/20"
                  >
                    <span className="flex size-11 shrink-0 items-center justify-center rounded-2xl bg-secondary text-secondary-foreground">
                      <MapPin className="size-5" aria-hidden="true" />
                    </span>
                    <span className="flex min-w-0 flex-1 flex-col">
                      <span className="truncate font-heading text-lg font-semibold">{m.name}</span>
                      <span className="text-sm text-muted-foreground">
                        {t('pharmaciesCount', { n: m.total })} · {num(pct)}%
                      </span>
                    </span>
                  </button>

                  <div className="mt-3 h-2 overflow-hidden rounded-full bg-accent-soft">
                    <motion.div
                      className="h-full rounded-full bg-primary"
                      initial={{ width: 0 }}
                      animate={{ width: `${pct}%` }}
                      transition={{ type: 'spring', damping: 26, stiffness: 110 }}
                    />
                  </div>

                  <div className="mt-3 flex items-center gap-2">
                    <button
                      type="button"
                      onClick={() => onAddToMarket(m.id)}
                      className="flex h-10 min-w-0 flex-1 items-center justify-center gap-1.5 rounded-xl bg-primary px-3 text-sm font-semibold text-primary-foreground transition-transform active:scale-95"
                    >
                      <Plus className="size-4 shrink-0" aria-hidden="true" />
                      <span className="truncate">{t('addPharmacy')}</span>
                    </button>
                    <button
                      type="button"
                      onClick={() => setRenaming({ id: m.id, name: m.name })}
                      className="flex size-10 shrink-0 items-center justify-center rounded-xl bg-muted text-foreground transition-transform active:scale-95"
                      aria-label={`${t('rename')}: ${m.name}`}
                    >
                      <Pencil className="size-4" />
                    </button>
                    <button
                      type="button"
                      onClick={() => setDeleting({ id: m.id, name: m.name, total: m.total })}
                      className="flex size-10 shrink-0 items-center justify-center rounded-xl bg-destructive/10 text-destructive transition-transform active:scale-95"
                      aria-label={`${t('delete')}: ${m.name}`}
                    >
                      <Trash2 className="size-4" />
                    </button>
                  </div>
                </motion.li>
              )
            })}
          </AnimatePresence>
        </ul>
      )}

      <BottomSheet open={!!renaming} onClose={() => setRenaming(null)} title={t('rename')}>
        {renaming && (
          <form
            className="flex flex-col gap-4"
            onSubmit={(e) => {
              e.preventDefault()
              renameMarket(renaming.id, renaming.name)
              setRenaming(null)
              toast(t('toastUpdated'))
            }}
          >
            <label htmlFor="rename-market" className="sr-only">
              {t('marketNamePlaceholder')}
            </label>
            <input
              id="rename-market"
              autoFocus
              value={renaming.name}
              onChange={(e) => setRenaming({ ...renaming, name: e.target.value })}
              placeholder={t('marketNamePlaceholder')}
              autoComplete="off"
              enterKeyHint="done"
              className={fieldClass()}
            />
            <button
              type="submit"
              disabled={!renaming.name.trim()}
              className="h-13 w-full rounded-2xl bg-primary font-semibold text-primary-foreground shadow-lg shadow-primary/30 transition-[transform,opacity] active:scale-[0.98] disabled:opacity-40"
            >
              {t('save')}
            </button>
          </form>
        )}
      </BottomSheet>

      <ConfirmSheet
        open={!!deleting}
        title={deleting ? t('deleteMarketTitle', { name: deleting.name }) : ''}
        description={deleting ? t('deleteMarketDesc', { n: deleting.total }) : ''}
        confirmLabel={t('delete')}
        onClose={() => setDeleting(null)}
        onConfirm={() => {
          if (deleting) deleteMarket(deleting.id)
          setDeleting(null)
          toast(t('toastDeleted'), 'info')
        }}
      />
    </div>
  )
}
