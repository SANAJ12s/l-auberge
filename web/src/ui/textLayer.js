// The game draws all its text on a canvas, which the browser can't select. This keeps a layer of invisible DOM text on
// top of the canvas that mirrors every Kaplay text object (same place, size and string), so the browser's own selection
// (drag, double-click, Ctrl+A, Ctrl+C) works on it. Objects tagged OWN_SELECTION draw their text themselves (the typing
// fields, see fieldSelection.js) and are left out.
export const OWN_SELECTION = 'ownSelection'

const ANCHORS = {
  topleft: [-1, -1],
  top: [0, -1],
  topright: [1, -1],
  left: [-1, 0],
  center: [0, 0],
  right: [1, 0],
  botleft: [-1, 1],
  bot: [0, 1],
  botright: [1, 1],
}

const FORWARDED = ['mousedown', 'mouseup', 'mousemove']

// Fonts reach Kaplay under names of their own (see fontNames.js); the page knows them by their CSS family.
const cssFont = (kaplayFont) => `${/title/i.test(String(kaplayFont)) ? 'FantasyRPGTitle' : 'FantasyRPGText'}, monospace`

function worldScale(obj) {
  let x = 1
  let y = 1
  for (let o = obj; o; o = o.parent) {
    if (o.scale) {
      x *= o.scale.x
      y *= o.scale.y
    }
  }
  return [x, y]
}

// Where the object's origin is in the game, following its parents' positions and scales (rotation is not handled).
function worldPoint(obj) {
  let x = obj.pos?.x ?? 0
  let y = obj.pos?.y ?? 0
  for (let o = obj.parent; o; o = o.parent) {
    x = (o.pos?.x ?? 0) + x * (o.scale?.x ?? 1)
    y = (o.pos?.y ?? 0) + y * (o.scale?.y ?? 1)
  }
  return { x, y }
}

const isShown = (obj) => {
  for (let o = obj; o; o = o.parent) if (o.hidden || o.opacity === 0) return false
  return true
}

// Mirrors `k`'s text objects inside `container` (the element Kaplay's canvas lives in). Returns a function that removes it.
// `isCovered(obj, point)` can say that something drawn over a text hides it, so it is not offered for selection.
export function addTextLayer(k, container, { isCovered = () => false } = {}) {
  const layer = document.createElement('div')
  layer.className = 'text-layer'
  container.appendChild(layer)
  const spans = new Map() // text object -> { el, key }

  // The canvas can't see the layer's spans, so presses and moves over them are handed on to it: buttons still work
  // when their label is under the pointer.
  const forward = (e) => {
    if (e.target === layer) return
    k.canvas.dispatchEvent(
      new MouseEvent(e.type, { bubbles: true, clientX: e.clientX, clientY: e.clientY, screenX: e.screenX, screenY: e.screenY, button: e.button, buttons: e.buttons, ctrlKey: e.ctrlKey, shiftKey: e.shiftKey, altKey: e.altKey, metaKey: e.metaKey }),
    )
  }
  const forwardWheel = (e) => {
    k.canvas.dispatchEvent(new WheelEvent('wheel', { bubbles: true, cancelable: true, clientX: e.clientX, clientY: e.clientY, deltaX: e.deltaX, deltaY: e.deltaY, deltaMode: e.deltaMode }))
  }
  FORWARDED.forEach((type) => layer.addEventListener(type, forward))
  layer.addEventListener('wheel', forwardWheel, { passive: true })
  // Pressing anywhere but on the text lets go of the selection.
  const deselect = (e) => {
    if (!layer.contains(e.target)) window.getSelection()?.removeAllRanges()
  }
  window.addEventListener('mousedown', deselect)

  const place = (obj, entry, view) => {
    const { el } = entry
    const [sx, sy] = worldScale(obj)
    const text = obj.renderedText ?? obj.text
    const px = view.scale * sx
    const py = view.scale * sy
    const [ax, ay] = ANCHORS[typeof obj.anchor === 'string' ? obj.anchor : 'topleft'] ?? [obj.anchor.x, obj.anchor.y]
    const width = obj.width * px
    const height = obj.height * py
    const pos = worldPoint(obj)
    const left = view.left + (pos.x - ((ax + 1) / 2) * obj.width * sx) * view.scale
    const top = view.top + (pos.y - ((ay + 1) / 2) * obj.height * sy) * view.scale
    const lines = Math.max(1, text.split('\n').length)
    const key = [text, obj.textSize, obj.font, obj.letterSpacing, px, py, width, height].join('|')
    if (entry.key !== key) {
      entry.key = key
      el.textContent = text
      el.style.font = `${obj.textSize * py}px ${cssFont(obj.font)}`
      el.style.letterSpacing = `${(obj.letterSpacing ?? 0) * px}px`
      el.style.lineHeight = `${height / lines}px`
      el.style.transform = 'none'
      // Squeeze or stretch the text to the width of what is drawn, so the selection band fits the visible letters.
      const natural = el.offsetWidth
      entry.fit = natural > 0 && width > 0 ? width / natural : 1
    }
    el.style.left = `${left}px`
    el.style.top = `${top}px`
    el.style.transform = `scaleX(${entry.fit})`
  }

  const sync = () => {
    const canvas = k.canvas.getBoundingClientRect()
    const host = container.getBoundingClientRect()
    // Kaplay letterboxes the game inside its canvas: the game keeps its aspect ratio and is centred.
    const scale = Math.min(canvas.width / k.width(), canvas.height / k.height())
    const view = {
      scale,
      left: canvas.left - host.left + (canvas.width - k.width() * scale) / 2,
      top: canvas.top - host.top + (canvas.height - k.height() * scale) / 2,
    }
    layer.style.cursor = k.canvas.style.cursor || 'default'
    const live = new Set()
    for (const obj of k.get('*', { recursive: true })) {
      if (typeof obj.text !== 'string' || obj.is(OWN_SELECTION) || !obj.text || !isShown(obj) || isCovered(obj, worldPoint(obj))) continue
      live.add(obj)
      let entry = spans.get(obj)
      if (!entry) {
        entry = { el: document.createElement('span'), key: '', fit: 1 }
        layer.appendChild(entry.el)
        spans.set(obj, entry)
      }
      place(obj, entry, view)
    }
    for (const [obj, entry] of spans) {
      if (live.has(obj)) continue
      entry.el.remove()
      spans.delete(obj)
    }
  }
  const update = k.onUpdate(sync)

  return () => {
    update.cancel()
    window.removeEventListener('mousedown', deselect)
    layer.remove()
  }
}
