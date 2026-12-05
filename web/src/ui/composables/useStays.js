import { ref } from 'vue'
import { stayService, amenityService } from '../../infrastructure/container.js'

export function useStays() {
  const presentTravellers = ref([])
  const travellersInInn = ref([]) // present travellers whose stay is ACTIVE, i.e. actually inside
  const presentError = ref(null)
  const isPresentLoading = ref(false)
  const traveller = ref(null) // the traveller last looked up, null when unknown
  const breakdown = ref(null) // the ongoing stay's bill of the traveller last looked up, null when none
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

  // The breakdown is only extra detail: if it fails, the traveller is still shown, without it.
  // The present list is refreshed too: a metamorph's current form is only found there.
  async function lookUp(existenceNumber) {
    travellerError.value = null
    isTravellerLoading.value = true
    try {
      const [found, bill] = await Promise.all([
        stayService.getTraveller(existenceNumber),
        amenityService.getStayBreakdown(existenceNumber).catch(() => null),
        refreshPresent(),
      ])
      traveller.value = found
      breakdown.value = found ? bill : null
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
    breakdown,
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
