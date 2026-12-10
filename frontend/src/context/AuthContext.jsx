import { createContext, useContext, useMemo, useState } from 'react'
import api from '../services/api'

const AuthContext = createContext(null)

export function AuthProvider({ children }) {
  const [user, setUser] = useState(() => {
    const saved = localStorage.getItem('skillmatch_user')
    return saved ? JSON.parse(saved) : null
  })

  const login = async (payload) => {
    const { data } = await api.post('/auth/login', payload)
    localStorage.setItem('skillmatch_token', data.accessToken)
    localStorage.setItem('skillmatch_user', JSON.stringify(data.user))
    setUser(data.user)
    return data
  }

  const register = async (payload) => {
    const { data } = await api.post('/auth/register', payload)
    localStorage.setItem('skillmatch_token', data.accessToken)
    localStorage.setItem('skillmatch_user', JSON.stringify(data.user))
    setUser(data.user)
    return data
  }

  const logout = () => {
    localStorage.removeItem('skillmatch_token')
    localStorage.removeItem('skillmatch_user')
    setUser(null)
  }

  const value = useMemo(() => ({ user, setUser, login, register, logout }), [user])
  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>
}

export const useAuth = () => useContext(AuthContext)
