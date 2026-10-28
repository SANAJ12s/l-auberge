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
  const waitingFiles = ref({}) // "DIMENSION/LANE" -> [{ existenceNumber, species, openedAtHearing }] still waiting there, oldest first
  const filesById = ref({}) // existence number -> { species, openedAtHearing }, for the travellers who boarded: the scene draws them as themselves

  async function load(key, task) {
    errors.value[key] = null
    try {
      await task()
    } catch (e) {
      errors.value[key] = e.message
    }
  }

  // Looks up the file of whoever boarded at that hearing, as the report only lists their numbers.
  async function learnBoarded(report) {
    const unknown = (report?.crossings ?? []).flatMap((c) => c.boardedTravellers).filter((id) => !(id in filesById.value))
    await Promise.all(
      unknown.map(async (id) => {
        try {
          const file = await consulateService.getPassageFile(id)
          if (file) filesById.value = { ...filesById.value, [id]: { species: file.species, openedAtHearing: file.openedAtHearing } }
        } catch {
          // The scene falls back on the lane's species.
        }
      }),
    )
  }

  // Who waits where, for the travellers this browser knows (the scene draws them as themselves).
  async function learnWaiting(dimensionList) {
    const anyWaiting = dimensionList.some((d) => d.lanes.some((l) => l.waitingTravellers > 0))
    const files = anyWaiting ? await consulateService.getWaitingFiles() : []
    const by = {}
    files
      .sort((a, b) => a.openedAtHearing - b.openedAtHearing || (a.existenceNumber < b.existenceNumber ? -1 : 1))
      .forEach((f) =>
        (by[`${f.dimension}/${f.lane}`] ??= []).push({ existenceNumber: f.existenceNumber, species: String(f.species).toLowerCase(), openedAtHearing: f.openedAtHearing }),
      )
    waitingFiles.value = by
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
    if (fresh.lastHearing) await learnBoarded(fresh.lastHearing) // before the scene hears about the hearing
    if (fresh.dimensions) await learnWaiting(fresh.dimensions)
    if ('status' in fresh) status.value = fresh.status
    if ('dimensions' in fresh) dimensions.value = fresh.dimensions
    if ('lastHearing' in fresh) lastHearing.value = fresh.lastHearing
    isLoading.value = false
    hasLoaded.value = true
  }

  // Runs a write, then reloads what it may have changed. Returns true on success. `beforeRefresh` runs in between, for
  // the caller to hold the screen until it wants the new figures (and the scene's reaction to them) to show.
  async function act(task, beforeRefresh = null) {
    errors.value.action = null
    isBusy.value = true
    try {
      await task()
      await beforeRefresh?.()
      await refresh()
      return true
    } catch (e) {
      errors.value.action = e.message
      return false
    } finally {
      isBusy.value = false
    }
  }

  const holdHearing = (beforeRefresh) => act(() => consulateService.executeHearing(), beforeRefresh)
  const submitEntryRules = (dimension, lanes) => act(() => consulateService.submitEntryRules(dimension, lanes))

  async function lookUpFile(existenceNumber, visit) {
    passageFile.value = null
    await load('file', async () => {
      passageFile.value = await consulateService.getPassageFile(existenceNumber, visit)
      hasLookedUp.value = true
    })
  }

  return { status, dimensions, lastHearing, filesById, waitingFiles, passageFile, hasLookedUp, errors, isLoading, hasLoaded, isBusy, refresh, holdHearing, submitEntryRules, lookUpFile }
}
