import { useState } from 'react'
import { motion } from 'framer-motion'
import { Button } from '../ui/Button'

function getFavicon(url) {
  try {
    const normalized = normalizeUrl(url)
    const domain = new URL(normalized).hostname
    return `https://www.google.com/s2/favicons?domain=${domain}&sz=32`
  } catch {
    return null
  }
}

function normalizeUrl(url) {
  if (!url) return null
  if (url.startsWith('http://') || url.startsWith('https://')) return url
  return `https://${url}`
}

function getInitials(title) {
  return title.slice(0, 2).toUpperCase()
}

export function EntryCard({ entry, onDelete }) {
  const [copied, setCopied] = useState(null)
  const [showPassword, setShowPassword] = useState(false)
  const [confirmDelete, setConfirmDelete] = useState(false)

  const copy = async (text, field) => {
    await navigator.clipboard.writeText(text)
    setCopied(field)
    setTimeout(() => setCopied(null), 2000)
  }

  const favicon = entry.url ? getFavicon(entry.url) : null

  return (
    <motion.div
      layout
      initial={{ opacity: 0, y: 10 }}
      animate={{ opacity: 1, y: 0 }}
      exit={{ opacity: 0, scale: 0.95 }}
      className="glass rounded-xl p-4 flex flex-col gap-3 hover:border-indigo-500/30 transition-all duration-200"
    >
      {/* Header */}
      <div className="flex items-center gap-3">
        <div className="w-9 h-9 rounded-lg bg-indigo-600/20 border border-indigo-500/20 flex items-center justify-center flex-shrink-0 overflow-hidden">
          {favicon ? (
            <img src={favicon} alt="" className="w-5 h-5" onError={(e) => { e.target.style.display = 'none' }} />
          ) : (
            <span className="text-xs font-bold text-indigo-400">{getInitials(entry.title)}</span>
          )}
        </div>
        <div className="flex-1 min-w-0">
          <p className="font-medium text-vault-text truncate">{entry.title}</p>
          {entry.username && (
            <p className="text-xs text-vault-muted truncate">{entry.username}</p>
          )}
        </div>
        {entry.url && (
        <a
            href={normalizeUrl(entry.url)}
            target="_blank"
            rel="noopener noreferrer"
            className="text-vault-muted hover:text-indigo-400 transition-colors flex-shrink-0"
            title="Abrir URL"
        >
            <svg width="14" height="14" fill="none" stroke="currentColor" strokeWidth="2" viewBox="0 0 24 24">
            <path d="M18 13v6a2 2 0 01-2 2H5a2 2 0 01-2-2V8a2 2 0 012-2h6" />
            <polyline points="15 3 21 3 21 9" />
            <line x1="10" y1="14" x2="21" y2="3" />
            </svg>
        </a>
        )}
      </div>

      {/* Campos copiáveis */}
      <div className="flex flex-col gap-2">
        {entry.username && (
          <CopyRow
            label="Usuário"
            value={entry.username}
            copied={copied === 'username'}
            onCopy={() => copy(entry.username, 'username')}
          />
        )}
        <div className="flex items-center justify-between bg-vault-bg rounded-lg px-3 py-2">
          <div className="flex flex-col gap-0.5 flex-1 min-w-0">
            <span className="text-xs text-vault-muted">Senha</span>
            <span className="text-sm text-vault-text font-mono truncate">
              {showPassword ? entry.password : '••••••••••••'}
            </span>
          </div>
          <div className="flex items-center gap-1 flex-shrink-0">
            <button
              onClick={() => setShowPassword((s) => !s)}
              className="p-1.5 text-vault-muted hover:text-vault-text transition-colors rounded"
              title={showPassword ? 'Ocultar' : 'Mostrar'}
            >
              <svg width="14" height="14" fill="none" stroke="currentColor" strokeWidth="2" viewBox="0 0 24 24">
                {showPassword
                  ? <><path d="M17.94 17.94A10.07 10.07 0 0112 20c-7 0-11-8-11-8a18.45 18.45 0 015.06-5.94" /><path d="M9.9 4.24A9.12 9.12 0 0112 4c7 0 11 8 11 8a18.5 18.5 0 01-2.16 3.19" /><line x1="1" y1="1" x2="23" y2="23" /></>
                  : <><path d="M1 12s4-8 11-8 11 8 11 8-4 8-11 8-11-8-11-8z" /><circle cx="12" cy="12" r="3" /></>
                }
              </svg>
            </button>
            <button
              onClick={() => copy(entry.password, 'password')}
              className="p-1.5 text-vault-muted hover:text-indigo-400 transition-colors rounded"
              title="Copiar senha"
            >
              {copied === 'password'
                ? <svg width="14" height="14" fill="none" stroke="currentColor" strokeWidth="2.5" viewBox="0 0 24 24"><polyline points="20 6 9 17 4 12" /></svg>
                : <svg width="14" height="14" fill="none" stroke="currentColor" strokeWidth="2" viewBox="0 0 24 24"><rect x="9" y="9" width="13

" height="13" rx="2"/><path d="M5 15H4a2 2 0 01-2-2V4a2 2 0 012-2h9a2 2 0 012 2v1"/></svg>
              }
            </button>
          </div>
        </div>
        {entry.notes && (
          <div className="bg-vault-bg rounded-lg px-3 py-2">
            <span className="text-xs text-vault-muted block mb-0.5">Notas</span>
            <span className="text-sm text-vault-text">{entry.notes}</span>
          </div>
        )}
      </div>

      {/* Footer */}
      <div className="flex items-center justify-between pt-1 border-t border-vault-border">
        <span className="text-xs text-vault-muted">
          {new Date(entry.createdAt).toLocaleDateString('pt-BR')}
        </span>
        {confirmDelete ? (
          <div className="flex items-center gap-2">
            <span className="text-xs text-vault-muted">Confirmar?</span>
            <button
              onClick={() => setConfirmDelete(false)}
              className="text-xs text-vault-muted hover:text-vault-text transition-colors"
            >
              Não
            </button>
            <button
              onClick={() => onDelete(entry.id)}
              className="text-xs text-red-400 hover:text-red-300 transition-colors font-medium"
            >
              Sim, deletar
            </button>
          </div>
        ) : (
          <button
            onClick={() => setConfirmDelete(true)}
            className="text-xs text-vault-muted hover:text-red-400 transition-colors"
          >
            Deletar
          </button>
        )}
      </div>
    </motion.div>
  )
}

function CopyRow({ label, value, copied, onCopy }) {
  return (
    <div className="flex items-center justify-between bg-vault-bg rounded-lg px-3 py-2">
      <div className="flex flex-col gap-0.5 flex-1 min-w-0">
        <span className="text-xs text-vault-muted">{label}</span>
        <span className="text-sm text-vault-text truncate">{value}</span>
      </div>
      <button
        onClick={onCopy}
        className="p-1.5 text-vault-muted hover:text-indigo-400 transition-colors rounded flex-shrink-0"
        title={`Copiar ${label.toLowerCase()}`}
      >
        {copied
          ? <svg width="14" height="14" fill="none" stroke="currentColor" strokeWidth="2.5" viewBox="0 0 24 24"><polyline points="20 6 9 17 4 12" /></svg>
          : <svg width="14" height="14" fill="none" stroke="currentColor" strokeWidth="2" viewBox="0 0 24 24"><rect x="9" y="9" width="13" height="13" rx="2"/><path d="M5 15H4a2 2 0 01-2-2V4a2 2 0 012-2h9a2 2 0 012 2v1"/></svg>
        }
      </button>
    </div>
  )
}