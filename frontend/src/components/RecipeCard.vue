<script setup>
defineProps({
  recipe: {
    type: Object,
    required: true
  }
})
</script>

<template>
  <RouterLink :to="`/recipes/${recipe.id}`" class="recipe-card">
    <h2>{{ recipe.title }}</h2>
    <p>Автор: {{ recipe.author }}</p>
    <p>Время приготовления: {{ recipe.cookingTimeMinutes }} мин.</p>
    <p>Количество порций: {{ recipe.servings }}</p>
  </RouterLink>
</template>
