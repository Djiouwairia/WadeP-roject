'use client'

import { useState } from 'react'
import { useRouter } from 'next/navigation'
import { useForm } from 'react-hook-form'
import { zodResolver } from '@hookform/resolvers/zod'
import { z } from 'zod'
import { Eye, EyeOff, Store, Package, BarChart3, CreditCard, ShieldCheck } from 'lucide-react'
import { useAuthStore } from '@/store/authStore'
import toast from 'react-hot-toast'

const loginSchema = z.object({
  email: z.string().email('Adresse email invalide'),
  password: z.string().min(1, 'Le mot de passe est requis'),
  rememberMe: z.boolean().optional(),
})
type LoginForm = z.infer<typeof loginSchema>

export default function LoginPage() {
  const router = useRouter()
  const { login, isLoading } = useAuthStore()
  const [showPassword, setShowPassword] = useState(false)

  const { register, handleSubmit, formState: { errors } } = useForm<LoginForm>({
    resolver: zodResolver(loginSchema),
  })

  const onSubmit = async (data: LoginForm) => {
    try {
      const auth = await login(data.email, data.password)
      toast.success(`Bienvenue, ${auth.user.nom} !`)
      switch (auth.user.role) {
        case 'ADMIN':   router.push('/admin/dashboard'); break
        case 'OWNER':   router.push('/owner/dashboard'); break
        case 'MANAGER': router.push('/manager/pos'); break
      }
    } catch (err: any) {
      const msg = err?.response?.data?.message || 'Email ou mot de passe incorrect'
      toast.error(msg)
    }
  }

  return (
    <div className="min-h-screen flex">

      {/* ─── Formulaire (gauche) ─── */}
      <div className="w-full lg:w-[480px] flex flex-col justify-center px-10 py-12 bg-white">
        {/* Logo */}
        <div className="flex items-center gap-3 mb-10">
          <div className="w-10 h-10 rounded-lg bg-[#1E3A5F] flex items-center justify-center">
            <span className="text-white font-bold text-lg">W</span>
          </div>
          <div>
            <span className="font-bold text-xl text-[#1E3A5F]">WADE</span>
            <span className="ml-1.5 text-xs text-gray-400 font-medium tracking-widest">SN</span>
          </div>
        </div>

        <p className="text-sm text-gray-500 mb-8">Gestion des Boutiques d&apos;Alimentation au Sénégal</p>

        <h1 className="text-2xl font-bold text-gray-900 mb-1">Connexion</h1>
        <p className="text-sm text-gray-500 mb-8">Connectez-vous à votre espace de gestion</p>

        <form onSubmit={handleSubmit(onSubmit)} className="space-y-5">
          {/* Email */}
          <div>
            <label className="block text-sm font-medium text-gray-700 mb-1.5">
              Adresse email
            </label>
            <div className="relative">
              <span className="absolute left-3 top-1/2 -translate-y-1/2 text-gray-400">
                <svg className="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                  <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={1.5}
                    d="M3 8l7.89 5.26a2 2 0 002.22 0L21 8M5 19h14a2 2 0 002-2V7a2 2 0 00-2-2H5a2 2 0 00-2 2v10a2 2 0 002 2z" />
                </svg>
              </span>
              <input
                {...register('email')}
                type="email"
                placeholder="votre@email.com"
                className={`w-full pl-10 pr-4 py-2.5 border rounded-lg text-sm outline-none transition
                  focus:ring-2 focus:ring-[#2563EB]/30 focus:border-[#2563EB]
                  ${errors.email ? 'border-red-400' : 'border-gray-300'}`}
              />
            </div>
            {errors.email && <p className="text-xs text-red-500 mt-1">{errors.email.message}</p>}
          </div>

          {/* Mot de passe */}
          <div>
            <div className="flex items-center justify-between mb-1.5">
              <label className="text-sm font-medium text-gray-700">Mot de passe</label>
              <a href="/forgot-password" className="text-xs text-[#2563EB] hover:underline">
                Mot de passe oublié ?
              </a>
            </div>
            <div className="relative">
              <span className="absolute left-3 top-1/2 -translate-y-1/2 text-gray-400">
                <svg className="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                  <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={1.5}
                    d="M12 15v2m-6 4h12a2 2 0 002-2v-6a2 2 0 00-2-2H6a2 2 0 00-2 2v6a2 2 0 002 2zm10-10V7a4 4 0 00-8 0v4h8z" />
                </svg>
              </span>
              <input
                {...register('password')}
                type={showPassword ? 'text' : 'password'}
                placeholder="••••••••"
                className={`w-full pl-10 pr-10 py-2.5 border rounded-lg text-sm outline-none transition
                  focus:ring-2 focus:ring-[#2563EB]/30 focus:border-[#2563EB]
                  ${errors.password ? 'border-red-400' : 'border-gray-300'}`}
              />
              <button type="button" onClick={() => setShowPassword(!showPassword)}
                className="absolute right-3 top-1/2 -translate-y-1/2 text-gray-400 hover:text-gray-600">
                {showPassword ? <EyeOff className="w-4 h-4" /> : <Eye className="w-4 h-4" />}
              </button>
            </div>
            {errors.password && <p className="text-xs text-red-500 mt-1">{errors.password.message}</p>}
          </div>

          {/* Se souvenir de moi */}
          <div className="flex items-center gap-2">
            <input {...register('rememberMe')} type="checkbox" id="remember"
              className="w-4 h-4 rounded border-gray-300 text-[#2563EB] focus:ring-[#2563EB]" />
            <label htmlFor="remember" className="text-sm text-gray-600">Se souvenir de moi</label>
          </div>

          {/* Submit */}
          <button type="submit" disabled={isLoading}
            className="w-full py-2.5 bg-[#1E3A5F] hover:bg-[#2563EB] text-white font-semibold rounded-lg
              text-sm transition-colors duration-200 disabled:opacity-60 disabled:cursor-not-allowed
              flex items-center justify-center gap-2">
            {isLoading ? (
              <>
                <svg className="animate-spin w-4 h-4" fill="none" viewBox="0 0 24 24">
                  <circle className="opacity-25" cx="12" cy="12" r="10" stroke="currentColor" strokeWidth="4" />
                  <path className="opacity-75" fill="currentColor"
                    d="M4 12a8 8 0 018-8V0C5.373 0 0 5.373 0 12h4z" />
                </svg>
                Connexion...
              </>
            ) : 'Connecter Se'}
          </button>
        </form>

        <p className="text-center text-sm text-gray-500 mt-6">
          Pas encore de compte ?{' '}
          <a href="mailto:contact@wade.sn" className="text-[#2563EB] font-medium hover:underline">
            Contactez WADE
          </a>
        </p>

        <p className="text-center text-xs text-gray-400 mt-6 flex items-center justify-center gap-1">
          <ShieldCheck className="w-3 h-3" />
          Connexion sécurisée · Données protégées
        </p>
      </div>

      {/* ─── Panel droite ─── */}
      <div className="hidden lg:flex flex-1 bg-[#1E3A5F] relative overflow-hidden flex-col items-center justify-center">
        {/* Cercles décoratifs */}
        <div className="absolute top-[-100px] right-[-100px] w-[400px] h-[400px] rounded-full
          bg-white/5 border border-white/10" />
        <div className="absolute bottom-[-80px] left-[-80px] w-[300px] h-[300px] rounded-full
          bg-white/5 border border-white/10" />

        {/* Icônes flottantes */}
        {[
          { icon: Store, top: '12%', left: '10%' },
          { icon: Package, top: '20%', right: '12%' },
          { icon: BarChart3, bottom: '30%', left: '8%' },
          { icon: CreditCard, bottom: '20%', right: '10%' },
        ].map(({ icon: Icon, ...pos }, i) => (
          <div key={i} className="absolute w-12 h-12 rounded-xl bg-white/10 backdrop-blur-sm
            border border-white/20 flex items-center justify-center" style={pos as any}>
            <Icon className="w-5 h-5 text-white/70" />
          </div>
        ))}

        {/* Contenu central */}
        <div className="relative z-10 text-center max-w-sm px-8">
          <div className="w-16 h-16 rounded-2xl bg-white/10 border border-white/20
            flex items-center justify-center mx-auto mb-6">
            <span className="text-white font-bold text-2xl">W</span>
          </div>

          <h2 className="text-3xl font-bold text-white leading-tight mb-4">
            Simplifiez la gestion de vos boutiques
          </h2>
          <p className="text-white/70 text-sm leading-relaxed mb-8">
            WADE accompagne les propriétaires de boutiques d&apos;alimentation au Sénégal avec
            des outils modernes de gestion des stocks, des ventes et des abonnements.
          </p>

          {/* Features */}
          <div className="grid grid-cols-2 gap-3">
            {[
              { icon: Store, label: 'Boutiques' },
              { icon: Package, label: 'Produits' },
              { icon: BarChart3, label: 'Statistiques' },
              { icon: CreditCard, label: 'Paiements' },
            ].map(({ icon: Icon, label }) => (
              <div key={label} className="flex flex-col items-center gap-2 p-3 rounded-xl
                bg-white/5 border border-white/10">
                <Icon className="w-5 h-5 text-white/80" />
                <span className="text-white/80 text-xs font-medium">{label}</span>
              </div>
            ))}
          </div>
        </div>

        <p className="absolute bottom-6 text-white/40 text-xs flex items-center gap-1">
          <ShieldCheck className="w-3 h-3" />
          Plateforme sécurisée · Fabriqué au Sénégal 🇸🇳
        </p>
      </div>
    </div>
  )
}
