import { useAuth } from '../stores/auth'
import { getApiError } from './apiError'

const API_URL = 'http://localhost:8080'

export async function apiRequest(path, options = {}) {
  const { token } = useAuth()

  const headers = {
    ...options.headers
  }

  if (options.body) {
    headers['Content-Type'] = 'application/json'
  }

  if (token.value) {
    headers.Authorization = `Bearer ${token.value}`
  }

  const response = await fetch(`${API_URL}${path}`, {
    ...options,
    headers
  })

  if (!response.ok) {
    throw new Error(await getApiError(response, path))
  }

  if (response.status === 204) {
    return null
  }

  return response.json()
}
