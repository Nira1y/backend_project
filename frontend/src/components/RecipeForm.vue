<script setup>
import { ref, watch } from 'vue'

const props = defineProps({
  recipe: {
    type: Object,
    default: null
  },
  loading: {
    type: Boolean,
    default: false
  }
})

const emit = defineEmits(['submit', 'cancel'])

const title = ref('')
const author = ref('')
const cookingTimeMinutes = ref('')
const servings = ref('')

watch(
  () => props.recipe,
  (recipe) => {
    title.value = recipe?.title ?? ''
    author.value = recipe?.author ?? ''
    cookingTimeMinutes.value = recipe?.cookingTimeMinutes ?? ''
    servings.value = recipe?.servings ?? ''
  },
  { immediate: true }
)

function handleSubmit() {
  emit('submit', {
    title: title.value.trim(),
    author: author.value.trim(),
    cookingTimeMinutes: Number(cookingTimeMinutes.value),
    servings: Number(servings.value)
  })
}
</script>

<template>
  <form class="recipe-form" @submit.prevent="handleSubmit" novalidate>
    <div class="form-field">
      <label for="recipe-title">Название рецепта</label>
      <input
        id="recipe-title"
        v-model="title"
        type="text"
        placeholder="Например, домашняя паста"
        required
        maxlength="100"
      >
    </div>

    <div class="form-field">
        <label for="recipe-author">Автор</label>
        <input
            id="recipe-author"
            v-model="author"
            type="text"
            placeholder="Как подписать рецепт?"
            required
            maxlength="100"
        >
    </div>

    <div class="form-field">
      <label for="recipe-time">Время приготовления (мин.)</label>
      <input
        id="recipe-time"
        v-model.number="cookingTimeMinutes"
        type="number"
        min="1"
        required
      >
    </div>

    <div class="form-field">
      <label for="recipe-servings">Количество порций</label>
      <input
        id="recipe-servings"
        v-model.number="servings"
        type="number"
        min="1"
        required
      >
    </div>

    <div class="recipe-form-actions">
      <button type="submit" class="auth-submit" :disabled="loading">
        {{ loading ? 'Сохраняем...' : recipe ? 'Сохранить изменения' : 'Создать рецепт' }}
        <span>→</span>
      </button>

      <button
        type="button"
        class="form-cancel"
        @click="emit('cancel')"
        :disabled="loading"
      >
        Отмена
      </button>
    </div>
  </form>
</template>
