<script setup>
defineProps({
  statuses: { type: Array, default: () => [] },
  isLoading: { type: Boolean, default: false },
})
</script>

<template>
  <p v-if="isLoading" class="status">checking...</p>
  <p v-else class="status">
    <span v-for="status in statuses" :key="status.name">{{ status.name }}: {{ status.isUp ? 'up' : 'down' }} </span>
  </p>
</template>

<style scoped>
.status {
  margin: 0;
}
</style>
