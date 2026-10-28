<script setup>
import hallBg from '../../assets/consulat/background.png'

defineProps({
  number: { type: Number, default: null },
})
</script>

<template>
  <div class="hearing-transition">
    <img :src="hallBg" alt="" class="hearing-transition-bg" />
    <div class="flash"></div>
    <div class="hearing-label">
      <p class="hearing-caption">Hearing</p>
      <p class="hearing-number">{{ number }}</p>
    </div>
  </div>
</template>

<style scoped>
.hearing-transition {
  position: fixed;
  inset: 0;
  z-index: 30;
  display: flex;
  align-items: center;
  justify-content: center;
  overflow: hidden;
  background: #1b1424;
}
.hearing-transition-bg {
  position: absolute;
  inset: 0;
  width: 100%;
  height: 100%;
  object-fit: cover;
  image-rendering: pixelated;
  image-rendering: -moz-crisp-edges;
  image-rendering: crisp-edges;
  filter: brightness(0.4);
}
.flash {
  position: absolute;
  inset: 0;
  background: #ffffff;
  animation: flash-fade 1s ease-out forwards;
  pointer-events: none;
}
@keyframes flash-fade {
  0% {
    opacity: 1;
  }
  100% {
    opacity: 0;
  }
}
.hearing-label {
  position: relative;
  text-align: center;
  font-family: var(--font-title-outline);
  color: #ffffff;
  text-shadow:
    4px 4px 0 #2e222f,
    -2px -2px 0 #2e222f,
    2px -2px 0 #2e222f,
    -2px 2px 0 #2e222f;
  animation: pop-in 0.9s ease-out 0.3s both;
}
.hearing-caption {
  margin: 0 0 1.5rem;
  font-size: 40px;
  letter-spacing: 0.4em;
  text-transform: uppercase;
}
.hearing-number {
  margin: 0;
  font-size: 120px;
  color: #fbb954; /* the gold of the book's titles, so it reads as the consulate's counterpart of the night counter */
}
@keyframes pop-in {
  0% {
    opacity: 0;
    transform: scale(0.3);
  }
  60% {
    opacity: 1;
    transform: scale(1.15);
  }
  100% {
    opacity: 1;
    transform: scale(1);
  }
}
</style>
