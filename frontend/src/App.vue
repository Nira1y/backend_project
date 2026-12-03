<script setup>
import { ref, onMounted } from 'vue'
import RecipeList from './components/RecipeList.vue'

const recipes = ref([])
const loading = ref(true)
const error = ref(null)

async function loadRecipes() {
  try {
    const response = await fetch('http://localhost:8080/api/recipes')

    if (!response.ok) {
      throw new Error(`ошибка загрузки: ${response.status}`)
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
      <span class="eyebrow">YOUR LITTLE RECIPE CORNER</span>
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

