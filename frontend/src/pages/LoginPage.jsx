import { useState, useEffect } from 'react'
import { motion, AnimatePresence } from 'framer-motion'
import { useAuth } from '../store/authStore'
import { PasswordStrengthBar } from '../components/ui/PasswordStrengthBar'

function TerminalInput({ label, id, type = 'text', placeholder, value, onChange, autoFocus }) {
  const [show, setShow] = useState(false)
  const isPassword = type === 'password'

  return (
    <div className="flex flex-col gap-1.5">
      <label htmlFor={id} className="text-xs text-terminal-muted uppercase tracking-widest">
        <span className="text-terminal-green">▸</span> {label}
      </label>
      <div className="relative">
        <input
          id={id}
          type={isPassword && !show ? 'password' : 'text'}
          placeholder={placeholder}
          value={value}
          onChange={onChange}
          autoFocus={autoFocus}
          className="terminal-input pr-10"
        />
        {isPassword && (
          <button
            type="button"
            onClick={() => setShow(s => !s)}
            className="absolute right-3 top-1/2 -translate-y-1/2 text-terminal-muted hover:text-terminal-green transition-colors text-xs"
          >
            {show ? '[HIDE]' : '[SHOW]'}
          </button>
        )}
      </div>
    </div>
  )
}

function GlitchTitle({ text }) {
  return (
    <h1
      className="text-5xl font-bold text-terminal-green glow-text tracking-widest uppercase"
      style={{ animation: 'glitch 3s infinite' }}
    >
      {text}
    </h1>
  )
}

function TypewriterText({ text, delay = 0 }) {
  const [displayed, setDisplayed] = useState('')

  useEffect(() => {
    let i = 0
    const timer = setTimeout(() => {
      const interval = setInterval(() => {
        setDisplayed(text.slice(0, i + 1))
        i++
        if (i >= text.length) clearInterval(interval)
      }, 45)
      return () => clearInterval(interval)
    }, delay)
    return () => clearTimeout(timer)
  }, [text, delay])

  return (
    <span>
      {displayed}
      <span className="animate-blink">█</span>
    </span>
  )
}

export function LoginPage() {
  const { vaultExists, createVault, unlock } = useAuth()
  const [password, setPassword] = useState('')
  const [confirm, setConfirm] = useState('')
  const [error, setError] = useState('')
  const [loading, setLoading] = useState(false)
  const [logs, setLogs] = useState([])

  const isCreate = !vaultExists

const addLog = (msg, type = 'info') => {
  const time = new Date().toLocaleTimeString('pt-BR', { hour12: false })
  setLogs(prev => [...prev.slice(-4), { msg, type, id: Date.now(), time }])
}

const handleSubmit = async (e) => {
  e.preventDefault()
  setError('')
  setLogs([])

  if (isCreate && password !== confirm) {
    setError('PASSWORDS DO NOT MATCH')
    addLog('ERROR: password mismatch detected', 'error')
    return
  }
  if (isCreate && password.length < 12) {
    setError('MINIMUM 12 CHARACTERS REQUIRED')
    addLog('ERROR: password too short', 'error')
    return
  }

  setLoading(true)

  try {
    if (isCreate) {
      addLog('Generating encryption keys...', 'info')
      await new Promise(r => setTimeout(r, 400))
      addLog('Deriving master key hash...', 'info')
      await new Promise(r => setTimeout(r, 300))
      await createVault(password)
      addLog('Vault initialized successfully.', 'success')
    } else {
      addLog('Verifying master key...', 'info')
      await new Promise(r => setTimeout(r, 400))
      await unlock(password)
      addLog('Access granted. Welcome back.', 'success')
      await new Promise(r => setTimeout(r, 500))
    }
  } catch (err) {
    const msg = err.response?.data?.message || 'Authentication failed'
    setError(msg.toUpperCase())
    addLog(`ERROR: ${msg}`, 'error')
  } finally {
    setLoading(false)
  }
}

  return (
    <div className="min-h-screen bg-terminal-bg flex items-center justify-center p-6">
      {/* Grid de fundo */}
      <div
        className="absolute inset-0 opacity-5"
        style={{
          backgroundImage: `
            linear-gradient(rgba(0,255,65,0.5) 1px, transparent 1px),
            linear-gradient(90deg, rgba(0,255,65,0.5) 1px, transparent 1px)
          `,
          backgroundSize: '40px 40px'
        }}
      />

      <div className="relative w-full max-w-lg">
        {/* Header do terminal */}
        <div className="terminal-card mb-0 rounded-t-lg">
          <div className="flex items-center gap-2 px-4 py-2.5 border-b border-terminal-border">
            <div className="w-3 h-3 rounded-full bg-red-500 opacity-80" />
            <div className="w-3 h-3 rounded-full bg-yellow-500 opacity-80" />
            <div className="w-3 h-3 rounded-full bg-terminal-green opacity-80" />
            <span className="ml-2 text-xs text-terminal-muted tracking-widest">
              vault@localhost:~$ ./auth.sh
            </span>
          </div>

          {/* Área de logs */}
          <div className="px-4 py-3 min-h-16 font-mono text-xs">
            <p className="text-terminal-muted">
              <span className="text-terminal-green">$</span> Vault Security System v2.0.1
            </p>
            <AnimatePresence>
                {logs.map((log) => (
                <motion.p
                    key={log.id}
                    initial={{ opacity: 0, x: -10 }}
                    animate={{ opacity: 1, x: 0 }}
                    className={
                    log.type === 'error' ? 'text-terminal-red' :
                    log.type === 'success' ? 'text-terminal-green glow-text' :
                    'text-terminal-muted'
                    }
                >
                    <span className="text-terminal-muted mr-1">[{log.time}]</span>
                    {log.msg}
                </motion.p>
                ))}
            </AnimatePresence>
          </div>
        </div>

        {/* Card principal */}
        <motion.div
          initial={{ opacity: 0 }}
          animate={{ opacity: 1 }}
          className="terminal-card rounded-b-lg border-t-0 p-8"
        >
          {/* Título */}
          <div className="text-center mb-8">
            <div className="inline-flex items-center justify-center w-16 h-16 border border-terminal-green glow-border rounded mb-4">
              <svg width="28" height="28" fill="none" stroke="#00ff41" strokeWidth="1.5" viewBox="0 0 24 24">
                <rect x="3" y="11" width="18" height="11" rx="1"/>
                <path d="M7 11V7a5 5 0 0110 0v4"/>
              </svg>
            </div>
            <GlitchTitle text="VAULT" />
            <p className="text-terminal-muted text-xs mt-2 tracking-widest uppercase">
              <TypewriterText
                text={isCreate ? '// initialize new vault' : '// authenticate to continue'}
                delay={300}
              />
            </p>
          </div>

          {/* Formulário */}
          <form onSubmit={handleSubmit} className="flex flex-col gap-5">
            <TerminalInput
              id="password"
              label="master_password"
              type="password"
              placeholder="enter master key..."
              value={password}
              onChange={(e) => setPassword(e.target.value)}
              autoFocus
            />

            {isCreate && (
              <>
                <PasswordStrengthBar password={password} />
                <TerminalInput
                  id="confirm"
                  label="confirm_password"
                  type="password"
                  placeholder="confirm master key..."
                  value={confirm}
                  onChange={(e) => setConfirm(e.target.value)}
                />
              </>
            )}

            <AnimatePresence>
              {error && (
                <motion.div
                  initial={{ opacity: 0, y: -5 }}
                  animate={{ opacity: 1, y: 0 }}
                  exit={{ opacity: 0 }}
                  className="border border-terminal-red bg-red-950/20 px-4 py-2.5 text-terminal-red text-xs"
                >
                  <span className="mr-2">✗</span>{error}
                </motion.div>
              )}
            </AnimatePresence>

            <button
              type="submit"
              disabled={loading}
              className="
                relative w-full py-3 text-sm font-bold uppercase tracking-widest
                border border-terminal-green text-terminal-green
                hover:bg-terminal-green hover:text-terminal-bg
                disabled:opacity-40 disabled:cursor-not-allowed
                transition-all duration-200
                focus:outline-none focus:shadow-green-glow
              "
              style={!loading ? { boxShadow: '0 0 15px rgba(0,255,65,0.2)' } : {}}
            >
              {loading ? (
                <span className="flex items-center justify-center gap-2">
                  <span className="animate-blink">█</span>
                  PROCESSING...
                </span>
              ) : (
                isCreate ? '[ INITIALIZE VAULT ]' : '[ DECRYPT & ENTER ]'
              )}
            </button>
          </form>

          {/* Warning */}
          <div className="mt-6 border-t border-terminal-border pt-4">
            <p className="text-xs text-terminal-muted text-center">
              <span className="text-terminal-yellow">⚠</span>
              {isCreate
                ? ' master password cannot be recovered — store it safely'
                : ' unauthorized access will be logged and reported'
              }
            </p>
          </div>
        </motion.div>

        {/* Footer */}
        <p className="text-center text-terminal-muted text-xs mt-4 tracking-widest opacity-50">
          ENCRYPTED · LOCAL · SECURE
        </p>
      </div>
    </div>
  )
}