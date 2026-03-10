'use client'

import { useState } from 'react'
import Link from 'next/link'
import { usePathname } from 'next/navigation'
import { useAuthStore } from '@/store/authStore'
import {
  LayoutDashboard, Store, CreditCard, BarChart3, Settings,
  Package, Archive, ShoppingCart, ClipboardList, Users,
  TrendingUp, History, User, LogOut, ChevronLeft, ChevronRight,
  Bell
} from 'lucide-react'
import { clsx } from 'clsx'

// ─── Menus par rôle ───
const adminMenu = [
  { label: 'Tableau de Bord', icon: LayoutDashboard, href: '/admin/dashboard' },
  { label: 'Boutiques', icon: Store, href: '/admin/boutiques' },
  {
    label: 'Abonnements', icon: CreditCard, href: '/admin/abonnements',
    children: [
      { label: 'Tous les abonnements', href: '/admin/abonnements' },
      { label: 'Plans tarifaires', href: '/admin/abonnements/plans' },
    ]
  },
  { label: 'Paiements', icon: CreditCard, href: '/admin/paiements' },
  { label: 'Statistiques', icon: BarChart3, href: '/admin/statistiques' },
  { label: 'Paramètres', icon: Settings, href: '/admin/parametres' },
]

const ownerMenu = [
  { label: 'Tableau de Bord', icon: LayoutDashboard, href: '/owner/dashboard' },
  { label: 'Produits', icon: Package, href: '/owner/produits' },
  { label: 'Stock', icon: Archive, href: '/owner/stock' },
  { label: 'Ventes', icon: ShoppingCart, href: '/owner/ventes' },
  { label: 'Inventaire', icon: ClipboardList, href: '/owner/inventaire' },
  { label: 'Gestionnaires', icon: Users, href: '/owner/gestionnaires' },
  { label: 'Rapports', icon: TrendingUp, href: '/owner/rapports' },
  { label: 'Historique', icon: History, href: '/owner/historique' },
  { label: 'Profil', icon: User, href: '/owner/profil' },
]

const managerMenu = [
  { label: 'Point de Vente', icon: ShoppingCart, href: '/manager/pos' },
  { label: 'Catalogue', icon: Package, href: '/manager/catalogue' },
  { label: 'Historique', icon: History, href: '/manager/historique' },
  { label: 'Profil', icon: User, href: '/manager/profil' },
]

export function Sidebar() {
  const pathname = usePathname()
  const { user, logout } = useAuthStore()
  const [collapsed, setCollapsed] = useState(false)
  const [expandedItem, setExpandedItem] = useState<string | null>(null)

  const menu = user?.role === 'ADMIN' ? adminMenu
    : user?.role === 'OWNER' ? ownerMenu
    : managerMenu

  const isActive = (href: string) => pathname === href || pathname.startsWith(href + '/')

  return (
    <aside className={clsx(
      'fixed left-0 top-0 h-screen bg-[#1E3A5F] flex flex-col transition-all duration-300 z-50',
      collapsed ? 'w-16' : 'w-[220px]'
    )}>
      {/* Logo */}
      <div className="flex items-center justify-between px-4 h-16 border-b border-white/10">
        {!collapsed && (
          <div className="flex items-center gap-2.5">
            <div className="w-8 h-8 rounded-lg bg-[#2563EB] flex items-center justify-center flex-shrink-0">
              <span className="text-white font-bold text-sm">W</span>
            </div>
            <div>
              <span className="text-white font-bold text-base">WADE</span>
              <p className="text-white/40 text-[10px] leading-none">Gestion Boutiques · SN</p>
            </div>
          </div>
        )}
        {collapsed && (
          <div className="w-8 h-8 rounded-lg bg-[#2563EB] flex items-center justify-center mx-auto">
            <span className="text-white font-bold text-sm">W</span>
          </div>
        )}
        <button onClick={() => setCollapsed(!collapsed)}
          className="text-white/50 hover:text-white transition-colors ml-auto">
          {collapsed ? <ChevronRight className="w-4 h-4" /> : <ChevronLeft className="w-4 h-4" />}
        </button>
      </div>

      {/* Navigation */}
      <nav className="flex-1 overflow-y-auto py-4 px-2 space-y-0.5">
        {menu.map((item) => {
          const Icon = item.icon
          const active = isActive(item.href)
          const hasChildren = 'children' in item && item.children

          return (
            <div key={item.href}>
              {hasChildren ? (
                <>
                  <button
                    onClick={() => setExpandedItem(expandedItem === item.label ? null : item.label)}
                    className={clsx(
                      'w-full flex items-center gap-3 px-3 py-2.5 rounded-lg transition-all text-left',
                      active ? 'bg-white/15 text-white' : 'text-white/60 hover:bg-white/10 hover:text-white'
                    )}>
                    <Icon className="w-4 h-4 flex-shrink-0" />
                    {!collapsed && (
                      <>
                        <span className="text-sm font-medium flex-1">{item.label}</span>
                        <ChevronRight className={clsx(
                          'w-3 h-3 transition-transform',
                          expandedItem === item.label && 'rotate-90'
                        )} />
                      </>
                    )}
                  </button>
                  {!collapsed && expandedItem === item.label && (
                    <div className="ml-4 mt-0.5 space-y-0.5 border-l border-white/10 pl-3">
                      {item.children!.map(child => (
                        <Link key={child.href} href={child.href}
                          className={clsx(
                            'block px-3 py-2 rounded-lg text-xs transition-all',
                            pathname === child.href
                              ? 'bg-white/10 text-white font-medium'
                              : 'text-white/50 hover:text-white hover:bg-white/5'
                          )}>
                          {child.label}
                        </Link>
                      ))}
                    </div>
                  )}
                </>
              ) : (
                <Link href={item.href}
                  className={clsx(
                    'flex items-center gap-3 px-3 py-2.5 rounded-lg transition-all',
                    active ? 'bg-white/15 text-white' : 'text-white/60 hover:bg-white/10 hover:text-white'
                  )}>
                  <Icon className="w-4 h-4 flex-shrink-0" />
                  {!collapsed && <span className="text-sm font-medium">{item.label}</span>}
                </Link>
              )}
            </div>
          )
        })}
      </nav>

      {/* User footer */}
      <div className="border-t border-white/10 p-3">
        {!collapsed ? (
          <div className="flex items-center gap-2.5">
            <div className="w-8 h-8 rounded-full bg-[#2563EB]/30 flex items-center justify-center flex-shrink-0">
              <span className="text-white text-xs font-bold">
                {user?.nom?.charAt(0).toUpperCase()}
              </span>
            </div>
            <div className="flex-1 min-w-0">
              <p className="text-white text-xs font-medium truncate">{user?.nom}</p>
              <p className="text-white/40 text-[10px] truncate capitalize">
                {user?.role?.toLowerCase()}
              </p>
            </div>
            <button onClick={() => logout()} title="Déconnexion"
              className="text-white/40 hover:text-red-400 transition-colors flex-shrink-0">
              <LogOut className="w-4 h-4" />
            </button>
          </div>
        ) : (
          <button onClick={() => logout()}
            className="w-full flex items-center justify-center py-1 text-white/40 hover:text-red-400 transition-colors">
            <LogOut className="w-4 h-4" />
          </button>
        )}
      </div>
    </aside>
  )
}
