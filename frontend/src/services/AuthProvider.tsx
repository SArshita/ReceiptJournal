import { useCallback, useEffect, useMemo, useState, type ReactNode } from 'react'
import axios from 'axios'
import { api, AuthContext, clearAccessToken, setAccessToken, type User } from './api'

type AuthResponse = { accessToken: string, user: User }

export function AuthProvider({ children }: { children: ReactNode }) {
  const [user, setUser] = useState<User | null>(null)
  const [loading, setLoading] = useState(true)

  const signIn = useCallback(async (email: string, password: string) => {
    const { data } = await api.post<AuthResponse>('/auth/login', { email, password })
    setAccessToken(data.accessToken)
    setUser(data.user)
  }, [])

  const signUp = useCallback(async (name: string, email: string, password: string) => {
    const { data } = await api.post<AuthResponse>('/auth/register', { name, email, password })
    setAccessToken(data.accessToken)
    setUser(data.user)
  }, [])

  const signOut = useCallback(async () => {
    try { await api.post('/auth/logout') } finally {
      clearAccessToken()
      setUser(null)
    }
  }, [])

  useEffect(() => {
    let active = true
    function expired() { if (active) setUser(null) }
    window.addEventListener('receipt-journal:session-expired', expired)
    axios.post<AuthResponse>(`${api.defaults.baseURL}/auth/refresh`, {}, { withCredentials: true })
      .then(({ data }) => {
        if (active) {
          setAccessToken(data.accessToken)
          setUser(data.user)
        }
      })
      .catch(() => { clearAccessToken() })
      .finally(() => { if (active) setLoading(false) })
    return () => {
      active = false
      window.removeEventListener('receipt-journal:session-expired', expired)
    }
  }, [])

  const value = useMemo(() => ({
    user, loading, signIn, signUp, signOut, updateUser: setUser,
  }), [user, loading, signIn, signUp, signOut])
  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>
}
