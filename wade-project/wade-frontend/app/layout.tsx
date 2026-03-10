import type { Metadata } from 'next'
import { Inter } from 'next/font/google'
import { Providers } from './providers'
import { Toaster } from 'react-hot-toast'
import './globals.css'

const inter = Inter({ subsets: ['latin'] })

export const metadata: Metadata = {
  title: 'WADE - Gestion des Boutiques d\'Alimentation',
  description: 'Plateforme de gestion moderne pour les boutiques sénégalaises',
  icons: { icon: '/favicon.ico' },
}

export default function RootLayout({ children }: { children: React.ReactNode }) {
  return (
    <html lang="fr" suppressHydrationWarning>
      <body className={inter.className}>
        <Providers>
          {children}
          <Toaster
            position="top-right"
            toastOptions={{
              duration: 4000,
              style: { borderRadius: '10px', fontSize: '14px' },
              success: { style: { background: '#16A34A', color: '#fff' } },
              error: { style: { background: '#DC2626', color: '#fff' } },
            }}
          />
        </Providers>
      </body>
    </html>
  )
}
