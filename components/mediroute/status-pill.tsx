'use client'

import { CheckCircle2, Clock } from 'lucide-react'
import { useT } from '@/lib/mediroute/i18n'
import type { PharmacyStatus } from '@/lib/mediroute/types'
import { cn } from '@/lib/utils'

export function StatusPill({ status, className }: { status: PharmacyStatus; className?: string }) {
  const { t } = useT()
  const taken = status === 'taken'
  const Icon = taken ? CheckCircle2 : Clock
  return (
    <span
      className={cn(
        'inline-flex items-center gap-1 rounded-full px-2.5 py-0.5 text-xs font-semibold whitespace-nowrap',
        taken ? 'bg-secondary text-secondary-foreground' : 'bg-accent-soft text-accent-foreground',
        className,
      )}
    >
      <Icon className="size-3.5" aria-hidden="true" />
      {taken ? t('statusTaken') : t('statusPending')}
    </span>
  )
}
