import { Analytics } from '@vercel/analytics/next'
import type { Metadata, Viewport } from 'next'
import { Anek_Bangla, Hind_Siliguri } from 'next/font/google'
import './globals.css'

const hind = Hind_Siliguri({
  subsets: ['bengali', 'latin'],
  weight: ['400', '500', '600', '700'],
  variable: '--font-hind',
  display: 'swap',
})

const anek = Anek_Bangla({
  subsets: ['bengali', 'latin'],
  variable: '--font-anek',
  display: 'swap',
})

export const metadata: Metadata = {
  title: 'MediRoute — Pharmacy field tracker',
  description:
    'Fast, bilingual field tracker for diagnostic center marketing reps in Bangladesh. Log pharmacies by market, collect owner numbers and back up your data.',
  generator: 'v0.app',
  applicationName: 'MediRoute',
  icons: {
    icon: [
      { url: '/icon-light-32x32.png', media: '(prefers-color-scheme: light)' },
      { url: '/icon-dark-32x32.png', media: '(prefers-color-scheme: dark)' },
      { url: '/icon.svg', type: 'image/svg+xml' },
    ],
    apple: '/apple-icon.png',
  },
}

export const viewport: Viewport = {
  width: 'device-width',
  initialScale: 1,
  viewportFit: 'cover',
  colorScheme: 'light',
  themeColor: '#f2f8f8',
}

export default function RootLayout({
  children,
}: Readonly<{
  children: React.ReactNode
}>) {
  return (
    <html lang="bn" className={`${hind.variable} ${anek.variable} scroll-pt-20 scroll-pb-32 bg-background`}>
      <body className="overflow-x-clip antialiased">
        {children}
        {process.env.NODE_ENV === 'production' && <Analytics />}
      </body>
    </html>
  )
}
