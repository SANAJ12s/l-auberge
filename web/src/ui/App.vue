<script setup>
import { ref, onMounted } from 'vue'
import { useHeartbeat } from './composables/useHeartbeat.js'
import { useInnState } from './composables/useInnState.js'
import { useOrders } from './composables/useOrders.js'
import { useNight } from './composables/useNight.js'
import { usePantry } from './composables/usePantry.js'
import { useRooms } from './composables/useRooms.js'
import { useRejectedRooms } from './composables/useRejectedRooms.js'
import EnteringInn from './components/EnteringInn.vue'
import HeartbeatPanel from './components/HeartbeatPanel.vue'
import InnGame from './components/InnGame.vue'
import NightTransition from './components/NightTransition.vue'
import OrderForm from './components/OrderForm.vue'
import OrdersTable from './components/OrdersTable.vue'
import PantryTable from './components/PantryTable.vue'
import RoomPlanTable from './components/RoomPlanTable.vue'
import RejectedRoomsTable from './components/RejectedRoomsTable.vue'
import RoomConfigureForm from './components/RoomConfigureForm.vue'
import RoomReconfigureForm from './components/RoomReconfigureForm.vue'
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
const {
  rooms,
  error: roomsError,
  isLoading: isRoomsLoading,
  isSubmitting: isRoomSubmitting,
  refresh: refreshRooms,
  configure: configureRoom,
  reconfigure: reconfigureRoom,
} = useRooms()
const {
  rejectedRooms,
  error: rejectedRoomsError,
  isLoading: isRejectedRoomsLoading,
  refresh: refreshRejectedRooms,
} = useRejectedRooms()

const screen = ref('landing')
const isEnteringInn = ref(false)
const isTransitioningNight = ref(false)
const transitionNightNumber = ref(null)
const activePanel = ref(null)

const ENTER_INN_MIN_DURATION_MS = 3200
const NIGHT_TRANSITION_MIN_DURATION_MS = 5200

function wait(ms) {
  return new Promise((resolve) => setTimeout(resolve, ms))
}

async function enterInn() {
  isEnteringInn.value = true
  await Promise.all([refreshInnState(), wait(ENTER_INN_MIN_DURATION_MS)])
  screen.value = 'inn-menu'
  isEnteringInn.value = false
}

function closePanel() {
  activePanel.value = null
}

function goToViewOrders() {
  activePanel.value = 'view-orders'
  refreshOrders()
}

function goToOrderFood() {
  activePanel.value = 'order-food'
}

function goToPantry() {
  activePanel.value = 'pantry'
  refreshPantry()
}

function goToRoomPlan() {
  activePanel.value = 'room-plan'
  refreshRooms()
}

function goToRejectedRooms() {
  activePanel.value = 'rejected-rooms'
  refreshRejectedRooms()
}

function goToConfigureRoom() {
  activePanel.value = 'configure-room'
}

function goToReconfigureRoom() {
  activePanel.value = 'reconfigure-room'
}

async function onConfigureRoom(roomInput) {
  await configureRoom(roomInput)
}

async function onReconfigureRoom(roomInput) {
  await reconfigureRoom(roomInput.roomNumber, roomInput)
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
      transitionNightNumber.value = newNight
      await Promise.all([
        refreshInnState(),
        refreshOrders(),
        refreshPantry(),
        wait(NIGHT_TRANSITION_MIN_DURATION_MS),
      ])
    }
  } finally {
    isTransitioningNight.value = false
    transitionNightNumber.value = null
  }
}

onMounted(checkHeartbeat)
</script>

<template>
  <HeartbeatPanel class="status-corner" :statuses="statuses" :is-loading="isCheckingHeartbeat" />

  <Transition name="fade">
    <EnteringInn v-if="isEnteringInn" />
  </Transition>

  <section v-if="screen === 'landing'" class="landing">
    <img :src="nightBg" alt="The inn at night" class="landing-bg" />
    <button class="inn-hotspot" aria-label="Enter the inn" @click="enterInn">
      <span class="sparkle sparkle-1"></span>
      <span class="sparkle sparkle-2"></span>
      <span class="sparkle sparkle-3"></span>
    </button>
    <p class="landing-prompt">Press Inn to Enter</p>
  </section>

  <main v-else class="screen">
    <template v-if="screen === 'inn-menu'">
      <InnGame
        :current-night="currentNight"
        :inn-state-error="innStateError"
        :is-executing="isExecuting"
        :night-error="nightError"
        @view-orders="goToViewOrders"
        @order-food="goToOrderFood"
        @next-night="onExecuteNight"
        @pantry="goToPantry"
        @room-plan="goToRoomPlan"
        @rejected-rooms="goToRejectedRooms"
        @configure-room="goToConfigureRoom"
        @reconfigure-room="goToReconfigureRoom"
      />

      <div v-if="activePanel" class="panel-overlay" @click.self="closePanel">
        <div class="panel">
          <button class="panel-close" aria-label="Close" @click="closePanel">&times;</button>

          <template v-if="activePanel === 'view-orders'">
            <OrdersTable :orders="orders" />
            <p v-if="ordersError" role="alert">{{ ordersError }}</p>
          </template>

          <OrderForm
            v-else-if="activePanel === 'order-food'"
            :is-submitting="isSubmitting"
            :error="ordersError"
            @submit="onPlaceOrder"
          />

          <PantryTable
            v-else-if="activePanel === 'pantry'"
            :items="pantryItems"
            :is-loading="isPantryLoading"
            :error="pantryError"
          />

          <RoomPlanTable
            v-else-if="activePanel === 'room-plan'"
            :rooms="rooms"
            :is-loading="isRoomsLoading"
            :error="roomsError"
          />

          <RejectedRoomsTable
            v-else-if="activePanel === 'rejected-rooms'"
            :rejected-rooms="rejectedRooms"
            :is-loading="isRejectedRoomsLoading"
            :error="rejectedRoomsError"
          />

          <RoomConfigureForm
            v-else-if="activePanel === 'configure-room'"
            :is-submitting="isRoomSubmitting"
            :error="roomsError"
            @submit="onConfigureRoom"
          />

          <RoomReconfigureForm
            v-else-if="activePanel === 'reconfigure-room'"
            :is-submitting="isRoomSubmitting"
            :error="roomsError"
            @submit="onReconfigureRoom"
          />
        </div>
      </div>
    </template>

    <NightTransition v-if="isTransitioningNight && transitionNightNumber !== null" :night="transitionNightNumber" />
    <div v-else-if="isTransitioningNight" class="loading-screen">
      <p>Transitioning to next night...</p>
    </div>
  </main>
</template>

<style scoped>
@import url('https://fonts.googleapis.com/css2?family=Press+Start+2P&display=swap');

.fade-enter-active,
.fade-leave-active {
  transition: opacity 0.8s ease;
}
.fade-enter-from,
.fade-leave-to {
  opacity: 0;
}
.status-corner {
  position: fixed;
  top: 0.5rem;
  left: 0.5rem;
  font-size: 0.75rem;
  opacity: 0.6;
  z-index: 20;
}
.landing {
  position: relative;
  height: 100vh;
  overflow: hidden;
}
.landing-bg {
  display: block;
  width: 100%;
  height: 100%;
  object-fit: cover;
  image-rendering: pixelated;
  image-rendering: -moz-crisp-edges;
  image-rendering: crisp-edges;
}
.landing-prompt {
  position: absolute;
  bottom: 8%;
  left: 50%;
  transform: translateX(-50%);
  margin: 0;
  font-family: 'Press Start 2P', monospace;
  color: #ffffff;
  font-size: 1rem;
  text-shadow: 3px 3px 0 #2e222f;
  pointer-events: none;
  animation: prompt-blink 1.4s steps(2, end) infinite;
}
@keyframes prompt-blink {
  0%,
  49% {
    opacity: 1;
  }
  50%,
  100% {
    opacity: 0;
  }
}
.inn-hotspot {
  all: unset;
  position: absolute;
  left: 42%;
  top: 35%;
  width: 16%;
  height: 33%;
  cursor: pointer;
  outline: none;
}
.sparkle {
  position: absolute;
  width: 10px;
  height: 10px;
  background: #fbb954;
  clip-path: polygon(50% 0%, 65% 35%, 100% 50%, 65% 65%, 50% 100%, 35% 65%, 0% 50%, 35% 35%);
  image-rendering: pixelated;
  pointer-events: none;
  animation: sparkle-twinkle 1.8s steps(2, end) infinite;
}
.sparkle-1 {
  top: 8%;
  left: 15%;
  animation-delay: 0s;
}
.sparkle-2 {
  top: 55%;
  left: 75%;
  width: 7px;
  height: 7px;
  animation-delay: 0.6s;
}
.sparkle-3 {
  top: 78%;
  left: 10%;
  width: 6px;
  height: 6px;
  animation-delay: 1.2s;
}
.inn-hotspot:hover .sparkle {
  animation-duration: 0.9s;
}
@keyframes sparkle-twinkle {
  0%,
  100% {
    opacity: 0;
  }
  50% {
    opacity: 1;
  }
}
.screen {
  min-height: 90vh;
  padding: 1rem;
}
.panel-overlay {
  position: fixed;
  inset: 0;
  z-index: 25;
  display: flex;
  align-items: center;
  justify-content: center;
  background: rgba(46, 34, 47, 0.6);
}
.panel {
  position: relative;
  max-width: 90vw;
  max-height: 85vh;
  overflow-y: auto;
  background: #ab947a;
  border: 6px solid #4c3e24;
  border-radius: 16px;
  padding: 2rem;
  box-shadow: 0 10px 30px rgba(46, 34, 47, 0.6);
  color: #2e222f;
}
.panel-close {
  position: absolute;
  top: 0.75rem;
  right: 0.75rem;
  width: 2.25rem;
  height: 2.25rem;
  border-radius: 50%;
  border: 3px solid #6e2727;
  background: #e6904e;
  color: #ffffff;
  font-size: 1.25rem;
  line-height: 1;
  cursor: pointer;
  box-shadow: 0 3px 0 #4c3e24;
}
.panel-close:hover {
  background: #fbb954;
}
.loading-screen {
  display: flex;
  align-items: center;
  justify-content: center;
  height: 90vh;
  font-size: 1.25rem;
}
</style>
