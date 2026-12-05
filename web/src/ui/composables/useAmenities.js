import { ref } from 'vue'
import { amenityService } from '../../infrastructure/container.js'

export function useAmenities() {
  const rejectedAmenities = ref([])
  const rejectedError = ref(null)
  const isRejectedLoading = ref(false)
  const subscribeError = ref(null)
  const isSubscribing = ref(false)

  async function refreshRejected() {
    rejectedError.value = null
    isRejectedLoading.value = true
    try {
      rejectedAmenities.value = await amenityService.getRejectedAmenities()
    } catch (e) {
      rejectedError.value = e.message
    } finally {
      isRejectedLoading.value = false
    }
  }

  async function subscribe({ existenceNumber, amenity, diet }) {
    subscribeError.value = null
    isSubscribing.value = true
    try {
      await amenityService.subscribe(existenceNumber, amenity, diet)
      return true
    } catch (e) {
      subscribeError.value = e.message
      return false
    } finally {
      isSubscribing.value = false
    }
  }

  return { rejectedAmenities, rejectedError, isRejectedLoading, subscribeError, isSubscribing, refreshRejected, subscribe }
}
