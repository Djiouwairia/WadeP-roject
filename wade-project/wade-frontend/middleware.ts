import { NextRequest, NextResponse } from 'next/server'

const PUBLIC_PATHS = ['/login', '/forgot-password', '/reset-password', '/']

export function middleware(request: NextRequest) {
  const { pathname } = request.nextUrl
  const token = request.cookies.get('wade_access_token')?.value
  const userRole = request.cookies.get('wade_user_role')?.value

  // Autoriser les chemins publics
  if (PUBLIC_PATHS.some(p => pathname === p || pathname.startsWith(p) && p !== '/')) {
    // Si déjà connecté et qu'on accède à login ou à la racine, rediriger vers le bon dashboard
    if (token && userRole && (pathname === '/login' || pathname === '/')) {
      return NextResponse.redirect(new URL(getDashboardUrl(userRole), request.url))
    }
    return NextResponse.next()
  }

  // Pas de token → redirection login
  if (!token) {
    const loginUrl = new URL('/login', request.url)
    loginUrl.searchParams.set('redirect', pathname)
    return NextResponse.redirect(loginUrl)
  }

  // Vérification des permissions par chemin
  if (pathname.startsWith('/admin') && userRole !== 'ADMIN') {
    return NextResponse.redirect(new URL('/unauthorized', request.url))
  }

  if (pathname.startsWith('/owner') && !['ADMIN', 'OWNER'].includes(userRole || '')) {
    return NextResponse.redirect(new URL('/unauthorized', request.url))
  }

  if (pathname.startsWith('/manager') && !['ADMIN', 'OWNER', 'MANAGER'].includes(userRole || '')) {
    return NextResponse.redirect(new URL('/unauthorized', request.url))
  }

  return NextResponse.next()
}

function getDashboardUrl(role: string): string {
  switch (role) {
    case 'ADMIN': return '/admin/dashboard'
    case 'OWNER': return '/owner/dashboard'
    case 'MANAGER': return '/manager/pos'
    default: return '/login'
  }
}

export const config = {
  matcher: ['/((?!api|_next/static|_next/image|favicon.ico|public).*)']
}
