import { ref, onBeforeUnmount } from 'vue'
import { heartbeatService, wakeUpService } from '../../infrastructure/container.js'

// The hosts put a service to sleep after 15 idle minutes. While someone is actually playing, a quiet heartbeat every
// few minutes keeps both services awake (the inn reports each night to the consulate, which must not be asleep then).
// An idle or hidden tab sends nothing, so the services can still go to sleep and the free hosting hours are spared.
const KEEP_AWAKE_EVERY_MS = 4 * 60_000
const ACTIVE_VISITOR_WITHIN_MS = 10 * 60_000
const ACTIVITY_EVENTS = ['pointerdown', 'keydown', 'wheel', 'touchstart']
// Awake services answer at once: the waking screen only shows when the first answer is slower than this.
const SHOW_WAKING_AFTER_MS = 700

export function useWakeUp() {
  // checking: first look, nothing shown yet; waking: at least one service is asleep; ready; failed: gave up
  const phase = ref('checking')
  const statuses = ref([])

  let lastActivityAt = Date.now()
  let keepAwakeTimer = null
  const noteActivity = () => (lastActivityAt = Date.now())

  async function wakeUp() {
    phase.value = 'checking'
    const showWaking = setTimeout(() => {
      if (phase.value === 'checking') phase.value = 'waking'
    }, SHOW_WAKING_AFTER_MS)
    const allUp = await wakeUpService.waitUntilAllUp((latest) => {
      statuses.value = latest
      if (!latest.every((status) => status.isUp)) {
        phase.value = 'waking'
      }
    })
    clearTimeout(showWaking)
    phase.value = allUp ? 'ready' : 'failed'
    if (allUp) {
      keepAwake()
    }
    return allUp
  }

  function keepAwake() {
    if (keepAwakeTimer !== null) return
    ACTIVITY_EVENTS.forEach((event) => window.addEventListener(event, noteActivity, { passive: true }))
    keepAwakeTimer = setInterval(() => {
      const isVisible = document.visibilityState === 'visible'
      const isActive = Date.now() - lastActivityAt < ACTIVE_VISITOR_WITHIN_MS
      if (isVisible && isActive) {
        heartbeatService.checkAll()
      }
    }, KEEP_AWAKE_EVERY_MS)
  }

  onBeforeUnmount(() => {
    clearInterval(keepAwakeTimer)
    ACTIVITY_EVENTS.forEach((event) => window.removeEventListener(event, noteActivity))
  })

  return { phase, statuses, wakeUp }
}
