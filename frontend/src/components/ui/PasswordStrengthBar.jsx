const levels = [
  { label: 'VERY_WEAK', color: 'bg-red-500' },
  { label: 'WEAK', color: 'bg-orange-500' },
  { label: 'MODERATE', color: 'bg-yellow-500' },
  { label: 'STRONG', color: 'bg-terminal-green' },
  { label: 'VERY_STRONG', color: 'bg-terminal-green' },
]

function getScore(password) {
  if (!password) return -1
  let score = 0
  if (password.length >= 8) score++
  if (password.length >= 12) score++
  if (/[A-Z]/.test(password) && /[a-z]/.test(password)) score++
  if (/[0-9]/.test(password)) score++
  if (/[^A-Za-z0-9]/.test(password)) score++
  return Math.min(score, 4)
}

export function PasswordStrengthBar({ password }) {
  const score = getScore(password)
  if (score < 0) return null
  const level = levels[score]

  return (
    <div className="flex flex-col gap-1.5">
      <div className="flex gap-1">
        {levels.map((l, i) => (
          <div
            key={i}
            className={`h-0.5 flex-1 transition-all duration-300 ${i <= score ? level.color : 'bg-terminal-border'}`}
            style={i <= score && score >= 3 ? { boxShadow: '0 0 6px rgba(0,255,65,0.6)' } : {}}
          />
        ))}
      </div>
      <span className="text-xs text-terminal-muted tracking-widest">
        STRENGTH: <span className={score >= 3 ? 'text-terminal-green' : score >= 2 ? 'text-yellow-500' : 'text-red-500'}>
          {level.label}
        </span>
      </span>
    </div>
  )
}