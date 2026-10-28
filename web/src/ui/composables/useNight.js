import { ref } from 'vue'
import { nightService } from '../../infrastructure/container.js'

export function useNight() {
  const error = ref(null)
  const isExecuting = ref(false)

  async function executeNight(staffingPolicy) {
    error.value = null
    isExecuting.value = true
    try {
      return await nightService.executeNight(staffingPolicy)
    } catch (e) {
      error.value = e.message
      return null
    } finally {
      isExecuting.value = false
    }
  }

  return { error, isExecuting, executeNight }
}
