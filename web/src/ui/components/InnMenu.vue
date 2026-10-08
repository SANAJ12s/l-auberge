<script setup>
import { ref } from 'vue'

defineProps({
  currentNight: { type: Number, default: null },
  innStateError: { type: String, default: null },
  isExecuting: { type: Boolean, default: false },
  nightError: { type: String, default: null },
})
defineEmits(['view-orders', 'order-food', 'next-night', 'pantry'])

const ordersMenuOpen = ref(false)
</script>

<template>
  <div class="inn-menu">
    <button class="pantry-arrow" title="Pantry" aria-label="Open pantry" @click="$emit('pantry')">&larr;</button>

    <p class="night-no">
      <span v-if="innStateError" role="alert">{{ innStateError }}</span>
      <span v-else>Night No: {{ currentNight }}</span>
    </p>

    <div class="actions">
      <div class="orders-cluster">
        <button class="bubble" @click="ordersMenuOpen = !ordersMenuOpen">Orders</button>
        <div v-if="ordersMenuOpen" class="orders-submenu">
          <button class="bubble" @click="$emit('view-orders')">View orders</button>
          <button class="bubble" @click="$emit('order-food')">Order food</button>
        </div>
      </div>

      <div class="next-night">
        <button class="bubble" :disabled="isExecuting" @click="$emit('next-night')">Next night</button>
        <p v-if="nightError" role="alert">{{ nightError }}</p>
      </div>
    </div>
  </div>
</template>

<style scoped>
.inn-menu {
  position: relative;
  display: flex;
  flex-direction: column;
  min-height: 70vh;
}
.pantry-arrow {
  position: absolute;
  left: 0.5rem;
  top: 50%;
  transform: translateY(-50%);
  width: 3rem;
  height: 3rem;
  border-radius: 50%;
  border: none;
  background: rgba(255, 255, 255, 0.92);
  box-shadow: 0 2px 6px rgba(0, 0, 0, 0.5);
  font-size: 1.5rem;
  line-height: 1;
  cursor: pointer;
}
.night-no {
  align-self: flex-end;
  font-weight: bold;
  color: #fff;
  text-shadow: 0 1px 3px rgba(0, 0, 0, 0.9);
}
.actions {
  flex: 1;
  display: flex;
  align-items: flex-end;
  justify-content: space-between;
  gap: 2rem;
}
.orders-cluster {
  display: flex;
  align-items: center;
  gap: 1rem;
}
.orders-submenu {
  display: flex;
  gap: 0.5rem;
}
.bubble {
  border-radius: 999px;
  padding: 0.75rem 1.5rem;
  border: none;
  background: rgba(255, 255, 255, 0.92);
  box-shadow: 0 2px 6px rgba(0, 0, 0, 0.5);
}
[role='alert'] {
  color: #ffb3b3;
  text-shadow: 0 1px 3px rgba(0, 0, 0, 0.9);
}
</style>
