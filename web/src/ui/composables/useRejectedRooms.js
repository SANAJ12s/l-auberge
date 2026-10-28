import { ref } from 'vue'
import { roomsService } from '../../infrastructure/container.js'

export function useRejectedRooms() {
  const rejectedRooms = ref([])
  const error = ref(null)
  const isLoading = ref(false)

  async function refresh() {
    error.value = null
    isLoading.value = true
    try {
      rejectedRooms.value = await roomsService.getRejectedRooms()
    } catch (e) {
      error.value = e.message
    } finally {
      isLoading.value = false
    }
  }

  return { rejectedRooms, error, isLoading, refresh }
}
