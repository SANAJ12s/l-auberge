<script setup>
import { onMounted, onBeforeUnmount, ref, watch } from 'vue'
import layout from '../../assets/inn/layout.json'
import spriteInfo from '../../assets/carrefour_sprites/sprites.json'
import backgroundUrl from '../../assets/inn/background.png'
import fireUrl from '../../assets/inn/fire.png'

const props = defineProps({
  travellers: { type: Array, default: () => [] }, // PresentTraveller list of guests with an ACTIVE stay: one walker each
})

// Keyed by file name without extension, e.g. table_left / quidam_sheet.
const propUrls = import.meta.glob('../../assets/inn/props/*.png', { eager: true, query: '?url', import: 'default' })
const sheetUrls = import.meta.glob('../../assets/carrefour_sprites/*_sheet.png', { eager: true, query: '?url', import: 'default' })
const byFileName = (urls) => Object.fromEntries(Object.entries(urls).map(([path, url]) => [path.split('/').pop().replace('.png', ''), url]))

const [WIDTH, HEIGHT] = layout.size
const FIRE_FRAME_MS = 95

const GRID = 4 // px per pathfinding cell; a cell's centre is where the feet stand
const FEET_MIN_Y = 106
const FEET_MAX_Y = 212
const OBSTACLE_PAD = 3
const SPEEDS = { quidam: 26, pyrophore: 24, plantagenet: 18, ondin: 22, menhir: 13 } // px/s
const IDLE_SECONDS = [2, 5]

const LIGHT_CENTRE = [192, 115]
// Candle flame inside the table props (generate_inn.py draws it at 74,3..4 on both tables).
const TABLE_CANDLE = [74, 4]

const canvas = ref(null)
let ctx = null
let frameId = null
let lastTime = 0
let images = null
let grid = null
let characters = []

function loadImage(url) {
  return new Promise((resolve, reject) => {
    const img = new Image()
    img.onload = () => resolve(img)
    img.onerror = reject
    img.src = url
  })
}

async function loadImages() {
  const props = byFileName(propUrls)
  const sheets = byFileName(sheetUrls)
  const [background, fire, propImgs, sheetImgs] = await Promise.all([
    loadImage(backgroundUrl),
    loadImage(fireUrl),
    Promise.all(layout.props.map((p) => loadImage(props[p.name]))),
    Promise.all(Object.keys(SPEEDS).map((s) => loadImage(sheets[`${s}_sheet`]))),
  ])
  return {
    background,
    fire,
    props: Object.fromEntries(layout.props.map((p, i) => [p.name, propImgs[i]])),
    sheets: Object.fromEntries(Object.keys(SPEEDS).map((s, i) => [s, sheetImgs[i]])),
  }
}

// ───────────── walkable grid + A* ─────────────

function insidePolygon(x, y, poly) {
  let inside = false
  for (let i = 0, j = poly.length - 1; i < poly.length; j = i++) {
    const [xi, yi] = poly[i]
    const [xj, yj] = poly[j]
    if (yi > y !== yj > y && x < ((xj - xi) * (y - yi)) / (yj - yi) + xi) inside = !inside
  }
  return inside
}

function insideRect(x, y, [x0, y0, x1, y1], pad) {
  return x >= x0 - pad && x <= x1 + pad && y >= y0 - pad && y <= y1 + pad
}

function buildGrid() {
  const cols = Math.floor(WIDTH / GRID)
  const rows = Math.floor(HEIGHT / GRID)
  const blockers = [layout.hearth, ...layout.props.map((p) => p.foot)]
  const walkable = new Uint8Array(cols * rows)
  for (let cy = 0; cy < rows; cy++) {
    for (let cx = 0; cx < cols; cx++) {
      const x = cx * GRID + GRID / 2
      const y = cy * GRID + GRID / 2
      walkable[cy * cols + cx] =
        y >= FEET_MIN_Y &&
        y <= FEET_MAX_Y &&
        insidePolygon(x, y, layout.floor) &&
        !blockers.some((rect) => insideRect(x, y, rect, OBSTACLE_PAD))
    }
  }
  const cells = largestRegion(walkable, cols, rows)
  walkable.fill(0)
  cells.forEach((i) => (walkable[i] = 1))
  return { cols, rows, walkable, cells }
}

// Furniture cuts off a few tiny pockets of floor; keep only the main region so nobody spawns where they can't leave.
function largestRegion(walkable, cols, rows) {
  const seen = new Uint8Array(walkable.length)
  let largest = []
  walkable.forEach((ok, first) => {
    if (!ok || seen[first]) return
    const region = []
    const stack = [first]
    seen[first] = 1
    while (stack.length) {
      const i = stack.pop()
      region.push(i)
      const x = i % cols
      const y = Math.floor(i / cols)
      for (const [dx, dy] of NEIGHBOURS.slice(0, 4)) {
        const nx = x + dx
        const ny = y + dy
        const next = ny * cols + nx
        if (nx < 0 || ny < 0 || nx >= cols || ny >= rows || !walkable[next] || seen[next]) continue
        seen[next] = 1
        stack.push(next)
      }
    }
    if (region.length > largest.length) largest = region
  })
  return largest
}

const cellOf = (x, y) => Math.floor(y / GRID) * grid.cols + Math.floor(x / GRID)
const cellCentre = (i) => [(i % grid.cols) * GRID + GRID / 2, Math.floor(i / grid.cols) * GRID + GRID / 2]

function isWalkablePoint(x, y) {
  if (x < 0 || y < 0 || x >= grid.cols * GRID || y >= grid.rows * GRID) return false
  return grid.walkable[cellOf(x, y)] === 1
}

const NEIGHBOURS = [
  [1, 0, 1],
  [-1, 0, 1],
  [0, 1, 1],
  [0, -1, 1],
  [1, 1, Math.SQRT2],
  [1, -1, Math.SQRT2],
  [-1, 1, Math.SQRT2],
  [-1, -1, Math.SQRT2],
]

// 8-way A* over grid cells; diagonals may not cut a blocked corner. Returns cell indices, or null.
function findPath(start, goal) {
  const { cols, rows, walkable } = grid
  const size = cols * rows
  const cost = new Float32Array(size).fill(Infinity)
  const score = new Float32Array(size).fill(Infinity)
  const cameFrom = new Int32Array(size).fill(-1)
  const closed = new Uint8Array(size)
  const gx = goal % cols
  const gy = Math.floor(goal / cols)
  const heuristic = (i) => {
    const dx = Math.abs((i % cols) - gx)
    const dy = Math.abs(Math.floor(i / cols) - gy)
    return Math.max(dx, dy) + (Math.SQRT2 - 1) * Math.min(dx, dy)
  }

  // Binary min-heap of cell indices ordered by score.
  const heap = [start]
  const push = (i) => {
    heap.push(i)
    for (let c = heap.length - 1; c > 0; ) {
      const p = (c - 1) >> 1
      if (score[heap[p]] <= score[heap[c]]) break
      ;[heap[p], heap[c]] = [heap[c], heap[p]]
      c = p
    }
  }
  const pop = () => {
    const top = heap[0]
    const last = heap.pop()
    if (heap.length) {
      heap[0] = last
      for (let p = 0; ; ) {
        const l = 2 * p + 1
        const r = l + 1
        let m = p
        if (l < heap.length && score[heap[l]] < score[heap[m]]) m = l
        if (r < heap.length && score[heap[r]] < score[heap[m]]) m = r
        if (m === p) break
        ;[heap[p], heap[m]] = [heap[m], heap[p]]
        p = m
      }
    }
    return top
  }

  cost[start] = 0
  score[start] = heuristic(start)
  while (heap.length) {
    const current = pop()
    if (current === goal) {
      const path = [current]
      while (cameFrom[path[0]] !== -1) path.unshift(cameFrom[path[0]])
      return path
    }
    if (closed[current]) continue
    closed[current] = 1
    const cx = current % cols
    const cy = Math.floor(current / cols)
    for (const [dx, dy, step] of NEIGHBOURS) {
      const nx = cx + dx
      const ny = cy + dy
      if (nx < 0 || ny < 0 || nx >= cols || ny >= rows) continue
      const next = ny * cols + nx
      if (!walkable[next] || closed[next]) continue
      if (dx && dy && (!walkable[cy * cols + nx] || !walkable[ny * cols + cx])) continue
      const tentative = cost[current] + step
      if (tentative >= cost[next]) continue
      cost[next] = tentative
      score[next] = tentative + heuristic(next)
      cameFrom[next] = current
      push(next)
    }
  }
  return null
}

function lineIsClear([x0, y0], [x1, y1]) {
  const steps = Math.ceil(Math.hypot(x1 - x0, y1 - y0))
  for (let s = 1; s < steps; s++) {
    if (!isWalkablePoint(x0 + ((x1 - x0) * s) / steps, y0 + ((y1 - y0) * s) / steps)) return false
  }
  return true
}

// Drops grid waypoints that can be skipped in a straight line, so walks aren't staircase-shaped.
function smoothPath(points) {
  const smoothed = [points[0]]
  let anchor = 0
  while (anchor < points.length - 1) {
    let far = points.length - 1
    while (far > anchor + 1 && !lineIsClear(points[anchor], points[far])) far--
    smoothed.push(points[far])
    anchor = far
  }
  return smoothed
}

// ───────────── characters ─────────────

const randomBetween = ([min, max]) => min + Math.random() * (max - min)
const randomCell = () => grid.cells[Math.floor(Math.random() * grid.cells.length)]

function makeCharacter(id, species) {
  const [x, y] = cellCentre(randomCell())
  return {
    id,
    species,
    anim: spriteInfo.species[species],
    speed: SPEEDS[species],
    x,
    y,
    state: 'idle',
    animTime: Math.random() * 1000,
    idleLeft: randomBetween(IDLE_SECONDS),
    path: [],
    facingLeft: Math.random() < 0.5,
  }
}

function startWalk(c) {
  const start = cellOf(c.x, c.y)
  for (let attempt = 0; attempt < 10; attempt++) {
    const goal = randomCell()
    if (goal === start) continue
    const cells = findPath(start, goal)
    if (!cells) continue
    c.path = smoothPath([[c.x, c.y], ...cells.slice(1).map(cellCentre)]).slice(1)
    c.state = 'walk'
    c.animTime = 0
    return
  }
  c.idleLeft = randomBetween(IDLE_SECONDS)
}

function updateCharacter(c, dt) {
  c.animTime += dt * 1000
  if (c.state === 'idle') {
    c.idleLeft -= dt
    if (c.idleLeft <= 0) startWalk(c)
    return
  }
  let travel = c.speed * dt
  while (travel > 0 && c.path.length) {
    const [tx, ty] = c.path[0]
    const dx = tx - c.x
    const dy = ty - c.y
    const dist = Math.hypot(dx, dy)
    if (Math.abs(dx) > 0.01) c.facingLeft = dx < 0
    if (dist <= travel) {
      c.x = tx
      c.y = ty
      c.path.shift()
      travel -= dist
    } else {
      c.x += (dx / dist) * travel
      c.y += (dy / dist) * travel
      travel = 0
    }
  }
  if (!c.path.length) {
    c.state = 'idle'
    c.animTime = 0
    c.idleLeft = randomBetween(IDLE_SECONDS)
  }
}

function drawCharacter(c) {
  const { w, h, foot } = layout.sprite
  const { frames, ms } = c.anim[c.state]
  const frame = Math.floor(c.animTime / ms) % frames
  const row = spriteInfo.rows[c.state]
  const dx = Math.round(c.x) - foot[0]
  const dy = Math.round(c.y) - foot[1]
  if (c.facingLeft) {
    ctx.save()
    ctx.translate(dx + w, dy)
    ctx.scale(-1, 1)
    ctx.drawImage(images.sheets[c.species], frame * w, row * h, w, h, 0, 0, w, h)
    ctx.restore()
  } else {
    ctx.drawImage(images.sheets[c.species], frame * w, row * h, w, h, dx, dy, w, h)
  }
}

// Keeps one walker per present traveller: guests who left disappear, new guests appear, the rest keep walking.
function syncCharacters() {
  if (!grid) return
  const guests = new Map(
    props.travellers
      .map((t) => [t.existenceNumber, t.species?.toLowerCase()])
      .filter(([, species]) => species in SPEEDS),
  )
  characters = characters.filter((c) => guests.get(c.id) === c.species)
  const walking = new Set(characters.map((c) => c.id))
  guests.forEach((species, id) => walking.has(id) || characters.push(makeCharacter(id, species)))
}

// ───────────── lighting ─────────────

// Smooth pseudo-random flicker in roughly 0.75..1.05, different per light via its phase.
const flicker = (t, phase) => 0.9 + 0.08 * Math.sin(t * 7.3 + phase) + 0.05 * Math.sin(t * 13.1 + phase * 2.7) + 0.03 * Math.sin(t * 23.7 + phase * 1.3)

function glow(x, y, radius, [r, g, b], alpha) {
  const gradient = ctx.createRadialGradient(x, y, 0, x, y, radius)
  gradient.addColorStop(0, `rgba(${r},${g},${b},${alpha})`)
  gradient.addColorStop(0.4, `rgba(${r},${g},${b},${alpha * 0.35})`)
  gradient.addColorStop(1, `rgba(${r},${g},${b},0)`)
  ctx.fillStyle = gradient
  ctx.fillRect(x - radius, y - radius, radius * 2, radius * 2)
}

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
  glow(fire.x + fire.w / 2, fire.y + fire.h * 0.6, 80 * flicker(t, 0), [255, 140, 50], 0.38 * flicker(t, 1.7))
  layout.sconces.forEach(([x, y], i) => glow(x, y, 30 * flicker(t, 3 + i), [255, 170, 80], 0.32 * flicker(t, 5 + i)))
  layout.props
    .filter((p) => p.name.startsWith('table'))
    .forEach((p, i) => glow(p.x + TABLE_CANDLE[0], p.y + TABLE_CANDLE[1], 18 * flicker(t, 9 + i), [255, 190, 100], 0.3 * flicker(t, 11 + i)))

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
    ...characters.map((c) => ({ base: c.y, draw: () => drawCharacter(c) })),
  ]
  drawables.sort((a, b) => a.base - b.base).forEach((d) => d.draw())

  drawLighting(t)
}

function tick(now) {
  const dt = Math.min((now - lastTime) / 1000, 0.1) // don't teleport after a background tab
  lastTime = now
  characters.forEach((c) => updateCharacter(c, dt))
  draw(now / 1000)
  frameId = requestAnimationFrame(tick)
}

onMounted(async () => {
  ctx = canvas.value.getContext('2d')
  ctx.imageSmoothingEnabled = false
  images = await loadImages()
  if (!canvas.value) return // unmounted while loading
  grid = buildGrid()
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
