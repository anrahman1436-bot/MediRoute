'use client'

import { useCallback, useSyncExternalStore } from 'react'
import { latinToBnDigits } from './phone'

export type Lang = 'bn' | 'en'

const LANG_KEY = 'mediroute:lang'

const en = {
  tagline: 'Field tracker',
  switchLang: 'বাংলা',
  switchLangLabel: 'Switch to Bangla',
  navHome: 'Home',
  navPharmacies: 'Pharmacies',
  navMarkets: 'Markets',
  navBackup: 'Backup',
  todayRoute: "Today's route",
  totalMarkets: 'Total Markets',
  totalPharmacies: 'Total Pharmacies',
  numbersTaken: 'Numbers Taken',
  pending: 'Pending',
  overallProgress: 'Overall progress',
  progressOf: '{taken} of {total} numbers collected',
  remaining: '{n} left to cover',
  allDone: 'Every pharmacy covered',
  marketBreakdown: 'Market-wise breakdown',
  seeAll: 'See all',
  statusTaken: 'Number Taken',
  statusPending: 'Pending',
  addPharmacy: 'Add pharmacy',
  editPharmacy: 'Edit pharmacy',
  market: 'Market',
  newMarket: 'New market',
  add: 'Add',
  marketPlaceholder: 'e.g. Mirpur 10',
  pharmacyName: 'Pharmacy name',
  pharmacyPlaceholder: 'e.g. Shifa Pharmacy',
  ownerName: 'Owner name',
  ownerPlaceholder: 'e.g. Rahim Uddin',
  mobile: 'Mobile number',
  optional: 'Optional',
  willSaveAs: 'Will be saved as',
  save: 'Save',
  saveAndNext: 'Save & next',
  cancel: 'Cancel',
  delete: 'Delete',
  edit: 'Edit',
  call: 'Call',
  callName: 'Call {name}',
  addNumber: 'Add number',
  addNumberFor: 'Add number for {name}',
  errName: 'Enter the pharmacy name',
  errMarket: 'Pick or add a market',
  errPhone: 'Enter a valid 11-digit number (01XXXXXXXXX)',
  errDuplicate: 'Already saved for {name}',
  toastSaved: 'Saved — {status}',
  toastUpdated: 'Changes saved',
  toastNumberAdded: 'Number added',
  toastDeleted: 'Deleted',
  toastCopied: 'Copied! Paste it anywhere',
  toastCopyFailed: 'Could not copy. Try again.',
  toastRestored: 'Data restored',
  toastCleared: 'All data cleared',
  toastDownloaded: 'Backup file downloaded',
  search: 'Search name, owner or number',
  all: 'All',
  allMarkets: 'All markets',
  noResults: 'No pharmacies match',
  noResultsDesc: 'Try another market or clear the search.',
  emptyTitle: 'Start your first route',
  emptyDesc: "Add a pharmacy from the market you're in. Status updates by itself.",
  loadSample: 'Try with sample data',
  pharmaciesCount: '{n} pharmacies',
  addMarket: 'Add market',
  marketsTitle: 'Your markets',
  marketsEmpty: 'No markets yet. Add the area you are visiting.',
  rename: 'Rename',
  deleteMarketTitle: 'Delete {name}?',
  deleteMarketDesc: 'All {n} pharmacies in this market will be deleted too.',
  deletePharmacyTitle: 'Delete {name}?',
  deletePharmacyDesc: 'This entry will be removed from this phone.',
  backupTitle: 'Backup & restore',
  backupDesc:
    'Your data lives on this phone. Send a copy to yourself on WhatsApp, Messenger or email to keep it safe.',
  copyAll: 'Copy All Data',
  copyAllDesc: 'Copy pharmacy names, owner names and mobile numbers',
  copyNumbers: 'Copy numbers only',
  copyNumbersDesc: 'Just the mobile numbers, one per line',
  copyCode: 'Copy backup code',
  copyCodeDesc: 'Paste this code later to bring everything back',
  downloadFile: 'Download backup file',
  downloadFileDesc: 'Save a file to your phone',
  restoreTitle: 'Restore data',
  restoreDesc: 'Paste a backup code or pick a backup file.',
  restorePlaceholder: 'Paste backup code here',
  restoreButton: 'Restore',
  chooseFile: 'Choose file',
  restoreConfirmTitle: 'Replace current data?',
  restoreConfirmDesc: 'Your current {n} pharmacies will be replaced by the backup ({m} pharmacies).',
  invalidBackup: 'This backup code is not valid',
  clearTitle: 'Clear all data',
  clearDesc: 'Remove every market and pharmacy from this phone.',
  clearConfirmTitle: 'Clear everything?',
  clearConfirmDesc: 'Make a backup first. This cannot be undone.',
  confirm: 'Yes, continue',
  copyHeader: 'MediRoute report',
  copyTotals: 'Total: {total} | Numbers taken: {taken} | Pending: {pending}',
  close: 'Close',
  ofTotal: '{taken}/{total}',
  recent: 'Recent entries',
  greeting: 'Hello',
  dataOnPhone: 'Saved on this phone',
  pharmaciesTitle: 'Pharmacies',
  marketNamePlaceholder: 'Market name',
  backupReminder: 'Last backup: never. Copy a backup code today.',
}

type Dict = typeof en

const bn: Dict = {
  tagline: 'ফিল্ড ট্র্যাকার',
  switchLang: 'EN',
  switchLangLabel: 'ইংরেজিতে দেখুন',
  navHome: 'হোম',
  navPharmacies: 'ফার্মেসি',
  navMarkets: 'মার্কেট',
  navBackup: 'ব্যাকআপ',
  todayRoute: 'আজকের রুট',
  totalMarkets: 'মোট মার্কেট',
  totalPharmacies: 'মোট ফার্মেসি',
  numbersTaken: 'নাম্বার নেওয়া হয়েছে',
  pending: 'বাকি আছে',
  overallProgress: 'সামগ্রিক অগ্রগতি',
  progressOf: '{total}টির মধ্যে {taken}টি নাম্বার সংগ্রহ',
  remaining: 'আরও {n}টি বাকি',
  allDone: 'সব ফার্মেসি কভার হয়েছে',
  marketBreakdown: 'মার্কেট অনুযায়ী অগ্রগতি',
  seeAll: 'সব দেখুন',
  statusTaken: 'নাম্বার নেওয়া হয়েছে',
  statusPending: 'বাকি আছে',
  addPharmacy: 'ফার্মেসি যোগ করুন',
  editPharmacy: 'ফার্মেসি এডিট করুন',
  market: 'মার্কেট',
  newMarket: 'নতুন মার্কেট',
  add: 'যোগ',
  marketPlaceholder: 'যেমন: মিরপুর ১০',
  pharmacyName: 'ফার্মেসির নাম',
  pharmacyPlaceholder: 'যেমন: শিফা ফার্মেসি',
  ownerName: 'মালিকের নাম',
  ownerPlaceholder: 'যেমন: রহিম উদ্দিন',
  mobile: 'মোবাইল নাম্বার',
  optional: 'ঐচ্ছিক',
  willSaveAs: 'সেভ হবে',
  save: 'সেভ করুন',
  saveAndNext: 'সেভ করে পরেরটা',
  cancel: 'বাতিল',
  delete: 'মুছুন',
  edit: 'এডিট',
  call: 'কল',
  callName: '{name}-এ কল করুন',
  addNumber: 'নাম্বার দিন',
  addNumberFor: '{name}-এর নাম্বার দিন',
  errName: 'ফার্মেসির নাম লিখুন',
  errMarket: 'একটি মার্কেট বাছুন বা যোগ করুন',
  errPhone: 'সঠিক ১১ ডিজিটের নাম্বার দিন (01XXXXXXXXX)',
  errDuplicate: 'এই নাম্বার আগেই সেভ আছে: {name}',
  toastSaved: 'সেভ হয়েছে — {status}',
  toastUpdated: 'পরিবর্তন সেভ হয়েছে',
  toastNumberAdded: 'নাম্বার যোগ হয়েছে',
  toastDeleted: 'মুছে ফেলা হয়েছে',
  toastCopied: 'কপি হয়েছে! যেকোনো জায়গায় পেস্ট করুন',
  toastCopyFailed: 'কপি করা যায়নি, আবার চেষ্টা করুন',
  toastRestored: 'ডাটা রিস্টোর হয়েছে',
  toastCleared: 'সব ডাটা মুছে ফেলা হয়েছে',
  toastDownloaded: 'ব্যাকআপ ফাইল ডাউনলোড হয়েছে',
  search: 'নাম, মালিক বা নাম্বার খুঁজুন',
  all: 'সব',
  allMarkets: 'সব মার্কেট',
  noResults: 'কোনো ফার্মেসি পাওয়া যায়নি',
  noResultsDesc: 'অন্য মার্কেট বাছুন বা সার্চ মুছে দিন।',
  emptyTitle: 'আপনার প্রথম রুট শুরু করুন',
  emptyDesc: 'যে মার্কেটে আছেন সেখানকার ফার্মেসি যোগ করুন। স্ট্যাটাস নিজে থেকেই আপডেট হবে।',
  loadSample: 'নমুনা ডাটা দিয়ে দেখুন',
  pharmaciesCount: '{n}টি ফার্মেসি',
  addMarket: 'মার্কেট যোগ করুন',
  marketsTitle: 'আপনার মার্কেটগুলো',
  marketsEmpty: 'এখনো কোনো মার্কেট নেই। যে এলাকায় যাচ্ছেন সেটি যোগ করুন।',
  rename: 'নাম বদলান',
  deleteMarketTitle: '{name} মুছবেন?',
  deleteMarketDesc: 'এই মার্কেটের {n}টি ফার্মেসিও মুছে যাবে।',
  deletePharmacyTitle: '{name} মুছবেন?',
  deletePharmacyDesc: 'এই এন্ট্রিটি ফোন থেকে মুছে যাবে।',
  backupTitle: 'ব্যাকআপ ও রিস্টোর',
  backupDesc:
    'আপনার ডাটা এই ফোনেই সেভ থাকে। নিরাপদে রাখতে WhatsApp, Messenger বা ইমেইলে নিজের কাছে পাঠিয়ে রাখুন।',
  copyAll: 'সব তথ্য কপি করুন',
  copyAllDesc: 'ফার্মেসি, মালিকের নাম ও মোবাইল নাম্বার কপি করুন',
  copyNumbers: 'শুধু নাম্বারগুলো কপি করুন',
  copyNumbersDesc: 'শুধু মোবাইল নাম্বার, প্রতি লাইনে একটি',
  copyCode: 'ব্যাকআপ কোড কপি করুন',
  copyCodeDesc: 'পরে এই কোড পেস্ট করে সব ফিরিয়ে আনতে পারবেন',
  downloadFile: 'ব্যাকআপ ফাইল ডাউনলোড',
  downloadFileDesc: 'ফোনে একটি ফাইল সেভ করে রাখুন',
  restoreTitle: 'ডাটা রিস্টোর করুন',
  restoreDesc: 'ব্যাকআপ কোড পেস্ট করুন অথবা ব্যাকআপ ফাইল বাছুন।',
  restorePlaceholder: 'এখানে ব্যাকআপ কোড পেস্ট করুন',
  restoreButton: 'রিস্টোর',
  chooseFile: 'ফাইল বাছুন',
  restoreConfirmTitle: 'বর্তমান ডাটা বদলে যাবে?',
  restoreConfirmDesc: 'আপনার বর্তমান {n}টি ফার্মেসির জায়গায় ব্যাকআপের {m}টি ফার্মেসি আসবে।',
  invalidBackup: 'ব্যাকআপ কোডটি সঠিক নয়',
  clearTitle: 'সব ডাটা মুছুন',
  clearDesc: 'এই ফোন থেকে সব মার্কেট ও ফার্মেসি মুছে ফেলুন।',
  clearConfirmTitle: 'সব মুছে ফেলবেন?',
  clearConfirmDesc: 'আগে ব্যাকআপ নিয়ে নিন। এটি আর ফেরানো যাবে না।',
  confirm: 'হ্যাঁ, এগিয়ে যান',
  copyHeader: 'MediRoute রিপোর্ট',
  copyTotals: 'মোট: {total} | নাম্বার নেওয়া: {taken} | বাকি: {pending}',
  close: 'বন্ধ করুন',
  ofTotal: '{taken}/{total}',
  recent: 'সাম্প্রতিক এন্ট্রি',
  greeting: 'হ্যালো',
  dataOnPhone: 'এই ফোনে সেভ আছে',
  pharmaciesTitle: 'ফার্মেসি তালিকা',
  marketNamePlaceholder: 'মার্কেটের নাম',
  backupReminder: 'এখনো ব্যাকআপ নেওয়া হয়নি। আজই ব্যাকআপ কোড কপি করুন।',
}

export const dictionaries: Record<Lang, Dict> = { en, bn }
export type TKey = keyof Dict

let lang: Lang = 'bn'
let loaded = false
const listeners = new Set<() => void>()

function load() {
  if (loaded || typeof window === 'undefined') return
  loaded = true
  try {
    const saved = window.localStorage.getItem(LANG_KEY)
    if (saved === 'en' || saved === 'bn') lang = saved
  } catch {
    // Keep the default language when browser storage is unavailable.
  }
  document.documentElement.lang = lang
}

export function setLang(next: Lang) {
  lang = next
  try {
    window.localStorage.setItem(LANG_KEY, next)
  } catch {}
  document.documentElement.lang = next
  listeners.forEach((l) => l())
}

function subscribe(l: () => void) {
  listeners.add(l)
  return () => listeners.delete(l)
}

export function useLang() {
  return useSyncExternalStore(
    subscribe,
    () => {
      load()
      return lang
    },
    () => 'bn' as Lang,
  )
}

export function useT() {
  const current = useLang()
  const num = useCallback(
    (n: number | string) => (current === 'bn' ? latinToBnDigits(n) : String(n)),
    [current],
  )
  const t = useCallback(
    (key: TKey, vars?: Record<string, string | number>) => {
      let text = dictionaries[current][key]
      if (vars) {
        for (const [k, v] of Object.entries(vars)) {
          text = text.replaceAll(`{${k}}`, typeof v === 'number' ? num(v) : v)
        }
      }
      return text
    },
    [current, num],
  )
  return { t, lang: current, num }
}
