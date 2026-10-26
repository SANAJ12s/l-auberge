<script setup>
import { onMounted, onBeforeUnmount, ref, watch } from 'vue'
import kaplay from 'kaplay'
import innBg from '../../assets/inn_480x270.png'
import gauntletCursor from '../../assets/RPG UI pack (by Franuka)/Individual files/2x/Cursors/Gauntlet.png'
import gauntletMagicCursor from '../../assets/RPG UI pack (by Franuka)/Individual files/2x/Cursors/Gauntlet_Magic.png'

import nextNightNormal from '../../assets/RPG UI pack (by Franuka)/Individual files/3x/Buttons/Button_03A_Normal.png'
import nextNightSelected from '../../assets/RPG UI pack (by Franuka)/Individual files/3x/Buttons/Button_03A_Selected.png'
import nextNightPressed from '../../assets/RPG UI pack (by Franuka)/Individual files/3x/Buttons/Button_03A_Pressed.png'
import nightBanner from '../../assets/RPG UI pack (by Franuka)/Individual files/3x/Title banners/BannerSmall_01A.png'

import bookOpening from '../../assets/RPG UI pack (by Franuka)/Individual files/2x/Spellbook & Tabs/Spellbook_Opening.png'
import bookClosing from '../../assets/RPG UI pack (by Franuka)/Individual files/2x/Spellbook & Tabs/Spellbook_Closing.png'
import foodCard from '../../assets/RPG UI pack (by Franuka)/Individual files/2x/Background boxes/BGbox_01A.png'
import closeIcon from '../../assets/RPG UI pack (by Franuka)/Individual files/2x/Mini icons/Icon_32.png'
import divider from '../../assets/RPG UI pack (by Franuka)/Individual files/2x/Dividers/Divider_01.png'
// Pantry layout pieces (2x): stock bar frame + fills, and food icons.
const pantryParts = import.meta.glob(
  [
    '../../assets/RPG UI pack */Individual files/2x/Sliders & Bars/Slider01_{Box,Bar01,Bar02,Bar03,Bar04}.png',
    '../../assets/RPG UI pack */Individual files/2x/Mini icons/Icon_{03,05,10,16}.png',
  ],
  { eager: true, query: '?url', import: 'default' },
)
// 2x pack bookmarks (64x64): 01 red, 02 magenta, 03 green, 04 orange, 05 blue. Keyed by file name, e.g. Tab01_Right_Normal / Tab01_Bottom_Normal.
const packButtons = import.meta.glob(
  '../../assets/RPG UI pack */Individual files/2x/Spellbook & Tabs/Tab0[1-5]_{Right,Bottom}_*.png',
  { eager: true, query: '?url', import: 'default' },
)
import rpgFont from '../../assets/RPG UI pack (by Franuka)/Fonts/FantasyRPGtext (size 12).ttf'
import rpgTitleFont from '../../assets/RPG UI pack (by Franuka)/Fonts/FantasyRPGtitle (size 17).ttf'

const CURSOR_DEFAULT =`url("${gauntletCursor}") 5 5, auto`
const CURSOR_CLICKABLE = `url("${gauntletMagicCursor}") 5 5, pointer`

const props = defineProps({
  currentNight: { type: Number, default: null },
  innStateError: { type: String, default: null },
  isExecuting: { type: Boolean, default: false },
  nightError: { type: String, default: null },
  pantryItems: { type: Array, default: () => [] },
  isPantryLoading: { type: Boolean, default: false },
  pantryError: { type: String, default: null },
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

function addBoldText(parent, label, w, color = BUTTON_TEXT, origin = [0, 0]) {
  return BOLD_TEXT_OFFSETS.map(([dx, dy]) =>
    parent.add([
      k.text(label, { size: 24, font: 'rpg', align: 'center', width: w - 24 }),
      k.pos(origin[0] + dx, origin[1] + dy),
      k.anchor('center'),
      k.color(...color),
      k.z(6),
    ]),
  )
}

function setDisabled(btn, disabled) {
  btn.disabled = disabled
  if (btn.isSpriteButton) {
    btn.sprite = disabled ? 'nextNightPressed' : 'nextNightNormal'
    return
  }
  btn.color = k.rgb(...(disabled ? BUTTON_FACE_DISABLED : BUTTON_FACE))
}

const NEXT_NIGHT_SIZE = [144, 48] // 3x pack button
const NEXT_NIGHT_MARGIN = 16
const NEXT_NIGHT_LABEL_COLOR = WOOD_FRAME_DARK
const PRESSED_LABEL_NUDGE = 3
const NIGHT_BANNER_SIZE = [144, 48] // 3x pack banner

function makeNextNightButton(label) {
  const [w, h] = NEXT_NIGHT_SIZE
  const btn = k.add([
    k.sprite('nextNightNormal'),
    k.pos(k.width() - NEXT_NIGHT_MARGIN, k.height() - NEXT_NIGHT_MARGIN),
    k.anchor('botright'),
    k.area(),
    k.z(5),
  ])
  btn.isSpriteButton = true
  btn.disabled = false
  const labelOrigin = [-w / 2, -h / 2]
  const labelParts = addBoldText(btn, label, w, NEXT_NIGHT_LABEL_COLOR, labelOrigin)
  const nudgeLabel = (dy) => labelParts.forEach((part, i) => (part.pos.y = labelOrigin[1] + BOLD_TEXT_OFFSETS[i][1] + dy))

  btn.onHover(() => {
    if (btn.disabled) return
    btn.sprite = 'nextNightSelected'
    k.setCursor(CURSOR_CLICKABLE)
  })
  btn.onHoverEnd(() => {
    k.setCursor(CURSOR_DEFAULT)
    nudgeLabel(0)
    if (!btn.disabled) btn.sprite = 'nextNightNormal'
  })
  btn.onMousePress(() => {
    if (btn.disabled || !btn.isHovering()) return
    btn.sprite = 'nextNightPressed'
    nudgeLabel(PRESSED_LABEL_NUDGE)
  })
  btn.onMouseRelease(() => {
    nudgeLabel(0)
    if (btn.disabled) return
    btn.sprite = btn.isHovering() ? 'nextNightSelected' : 'nextNightNormal'
  })
  return btn
}

// Innkeeper's book: 2x pack animation strips, 8 frames of 512x480.
// Frame 0 of the opening strip is the closed book; the last frame is the open book.
const BOOK_FRAME = [512, 480]
const BOOK_CLOSED_BOX = [236, 148, 252, 328] // closed-book bounds inside frame 0 (hitbox)
const BOOK_CLOSED_SCALE = 0.5
const BOOK_CLOSED_POS = [-102, 286] // closed book sits bottom-left
const BOOK_OPEN_POS = [224, -47] // open book centered on the canvas
const BOOK_ANIM_SECONDS = 0.5

let book = null
let bookState = 'closed' // closed | opening | open | closing
let bookMenu = []
let bookLabel = null

function placeBook(t) {
  const s = BOOK_CLOSED_SCALE + (1 - BOOK_CLOSED_SCALE) * t
  book.scale = k.vec2(s, s)
  book.pos = k.vec2(
    BOOK_CLOSED_POS[0] + (BOOK_OPEN_POS[0] - BOOK_CLOSED_POS[0]) * t,
    BOOK_CLOSED_POS[1] + (BOOK_OPEN_POS[1] - BOOK_CLOSED_POS[1]) * t,
  )
}

const BOOK_BUTTON_SIZE = [96, 32]

function addBookSprite(x, y, sprite) {
  const obj = k.add([k.sprite(sprite), k.pos(BOOK_OPEN_POS[0] + x, BOOK_OPEN_POS[1] + y), k.z(12)])
  bookMenu.push(obj)
  return obj
}

const TITLE_GOLD = [176, 104, 8] // #B06808, a deeper gold than the night counter so it stands out on the page

// Big golden title with a dark drop shadow so it stays readable on the page. (x, y) = center.
function addBookTitle(x, y, label) {
  ;[1, 0].forEach((o) =>
    addBookObj(x + o, y + o, [
      k.text(label, { size: 34, font: 'rpgTitle' }),
      k.anchor('center'),
      k.color(...(o ? INK : TITLE_GOLD)),
      k.z(o ? 12 : 13),
    ]),
  )
}

// Real-book layout: four bookmarks stick out of the right edge. Orders and Rooms turn to their
// page of entries, Pantry lists the stock right in the book, Close shuts the book. Coordinates are local to the open-book frame.
const BOOK_SECTIONS = [
  {
    id: 'orders',
    tab: 'Tab01', // red
    label: 'Orders',
    entries: [
      ['View orders', 'view-orders'],
      ['Order food', 'order-food'],
    ],
  },
  { id: 'pantry', tab: 'Tab03', label: 'Pantry' }, // green
  {
    id: 'rooms',
    tab: 'Tab05', // blue
    label: 'Rooms',
    entries: [
      ['Room plan', 'room-plan'],
      ['Rejected', 'rejected-rooms'],
      ['Configure', 'configure-room'],
      ['Reconfigure', 'reconfigure-room'],
    ],
  },
  { id: 'close', tab: 'Tab02', label: 'Close' }, // purple
]
const BOOK_TAB_X = 492 // flag center, over the book's right edge
const BOOK_TAB_Y = [196, 246, 296, 346]
const BOOK_TAB_HITBOX = [44, 28]
const PAGE_HEADING = WOOD_FRAME
const PAGE_BODY = WOOD_FRAME_DARK
const PAGE_SUB = [110, 39, 39]
const BOOK_ENTRY_SIZE = [170, 32]
const BOOK_PAGES_X = [62, 284] // left / right page text start
const BOOK_ENTRY_Y = 250
const BOOK_ENTRY_STEP = 48

let bookSection = null
let bookTabs = []
let bookPageStart = 0

function refreshBookTabs() {
  bookTabs.forEach((t) => {
    t.flag.sprite = `${t.section.tab}_Right_${t.hovered ? 'Selected' : 'Normal'}`
  })
}

function addBookTab(section, y) {
  const [w, h] = BOOK_TAB_HITBOX
  const obj = k.add([
    k.pos(BOOK_OPEN_POS[0] + BOOK_TAB_X, BOOK_OPEN_POS[1] + y),
    k.area({ shape: new k.Rect(k.vec2(-w / 2, -h / 2), w, h) }),
    k.z(12),
  ])
  const flag = obj.add([k.sprite(`${section.tab}_Right_Normal`), k.pos(0, 0), k.anchor('center'), k.z(12)])
  if (section.id === 'close') flag.add([k.sprite('closeIcon'), k.pos(-4, -2), k.anchor('center'), k.z(13)])
  // Bookmarks carry no text, so the name appears beside the flag on hover.
  const hint = [1, 0].map((o) =>
    obj.add([
      k.text(section.label, { size: 34, font: 'rpgTitle' }),
      k.pos(34 + o, o),
      k.anchor('left'),
      k.color(...(o ? INK : NIGHT_TEXT)),
      k.z(o ? 13 : 14),
      k.opacity(0),
    ]),
  )
  const tab = { section, flag, hovered: false }
  obj.onHover(() => {
    tab.hovered = true
    hint.forEach((t) => (t.opacity = 1))
    refreshBookTabs()
    k.setCursor(CURSOR_CLICKABLE)
  })
  obj.onHoverEnd(() => {
    tab.hovered = false
    hint.forEach((t) => (t.opacity = 0))
    refreshBookTabs()
    k.setCursor(CURSOR_DEFAULT)
  })
  obj.onClick(() => selectBookSection(section))
  bookMenu.push(obj)
  bookTabs.push(tab)
}

function addBookEntry(x, y, label, onPick, size = 26, font = 'rpgTitle') {
  const [w, h] = BOOK_ENTRY_SIZE
  const row = k.add([
    k.pos(BOOK_OPEN_POS[0] + x, BOOK_OPEN_POS[1] + y),
    k.area({ shape: new k.Rect(k.vec2(0, -h / 2), w, h) }),
    k.z(12),
  ])
  const text = row.add([
    k.text(label, { size, font }),
    k.pos(0, 0),
    k.anchor('left'),
    k.color(...WOOD_FRAME_DARK),
    k.z(13),
  ])
  row.onHover(() => {
    text.color = k.rgb(...BUTTON_EDGE)
    k.setCursor(CURSOR_CLICKABLE)
  })
  row.onHoverEnd(() => {
    text.color = k.rgb(...WOOD_FRAME_DARK)
    k.setCursor(CURSOR_DEFAULT)
  })
  row.onClick(() => onPick())
  bookMenu.push(row)
}

function addBookText(x, y, label, size, color, font = 'rpg', letterSpacing = 0) {
  const obj = k.add([
    k.text(label, { size, font, letterSpacing }),
    k.pos(BOOK_OPEN_POS[0] + x, BOOK_OPEN_POS[1] + y),
    k.anchor('left'),
    k.color(...color),
    k.z(13),
  ])
  bookMenu.push(obj)
}

// Pantry pages: every food type with its stock, losses and shipments, flowed over the pages
// of the book (left page, right page, next spread...), with Prev/Next to turn the spread.
const PANTRY_PAGE_TOP = [218, 192] // top of the content (left page has the banner above it)
const PANTRY_PAGE_HEIGHT = [110, 210] // left page: one card (the book's curl cuts a second one off); right: two
// Left edge of the content on each page; the paper spans about x 49-245 (left) and 265-469 (right).
const PANTRY_CONTENT_X = [60, 284]
const PANTRY_NAV_Y = 412
let pantrySpread = 0

const PANTRY_FOOD_TABS = { plant: 'Tab03', meat: 'Tab01', mineral: 'Tab05' } // green / red / blue
const PANTRY_FOOD_TAB_FALLBACK = ['Tab04', 'Tab02']
const FOOD_TAB_X = 300 // first hanging bookmark, on the right page
const FOOD_TAB_STEP = 54
const FOOD_TAB_Y = 456
const FOOD_TAB_HITBOX = [32, 50] // the ribbon inside its 64x64 sprite
let pantryFood = null // food type shown alone, or null for the overview

function foodTabSprite(item, index) {
  return PANTRY_FOOD_TABS[item.foodType.toLowerCase()] ?? PANTRY_FOOD_TAB_FALLBACK[index % PANTRY_FOOD_TAB_FALLBACK.length]
}

// Hanging bookmark per food type, like the ones at the foot of a real book.
function addFoodTab(item, index) {
  const tab = foodTabSprite(item, index)
  const chosen = () => pantryFood === item.foodType
  const [w, h] = FOOD_TAB_HITBOX
  const obj = k.add([
    k.pos(BOOK_OPEN_POS[0] + FOOD_TAB_X + index * FOOD_TAB_STEP, BOOK_OPEN_POS[1] + FOOD_TAB_Y),
    k.area({ shape: new k.Rect(k.vec2(-w / 2, -h / 2 + 5), w, h) }),
    k.z(12),
  ])
  const ribbon = obj.add([
    k.sprite(`${tab}_Bottom_${chosen() ? 'Selected' : 'Normal'}`),
    k.pos(0, 0),
    k.anchor('center'),
    k.z(12),
  ])
  const hint = [1, 0].map((o) =>
    obj.add([
      k.text(item.foodType, { size: 34, font: 'rpgTitle' }),
      k.pos(o, 44 + o),
      k.anchor('top'),
      k.color(...(o ? INK : NIGHT_TEXT)),
      k.z(o ? 13 : 14),
      k.opacity(0),
    ]),
  )
  obj.onHover(() => {
    ribbon.sprite = `${tab}_Bottom_Selected`
    hint.forEach((t) => (t.opacity = 1))
    k.setCursor(CURSOR_CLICKABLE)
  })
  obj.onHoverEnd(() => {
    ribbon.sprite = `${tab}_Bottom_${chosen() ? 'Selected' : 'Normal'}`
    hint.forEach((t) => (t.opacity = 0))
    k.setCursor(CURSOR_DEFAULT)
  })
  obj.onClick(() => {
    pantryFood = chosen() ? null : item.foodType // click again to go back to the overview
    pantrySpread = 0
    rebuildPantryPage()
  })
  bookMenu.push(obj)
}

// Per food type: bar fill (Slider01_BarNN), icon (Icon_NN). Plant green / meat red / mineral cyan, else orange.
const PANTRY_FOOD_STYLE = {
  plant: { bar: 'Bar04', icon: 'Icon_16' },
  meat: { bar: 'Bar02', icon: 'Icon_03' },
  mineral: { bar: 'Bar01', icon: 'Icon_10' },
}
const PANTRY_FOOD_STYLE_FALLBACK = { bar: 'Bar03', icon: 'Icon_05' }
const BAR_FRAME = [2, 94] // opaque x-range of Slider01_Box inside its 96px sprite
const BAR_FILL = [8, 88] // x-range the fill may cover

const foodStyle = (item) => PANTRY_FOOD_STYLE[item.foodType.toLowerCase()] ?? PANTRY_FOOD_STYLE_FALLBACK

function addBookObj(x, y, comps) {
  const obj = k.add([k.pos(BOOK_OPEN_POS[0] + x, BOOK_OPEN_POS[1] + y), ...comps])
  bookMenu.push(obj)
  return obj
}

// Slider frame with the food's colour filling `stocked / max` of it. (x, y) = top-left of the 96x32 sprite.
function addStockBar(x, y, item) {
  const ratio = item.maxCapacity > 0 ? Math.min(1, Math.max(0, item.stockedQuantity / item.maxCapacity)) : 0
  addBookObj(x, y, [k.sprite('Slider01_Box'), k.z(12)])
  if (ratio <= 0) return
  const end = (BAR_FILL[0] + (BAR_FILL[1] - BAR_FILL[0]) * ratio) / 96
  addBookObj(x, y, [k.sprite(`Slider01_${foodStyle(item).bar}`, { quad: k.quad(0, 0, end, 1) }), k.z(13)])
}

// Compact card used on the overview: icon + name, stock bar, losses.
const FOOD_CARD = { width: 170, height: 102, gap: 2 }

function drawFoodCard(item, x, y) {
  // BGbox_01A has a 12px transparent margin, so the visible frame is (x, y) to (x + width, y + height).
  addBookObj(x - 12, y - 12, [
    k.sprite('foodCard', { width: FOOD_CARD.width + 24, height: FOOD_CARD.height + 24 }),
    k.z(11),
  ])
  addBookObj(x + 8, y + 4, [k.sprite(foodStyle(item).icon), k.z(12)])
  addBookText(x + 42, y + 18, item.foodType, 17, PAGE_HEADING, 'rpgTitle')
  addStockBar(x + 6, y + 22, item)
  addBookText(x + 104, y + 39, `${item.stockedQuantity}/${item.maxCapacity}`, 17, PAGE_BODY, 'rpgTitle')
  addBookText(x + 18, y + 58, `Discarded ${item.totalDiscarded}`, 17, PAGE_BODY, 'rpgTitle')
  addBookText(x + 18, y + 78, `Overflowed ${item.totalOverflowed}`, 17, PAGE_BODY, 'rpgTitle')
}

// Framed text box used on the one-food pages. `lines` is a list of strings (a leading space = sub-line).
const TEXT_BOX_WIDTH = 170
const textBoxHeight = (lines) => Math.max(40, 18 + lines.length * 20) // the frame's 9-slice breaks below this

function addTextBox(x, y, lines) {
  const h = textBoxHeight(lines)
  addBookObj(x - 12, y - 12, [k.sprite('foodCard', { width: TEXT_BOX_WIDTH + 24, height: h + 24 }), k.z(11)])
  lines.forEach((text, i) => {
    const textY = y + (h - lines.length * 20) / 2 + 10 + i * 20
    addBookText(x + 22, textY, text, 17, text.startsWith(' ') ? PAGE_SUB : PAGE_BODY, 'rpgTitle', -2)
  })
}

// Detail view of one food. Left page: icon, name, stock bar, then Stocked / Discarded / Overflowed in boxes.
function drawFoodStats(item, x, top) {
  const y = top - 10 // start a little higher so the last box stays clear of the page curl
  addBookObj(x - 6, y - 2, [k.sprite(foodStyle(item).icon), k.scale(2), k.z(12)])
  addBookText(x + 66, y + 30, item.foodType, 34, PAGE_HEADING, 'rpgTitle')
  addStockBar(x + 40, y + 42, item)
  addTextBox(x, y + 70, [`Stocked ${item.stockedQuantity}/${item.maxCapacity}`])
  addTextBox(x, y + 112, [`Discarded ${item.totalDiscarded}`])
  addTextBox(x, y + 154, [`Overflowed ${item.totalOverflowed}`])
}

function shipmentLines(sh) {
  // Short lines: a box holds about 14 characters of this font.
  const lines = [`Night ${sh.stockedAtNight}`, `${sh.quantity} stocked`]
  if (sh.discardedAtNight !== null) lines.push(`Out night ${sh.discardedAtNight}`)
  return lines
}

// Shipments: at most two boxes per page, flowing over the right page, then the left and right pages of
// the following spreads. Each page is titled "Shipments n/N" when there is more than one.
const SHIPMENTS_PER_PAGE = 2

function foodDetailPages(item) {
  const pages = [[{ y: 0, h: 212, draw: (x, y) => drawFoodStats(item, x, y) }]]
  const shipments = item.shipments.length ? item.shipments.map(shipmentLines) : [['No shipments.']]
  const groups = []
  for (let i = 0; i < shipments.length; i += SHIPMENTS_PER_PAGE) groups.push(shipments.slice(i, i + SHIPMENTS_PER_PAGE))
  groups.forEach((group, index) => {
    pages.push([{
      y: 0,
      h: 0,
      draw: (x, top) => {
        const title = groups.length > 1 ? `Shipments ${index + 1}/${groups.length}` : 'Shipments'
        addBookText(x + 14, top + 14, title, 17, TITLE_GOLD, 'rpgTitle')
        let boxTop = top + 36
        group.forEach((lines) => {
          addTextBox(x, boxTop, lines)
          boxTop += textBoxHeight(lines) + 6
        })
      },
    }])
  })
  return pages
}

const PANTRY_FIRST_CARD_DROP = 10

// Sums over every food type, shown under the first card.
function drawPantryTotals(x, y) {
  const sum = (key) => props.pantryItems.reduce((total, item) => total + item[key], 0)
  addBookText(x + 14, y + 6, 'Total', 17, TITLE_GOLD, 'rpgTitle')
  const lines = [
    `Stock ${sum('stockedQuantity')}/${sum('maxCapacity')}`,
    `Discarded ${sum('totalDiscarded')}`,
    `Overflowed ${sum('totalOverflowed')}`,
  ]
  lines.forEach((text, i) => addBookText(x + 18, y + 26 + i * 19, text, 17, PAGE_BODY, 'rpgTitle'))
}

function pantryOverviewPages() {
  const pages = [[]]
  let y = 0
  props.pantryItems.forEach((item) => {
    const height = FOOD_CARD.height + FOOD_CARD.gap
    if (y > 0 && y + height > PANTRY_PAGE_HEIGHT[(pages.length - 1) % 2]) {
      pages.push([])
      y = 0
    }
    pages[pages.length - 1].push({ y, h: height, draw: (x, top) => drawFoodCard(item, x, top) })
    y += height
  })
  // The left page only has room for one card: sit it a bit lower and fill the rest with the pantry totals.
  const first = pages[0]
  first.forEach((entry) => (entry.y += PANTRY_FIRST_CARD_DROP))
  first.push({ y: PANTRY_FIRST_CARD_DROP + FOOD_CARD.height + 6, h: 0, draw: drawPantryTotals })
  return pages
}

function showPantryPages() {
  if (props.isPantryLoading) return addBookText(BOOK_PAGES_X[0], PANTRY_PAGE_TOP[0] + 12, 'Loading...', 17, PAGE_BODY, 'rpgTitle')
  if (props.pantryError) return addBookText(BOOK_PAGES_X[0], PANTRY_PAGE_TOP[0] + 12, props.pantryError, 17, PAGE_BODY, 'rpgTitle')
  if (!props.pantryItems.length) return addBookText(BOOK_PAGES_X[0], PANTRY_PAGE_TOP[0] + 12, 'No pantry data.', 17, PAGE_BODY, 'rpgTitle')

  props.pantryItems.forEach(addFoodTab)
  const chosen = props.pantryItems.find((item) => item.foodType === pantryFood)
  if (!chosen) pantryFood = null
  const pages = chosen ? foodDetailPages(chosen) : pantryOverviewPages()

  const spreads = Math.ceil(pages.length / 2)
  pantrySpread = Math.min(pantrySpread, spreads - 1)
  ;[0, 1].forEach((side) => {
    ;(pages[pantrySpread * 2 + side] ?? []).forEach(({ y, draw }) => draw(PANTRY_CONTENT_X[side], PANTRY_PAGE_TOP[side] + y))
  })
  if (spreads > 1) {
    if (pantrySpread > 0) addBookEntry(BOOK_PAGES_X[0], PANTRY_NAV_Y, '< Prev', () => turnPantry(-1), 17)
    if (pantrySpread < spreads - 1) addBookEntry(BOOK_PAGES_X[1], PANTRY_NAV_Y, 'Next >', () => turnPantry(1), 17)
  }
}

// Rebuilt on the next frame: the new bookmarks/links appear under the cursor and would otherwise
// receive the very click that is still being dispatched, rebuilding forever.
function rebuildPantryPage() {
  k.wait(0, () => {
    if (bookState === 'open' && bookSection === 'pantry') showBookPage(BOOK_SECTIONS.find((sec) => sec.id === 'pantry'))
  })
}

function turnPantry(delta) {
  pantrySpread += delta
  rebuildPantryPage()
}

function showBookPage(section) {
  bookMenu.splice(bookPageStart).forEach((obj) => obj.destroy())
  k.setCursor(CURSOR_DEFAULT)
  addBookTitle(147, 200, section.label) // plain golden title, no banner
  if (section.id === 'pantry') return showPantryPages()
  const half = Math.ceil(section.entries.length / 2)
  section.entries.forEach(([label, eventName], i) => {
    const page = i < half ? 0 : 1
    const row = i < half ? i : i - half
    addBookEntry(BOOK_PAGES_X[page], BOOK_ENTRY_Y + row * BOOK_ENTRY_STEP, label, () => pickFromBook(eventName))
  })
}

function selectBookSection(section) {
  if (bookState !== 'open') return
  if (section.id === 'close') return closeBook()
  bookSection = section.id
  if (section.id === 'pantry') {
    pantrySpread = 0
    pantryFood = null
    emit('pantry') // ask the app to refresh the stock
  }
  refreshBookTabs()
  showBookPage(section)
}

function pickFromBook(eventName) {
  if (bookState !== 'open') return
  closeBook()
  emit(eventName)
}

function showBookMenu() {
  bookTabs = []
  BOOK_SECTIONS.forEach((section, i) => addBookTab(section, BOOK_TAB_Y[i]))
  bookPageStart = bookMenu.length
  bookSection = null // pages stay empty until a bookmark is clicked
  refreshBookTabs()
}

function clearBookMenu() {
  bookTabs = []
  bookMenu.forEach((obj) => obj.destroy())
  bookMenu = []
  k.setCursor(CURSOR_DEFAULT)
}

function openBook() {
  if (bookState !== 'closed') return
  bookState = 'opening'
  bookLabel.hidden = true
  book.sprite = 'bookOpening'
  book.play('run', {
    onEnd: () => {
      bookState = 'open'
      book.frame = 7
      showBookMenu()
    },
  })
  k.tween(0, 1, BOOK_ANIM_SECONDS, placeBook, k.easings.easeInOutQuad)
}

function closeBook() {
  if (bookState !== 'open') return
  bookState = 'closing'
  clearBookMenu()
  book.sprite = 'bookClosing'
  book.play('run', {
    onEnd: () => {
      bookState = 'closed'
      bookLabel.hidden = false
      book.sprite = 'bookOpening'
      book.frame = 0
    },
  })
  k.tween(1, 0, BOOK_ANIM_SECONDS, placeBook, k.easings.easeInOutQuad)
}

function makeBook() {
  const [bx, by, bw, bh] = BOOK_CLOSED_BOX
  book = k.add([
    k.sprite('bookOpening', { frame: 0 }),
    k.pos(...BOOK_CLOSED_POS),
    k.scale(BOOK_CLOSED_SCALE),
    k.area({ shape: new k.Rect(k.vec2(bx, by), bw, bh) }),
    k.z(8),
  ])
  book.onHover(() => {
    if (bookState !== 'closed') return
    book.frame = 1 // cover tilts up a little
    k.setCursor(CURSOR_CLICKABLE)
  })
  book.onHoverEnd(() => {
    if (bookState !== 'closed') return
    book.frame = 0
    k.setCursor(CURSOR_DEFAULT)
  })
  book.onClick(() => {
    if (bookState === 'closed') openBook()
  })
  const labelX = BOOK_CLOSED_POS[0] + (bx + bw / 2) * BOOK_CLOSED_SCALE
  const labelY = BOOK_CLOSED_POS[1] + (by + bh * 0.4) * BOOK_CLOSED_SCALE // middle of the cover
  bookLabel = k.add([
    k.text("Innkeeper's\nBook", { size: 17, font: 'rpgTitle', align: 'center' }),
    k.pos(labelX, labelY),
    k.anchor('center'),
    k.color(...NIGHT_TEXT),
    k.z(9),
  ])
  k.onKeyPress('escape', closeBook)
}

function buildScene() {
  const width = k.width()
  const height = k.height()
  const wallHeight = height * 0.6

  k.add([k.sprite('innBg', { width, height }), k.pos(0, 0), k.z(0)])

  const [bannerW, bannerH] = NIGHT_BANNER_SIZE
  const nightPanel = k.add([
    k.sprite('nightBanner'),
    k.pos(width - NEXT_NIGHT_MARGIN, NEXT_NIGHT_MARGIN),
    k.anchor('topright'),
    k.z(9),
  ])
  nightText = nightPanel.add([
    k.text('', { size: 17, font: 'rpgTitle', align: 'center', width: bannerW - 36 }),
    k.pos(-bannerW / 2, bannerH / 2),
    k.anchor('center'),
    k.color(...NIGHT_TEXT),
    k.z(10),
  ])
  updateNightText()

  nightErrorText = k.add([
    k.text('', { size: 24, font: 'rpg', align: 'center', width: 760 }),
    k.pos(width / 2, wallHeight + 100),
    k.anchor('center'),
    k.color(...ERROR_TEXT),
    k.z(10),
  ])

  makeBook()
  nextNightBtn = makeNextNightButton('Next Night')

  nextNightBtn.onClick(() => {
    if (nextNightBtn.disabled) return
    if (bookState === 'open') closeBook()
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

onMounted(async () => {
  // Kaplay wraps the font URL in an unquoted css url(), which breaks on the pack's "(size 12)" filename.
  const blobUrl = async (url) => URL.createObjectURL(await (await fetch(url)).blob())
  const [fontBlobUrl, titleBlobUrl] = await Promise.all([blobUrl(rpgFont), blobUrl(rpgTitleFont)])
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
  k.setCursor(CURSOR_DEFAULT)
  k.loadSprite('innBg', innBg)
  k.loadSprite('nextNightNormal', nextNightNormal)
  k.loadSprite('nextNightSelected', nextNightSelected)
  k.loadSprite('nextNightPressed', nextNightPressed)
  k.loadSprite('nightBanner', nightBanner)
  Object.entries(packButtons).forEach(([path, url]) => k.loadSprite(path.split('/').pop().replace('.png', ''), url))
  k.loadSprite('closeIcon', closeIcon)
  k.loadSprite('foodCard', foodCard, { slice9: { left: 28, right: 28, top: 28, bottom: 28 } })
  Object.entries(pantryParts).forEach(([path, url]) => k.loadSprite(path.split('/').pop().replace('.png', ''), url))
  k.loadSprite('divider', divider)
  k.loadFont('rpg', fontBlobUrl, { filter: 'nearest' })
  k.loadFont('rpgTitle', titleBlobUrl, { filter: 'nearest' })
  const bookStrip = (from, to) => ({ sliceX: 8, sliceY: 1, anims: { run: { from, to, speed: 16 } } })
  k.loadSprite('bookOpening', bookOpening, bookStrip(0, 7))
  k.loadSprite('bookClosing', bookClosing, bookStrip(0, 7))
  buildScene()
})

watch(() => [props.currentNight, props.innStateError], updateNightText)
watch(
  () => [props.pantryItems, props.isPantryLoading, props.pantryError],
  () => {
    if (bookState === 'open' && bookSection === 'pantry') showBookPage(BOOK_SECTIONS.find((sec) => sec.id === 'pantry'))
  },
)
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
