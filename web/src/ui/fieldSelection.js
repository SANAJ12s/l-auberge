import { OWN_SELECTION } from './textLayer.js'

const SELECTION_BAND = [46, 34, 47] // dark, so it stands out on the peach field background
const SELECTION_TEXT = [255, 240, 220]
const DOUBLE_CLICK_MS = 350

const measureText = (k, text, textStyle) => (text ? k.formatText({ text, ...textStyle }).width : 0)

// The selection inside one canvas text field, as character indices into the field's whole value. Fields are rebuilt on
// every change, so this lives outside them. A drag starts on the field's press, follows the mouse, and ends on release.
export function createFieldSelection() {
  let anchor = 0
  let head = 0
  let drag = null // where the field's text sits while the mouse is down: { left, offset, visible, textStyle }

  // The character boundary nearest to the mouse. The field only shows the last characters of a long value (`visible`),
  // which start at `offset` in the value.
  const indexAtMouse = (k) => {
    const { left, offset, visible, textStyle } = drag
    const x = k.mousePos().x - left
    let best = 0
    for (let i = 1; i <= visible.length; i++) {
      if (Math.abs(measureText(k, visible.slice(0, i), textStyle) - x) < Math.abs(measureText(k, visible.slice(0, best), textStyle) - x)) best = i
    }
    return offset + best
  }

  return {
    // The selected [from, to) of the value, or null when nothing is selected.
    range: () => (anchor === head ? null : [Math.min(anchor, head), Math.max(anchor, head)]),
    selectAll(value) {
      anchor = 0
      head = value.length
      drag = null
    },
    clear() {
      anchor = head = 0
      drag = null
    },
    startDrag(k, geometry) {
      drag = geometry
      anchor = head = indexAtMouse(k)
    },
    // Follows the mouse; true when the selection changed.
    dragMove(k) {
      if (!drag) return false
      const next = indexAtMouse(k)
      if (next === head) return false
      head = next
      return true
    },
    endDrag() {
      drag = null
    },
    isDragging: () => drag !== null,
  }
}

// What `value` becomes when `change` (typing, pasting...) or a deletion hits the selected [from, to): the selection is
// replaced.
export function editSelected(value, [from, to], change, { deleting = false }) {
  const before = value.slice(0, from)
  return (deleting ? before : change(before)) + value.slice(to)
}

// True when this click comes right after the previous one, i.e. a double-click. Fields are rebuilt on every click, so
// the timestamp lives out here.
let lastClickAt = 0
export function isDoubleClick() {
  const now = Date.now()
  const again = now - lastClickAt < DOUBLE_CLICK_MS
  lastClickAt = again ? 0 : now
  return again
}

export const textWidth = measureText

// Draws a field's text with part of it selected: `prefix` (the label) then `visible`, whose characters [from, to) are
// light text on a dark band. `cursor` adds the typing cursor after the end.
export function addFieldTextWithSelection(k, field, { prefix, visible, from, to, color, textStyle, x, y, cursor, bandHeight = 24 }) {
  const pieces = [
    [prefix + visible.slice(0, from), color, 13],
    [visible.slice(from, to), SELECTION_TEXT, 14],
    [visible.slice(to) + (cursor ? '_' : ''), color, 13],
  ]
  let left = x
  pieces.forEach(([text, pieceColor, z], i) => {
    if (!text) return
    if (i === 1) field.add([k.rect(measureText(k, text, textStyle) + 4, bandHeight), k.pos(left - 2, y), k.anchor('left'), k.color(...SELECTION_BAND), k.z(12)])
    field.add([k.text(text, textStyle), OWN_SELECTION, k.pos(left, y), k.anchor('left'), k.color(...pieceColor), k.z(z)])
    left += measureText(k, text, textStyle)
  })
}

// The selected part of what the field shows, in the shown text's own indices, or null. `selected` is the selection's range over the
// whole value; the field only shows the last `visibleLength` of its `valueLength` characters.
export function visibleRange(selected, valueLength, visibleLength) {
  if (!selected) return null
  const offset = valueLength - visibleLength
  const from = Math.max(selected[0] - offset, 0)
  const to = Math.min(selected[1] - offset, visibleLength)
  return to > from ? [from, to] : null
}
