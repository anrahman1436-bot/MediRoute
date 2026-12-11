import { isAppData } from './store'
import { getStatus, type AppData } from './types'

const CODE_PREFIX = 'MEDIROUTE1:'

function toBase64(text: string) {
  const bytes = new TextEncoder().encode(text)
  let binary = ''
  bytes.forEach((b) => (binary += String.fromCharCode(b)))
  return btoa(binary)
}

function fromBase64(code: string) {
  const binary = atob(code)
  const bytes = Uint8Array.from(binary, (c) => c.charCodeAt(0))
  return new TextDecoder().decode(bytes)
}

export function encodeBackup(data: AppData) {
  return CODE_PREFIX + toBase64(JSON.stringify(data))
}

/** Accepts the prefixed backup code, a raw base64 code, or the JSON from a downloaded backup file. */
export function decodeBackup(input: string): AppData | null {
  const trimmed = input.trim()
  if (!trimmed) return null
  const candidates: string[] = []
  if (trimmed.startsWith('{')) candidates.push(trimmed)
  const codeStart = trimmed.indexOf(CODE_PREFIX)
  const code = codeStart >= 0 ? trimmed.slice(codeStart + CODE_PREFIX.length) : trimmed
  try {
    candidates.push(fromBase64(code.replace(/\s/g, '')))
  } catch {}
  for (const c of candidates) {
    try {
      const parsed = JSON.parse(c)
      if (isAppData(parsed)) return parsed
    } catch {}
  }
  return null
}

export function buildReadableReport(data: AppData) {
  const lines: string[] = []
  const knownMarketIds = new Set(data.markets.map((m) => m.id))

  for (const market of data.markets) {
    const pharmacies = data.pharmacies.filter(
      (p) => p.marketId === market.id
    )

    if (pharmacies.length === 0) continue

    lines.push(
      `*📍 বাজার: ${market.name}*`,
      '━━━━━━━━━━━━━━━━━━',
      ''
    )

    pharmacies.forEach((pharmacy, index) => {
      lines.push(
        `*${String(index + 1).padStart(2, '0')}. ${pharmacy.name}*`
      )

      if (pharmacy.owner.trim()) {
        lines.push(`মালিক: ${pharmacy.owner.trim()}`)
      }

      if (pharmacy.phone.trim()) {
        lines.push(pharmacy.phone.trim())
      }

      lines.push('')
    })

    lines.push('')
  }

  const ungrouped = data.pharmacies.filter(
    (p) => !knownMarketIds.has(p.marketId)
  )

  if (ungrouped.length > 0) {
    lines.push(
      '*📍 অন্যান্য বাজার*',
      '━━━━━━━━━━━━━━━━━━',
      ''
    )

    ungrouped.forEach((pharmacy, index) => {
      lines.push(
        `*${String(index + 1).padStart(2, '0')}. ${pharmacy.name}*`
      )

      if (pharmacy.owner.trim()) {
        lines.push(`মালিক: ${pharmacy.owner.trim()}`)
      }

      if (pharmacy.phone.trim()) {
        lines.push(pharmacy.phone.trim())
      }

      lines.push('')
    })
  }

  return lines.join('\n').trim()
}

export function buildNumbersList(data: AppData) {
  return Array.from(new Set(data.pharmacies.map((p) => p.phone).filter(Boolean))).join('\n')
}

export async function copyText(text: string) {
  try {
    await navigator.clipboard.writeText(text)
    return true
  } catch {
    const el = document.createElement('textarea')
    el.value = text
    el.setAttribute('readonly', '')
    el.style.position = 'fixed'
    el.style.opacity = '0'
    document.body.appendChild(el)
    el.select()
    const ok = document.execCommand('copy')
    el.remove()
    return ok
  }
}

export function downloadBackup(data: AppData) {
  const blob = new Blob([JSON.stringify(data, null, 2)], { type: 'application/json' })
  const url = URL.createObjectURL(blob)
  const a = document.createElement('a')
  const stamp = new Date().toISOString().slice(0, 10)
  a.href = url
  a.download = `mediroute-backup-${stamp}.json`
  document.body.appendChild(a)
  a.click()
  a.remove()
  setTimeout(() => URL.revokeObjectURL(url), 1000)
}
