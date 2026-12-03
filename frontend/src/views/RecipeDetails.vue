<script setup>
import { ref, onMounted } from 'vue'
import { useRoute, useRouter, RouterLink } from 'vue-router'
import { getApiError } from '../utils/apiError'
import { useAuth } from '../stores/auth'
import { apiRequest } from '../utils/api'
import RecipeForm from '../components/RecipeForm.vue'


const route = useRoute()
const router = useRouter()

const recipe = ref(null)
const loading = ref(true)
const error = ref(null)
const { isAuthenticated, username, isAdmin } = useAuth()
const currentUserId = ref(null)

const showEditForm = ref(false)
const savingRecipe = ref(false)

async function loadCurrentUser() {
  if (!isAuthenticated.value) return

  try {
    const user = await apiRequest('/auth/me')
    currentUserId.value = user.id
  } catch (err) {
    console.error('Не удалось получить текущего пользователя:', err)
  }
}

async function updateRecipe(recipeData) {
  savingRecipe.value = true
  error.value = null

  try {
    recipe.value = await apiRequest(`/api/recipes/${route.params.id}`, {
      method: 'PUT',
      body: JSON.stringify(recipeData)
    })

    showEditForm.value = false
  } catch (err) {
    error.value = err.message
  } finally {
    savingRecipe.value = false
  }
}

async function loadRecipe() {
  try {
    const response = await fetch(
      `http://localhost:8080/api/recipes/${route.params.id}`
    )

    if (!response.ok) {
        throw new Error(await getApiError(response))
    }

    recipe.value = await response.json()
  } catch (err) {
    error.value = err.message
  } finally {
    loading.value = false
  }
}
async function deleteRecipe() {
  if (!confirm('Вы действительно хотите удалить этот рецепт?')) {
    return
  }

  try {
    await apiRequest(`/api/recipes/${route.params.id}`, {
      method: 'DELETE'
    })

    router.push('/')
  } catch (err) {
    error.value = err.message
  }
}

onMounted(async () => {
  await Promise.all([
    loadRecipe(),
    loadCurrentUser()
  ])
})
</script>

<template>
  <main class="recipe-page">
    <div class="recipe-topbar">
      <RouterLink to="/" class="back-link">
        <span class="back-arrow">←</span>
        <span>К коллекции рецептов</span>
      </RouterLink>

      <span class="page-label">RECIPE BOOK ✳</span>
    </div>

    <p v-if="loading" class="page-message">
      Готовим страницу рецепта...
    </p>

    <p v-else-if="error" class="page-message error-message">
      {{ error }}
    </p>

    <article v-else-if="recipe" class="recipe-content">
      <header class="recipe-header">
        <span class="eyebrow">НАША КУЛИНАРНАЯ КОЛЛЕКЦИЯ</span>

        <h1>{{ recipe.title }}</h1>

        <p class="recipe-author">
          Рецепт от <strong>{{ recipe.author }}</strong>
        </p>

        <div class="recipe-stats">
          <div class="stat-card stat-coral">
            <span class="stat-icon">◷</span>
            <span class="stat-label">Время приготовления</span>
            <strong>{{ recipe.cookingTimeMinutes }} мин.</strong>
          </div>

          <div class="stat-card stat-green">
            <span class="stat-icon">♨</span>
            <span class="stat-label">Количество порций</span>
            <strong>{{ recipe.servings }}</strong>
          </div>

          <div class="stat-card stat-yellow">
            <span class="stat-icon">♡</span>
            <span class="stat-label">Ингредиенты</span>
            <strong>{{ recipe.ingredients?.length || 0 }}</strong>
          </div>
        </div>
        <div
            v-if="isAuthenticated && (recipe.ownerId === currentUserId || isAdmin)"
            class="recipe-actions"
            >
            <button
                class="edit-recipe-button"
                @click="showEditForm = !showEditForm"
            >
                {{ showEditForm ? 'Отмена редактирования' : 'Редактировать рецепт' }}
            </button>

            <button
                class="delete-recipe-button"
                @click="deleteRecipe"
                :disabled="savingRecipe"
            >
                Удалить рецепт
            </button>
            </div>

            <div v-if="showEditForm" class="recipe-form-card">
            <div class="form-card-heading">
                <span class="eyebrow">EDIT YOUR RECIPE</span>
                <h2>Редактирование<span class="title-dot">.</span></h2>
            </div>

            <p v-if="error" class="auth-error" role="alert">
                {{ error }}
            </p>

            <RecipeForm
                :recipe="recipe"
                :loading="savingRecipe"
                @submit="updateRecipe"
                @cancel="showEditForm = false"
            />
        </div>
      </header>

      <section class="ingredients-section">
        <div class="ingredients-heading">
          <div>
            <span class="eyebrow">ЧТО НАМ ПОНАДОБИТСЯ</span>
            <h2>Ингредиенты</h2>
          </div>

          <span class="ingredients-count">
            Позиций: {{ recipe.ingredients?.length || 0 }}
          </span>
        </div>

        <p v-if="!recipe.ingredients?.length" class="empty-ingredients">
          Здесь пока пусто. Ингредиенты можно будет добавить ниже
        </p>

        <ul v-else class="ingredients-list">
          <li
            v-for="(ingredient, index) in recipe.ingredients"
            :key="ingredient.id"
            class="ingredient-item"
          >
            <span class="ingredient-number">
              {{ String(index + 1).padStart(2, '0') }}
            </span>

            <strong class="ingredient-name">
              {{ ingredient.name }}
            </strong>

            <span class="ingredient-quantity">
              {{ ingredient.quantity }}
            </span>
          </li>
        </ul>
      </section>

      <footer class="recipe-footer">
        <span>ГОТОВЬТЕ С УДОВОЛЬСТВИЕМ</span>
        <span>✳</span>
      </footer>
    </article>
  </main>
</template>