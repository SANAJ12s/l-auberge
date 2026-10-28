import { ref } from 'vue'
import { heartbeatService } from '../../infrastructure/container.js'

export function useHeartbeat() {
  const statuses = ref([])
  const isLoading = ref(false)

  async function check() {
    isLoading.value = true
    statuses.value = await heartbeatService.checkAll()
    isLoading.value = false
  }

  return { statuses, isLoading, check }
}
