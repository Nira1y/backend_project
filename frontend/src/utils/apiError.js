const fieldNames = {
  title: 'Название рецепта',
  author: 'Автор',
  cookingTimeMinutes: 'Время приготовления',
  servings: 'Количество порций',
  username: 'Логин',
  password: 'Пароль',
  name: 'Название',
  quantity: 'Количество',
  recipe_id: 'Рецепт',
  body: 'Данные запроса'
}

function translateValidationMessage(message) {
  if (!message) return null

  const text = message.toLowerCase()

  if (
    text.includes('must not be blank') ||
    text.includes('must not be empty')
  ) {
    return 'обязательное поле не должно быть пустым'
  }

  if (text.includes('must not be null')) {
    return 'обязательное поле не заполнено'
  }

  if (
    text.includes('must be greater than or equal to') ||
    text.includes('must be greater than')
  ) {
    return 'значение меньше допустимого'
  }

  if (
    text.includes('must be less than or equal to') ||
    text.includes('must be less than')
  ) {
    return 'значение больше допустимого'
  }

  const sizeMatch = text.match(/size must be between (\d+) and (\d+)/)
  if (sizeMatch) {
    return `длина должна быть от ${sizeMatch[1]} до ${sizeMatch[2]} символов`
  }

  if (text.includes('invalid type for parameter')) {
    return 'указан неверный тип данных'
  }

  if (text.includes('uncorrect json')) {
    return 'не удалось прочитать данные запроса'
  }

  return null
}

export async function getApiError(response, path = '') {
  let data = {}

  try {
    data = await response.json()
  } catch {
  }

  const field = fieldNames[data.field] || data.field
  const rawMessage = data.error || data.detail || data.message || ''
  const translatedMessage = translateValidationMessage(rawMessage)

  switch (response.status) {
    case 400:
      if (field && translatedMessage) {
        return `${field}: ${translatedMessage}`
      }

      if (field) {
        return `Проверьте правильность заполнения поля «${field}»`
      }

      return translatedMessage || 'Проверьте правильность введённых данных'

    case 401:
      return path.includes('/auth/login')
        ? 'Неверный логин или пароль'
        : 'Необходимо войти в аккаунт для выполнения этого действия'

    case 403:
      return 'У вас недостаточно прав для выполнения этого действия'

    case 404:
      return 'Запись не найдена. Возможно, она была удалена'

    case 409:
      return 'Такая запись уже существует'

    case 429:
      return 'Слишком много попыток. Попробуйте позже'

    default:
      return 'Не удалось выполнить запрос. Попробуйте ещё раз'
  }
}