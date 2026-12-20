<script setup>
import {ref, onMounted} from 'vue'
import {useHeartbeat} from './composables/useHeartbeat.js'
import {useInnState} from './composables/useInnState.js'
import {useOrders} from './composables/useOrders.js'
import {useNight} from './composables/useNight.js'
import {usePantry} from './composables/usePantry.js'
import {useRooms} from './composables/useRooms.js'
import {useRejectedRooms} from './composables/useRejectedRooms.js'
import {useSubscriptions} from './composables/useSubscriptions.js'
import {useLastNight} from './composables/useLastNight.js'
import {useStays} from './composables/useStays.js'
import {useStaff} from './composables/useStaff.js'
import {useAmenities} from './composables/useAmenities.js'
import {useWakeUp} from './composables/useWakeUp.js'
import EnteringPlace from './components/EnteringPlace.vue'
import HeartbeatPanel from './components/HeartbeatPanel.vue'
import InnGame from './components/InnGame.vue'
import ConsulateScreen from './components/ConsulateScreen.vue'
import NightTransition from './components/NightTransition.vue'
import WakeUpScreen from './components/WakeUpScreen.vue'
import DemoNotice from './components/DemoNotice.vue'
import nightBg from '../assets/night_bg.gif'

const {statuses, isLoading: isCheckingHeartbeat, check: checkHeartbeat} = useHeartbeat()
const {phase: wakePhase, statuses: wakeStatuses, wakeUp} = useWakeUp()
const isEnteringAnyway = ref(false)
const {currentNight, error: innStateError, refresh: refreshInnState} = useInnState()
const {
  orders,
  error: ordersError,
  isSubmitting,
  refresh: refreshOrders,
  submit: submitOrder,
} = useOrders()
const {error: nightError, isExecuting, executeNight} = useNight()
const {items: pantryItems, error: pantryError, isLoading: isPantryLoading, refresh: refreshPantry} = usePantry()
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
const {
  subscriptions,
  error: subscriptionsError,
  submitError: subscriptionSubmitError,
  isLoading: isSubscriptionsLoading,
  isSubmitting: isSubscriptionSubmitting,
  refresh: refreshSubscriptions,
  subscribe,
  cancel: cancelSubscription,
} = useSubscriptions()
const {
  summary: lastNight,
  error: lastNightError,
  isLoading: isLastNightLoading,
  refresh: refreshLastNight
} = useLastNight()
const {
  presentTravellers,
  isPresentLoading,
  presentError,
  travellersInInn,
  traveller,
  breakdown,
  hasLookedUp,
  travellerError,
  isTravellerLoading,
  bookError,
  isBooking,
  refreshPresent,
  refreshInInn,
  lookUp,
  bookStay,
} = useStays()

const {
  staff,
  error: staffError,
  hireError,
  isLoading: isStaffLoading,
  isHiring,
  refresh: refreshStaff,
  hire: hireEmployee,
} = useStaff()

const {
  rejectedAmenities,
  rejectedError: rejectedAmenitiesError,
  isRejectedLoading: isRejectedAmenitiesLoading,
  subscribeError: amenityError,
  isSubscribing: isAmenitySubmitting,
  refreshRejected: refreshRejectedAmenities,
  subscribe: subscribeAmenity,
} = useAmenities()

const screen = ref('landing')
const placeCard = ref(null) // { verb, place } while the black "Entering Inn..." or "Leaving Consulate..." card is up
const isTransitioningNight = ref(false)
const transitionNightNumber = ref(null)

const ENTER_MIN_DURATION_MS = 1600
const LEAVE_MIN_DURATION_MS = 800 // leaving is a quick version of entering: nothing to load
const ENTER_FADE_IN_MS = 400 // the card's fade-in (see the .fade transition below): the landing must stay under it until it is opaque
const NIGHT_TRANSITION_MIN_DURATION_MS = 2200

function wait(ms) {
  return new Promise((resolve) => setTimeout(resolve, ms))
}

async function enterInn() {
  placeCard.value = {verb: 'Entering', place: 'Inn'}
  await Promise.all([refreshInnState(), refreshInInn(), wait(ENTER_MIN_DURATION_MS)])
  screen.value = 'inn-menu'
  placeCard.value = null
}

// Like the inn: the card fades in over the landing, and only then does the screen change. The consulate loads its own
// data once it is shown, behind the card.
async function enterConsulate() {
  placeCard.value = {verb: 'Entering', place: 'Consulate'}
  await wait(ENTER_FADE_IN_MS)
  screen.value = 'consulate'
  await wait(ENTER_MIN_DURATION_MS - ENTER_FADE_IN_MS)
  placeCard.value = null
}

// The way out, in the same style and much shorter: the card fades in over the room, the landing takes its place under
// it, and the card fades away.
async function leave(place) {
  if (placeCard.value) return // already moving
  placeCard.value = {verb: 'Leaving', place}
  await wait(ENTER_FADE_IN_MS)
  screen.value = 'landing'
  await wait(LEAVE_MIN_DURATION_MS - ENTER_FADE_IN_MS)
  placeCard.value = null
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

async function onExecuteNight(staffingPolicy) {
  isTransitioningNight.value = true
  try {
    const newNight = await executeNight(staffingPolicy)
    if (newNight !== null) {
      transitionNightNumber.value = newNight
      await Promise.all([
        refreshInnState(),
        refreshOrders(),
        refreshPantry(),
        refreshSubscriptions(),
        refreshLastNight(),
        refreshInInn(),
        refreshStaff(),
        // Room set-ups and reconfigurations are queued: they are applied (or rejected) only when the night runs.
        refreshRooms(),
        refreshRejectedRooms(),
        // Amenities only take effect (or are refused) when the night runs: the bill and the refusals change with it.
        refreshRejectedAmenities(),
        traveller.value ? lookUp(traveller.value.existenceNumber) : refreshPresent(),
        wait(NIGHT_TRANSITION_MIN_DURATION_MS),
      ])
    }
  } finally {
    isTransitioningNight.value = false
    transitionNightNumber.value = null
  }
}

// The hosted services may be asleep: they are woken (behind the waking screen) before the visitor plays.
async function startWakeUp() {
  isEnteringAnyway.value = false
  await wakeUp()
  await checkHeartbeat()
}

onMounted(startWakeUp)
</script>

<template>
  <HeartbeatPanel class="status-corner" :statuses="statuses" :is-loading="isCheckingHeartbeat"/>
  <!-- Landing only: in the inn and the consulate that corner belongs to the books. -->
  <DemoNotice v-if="screen === 'landing'"/>

  <Transition name="fade">
    <WakeUpScreen
        v-if="(wakePhase === 'waking' || wakePhase === 'failed') && !isEnteringAnyway"
        :phase="wakePhase"
        :statuses="wakeStatuses"
        @retry="startWakeUp"
        @continue="isEnteringAnyway = true"
    />
  </Transition>

  <Transition name="fade">
    <EnteringPlace v-if="placeCard" :place="placeCard.place" :verb="placeCard.verb"/>
  </Transition>

  <section v-if="screen === 'landing'" class="landing">
    <!-- The stage covers the screen like the picture does, so the hotspots stay on their buildings at any window shape. -->
    <div class="landing-stage">
      <img :src="nightBg" alt="Floating islands at night" class="landing-bg"/>
      <button class="hotspot inn-hotspot" aria-label="Enter the inn" @click="enterInn">
        <span class="sparkle sparkle-1"></span>
        <span class="sparkle sparkle-2"></span>
        <span class="sparkle sparkle-3"></span>
      </button>
      <button class="hotspot consulate-hotspot" aria-label="Enter the consulate" @click="enterConsulate">
        <span class="sparkle sparkle-1"></span>
        <span class="sparkle sparkle-2"></span>
      </button>
    </div>
    <p class="landing-prompt">Press Inn or Consulate</p>
  </section>

  <main v-else class="screen">
    <template v-if="screen === 'inn-menu'">
      <InnGame
          :current-night="currentNight"
          :inn-state-error="innStateError"
          :is-executing="isExecuting"
          :night-error="nightError"
          :orders="orders"
          :is-ordering="isSubmitting"
          :order-error="ordersError"
          @view-orders="refreshOrders"
          @place-order="onPlaceOrder"
          @next-night="onExecuteNight"
          @pantry="refreshPantry"
          :pantry-items="pantryItems"
          :is-pantry-loading="isPantryLoading"
          :pantry-error="pantryError"
          :rooms="rooms"
          :is-rooms-loading="isRoomsLoading"
          :is-room-submitting="isRoomSubmitting"
          :rooms-error="roomsError"
          :rejected-rooms="rejectedRooms"
          :is-rejected-rooms-loading="isRejectedRoomsLoading"
          :rejected-rooms-error="rejectedRoomsError"
          :subscriptions="subscriptions"
          :is-subscriptions-loading="isSubscriptionsLoading"
          :is-subscription-submitting="isSubscriptionSubmitting"
          :subscriptions-error="subscriptionsError"
          :subscription-submit-error="subscriptionSubmitError"
          :last-night="lastNight"
          :is-last-night-loading="isLastNightLoading"
          :last-night-error="lastNightError"
          :travellers-in-inn="travellersInInn"
          :present-travellers="presentTravellers"
          :is-present-loading="isPresentLoading"
          :present-error="presentError"
          :traveller="traveller"
          :breakdown="breakdown"
          :has-looked-up="hasLookedUp"
          :is-traveller-loading="isTravellerLoading"
          :traveller-error="travellerError"
          :is-booking="isBooking"
          :book-error="bookError"
          :staff="staff"
          :is-staff-loading="isStaffLoading"
          :staff-error="staffError"
          :is-hiring="isHiring"
          :hire-error="hireError"
          :rejected-amenities="rejectedAmenities"
          :is-rejected-amenities-loading="isRejectedAmenitiesLoading"
          :rejected-amenities-error="rejectedAmenitiesError"
          :is-amenity-submitting="isAmenitySubmitting"
          :amenity-error="amenityError"
          @rejected-amenities="refreshRejectedAmenities"
          @subscribe-amenity="subscribeAmenity"
          @staff="refreshStaff"
          @leave="leave('Inn')"
          @hire="hireEmployee"
          @stays="refreshPresent"
          @look-up="lookUp"
          @book-stay="bookStay"
          @last-night="refreshLastNight"
          @subscriptions="refreshSubscriptions"
          @subscribe="subscribe"
          @cancel-subscription="cancelSubscription"
          @room-plan="refreshRooms(); refreshPresent()"
          @rejected-rooms="refreshRejectedRooms"
          @configure-room="onConfigureRoom"
          @reconfigure-room="onReconfigureRoom"
      />
    </template>

    <ConsulateScreen v-if="screen === 'consulate'" @leave="leave('Consulate')"/>

    <NightTransition v-if="isTransitioningNight && transitionNightNumber !== null" :night="transitionNightNumber"/>
    <div v-else-if="isTransitioningNight" class="loading-screen">
      <p>Transitioning to next night...</p>
    </div>
  </main>
</template>

<style scoped>
.fade-enter-active,
.fade-leave-active {
  transition: opacity 0.4s ease;
}

.fade-enter-from,
.fade-leave-to {
  opacity: 0;
}

.status-corner {
  position: fixed;
  top: 0.5rem;
  left: 0.5rem;
  font-size: 12px;
  opacity: 0.6;
  z-index: 20;
}

.landing {
  position: relative;
  height: 100vh;
  overflow: hidden;
}

.landing-stage {
  position: absolute;
  top: 50%;
  left: 50%;
  width: max(100vw, calc(100vh * 16 / 9));
  aspect-ratio: 16 / 9;
  transform: translate(-50%, -50%);
}

.landing-bg {
  display: block;
  width: 100%;
  height: 100%;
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
  font-family: var(--font-title);
  color: #ffffff;
  font-size: 34px;
  text-shadow: 3px 3px 0 #2e222f;
  text-align: center;
  pointer-events: none;
}

.hotspot {
  all: unset;
  position: absolute;
  cursor: pointer;
  outline: none;
}

/* Percentages of the 960 x 540 picture: the house in the middle, the columned building to its right. */
.inn-hotspot {
  left: 45.3%;
  top: 37%;
  width: 9.4%;
  height: 28%;
}

.consulate-hotspot {
  left: 59.4%;
  top: 25.6%;
  width: 12.7%;
  height: 31%;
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

.hotspot:hover .sparkle {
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

.loading-screen {
  display: flex;
  align-items: center;
  justify-content: center;
  height: 90vh;
  font-size: 24px;
}
</style>
