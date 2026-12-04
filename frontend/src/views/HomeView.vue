<script setup>
import { ref, onMounted, onUnmounted } from 'vue'
import { useAuth } from '../stores/auth'
import { useRouter } from 'vue-router'
import RecipeList from '../components/RecipeList.vue'
import { getApiError } from '../utils/apiError'
import { apiRequest } from '../utils/api'
import { connectRecipeEvents } from '../utils/recipeEvents'
import RecipeForm from '../components/RecipeForm.vue'

const recipes = ref([])
const loading = ref(true)
const error = ref(null)

const showRecipeForm = ref(false)
const savingRecipe = ref(false)
const formError = ref(null)
let recipeEvents = null

const { isAuthenticated, username, role, logout } = useAuth()
const router = useRouter()

function handleLogout() {
  logout()
  router.push('/')
}

async function createRecipe(recipeData) {
  savingRecipe.value = true
  formError.value = null
  

  try {
    const createdRecipe = await apiRequest('/api/recipes', {
      method: 'POST',
      body: JSON.stringify(recipeData)
    })

    showRecipeForm.value = false
  } catch (err) {
    formError.value = err.message
  } finally {
    savingRecipe.value = false
  }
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

function handleRecipeCreated(recipe) {
  const exists = recipes.value.some(item => item.id === recipe.id)

  if (!exists) {
    recipes.value.unshift(recipe)
  }
}

function handleRecipeUpdated(updatedRecipe) {
  const index = recipes.value.findIndex(
    item => item.id === updatedRecipe.id
  )

  if (index !== -1) {
    recipes.value[index] = updatedRecipe
  }
}

function handleRecipeDeleted(deletedId) {
  recipes.value = recipes.value.filter(
    item => item.id !== deletedId
  )
}

onMounted(async () => {
  await loadRecipes()
  recipeEvents = connectRecipeEvents({
    onRecipeCreated: handleRecipeCreated,
    onRecipeUpdated: handleRecipeUpdated,
    onRecipeDeleted: handleRecipeDeleted
  })
})

onUnmounted(() => {
  recipeEvents?.close()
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
    <div class="recipes-heading">
      <h2 class="section-title">Наши рецепты</h2>

      <button
        v-if="isAuthenticated && !showRecipeForm"
        class="add-recipe-button"
        @click="showRecipeForm = true"
      >
        Добавить рецепт
      </button>
    </div>

    <div v-if="showRecipeForm" class="recipe-form-card">
      <div class="form-card-heading">
        <span class="eyebrow">A NEW RECIPE</span>
        <h2>Новый рецепт</h2>
      </div>

      <p v-if="formError" class="auth-error" role="alert">
        {{ formError }}
      </p>

      <RecipeForm
        :loading="savingRecipe"
        @submit="createRecipe"
        @cancel="showRecipeForm = false"
      />
    </div>

      <p v-if="loading">Загружаем рецепты...</p>
      <p v-else-if="error">{{ error }}</p>
      <p v-else-if="recipes.length === 0">Рецептов пока нет.</p>

      <RecipeList v-else :recipes="recipes" />
    </section>
  </main>
</template>