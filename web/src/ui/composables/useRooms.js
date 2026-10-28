import { ref } from 'vue'
import { roomsService } from '../../infrastructure/container.js'

export function useRooms() {
  const rooms = ref([])
  const error = ref(null)
  const isLoading = ref(false)
  const isSubmitting = ref(false)

  async function refresh() {
    error.value = null
    isLoading.value = true
    try {
      rooms.value = await roomsService.getRooms()
    } catch (e) {
      error.value = e.message
    } finally {
      isLoading.value = false
    }
  }

  async function configure(roomInput) {
    error.value = null
    isSubmitting.value = true
    try {
      await roomsService.configureRoom(roomInput)
      return true
    } catch (e) {
      error.value = e.message
      return false
    } finally {
      isSubmitting.value = false
    }
  }

  async function reconfigure(roomNumber, roomInput) {
    error.value = null
    isSubmitting.value = true
    try {
      await roomsService.reconfigureRoom(roomNumber, roomInput)
      return true
    } catch (e) {
      error.value = e.message
      return false
    } finally {
      isSubmitting.value = false
    }
  }

  return { rooms, error, isLoading, isSubmitting, refresh, configure, reconfigure }
}
