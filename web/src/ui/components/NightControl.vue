<script setup>
defineProps({
  isExecuting: { type: Boolean, default: false },
  error: { type: String, default: null },
})
defineEmits(['execute'])
</script>

<template>
  <section>
    <h2>Night</h2>
    <button :disabled="isExecuting" @click="$emit('execute')">Execute night</button>
    <p v-if="error" role="alert">{{ error }}</p>
  </section>
</template>
