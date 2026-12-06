import axios from 'axios'
import { createContext, useContext } from 'react'

export const api = axios.create({
  baseURL: import.meta.env.VITE_API_URL ?? '/api',
  withCredentials: true,
})

let accessToken: string | null = null
let refreshing: Promise<string | null> | null = null

export function setAccessToken(token: string | null) {
  accessToken = token
}

export function clearAccessToken() {
  accessToken = null
}

api.interceptors.request.use(config => {
  if (accessToken) config.headers.Authorization = `Bearer ${accessToken}`
  return config
})

api.interceptors.response.use(undefined, async error => {
  const request = error.config
  if (error.response?.status !== 401 || !request || request._retry ||
      request.url?.includes('/auth/')) throw error
  request._retry = true
  refreshing ??= axios.post(`${api.defaults.baseURL}/auth/refresh`, {}, { withCredentials: true })
    .then(({ data }) => {
      setAccessToken(data.accessToken as string)
      return accessToken
    })
    .catch(() => {
      clearAccessToken()
      window.dispatchEvent(new CustomEvent('receipt-journal:session-expired'))
      return null
    })
    .finally(() => { refreshing = null })
  const token = await refreshing
  if (!token) throw error
  request.headers.Authorization = `Bearer ${token}`
  return api(request)
})

export type User = { id: string, name: string, email: string }
export type Account = { id: string, name: string, type: string, currency: string, balance: number, creditLimit?: number }
export type Category = { id: string, name: string, type: 'INCOME' | 'EXPENSE', color?: string }
export type Transaction = { id: string, title: string, type: string, amount: number, currency: string, occurredAt: string, categoryName?: string, accountName?: string, merchantName?: string }
export type Budget = { id: string, name: string, amount: number, spent: number, period: string }
export type Goal = { id: string, name: string, targetAmount: number, savedAmount: number, completed: boolean, targetDate?: string }

export type AuthContextValue = {
  user: User | null
  loading: boolean
  signIn: (email: string, password: string) => Promise<void>
  signUp: (name: string, email: string, password: string) => Promise<void>
  signOut: () => Promise<void>
  updateUser: (user: User) => void
}

export const AuthContext = createContext<AuthContextValue | null>(null)

export function useAuth() {
  const value = useContext(AuthContext)
  if (!value) throw new Error('useAuth must be used inside AuthProvider')
  return value
}
