// ─── Enums ───
export type UserRole = 'ADMIN' | 'OWNER' | 'MANAGER'
export type StatutBoutique = 'ACTIF' | 'SUSPENDU' | 'EXPIRE' | 'ESSAI'
export type StatutAbonnement = 'ACTIF' | 'EXPIRE' | 'ESSAI' | 'SUSPENDU'
export type StatutVente = 'VALIDE' | 'ANNULE'
export type StatutPaiement = 'CONFIRME' | 'EN_ATTENTE' | 'ECHOUE'
export type MethodePaiement = 'ESPECES' | 'WAVE' | 'ORANGE_MONEY' | 'CARTE'
export type MouvementType = 'ENTREE' | 'SORTIE_VENTE' | 'AJUSTEMENT' | 'INVENTAIRE'

// ─── Auth ───
export interface User {
  id: number
  nom: string
  email: string
  telephone?: string
  role: UserRole
  boutiqueId?: number
  photoUrl?: string
  actif: boolean
  derniereConnexion?: string
  createdAt: string
}

export interface AuthResponse {
  accessToken: string
  refreshToken: string
  tokenType: string
  user: User
}

// ─── Boutique ───
export interface Boutique {
  id: number
  nom: string
  proprietaire: string
  email?: string
  telephone: string
  ville: string
  adresse?: string
  statut: StatutBoutique
  logoUrl?: string
  dateInscription: string
  abonnementActuel?: Abonnement
}

// ─── Abonnement ───
export interface Plan {
  id: number
  nom: string
  prixMensuel: number
  maxPointsVente: number
  fonctionnalites: string[]
  actif: boolean
}

export interface Abonnement {
  id: number
  boutiqueId: number
  boutique?: Boutique
  plan: Plan
  dateDebut: string
  dateFin: string
  statut: StatutAbonnement
  montant: number
}

// ─── Produit ───
export interface Categorie {
  id: number
  nom: string
  boutiqueId: number
}

export interface Produit {
  id: number
  nom: string
  categorie: Categorie
  prixAchat: number
  prixVente: number
  imageUrl?: string
  description?: string
  actif: boolean
  stock: Stock
  createdAt: string
}

export interface Stock {
  id: number
  produitId: number
  quantite: number
  quantiteMinAlerte: number
  derniereMiseAJour: string
}

export interface MouvementStock {
  id: number
  produit: Produit
  type: MouvementType
  quantite: number
  quantiteAvant: number
  quantiteApres: number
  motif?: string
  referenceVente?: number
  createdAt: string
}

// ─── Vente ───
export interface VenteItem {
  id: number
  produit: Produit
  quantite: number
  prixUnitaire: number
  sousTotal: number
}

export interface Vente {
  id: number
  boutiqueId: number
  gestionnaire: User
  items: VenteItem[]
  total: number
  remise?: number
  totalNet: number
  methodePaiement: MethodePaiement
  montantRecu?: number
  monnaieRendue?: number
  statut: StatutVente
  motifAnnulation?: string
  createdAt: string
}

// ─── Paiement ───
export interface Paiement {
  id: string
  boutique: Boutique
  abonnement?: Abonnement
  montant: number
  methode: MethodePaiement
  statut: StatutPaiement
  reference?: string
  datePaiement: string
}

// ─── Notification ───
export interface Notification {
  id: number
  userId: number
  type: 'INFO' | 'WARNING' | 'ERROR' | 'SUCCESS'
  titre: string
  message: string
  lu: boolean
  createdAt: string
}

// ─── API Response ───
export interface ApiResponse<T> {
  success: boolean
  message: string
  data: T
  timestamp: string
}

export interface PageResponse<T> {
  content: T[]
  page: number
  size: number
  totalElements: number
  totalPages: number
  last: boolean
}

// ─── Dashboard Stats ───
export interface AdminDashboardStats {
  totalBoutiques: number
  abonnementsActifs: number
  revenusMenusels: number
  boutiquesSuspendues: number
  revenusParMois: { mois: string; montant: number }[]
  topBoutiques: { nom: string; plan: string; ca: number }[]
}

export interface OwnerDashboardStats {
  ventesJour: number
  produitsEnRupture: number
  beneficeJour: number
  dettesClients: number
  ventesHebdo: { jour: string; montant: number }[]
  produitsManuants: { produit: Produit; stockRestant: number }[]
}

// ─── POS (Point de Vente) ───
export interface CartItem {
  produit: Produit
  quantite: number
  prixUnitaire: number
  sousTotal: number
}
