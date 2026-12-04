<script setup>
import { ref } from 'vue'
import { useRouter, RouterLink } from 'vue-router'
import { getApiError } from '../utils/apiError'

const router = useRouter()

const username = ref('')
const password = ref('')
const confirmPassword = ref('')
const error = ref(null)
const loading = ref(false)

async function handleRegister() {
  error.value = null

  if (password.value !== confirmPassword.value) {
    error.value = 'Пароли не совпадают'
    return
  }

  loading.value = true

  try {
    const response = await fetch('http://localhost:8080/auth/register', {
      method: 'POST',
      headers: {
        'Content-Type': 'application/json'
      },
      body: JSON.stringify({
        username: username.value,
        password: password.value
      })
    })

    if (!response.ok) {
        throw new Error(await getApiError(response))
    }

    router.push('/login')
  } catch (err) {
    error.value = err.message
  } finally {
    loading.value = false
  }
}
</script>

<template>
  <main class="auth-page">
    <div class="auth-decoration decoration-one"></div>
    <div class="auth-decoration decoration-two"></div>

    <section class="auth-card">
      <RouterLink to="/" class="auth-brand">
        <span class="brand-mark">✳</span>
        RECIPE BOOK
      </RouterLink>

      <div class="auth-heading">
        <span class="eyebrow">JOIN OUR LITTLE COMMUNITY</span>
        <h1>Создай аккаунт</h1>
        <p>Сохраняй любимые рецепты и открывай для себя новые вкусы.</p>
      </div>

      <form class="auth-form" @submit.prevent="handleRegister">
        <div class="form-field">
          <label for="register-username">Логин</label>
          <input
            id="register-username"
            v-model="username"
            type="text"
            placeholder="Придумайте логин"
            autocomplete="username"
            required
          >
        </div>

        <div class="form-field">
          <label for="register-password">Пароль</label>
          <input
            id="register-password"
            v-model="password"
            type="password"
            placeholder="Придумайте пароль"
            autocomplete="new-password"
            required
          >
        </div>

        <div class="form-field">
          <label for="register-confirm-password">Повторите пароль</label>
          <input
            id="register-confirm-password"
            v-model="confirmPassword"
            type="password"
            placeholder="Введите пароль ещё раз"
            autocomplete="new-password"
            required
          >
        </div>

        <p v-if="error" class="auth-error" role="alert">
          {{ error }}
        </p>

        <button class="auth-submit" type="submit" :disabled="loading">
          {{ loading ? 'Создаём аккаунт...' : 'Зарегистрироваться' }}
          <span>→</span>
        </button>
      </form>

      <div class="auth-divider">
        <span></span>
        <span>ИЛИ</span>
        <span></span>
      </div>

      <p class="auth-switch">
        Уже есть аккаунт?
        <RouterLink to="/login">Войти</RouterLink>
      </p>

      <RouterLink to="/" class="auth-back">
        ← Вернуться к рецептам
      </RouterLink>
    </section>

    <p class="auth-footer">A NEW RECIPE, A NEW STORY ✳</p>
  </main>
</template>
