<script setup>
import { onMounted, onBeforeUnmount, ref, watch } from 'vue'
import layout from '../../assets/inn/layout.json'
import backgroundUrl from '../../assets/inn/background.png'
import fireUrl from '../../assets/inn/fire.png'
import { SPEEDS, byFileName, createCharacter, createWalkGrid, drawCharacter, flicker, glow, loadImage, loadSheets, updateWanderer } from '../scene/pixelScene.js'

const props = defineProps({
  travellers: { type: Array, default: () => [] }, // PresentTraveller list of guests with an ACTIVE stay: one walker each
})

const propUrls = import.meta.glob('../../assets/inn/props/*.png', { eager: true, query: '?url', import: 'default' })
const sheetUrls = import.meta.glob('../../assets/carrefour_sprites/*_sheet.png', { eager: true, query: '?url', import: 'default' })

const [WIDTH, HEIGHT] = layout.size
const FIRE_FRAME_MS = 95

const LIGHT_CENTRE = [192, 115]
const TABLE_CANDLE = [74, 4]

const canvas = ref(null)
let ctx = null
let frameId = null
let lastTime = 0
let images = null
let grid = null
let characters = []

async function loadImages() {
  const urls = byFileName(propUrls)
  const [background, fire, propImgs, sheets] = await Promise.all([
    loadImage(backgroundUrl),
    loadImage(fireUrl),
    Promise.all(layout.props.map((p) => loadImage(urls[p.name]))),
    loadSheets(sheetUrls),
  ])
  return { background, fire, props: Object.fromEntries(layout.props.map((p, i) => [p.name, propImgs[i]])), sheets }
}

// A metamorph has no look of its own: it walks as the form it copied, or as a Quidam (its natural form).
const lookOf = (t) => (t.currentForm == null ? t.species : t.currentForm === 'METAMORPH' ? 'QUIDAM' : t.currentForm)

// Keeps one walker per present traveller: guests who left disappear, new guests appear, the rest keep walking.
// A metamorph that changed form gets a new walker, since its look changed.
function syncCharacters() {
  if (!grid) return
  const guests = new Map(
    props.travellers
      .map((t) => [t.existenceNumber, lookOf(t)?.toLowerCase()])
      .filter(([, species]) => species in SPEEDS),
  )
  characters = characters.filter((c) => guests.get(c.id) === c.species)
  const walking = new Set(characters.map((c) => c.id))
  guests.forEach((species, id) => {
    if (walking.has(id)) return
    const [x, y] = grid.cellCentre(grid.randomCell())
    characters.push(createCharacter(species, x, y, { id }))
  })
}

// ───────────── lighting ─────────────

function lightShaft([x, y, w, h]) {
  const reach = 120
  const slant = 0.45 // shafts fall down and to the right
  const gradient = ctx.createLinearGradient(x, y, x + reach * slant, y + reach)
  gradient.addColorStop(0, 'rgba(170,190,255,0.16)')
  gradient.addColorStop(0.5, 'rgba(170,190,255,0.06)')
  gradient.addColorStop(1, 'rgba(170,190,255,0)')
  ctx.fillStyle = gradient
  ctx.beginPath()
  ctx.moveTo(x, y)
  ctx.lineTo(x + w, y)
  ctx.lineTo(x + w + reach * slant + 8, y + h + reach)
  ctx.lineTo(x + reach * slant - 8, y + h + reach)
  ctx.closePath()
  ctx.fill()
}

function drawLighting(t) {
  ctx.save()

  ctx.globalCompositeOperation = 'multiply'
  const [lx, ly] = LIGHT_CENTRE
  const shade = ctx.createRadialGradient(lx, ly, 0, lx, ly, Math.hypot(lx, ly))
  shade.addColorStop(0, '#fff0d0')
  shade.addColorStop(0.45, '#d7a585')
  shade.addColorStop(1, '#3b2448')
  ctx.fillStyle = shade
  ctx.fillRect(0, 0, WIDTH, HEIGHT)

  ctx.globalCompositeOperation = 'lighter'
  layout.windows.forEach(lightShaft)
  const { fire } = layout
  glow(ctx, fire.x + fire.w / 2, fire.y + fire.h * 0.6, 80 * flicker(t, 0), [255, 140, 50], 0.38 * flicker(t, 1.7))
  layout.sconces.forEach(([x, y], i) => glow(ctx, x, y, 30 * flicker(t, 3 + i), [255, 170, 80], 0.32 * flicker(t, 5 + i)))
  layout.props
    .filter((p) => p.name.startsWith('table'))
    .forEach((p, i) => glow(ctx, p.x + TABLE_CANDLE[0], p.y + TABLE_CANDLE[1], 18 * flicker(t, 9 + i), [255, 190, 100], 0.3 * flicker(t, 11 + i)))

  ctx.restore()
}

// ───────────── frame ─────────────

function draw(t) {
  ctx.drawImage(images.background, 0, 0)

  const { fire } = layout
  const fireFrame = Math.floor((t * 1000) / FIRE_FRAME_MS) % fire.frames
  ctx.drawImage(images.fire, fireFrame * fire.w, 0, fire.w, fire.h, fire.x, fire.y, fire.w, fire.h)

  const drawables = [
    ...layout.props.map((p) => ({ base: p.base, draw: () => ctx.drawImage(images.props[p.name], p.x, p.y) })),
    ...characters.map((c) => ({ base: c.y, draw: () => drawCharacter(ctx, c, images.sheets[c.species], layout.sprite) })),
  ]
  drawables.sort((a, b) => a.base - b.base).forEach((d) => d.draw())

  drawLighting(t)
}

function tick(now) {
  const dt = Math.min((now - lastTime) / 1000, 0.1) // don't teleport after a background tab
  lastTime = now
  characters.forEach((c) => updateWanderer(c, dt, grid))
  draw(now / 1000)
  frameId = requestAnimationFrame(tick)
}

onMounted(async () => {
  ctx = canvas.value.getContext('2d')
  ctx.imageSmoothingEnabled = false
  images = await loadImages()
  if (!canvas.value) return // unmounted while loading
  grid = createWalkGrid({ size: layout.size, floor: layout.floor, blockers: [layout.hearth, ...layout.props.map((p) => p.foot)] })
  syncCharacters()
  lastTime = performance.now()
  frameId = requestAnimationFrame(tick)
})

watch(() => props.travellers, syncCharacters)

onBeforeUnmount(() => {
  if (frameId) cancelAnimationFrame(frameId)
})
</script>

<template>
  <canvas ref="canvas" class="inn-scene" :width="WIDTH" :height="HEIGHT"></canvas>
</template>

<style scoped>
.inn-scene {
  image-rendering: pixelated;
  object-fit: contain;
}
</style>
