import { useState, useEffect, createContext, useContext } from 'react'
import { authApi } from '../api/client'

const AuthContext = createContext(null)

export function AuthProvider({ children }) {
  const [token, setToken] = useState(() => localStorage.getItem('vault_token'))
  const [vaultExists, setVaultExists] = useState(null)
  const [loading, setLoading] = useState(true)

  useEffect(() => {
    authApi.status()
      .then((res) => setVaultExists(res.data.message === 'VAULT_EXISTS'))
      .finally(() => setLoading(false))
  }, [])

  const saveToken = (t) => {
    localStorage.setItem('vault_token', t)
    setToken(t)
  }

  const clearToken = () => {
    localStorage.removeItem('vault_token')
    setToken(null)
  }

  const createVault = async (masterPassword) => {
    const res = await authApi.create(masterPassword)
    saveToken(res.data.token)
    setVaultExists(true)
    return res.data
  }

  const unlock = async (masterPassword) => {
    const res = await authApi.unlock(masterPassword)
    saveToken(res.data.token)
    return res.data
  }

  const lock = async () => {
    await authApi.lock()
    clearToken()
  }

  return (
    <AuthContext.Provider value={{ token, vaultExists, loading, createVault, unlock, lock }}>
      {children}
    </AuthContext.Provider>
  )
}

export const useAuth = () => useContext(AuthContext)