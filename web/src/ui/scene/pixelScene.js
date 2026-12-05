// Shared pieces of the pixel-art scenes (inn, consulate): image loading, a walkable grid with A*,
// species walkers and the light helpers. Plain functions, no Vue, so the scenes only keep their own layout and rules.
import spriteInfo from '../../assets/carrefour_sprites/sprites.json'

export const GRID = 4 // px per pathfinding cell; a cell's centre is where the feet stand
const FEET_MIN_Y = 106
const FEET_MAX_Y = 212
const OBSTACLE_PAD = 3
export const SPEEDS = { quidam: 26, pyrophore: 24, plantagenet: 18, merfolk: 22, menhir: 13 } // px/s
const IDLE_SECONDS = [2, 5]

export function loadImage(url) {
  return new Promise((resolve, reject) => {
    const img = new Image()
    img.onload = () => resolve(img)
    img.onerror = reject
    img.src = url
  })
}

// Keyed by file name without extension, e.g. table_left / quidam_sheet.
export const byFileName = (urls) => Object.fromEntries(Object.entries(urls).map(([path, url]) => [path.split('/').pop().replace('.png', ''), url]))

export async function loadSheets(sheetUrls) {
  const sheets = byFileName(sheetUrls)
  const species = Object.keys(SPEEDS)
  const images = await Promise.all(species.map((s) => loadImage(sheets[`${s}_sheet`])))
  return Object.fromEntries(species.map((s, i) => [s, images[i]]))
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

// A layout is { size, floor, <blocker rects...> }; `blockers` are [x0, y0, x1, y1] rects feet cannot enter (padded a little).
export function createWalkGrid({ size: [width, height], floor, blockers }) {
  const cols = Math.floor(width / GRID)
  const rows = Math.floor(height / GRID)
  const walkable = new Uint8Array(cols * rows)
  for (let cy = 0; cy < rows; cy++) {
    for (let cx = 0; cx < cols; cx++) {
      const x = cx * GRID + GRID / 2
      const y = cy * GRID + GRID / 2
      walkable[cy * cols + cx] =
        y >= FEET_MIN_Y && y <= FEET_MAX_Y && insidePolygon(x, y, floor) && !blockers.some((rect) => insideRect(x, y, rect, OBSTACLE_PAD))
    }
  }
  const cells = largestRegion(walkable, cols, rows)
  walkable.fill(0)
  cells.forEach((i) => (walkable[i] = 1))

  const cellOf = (x, y) => Math.floor(y / GRID) * cols + Math.floor(x / GRID)
  const cellCentre = (i) => [(i % cols) * GRID + GRID / 2, Math.floor(i / cols) * GRID + GRID / 2]
  const isWalkablePoint = (x, y) => x >= 0 && y >= 0 && x < cols * GRID && y < rows * GRID && walkable[cellOf(x, y)] === 1

  // 8-way A* over grid cells; diagonals may not cut a blocked corner. Returns cell indices, or null.
  function findPath(start, goal) {
    const total = cols * rows
    const cost = new Float32Array(total).fill(Infinity)
    const score = new Float32Array(total).fill(Infinity)
    const cameFrom = new Int32Array(total).fill(-1)
    const closed = new Uint8Array(total)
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

  // Waypoints from one point to another (ending exactly on `to`), or null when there is no way.
  function route(from, to) {
    const cells = findPath(cellOf(...from), cellOf(...to))
    if (!cells) return null
    const points = [from, ...cells.slice(1).map(cellCentre)]
    points[points.length - 1] = to // the goal cell is walkable, so its exact point is too
    return smoothPath(points).slice(1)
  }

  const randomCell = () => cells[Math.floor(Math.random() * cells.length)]
  return { cols, rows, cells, cellOf, cellCentre, isWalkablePoint, findPath, route, randomCell }
}

// ───────────── characters ─────────────

const randomBetween = ([min, max]) => min + Math.random() * (max - min)

export function createCharacter(species, x, y, extra = {}) {
  return {
    species,
    anim: spriteInfo.species[species],
    speed: SPEEDS[species],
    x,
    y,
    state: 'idle',
    animTime: Math.random() * 1000,
    path: [],
    facingLeft: Math.random() < 0.5,
    ...extra,
  }
}

export function setPath(c, path) {
  c.path = path
  c.state = path.length ? 'walk' : 'idle'
  c.animTime = 0
}

// Moves a walker along its path; true on the frame it arrives.
export function stepAlongPath(c, dt) {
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
  if (c.state === 'walk' && !c.path.length) {
    c.state = 'idle'
    c.animTime = 0
    return true
  }
  return false
}

// Idle a few seconds, then walk to a random spot: the inn's guests.
export function updateWanderer(c, dt, grid) {
  c.animTime += dt * 1000
  if (c.state === 'idle') {
    c.idleLeft = (c.idleLeft ?? randomBetween(IDLE_SECONDS)) - dt
    if (c.idleLeft > 0) return
    for (let attempt = 0; attempt < 10; attempt++) {
      const goal = grid.randomCell()
      if (goal === grid.cellOf(c.x, c.y)) continue
      const path = grid.route([c.x, c.y], grid.cellCentre(goal))
      if (!path) continue
      setPath(c, path)
      return
    }
    c.idleLeft = randomBetween(IDLE_SECONDS)
    return
  }
  if (stepAlongPath(c, dt)) c.idleLeft = randomBetween(IDLE_SECONDS)
}

// `sprite` is layout.sprite ({ w, h, foot }); `alpha` and `lift` serve the fade-out into a portal.
export function drawCharacter(ctx, c, sheet, sprite, { alpha = 1, lift = 0 } = {}) {
  const { w, h, foot } = sprite
  const { frames, ms } = c.anim[c.state]
  const frame = Math.floor(c.animTime / ms) % frames
  const row = spriteInfo.rows[c.state]
  const dx = Math.round(c.x) - foot[0]
  const dy = Math.round(c.y - lift) - foot[1]
  ctx.save()
  ctx.globalAlpha = alpha
  if (c.facingLeft) {
    ctx.translate(dx + w, dy)
    ctx.scale(-1, 1)
    ctx.drawImage(sheet, frame * w, row * h, w, h, 0, 0, w, h)
  } else {
    ctx.drawImage(sheet, frame * w, row * h, w, h, dx, dy, w, h)
  }
  ctx.restore()
}

// ───────────── lighting ─────────────

// Smooth pseudo-random flicker in roughly 0.75..1.05, different per light via its phase.
export const flicker = (t, phase) => 0.9 + 0.08 * Math.sin(t * 7.3 + phase) + 0.05 * Math.sin(t * 13.1 + phase * 2.7) + 0.03 * Math.sin(t * 23.7 + phase * 1.3)

export function glow(ctx, x, y, radius, [r, g, b], alpha) {
  const gradient = ctx.createRadialGradient(x, y, 0, x, y, radius)
  gradient.addColorStop(0, `rgba(${r},${g},${b},${alpha})`)
  gradient.addColorStop(0.4, `rgba(${r},${g},${b},${alpha * 0.35})`)
  gradient.addColorStop(1, `rgba(${r},${g},${b},0)`)
  ctx.fillStyle = gradient
  ctx.fillRect(x - radius, y - radius, radius * 2, radius * 2)
}

export const hexToRgb = (hex) => [1, 3, 5].map((i) => parseInt(hex.slice(i, i + 2), 16))
