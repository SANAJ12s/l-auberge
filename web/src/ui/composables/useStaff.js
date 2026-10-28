import { ref } from 'vue'
import { staffService } from '../../infrastructure/container.js'

export function useStaff() {
  const staff = ref([])
  const error = ref(null)
  const hireError = ref(null)
  const isLoading = ref(false)
  const isHiring = ref(false)

  async function refresh() {
    error.value = null
    isLoading.value = true
    try {
      staff.value = await staffService.getStaff()
    } catch (e) {
      error.value = e.message
    } finally {
      isLoading.value = false
    }
  }

  async function hire(employeeInput) {
    hireError.value = null
    isHiring.value = true
    try {
      await staffService.hire(employeeInput)
      return true
    } catch (e) {
      hireError.value = e.message
      return false
    } finally {
      isHiring.value = false
    }
  }

  return { staff, error, hireError, isLoading, isHiring, refresh, hire }
}
