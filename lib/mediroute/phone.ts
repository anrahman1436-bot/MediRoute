const BN_DIGITS = '০১২৩৪৫৬৭৮৯'

export function bnToLatinDigits(value: string) {
  return value.replace(/[০-৯]/g, (d) => String(BN_DIGITS.indexOf(d)))
}

export function latinToBnDigits(value: string | number) {
  return String(value).replace(/[0-9]/g, (d) => BN_DIGITS[Number(d)])
}

/** Accepts Bangla digits, spaces, dashes and +880 / 880 prefixes; returns a local 01XXXXXXXXX form. */
export function normalizePhone(raw: string) {
  let digits = bnToLatinDigits(raw).replace(/[^\d]/g, '')
  if (digits.startsWith('880')) digits = digits.slice(2)
  return digits
}

export function isValidBdPhone(phone: string) {
  return /^01[3-9]\d{8}$/.test(phone)
}

export function formatPhone(phone: string) {
  if (phone.length !== 11) return phone
  return `${phone.slice(0, 5)}-${phone.slice(5)}`
}
