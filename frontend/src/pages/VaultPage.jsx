import { useState, useEffect, useCallback } from 'react'
import { motion } from 'framer-motion'
import { useAuth } from '../store/authStore'
import { useVault } from '../hooks/useVault'
import { EntryList } from '../components/vault/EntryList'
import { EntryForm } from '../components/vault/EntryForm'
import { Modal } from '../components/ui/Modal'
import { Button } from '../components/ui/Button'

export function VaultPage() {
  const { lock } = useAuth()
  const { entries, loading, error, fetchEntries, search, addEntry, deleteEntry } = useVault()
  const [modalOpen, setModalOpen] = useState(false)
  const [addLoading, setAddLoading] = useState(false)
  const [query, setQuery] = useState('')
  const [lockLoading, setLockLoading] = useState(false)

  useEffect(() => {
    fetchEntries()
  }, [fetchEntries])

  const handleSearch = useCallback((e) => {
    const q = e.target.value
    setQuery(q)
    const timeout = setTimeout(() => search(q), 300)
    return () => clearTimeout(timeout)
  }, [search])

  const handleAdd = async (data) => {
    setAddLoading(true)
    try {
      await addEntry(data)
      setModalOpen(false)
    } catch (e) {
      console.error(e)
    } finally {
      setAddLoading(false)
    }
  }

  const handleLock = async () => {
    setLockLoading(true)
    try {
      await lock()
    } finally {
      setLockLoading(false)
    }
  }

  return (
    <div className="min-h-screen bg-vault-bg">
      {/* TopBar */}
      <header className="sticky top-0 z-40 glass border-b border-vault-border">
        <div className="max-w-7xl mx-auto px-4 h-16 flex items-center gap-4">
          {/* Logo */}
          <div className="flex items-center gap-2.5 flex-shrink-0">
            <div className="w-7 h-7 rounded-lg bg-indigo-600/20 border border-indigo-500/30 flex items-center justify-center">
              <svg width="14" height="14" fill="none" stroke="currentColor" strokeWidth="2" viewBox="0 0 24 24" className="text-indigo-400">
                <rect x="3" y="11" width="18" height="11" rx="2"/>
                <path d="M7 11V7a5 5 0 0110 0v4"/>
              </svg>
            </div>
            <span className="font-semibold text-vault-text">Vault</span>
          </div>

          {/* Search */}
          <div className="flex-1 max-w-md relative">
            <svg
              width="15" height="15" fill="none" stroke="currentColor" strokeWidth="2" viewBox="0 0 24 24"
              className="absolute left-3 top-1/2 -translate-y-1/2 text-vault-muted"
            >
              <circle cx="11" cy="11" r="8"/><line x1="21" y1="21" x2="16.65" y2="16.65"/>
            </svg>
            <input
              type="text"
              placeholder="Buscar senhas..."
              value={query}
              onChange={handleSearch}
              className="w-full bg-vault-bg border border-vault-border rounded-lg pl-9 pr-3 py-2 text-sm text-vault-text placeholder:text-vault-muted outline-none focus:border-indigo-500 transition-colors"
            />
          </div>

          <div className="flex items-center gap-2 ml-auto">
            <span className="text-xs text-vault-muted hidden sm:block">
              {entries.length} {entries.length === 1 ? 'entrada' : 'entradas'}
            </span>
            <Button onClick={() => setModalOpen(true)} className="gap-1.5">
              <svg width="14" height="14" fill="none" stroke="currentColor" strokeWidth="2.5" viewBox="0 0 24 24">
                <line x1="12" y1="5" x2="12" y2="19"/><line x1="5" y1="12" x2="19" y2="12"/>
              </svg>
              Nova senha
            </Button>
            <Button variant="ghost" loading={lockLoading} onClick={handleLock} title="Bloquear vault">
              <svg width="15" height="15" fill="none" stroke="currentColor" strokeWidth="2" viewBox="0 0 24 24">
                <rect x="3" y="11" width="18" height="11" rx="2"/>
                <path d="M7 11V7a5 5 0 0110 0v4"/>
              </svg>
            </Button>
          </div>
        </div>
      </header>

      {/* Content */}
      <main className="max-w-7xl mx-auto px-4 py-8">
        {error && (
          <motion.div
            initial={{ opacity: 0 }}
            animate={{ opacity: 1 }}
            className="mb-6 p-3 bg-red-500/10 border border-red-500/30 rounded-lg text-sm text-red-400"
          >
            {error}
          </motion.div>
        )}
        <EntryList
          entries={entries}
          loading={loading}
          onDelete={deleteEntry}
          onAdd={() => setModalOpen(true)}
        />
      </main>

      {/* Modal */}
      <Modal open={modalOpen} onClose={() => setModalOpen(false)} title="Nova senha">
        <EntryForm
          onSubmit={handleAdd}
          onCancel={() => setModalOpen(false)}
          loading={addLoading}
        />
      </Modal>
    </div>
  )
}