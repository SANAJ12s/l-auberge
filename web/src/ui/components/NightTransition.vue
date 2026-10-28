<script setup>
import nightBg from '../../assets/night bg1.png'

defineProps({
  night: { type: Number, default: null },
})
</script>

<template>
  <div class="night-transition">
    <img :src="nightBg" alt="" class="night-transition-bg" />
    <div class="flash"></div>
    <div class="night-label">
      <p class="night-caption">Night</p>
      <p class="night-number">{{ night }}</p>
    </div>
  </div>
</template>

<style scoped>
.night-transition {
  position: fixed;
  inset: 0;
  z-index: 30;
  display: flex;
  align-items: center;
  justify-content: center;
  overflow: hidden;
  background: #2e222f;
}
.night-transition-bg {
  position: absolute;
  inset: 0;
  width: 100%;
  height: 100%;
  object-fit: cover;
  image-rendering: pixelated;
  image-rendering: -moz-crisp-edges;
  image-rendering: crisp-edges;
  filter: brightness(0.45);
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
.night-label {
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
.night-caption {
  margin: 0 0 1.5rem;
  font-size: 40px; /* 2 x 20 */
  letter-spacing: 0.4em;
  text-transform: uppercase;
}
.night-number {
  margin: 0;
  font-size: 120px; /* 6 x 20 */
  color: #ffffff;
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
