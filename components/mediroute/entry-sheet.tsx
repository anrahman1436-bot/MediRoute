'use client'

import { AnimatePresence, motion } from 'framer-motion'
import { Check, MapPin, Phone, Plus, Store, Trash2, User } from 'lucide-react'
import { useEffect, useId, useMemo, useRef, useState, type FormEvent, type ReactNode } from 'react'
import { useT } from '@/lib/mediroute/i18n'
import { isValidBdPhone, normalizePhone } from '@/lib/mediroute/phone'
import {
  addMarket,
  addPharmacy,
  getLastMarketId,
  updatePharmacy,
  useAppData,
} from '@/lib/mediroute/store'
import { toast } from '@/lib/mediroute/toast'
import type { Pharmacy } from '@/lib/mediroute/types'
import { chipRailClass, fieldClass, phoneFieldExtra } from '@/lib/mediroute/ui'
import { cn } from '@/lib/utils'
import { BottomSheet } from './bottom-sheet'
import { StatusPill } from './status-pill'

type Props = {
  open: boolean
  onClose: () => void
  editing: Pharmacy | null
  presetMarketId: string | null
  onRequestDelete: (pharmacy: Pharmacy) => void
}

export function EntrySheet({ open, onClose, editing, presetMarketId, onRequestDelete }: Props) {
  const { t } = useT()
  return (
    <BottomSheet open={open} onClose={onClose} title={editing ? t('editPharmacy') : t('addPharmacy')}>
      <EntryForm
        editing={editing}
        presetMarketId={presetMarketId}
        onDone={onClose}
        onRequestDelete={onRequestDelete}
      />
    </BottomSheet>
  )
}

function EntryForm({
  editing,
  presetMarketId,
  onDone,
  onRequestDelete,
}: {
  editing: Pharmacy | null
  presetMarketId: string | null
  onDone: () => void
  onRequestDelete: (pharmacy: Pharmacy) => void
}) {
  const { t } = useT()
  const data = useAppData()
  const markets = useMemo(
    () => [...data.markets].sort((a, b) => b.lastUsedAt - a.lastUsedAt),
    [data.markets],
  )

  const [marketId, setMarketId] = useState<string | null>(() => {
    const candidates = [editing?.marketId, presetMarketId, getLastMarketId(), markets[0]?.id]
    return candidates.find((id) => id && data.markets.some((m) => m.id === id)) ?? null
  })
  const [addingMarket, setAddingMarket] = useState(markets.length === 0)
  const [newMarket, setNewMarket] = useState('')
  const [name, setName] = useState(editing?.name ?? '')
  const [owner, setOwner] = useState(editing?.owner ?? '')
  const [phone, setPhone] = useState(editing?.phone ?? '')
  const [errors, setErrors] = useState<{ market?: string; name?: string; phone?: string }>({})

  const newMarketInputId = useId()
  const nameRef = useRef<HTMLInputElement>(null)
  const newMarketRef = useRef<HTMLInputElement>(null)
  const railRef = useRef<HTMLDivElement>(null)
  const submitModeRef = useRef<'close' | 'next'>('close')

  useEffect(() => {
    const rail = railRef.current
    const chip = rail?.querySelector<HTMLElement>('[data-selected]')
    if (!rail || !chip) return
    // Scroll only the rail (never the sheet or page) so the chosen market stays visible.
    const railRect = rail.getBoundingClientRect()
    const chipRect = chip.getBoundingClientRect()
    const left = rail.scrollLeft + chipRect.left - railRect.left - (rail.clientWidth - chipRect.width) / 2
    rail.scrollTo({ left: Math.max(0, left), behavior: 'smooth' })
  }, [marketId])

  useEffect(() => {
    const timer = setTimeout(() => {
      if (addingMarket) newMarketRef.current?.focus()
      else if (!editing) nameRef.current?.focus()
    }, 320)
    return () => clearTimeout(timer)
    // Only on first mount — later focus moves are handled by the actions themselves.
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [])

  const normalized = normalizePhone(phone)
  const status = normalized ? 'taken' : 'pending'
  const duplicate = normalized
    ? data.pharmacies.find((p) => p.phone === normalized && p.id !== editing?.id)
    : undefined

  function commitNewMarket() {
    const value = newMarket.trim()
    if (!value) return
    const id = addMarket(value)
    setMarketId(id)
    setNewMarket('')
    setAddingMarket(false)
    setErrors((e) => ({ ...e, market: undefined }))
    nameRef.current?.focus()
  }

  function handleSubmit(e: FormEvent) {
    e.preventDefault()
    let targetMarket = marketId
    if (addingMarket && newMarket.trim()) {
      targetMarket = addMarket(newMarket)
      setMarketId(targetMarket)
      setAddingMarket(false)
      setNewMarket('')
    }
    const nextErrors: typeof errors = {}
    if (!targetMarket) nextErrors.market = t('errMarket')
    if (!name.trim()) nextErrors.name = t('errName')
    if (normalized && !isValidBdPhone(normalized)) nextErrors.phone = t('errPhone')
    setErrors(nextErrors)
    if (Object.keys(nextErrors).length || !targetMarket) return

    const payload = { marketId: targetMarket, name: name.trim(), owner: owner.trim(), phone: normalized }
    if (editing) {
      updatePharmacy(editing.id, payload)
      toast(t('toastUpdated'))
      onDone()
      return
    }
    addPharmacy(payload)
    toast(
      t('toastSaved', { status: status === 'taken' ? t('statusTaken') : t('statusPending') }),
      status === 'taken' ? 'success' : 'pending',
    )
    if (submitModeRef.current === 'next') {
      setName('')
      setOwner('')
      setPhone('')
      nameRef.current?.focus()
    } else {
      onDone()
    }
  }

  return (
    <form onSubmit={handleSubmit} noValidate className="flex flex-col gap-5 pb-1">
      <div className="flex min-w-0 flex-col gap-2">
        <span id="market-label" className="flex items-center gap-1.5 text-sm font-semibold">
          <MapPin className="size-4 text-primary" aria-hidden="true" />
          {t('market')}
        </span>
        <div ref={railRef} className={chipRailClass('sheet')} role="radiogroup" aria-labelledby="market-label">
          {markets.map((m) => {
            const selected = m.id === marketId && !addingMarket
            return (
              <button
                key={m.id}
                type="button"
                role="radio"
                aria-checked={selected}
                data-selected={selected || undefined}
                onClick={() => {
                  setMarketId(m.id)
                  setAddingMarket(false)
                  setErrors((e) => ({ ...e, market: undefined }))
                }}
                className={cn(
                  'flex h-10 max-w-[14rem] shrink-0 items-center gap-1.5 rounded-full border px-4 text-sm font-medium whitespace-nowrap transition-[background-color,border-color,color,box-shadow,transform] duration-200 active:scale-95',
                  selected
                    ? 'border-primary bg-primary text-primary-foreground shadow-md shadow-primary/25'
                    : 'border-border bg-card text-foreground hover:border-primary/40',
                )}
              >
                {selected && <Check className="size-4 shrink-0" aria-hidden="true" />}
                <span className="truncate">{m.name}</span>
              </button>
            )
          })}
          <button
            type="button"
            onClick={() => {
              setMarketId(null)
              setAddingMarket(true)
              setErrors((e) => ({ ...e, market: undefined }))
              setTimeout(() => newMarketRef.current?.focus(), 50)
            }}
            className={cn(
              'flex h-10 shrink-0 items-center gap-1 rounded-full border border-dashed px-4 text-sm font-medium whitespace-nowrap transition-all active:scale-95',
              addingMarket ? 'border-primary text-primary' : 'border-input text-muted-foreground',
            )}
          >
            <Plus className="size-4" aria-hidden="true" />
            {t('newMarket')}
          </button>
        </div>
        <AnimatePresence initial={false}>
          {addingMarket && (
            <motion.div
              initial={{ height: 0, opacity: 0 }}
              animate={{ height: 'auto', opacity: 1 }}
              exit={{ height: 0, opacity: 0 }}
              className="overflow-hidden"
            >
              <div className="grid w-full min-w-0 grid-cols-[minmax(0,1fr)_auto] gap-2 pt-1">
                <label htmlFor={newMarketInputId} className="sr-only">
                  {t('newMarket')}
                </label>
                <input
                  id={newMarketInputId}
                  ref={newMarketRef}
                  value={newMarket}
                  onChange={(e) => setNewMarket(e.target.value)}
                  onKeyDown={(e) => {
                    if (e.key !== 'Enter' || e.nativeEvent.isComposing || e.keyCode === 229) return
                    e.preventDefault()
                    commitNewMarket()
                  }}
                  placeholder={t('marketPlaceholder')}
                  autoComplete="off"
                  enterKeyHint="done"
                  className={fieldClass(false, 'w-full min-w-0 max-w-full')}
                />
                <button
                  type="button"
                  onClick={commitNewMarket}
                  disabled={!newMarket.trim()}
                  className="h-13 shrink-0 rounded-2xl bg-foreground px-5 font-semibold whitespace-nowrap text-background transition-[transform,opacity] active:scale-95 disabled:opacity-40"
                >
                  {t('add')}
                </button>
              </div>
            </motion.div>
          )}
        </AnimatePresence>
        {errors.market && <FieldError>{errors.market}</FieldError>}
      </div>

      <Field id="pharmacy-name" label={t('pharmacyName')} icon={<Store className="size-4" />} error={errors.name}>
        <input
          id="pharmacy-name"
          ref={nameRef}
          value={name}
          onChange={(e) => {
            setName(e.target.value)
            if (errors.name) setErrors((er) => ({ ...er, name: undefined }))
          }}
          placeholder={t('pharmacyPlaceholder')}
          autoComplete="off"
          enterKeyHint="next"
          aria-invalid={!!errors.name}
          className={fieldClass(!!errors.name)}
        />
      </Field>

      <Field id="owner-name" label={t('ownerName')} icon={<User className="size-4" />}>
        <input
          id="owner-name"
          value={owner}
          onChange={(e) => setOwner(e.target.value)}
          placeholder={t('ownerPlaceholder')}
          autoComplete="off"
          enterKeyHint="next"
          className={fieldClass()}
        />
      </Field>

      <Field
        id="mobile"
        label={t('mobile')}
        hint={t('optional')}
        icon={<Phone className="size-4" />}
        error={errors.phone}
      >
        <input
          id="mobile"
          type="tel"
          inputMode="numeric"
          value={phone}
          onChange={(e) => {
            setPhone(e.target.value)
            if (errors.phone) setErrors((er) => ({ ...er, phone: undefined }))
          }}
          placeholder="01XXXXXXXXX"
          autoComplete="off"
          maxLength={16}
          enterKeyHint="done"
          aria-invalid={!!errors.phone}
          className={fieldClass(!!errors.phone, phoneFieldExtra)}
        />
        {duplicate && !errors.phone && (
          <p className="text-sm text-accent-foreground">{t('errDuplicate', { name: duplicate.name })}</p>
        )}
      </Field>

      <div className="flex min-h-13 items-center justify-between gap-3 rounded-2xl bg-muted px-4 py-2">
        <span className="min-w-0 text-sm text-muted-foreground">{t('willSaveAs')}</span>
        <AnimatePresence mode="popLayout" initial={false}>
          <motion.span
            key={status}
            initial={{ opacity: 0, y: 8, scale: 0.9 }}
            animate={{ opacity: 1, y: 0, scale: 1 }}
            exit={{ opacity: 0, y: -8, scale: 0.9 }}
            transition={{ type: 'spring', damping: 22, stiffness: 420 }}
          >
            <StatusPill status={status} className="py-1 text-sm" />
          </motion.span>
        </AnimatePresence>
      </div>

      <div className="flex gap-3">
        {editing ? (
          <button
            type="button"
            onClick={() => onRequestDelete(editing)}
            className="flex size-13 shrink-0 items-center justify-center rounded-2xl bg-destructive/10 text-destructive transition-transform active:scale-95"
            aria-label={t('delete')}
          >
            <Trash2 className="size-5" />
          </button>
        ) : (
          <button
            type="submit"
            onClick={() => (submitModeRef.current = 'next')}
            className="min-h-13 min-w-0 flex-1 rounded-2xl bg-secondary px-3 py-2 text-[0.95rem] leading-tight font-semibold text-balance text-secondary-foreground transition-transform active:scale-[0.98]"
          >
            {t('saveAndNext')}
          </button>
        )}
        <button
          type="submit"
          onClick={() => (submitModeRef.current = 'close')}
          className="min-h-13 min-w-0 flex-1 rounded-2xl bg-primary px-3 py-2 text-[0.95rem] leading-tight font-semibold text-balance text-primary-foreground shadow-lg shadow-primary/30 transition-transform active:scale-[0.98]"
        >
          {t('save')}
        </button>
      </div>
    </form>
  )
}

function Field({
  id,
  label,
  hint,
  icon,
  error,
  children,
}: {
  id: string
  label: string
  hint?: string
  icon: ReactNode
  error?: string
  children: ReactNode
}) {
  return (
    <div className="flex min-w-0 flex-col gap-2">
      <label htmlFor={id} className="flex flex-wrap items-center gap-x-1.5 gap-y-0.5 text-sm font-semibold">
        <span className="text-primary" aria-hidden="true">
          {icon}
        </span>
        {label}
        {hint && <span className="font-normal text-muted-foreground">({hint})</span>}
      </label>
      {children}
      {error && <FieldError>{error}</FieldError>}
    </div>
  )
}

function FieldError({ children }: { children: ReactNode }) {
  return (
    <motion.p
      initial={{ opacity: 0, x: -6 }}
      animate={{ opacity: 1, x: [0, -4, 4, -2, 0] }}
      transition={{ duration: 0.35 }}
      className="text-sm font-medium text-destructive"
      role="alert"
    >
      {children}
    </motion.p>
  )
}
