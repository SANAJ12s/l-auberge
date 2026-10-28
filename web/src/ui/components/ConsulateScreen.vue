<script setup>
import { onMounted, ref } from 'vue'
import { useConsulate } from '../composables/useConsulate.js'
import { nightService } from '../../infrastructure/container.js'
import ConsulateScene from './ConsulateScene.vue'
import ConsulateGame from './ConsulateGame.vue'
import HearingTransition from './HearingTransition.vue'

const emit = defineEmits(['leave'])

const { status, dimensions, lastHearing, filesById, waitingFiles, passageFile, hasLookedUp, errors, isLoading, hasLoaded, isBusy, refresh, holdHearing, submitEntryRules, lookUpFile } =
  useConsulate()

const HEARING_MIN_DURATION_MS = 2200
const HEARING_FADE_MS = 500 // the transition's fade-out: the scene shows what the hearing did only once it has cleared
const isHoldingHearing = ref(false)
const hearingNumber = ref(null)

const wait = (ms) => new Promise((resolve) => setTimeout(resolve, ms))

// Like the inn's night: a full-screen card while the hearing is held, then the hall shows what it did.
async function onHoldHearing() {
  hearingNumber.value = (status.value?.currentHearing ?? 0) + 1
  isHoldingHearing.value = true
  const startedAt = Date.now()
  try {
    await holdHearing(async () => {
      await wait(Math.max(0, HEARING_MIN_DURATION_MS - (Date.now() - startedAt)))
      isHoldingHearing.value = false
      await wait(HEARING_FADE_MS)
    })
  } finally {
    isHoldingHearing.value = false // also when the hearing failed
  }
}

// Before the first read, learn from the inn who left it last night: they are the ones the consulate may have waiting.
onMounted(async () => {
  await nightService.getLastNight().catch(() => {})
  refresh()
})
</script>

<template>
  <div class="consulate">
    <!-- Both layers wait for the first load (App's "Entering" card covers it): the scene takes its starting queue and last hearing from it. -->
    <template v-if="hasLoaded">
      <ConsulateScene class="layer" :dimensions="dimensions" :last-hearing="lastHearing" :files-by-id="filesById" :waiting-files="waitingFiles" />
      <ConsulateGame
        :status="status"
        :dimensions="dimensions"
        :last-hearing="lastHearing"
        :passage-file="passageFile"
        :has-looked-up="hasLookedUp"
        :errors="errors"
        :is-loading="isLoading"
        :is-busy="isBusy"
        @refresh="refresh"
        @hold-hearing="onHoldHearing"
        @submit-rules="({ dimension, lanes }) => submitEntryRules(dimension, lanes)"
        @look-up="({ existenceNumber, visit }) => lookUpFile(existenceNumber, visit)"
        @leave="emit('leave')"
      />
    </template>

    <Transition name="fade">
      <HearingTransition v-if="isHoldingHearing" :number="hearingNumber" />
    </Transition>
  </div>
</template>

<style scoped>
.fade-enter-active,
.fade-leave-active {
  transition: opacity 0.5s ease;
}
.fade-enter-from,
.fade-leave-to {
  opacity: 0;
}
.consulate {
  position: fixed;
  inset: 0;
  z-index: 10;
  background: #1b1424;
}
.layer {
  position: fixed;
  inset: 0;
  width: 100%;
  height: 100%;
}
</style>
