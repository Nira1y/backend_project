<script setup>
import { ref } from 'vue'
import { useRouter, RouterLink } from 'vue-router'
import { useAuth } from '../stores/auth'

const router = useRouter()
const { login } = useAuth()

const username = ref('')
const password = ref('')
const error = ref(null)
const loading = ref(false)

async function handleLogin() {
  error.value = null
  loading.value = true

  try {
    await login(username.value, password.value)
    router.push('/')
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
        <span class="eyebrow">WELCOME BACK</span>
        <h1>С возвращением</h1>
        <p>Рады снова видеть тебя! Войди, чтобы продолжить свои кулинарные открытия.</p>
      </div>

      <form class="auth-form" @submit.prevent="handleLogin">
        <div class="form-field">
          <label for="login-username">Логин</label>
          <input
            id="login-username"
            v-model="username"
            type="text"
            placeholder="Введите ваш логин"
            autocomplete="username"
            required
          >
        </div>

        <div class="form-field">
          <label for="login-password">Пароль</label>
          <input
            id="login-password"
            v-model="password"
            type="password"
            placeholder="Введите ваш пароль"
            autocomplete="current-password"
            required
          >
        </div>

        <p v-if="error" class="auth-error" role="alert">
          {{ error }}
        </p>

        <button class="auth-submit" type="submit" :disabled="loading">
          {{ loading ? 'Входим...' : 'Войти в аккаунт' }}
          <span>→</span>
        </button>
      </form>

      <div class="auth-divider">
        <span></span>
        <span>ИЛИ</span>
        <span></span>
      </div>

      <p class="auth-switch">
        Ещё нет аккаунта?
        <RouterLink to="/register">Создать аккаунт</RouterLink>
      </p>

      <RouterLink to="/" class="auth-back">
        ← Вернуться к рецептам
      </RouterLink>
    </section>

    <p class="auth-footer">MADE WITH LOVE & A LITTLE BIT OF MAGIC ✳</p>
  </main>
</template>
