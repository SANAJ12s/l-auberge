import { ref } from 'vue'
import { nightService } from '../../infrastructure/container.js'

export function useLastNight() {
  const summary = ref(null) // stays null until a night has been executed
  const error = ref(null)
  const isLoading = ref(false)

  async function refresh() {
    error.value = null
    isLoading.value = true
    try {
      summary.value = await nightService.getLastNight()
    } catch (e) {
      error.value = e.message
    } finally {
      isLoading.value = false
    }
  }

  return { summary, error, isLoading, refresh }
}
