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
  filesById: { type: Object, default: () => ({}) }, // existence number -> { species, openedAtHearing }, for the travellers who boarded
  waitingFiles: { type: Object, default: () => ({}) }, // "DIMENSION/LANE" -> [{ existenceNumber, species, openedAtHearing }] still waiting there, oldest first, when known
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
// Who queues for which lane: the consulate deduces the lane from the species.
const LANE_SPECIES = { PORTAL: ['quidam', 'pyrophore'], CURRENT: ['plantagenet', 'merfolk'], CONVOY: ['menhir'] }
const SPAWN = [192, 210] // travellers arrive from the bottom of the lane
const BOARD_FADE_SECONDS = 1.4
const BOARD_DELAY_SECONDS = 1.8 // after a hearing, the line has this long to form before the first boarder goes
const BOARD_SOON_SECONDS = 0.4 // when the boarders already stood in line
const BOARD_GAP_SECONDS = 1.1 // between one boarder setting off and the next
const BOARD_LIFT = 14 // px a boarding traveller drifts up while fading

const canvas = ref(null)
let ctx = null
let frameId = null
let lastTime = 0
let images = null
let grid = null
let queue = [] // waiting travellers, first in line first
let leaving = [] // travellers walking to their portal, or fading into it
let boardings = [] // { at, char, door }: boarders still in line, due to set off at that time
let clock = 0 // seconds since the scene started
const lastBoarded = {} // "dimension/lane" -> species of those who boarded at the last hearing
const handedOut = {} // "dimension/lane" -> how many waiting travellers got a species so far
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

// The consulate does not tell who is waiting, only how many per lane: when this browser does not know them either,
// they get a species that queues for that lane, in turn, favouring the species seen boarding that lane last.
function speciesFor(dimension, lane) {
  const key = `${dimension}/${lane}`
  const pool = lastBoarded[key]?.length ? lastBoarded[key] : LANE_SPECIES[lane] ?? Object.keys(SPEEDS)
  handedOut[key] = (handedOut[key] ?? 0) + 1
  return pool[(handedOut[key] - 1) % pool.length]
}

const speciesIn = (species) => {
  const name = String(species ?? '').toLowerCase()
  return name in SPEEDS ? name : ''
}
const speciesOf = (id) => speciesIn(props.filesById[id]?.species)
const laneKey = (lane) => String(lane).toUpperCase()
const waitingAt = (d, lane) => props.waitingFiles[`${DIMENSIONS[d]}/${lane}`] ?? []

// Remembers who boarded at a hearing, so the line that forms next looks like them.
function rememberBoarded(report) {
  report?.crossings.forEach((crossing) => {
    const d = dimensionIndex(crossing.dimension)
    if (d >= 0) lastBoarded[`${d}/${laneKey(crossing.lane)}`] = crossing.boardedTravellers.map(speciesOf).filter(Boolean)
  })
}

// `id` is the traveller's existence number when it is known, so the hearing can find them in the line.
function spawn(dimension, lane, at = SPAWN, species = speciesFor(dimension, lane), id = null) {
  return createCharacter(species, at[0], at[1], { dimension, lane, id, facingLeft: false })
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

// Keeps the line as long as the lanes' waiting counts, per portal and lane. Travellers about to board are not counted.
function syncQueue(instant = false) {
  props.dimensions.forEach((dimension) => {
    const d = dimensionIndex(dimension.dimension)
    if (d < 0) return
    dimension.lanes.forEach((l) => {
      const lane = laneKey(l.lane)
      const inLine = queue.filter((c) => c.dimension === d && c.lane === lane && !c.boarding)
      inLine.slice(l.waitingTravellers).forEach((c) => queue.splice(queue.indexOf(c), 1))
      for (let n = inLine.length; n < l.waitingTravellers && queue.length < SLOTS.length; n++) {
        // The oldest waiting file this browser knows and the line does not show yet, else a guess.
        const named = new Set(queue.map((c) => c.id))
        const file = waitingAt(d, lane).find((f) => !named.has(f.existenceNumber))
        queue.push(file ? spawn(d, lane, SPAWN, speciesIn(file.species) || undefined, file.existenceNumber) : spawn(d, lane))
      }
    })
  })
  assignSlots(instant)
}

const bySeniority = (a, b) => a.openedAtHearing - b.openedAtHearing || (a.id < b.id ? -1 : 1)

// A hearing: everyone it concerns first stands in line in order of seniority (the ones who were not there yet walk
// up to their place), then those it boarded walk to their portal one after the other, in that order. The ones it
// passed over stay in line and step up.
function boardFromHearing(report) {
  report.crossings.forEach((crossing) => {
    const d = dimensionIndex(crossing.dimension)
    if (d < 0) return
    const door = layout.portals[d].door
    const lane = laneKey(crossing.lane)
    const inLine = () => queue.filter((c) => c.dimension === d && c.lane === lane)
    const named = new Set(inLine().map((c) => c.id).filter(Boolean))

    // A line character with no name is a guess about someone who has boarded: it becomes them, looking as it did.
    crossing.boardedTravellers.forEach((id) => {
      if (named.has(id)) return
      const guess = inLine().find((c) => !c.id && !c.boarding)
      if (guess) {
        guess.id = id
        named.add(id)
      }
    })

    const boarded = crossing.boardedTravellers.map((id) => ({
      id,
      species: props.filesById[id]?.species,
      openedAtHearing: props.filesById[id]?.openedAtHearing ?? Infinity,
    }))
    const waiting = waitingAt(d, lane).map((f) => ({ id: f.existenceNumber, species: f.species, openedAtHearing: f.openedAtHearing }))
    const newcomers = [...boarded, ...waiting].filter((n) => !named.has(n.id)).sort(bySeniority)
    newcomers.forEach((n) => {
      if (queue.length < SLOTS.length) queue.push(spawn(d, lane, SPAWN, speciesIn(n.species) || undefined, n.id))
    })
    assignSlots(false)

    lastBoarded[`${d}/${lane}`] = []
    const delay = newcomers.length ? BOARD_DELAY_SECONDS : BOARD_SOON_SECONDS
    crossing.boardedTravellers.forEach((id, i) => {
      const c = inLine().find((x) => x.id === id)
      if (!c) return
      c.boarding = true
      lastBoarded[`${d}/${lane}`].push(c.species)
      boardings.push({ at: clock + delay + i * BOARD_GAP_SECONDS, char: c, door })
    })
  })
}

function startBoarding({ char, door }) {
  if (!queue.includes(char)) return
  queue.splice(queue.indexOf(char), 1)
  char.boarding = false
  walkTo(char, door)
  leaving.push(char)
  assignSlots(false) // the ones behind step up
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
  clock += dt
  const due = boardings.filter((b) => b.at <= clock)
  boardings = boardings.filter((b) => b.at > clock)
  due.forEach(startBoarding)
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
  rememberBoarded(props.lastHearing)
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
