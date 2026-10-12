<template>
  <div class="entering-inn">
    <p class="entering-text">
      Entering Inn<span class="dots"><span>.</span><span>.</span><span>.</span></span>
    </p>
  </div>
</template>

<style scoped>
@import url('https://fonts.googleapis.com/css2?family=Press+Start+2P&display=swap');

.entering-inn {
  position: fixed;
  inset: 0;
  z-index: 40;
  display: flex;
  align-items: center;
  justify-content: center;
  background: #000000;
}
.entering-text {
  margin: 0;
  font-family: 'Press Start 2P', monospace;
  color: #ffffff;
  font-size: 1.5rem;
  letter-spacing: 0.1em;
}
.dots span {
  display: inline-block;
  opacity: 0;
  animation: dot-blink 1.2s steps(1, end) infinite;
}
.dots span:nth-child(1) {
  animation-delay: 0s;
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
</style>
