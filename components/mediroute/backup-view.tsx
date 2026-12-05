'use client'

import { motion } from 'framer-motion'
import {
  ClipboardList,
  Download,
  FileUp,
  KeyRound,
  ListOrdered,
  RotateCcw,
  ShieldCheck,
  Trash2,
  type LucideIcon,
} from 'lucide-react'
import { useRef, useState } from 'react'
import {
  buildNumbersList,
  buildReadableReport,
  copyText,
  decodeBackup,
  downloadBackup,
  encodeBackup,
} from '@/lib/mediroute/backup'
import { useT } from '@/lib/mediroute/i18n'
import { computeStats } from '@/lib/mediroute/stats'
import { clearAllData, replaceAllData, useAppData } from '@/lib/mediroute/store'
import { toast } from '@/lib/mediroute/toast'
import type { AppData } from '@/lib/mediroute/types'
import { fieldClass } from '@/lib/mediroute/ui'
import { cn } from '@/lib/utils'
import { ConfirmSheet } from './confirm-sheet'

function ActionRow({
  icon: Icon,
  title,
  desc,
  onClick,
  tone = 'muted',
  index,
  disabled,
}: {
  icon: LucideIcon
  title: string
  desc: string
  onClick: () => void
  tone?: 'primary' | 'muted' | 'accent'
  index: number
  disabled?: boolean
}) {
  return (
    <motion.li
      initial={{ opacity: 0, y: 12 }}
      animate={{ opacity: 1, y: 0 }}
      transition={{ delay: 0.05 + index * 0.05 }}
    >
      <button
        type="button"
        onClick={onClick}
        disabled={disabled}
        className={cn(
          'flex w-full min-w-0 items-center gap-3 rounded-3xl p-4 text-left outline-none transition-[transform,opacity] focus-visible:ring-4 focus-visible:ring-primary/20 active:scale-[0.98] disabled:opacity-50',
          tone === 'primary'
            ? 'bg-primary text-primary-foreground shadow-lg shadow-primary/25'
            : 'border border-border bg-card shadow-sm',
        )}
      >
        <span
          className={cn(
            'flex size-11 shrink-0 items-center justify-center rounded-2xl',
            tone === 'primary' && 'bg-primary-foreground/15',
            tone === 'muted' && 'bg-muted',
            tone === 'accent' && 'bg-accent-soft text-accent-foreground',
          )}
        >
          <Icon className="size-5" aria-hidden="true" />
        </span>
        <span className="flex min-w-0 flex-1 flex-col gap-0.5">
          <span className="font-semibold text-pretty">{title}</span>
          <span className={cn('text-sm leading-snug', tone === 'primary' ? 'text-primary-foreground/80' : 'text-muted-foreground')}>
            {desc}
          </span>
        </span>
      </button>
    </motion.li>
  )
}

export function BackupView() {
  const { t } = useT()
  const data = useAppData()
  const stats = computeStats(data)
  const [code, setCode] = useState('')
  const [pending, setPending] = useState<AppData | null>(null)
  const [confirmClear, setConfirmClear] = useState(false)
  const fileRef = useRef<HTMLInputElement>(null)
  const empty = data.pharmacies.length === 0 && data.markets.length === 0

  const copy = async (text: string) => {
    const ok = await copyText(text)
    toast(ok ? t('toastCopied') : t('toastCopyFailed'), ok ? 'success' : 'error')
  }

  const copyReport = () => {
    copy(buildReadableReport(data))
  }

  const tryRestore = (input: string) => {
    const parsed = decodeBackup(input)
    if (!parsed) {
      toast(t('invalidBackup'), 'error')
      return
    }
    if (empty) {
      replaceAllData(parsed)
      setCode('')
      toast(t('toastRestored'))
      return
    }
    setPending(parsed)
  }

  const onFile = async (e: React.ChangeEvent<HTMLInputElement>) => {
    const file = e.target.files?.[0]
    e.target.value = ''
    if (!file) return
    tryRestore(await file.text())
  }

  return (
    <div className="flex flex-col gap-6">
      <div className="flex items-start gap-3 rounded-3xl bg-secondary p-4 text-secondary-foreground">
        <ShieldCheck className="mt-0.5 size-5 shrink-0" aria-hidden="true" />
        <p className="text-sm leading-relaxed">{t('backupDesc')}</p>
      </div>

      <ul className="flex flex-col gap-2.5">
        <ActionRow index={0} tone="primary" icon={ClipboardList} title={t('copyAll')} desc={t('copyAllDesc')} onClick={copyReport} disabled={empty} />
        <ActionRow
          index={1}
          icon={ListOrdered}
          title={t('copyNumbers')}
          desc={t('copyNumbersDesc')}
          onClick={() => copy(buildNumbersList(data))}
          disabled={stats.taken === 0}
        />
        <ActionRow index={2} tone="accent" icon={KeyRound} title={t('copyCode')} desc={t('copyCodeDesc')} onClick={() => copy(encodeBackup(data))} disabled={empty} />
        <ActionRow
          index={3}
          icon={Download}
          title={t('downloadFile')}
          desc={t('downloadFileDesc')}
          onClick={() => {
            downloadBackup(data)
            toast(t('toastDownloaded'))
          }}
          disabled={empty}
        />
      </ul>

      <section aria-labelledby="restore-heading" className="flex flex-col gap-3 rounded-3xl border border-border bg-card p-4 shadow-sm">
        <div className="flex items-center gap-2">
          <RotateCcw className="size-5 text-primary" aria-hidden="true" />
          <h2 id="restore-heading" className="font-heading text-lg font-semibold">
            {t('restoreTitle')}
          </h2>
        </div>
        <p className="text-sm leading-relaxed text-muted-foreground">{t('restoreDesc')}</p>
        <label htmlFor="restore-code" className="sr-only">
          {t('restorePlaceholder')}
        </label>
        <textarea
          id="restore-code"
          value={code}
          onChange={(e) => setCode(e.target.value)}
          placeholder={t('restorePlaceholder')}
          rows={3}
          spellCheck={false}
          className={fieldClass(false, 'h-auto resize-none py-3 font-mono text-sm break-all placeholder:font-sans placeholder:break-normal')}
        />
        <div className="flex w-full min-w-0 gap-2">
          <button
            type="button"
            onClick={() => tryRestore(code)}
            disabled={!code.trim()}
            className="h-13 min-w-0 flex-1 truncate rounded-2xl bg-foreground px-4 font-semibold text-background transition-[transform,opacity] active:scale-95 disabled:opacity-40"
          >
            {t('restoreButton')}
          </button>
          <button
            type="button"
            onClick={() => fileRef.current?.click()}
            className="flex h-13 shrink-0 items-center gap-2 rounded-2xl bg-muted px-4 font-medium whitespace-nowrap transition-transform active:scale-95"
          >
            <FileUp className="size-4" aria-hidden="true" />
            {t('chooseFile')}
          </button>
          <input ref={fileRef} type="file" accept="application/json,.json,.txt" className="sr-only" tabIndex={-1} onChange={onFile} aria-hidden="true" />
        </div>
      </section>

      {!empty && (
        <button
          type="button"
          onClick={() => setConfirmClear(true)}
          className="flex items-center justify-center gap-2 rounded-2xl py-3 text-sm font-semibold text-destructive"
        >
          <Trash2 className="size-4" aria-hidden="true" />
          {t('clearTitle')}
        </button>
      )}

      <ConfirmSheet
        open={!!pending}
        title={t('restoreConfirmTitle')}
        description={t('restoreConfirmDesc', { n: data.pharmacies.length, m: pending?.pharmacies.length ?? 0 })}
        confirmLabel={t('restoreButton')}
        onClose={() => setPending(null)}
        onConfirm={() => {
          if (pending) replaceAllData(pending)
          setPending(null)
          setCode('')
          toast(t('toastRestored'))
        }}
      />
      <ConfirmSheet
        open={confirmClear}
        title={t('clearConfirmTitle')}
        description={t('clearConfirmDesc')}
        confirmLabel={t('delete')}
        onClose={() => setConfirmClear(false)}
        onConfirm={() => {
          clearAllData()
          setConfirmClear(false)
          toast(t('toastCleared'), 'info')
        }}
      />
    </div>
  )
}
