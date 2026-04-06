import { useState } from 'react'
import { Input } from '../ui/Input'
import { Button } from '../ui/Button'
import { PasswordStrengthBar } from '../ui/PasswordStrengthBar'

function generatePassword(length = 20) {
  const chars = 'ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789!@#$%^&*()_+-='
  const array = new Uint32Array(length)
  crypto.getRandomValues(array)
  return Array.from(array, (n) => chars[n % chars.length]).join('')
}

export function EntryForm({ onSubmit, onCancel, loading }) {
  const [form, setForm] = useState({
    title: '',
    username: '',
    password: '',
    url: '',
    notes: '',
  })
  const [errors, setErrors] = useState({})

  const set = (field) => (e) => setForm((f) => ({ ...f, [field]: e.target.value }))

  const validate = () => {
    const errs = {}
    if (!form.title.trim()) errs.title = 'Título é obrigatório'
    if (!form.password) errs.password = 'Senha é obrigatória'
    else if (form.password.length < 8) errs.password = 'Mínimo 8 caracteres'
    return errs
  }

  const handleSubmit = async (e) => {
    e.preventDefault()
    const errs = validate()
    if (Object.keys(errs).length) return setErrors(errs)
    await onSubmit(form)
  }

  const handleGenerate = () => {
    const pwd = generatePassword()
    setForm((f) => ({ ...f, password: pwd }))
    setErrors((e) => ({ ...e, password: undefined }))
  }

  return (
    <form onSubmit={handleSubmit} className="flex flex-col gap-4">
      <Input
        label="Título *"
        placeholder="ex: GitHub, Gmail..."
        value={form.title}
        onChange={set('title')}
        error={errors.title}
        autoFocus
      />
      <Input
        label="Usuário / Email"
        placeholder="usuario@email.com"
        value={form.username}
        onChange={set('username')}
      />
      <div className="flex flex-col gap-1.5">
        <Input
          label="Senha *"
          type="password"
          placeholder="••••••••"
          value={form.password}
          onChange={set('password')}
          error={errors.password}
        />
        <PasswordStrengthBar password={form.password} />
        <button
          type="button"
          onClick={handleGenerate}
          className="text-xs text-indigo-400 hover:text-indigo-300 text-left transition-colors"
        >
          ↻ Gerar senha segura
        </button>
      </div>
      <Input
        label="URL"
        placeholder="https://..."
        value={form.url}
        onChange={set('url')}
      />
      <div className="flex flex-col gap-1.5">
        <label className="text-sm font-medium text-vault-text">Notas</label>
        <textarea
          placeholder="Informações adicionais..."
          value={form.notes}
          onChange={set('notes')}
          rows={3}
          className="w-full bg-vault-bg border border-vault-border rounded-lg px-3 py-2.5 text-sm text-vault-text placeholder:text-vault-muted outline-none focus:border-indigo-500 transition-all duration-200 resize-none"
        />
      </div>
      <div className="flex gap-3 pt-2">
        <Button type="button" variant="secondary" onClick={onCancel} className="flex-1">
          Cancelar
        </Button>
        <Button type="submit" loading={loading} className="flex-1">
          Salvar
        </Button>
      </div>
    </form>
  )
}