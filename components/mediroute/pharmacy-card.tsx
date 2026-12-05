'use client'

import { motion } from 'framer-motion'
import { MapPin, Phone, PhoneCall, PlusCircle, User } from 'lucide-react'
import { useT } from '@/lib/mediroute/i18n'
import { formatPhone } from '@/lib/mediroute/phone'
import { getStatus, type Pharmacy } from '@/lib/mediroute/types'
import { cn } from '@/lib/utils'
import { StatusPill } from './status-pill'

type Props = {
  pharmacy: Pharmacy
  marketName?: string
  onEdit: (p: Pharmacy) => void
  onAddNumber: (p: Pharmacy) => void
  index?: number
}

export function PharmacyCard({ pharmacy, marketName, onEdit, onAddNumber, index = 0 }: Props) {
  const { t } = useT()
  const status = getStatus(pharmacy)
  const taken = status === 'taken'
  const initial = pharmacy.name.trim().charAt(0) || '?'

  return (
    <motion.li
      layout
      initial={{ opacity: 0, y: 12 }}
      animate={{ opacity: 1, y: 0 }}
      exit={{ opacity: 0, scale: 0.96 }}
      transition={{ duration: 0.25, delay: Math.min(index, 8) * 0.03 }}
      className="flex w-full min-w-0 items-center gap-3 rounded-3xl border border-border bg-card p-3 shadow-sm"
    >
      <button
        type="button"
        onClick={() => onEdit(pharmacy)}
        className="flex min-w-0 flex-1 items-center gap-3 rounded-2xl text-left outline-none focus-visible:ring-4 focus-visible:ring-primary/20"
        aria-label={`${t('edit')}: ${pharmacy.name}`}
      >
        <span
          className={cn(
            'flex size-12 shrink-0 items-center justify-center rounded-2xl font-heading text-lg font-semibold',
            taken ? 'bg-secondary text-secondary-foreground' : 'bg-accent-soft text-accent-foreground',
          )}
          aria-hidden="true"
        >
          {initial}
        </span>
        <span className="flex min-w-0 flex-1 flex-col gap-1">
          <span className="truncate font-semibold leading-snug">{pharmacy.name}</span>
          <span className="flex min-w-0 flex-wrap items-center gap-x-3 gap-y-0.5 text-xs text-muted-foreground">
            {pharmacy.owner && (
              <span className="flex min-w-0 items-center gap-1">
                <User className="size-3.5 shrink-0" aria-hidden="true" />
                <span className="truncate">{pharmacy.owner}</span>
              </span>
            )}
            {marketName && (
              <span className="flex min-w-0 items-center gap-1">
                <MapPin className="size-3.5 shrink-0" aria-hidden="true" />
                <span className="truncate">{marketName}</span>
              </span>
            )}
          </span>
          {taken ? (
            <span className="flex min-w-0 items-center gap-1 text-sm font-medium tabular-nums text-foreground">
              <Phone className="size-3.5 shrink-0 text-primary" aria-hidden="true" />
              <span className="truncate">{formatPhone(pharmacy.phone)}</span>
            </span>
          ) : (
            <StatusPill status="pending" className="self-start" />
          )}
        </span>
      </button>

      {taken ? (
        <a
          href={`tel:${pharmacy.phone}`}
          className="flex size-12 shrink-0 items-center justify-center rounded-2xl bg-primary text-primary-foreground shadow-md shadow-primary/30 transition-transform active:scale-90"
          aria-label={t('callName', { name: pharmacy.name })}
        >
          <PhoneCall className="size-5" />
        </a>
      ) : (
        <button
          type="button"
          onClick={() => onAddNumber(pharmacy)}
          className="flex h-12 min-w-12 shrink-0 items-center justify-center gap-1.5 rounded-2xl bg-accent px-3 text-sm font-semibold whitespace-nowrap text-accent-foreground shadow-md shadow-accent/30 transition-transform active:scale-95"
          aria-label={`${t('addNumber')}: ${pharmacy.name}`}
        >
          <PlusCircle className="size-4 shrink-0" aria-hidden="true" />
          <span className="max-[359px]:hidden" aria-hidden="true">
            {t('addNumber')}
          </span>
        </button>
      )}
    </motion.li>
  )
}
