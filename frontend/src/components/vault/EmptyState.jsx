export function EmptyState({ onAdd }) {
  return (
    <div className="flex flex-col items-center justify-center h-full gap-6 text-center py-20">
      <div className="w-20 h-20 rounded-2xl bg-indigo-600/10 border border-indigo-500/20 flex items-center justify-center">
        <svg width="36" height="36" fill="none" stroke="currentColor" strokeWidth="1.5" viewBox="0 0 24 24" className="text-indigo-400">
          <rect x="3" y="11" width="18" height="11" rx="2" ry="2"/>
          <path d="M7 11V7a5 5 0 0110 0v4"/>
        </svg>
      </div>
      <div>
        <h3 className="text-lg font-semibold text-vault-text mb-1">Vault vazio</h3>
        <p className="text-sm text-vault-muted max-w-xs">
          Nenhuma senha salva ainda. Adicione sua primeira entrada para começar.
        </p>
      </div>
      <button
        onClick={onAdd}
        className="inline-flex items-center gap-2 px-5 py-2.5 bg-indigo-600 hover:bg-indigo-500 text-white rounded-lg text-sm font-medium transition-colors shadow-lg shadow-indigo-500/20"
      >
        <svg width="16" height="16" fill="none" stroke="currentColor" strokeWidth="2.5" viewBox="0 0 24 24">
          <line x1="12" y1="5" x2="12" y2="19"/>
          <line x1="5" y1="12" x2="19" y2="12"/>
        </svg>
        Adicionar senha
      </button>
    </div>
  )
}