import { ref, computed } from 'vue'
import { getApiError } from '../utils/apiError'

const token = ref(localStorage.getItem('token'))

const isAuthenticated = computed(() => token.value !== null)

const role = computed(() => {
  if (!token.value) return null

  try {
    const payload = JSON.parse(atob(token.value.split('.')[1]))
    return payload.role
  } catch {
    return null
  }
})

const username = computed(() => {
  if (!token.value) return null

  try {
    const payload = JSON.parse(atob(token.value.split('.')[1]))
    return payload.sub
  } catch {
    return null
  }
})

const isAdmin = computed(() => role.value === 'ADMIN')

async function login(username, password) {
  const response = await fetch('http://localhost:8080/auth/login', {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json'
    },
    body: JSON.stringify({ username, password })
  })

  if (!response.ok) {
    throw new Error(await getApiError(response, '/auth/login'))
  }

  const data = await response.json()

  token.value = data.access_token
  localStorage.setItem('token', data.access_token)
}

function logout() {
  token.value = null
  localStorage.removeItem('token')
}

export function useAuth() {
  return {
    token,
    isAuthenticated,
    role,
    isAdmin,
    username,
    login,
    logout
    }
}
