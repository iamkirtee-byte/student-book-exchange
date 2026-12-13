import { createContext, useContext, useEffect, useMemo, useState } from 'react'
import { api } from './api'

const AuthContext = createContext(null)

export function AuthProvider({ children }) {
  const [user, setUser] = useState(() => {
    try { return JSON.parse(localStorage.getItem('margin-user') || 'null') }
    catch { return null }
  })
  const [ready, setReady] = useState(() => !localStorage.getItem('margin-token'))

  useEffect(() => {
    if (!localStorage.getItem('margin-token')) return
    api.get('/auth/me').then(({ data }) => {
      const activeUser = { id: data.userId, name: data.name, email: data.email, role: data.role }
      localStorage.setItem('margin-user', JSON.stringify(activeUser))
      setUser(activeUser)
    }).catch(() => {
      localStorage.removeItem('margin-token')
      localStorage.removeItem('margin-user')
      setUser(null)
    }).finally(() => setReady(true))
  }, [])

  async function authenticate(path, payload) {
    const { data } = await api.post(`/auth/${path}`, payload)
    localStorage.setItem('margin-token', data.token)
    const nextUser = { id: data.userId, name: data.name, email: data.email, role: data.role }
    localStorage.setItem('margin-user', JSON.stringify(nextUser))
    setUser(nextUser)
    return nextUser
  }

  function logout() {
    localStorage.removeItem('margin-token')
    localStorage.removeItem('margin-user')
    setUser(null)
  }

  const value = useMemo(() => ({ user, ready, login: (body) => authenticate('login', body),
    register: (body) => authenticate('register', body), logout }), [user, ready])

  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>
}

export function useAuth() {
  const context = useContext(AuthContext)
  if (!context) throw new Error('useAuth must be used within AuthProvider')
  return context
}
