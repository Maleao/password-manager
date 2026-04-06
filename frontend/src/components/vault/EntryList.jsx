import { AnimatePresence } from 'framer-motion'
import { EntryCard } from './EntryCard'
import { EmptyState } from './EmptyState'

export function EntryList({ entries, loading, onDelete, onAdd }) {
  if (loading) {
    return (
      <div className="grid grid-cols-1 md:grid-cols-2 xl:grid-cols-3 gap-4">
        {Array.from({ length: 6 }).map((_, i) => (
          <div key={i} className="glass rounded-xl p-4 h-44 animate-pulse">
            <div className="flex items-center gap-3 mb-4">
              <div className="w-9 h-9 rounded-lg bg-vault-border" />
              <div className="flex flex-col gap-2 flex-1">
                <div className="h-3 bg-vault-border rounded w-1/2" />
                <div className="h-2.5 bg-vault-border rounded w-1/3" />
              </div>
            </div>
            <div className="flex flex-col gap-2">
              <div className="h-10 bg-vault-border rounded-lg" />
              <div className="h-10 bg-vault-border rounded-lg" />
            </div>
          </div>
        ))}
      </div>
    )
  }

  if (entries.length === 0) {
    return <EmptyState onAdd={onAdd} />
  }

  return (
    <div className="grid grid-cols-1 md:grid-cols-2 xl:grid-cols-3 gap-4">
      <AnimatePresence mode="popLayout">
        {entries.map((entry) => (
          <EntryCard key={entry.id} entry={entry} onDelete={onDelete} />
        ))}
      </AnimatePresence>
    </div>
  )
}