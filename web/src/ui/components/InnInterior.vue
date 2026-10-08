<script setup>
import { ref, onMounted } from 'vue'

const canvasRef = ref(null)

function px(ctx, x, y, w, h, color) {
  ctx.fillStyle = color
  ctx.fillRect(x, y, w, h)
}

function drawCeiling(ctx, width) {
  px(ctx, 0, 0, width, 5, '#2e1d12')
  for (let x = 4; x < width; x += 14) {
    px(ctx, x, 0, 2, 5, '#1c1108')
  }
}

function drawWall(ctx, x, y, w, h) {
  px(ctx, x, y, w, h, '#5a3a29')
  for (let lx = x; lx < x + w; lx += 12) {
    px(ctx, lx, y, 1, h, '#3e2818')
  }
  for (let ly = y; ly < y + h; ly += 8) {
    px(ctx, x, ly, w, 1, '#4a301f')
  }
}

function drawStoneWall(ctx, x, y, w, h) {
  px(ctx, x, y, w, h, '#4a4a4a')
  let row = 0
  for (let ly = y; ly < y + h; ly += 4) {
    const offset = row % 2 === 0 ? 0 : 4
    for (let lx = x + offset; lx < x + w; lx += 8) {
      px(ctx, lx, ly, 7, 3, '#5c5c5c')
    }
    row++
  }
}

function drawFloor(ctx, x, y, w, h) {
  px(ctx, x, y, w, h, '#8a5a35')
  for (let ly = y; ly < y + h; ly += 4) {
    px(ctx, x, ly, w, 1, '#6e4527')
  }
  for (let lx = x; lx < x + w; lx += 8) {
    px(ctx, lx, y, 1, h, '#6e4527')
  }
}

function drawWindow(ctx, x, y) {
  px(ctx, x - 1, y - 1, 14, 18, '#2a1a0f')
  px(ctx, x, y, 12, 16, '#1b2a44')
  px(ctx, x + 2, y + 2, 4, 5, '#3a5a8a')
  px(ctx, x + 7, y + 3, 3, 4, '#3a5a8a')
  px(ctx, x + 5, y, 1, 16, '#2a1a0f')
  px(ctx, x, y + 8, 12, 1, '#2a1a0f')
  px(ctx, x + 3, y + 10, 2, 2, '#ffe9a3')
}

function drawFireplace(ctx, x, y) {
  px(ctx, x, y, 28, 30, '#6b6b6b')
  px(ctx, x - 2, y - 3, 32, 4, '#4d4d4d')
  for (let i = 0; i < 12; i++) {
    px(ctx, x + 2 + (i % 4) * 6, y + 2 + Math.floor(i / 4) * 5, 5, 4, '#5a5a5a')
  }
  px(ctx, x + 5, y + 8, 18, 20, '#221a14')
  px(ctx, x + 6, y + 25, 16, 2, '#3e2818')
  px(ctx, x + 8, y + 23, 3, 2, '#5a3518')
  px(ctx, x + 14, y + 23, 4, 2, '#5a3518')
  px(ctx, x + 9, y + 18, 3, 7, '#ff8f1f')
  px(ctx, x + 13, y + 14, 3, 11, '#ffcc33')
  px(ctx, x + 18, y + 18, 3, 7, '#ff6611')
  px(ctx, x + 14, y + 22, 4, 3, '#ffe28a')
  px(ctx, x + 4, y - 8, 20, 6, '#3e2818')
  px(ctx, x + 6, y - 7, 5, 4, '#5a3518')
  px(ctx, x + 14, y - 7, 5, 4, '#5a3518')
}

function drawChandelier(ctx, x, y) {
  px(ctx, x + 6, y, 1, 10, '#2a2a2a')
  px(ctx, x, y + 10, 14, 2, '#3a2a1a')
  px(ctx, x + 1, y + 12, 2, 4, '#ffcc55')
  px(ctx, x + 6, y + 12, 2, 4, '#ffcc55')
  px(ctx, x + 11, y + 12, 2, 4, '#ffcc55')
}

function drawBookshelf(ctx, x, y) {
  px(ctx, x, y, 22, 26, '#3e2818')
  for (let row = 0; row < 3; row++) {
    px(ctx, x + 1, y + 1 + row * 8, 20, 6, '#2a1a0f')
    const colors = ['#8a2a2a', '#2a5a3a', '#3a3a7a', '#7a5a2a', '#5a2a5a']
    for (let i = 0; i < 6; i++) {
      px(ctx, x + 2 + i * 3, y + 2 + row * 8, 2, 4, colors[(i + row) % colors.length])
    }
  }
}

function drawWeaponRack(ctx, x, y) {
  px(ctx, x, y, 3, 20, '#8a8a8a')
  px(ctx, x - 4, y - 2, 11, 2, '#3e2818')
  px(ctx, x + 4, y, 3, 18, '#8a8a8a')
  px(ctx, x - 2, y + 16, 9, 2, '#5a3518')
}

function drawBarrel(ctx, x, y) {
  px(ctx, x, y, 10, 14, '#7a4a25')
  px(ctx, x, y + 2, 10, 1, '#3e2818')
  px(ctx, x, y + 6, 10, 1, '#3e2818')
  px(ctx, x, y + 10, 10, 1, '#3e2818')
}

function drawCrate(ctx, x, y) {
  px(ctx, x, y, 10, 10, '#8a5a35')
  px(ctx, x, y, 10, 1, '#5a3518')
  px(ctx, x, y + 9, 10, 1, '#5a3518')
  px(ctx, x, y, 1, 10, '#5a3518')
  px(ctx, x + 9, y, 1, 10, '#5a3518')
  px(ctx, x + 1, y + 4, 8, 1, '#5a3518')
}

function drawStairs(ctx, x, y, steps) {
  for (let i = 0; i < steps; i++) {
    px(ctx, x + i * 6, y - i * 5, 12, 5 + i * 5, '#6e4527')
    px(ctx, x + i * 6, y - i * 5, 12, 1, '#3e2818')
  }
  px(ctx, x, y - steps * 5, 4, steps * 5 + 5, '#3e2818')
}

function drawChair(ctx, x, y) {
  px(ctx, x, y, 8, 2, '#5a3518')
  px(ctx, x + 1, y + 2, 1, 5, '#3e2818')
  px(ctx, x + 6, y + 2, 1, 5, '#3e2818')
  px(ctx, x, y - 6, 2, 6, '#5a3518')
}

function drawTableScene(ctx, x, y, w) {
  px(ctx, x, y, w, 4, '#7a4a25')
  px(ctx, x + 2, y + 4, 2, 9, '#5a3518')
  px(ctx, x + w - 4, y + 4, 2, 9, '#5a3518')
  px(ctx, x + 4, y - 4, 4, 4, '#caa15a')
  px(ctx, x + 5, y - 5, 2, 1, '#e8c27a')
  px(ctx, x + w - 10, y - 4, 4, 4, '#caa15a')
  px(ctx, x + w - 9, y - 5, 2, 1, '#e8c27a')
  px(ctx, x + w / 2 - 3, y - 3, 6, 3, '#d8d0c0')
  px(ctx, x + w / 2 - 2, y - 2, 1, 1, '#b8722a')
  px(ctx, x + w / 2 + 1, y - 2, 1, 1, '#b8722a')
}

function drawPerson(ctx, x, y, shirt) {
  px(ctx, x + 2, y, 3, 3, '#e0b088')
  px(ctx, x + 1, y + 3, 5, 6, shirt)
  px(ctx, x + 1, y + 9, 2, 4, '#3e2818')
  px(ctx, x + 4, y + 9, 2, 4, '#3e2818')
}

function drawCobweb(ctx, x, y, flip) {
  const dir = flip ? -1 : 1
  ctx.strokeStyle = 'rgba(220,220,220,0.4)'
  ctx.lineWidth = 0.5
  ctx.beginPath()
  for (let i = 1; i <= 3; i++) {
    ctx.moveTo(x, y)
    ctx.lineTo(x + dir * i * 3, y + i * 3)
  }
  ctx.moveTo(x, y + 6)
  ctx.lineTo(x + dir * 6, y)
  ctx.stroke()
}

function drawRug(ctx, x, y, w) {
  px(ctx, x, y, w, 7, '#8a2a2a')
  px(ctx, x + 2, y + 1, w - 4, 5, '#a33a3a')
  px(ctx, x + 4, y + 2, w - 8, 3, '#8a2a2a')
}

function draw(ctx, width, height) {
  const wallHeight = 44

  drawCeiling(ctx, width)
  drawWall(ctx, 0, 5, width, wallHeight - 5)
  drawFloor(ctx, 0, wallHeight, width, height - wallHeight)

  drawStoneWall(ctx, 58, wallHeight - 24, 24, 24)
  drawFireplace(ctx, 60, wallHeight - 16)

  drawWindow(ctx, 8, 12)
  drawWindow(ctx, 30, 12)
  drawWindow(ctx, 150, 12)

  drawChandelier(ctx, 96, 6)
  drawChandelier(ctx, 140, 8)

  drawBookshelf(ctx, 170, wallHeight - 30)
  drawWeaponRack(ctx, 120, wallHeight - 26)

  drawCobweb(ctx, 4, 6, false)
  drawCobweb(ctx, width - 6, 6, true)

  drawStairs(ctx, 152, height - 6, 5)

  drawRug(ctx, 60, wallHeight + 8, 28)

  drawTableScene(ctx, 14, wallHeight + 26, 24)
  drawChair(ctx, 10, wallHeight + 26)
  drawChair(ctx, 32, wallHeight + 26)
  drawPerson(ctx, 10, wallHeight + 14, '#7a2a2a')

  drawTableScene(ctx, 100, wallHeight + 30, 26)
  drawChair(ctx, 96, wallHeight + 30)
  drawChair(ctx, 120, wallHeight + 30)
  drawPerson(ctx, 121, wallHeight + 18, '#2a4a7a')
  drawPerson(ctx, 97, wallHeight + 18, '#3a6a3a')

  drawTableScene(ctx, 150, wallHeight + 20, 22)

  drawBarrel(ctx, 4, height - 20)
  drawBarrel(ctx, 16, height - 22)
  drawCrate(ctx, 4, height - 34)
  drawCrate(ctx, 15, height - 34)

  drawBarrel(ctx, 186, height - 24)
  drawCrate(ctx, 186, height - 36)
}

onMounted(() => {
  const canvas = canvasRef.value
  const ctx = canvas.getContext('2d')
  ctx.imageSmoothingEnabled = false
  draw(ctx, canvas.width, canvas.height)
})
</script>

<template>
  <canvas ref="canvasRef" width="200" height="120" class="inn-interior"></canvas>
</template>

<style scoped>
.inn-interior {
  position: fixed;
  inset: 0;
  z-index: -1;
  width: 100vw;
  height: 100vh;
  object-fit: cover;
  image-rendering: pixelated;
  image-rendering: -moz-crisp-edges;
  image-rendering: crisp-edges;
}
</style>
