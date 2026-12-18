const API_URL = ''

export function connectRecipeEvents(handlers) {
    const eventSource = new EventSource(`${API_URL}/api/recipes/events`)

    eventSource.addEventListener('recipe-created', (event) => {
        handlers.onRecipeCreated?.(JSON.parse(event.data))
    })

    eventSource.addEventListener('recipe-updated', (event) => {
        handlers.onRecipeUpdated?.(JSON.parse(event.data))
    })

    eventSource.addEventListener('recipe-deleted', (event) => {
        handlers.onRecipeDeleted?.(JSON.parse(event.data))
    })

    eventSource.addEventListener('ingredient-created', (event) => {
        handlers.onIngredientCreated?.(JSON.parse(event.data))
    })

    return eventSource
}