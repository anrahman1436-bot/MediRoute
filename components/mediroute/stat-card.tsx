'use client'

import { AnimatePresence, motion } from 'framer-motion'
import type { LucideIcon } from 'lucide-react'
import { useT } from '@/lib/mediroute/i18n'
import { cn } from '@/lib/utils'

type Tone = 'primary' | 'accent' | 'ink' | 'muted'

const tones: Record<Tone, string> = {
  primary: 'bg-secondary text-secondary-foreground',
  accent: 'bg-accent-soft text-accent-foreground',
  ink: 'bg-foreground text-background',
  muted: 'bg-muted text-foreground',
}

type Props = {
  label: string
  value: number
  icon: LucideIcon
  tone: Tone
  onClick?: () => void
  index: number
}

export function StatCard({ label, value, icon: Icon, tone, onClick, index }: Props) {
  const { num } = useT()
  return (
    <motion.button
      type="button"
      onClick={onClick}
      initial={{ opacity: 0, y: 16 }}
      animate={{ opacity: 1, y: 0 }}
      transition={{ duration: 0.35, delay: 0.05 + index * 0.06, ease: [0.22, 1, 0.36, 1] }}
      whileTap={{ scale: 0.96 }}
      className="flex w-full min-w-0 flex-col items-start gap-4 rounded-3xl border border-border bg-card p-4 text-left shadow-sm outline-none focus-visible:ring-4 focus-visible:ring-primary/20"
    >
      <span className={cn('flex size-10 shrink-0 items-center justify-center rounded-2xl', tones[tone])}>
        <Icon className="size-5" aria-hidden="true" />
      </span>
      <span className="flex w-full min-w-0 flex-col gap-0.5">
        <span className="relative block h-9 overflow-hidden font-heading text-3xl font-semibold leading-9 tabular-nums">
          <AnimatePresence mode="popLayout" initial={false}>
            <motion.span
              key={value}
              className="block"
              initial={{ y: 24, opacity: 0 }}
              animate={{ y: 0, opacity: 1 }}
              exit={{ y: -24, opacity: 0 }}
              transition={{ type: 'spring', damping: 20, stiffness: 300 }}
            >
              {num(value)}
            </motion.span>
          </AnimatePresence>
        </span>
        <span className="text-sm leading-snug text-pretty text-muted-foreground">{label}</span>
      </span>
    </motion.button>
  )
}
