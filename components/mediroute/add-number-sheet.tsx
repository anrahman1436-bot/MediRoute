'use client'

import { Phone } from 'lucide-react'
import { useEffect, useRef, useState, type FormEvent } from 'react'
import { useT } from '@/lib/mediroute/i18n'
import { isValidBdPhone, normalizePhone } from '@/lib/mediroute/phone'
import { updatePharmacy, useAppData } from '@/lib/mediroute/store'
import { toast } from '@/lib/mediroute/toast'
import type { Pharmacy } from '@/lib/mediroute/types'
import { fieldClass, phoneFieldExtra } from '@/lib/mediroute/ui'
import { cn } from '@/lib/utils'
import { BottomSheet } from './bottom-sheet'

type Props = {
  pharmacy: Pharmacy | null
  onClose: () => void
}

export function AddNumberSheet({ pharmacy, onClose }: Props) {
  const { t } = useT()
  return (
    <BottomSheet
      open={!!pharmacy}
      onClose={onClose}
      title={pharmacy ? t('addNumberFor', { name: pharmacy.name }) : t('addNumber')}
      description={pharmacy?.owner || undefined}
    >
      {pharmacy && <NumberForm key={pharmacy.id} pharmacy={pharmacy} onDone={onClose} />}
    </BottomSheet>
  )
}

function NumberForm({ pharmacy, onDone }: { pharmacy: Pharmacy; onDone: () => void }) {
  const { t } = useT()
  const data = useAppData()
  const [phone, setPhone] = useState('')
  const [error, setError] = useState<string | null>(null)
  const inputRef = useRef<HTMLInputElement>(null)

  useEffect(() => {
    const timer = setTimeout(() => inputRef.current?.focus(), 300)
    return () => clearTimeout(timer)
  }, [])

  const normalized = normalizePhone(phone)
  const duplicate = normalized
    ? data.pharmacies.find((p) => p.phone === normalized && p.id !== pharmacy.id)
    : undefined

  function handleSubmit(e: FormEvent) {
    e.preventDefault()
    if (!isValidBdPhone(normalized)) {
      setError(t('errPhone'))
      return
    }
    updatePharmacy(pharmacy.id, { phone: normalized })
    toast(t('toastNumberAdded'))
    onDone()
  }

  return (
    <form onSubmit={handleSubmit} noValidate className="flex flex-col gap-4 pt-1">
      <label htmlFor="quick-number" className="sr-only">
        {t('mobile')}
      </label>
      <div className="relative w-full min-w-0">
        <Phone
          className="pointer-events-none absolute top-1/2 left-4 size-4 -translate-y-1/2 text-primary"
          aria-hidden="true"
        />
        <input
          id="quick-number"
          ref={inputRef}
          type="tel"
          inputMode="numeric"
          value={phone}
          onChange={(e) => {
            setPhone(e.target.value)
            setError(null)
          }}
          placeholder="01XXXXXXXXX"
          maxLength={16}
          autoComplete="off"
          enterKeyHint="done"
          aria-invalid={!!error}
          className={fieldClass(!!error, cn(phoneFieldExtra, 'pl-11'))}
        />
      </div>
      {error && (
        <p className="text-sm font-medium text-destructive" role="alert">
          {error}
        </p>
      )}
      {duplicate && !error && (
        <p className="text-sm text-accent-foreground">{t('errDuplicate', { name: duplicate.name })}</p>
      )}
      <button
        type="submit"
        className="h-13 rounded-2xl bg-primary font-semibold text-primary-foreground shadow-lg shadow-primary/30 transition-transform active:scale-[0.98]"
      >
        {t('save')}
      </button>
    </form>
  )
}
