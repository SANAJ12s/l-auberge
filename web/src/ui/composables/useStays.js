import { ref } from 'vue'
import { stayService } from '../../infrastructure/container.js'

export function useStays() {
  const presentTravellers = ref([])
  const travellersInInn = ref([]) // present travellers whose stay is ACTIVE, i.e. actually inside
  const presentError = ref(null)
  const isPresentLoading = ref(false)
  const traveller = ref(null) // the traveller last looked up, null when unknown
  const hasLookedUp = ref(false)
  const travellerError = ref(null)
  const isTravellerLoading = ref(false)
  const bookError = ref(null)
  const isBooking = ref(false)

  async function refreshPresent() {
    presentError.value = null
    isPresentLoading.value = true
    try {
      presentTravellers.value = await stayService.getPresentTravellers()
    } catch (e) {
      presentError.value = e.message
    } finally {
      isPresentLoading.value = false
    }
  }

  async function refreshInInn() {
    try {
      travellersInInn.value = await stayService.getTravellersInInn()
    } catch {
      // Only the inn scene uses this; it keeps the guests it already shows.
    }
  }

  async function lookUp(existenceNumber) {
    travellerError.value = null
    isTravellerLoading.value = true
    try {
      traveller.value = await stayService.getTraveller(existenceNumber)
      hasLookedUp.value = true
    } catch (e) {
      travellerError.value = e.message
    } finally {
      isTravellerLoading.value = false
    }
  }

  async function bookStay(stayInput) {
    bookError.value = null
    isBooking.value = true
    try {
      await stayService.bookStay(stayInput)
      return true
    } catch (e) {
      bookError.value = e.message
      return false
    } finally {
      isBooking.value = false
    }
  }

  return {
    presentTravellers,
    travellersInInn,
    presentError,
    isPresentLoading,
    traveller,
    hasLookedUp,
    travellerError,
    isTravellerLoading,
    bookError,
    isBooking,
    refreshPresent,
    refreshInInn,
    lookUp,
    bookStay,
  }
}
