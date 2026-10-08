import { ref } from 'vue'
import { pantryService } from '../../infrastructure/container.js'

export function usePantry() {
  const items = ref([])
  const error = ref(null)
  const isLoading = ref(false)

  async function refresh() {
    error.value = null
    isLoading.value = true
    try {
      items.value = await pantryService.getPantry()
    } catch (e) {
      error.value = e.message
    } finally {
      isLoading.value = false
    }
  }

  return { items, error, isLoading, refresh }
}
