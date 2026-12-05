'use client'

import { motion } from 'framer-motion'
import { Languages, Route } from 'lucide-react'
import { setLang, useT } from '@/lib/mediroute/i18n'

export function AppHeader({ title }: { title: string }) {
  const { t, lang } = useT()
  return (
    <header className="sticky top-0 z-30 border-b border-border/60 bg-background/85 pt-[env(safe-area-inset-top)] backdrop-blur-xl">
      <div className="mx-auto flex h-16 max-w-lg items-center justify-between gap-3 px-4">
        <div className="flex min-w-0 items-center gap-2.5">
          <span className="flex size-10 shrink-0 items-center justify-center rounded-2xl bg-primary text-primary-foreground shadow-md shadow-primary/30">
            <Route className="size-5" aria-hidden="true" />
          </span>
          <div className="flex min-w-0 flex-col">
            <span className="truncate font-heading text-lg leading-tight font-semibold">MediRoute</span>
            <motion.span
              key={title}
              initial={{ opacity: 0, y: 4 }}
              animate={{ opacity: 1, y: 0 }}
              className="truncate text-xs text-muted-foreground"
            >
              {title}
            </motion.span>
          </div>
        </div>
        <motion.button
          type="button"
          whileTap={{ scale: 0.92 }}
          onClick={() => setLang(lang === 'bn' ? 'en' : 'bn')}
          aria-label={t('switchLangLabel')}
          className="flex h-10 shrink-0 items-center gap-1.5 rounded-full border border-border bg-card px-3.5 text-sm font-semibold whitespace-nowrap shadow-sm transition-colors hover:border-primary/40"
        >
          <Languages className="size-4 text-primary" aria-hidden="true" />
          {t('switchLang')}
        </motion.button>
      </div>
    </header>
  )
}
