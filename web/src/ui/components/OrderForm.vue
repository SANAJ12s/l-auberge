<script setup>
import { ref } from 'vue'

defineProps({
  isSubmitting: { type: Boolean, default: false },
  error: { type: String, default: null },
})
const emit = defineEmits(['submit'])

const foodType = ref('')
const quantity = ref('')
const deliveryDelay = ref('')

function onSubmit() {
  emit('submit', {
    foodType: foodType.value,
    quantity: Number(quantity.value),
    deliveryDelay: Number(deliveryDelay.value),
  })
}
</script>

<template>
  <section>
    <h2>Place an order</h2>
    <form novalidate @submit.prevent="onSubmit">
      <label>
        Food type
        <input v-model="foodType" type="text" placeholder="PLANT, MEAT, MINERAL..." />
      </label>
      <label>
        Quantity
        <input v-model="quantity" type="text" />
      </label>
      <label>
        Delivery delay
        <input v-model="deliveryDelay" type="text" />
      </label>
      <button :disabled="isSubmitting" type="submit">Place order</button>
    </form>
    <p v-if="error" role="alert">{{ error }}</p>
  </section>
</template>
