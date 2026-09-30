<script setup>
defineProps({
  currentNight: { type: Number, default: null },
  error: { type: String, default: null },
})
</script>

<template>
  <section>
    <h2>Inn state</h2>
    <p v-if="error" role="alert">{{ error }}</p>
    <p v-else-if="currentNight === null">loading...</p>
    <p v-else>Current night: {{ currentNight }}</p>
  </section>
</template>
