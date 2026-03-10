import { create } from 'zustand'
import { persist } from 'zustand/middleware'
import Cookies from 'js-cookie'
import { User, AuthResponse } from '@/types'
import api from '@/lib/axios'

interface AuthState {
  user: User | null
  isAuthenticated: boolean
  isLoading: boolean

  login: (email: string, password: string) => Promise<AuthResponse>
  logout: () => Promise<void>
  setUser: (user: User) => void
  checkAuth: () => Promise<void>
}

export const useAuthStore = create<AuthState>()(
  persist(
    (set, get) => ({
      user: null,
      isAuthenticated: false,
      isLoading: false,

      login: async (email: string, password: string) => {
        set({ isLoading: true })
        try {
          const response = await api.post('/api/auth/login', { email, password })
          const data: AuthResponse = response.data.data

          // Stocker les tokens en cookie
          Cookies.set('wade_access_token', data.accessToken, {
            expires: 1 / 96, // 15 minutes
            secure: process.env.NODE_ENV === 'production',
            sameSite: 'strict'
          })
          Cookies.set('wade_refresh_token', data.refreshToken, {
            expires: 7,
            secure: process.env.NODE_ENV === 'production',
            sameSite: 'strict'
          })
          Cookies.set('wade_user_role', data.user.role, {
            expires: 7,
            secure: process.env.NODE_ENV === 'production',
          })

          set({ user: data.user, isAuthenticated: true, isLoading: false })
          return data
        } catch (error) {
          set({ isLoading: false })
          throw error
        }
      },

      logout: async () => {
        try {
          const refreshToken = Cookies.get('wade_refresh_token')
          if (refreshToken) {
            await api.post('/api/auth/logout', { refreshToken })
          }
        } finally {
          Cookies.remove('wade_access_token')
          Cookies.remove('wade_refresh_token')
          Cookies.remove('wade_user_role')
          set({ user: null, isAuthenticated: false })
          window.location.href = '/login'
        }
      },

      setUser: (user: User) => set({ user }),

      checkAuth: async () => {
        const token = Cookies.get('wade_access_token')
        if (!token) {
          set({ user: null, isAuthenticated: false })
          return
        }
        try {
          const response = await api.get('/api/auth/me')
          set({ user: response.data.data, isAuthenticated: true })
        } catch {
          set({ user: null, isAuthenticated: false })
        }
      },
    }),
    {
      name: 'wade-auth',
      partialize: (state) => ({ user: state.user, isAuthenticated: state.isAuthenticated })
    }
  )
)
