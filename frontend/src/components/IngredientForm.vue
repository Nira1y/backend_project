<script setup>
import { ref } from 'vue'

defineProps({
  loading: {
    type: Boolean,
    default: false
  }
})

const emit = defineEmits(['submit', 'cancel'])

const name = ref('')
const quantity = ref('')
const calories = ref('')

function handleSubmit() {
  emit('submit', {
    name: name.value.trim(),
    quantity: quantity.value === '' ? null : Number(quantity.value),
    calories: calories.value === '' ? null : Number(calories.value)
  })
}
</script>

<template>
  <form class="recipe-form" @submit.prevent="handleSubmit" novalidate>
    <div class="form-field">
      <label for="ingredient-name">Название ингредиента</label>
      <input
        id="ingredient-name"
        v-model="name"
        type="text"
        placeholder="Например, мука"
        maxlength="100"
      >
    </div>

    <div class="form-field">
      <label for="ingredient-quantity">Количество</label>
      <input
        id="ingredient-quantity"
        v-model="quantity"
        type="number"
        min="1"
        step="any"
        placeholder="Например, 200"
      >
    </div>

    <div class="form-field">
      <label for="ingredient-calories">Калорийность (на 100 г)</label>
      <input
        id="ingredient-calories"
        v-model="calories"
        type="number"
        step="1"
        placeholder="Необязательно"
      >
    </div>

    <div class="recipe-form-actions">
      <button
        type="submit"
        class="auth-submit"
        :disabled="loading"
      >
        {{ loading ? 'Добавляем...' : 'Добавить ингредиент' }}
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
