'use client'

import { useState, useRef, useEffect } from 'react'
import { Bell, Settings, ChevronDown, User, LogOut } from 'lucide-react'
import { useAuthStore } from '@/store/authStore'
import { useQuery } from '@tanstack/react-query'
import api from '@/lib/axios'
import { Notification } from '@/types'
import { formatDistanceToNow } from 'date-fns'
import { fr } from 'date-fns/locale'
import { clsx } from 'clsx'

interface HeaderProps {
  title: string
}

export function Header({ title }: HeaderProps) {
  const { user, logout } = useAuthStore()
  const [showNotifs, setShowNotifs] = useState(false)
  const [showProfile, setShowProfile] = useState(false)
  const notifRef = useRef<HTMLDivElement>(null)
  const profileRef = useRef<HTMLDivElement>(null)

  // Fetch notifications
  const { data: notifData } = useQuery({
    queryKey: ['notifications'],
    queryFn: () => api.get('/api/notifications').then(r => r.data.data),
    refetchInterval: 30000, // toutes les 30s
  })

  const notifications: Notification[] = notifData || []
  const unreadCount = notifications.filter(n => !n.lu).length

  const markAsRead = async (id: number) => {
    await api.patch(`/api/notifications/${id}/lire`)
  }

  // Close on outside click
  useEffect(() => {
    const handle = (e: MouseEvent) => {
      if (notifRef.current && !notifRef.current.contains(e.target as Node)) setShowNotifs(false)
      if (profileRef.current && !profileRef.current.contains(e.target as Node)) setShowProfile(false)
    }
    document.addEventListener('mousedown', handle)
    return () => document.removeEventListener('mousedown', handle)
  }, [])

  return (
    <header className="h-16 bg-[#1E3A5F] flex items-center justify-between px-6 flex-shrink-0">
      {/* Titre page */}
      <div className="flex items-center gap-2">
        <span className="text-white/60 text-xs">WADE</span>
        <span className="text-white/40">·</span>
        <span className="text-white text-sm font-medium">{title}</span>
      </div>

      {/* Sous-titre */}
      <p className="hidden md:block text-white/50 text-xs">
        Gestion des Boutiques d&apos;Alimentation au Sénégal
      </p>

      {/* Actions */}
      <div className="flex items-center gap-2">

        {/* Notifications */}
        <div className="relative" ref={notifRef}>
          <button onClick={() => setShowNotifs(!showNotifs)}
            className="relative w-9 h-9 rounded-lg hover:bg-white/10 flex items-center justify-center
              text-white/70 hover:text-white transition-all">
            <Bell className="w-4 h-4" />
            {unreadCount > 0 && (
              <span className="absolute top-1 right-1 w-4 h-4 rounded-full bg-red-500
                flex items-center justify-center text-white text-[10px] font-bold">
                {unreadCount > 9 ? '9+' : unreadCount}
              </span>
            )}
          </button>

          {showNotifs && (
            <div className="absolute right-0 top-11 w-80 bg-white rounded-xl shadow-2xl border border-gray-100 z-50">
              <div className="flex items-center justify-between px-4 py-3 border-b">
                <span className="font-semibold text-gray-900 text-sm">Notifications</span>
                {unreadCount > 0 && (
                  <span className="text-xs text-[#2563EB] cursor-pointer hover:underline">
                    Tout marquer comme lu
                  </span>
                )}
              </div>
              <div className="max-h-80 overflow-y-auto">
                {notifications.length === 0 ? (
                  <div className="py-8 text-center text-gray-400 text-sm">
                    Aucune notification
                  </div>
                ) : (
                  notifications.slice(0, 8).map(notif => (
                    <div key={notif.id} onClick={() => markAsRead(notif.id)}
                      className={clsx(
                        'px-4 py-3 cursor-pointer hover:bg-gray-50 border-b border-gray-50 last:border-0',
                        !notif.lu && 'bg-blue-50/50'
                      )}>
                      <div className="flex items-start gap-3">
                        <div className={clsx(
                          'w-2 h-2 rounded-full mt-1.5 flex-shrink-0',
                          notif.type === 'ERROR' ? 'bg-red-500'
                          : notif.type === 'WARNING' ? 'bg-orange-500'
                          : notif.type === 'SUCCESS' ? 'bg-green-500'
                          : 'bg-blue-500'
                        )} />
                        <div>
                          <p className="text-xs font-medium text-gray-900">{notif.titre}</p>
                          <p className="text-xs text-gray-500 mt-0.5 line-clamp-2">{notif.message}</p>
                          <p className="text-[10px] text-gray-400 mt-1">
                            {formatDistanceToNow(new Date(notif.createdAt), { addSuffix: true, locale: fr })}
                          </p>
                        </div>
                      </div>
                    </div>
                  ))
                )}
              </div>
            </div>
          )}
        </div>

        {/* Paramètres */}
        <button className="w-9 h-9 rounded-lg hover:bg-white/10 flex items-center justify-center
          text-white/70 hover:text-white transition-all">
          <Settings className="w-4 h-4" />
        </button>

        {/* Profil */}
        <div className="relative" ref={profileRef}>
          <button onClick={() => setShowProfile(!showProfile)}
            className="flex items-center gap-2 pl-2 pr-3 py-1.5 rounded-lg hover:bg-white/10 transition-all">
            <div className="w-7 h-7 rounded-full bg-[#2563EB]/50 flex items-center justify-center">
              <span className="text-white text-xs font-bold">
                {user?.nom?.charAt(0).toUpperCase()}
              </span>
            </div>
            <div className="hidden sm:block text-left">
              <p className="text-white text-xs font-medium leading-none">{user?.nom}</p>
              <p className="text-white/50 text-[10px] capitalize">{user?.role?.toLowerCase()}</p>
            </div>
            <ChevronDown className="w-3 h-3 text-white/50" />
          </button>

          {showProfile && (
            <div className="absolute right-0 top-11 w-52 bg-white rounded-xl shadow-2xl border border-gray-100 z-50">
              <div className="px-4 py-3 border-b">
                <p className="text-sm font-semibold text-gray-900">{user?.nom}</p>
                <p className="text-xs text-gray-500">{user?.email}</p>
              </div>
              <div className="p-1">
                <a href={`/${user?.role?.toLowerCase()}/profil`}
                  className="flex items-center gap-3 px-3 py-2 rounded-lg text-sm text-gray-700 hover:bg-gray-50">
                  <User className="w-4 h-4 text-gray-400" />
                  Mon Profil
                </a>
                <a href={`/${user?.role?.toLowerCase()}/parametres`}
                  className="flex items-center gap-3 px-3 py-2 rounded-lg text-sm text-gray-700 hover:bg-gray-50">
                  <Settings className="w-4 h-4 text-gray-400" />
                  Paramètres
                </a>
                <div className="border-t my-1" />
                <button onClick={() => logout()}
                  className="w-full flex items-center gap-3 px-3 py-2 rounded-lg text-sm text-red-600 hover:bg-red-50">
                  <LogOut className="w-4 h-4" />
                  Déconnexion
                </button>
              </div>
            </div>
          )}
        </div>
      </div>
    </header>
  )
}
