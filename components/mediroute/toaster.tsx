'use client'

import { AnimatePresence, motion } from 'framer-motion'
import { AlertCircle, CheckCircle2, Clock, Info } from 'lucide-react'
import { dismissToast, useToasts, type ToastTone } from '@/lib/mediroute/toast'
import { cn } from '@/lib/utils'

const toneStyles: Record<ToastTone, { icon: typeof Info; className: string }> = {
  success: { icon: CheckCircle2, className: 'text-primary' },
  pending: { icon: Clock, className: 'text-accent' },
  error: { icon: AlertCircle, className: 'text-destructive' },
  info: { icon: Info, className: 'text-background' },
}

export function Toaster() {
  const toasts = useToasts()
  return (
    <div
      className="pointer-events-none fixed inset-x-0 top-[max(0.75rem,env(safe-area-inset-top))] z-[60] flex flex-col items-center gap-2 px-4"
      role="status"
      aria-live="polite"
    >
      <AnimatePresence initial={false}>
        {toasts.map((item) => {
          const { icon: Icon, className } = toneStyles[item.tone]
          return (
            <motion.button
              key={item.id}
              type="button"
              layout
              onClick={() => dismissToast(item.id)}
              initial={{ opacity: 0, y: -16, scale: 0.95 }}
              animate={{ opacity: 1, y: 0, scale: 1 }}
              exit={{ opacity: 0, y: -12, scale: 0.95 }}
              transition={{ type: 'spring', damping: 26, stiffness: 400 }}
              className="pointer-events-auto flex max-w-full items-center gap-2.5 rounded-3xl bg-foreground py-2.5 pr-5 pl-3.5 text-left text-sm font-medium text-background shadow-xl sm:max-w-sm"
            >
              <Icon className={cn('size-5 shrink-0', className)} aria-hidden="true" />
              <span className="min-w-0 leading-snug text-pretty [overflow-wrap:anywhere]">{item.message}</span>
            </motion.button>
          )
        })}
      </AnimatePresence>
    </div>
  )
}
