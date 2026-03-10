'use client'

import { Sidebar } from '@/components/layout/Sidebar'
import { Header } from '@/components/layout/Header'
import { usePathname } from 'next/navigation'

const pageTitles: Record<string, string> = {
  '/admin/dashboard': 'Dashboard Administrateur',
  '/admin/boutiques': 'Gestion des Boutiques',
  '/admin/abonnements': 'Gestion des Abonnements',
  '/admin/paiements': 'Gestion des Paiements',
  '/admin/statistiques': 'Statistiques Globales',
  '/admin/parametres': 'Paramètres Système',
  '/admin/profil': 'Mon Profil',
}

export default function AdminLayout({ children }: { children: React.ReactNode }) {
  const pathname = usePathname()
  const title = pageTitles[pathname] || 'Dashboard Administrateur'

  return (
    <div className="flex h-screen bg-gray-100">
      <Sidebar />
      <div className="flex flex-col flex-1 ml-[220px] min-w-0">
        <Header title={title} />
        <main className="flex-1 overflow-y-auto p-6">
          {children}
        </main>
      </div>
    </div>
  )
}
