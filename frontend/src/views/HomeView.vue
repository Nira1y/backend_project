<script setup>
import { ref, onMounted } from 'vue'
import { useAuth } from '../stores/auth'
import { useRouter } from 'vue-router'
import RecipeList from '../components/RecipeList.vue'
import { getApiError } from '../utils/apiError'

const recipes = ref([])
const loading = ref(true)
const error = ref(null)

const { isAuthenticated, username, role, logout } = useAuth()
const router = useRouter()

function handleLogout() {
  logout()
  router.push('/')
}

async function loadRecipes() {
  try {
    const response = await fetch('http://localhost:8080/api/recipes')

    if (!response.ok) {
      throw new Error(await getApiError(response))
    }

    recipes.value = await response.json()
  } catch (err) {
    error.value = err.message
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  loadRecipes()
})
</script>

<template>
  <main>
    <header class="hero">
      <div class="hero-topbar">
        <span class="eyebrow">YOUR LITTLE RECIPE CORNER</span>

        <div class="account-area">
          <template v-if="isAuthenticated">
            <div class="account-info">
              <span class="account-username">{{ username }}</span>
              <span v-if="role === 'ADMIN'" class="role-badge admin-badge">
                ADMIN
              </span>
            </div>

            <button class="account-button" @click="handleLogout">
              Выйти
            </button>
          </template>

          <RouterLink v-else to="/login" class="account-button">
            Войти
          </RouterLink>
        </div>
      </div>

      <h1>Вкусные идеи на каждый день</h1>
      <p>Собирайте любимые рецепты и вдохновляйтесь на новые кулинарные открытия!</p>
    </header>

    <section>
      <h2 class="section-title">Наши рецепты</h2>

      <p v-if="loading">Загружаем рецепты...</p>
      <p v-else-if="error">{{ error }}</p>
      <p v-else-if="recipes.length === 0">Рецептов пока нет.</p>

      <RecipeList v-else :recipes="recipes" />
    </section>
  </main>
</template>