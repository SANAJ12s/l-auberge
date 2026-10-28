import { ref } from 'vue'
import { innStateService } from '../../infrastructure/container.js'

export function useInnState() {
  const currentNight = ref(null)
  const error = ref(null)

  async function refresh() {
    error.value = null
    try {
      currentNight.value = await innStateService.getCurrentNight()
    } catch (e) {
      error.value = e.message
    }
  }

  return { currentNight, error, refresh }
}
