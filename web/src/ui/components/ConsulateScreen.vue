<script setup>
import { onMounted } from 'vue'
import { useConsulate } from '../composables/useConsulate.js'
import ConsulateScene from './ConsulateScene.vue'
import ConsulateGame from './ConsulateGame.vue'

const emit = defineEmits(['leave'])

const { status, dimensions, lastHearing, passageFile, hasLookedUp, errors, isLoading, hasLoaded, isBusy, refresh, holdHearing, submitEntryRules, lookUpFile } =
  useConsulate()

onMounted(refresh)
</script>

<template>
  <div class="consulate">
    <!-- Both layers wait for the first load: the scene takes its starting queue and last hearing from it. -->
    <template v-if="hasLoaded">
      <ConsulateScene class="layer" :dimensions="dimensions" :last-hearing="lastHearing" />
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
        @hold-hearing="holdHearing"
        @submit-rules="({ dimension, lanes }) => submitEntryRules(dimension, lanes)"
        @look-up="({ existenceNumber, visit }) => lookUpFile(existenceNumber, visit)"
        @leave="emit('leave')"
      />
    </template>
    <p v-else class="loading">Entering the consulate...</p>
  </div>
</template>

<style scoped>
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
.loading {
  position: absolute;
  inset: 0;
  display: flex;
  align-items: center;
  justify-content: center;
  margin: 0;
  font-family: var(--font-title);
  font-size: 34px;
  color: #fbb954;
}
</style>
