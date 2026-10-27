<script setup>
import { onMounted, onBeforeUnmount, ref, watch } from 'vue'
import layout from '../../assets/consulat/layout.json'
import backgroundUrl from '../../assets/consulat/background.png'
import portalsUrl from '../../assets/consulat/portals.png'
import {
  SPEEDS,
  byFileName,
  createCharacter,
  createWalkGrid,
  drawCharacter,
  flicker,
  glow,
  hexToRgb,
  loadImage,
  loadSheets,
  setPath,
  stepAlongPath,
} from '../scene/pixelScene.js'

const props = defineProps({
  dimensions: { type: Array, default: () => [] }, // Dimension list: each lane says how many travellers wait for that portal
  lastHearing: { type: Object, default: null }, // HearingReport: who boarded through which portal
})

const propUrls = import.meta.glob('../../assets/consulat/props/*.png', { eager: true, query: '?url', import: 'default' })
const sheetUrls = import.meta.glob('../../assets/carrefour_sprites/*_sheet.png', { eager: true, query: '?url', import: 'default' })

const [WIDTH, HEIGHT] = layout.size
const PORTAL_FRAME_MS = 120
// Same order as layout.json "portals" (the file spells Hylée with a broken accent, so it is not used for matching).
const DIMENSIONS = ['SALARIA', 'BOUCANIA', 'HYLEE', 'NIMBE', 'NOCTAMBULIE', 'TESSELLE']
const PORTAL_RGB = layout.portals.map((p) => hexToRgb(p.color))
const LIGHT_CENTRE = [192, 90]

// Queue: down the velvet lane, then on the benches' floor space.
const LANE_SLOTS = [162, 171, 180, 189, 198, 207].map((y) => [192, y])
const BENCH_SLOTS = [[60, 190], [78, 190], [96, 190], [284, 190], [302, 190], [320, 190]]
const SLOTS = [...LANE_SLOTS, ...BENCH_SLOTS]
const SPAWN = [192, 210] // travellers arrive from the bottom of the lane
const BOARD_FADE_SECONDS = 1.4
const BOARD_LIFT = 14 // px a boarding traveller drifts up while fading

const canvas = ref(null)
let ctx = null
let frameId = null
let lastTime = 0
let images = null
let grid = null
let queue = [] // waiting travellers, first in line first
let leaving = [] // travellers walking to their portal, or fading into it
let nextSpecies = 0
let seenHearing = 0

async function loadImages() {
  const urls = byFileName(propUrls)
  const [background, portals, propImgs, sheets] = await Promise.all([
    loadImage(backgroundUrl),
    loadImage(portalsUrl),
    Promise.all(layout.props.map((p) => loadImage(urls[p.name]))),
    loadSheets(sheetUrls),
  ])
  return { background, portals, props: Object.fromEntries(layout.props.map((p, i) => [p.name, propImgs[i]])), sheets }
}

// ───────────── queue ─────────────

const normalise = (name) => String(name).normalize('NFD').replace(/[\u0300-\u036f]/g, '').toUpperCase()
const dimensionIndex = (name) => DIMENSIONS.indexOf(normalise(name))

function spawn(dimension, at = SPAWN) {
  // The consulate does not tell who is waiting, only how many: species are handed out in turn.
  const species = Object.keys(SPEEDS)[nextSpecies++ % Object.keys(SPEEDS).length]
  return createCharacter(species, at[0], at[1], { dimension, facingLeft: false })
}

function walkTo(c, point) {
  setPath(c, grid.route([c.x, c.y], point) ?? [])
}

// Everyone steps up to the slot matching their place in line.
function assignSlots(instant) {
  queue.forEach((c, i) => {
    if (c.slot === i) return
    c.slot = i
    const [x, y] = SLOTS[i]
    if (instant) {
      c.x = x
      c.y = y
    } else {
      walkTo(c, [x, y])
    }
  })
}

// Keeps the line as long as the lanes' waiting counts, per portal.
function syncQueue(instant = false) {
  const waiting = DIMENSIONS.map((name) =>
    props.dimensions.filter((d) => normalise(d.dimension) === name).reduce((sum, d) => sum + d.lanes.reduce((n, l) => n + l.waitingTravellers, 0), 0),
  )
  waiting.forEach((count, d) => {
    const inLine = queue.filter((c) => c.dimension === d)
    inLine.slice(count).forEach((c) => queue.splice(queue.indexOf(c), 1))
    for (let n = inLine.length; n < count && queue.length < SLOTS.length; n++) queue.push(spawn(d))
  })
  assignSlots(instant)
}

// A hearing sends the travellers it boarded through their portals: walk to the door, then fade into the arch.
function boardFromHearing(report) {
  report.crossings.forEach((crossing) => {
    const d = dimensionIndex(crossing.dimension)
    if (d < 0) return
    const door = layout.portals[d].door
    const waiting = queue.filter((c) => c.dimension === d)
    for (let n = 0; n < crossing.boardedTravellers.length; n++) {
      const c = waiting[n] ?? spawn(d) // the consulate boarded someone the line did not show yet
      if (queue.includes(c)) queue.splice(queue.indexOf(c), 1)
      walkTo(c, door)
      leaving.push(c)
    }
  })
}

function onData() {
  if (!grid) return
  const number = props.lastHearing?.number ?? 0
  if (number > seenHearing) {
    seenHearing = number
    boardFromHearing(props.lastHearing)
  }
  syncQueue()
}

// ───────────── update ─────────────

// A leaving traveller starts fading (`fade` = seconds so far) once it reaches the door, or at once when it has no route.
function updateTraveller(c, dt, isLeaving) {
  c.animTime += dt * 1000
  if (c.fade != null) {
    c.fade += dt
    return
  }
  const arrived = stepAlongPath(c, dt)
  if (isLeaving && (arrived || c.state === 'idle')) c.fade = 0
}

function update(dt) {
  queue.forEach((c) => updateTraveller(c, dt, false))
  leaving.forEach((c) => updateTraveller(c, dt, true))
  leaving = leaving.filter((c) => c.fade == null || c.fade < BOARD_FADE_SECONDS)
}

// ───────────── lighting ─────────────

function drawLighting(t) {
  ctx.save()

  ctx.globalCompositeOperation = 'multiply'
  const [lx, ly] = LIGHT_CENTRE
  const shade = ctx.createRadialGradient(lx, ly, 0, lx, ly, 270)
  shade.addColorStop(0, '#f6f8ff')
  shade.addColorStop(0.5, '#b8c3dd')
  shade.addColorStop(1, '#475476')
  ctx.fillStyle = shade
  ctx.fillRect(0, 0, WIDTH, HEIGHT)

  ctx.globalCompositeOperation = 'lighter'
  layout.portals.forEach(({ door }, i) => {
    const pulse = 0.5 + 0.5 * Math.sin(t * 1.1 + i * 1.3) // slow
    glow(ctx, door[0], 70, 44, PORTAL_RGB[i], 0.2 + 0.16 * pulse)
    ctx.save() // a flatter pool of light on the floor at the door
    ctx.translate(door[0], door[1])
    ctx.scale(1, 0.35)
    glow(ctx, 0, 0, 34, PORTAL_RGB[i], 0.22 + 0.14 * pulse)
    ctx.restore()
  })
  layout.sconces.forEach(([x, y], i) => glow(ctx, x, y, 22 * flicker(t, i * 2), [215, 228, 255], 0.3 * flicker(t, i * 2 + 1)))

  ctx.restore()
}

// ───────────── frame ─────────────

function drawTraveller(c) {
  const alpha = c.fade ? Math.max(0, 1 - c.fade / BOARD_FADE_SECONDS) : 1
  const lift = c.fade ? BOARD_LIFT * Math.min(1, c.fade / BOARD_FADE_SECONDS) : 0
  drawCharacter(ctx, c, images.sheets[c.species], layout.sprite, { alpha, lift })
  // A dot in the colour of the portal they are waiting for.
  const [r, g, b] = PORTAL_RGB[c.dimension]
  const x = Math.round(c.x) - 1
  const y = Math.round(c.y - lift) - 34
  ctx.save()
  ctx.globalAlpha = alpha
  ctx.fillStyle = '#2e222f'
  ctx.fillRect(x - 1, y - 1, 5, 5)
  ctx.fillStyle = `rgb(${r},${g},${b})`
  ctx.fillRect(x, y, 3, 3)
  ctx.restore()
}

function draw(t) {
  ctx.drawImage(images.background, 0, 0)

  const frame = Math.floor((t * 1000) / PORTAL_FRAME_MS) % layout.portal_frames
  layout.portals.forEach((p, i) => ctx.drawImage(images.portals, frame * p.w, i * p.h, p.w, p.h, p.x, p.y, p.w, p.h))

  const drawables = [
    ...layout.props.map((p) => ({ base: p.base, draw: () => ctx.drawImage(images.props[p.name], p.x, p.y) })),
    ...[...queue, ...leaving].map((c) => ({ base: c.y, draw: () => drawTraveller(c) })),
  ]
  drawables.sort((a, b) => a.base - b.base).forEach((d) => d.draw())

  drawLighting(t)
}

function tick(now) {
  const dt = Math.min((now - lastTime) / 1000, 0.1) // don't teleport after a background tab
  lastTime = now
  update(dt)
  draw(now / 1000)
  frameId = requestAnimationFrame(tick)
}

onMounted(async () => {
  ctx = canvas.value.getContext('2d')
  ctx.imageSmoothingEnabled = false
  images = await loadImages()
  if (!canvas.value) return // unmounted while loading
  grid = createWalkGrid({ size: layout.size, floor: layout.floor, blockers: layout.props.map((p) => p.foot) })
  seenHearing = props.lastHearing?.number ?? 0 // hearings held before the scene opened are not replayed
  syncQueue(true)
  lastTime = performance.now()
  frameId = requestAnimationFrame(tick)
})

watch(() => [props.dimensions, props.lastHearing], onData)

onBeforeUnmount(() => {
  if (frameId) cancelAnimationFrame(frameId)
})
</script>

<template>
  <canvas ref="canvas" class="consulate-scene" :width="WIDTH" :height="HEIGHT"></canvas>
</template>

<style scoped>
.consulate-scene {
  image-rendering: pixelated;
  object-fit: contain;
}
</style>
