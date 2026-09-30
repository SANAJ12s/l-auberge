<script setup>
import { onMounted } from 'vue'
import { useHeartbeat } from './composables/useHeartbeat.js'
import { useInnState } from './composables/useInnState.js'
import { useOrders } from './composables/useOrders.js'
import { useNight } from './composables/useNight.js'
import HeartbeatPanel from './components/HeartbeatPanel.vue'
import InnStatePanel from './components/InnStatePanel.vue'
import NightControl from './components/NightControl.vue'
import OrderForm from './components/OrderForm.vue'
import OrdersTable from './components/OrdersTable.vue'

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

async function refreshAll() {
  await Promise.all([refreshInnState(), refreshOrders()])
}

async function onPlaceOrder(orderInput) {
  const placed = await submitOrder(orderInput)
  if (placed) {
    await refreshInnState()
  }
}

async function onExecuteNight() {
  const newNight = await executeNight()
  if (newNight !== null) {
    await refreshAll()
  }
}

onMounted(() => {
  checkHeartbeat()
  refreshAll()
})
</script>

<template>
  <main>
    <h1>GLO-4002 — Inn</h1>
    <HeartbeatPanel :statuses="statuses" :is-loading="isCheckingHeartbeat" />
    <InnStatePanel :current-night="currentNight" :error="innStateError" />
    <NightControl :is-executing="isExecuting" :error="nightError" @execute="onExecuteNight" />
    <OrderForm :is-submitting="isSubmitting" :error="ordersError" @submit="onPlaceOrder" />
    <OrdersTable :orders="orders" />
  </main>
</template>
