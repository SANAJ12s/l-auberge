<script setup>
import { ref, onMounted } from 'vue'
import { useHeartbeat } from './composables/useHeartbeat.js'
import { useInnState } from './composables/useInnState.js'
import { useOrders } from './composables/useOrders.js'
import { useNight } from './composables/useNight.js'
import { usePantry } from './composables/usePantry.js'
import HeartbeatPanel from './components/HeartbeatPanel.vue'
import InnInterior from './components/InnInterior.vue'
import InnMenu from './components/InnMenu.vue'
import OrderForm from './components/OrderForm.vue'
import OrdersTable from './components/OrdersTable.vue'
import PantryTable from './components/PantryTable.vue'
import nightBg from '../assets/night bg1.png'

const { statuses, isLoading: isCheckingHeartbeat, check: checkHeartbeat } = useHeartbeat()
const { currentNight, error: innStateError, refresh: refreshInnState } = useInnState()
const {
  orders,
  error: ordersError,
  isSubmitting,
  refresh: refreshOrders,
  submit: submitOrder,
} = useOrders()
const { error: nightError, isExecuting, executeNight } = useNight()
const { items: pantryItems, error: pantryError, isLoading: isPantryLoading, refresh: refreshPantry } = usePantry()

const screen = ref('landing')
const isTransitioningNight = ref(false)

function enterInn() {
  screen.value = 'inn-menu'
  refreshInnState()
}

function backToInnMenu() {
  screen.value = 'inn-menu'
}

function goToViewOrders() {
  screen.value = 'view-orders'
  refreshOrders()
}

function goToOrderFood() {
  screen.value = 'order-food'
}

function goToPantry() {
  screen.value = 'pantry'
  refreshPantry()
}

async function onPlaceOrder(orderInput) {
  const placed = await submitOrder(orderInput)
  if (placed) {
    await refreshInnState()
  }
}

async function onExecuteNight() {
  isTransitioningNight.value = true
  try {
    const newNight = await executeNight()
    if (newNight !== null) {
      await refreshInnState()
      await refreshOrders()
      await refreshPantry()
    }
  } finally {
    isTransitioningNight.value = false
  }
}

onMounted(checkHeartbeat)
</script>

<template>
  <HeartbeatPanel class="status-corner" :statuses="statuses" :is-loading="isCheckingHeartbeat" />

  <section v-if="screen === 'landing'" class="landing">
    <img :src="nightBg" alt="" class="landing-bg" />
    <button class="bubble" @click="enterInn">Enter Inn</button>
  </section>

  <main v-else class="screen">
    <div v-if="isTransitioningNight" class="loading-screen">
      <p>Transitioning to next night...</p>
    </div>

    <template v-else-if="screen === 'inn-menu'">
      <InnInterior />
      <InnMenu
        :current-night="currentNight"
        :inn-state-error="innStateError"
        :is-executing="isExecuting"
        :night-error="nightError"
        @view-orders="goToViewOrders"
        @order-food="goToOrderFood"
        @next-night="onExecuteNight"
        @pantry="goToPantry"
      />
    </template>

    <template v-else-if="screen === 'view-orders'">
      <button @click="backToInnMenu">&larr; Back</button>
      <OrdersTable :orders="orders" />
      <p v-if="ordersError" role="alert">{{ ordersError }}</p>
    </template>

    <template v-else-if="screen === 'order-food'">
      <button @click="backToInnMenu">&larr; Back</button>
      <OrderForm :is-submitting="isSubmitting" :error="ordersError" @submit="onPlaceOrder" />
    </template>

    <template v-else-if="screen === 'pantry'">
      <button @click="backToInnMenu">&larr; Back</button>
      <PantryTable :items="pantryItems" :is-loading="isPantryLoading" :error="pantryError" />
    </template>
  </main>
</template>

<style scoped>
.status-corner {
  position: fixed;
  top: 0.5rem;
  left: 0.5rem;
  font-size: 0.75rem;
  opacity: 0.6;
}
.landing {
  position: relative;
  display: flex;
  align-items: center;
  justify-content: center;
  height: 100vh;
}
.landing-bg {
  position: fixed;
  inset: 0;
  z-index: -1;
  width: 100vw;
  height: 100vh;
  object-fit: cover;
  image-rendering: pixelated;
  image-rendering: -moz-crisp-edges;
  image-rendering: crisp-edges;
}
.bubble {
  border-radius: 999px;
  padding: 1rem 2rem;
  font-size: 1.25rem;
  border: none;
  background: rgba(255, 255, 255, 0.92);
  box-shadow: 0 2px 6px rgba(0, 0, 0, 0.5);
}
.screen {
  min-height: 90vh;
  padding: 1rem;
}
.loading-screen {
  display: flex;
  align-items: center;
  justify-content: center;
  height: 90vh;
  font-size: 1.25rem;
}
</style>
