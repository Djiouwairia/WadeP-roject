'use client'

import { useQuery } from '@tanstack/react-query'
import { ShoppingCart, AlertTriangle, DollarSign, CreditCard } from 'lucide-react'
import api from '@/lib/axios'
import {
  BarChart, Bar, XAxis, YAxis, CartesianGrid, Tooltip, ResponsiveContainer
} from 'recharts'

function StatCard({ icon: Icon, value, label, color, textColor = 'text-white' }: {
  icon: React.ElementType, value: string, label: string, color: string, textColor?: string
}) {
  return (
    <div className={`${color} rounded-xl p-5 flex items-center gap-4`}>
      <div className="bg-white/20 rounded-xl p-3 flex-shrink-0">
        <Icon className={`w-6 h-6 ${textColor}`} />
      </div>
      <div>
        <p className={`text-xl font-bold ${textColor}`}>{value}</p>
        <p className={`text-sm ${textColor} opacity-80`}>{label}</p>
      </div>
    </div>
  )
}

const demoVentesHebdo = [
  { jour: 'Lun', montant: 45000 },
  { jour: 'Mar', montant: 62000 },
  { jour: 'Mer', montant: 38000 },
  { jour: 'Jeu', montant: 91000 },
  { jour: 'Ven', montant: 74000 },
  { jour: 'Sam', montant: 120000 },
  { jour: 'Dim', montant: 50000 },
]

const demoProduitsManguants = [
  { nom: 'Lait en poudre Dino', stock: -50.62, isRupture: true, imageUrl: null },
  { nom: 'Riz Brisé 50kg', stock: 650, isRupture: false },
  { nom: 'Sucre Cristallisé 20kg', stock: 1500, isRupture: false },
  { nom: 'Jus Fruiticana', stock: 750, isRupture: false },
]

export default function OwnerDashboard() {
  const { data: stats } = useQuery({
    queryKey: ['owner-dashboard'],
    queryFn: () => api.get('/api/owner/dashboard').then(r => r.data.data),
  })

  const formatFCFA = (n: number) =>
    new Intl.NumberFormat('fr-SN').format(n)

  return (
    <div className="space-y-6">

      {/* KPIs */}
      <div className="grid grid-cols-1 sm:grid-cols-2 xl:grid-cols-4 gap-4">
        <StatCard icon={ShoppingCart} value="63,500 FCFA" label="Ventes du Jour" color="bg-[#1E3A5F]" />
        <StatCard icon={AlertTriangle} value="8" label="Produits en Rupture" color="bg-red-500" />
        <StatCard icon={DollarSign} value="17,500 FCFA" label="Bénéfice du Jour" color="bg-emerald-600" />
        <StatCard icon={CreditCard} value="75,500 FCFA" label="Dettes Clients" color="bg-sky-500" />
      </div>

      {/* Graphique + Produits */}
      <div className="grid grid-cols-1 lg:grid-cols-3 gap-6">

        {/* Rapport hebdomadaire */}
        <div className="lg:col-span-2 bg-white rounded-xl p-6 shadow-sm border border-gray-100">
          <div className="flex items-center justify-between mb-4">
            <h3 className="font-semibold text-gray-900">Rapport Hebdomadaire des Ventes</h3>
            <button className="text-xs text-gray-400 hover:text-gray-600">···</button>
          </div>
          <ResponsiveContainer width="100%" height={220}>
            <BarChart data={demoVentesHebdo}>
              <CartesianGrid strokeDasharray="3 3" stroke="#f0f0f0" />
              <XAxis dataKey="jour" tick={{ fontSize: 12, fill: '#9ca3af' }} axisLine={false} tickLine={false} />
              <YAxis tick={{ fontSize: 11, fill: '#9ca3af' }} axisLine={false} tickLine={false}
                tickFormatter={v => `${(v / 1000)}k`} />
              <Tooltip
                formatter={(v: number) => [`${formatFCFA(v)} FCFA`, 'Ventes']}
                contentStyle={{ borderRadius: 8, border: '1px solid #e5e7eb', fontSize: 12 }}
              />
              <Bar dataKey="montant" fill="#2563EB" radius={[4, 4, 0, 0]} />
            </BarChart>
          </ResponsiveContainer>
          {/* Total semaine */}
          <div className="mt-4 bg-emerald-600 rounded-lg px-4 py-2.5 flex items-center gap-2">
            <span className="text-emerald-100 text-sm">📈</span>
            <span className="text-white font-bold">480,000 FCFA</span>
            <span className="text-emerald-200 text-sm ml-1">Semaine totale</span>
          </div>
        </div>

        {/* Produits manquants */}
        <div className="bg-white rounded-xl p-6 shadow-sm border border-gray-100">
          <div className="flex items-center justify-between mb-4">
            <h3 className="font-semibold text-gray-900">Produits Manquants</h3>
            <div className="flex gap-1">
              <button className="w-7 h-7 rounded-lg hover:bg-gray-100 flex items-center justify-center text-gray-400">
                <svg className="w-3.5 h-3.5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                  <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M3 4a1 1 0 011-1h16a1 1 0 011 1v2a1 1 0 01-.293.707L13 13.414V19a1 1 0 01-.553.894l-4 2A1 1 0 017 21v-7.586L3.293 6.707A1 1 0 013 6V4z" />
                </svg>
              </button>
              <button className="w-7 h-7 rounded-lg hover:bg-gray-100 flex items-center justify-center text-gray-400">
                <svg className="w-3.5 h-3.5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                  <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M21 21l-6-6m2-5a7 7 0 11-14 0 7 7 0 0114 0z" />
                </svg>
              </button>
            </div>
          </div>
          <div className="space-y-3">
            {demoProduitsManguants.map((p, i) => (
              <div key={i} className="flex items-center gap-3 py-2 border-b border-gray-50 last:border-0">
                <div className="w-10 h-10 rounded-lg bg-gray-100 flex items-center justify-center flex-shrink-0">
                  <span className="text-lg">📦</span>
                </div>
                <div className="flex-1 min-w-0">
                  <p className="text-sm font-medium text-gray-800 truncate">{p.nom}</p>
                </div>
                {p.isRupture ? (
                  <span className="text-red-500 text-xs font-bold whitespace-nowrap">{p.stock}</span>
                ) : (
                  <span className="text-emerald-600 text-xs font-bold whitespace-nowrap">
                    {formatFCFA(p.stock)} FCFA
                  </span>
                )}
              </div>
            ))}
          </div>
        </div>
      </div>
    </div>
  )
}
