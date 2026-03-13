import Image from 'next/image'
import Link from 'next/link'
import { ArrowRight, Store, Package, BarChart3, ShieldCheck, Zap, Globe } from 'lucide-react'

export default function LandingPage() {
  return (
    <div className="min-h-screen bg-slate-50 flex flex-col font-sans selection:bg-blue-200">
      {/* ─── Navigation ─── */}
      <nav className="fixed w-full z-50 top-0 transition-all duration-300 bg-white/80 backdrop-blur-md border-b border-gray-100">
        <div className="max-w-7xl mx-auto px-6 h-20 flex items-center justify-between">
          <div className="flex items-center gap-2">
            <div className="w-10 h-10 rounded-xl bg-gradient-to-br from-blue-600 to-blue-800 flex items-center justify-center shadow-lg shadow-blue-500/20">
              <span className="text-white font-bold text-xl">W</span>
            </div>
            <span className="font-bold text-2xl tracking-tight text-slate-900">WADE<span className="text-blue-600">.</span></span>
          </div>
          <div className="hidden md:flex items-center gap-8">
            <Link href="#features" className="text-sm font-medium text-slate-600 hover:text-blue-600 transition-colors">Fonctionnalités</Link>
            <Link href="#solution" className="text-sm font-medium text-slate-600 hover:text-blue-600 transition-colors">La Solution</Link>
          </div>
          <div className="flex items-center gap-4">
            <Link href="/login" className="hidden sm:block text-sm font-medium text-slate-600 hover:text-blue-600 transition-colors">
              Espace Client
            </Link>
            <Link href="/login" className="group flex items-center justify-center gap-2 bg-slate-900 hover:bg-blue-600 text-white px-5 py-2.5 text-sm font-medium rounded-full transition-all duration-300 shadow-md hover:shadow-xl hover:shadow-blue-500/20">
              Commencer
              <ArrowRight className="w-4 h-4 group-hover:translate-x-1 transition-transform" />
            </Link>
          </div>
        </div>
      </nav>

      {/* ─── Hero Section ─── */}
      <main className="flex-1 pt-32 pb-16 lg:pt-48 lg:pb-32 overflow-hidden relative">
        {/* Background Gradients */}
        <div className="absolute top-0 left-1/2 -translate-x-1/2 w-full h-[600px] bg-gradient-to-b from-blue-50/50 to-transparent -z-10" />
        <div className="absolute top-[-20%] left-[-10%] w-[50%] h-[50%] rounded-full bg-blue-400/10 blur-[120px] -z-10" />
        <div className="absolute top-[10%] right-[-5%] w-[40%] h-[40%] rounded-full bg-indigo-400/10 blur-[120px] -z-10" />

        <div className="max-w-7xl mx-auto px-6">
          <div className="flex flex-col lg:flex-row items-center gap-16 lg:gap-8">
            {/* Text Content */}
            <div className="flex-1 text-center lg:text-left z-10">
              <div className="inline-flex items-center gap-2 px-3 py-1.5 rounded-full bg-blue-50 border border-blue-100 text-blue-600 text-xs font-semibold uppercase tracking-wider mb-6">
                <span className="relative flex h-2 w-2">
                  <span className="animate-ping absolute inline-flex h-full w-full rounded-full bg-blue-400 opacity-75"></span>
                  <span className="relative inline-flex rounded-full h-2 w-2 bg-blue-500"></span>
                </span>
                La Nouvelle Ère du Commerce au Sénégal
              </div>
              <h1 className="text-5xl lg:text-7xl font-extrabold text-slate-900 tracking-tight leading-[1.1] mb-6">
                Gérez votre boutique avec <span className="text-transparent bg-clip-text bg-gradient-to-r from-blue-600 to-indigo-600">précision</span>.
              </h1>
              <p className="text-lg lg:text-xl text-slate-600 mb-10 max-w-2xl mx-auto lg:mx-0 leading-relaxed font-light">
                WADE centralise vos ventes, vos stocks et vos analyses dans une plateforme souveraine, rapide et intuitive. Conçu pour les commerçants exigeants.
              </p>
              
              <div className="flex flex-col sm:flex-row items-center gap-4 justify-center lg:justify-start">
                <Link href="/login" className="w-full sm:w-auto flex items-center justify-center gap-2 bg-blue-600 hover:bg-blue-700 text-white px-8 py-4 rounded-full font-semibold transition-all duration-300 shadow-lg shadow-blue-600/30 hover:shadow-blue-600/50 hover:-translate-y-0.5">
                  Accéder à mon espace
                  <ArrowRight className="w-5 h-5" />
                </Link>
                <div className="flex items-center gap-2 text-sm text-slate-500 font-medium px-4 py-2">
                  <ShieldCheck className="w-5 h-5 text-emerald-500" />
                  Sécurisé & Fiable
                </div>
              </div>
            </div>

            {/* Hero Image Presentation */}
            <div className="flex-1 w-full max-w-2xl lg:max-w-none relative perspective-1000">
              <div className="relative rounded-2xl bg-slate-800/5 p-2 ring-1 ring-inset ring-slate-900/10 lg:-m-4 lg:rounded-3xl lg:p-4 shadow-2xl shadow-indigo-500/10 transform rotate-[-2deg] hover:rotate-0 transition-transform duration-700 ease-out">
                <div className="rounded-xl overflow-hidden bg-white ring-1 ring-slate-900/10">
                  {/* Using a placeholder gradient since the generated image path is local to the backend */}
                   <div className="aspect-[4/3] w-full bg-gradient-to-br from-slate-100 to-slate-200 relative overflow-hidden flex items-center justify-center">
                      <div className="absolute inset-0 bg-[url('https://images.unsplash.com/photo-1551288049-bebda4e38f71?q=80&w=2070&auto=format&fit=crop')] bg-cover bg-center opacity-90 mix-blend-overlay"></div>
                      <div className="absolute inset-0 bg-gradient-to-t from-slate-900/40 to-transparent"></div>
                      
                      {/* Floating UI Elements Simulation */}
                      <div className="absolute top-1/4 left-10 w-48 h-24 bg-white/90 backdrop-blur-sm rounded-xl shadow-2xl border border-white/20 p-4 transform -rotate-6 animate-pulse">
                        <div className="h-2 w-1/2 bg-slate-200 rounded mb-3"></div>
                        <div className="h-8 w-full bg-blue-50 rounded flex items-end p-1 gap-1">
                          <div className="w-1/4 h-full bg-blue-400 rounded-sm"></div>
                          <div className="w-1/4 h-3/4 bg-blue-300 rounded-sm"></div>
                          <div className="w-1/4 h-1/2 bg-blue-200 rounded-sm"></div>
                          <div className="w-1/4 h-full bg-blue-500 rounded-sm"></div>
                        </div>
                      </div>

                      <div className="absolute bottom-1/4 right-10 w-56 h-16 bg-white/90 backdrop-blur-sm rounded-xl shadow-2xl border border-white/20 p-4 transform rotate-3 flex items-center gap-3">
                         <div className="w-8 h-8 rounded-full bg-emerald-100 flex items-center justify-center">
                            <ShieldCheck className="w-4 h-4 text-emerald-600" />
                         </div>
                         <div>
                           <div className="h-2 w-20 bg-slate-200 rounded mb-1"></div>
                           <div className="h-3 w-12 bg-slate-800 rounded"></div>
                         </div>
                      </div>
                   </div>
                </div>
              </div>
            </div>
          </div>
        </div>
      </main>

      {/* ─── Features Grid ─── */}
      <section id="features" className="py-24 bg-white">
        <div className="max-w-7xl mx-auto px-6">
          <div className="text-center max-w-3xl mx-auto mb-16">
            <h2 className="text-3xl font-bold text-slate-900 mb-4 tracking-tight">L&apos;arsenal complet pour votre commerce</h2>
            <p className="text-slate-600 text-lg">Des outils pensés pour fluidifier vos opérations quotidiennes et accélérer votre croissance.</p>
          </div>

          <div className="grid md:grid-cols-3 gap-8">
            {[
              {
                icon: Store,
                color: 'text-blue-600',
                bg: 'bg-blue-50',
                title: 'Multi-Boutiques',
                desc: 'Gérez plusieurs points de vente depuis un seul tableau de bord unifié.'
              },
              {
                icon: Package,
                color: 'text-indigo-600',
                bg: 'bg-indigo-50',
                title: 'Stock en Temps Réel',
                desc: 'Suivez votre inventaire à la seconde près et évitez les ruptures automatisées.'
              },
              {
                icon: BarChart3,
                color: 'text-emerald-600',
                bg: 'bg-emerald-50',
                title: 'Analyses Avancées',
                desc: 'Prenez des décisions éclairées grâce à nos rapports de performance clairs.'
              }
            ].map((feature, i) => (
              <div key={i} className="group p-8 rounded-3xl bg-slate-50 border border-slate-100 hover:bg-white hover:shadow-xl hover:shadow-slate-200/50 transition-all duration-300">
                <div className={`w-14 h-14 rounded-2xl ${feature.bg} flex items-center justify-center mb-6 group-hover:-translate-y-1 transition-transform`}>
                  <feature.icon className={`w-7 h-7 ${feature.color}`} />
                </div>
                <h3 className="text-xl font-bold text-slate-900 mb-3">{feature.title}</h3>
                <p className="text-slate-600 leading-relaxed">{feature.desc}</p>
              </div>
            ))}
          </div>
        </div>
      </section>

      {/* ─── CTA Section ─── */}
      <section className="py-24 relative overflow-hidden">
        <div className="absolute inset-0 bg-slate-900">
           <div className="absolute inset-0 bg-[url('https://images.unsplash.com/photo-1604719312566-8912e9227c6a?q=80&w=2000&auto=format&fit=crop')] bg-cover bg-center opacity-10 mix-blend-luminosity"></div>
           <div className="absolute inset-0 bg-gradient-to-t from-slate-900 via-slate-900/80 to-transparent"></div>
        </div>
        
        <div className="max-w-4xl mx-auto px-6 relative z-10 text-center">
          <h2 className="text-4xl md:text-5xl font-bold text-white mb-6 tracking-tight">
            Prêt à transformer votre gestion ?
          </h2>
          <p className="text-xl text-slate-300 mb-10 font-light">
            Rejoignez les commerçants qui utilisent WADE pour piloter leur activité avec sérénité.
          </p>
          <Link href="/login" className="inline-flex items-center gap-2 bg-white text-slate-900 px-8 py-4 rounded-full font-bold text-lg hover:bg-blue-50 hover:text-blue-600 transition-all duration-300 shadow-2xl hover:-translate-y-1">
            Se connecter au Dashboard
            <ArrowRight className="w-5 h-5" />
          </Link>
        </div>
      </section>

      {/* ─── Footer ─── */}
      <footer className="bg-slate-50 border-t border-slate-200 py-12">
        <div className="max-w-7xl mx-auto px-6 flex flex-col md:flex-row items-center justify-between gap-6">
          <div className="flex items-center gap-2">
            <div className="w-8 h-8 rounded-lg bg-slate-900 flex items-center justify-center">
              <span className="text-white font-bold">W</span>
            </div>
            <span className="font-bold text-xl tracking-tight text-slate-900">WADE<span className="text-blue-600">.</span></span>
          </div>
          
          <div className="flex items-center gap-6 text-sm text-slate-500">
            <span className="flex items-center gap-1"><Globe className="w-4 h-4" /> Plateforme Sénégalaise</span>
            <span className="flex items-center gap-1"><Zap className="w-4 h-4" /> Haute Performance</span>
          </div>
          
          <div className="text-sm text-slate-400">
            &copy; {new Date().getFullYear()} WADE SN. Tous droits réservés.
          </div>
        </div>
      </footer>
    </div>
  )
}
