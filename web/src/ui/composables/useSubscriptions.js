import { ref } from 'vue'
import { subscriptionService } from '../../infrastructure/container.js'

export function useSubscriptions() {
  const subscriptions = ref([])
  const error = ref(null)
  const submitError = ref(null) // kept apart so a failed request does not hide the list
  const isLoading = ref(false)
  const isSubmitting = ref(false)

  async function refresh() {
    error.value = null
    isLoading.value = true
    try {
      subscriptions.value = await subscriptionService.getSubscriptions()
    } catch (e) {
      error.value = e.message
    } finally {
      isLoading.value = false
    }
  }

  async function submitting(request) {
    submitError.value = null
    isSubmitting.value = true
    try {
      await request()
      return true
    } catch (e) {
      submitError.value = e.message
      return false
    } finally {
      isSubmitting.value = false
    }
  }

  const subscribe = (subscriptionInput) => submitting(() => subscriptionService.subscribe(subscriptionInput))
  const cancel = (subscriptionName) => submitting(() => subscriptionService.cancel(subscriptionName))

  return { subscriptions, error, submitError, isLoading, isSubmitting, refresh, subscribe, cancel }
}
