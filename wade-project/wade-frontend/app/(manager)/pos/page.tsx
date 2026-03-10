'use client'

import { useState, useMemo } from 'react'
import { Search, Plus, Minus, Trash2, ShoppingBag, Printer, RotateCcw } from 'lucide-react'
import { useQuery, useMutation } from '@tanstack/react-query'
import api from '@/lib/axios'
import { Produit, CartItem, MethodePaiement } from '@/types'
import toast from 'react-hot-toast'
import { clsx } from 'clsx'

const METHODES: { value: MethodePaiement; label: string; color: string; icon: string }[] = [
  { value: 'ESPECES', label: 'Espèces', color: 'bg-emerald-500', icon: '💵' },
  { value: 'WAVE', label: 'Wave', color: 'bg-blue-500', icon: '🌊' },
  { value: 'ORANGE_MONEY', label: 'Orange Money', color: 'bg-orange-500', icon: '🟠' },
  { value: 'CARTE', label: 'Carte', color: 'bg-gray-500', icon: '💳' },
]

export default function POSPage() {
  const [search, setSearch] = useState('')
  const [cart, setCart] = useState<CartItem[]>([])
  const [methode, setMethode] = useState<MethodePaiement>('ESPECES')
  const [montantRecu, setMontantRecu] = useState('')
  const [selectedCategorie, setSelectedCategorie] = useState('Tous')
  const [showTicket, setShowTicket] = useState(false)
  const [lastVente, setLastVente] = useState<any>(null)

  // Fetch produits
  const { data: produitsData } = useQuery({
    queryKey: ['produits-pos'],
    queryFn: () => api.get('/api/produits').then(r => r.data.data?.content || []),
  })

  // Demo produits si API pas encore prête
  const demoProduits: Produit[] = [
    { id: 1, nom: 'Riz Brisé 50kg', prixVente: 30000, stock: { quantite: 45 } as any } as any,
    { id: 2, nom: 'Huile Suna 1L', prixVente: 1200, stock: { quantite: 120 } as any } as any,
    { id: 3, nom: 'Sucre Cristallisé 20kg', prixVente: 15000, stock: { quantite: 30 } as any } as any,
    { id: 4, nom: 'Lait en Poudre Nido', prixVente: 3500, stock: { quantite: 0 } as any } as any,
    { id: 5, nom: 'Oignon 1kg', prixVente: 1000, stock: { quantite: 85 } as any } as any,
    { id: 6, nom: 'Margarine 5g', prixVente: 1500, stock: { quantite: 200 } as any } as any,
    { id: 7, nom: 'Eau Minérale 1.5L', prixVente: 600, stock: { quantite: 60 } as any } as any,
    { id: 8, nom: 'Spaghettis 500g', prixVente: 1900, stock: { quantite: 75 } as any } as any,
    { id: 9, nom: 'Bouillon Maggi x10', prixVente: 500, stock: { quantite: 300 } as any } as any,
    { id: 10, nom: 'Café Touba 250g', prixVente: 3000, stock: { quantite: 50 } as any } as any,
    { id: 11, nom: 'Savon Liquide 500ml', prixVente: 2500, stock: { quantite: 0 } as any } as any,
    { id: 12, nom: 'Lait de Ventilateur Chocolat', prixVente: 50000, stock: { quantite: 0 } as any } as any,
  ]

  const produits: Produit[] = produitsData || demoProduits

  // Filtrer
  const filtered = useMemo(() =>
    produits.filter(p =>
      p.nom.toLowerCase().includes(search.toLowerCase())
    ), [produits, search]
  )

  // Calculs panier
  const totalPanier = cart.reduce((sum, item) => sum + item.sousTotal, 0)
  const monnaie = montantRecu ? Math.max(0, parseFloat(montantRecu) - totalPanier) : 0

  // ─── Actions panier ───
  const addToCart = (produit: Produit) => {
    if (produit.stock.quantite === 0) {
      toast.error(`${produit.nom} est en rupture de stock`)
      return
    }
    setCart(prev => {
      const existing = prev.find(i => i.produit.id === produit.id)
      if (existing) {
        if (existing.quantite >= produit.stock.quantite) {
          toast.error('Stock insuffisant')
          return prev
        }
        return prev.map(i => i.produit.id === produit.id
          ? { ...i, quantite: i.quantite + 1, sousTotal: (i.quantite + 1) * i.prixUnitaire }
          : i
        )
      }
      return [...prev, {
        produit,
        quantite: 1,
        prixUnitaire: produit.prixVente,
        sousTotal: produit.prixVente
      }]
    })
  }

  const updateQty = (produitId: number, delta: number) => {
    setCart(prev => prev
      .map(i => {
        if (i.produit.id !== produitId) return i
        const newQty = i.quantite + delta
        if (newQty <= 0) return null as any
        if (newQty > i.produit.stock.quantite) { toast.error('Stock insuffisant'); return i }
        return { ...i, quantite: newQty, sousTotal: newQty * i.prixUnitaire }
      })
      .filter(Boolean)
    )
  }

  const removeItem = (produitId: number) =>
    setCart(prev => prev.filter(i => i.produit.id !== produitId))

  // ─── Valider la vente ───
  const venteMutation = useMutation({
    mutationFn: (data: any) => api.post('/api/ventes', data),
    onSuccess: (res) => {
      setLastVente(res.data.data)
      setShowTicket(true)
      setCart([])
      setMontantRecu('')
      toast.success('Vente enregistrée avec succès !')
    },
    onError: (err: any) => {
      toast.error(err?.response?.data?.message || 'Erreur lors de la vente')
    }
  })

  const validerVente = () => {
    if (cart.length === 0) return toast.error('Le panier est vide')
    venteMutation.mutate({
      items: cart.map(i => ({
        produitId: i.produit.id,
        quantite: i.quantite,
        prixUnitaire: i.prixUnitaire
      })),
      methodePaiement: methode,
      montantRecu: montantRecu ? parseFloat(montantRecu) : totalPanier,
    })
  }

  const formatFCFA = (n: number) =>
    new Intl.NumberFormat('fr-SN').format(n) + ' FCFA'

  if (showTicket && lastVente) {
    return <TicketView vente={lastVente} onClose={() => setShowTicket(false)} />
  }

  return (
    <div className="flex h-full gap-0 -m-6">

      {/* ─── Catalogue (gauche) ─── */}
      <div className="flex-1 flex flex-col bg-gray-50 p-5 overflow-hidden">
        {/* Recherche */}
        <div className="relative mb-4">
          <Search className="absolute left-3 top-1/2 -translate-y-1/2 w-4 h-4 text-gray-400" />
          <input
            value={search} onChange={e => setSearch(e.target.value)}
            placeholder="Rechercher un produit..."
            className="w-full pl-9 pr-4 py-2.5 bg-white rounded-lg border border-gray-200 text-sm
              outline-none focus:border-[#2563EB] focus:ring-2 focus:ring-[#2563EB]/20"
          />
        </div>

        {/* Grille produits */}
        <div className="flex-1 overflow-y-auto grid grid-cols-2 sm:grid-cols-3 lg:grid-cols-4 gap-3 content-start">
          {filtered.map(produit => {
            const enRupture = produit.stock.quantite === 0
            return (
              <button key={produit.id} onClick={() => addToCart(produit)} disabled={enRupture}
                className={clsx(
                  'relative bg-white rounded-xl p-3 text-left border transition-all',
                  enRupture
                    ? 'opacity-50 cursor-not-allowed border-gray-100'
                    : 'border-gray-100 hover:border-[#2563EB]/40 hover:shadow-md active:scale-95'
                )}>
                {enRupture && (
                  <span className="absolute top-2 right-2 bg-red-500 text-white text-[9px] font-bold
                    px-1.5 py-0.5 rounded">RUPTURE</span>
                )}
                <div className="w-full aspect-square bg-gray-100 rounded-lg mb-2 flex items-center justify-center">
                  <span className="text-3xl">📦</span>
                </div>
                <p className="text-xs font-semibold text-gray-800 line-clamp-2 mb-1">{produit.nom}</p>
                <span className="bg-[#2563EB] text-white text-xs font-bold px-2 py-0.5 rounded">
                  {formatFCFA(produit.prixVente)}
                </span>
                <p className="text-[10px] text-gray-400 mt-1">
                  {enRupture ? 'Rupture' : `En stock: ${produit.stock.quantite}`}
                </p>
              </button>
            )
          })}
        </div>
      </div>

      {/* ─── Panier (droite) ─── */}
      <div className="w-[320px] bg-white border-l border-gray-100 flex flex-col">
        <div className="p-4 border-b flex items-center gap-2">
          <ShoppingBag className="w-4 h-4 text-[#1E3A5F]" />
          <span className="font-semibold text-gray-900">Panier</span>
          {cart.length > 0 && (
            <span className="ml-auto text-xs bg-[#2563EB] text-white px-2 py-0.5 rounded-full">
              {cart.length}
            </span>
          )}
        </div>

        {/* Items */}
        <div className="flex-1 overflow-y-auto p-3 space-y-2">
          {cart.length === 0 ? (
            <div className="h-full flex flex-col items-center justify-center text-gray-400">
              <ShoppingBag className="w-10 h-10 mb-2 opacity-30" />
              <p className="text-sm">Panier vide</p>
              <p className="text-xs mt-1">Cliquez sur un produit</p>
            </div>
          ) : (
            cart.map(item => (
              <div key={item.produit.id}
                className="flex items-center gap-2 p-2.5 bg-gray-50 rounded-lg">
                <div className="flex-1 min-w-0">
                  <p className="text-xs font-medium text-gray-800 truncate">{item.produit.nom}</p>
                  <p className="text-xs text-gray-500">{formatFCFA(item.prixUnitaire)}</p>
                </div>
                <div className="flex items-center gap-1">
                  <button onClick={() => updateQty(item.produit.id, -1)}
                    className="w-6 h-6 rounded bg-white border border-gray-200 flex items-center justify-center hover:bg-gray-100">
                    <Minus className="w-3 h-3 text-gray-600" />
                  </button>
                  <span className="w-6 text-center text-xs font-bold">{item.quantite}</span>
                  <button onClick={() => updateQty(item.produit.id, 1)}
                    className="w-6 h-6 rounded bg-white border border-gray-200 flex items-center justify-center hover:bg-gray-100">
                    <Plus className="w-3 h-3 text-gray-600" />
                  </button>
                </div>
                <div className="text-right min-w-[60px]">
                  <p className="text-xs font-bold text-[#1E3A5F]">{formatFCFA(item.sousTotal)}</p>
                </div>
                <button onClick={() => removeItem(item.produit.id)}
                  className="w-6 h-6 rounded hover:bg-red-50 flex items-center justify-center text-red-400">
                  <Trash2 className="w-3 h-3" />
                </button>
              </div>
            ))
          )}
        </div>

        {/* Footer panier */}
        <div className="p-4 border-t space-y-3">
          {/* Total */}
          <div className="flex items-center justify-between">
            <span className="text-sm text-gray-600">Total</span>
            <span className="text-lg font-bold text-[#1E3A5F]">{formatFCFA(totalPanier)}</span>
          </div>

          {/* Méthodes de paiement */}
          <div>
            <p className="text-xs text-gray-500 mb-2">Mode de paiement</p>
            <div className="grid grid-cols-2 gap-1.5">
              {METHODES.map(m => (
                <button key={m.value} onClick={() => setMethode(m.value)}
                  className={clsx(
                    'flex items-center gap-1.5 px-2.5 py-2 rounded-lg text-xs font-medium border transition-all',
                    methode === m.value
                      ? `${m.color} text-white border-transparent`
                      : 'bg-white text-gray-600 border-gray-200 hover:border-gray-300'
                  )}>
                  <span>{m.icon}</span>
                  {m.label}
                </button>
              ))}
            </div>
          </div>

          {/* Montant reçu (espèces) */}
          {methode === 'ESPECES' && (
            <div>
              <label className="text-xs text-gray-500 mb-1 block">Montant reçu</label>
              <input
                type="number" value={montantRecu} onChange={e => setMontantRecu(e.target.value)}
                placeholder={`Min: ${totalPanier}`}
                className="w-full px-3 py-2 border border-gray-200 rounded-lg text-sm outline-none
                  focus:border-[#2563EB]"
              />
              {montantRecu && parseFloat(montantRecu) >= totalPanier && (
                <div className="flex justify-between mt-1.5 bg-emerald-50 rounded-lg px-3 py-1.5">
                  <span className="text-xs text-emerald-700">Monnaie à rendre</span>
                  <span className="text-xs font-bold text-emerald-700">{formatFCFA(monnaie)}</span>
                </div>
              )}
            </div>
          )}

          {/* Actions */}
          <div className="flex gap-2">
            <button onClick={() => setCart([])}
              className="flex-shrink-0 w-10 h-10 rounded-lg border border-gray-200 hover:bg-gray-50
                flex items-center justify-center text-gray-400">
              <RotateCcw className="w-4 h-4" />
            </button>
            <button onClick={validerVente} disabled={cart.length === 0 || venteMutation.isPending}
              className="flex-1 py-2.5 bg-[#1E3A5F] hover:bg-[#2563EB] text-white font-semibold
                rounded-lg text-sm transition-colors disabled:opacity-50 disabled:cursor-not-allowed">
              {venteMutation.isPending ? 'Traitement...' : 'Valider la Vente'}
            </button>
          </div>
        </div>
      </div>
    </div>
  )
}

// ─── Ticket de vente ───
function TicketView({ vente, onClose }: { vente: any; onClose: () => void }) {
  const formatFCFA = (n: number) => new Intl.NumberFormat('fr-SN').format(n) + ' FCFA'

  return (
    <div className="flex items-center justify-center min-h-full p-8">
      <div className="bg-white rounded-2xl shadow-xl border max-w-sm w-full overflow-hidden">
        {/* Header ticket */}
        <div className="bg-[#1E3A5F] p-5 text-center">
          <p className="text-white font-bold text-xl">WADE</p>
          <p className="text-white/60 text-xs mt-0.5">Gestion des Boutiques</p>
        </div>

        <div className="p-5 space-y-4 font-mono text-sm">
          <div className="text-center">
            <p className="font-bold text-gray-900">TICKET DE VENTE</p>
            <p className="text-gray-400 text-xs">#{vente?.id || '00001'}</p>
            <p className="text-gray-400 text-xs">{new Date().toLocaleString('fr-SN')}</p>
          </div>

          <div className="border-t border-dashed border-gray-200 pt-4 space-y-2">
            {(vente?.items || [{ produit: { nom: 'Produit exemple' }, quantite: 1, prixUnitaire: 1000, sousTotal: 1000 }]).map((item: any, i: number) => (
              <div key={i} className="flex justify-between">
                <span className="text-gray-700 flex-1">{item.produit.nom}</span>
                <span className="text-gray-500 mx-2">{item.quantite}×</span>
                <span className="font-medium">{formatFCFA(item.sousTotal)}</span>
              </div>
            ))}
          </div>

          <div className="border-t border-gray-200 pt-3">
            <div className="flex justify-between font-bold text-[#1E3A5F] text-base">
              <span>TOTAL</span>
              <span>{formatFCFA(vente?.totalNet || 1000)}</span>
            </div>
          </div>

          <p className="text-center text-gray-400 text-xs">Merci pour votre achat ! 🇸🇳</p>
        </div>

        <div className="p-4 border-t flex gap-2">
          <button onClick={() => window.print()}
            className="flex-1 flex items-center justify-center gap-2 py-2 border border-gray-200
              rounded-lg text-sm text-gray-600 hover:bg-gray-50">
            <Printer className="w-4 h-4" /> Imprimer
          </button>
          <button onClick={onClose}
            className="flex-1 py-2 bg-[#1E3A5F] text-white rounded-lg text-sm font-medium hover:bg-[#2563EB]">
            Nouvelle Vente
          </button>
        </div>
      </div>
    </div>
  )
}
