'use client'

import { useT } from '@/lib/mediroute/i18n'
import { BottomSheet } from './bottom-sheet'

type Props = {
  open: boolean
  title: string
  description: string
  confirmLabel?: string
  onConfirm: () => void
  onClose: () => void
}

export function ConfirmSheet({ open, title, description, confirmLabel, onConfirm, onClose }: Props) {
  const { t } = useT()
  return (
    <BottomSheet open={open} onClose={onClose} title={title} description={description}>
      <div className="flex gap-3 pt-2">
        <button
          type="button"
          onClick={onClose}
          className="h-13 min-w-0 flex-1 truncate rounded-2xl bg-muted px-3 font-medium text-foreground transition-transform active:scale-[0.98]"
        >
          {t('cancel')}
        </button>
        <button
          type="button"
          onClick={() => {
            onConfirm()
            onClose()
          }}
          className="h-13 min-w-0 flex-1 truncate rounded-2xl bg-destructive px-3 font-semibold text-primary-foreground transition-transform active:scale-[0.98]"
        >
          {confirmLabel ?? t('confirm')}
        </button>
      </div>
    </BottomSheet>
  )
}
