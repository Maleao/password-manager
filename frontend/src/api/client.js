import axios from 'axios'

const api = axios.create({
  baseURL: 'http://localhost:8080/api',
  headers: { 'Content-Type': 'application/json' },
})

// Injeta o token em toda requisição automaticamente
api.interceptors.request.use((config) => {
  const token = localStorage.getItem('vault_token')
  if (token) {
    config.headers.Authorization = `Bearer ${token}`
  }
  return config
})

// Se receber 401, limpa o token e recarrega
api.interceptors.response.use(
  (response) => response,
  (error) => {
    if (error.response?.status === 401) {
      localStorage.removeItem('vault_token')
      window.location.href = '/'
    }
    return Promise.reject(error)
  }
)

export const authApi = {
  status: () => api.get('/auth/status'),
  create: (masterPassword) => api.post('/auth/create', { masterPassword }),
  unlock: (masterPassword) => api.post('/auth/unlock', { masterPassword }),
  lock: () => api.post('/auth/lock'),
}

export const vaultApi = {
  list: () => api.get('/vault/entries'),
  search: (q) => api.get('/vault/entries/search', { params: { q } }),
  add: (entry) => api.post('/vault/entries', entry),
  delete: (id) => api.delete(`/vault/entries/${id}`),
}