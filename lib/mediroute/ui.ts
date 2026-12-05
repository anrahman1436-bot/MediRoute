import { cn } from '@/lib/utils'

/** One input recipe for every text/tel/search field so sizing, borders and radius never drift. */
export function fieldClass(invalid = false, extra?: string) {
  return cn(
    'block h-13 w-full min-w-0 rounded-2xl border bg-card px-4 text-base text-foreground shadow-xs outline-none',
    'transition-[border-color,box-shadow] duration-150 placeholder:text-muted-foreground/70',
    'focus:ring-4 disabled:opacity-50',
    invalid
      ? 'border-destructive focus:border-destructive focus:ring-destructive/15'
      : 'border-input focus:border-primary focus:ring-primary/15',
    extra,
  )
}

/** Phone numbers keep the same box as other fields; only the glyph rhythm changes. */
export const phoneFieldExtra = 'font-medium tracking-wider tabular-nums'

/**
 * Horizontally scrolling chip rail. `bleed` is the parent's horizontal padding,
 * so the rail reaches the edges while its own scroll stays isolated.
 */
export function chipRailClass(bleed: 'sheet' | 'page') {
  return cn(
    'no-scrollbar box-border flex w-full min-w-0 max-w-full flex-nowrap gap-2 overflow-x-auto overflow-y-hidden overscroll-x-contain py-0.5',
    bleed === 'sheet' ? 'scroll-px-0' : '-mx-4 w-[calc(100%+2rem)] max-w-[calc(100%+2rem)] scroll-px-4 px-4',
  )
}
