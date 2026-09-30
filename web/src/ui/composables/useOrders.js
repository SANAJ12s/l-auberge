import { ref } from 'vue'
import { orderService } from '../../infrastructure/container.js'

export function useOrders() {
  const orders = ref([])
  const error = ref(null)
  const isSubmitting = ref(false)

  async function refresh() {
    error.value = null
    try {
      orders.value = await orderService.listOrders()
    } catch (e) {
      error.value = e.message
    }
  }

  async function submit(orderInput) {
    error.value = null
    isSubmitting.value = true
    try {
      await orderService.placeOrder(orderInput)
      await refresh()
      return true
    } catch (e) {
      error.value = e.message
      return false
    } finally {
      isSubmitting.value = false
    }
  }

  return { orders, error, isSubmitting, refresh, submit }
}
