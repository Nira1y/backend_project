<script setup>
import { ref, onMounted } from 'vue'
import { useRoute, RouterLink } from 'vue-router'

const route = useRoute()

const recipe = ref(null)
const loading = ref(true)
const error = ref(null)

async function loadRecipe() {
  try {
    const response = await fetch(
      `http://localhost:8080/api/recipes/${route.params.id}`
    )

    if (response.status === 404) {
      throw new Error('Рецепт не найден')
    }

    if (!response.ok) {
      throw new Error(`Ошибка загрузки: ${response.status}`)
    }

    recipe.value = await response.json()
  } catch (err) {
    error.value = err.message
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  loadRecipe()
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