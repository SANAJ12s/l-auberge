<script setup>
import { computed } from 'vue'
import nightBg from '../../assets/night_bg.gif'

const props = defineProps({
  phase: { type: String, required: true }, // waking | failed
  statuses: { type: Array, default: () => [] },
})
defineEmits(['retry', 'continue'])

const SERVICES = [
  { name: 'inn', label: 'The inn' },
  { name: 'consulate', label: 'The consulate' },
]

const rows = computed(() =>
  SERVICES.map(({ name, label }) => ({
    label,
    isUp: props.statuses.find((status) => status.name === name)?.isUp ?? false,
  })),
)
</script>

<template>
  <div class="wake-up" role="status" aria-live="polite">
    <img :src="nightBg" alt="" class="wake-up-bg" />
    <div class="wake-up-card">
      <h1 class="wake-up-title">L'Auberge</h1>

      <template v-if="phase === 'failed'">
        <p class="wake-up-message">The lanterns stay dark.</p>
        <p class="wake-up-detail">
          The services did not wake up. They may be restarting, or the free hosting may be out of hours for the month.
        </p>
      </template>
      <template v-else>
        <p class="wake-up-message">
          Waking the innkeepers<span class="dots"><span>.</span><span>.</span><span>.</span></span>
        </p>
        <p class="wake-up-detail">This demo sleeps when nobody visits. Waking it up takes about a minute.</p>
      </template>

      <ul class="wake-up-services">
        <li v-for="row in rows" :key="row.label" :class="{ awake: row.isUp }">
          <span class="lantern" aria-hidden="true"></span>
          {{ row.label }}: {{ row.isUp ? 'awake' : phase === 'failed' ? 'asleep' : 'waking' }}
        </li>
      </ul>

      <div v-if="phase === 'failed'" class="wake-up-actions">
        <button class="pixel-button" @click="$emit('retry')">Try again</button>
        <button class="pixel-link" @click="$emit('continue')">Enter anyway</button>
      </div>

      <p class="wake-up-notice">
        Shared demo: every visitor plays in the same inn, and everything is reset whenever the services go back to sleep.
      </p>
    </div>
  </div>
</template>

<style scoped>
.wake-up {
  position: fixed;
  inset: 0;
  z-index: 50;
  display: flex;
  align-items: center;
  justify-content: center;
  overflow: hidden;
  background: #2e222f;
}

.wake-up-bg {
  position: absolute;
  inset: 0;
  width: 100%;
  height: 100%;
  object-fit: cover;
  filter: brightness(0.45);
  image-rendering: pixelated;
  image-rendering: -moz-crisp-edges;
  image-rendering: crisp-edges;
}

.wake-up-card {
  position: relative;
  width: min(92vw, 760px);
  padding: 2rem 2.5rem;
  text-align: center;
  color: #ffffff;
  background: rgba(46, 34, 47, 0.88);
  border: 4px solid #fbb954;
  box-shadow:
    0 0 0 4px #2e222f,
    8px 8px 0 4px rgba(0, 0, 0, 0.5);
}

.wake-up-title {
  margin: 0 0 1rem;
  font-family: var(--font-title-outline);
  font-size: 60px; /* 3 x 20 */
  color: #fbb954;
  text-shadow: 4px 4px 0 #2e222f;
}

.wake-up-message {
  margin: 0 0 0.5rem;
  font-family: var(--font-title);
  font-size: 34px; /* 2 x 17 */
}

.wake-up-detail {
  margin: 0 0 1.25rem;
  opacity: 0.85;
}

.wake-up-services {
  display: inline-flex;
  flex-direction: column;
  gap: 0.25rem;
  margin: 0 0 1.25rem;
  padding: 0;
  list-style: none;
  text-align: left;
}

.lantern {
  display: inline-block;
  width: 12px;
  height: 12px;
  margin-right: 0.5rem;
  background: #7f708a;
  box-shadow: 0 0 0 2px #2e222f;
  animation: flicker 1.2s steps(2, end) infinite;
}

.awake .lantern {
  background: #fbb954;
  box-shadow:
    0 0 0 2px #2e222f,
    0 0 12px 2px rgba(251, 185, 84, 0.7);
  animation: none;
}

.wake-up-actions {
  display: flex;
  gap: 1.5rem;
  align-items: center;
  justify-content: center;
  margin-bottom: 1.25rem;
}

.pixel-button {
  padding: 0.35rem 1.25rem;
  color: #2e222f;
  background: #fbb954;
  border: none;
  box-shadow:
    0 0 0 4px #2e222f,
    4px 4px 0 4px rgba(0, 0, 0, 0.5);
  cursor: pointer;
}

.pixel-button:hover,
.pixel-button:focus-visible {
  background: #ffd27a;
}

.pixel-link {
  padding: 0;
  color: #ffffff;
  background: none;
  border: none;
  text-decoration: underline;
  opacity: 0.8;
  cursor: pointer;
}

.wake-up-notice {
  margin: 0;
  padding-top: 1rem;
  border-top: 2px dashed rgba(251, 185, 84, 0.5);
  font-size: 24px;
  color: #fbb954;
}

.dots span {
  display: inline-block;
  opacity: 0;
  animation: dot-blink 1.2s steps(1, end) infinite;
}
.dots span:nth-child(2) {
  animation-delay: 0.2s;
}
.dots span:nth-child(3) {
  animation-delay: 0.4s;
}

@keyframes dot-blink {
  0%,
  20% {
    opacity: 0;
  }
  50% {
    opacity: 1;
  }
  100% {
    opacity: 0;
  }
}

@keyframes flicker {
  0%,
  100% {
    opacity: 0.4;
  }
  50% {
    opacity: 1;
  }
}

@media (max-width: 600px) {
  .wake-up-card {
    padding: 1.25rem;
  }
  .wake-up-title {
    font-size: 40px;
  }
  .wake-up-message {
    font-size: 17px;
  }
}
</style>
