'use client'

import { useQuery } from '@tanstack/react-query'
import { Store, Users, TrendingUp, AlertTriangle } from 'lucide-react'
import api from '@/lib/axios'
import { AdminDashboardStats } from '@/types'
import {
  BarChart, Bar, XAxis, YAxis, CartesianGrid, Tooltip,
  ResponsiveContainer
} from 'recharts'

// ─── StatCard ───
function StatCard({ icon: Icon, value, label, color }: {
  icon: React.ElementType, value: string | number, label: string, color: string
}) {
  return (
    <div className={`${color} rounded-xl p-5 flex items-center gap-4`}>
      <div className="bg-white/20 rounded-xl p-3">
        <Icon className="w-6 h-6 text-white" />
      </div>
      <div>
        <p className="text-white text-2xl font-bold">{value}</p>
        <p className="text-white/80 text-sm">{label}</p>
      </div>
    </div>
  )
}

// ─── Badge Plan ───
function PlanBadge({ plan }: { plan: string }) {
  const colors: Record<string, string> = {
    Premium: 'bg-emerald-100 text-emerald-700',
    Standard: 'bg-blue-100 text-blue-700',
    Basique: 'bg-gray-100 text-gray-700',
    Essai: 'bg-orange-100 text-orange-700',
  }
  return (
    <span className={`px-2 py-0.5 rounded text-xs font-semibold ${colors[plan] || 'bg-gray-100 text-gray-600'}`}>
      {plan}
    </span>
  )
}

export default function AdminDashboard() {
  const { data: stats, isLoading } = useQuery<AdminDashboardStats>({
    queryKey: ['admin-dashboard'],
    queryFn: () => api.get('/api/admin/dashboard').then(r => r.data.data),
  })

  // Données de démo si l'API n'est pas encore prête
  const demoStats: AdminDashboardStats = {
    totalBoutiques: 200,
    abonnementsActifs: 850,
    revenusMenusels: 3350000,
    boutiquesSuspendues: 12,
    revenusParMois: [
      { mois: 'Août', montant: 2800000 },
      { mois: 'Sep', montant: 3100000 },
      { mois: 'Oct', montant: 2900000 },
      { mois: 'Nov', montant: 3400000 },
      { mois: 'Déc', montant: 3200000 },
      { mois: 'Jan', montant: 3350000 },
    ],
    topBoutiques: [
      { nom: 'Boutique Faye', plan: 'Premium', ca: 0 },
      { nom: 'Chez Aminata', plan: 'Standard', ca: 0 },
      { nom: 'Kiosque Serigne', plan: 'Standard', ca: 0 },
      { nom: 'Marché de Diallo', plan: 'Basique', ca: 0 },
      { nom: 'Superette Ndiaye', plan: 'Premium', ca: 0 },
      { nom: 'Magasin Crew', plan: 'Standard', ca: 0 },
    ],
  }

  const s = stats || demoStats

  const formatFCFA = (n: number) =>
    new Intl.NumberFormat('fr-SN', { minimumFractionDigits: 0 }).format(n)

  return (
    <div className="space-y-6">

      {/* ─── KPI Cards ─── */}
      <div className="grid grid-cols-1 sm:grid-cols-2 xl:grid-cols-4 gap-4">
        <StatCard icon={Store} value={s.totalBoutiques}
          label="Boutiques" color="bg-[#1E3A5F]" />
        <StatCard icon={Users} value={s.abonnementsActifs}
          label="Abonnements Actifs" color="bg-[#2563EB]" />
        <StatCard icon={TrendingUp} value={`${formatFCFA(s.revenusMenusels)}`}
          label="Revenus Mensuels FCFA" color="bg-emerald-600" />
        <StatCard icon={AlertTriangle} value={s.boutiquesSuspendues}
          label="Boutiques Suspendues" color="bg-sky-500" />
      </div>

      {/* ─── Graphiques ─── */}
      <div className="grid grid-cols-1 lg:grid-cols-3 gap-6">

        {/* Revenus mensuels */}
        <div className="lg:col-span-2 bg-white rounded-xl p-6 shadow-sm border border-gray-100">
          <div className="flex items-center justify-between mb-6">
            <h3 className="font-semibold text-gray-900">Revenus Mensuels</h3>
            <div className="flex gap-1">
              {['1M', '3M', '6M', '1A'].map(p => (
                <button key={p}
                  className="px-2.5 py-1 text-xs rounded-md text-gray-500 hover:bg-gray-100 transition-colors">
                  {p}
                </button>
              ))}
            </div>
          </div>
          <ResponsiveContainer width="100%" height={220}>
            <BarChart data={s.revenusParMois}>
              <CartesianGrid strokeDasharray="3 3" stroke="#f0f0f0" />
              <XAxis dataKey="mois" tick={{ fontSize: 12, fill: '#9ca3af' }} axisLine={false} tickLine={false} />
              <YAxis tick={{ fontSize: 11, fill: '#9ca3af' }} axisLine={false} tickLine={false}
                tickFormatter={v => `${(v / 1000000).toFixed(1)}M`} />
              <Tooltip
                formatter={(v: number) => [`${formatFCFA(v)} FCFA`, 'Revenus']}
                contentStyle={{ borderRadius: 8, border: '1px solid #e5e7eb', fontSize: 12 }}
              />
              <Bar dataKey="montant" fill="#2563EB" radius={[4, 4, 0, 0]} />
            </BarChart>
          </ResponsiveContainer>
        </div>

        {/* Top Boutiques */}
        <div className="bg-white rounded-xl p-6 shadow-sm border border-gray-100">
          <div className="flex items-center justify-between mb-5">
            <h3 className="font-semibold text-gray-900">Top Boutiques</h3>
            <span className="text-xs text-gray-400">Produits actualisés</span>
          </div>
          <div className="space-y-3">
            {s.topBoutiques.map((b, i) => (
              <div key={i} className="flex items-center justify-between py-2 border-b border-gray-50 last:border-0">
                <div className="flex items-center gap-3">
                  <span className="w-5 h-5 rounded-full bg-gray-100 flex items-center justify-center
                    text-[10px] font-bold text-gray-500 flex-shrink-0">
                    {i + 1}
                  </span>
                  <span className="text-sm text-gray-700 font-medium">{b.nom}</span>
                </div>
                <PlanBadge plan={b.plan} />
              </div>
            ))}
          </div>
        </div>
      </div>
    </div>
  )
}
