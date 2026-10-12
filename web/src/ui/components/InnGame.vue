<script setup>
import { onMounted, onBeforeUnmount, ref, watch } from 'vue'
import kaplay from 'kaplay'

const props = defineProps({
  currentNight: { type: Number, default: null },
  innStateError: { type: String, default: null },
  isExecuting: { type: Boolean, default: false },
  nightError: { type: String, default: null },
})
const emit = defineEmits([
  'view-orders',
  'order-food',
  'next-night',
  'pantry',
  'room-plan',
  'rejected-rooms',
  'configure-room',
  'reconfigure-room',
])

const container = ref(null)
let k = null
let nightText = null
let nightErrorText = null
let nextNightBtn = null

// Resurrect-64 palette (Kerrie Lake), extracted from resurrect-64-1x.png.
const INK = [46, 34, 47] // #2E222F
const WOOD_FRAME_DARK = [76, 62, 36] // #4C3E24
const WOOD_FRAME = [158, 69, 57] // #9E4539
const WALL = [158, 69, 57] // #9E4539
const WALL_SHADE = [110, 39, 39] // #6E2727
const FLOOR = [205, 104, 61] // #CD683D
const FLOOR_SHADE = [158, 69, 57] // #9E4539
const FIRE_GLOW_OUTER = [234, 79, 54] // #EA4F36
const FIRE_GLOW_INNER = [245, 125, 74] // #F57D4A
const FIRE_CORE = [249, 194, 43] // #F9C22B
const NIGHT_TEXT = [251, 185, 84] // #FBB954
const ERROR_TEXT = [240, 79, 120] // #F04F78

// Button-specific: a rounded "wood sign" distinct from the walls/floor, with a raised 3D shadow.
const BUTTON_FACE = [230, 144, 78] // #E6904E
const BUTTON_FACE_HOVER = [251, 185, 84] // #FBB954
const BUTTON_FACE_DISABLED = [127, 112, 138] // #7F708A
const BUTTON_EDGE = [110, 39, 39] // #6E2727
const BUTTON_SHADOW = [76, 62, 36] // #4C3E24
const BUTTON_TEXT = [255, 255, 255] // #FFFFFF

// No bold/weight option on Kaplay's text(), so fake it by stamping the glyphs
// several times at 1px offsets, the way pixel-art engines usually fake bold text.
const BOLD_TEXT_OFFSETS = [
  [0, 0],
  [1, 0],
  [0, 1],
]

function addBoldText(parent, label, w) {
  BOLD_TEXT_OFFSETS.forEach(([dx, dy]) => {
    parent.add([
      k.text(label, { size: 15, align: 'center', width: w - 24 }),
      k.pos(dx, dy),
      k.anchor('center'),
      k.color(...BUTTON_TEXT),
      k.z(6),
    ])
  })
}

function makeButton(x, y, w, h, label) {
  const radius = h / 2
  k.add([
    k.rect(w, h, { radius }),
    k.pos(x, y + 6),
    k.anchor('center'),
    k.color(...BUTTON_SHADOW),
    k.z(4),
  ])
  const btn = k.add([
    k.rect(w, h, { radius }),
    k.pos(x, y),
    k.anchor('center'),
    k.color(...BUTTON_FACE),
    k.outline(3, k.rgb(...BUTTON_EDGE)),
    k.area(),
    k.z(5),
  ])
  addBoldText(btn, label, w)
  btn.onHover(() => {
    if (!btn.disabled) btn.color = k.rgb(...BUTTON_FACE_HOVER)
  })
  btn.onHoverEnd(() => {
    if (!btn.disabled) btn.color = k.rgb(...BUTTON_FACE)
  })
  btn.disabled = false
  return btn
}

function setDisabled(btn, disabled) {
  btn.disabled = disabled
  btn.color = k.rgb(...(disabled ? BUTTON_FACE_DISABLED : BUTTON_FACE))
}

let activeSubButtons = []
function clearSubButtons() {
  activeSubButtons.forEach((obj) => obj.destroy())
  activeSubButtons = []
}

function buildScene() {
  const width = k.width()
  const height = k.height()
  const wallHeight = height * 0.6

  k.add([k.rect(width, wallHeight), k.pos(0, 0), k.color(...WALL)])
  for (let x = 40; x < width; x += 90) {
    k.add([k.rect(4, wallHeight), k.pos(x, 0), k.color(...WALL_SHADE), k.opacity(0.4)])
  }
  k.add([k.rect(width, height - wallHeight), k.pos(0, wallHeight), k.color(...FLOOR)])
  for (let y = wallHeight + 20; y < height; y += 36) {
    k.add([k.rect(width, 3), k.pos(0, y), k.color(...FLOOR_SHADE), k.opacity(0.35)])
  }

  // Soft hearth glow: layered translucent circles instead of a hard flickering block.
  const hearthX = width * 0.1
  const hearthY = wallHeight - 20
  const glowOuter = k.add([
    k.circle(46),
    k.pos(hearthX, hearthY),
    k.anchor('center'),
    k.color(...FIRE_GLOW_OUTER),
    k.opacity(0.18),
    k.z(1),
  ])
  const glowInner = k.add([
    k.circle(22),
    k.pos(hearthX, hearthY),
    k.anchor('center'),
    k.color(...FIRE_GLOW_INNER),
    k.opacity(0.5),
    k.z(1),
  ])
  const flame = k.add([
    k.circle(12),
    k.pos(hearthX, hearthY),
    k.anchor('center'),
    k.color(...FIRE_CORE),
    k.z(2),
  ])
  k.loop(0.25, () => {
    const wobble = 0.85 + Math.random() * 0.3
    flame.radius = 10 * wobble
    glowInner.radius = 20 * wobble
    glowOuter.opacity = 0.14 + Math.random() * 0.08
  })

  const nightPanel = k.add([
    k.rect(150, 40, { radius: 10 }),
    k.pos(width - 16, 16),
    k.anchor('topright'),
    k.color(...WOOD_FRAME_DARK),
    k.outline(2, k.rgb(...WOOD_FRAME)),
    k.z(9),
  ])
  nightText = nightPanel.add([
    k.text('', { size: 16, align: 'center', width: 130 }),
    k.pos(-75, 20),
    k.anchor('center'),
    k.color(...NIGHT_TEXT),
    k.z(10),
  ])
  updateNightText()

  nightErrorText = k.add([
    k.text('', { size: 14 }),
    k.pos(width / 2, wallHeight + 100),
    k.anchor('center'),
    k.color(...ERROR_TEXT),
    k.z(10),
  ])

  const rowY = height - 60
  const ordersBtn = makeButton(width * 0.18, rowY, 160, 50, 'Orders')
  const pantryBtn = makeButton(width * 0.4, rowY, 160, 50, 'Pantry')
  const roomsBtn = makeButton(width * 0.62, rowY, 160, 50, 'Rooms')
  nextNightBtn = makeButton(width * 0.84, rowY, 160, 50, 'Next Night')

  ordersBtn.onClick(() => {
    const wasOpen = activeSubButtons.length > 0 && ordersBtn._open
    clearSubButtons()
    ordersBtn._open = false
    roomsBtn._open = false
    if (wasOpen) return
    ordersBtn._open = true
    const viewBtn = makeButton(ordersBtn.pos.x, rowY - 70, 160, 50, 'View Orders')
    viewBtn.onClick(() => {
      emit('view-orders')
      clearSubButtons()
      ordersBtn._open = false
    })
    const orderBtn = makeButton(ordersBtn.pos.x, rowY - 130, 160, 50, 'Order Food')
    orderBtn.onClick(() => {
      emit('order-food')
      clearSubButtons()
      ordersBtn._open = false
    })
    activeSubButtons.push(viewBtn, orderBtn)
  })

  roomsBtn.onClick(() => {
    const wasOpen = activeSubButtons.length > 0 && roomsBtn._open
    clearSubButtons()
    ordersBtn._open = false
    roomsBtn._open = false
    if (wasOpen) return
    roomsBtn._open = true
    const labels = [
      ['Room plan', 'room-plan'],
      ['Rejected rooms', 'rejected-rooms'],
      ['Configure room', 'configure-room'],
      ['Reconfigure room', 'reconfigure-room'],
    ]
    labels.forEach(([label, eventName], index) => {
      const btn = makeButton(roomsBtn.pos.x, rowY - 70 - index * 60, 170, 50, label)
      btn.onClick(() => {
        emit(eventName)
        clearSubButtons()
        roomsBtn._open = false
      })
      activeSubButtons.push(btn)
    })
  })

  pantryBtn.onClick(() => {
    clearSubButtons()
    ordersBtn._open = false
    roomsBtn._open = false
    emit('pantry')
  })

  nextNightBtn.onClick(() => {
    if (nextNightBtn.disabled) return
    clearSubButtons()
    ordersBtn._open = false
    roomsBtn._open = false
    emit('next-night')
  })
}

function updateNightText() {
  if (!nightText) return
  if (props.innStateError) {
    nightText.text = props.innStateError
  } else {
    nightText.text = `Night No: ${props.currentNight ?? '?'}`
  }
}

onMounted(() => {
  k = kaplay({
    width: 960,
    height: 540,
    stretch: true,
    letterbox: true,
    crisp: true,
    pixelDensity: 1,
    background: '2E222F',
    root: container.value,
    global: false,
  })
  buildScene()
})

watch(() => [props.currentNight, props.innStateError], updateNightText)
watch(
  () => props.isExecuting,
  (isExecuting) => {
    if (nextNightBtn) setDisabled(nextNightBtn, isExecuting)
  },
)
watch(
  () => props.nightError,
  (message) => {
    if (nightErrorText) nightErrorText.text = message ?? ''
  },
)

onBeforeUnmount(() => {
  if (k) k.quit()
})
</script>

<template>
  <div ref="container" class="inn-game"></div>
</template>

<style scoped>
.inn-game {
  position: fixed;
  inset: 0;
  width: 100vw;
  height: 100vh;
}
.inn-game :deep(canvas) {
  display: block;
  width: 100%;
  height: 100%;
}
</style>
