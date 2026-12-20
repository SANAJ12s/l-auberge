<script setup>
import { ref } from 'vue'

// Opened on a visitor's first page of the session, folded into a small tag afterwards.
const SEEN_KEY = 'auberge-demo-notice-seen'
const isOpen = ref(sessionStorage.getItem(SEEN_KEY) === null)

function toggle() {
  isOpen.value = !isOpen.value
  sessionStorage.setItem(SEEN_KEY, '1')
}
</script>

<template>
  <aside class="demo-notice" :class="{ open: isOpen }">
    <button class="demo-tag" :aria-expanded="isOpen" @click="toggle">
      {{ isOpen ? 'Close' : 'Shared demo' }}
    </button>
    <div v-if="isOpen" class="demo-body">
      <p>
        This is a public demo of a university project. Every visitor shares the same inn, and everything resets when the
        services fall asleep after 15 quiet minutes.
      </p>
      <p class="demo-credits">
        UI art:
        <a href="https://franuka.itch.io/" target="_blank" rel="noopener noreferrer">RPG UI pack by Franuka</a>
      </p>
    </div>
  </aside>
</template>

<style scoped>
.demo-notice {
  position: fixed;
  left: 0.5rem;
  bottom: 0.5rem;
  z-index: 20;
  max-width: min(90vw, 340px);
  font-size: 12px; /* the text font's native size */
  color: #ffffff;
}

.demo-tag {
  padding: 0.15rem 0.6rem;
  color: #2e222f;
  background: #fbb954;
  border: none;
  box-shadow: 0 0 0 2px #2e222f;
  opacity: 0.75;
  cursor: pointer;
}

.demo-tag:hover,
.demo-tag:focus-visible,
.open .demo-tag {
  opacity: 1;
}

.demo-body {
  margin-top: 0.4rem;
  padding: 0.6rem 0.8rem;
  background: rgba(46, 34, 47, 0.92);
  box-shadow: 0 0 0 2px #fbb954;
}

.demo-body p {
  margin: 0 0 0.4rem;
}

.demo-body p:last-child {
  margin-bottom: 0;
}

.demo-credits a {
  color: #fbb954;
}
</style>
