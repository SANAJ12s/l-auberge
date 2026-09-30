<script setup>
defineProps({
  statuses: { type: Array, default: () => [] },
  isLoading: { type: Boolean, default: false },
})
</script>

<template>
  <section>
    <h2>Services</h2>
    <p v-if="isLoading">checking...</p>
    <ul v-else>
      <li v-for="status in statuses" :key="status.name">{{ status.name }}: {{ status.isUp ? 'up' : 'down' }}</li>
    </ul>
  </section>
</template>
