import { ref } from 'vue'
import { consulateService } from '../../infrastructure/container.js'

export function useConsulate() {
  const status = ref(null)
  const dimensions = ref([])
  const lastHearing = ref(null) // stays null until a hearing has been held
  const passageFile = ref(null)
  const hasLookedUp = ref(false)
  const errors = ref({ status: null, dimensions: null, hearing: null, file: null, action: null })
  const isLoading = ref(false)
  const hasLoaded = ref(false) // the first refresh has finished, whether it worked or not
  const isBusy = ref(false) // a hearing or a rules submission is in flight

  async function load(key, task) {
    errors.value[key] = null
    try {
      await task()
    } catch (e) {
      errors.value[key] = e.message
    }
  }

  // The three reads land together, so the scene sees waiting counts and the hearing report change in one go.
  async function refresh() {
    isLoading.value = true
    const fresh = {}
    await Promise.all([
      load('status', async () => (fresh.status = await consulateService.getStatus())),
      load('dimensions', async () => (fresh.dimensions = await consulateService.getDimensions())),
      load('hearing', async () => (fresh.lastHearing = await consulateService.getLastHearing())),
    ])
    if ('status' in fresh) status.value = fresh.status
    if ('dimensions' in fresh) dimensions.value = fresh.dimensions
    if ('lastHearing' in fresh) lastHearing.value = fresh.lastHearing
    isLoading.value = false
    hasLoaded.value = true
  }

  // Runs a write, then reloads what it may have changed. Returns true on success.
  async function act(task) {
    errors.value.action = null
    isBusy.value = true
    try {
      await task()
      await refresh()
      return true
    } catch (e) {
      errors.value.action = e.message
      return false
    } finally {
      isBusy.value = false
    }
  }

  const holdHearing = () => act(() => consulateService.executeHearing())
  const submitEntryRules = (dimension, lanes) => act(() => consulateService.submitEntryRules(dimension, lanes))

  async function lookUpFile(existenceNumber, visit) {
    passageFile.value = null
    await load('file', async () => {
      passageFile.value = await consulateService.getPassageFile(existenceNumber, visit)
      hasLookedUp.value = true
    })
  }

  return { status, dimensions, lastHearing, passageFile, hasLookedUp, errors, isLoading, hasLoaded, isBusy, refresh, holdHearing, submitEntryRules, lookUpFile }
}
