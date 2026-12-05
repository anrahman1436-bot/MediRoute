'use client'

import { motion } from 'framer-motion'
import { Plus } from 'lucide-react'
import Image from 'next/image'
import { useT } from '@/lib/mediroute/i18n'

export function EmptyState({ onAdd }: { onAdd: () => void }) {
  const { t } = useT()
  return (
    <motion.div
      initial={{ opacity: 0, y: 16 }}
      animate={{ opacity: 1, y: 0 }}
      transition={{ duration: 0.4, ease: [0.22, 1, 0.36, 1] }}
      className="flex flex-col items-center gap-5 rounded-[1.75rem] border border-border bg-card px-6 pt-4 pb-6 text-center shadow-sm"
    >
      <Image
        src="/images/route-start.png"
        alt=""
        width={280}
        height={280}
        priority
        className="size-56 object-contain"
      />
      <div className="flex flex-col gap-2">
        <h2 className="font-heading text-2xl font-semibold text-balance">{t('emptyTitle')}</h2>
        <p className="leading-relaxed text-muted-foreground text-pretty">{t('emptyDesc')}</p>
      </div>
      <div className="flex w-full flex-col gap-2.5">
        <button
          type="button"
          onClick={onAdd}
          className="flex h-13 items-center justify-center gap-2 rounded-2xl bg-primary font-semibold text-primary-foreground shadow-lg shadow-primary/30 transition-transform active:scale-[0.98]"
        >
          <Plus className="size-5" aria-hidden="true" />
          {t('addPharmacy')}
        </button>
      </div>
    </motion.div>
  )
}
