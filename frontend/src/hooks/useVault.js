import { useState, useCallback } from 'react'
import { vaultApi } from '../api/client'

export function useVault() {
  const [entries, setEntries] = useState([])
  const [loading, setLoading] = useState(false)
  const [error, setError] = useState(null)

  const fetchEntries = useCallback(async () => {
    setLoading(true)
    setError(null)
    try {
      const res = await vaultApi.list()
      setEntries(res.data)
    } catch (e) {
      setError(e.response?.data?.message || 'Erro ao carregar entradas.')
    } finally {
      setLoading(false)
    }
  }, [])

  const search = useCallback(async (q) => {
    if (!q.trim()) return fetchEntries()
    setLoading(true)
    try {
      const res = await vaultApi.search(q)
      setEntries(res.data)
    } catch (e) {
      setError(e.response?.data?.message || 'Erro na busca.')
    } finally {
      setLoading(false)
    }
  }, [fetchEntries])

  const addEntry = useCallback(async (data) => {
    const res = await vaultApi.add(data)
    setEntries((prev) => [res.data, ...prev])
    return res.data
  }, [])

  const deleteEntry = useCallback(async (id) => {
    await vaultApi.delete(id)
    setEntries((prev) => prev.filter((e) => e.id !== id))
  }, [])

  return { entries, loading, error, fetchEntries, search, addEntry, deleteEntry }
}