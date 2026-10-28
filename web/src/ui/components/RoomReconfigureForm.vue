<script setup>
import { ref } from 'vue'

defineProps({
  isSubmitting: { type: Boolean, default: false },
  error: { type: String, default: null },
})
const emit = defineEmits(['submit'])

const roomNumber = ref('')
const atmosphere = ref('')
const gravity = ref('')
const temperature = ref('')
const capacity = ref('')

function onSubmit() {
  emit('submit', {
    roomNumber: Number(roomNumber.value),
    atmosphere: atmosphere.value,
    gravity: gravity.value,
    temperature: temperature.value,
    capacity: Number(capacity.value),
  })
}
</script>

<template>
  <section>
    <h2>Reconfigure a room</h2>
    <form novalidate @submit.prevent="onSubmit">
      <label>
        Room number
        <input v-model="roomNumber" type="text" />
      </label>
      <label>
        Atmosphere
        <input v-model="atmosphere" type="text" placeholder="STANDARD, HUMID..." />
      </label>
      <label>
        Gravity
        <input v-model="gravity" type="text" placeholder="LIGHT, NORMAL, HEAVY..." />
      </label>
      <label>
        Temperature
        <input v-model="temperature" type="text" placeholder="COLD, TEMPERATE, HOT..." />
      </label>
      <label>
        Capacity
        <input v-model="capacity" type="text" />
      </label>
      <button :disabled="isSubmitting" type="submit">Reconfigure room</button>
    </form>
    <p v-if="error" role="alert">{{ error }}</p>
  </section>
</template>
