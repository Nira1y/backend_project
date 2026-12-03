export async function getApiError(response) {
  try {
    const data = await response.json()

    return data.error
      || data.detail
      || data.message
      || `Ошибка запроса: ${response.status}`
  } catch {
    return `Ошибка запроса: ${response.status}`
  }
}
