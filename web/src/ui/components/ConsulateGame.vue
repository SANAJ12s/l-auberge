<script setup>
// The consulate's UI: the same Kaplay book as the inn's (see InnGame.vue), drawn over the consulate scene.
import { onMounted, onBeforeUnmount, ref, watch } from 'vue'
import kaplay from 'kaplay'
import { freshFontNames } from '../fontNames.js'
import gauntletCursor from '../../assets/RPG UI pack (by Franuka)/Individual files/2x/Cursors/Gauntlet.png'
import gauntletMagicCursor from '../../assets/RPG UI pack (by Franuka)/Individual files/2x/Cursors/Gauntlet_Magic.png'

import buttonNormal from '../../assets/RPG UI pack (by Franuka)/Individual files/3x/Buttons/Button_03A_Normal.png'
import buttonSelected from '../../assets/RPG UI pack (by Franuka)/Individual files/3x/Buttons/Button_03A_Selected.png'
import buttonPressed from '../../assets/RPG UI pack (by Franuka)/Individual files/3x/Buttons/Button_03A_Pressed.png'
import banner from '../../assets/RPG UI pack (by Franuka)/Individual files/3x/Title banners/BannerSmall_01A.png'

import bookOpening from '../../assets/RPG UI pack (by Franuka)/Individual files/2x/Spellbook & Tabs/Spellbook_Opening.png'
import bookClosing from '../../assets/RPG UI pack (by Franuka)/Individual files/2x/Spellbook & Tabs/Spellbook_Closing.png'
import pageNextAnim from '../../assets/RPG UI pack (by Franuka)/Individual files/2x/Spellbook & Tabs/Spellbook_NextPage.png'
import pagePrevAnim from '../../assets/RPG UI pack (by Franuka)/Individual files/2x/Spellbook & Tabs/Spellbook_PreviousPage.png'
import foodCard from '../../assets/RPG UI pack (by Franuka)/Individual files/2x/Background boxes/BGbox_01A.png'
import closeIcon from '../../assets/RPG UI pack (by Franuka)/Individual files/2x/Mini icons/Icon_32.png'
// 2x pack bookmarks (64x64): 01 red, 02 magenta, 03 green, 04 orange, 05 blue. Keyed by file name, e.g. Tab01_Right_Normal.
const packTabs = import.meta.glob('../../assets/RPG UI pack */Individual files/2x/Spellbook & Tabs/Tab0[1-5]_{Right,Bottom}_*.png', {
  eager: true,
  query: '?url',
  import: 'default',
})
// 2x pointing hands (32x32) used as the page-turn arrows and steppers: 02 blue = idle, 03 gold = hovered.
const pageArrows = import.meta.glob('../../assets/RPG UI pack */Individual files/2x/Cursors/Hand0[23]_{Left,Right}.png', {
  eager: true,
  query: '?url',
  import: 'default',
})
const speciesSheets = import.meta.glob('../../assets/carrefour_sprites/*_sheet.png', { eager: true, query: '?url', import: 'default' })
import rpgFont from '../../assets/RPG UI pack (by Franuka)/Fonts/FantasyRPGtext (size 12).ttf'
import rpgTitleFont from '../../assets/RPG UI pack (by Franuka)/Fonts/FantasyRPGtitle (size 17).ttf'

const FONT = freshFontNames('rpg', 'rpgTitle')

const CURSOR_DEFAULT = `url("${gauntletCursor}") 5 5, auto`
const CURSOR_CLICKABLE = `url("${gauntletMagicCursor}") 5 5, pointer`

const props = defineProps({
  status: { type: Object, default: null },
  dimensions: { type: Array, default: () => [] },
  lastHearing: { type: Object, default: null },
  passageFile: { type: Object, default: null },
  hasLookedUp: { type: Boolean, default: false },
  errors: { type: Object, default: () => ({}) },
  isLoading: { type: Boolean, default: false },
  isBusy: { type: Boolean, default: false }, // a hearing or a rules submission is in flight
})
const emit = defineEmits(['refresh', 'hold-hearing', 'submit-rules', 'look-up', 'leave'])

const container = ref(null)
let k = null
let hearingText = null
let actionErrorText = null
let holdBtn = null

// Resurrect-64 palette (Kerrie Lake), as in the inn.
const INK = [46, 34, 47]
const WOOD_FRAME_DARK = [76, 62, 36]
const WOOD_FRAME = [158, 69, 57]
const NIGHT_TEXT = [251, 185, 84]
const ERROR_TEXT = [240, 79, 120]
const TITLE_GOLD = [176, 104, 8]
const PAGE_HEADING = WOOD_FRAME
const PAGE_BODY = WOOD_FRAME_DARK
const PAGE_SUB = [110, 39, 39]

// ───────────── buttons ─────────────

const BUTTON_SIZE = [144, 48] // 3x pack button
const MARGIN = 16
const PRESSED_LABEL_NUDGE = 3

function addButtonText(parent, label, w, origin = [0, 0], z = 6) {
  return parent.add([
    k.text(label, { size: 17, font: FONT.rpgTitle, align: 'center', width: w - 24 }),
    k.pos(...origin),
    k.anchor('center'),
    k.color(...WOOD_FRAME_DARK),
    k.z(z),
  ])
}

function setDisabled(btn, disabled) {
  btn.disabled = disabled
  btn.sprite = disabled ? 'buttonPressed' : 'buttonNormal'
}

// Pack sign button on the canvas. (x, y) = top-left corner.
function makeButton(x, y, label, onPick) {
  const [w, h] = BUTTON_SIZE
  const btn = k.add([k.sprite('buttonNormal'), k.pos(x, y), k.area(), k.z(5)])
  btn.disabled = false
  const labelText = addButtonText(btn, label, w, [w / 2, h / 2])
  const nudge = (dy) => (labelText.pos.y = h / 2 + dy)
  btn.onHover(() => {
    if (!btn.disabled) btn.sprite = 'buttonSelected'
    k.setCursor(CURSOR_CLICKABLE)
  })
  btn.onHoverEnd(() => {
    k.setCursor(CURSOR_DEFAULT)
    nudge(0)
    if (!btn.disabled) btn.sprite = 'buttonNormal'
  })
  btn.onMousePress(() => {
    if (btn.disabled || !btn.isHovering()) return
    btn.sprite = 'buttonPressed'
    nudge(PRESSED_LABEL_NUDGE)
  })
  btn.onMouseRelease(() => {
    nudge(0)
    if (!btn.disabled) btn.sprite = btn.isHovering() ? 'buttonSelected' : 'buttonNormal'
  })
  btn.onClick(() => {
    if (!btn.disabled) onPick()
  })
  return btn
}

// ───────────── the book ─────────────

// 2x pack animation strips, 8 frames of 512x480. Frame 0 of the opening strip is the closed book.
const BOOK_CLOSED_BOX = [236, 148, 252, 328] // closed-book bounds inside frame 0 (hitbox)
const BOOK_CLOSED_SCALE = 0.5
const BOOK_CLOSED_POS = [-102, 286] // closed book sits bottom-left
const BOOK_OPEN_POS = [224, -47] // open book centred on the canvas
const BOOK_ANIM_SECONDS = 0.5
const PAGE_TURN_FPS = 24
const PAGE_TURN_DROP = 128 // the page-turn strip is 128px shorter than the opening one

let book = null
let bookState = 'closed' // closed | opening | open | closing
let bookMenu = [] // everything drawn on the open book, in order; the first bookPageStart are the bookmarks
let bookPageStart = 0
let bookLabel = null
let bookSection = null
let bookTabs = []
let pageAnim = null

function placeBook(t) {
  const s = BOOK_CLOSED_SCALE + (1 - BOOK_CLOSED_SCALE) * t
  book.scale = k.vec2(s, s)
  book.pos = k.vec2(
    BOOK_CLOSED_POS[0] + (BOOK_OPEN_POS[0] - BOOK_CLOSED_POS[0]) * t,
    BOOK_CLOSED_POS[1] + (BOOK_OPEN_POS[1] - BOOK_CLOSED_POS[1]) * t,
  )
}

// Everything on a page: position is local to the open book.
function addBookObj(x, y, comps) {
  const obj = k.add([k.pos(BOOK_OPEN_POS[0] + x, BOOK_OPEN_POS[1] + y), ...comps])
  bookMenu.push(obj)
  return obj
}

function addBookText(x, y, label, size, color, font = FONT.rpg, letterSpacing = 0) {
  addBookObj(x, y, [k.text(label, { size, font, letterSpacing }), k.anchor('left'), k.color(...color), k.z(13)])
}

// Big golden title with a dark drop shadow so it stays readable on the page. (x, y) = centre.
function addBookTitle(x, y, label) {
  ;[1, 0].forEach((o) =>
    addBookObj(x + o, y + o, [k.text(label, { size: 34, font: FONT.rpgTitle }), k.anchor('center'), k.color(...(o ? INK : TITLE_GOLD)), k.z(o ? 12 : 13)]),
  )
}

// Bookmarks: three stick out of the right edge; the red X that shuts the book hangs at the bottom left;
// "Edit rules" hangs from the foot of the Dimensions pages.
const BOOK_SECTIONS = [
  { id: 'hearing', tab: 'Tab01', label: 'Hearing' }, // red
  { id: 'dimensions', tab: 'Tab05', label: 'Dimensions' }, // blue
  { id: 'files', tab: 'Tab02', label: 'Files' }, // purple
]
const CLOSE_TAB = { id: 'close', tab: 'Tab01', label: 'Close', pos: [72, 456], bottom: true, keep: true, icon: true }
const BOTTOM_TABS = {
  dimensions: [{ id: 'rules', tab: 'Tab03', label: 'Edit rules', title: 'Edit rules', pos: [300, 456], bottom: true }], // green
}
const PAGE_GROUP = { dimensions: 'dimensions', rules: 'dimensions' }
// The page the book opens on: no bookmark.
const STATUS_SECTION = { id: 'status', title: 'Consulate' }
const SECTIONS_BY_ID = Object.fromEntries([STATUS_SECTION, ...BOOK_SECTIONS, CLOSE_TAB, ...Object.values(BOTTOM_TABS).flat()].map((s) => [s.id, s]))

const BOOK_TAB_X = 492 // flag centre, over the book's right edge
const BOOK_TAB_Y = [196, 246, 296]
const BOOK_TAB_HITBOX = [44, 28]
const BOTTOM_TAB_HITBOX = [32, 50] // the ribbon inside its 64x64 sprite
const BOOK_CENTER_X = 256 // the spine, in book coordinates

function refreshBookTabs() {
  bookTabs.forEach((t) => {
    const lit = t.hovered || (t.section.bottom && bookSection === t.section.id)
    t.flag.sprite = `${t.section.tab}_${t.section.bottom ? 'Bottom' : 'Right'}_${lit ? 'Selected' : 'Normal'}`
  })
}

// Bookmarks are named on hover (they carry no text).
function wireBookmark(obj, tab, hint) {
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
  obj.onClick(() => selectBookSection(tab.section))
  bookTabs.push(tab)
}

function addBookTab(section, y) {
  const [w, h] = BOOK_TAB_HITBOX
  const obj = k.add([k.pos(BOOK_OPEN_POS[0] + BOOK_TAB_X, BOOK_OPEN_POS[1] + y), k.area({ shape: new k.Rect(k.vec2(-w / 2, -h / 2), w, h) }), k.z(12)])
  const flag = obj.add([k.sprite(`${section.tab}_Right_Normal`), k.pos(0, 0), k.anchor('center'), k.z(12)])
  const hint = [1, 0].map((o) =>
    obj.add([k.text(section.label, { size: 34, font: FONT.rpgTitle }), k.pos(34 + o, o), k.anchor('left'), k.color(...(o ? INK : NIGHT_TEXT)), k.z(o ? 13 : 14), k.opacity(0)]),
  )
  wireBookmark(obj, { section, flag, hovered: false }, hint)
  bookMenu.push(obj)
}

function addBottomTab(section) {
  const [w, h] = BOTTOM_TAB_HITBOX
  const obj = k.add([k.pos(BOOK_OPEN_POS[0] + section.pos[0], BOOK_OPEN_POS[1] + section.pos[1]), k.area({ shape: new k.Rect(k.vec2(-w / 2, -h / 2 + 5), w, h) }), k.z(12)])
  const ribbon = obj.add([k.sprite(`${section.tab}_Bottom_Normal`), k.pos(0, 0), k.anchor('center'), k.z(12)])
  if (section.icon) ribbon.add([k.sprite('closeIcon'), k.pos(0, -4), k.anchor('center'), k.z(13)])
  const hint = [1, 0].map((o) =>
    obj.add([k.text(section.label, { size: 34, font: FONT.rpgTitle }), k.pos(o, 44 + o), k.anchor('top'), k.color(...(o ? INK : NIGHT_TEXT)), k.z(o ? 13 : 14), k.opacity(0)]),
  )
  wireBookmark(obj, { section, flag: ribbon, hovered: false }, hint)
  return obj
}

// Bottom bookmarks are created once per group and kept outside bookMenu while the group is open: rebuilding
// them with the page would put new ones under the cursor, where they would receive the very click being
// dispatched and loop forever.
let bottomGroup = null
let bottomTabObjs = []

function removeBottomTabs() {
  bottomTabObjs.forEach((obj) => obj.destroy())
  bottomTabObjs = []
  bottomGroup = null
  bookTabs = bookTabs.filter((t) => !t.section.bottom || t.section.keep)
}

function addBottomTabs(group) {
  bottomGroup = group
  BOTTOM_TABS[group].forEach((section) => bottomTabObjs.push(addBottomTab(section)))
}

// Page-turn arrow: a pointing hand (dir = 'Left' | 'Right') centred on (x, y) in book coordinates.
function addPageArrow(x, y, dir, onPick) {
  const arrow = addBookObj(x, y, [k.sprite(`Hand02_${dir}`), k.anchor('center'), k.area(), k.z(12)])
  arrow.onHover(() => {
    arrow.sprite = `Hand03_${dir}`
    k.setCursor(CURSOR_CLICKABLE)
  })
  arrow.onHoverEnd(() => {
    arrow.sprite = `Hand02_${dir}`
    k.setCursor(CURSOR_DEFAULT)
  })
  arrow.onClick(() => onPick())
}

// ───────────── page layout ─────────────

const BOOK_PAGES_X = [62, 284] // left / right page text start
const PAGE_TOP = [218, 192] // top of the content (the left page has the title above it)
const PAGE_CONTENT_X = [60, 284]
const NAV_Y = 412
const ARROW_X = [76, 440] // centres of the prev / next arrows, at the outer foot of each page
const BOX_CHARS = 14 // a text box holds about this many characters of the page font

// Framed text box. `lines` is a list of strings (a leading space = sub-line). `face` is a species name: the box
// then shows its headshot on the left, with the text beside it.
const TEXT_BOX_WIDTH = 170
const FACE_BOX_CHARS = 11 // the headshot takes some of the box's width
const textBoxHeight = (lines) => Math.max(40, 18 + lines.length * 20) // the frame's 9-slice breaks below this

// Headshots: the first idle frame of each species' sprite sheet (6 x 2 frames of 32 x 32), cropped to the head.
// `span` is the x-range the sprite really covers inside the 16 x 16 crop, used to centre it.
const SPECIES_HEADS = {
  quidam: { head: [7, 2], span: [2, 16] },
  pyrophore: { head: [9, 0], span: [2, 14] },
  plantagenet: { head: [7, 1], span: [1, 16] },
  ondin: { head: [8, 2], span: [1, 16] },
  menhir: { head: [10, 1], span: [0, 13] },
}
const SPECIES_SHEET = [192, 64]
const HEAD_CROP = 16
const HEAD_SCALE = 3

function addTextBox(x, y, lines, face = null) {
  const h = textBoxHeight(lines)
  const key = String(face).toLowerCase()
  const head = face && SPECIES_HEADS[key]
  const textIndent = head ? HEAD_CROP * HEAD_SCALE + 20 : 22 // with a headshot, the text starts to its right
  addBookObj(x - 12, y - 12, [k.sprite('foodCard', { width: TEXT_BOX_WIDTH + 24, height: h + 24 }), k.z(11)])
  if (head) {
    const size = HEAD_CROP * HEAD_SCALE
    const quad = k.quad(head.head[0] / SPECIES_SHEET[0], head.head[1] / SPECIES_SHEET[1], HEAD_CROP / SPECIES_SHEET[0], HEAD_CROP / SPECIES_SHEET[1])
    addBookObj(x + 8 + ((HEAD_CROP - head.span[0] - head.span[1]) * HEAD_SCALE) / 2, y + (h - size) / 2, [k.sprite(`${key}Sheet`, { quad }), k.scale(HEAD_SCALE), k.z(12)])
  }
  lines.forEach((text, i) => {
    const textY = y + (h - lines.length * 20) / 2 + 10 + i * 20
    addBookText(x + textIndent, textY, text, 17, text.startsWith(' ') ? PAGE_SUB : PAGE_BODY, FONT.rpgTitle, -2)
  })
}

function addPageNote(text) {
  addBookText(BOOK_PAGES_X[0], PAGE_TOP[0] + 12, text, 17, PAGE_BODY, FONT.rpgTitle)
}

function addStatusText(x, y, message) {
  addBookObj(x, y, [k.text(message.text, { size: 17, font: FONT.rpgTitle, width: TEXT_BOX_WIDTH, letterSpacing: -2 }), k.color(...(message.error ? PAGE_SUB : PAGE_BODY)), k.z(13)])
}

// Sign-style button from the pack. (x, y) = centre. `busy` greys it out.
function addBookButton(x, y, label, onPick, busy = () => false) {
  const [w] = BUTTON_SIZE
  const btn = addBookObj(x, y, [k.sprite(busy() ? 'buttonPressed' : 'buttonNormal'), k.anchor('center'), k.area(), k.z(12)])
  addButtonText(btn, label, w, [0, busy() ? PRESSED_LABEL_NUDGE : 0], 13)
  btn.onHover(() => {
    if (!busy()) btn.sprite = 'buttonSelected'
    k.setCursor(CURSOR_CLICKABLE)
  })
  btn.onHoverEnd(() => {
    if (!busy()) btn.sprite = 'buttonNormal'
    k.setCursor(CURSOR_DEFAULT)
  })
  btn.onMousePress(() => {
    if (!busy() && btn.isHovering()) btn.sprite = 'buttonPressed'
  })
  btn.onMouseRelease(() => {
    if (!busy()) btn.sprite = btn.isHovering() ? 'buttonSelected' : 'buttonNormal'
  })
  btn.onClick(() => {
    if (!busy()) onPick()
  })
}

// ───────────── spreads, page turns ─────────────

let spread = 0 // which record of the open page is shown

const turnDirection = (delta) => (delta > 0 ? 'next' : 'prev')

// Prev / next arrows at the foot of the book, only where there is a spread to turn to.
function addSpreadArrows(current, total) {
  const turn = (delta) => {
    spread += delta
    rebuildBookPage(turnDirection(delta))
  }
  if (current > 0) addPageArrow(ARROW_X[0], NAV_Y, 'Left', () => turn(-1))
  if (current < total - 1) addPageArrow(ARROW_X[1], NAV_Y, 'Right', () => turn(1))
}

// Shows one record per spread and the arrows to turn between them.
function showRecordSpreads(records, drawLeft, drawRight) {
  spread = Math.min(spread, records.length - 1)
  const record = records[spread]
  drawLeft(PAGE_CONTENT_X[0], PAGE_TOP[0], record)
  drawRight(PAGE_CONTENT_X[1], PAGE_TOP[1], record)
  addSpreadArrows(spread, records.length)
}

// Page-turn animation: the old page is cleared, the book's own page-turn plays over it, then the new page is
// drawn. While it plays, other page changes are ignored.
function turnToPage(section, direction) {
  if (bookState !== 'open' || pageAnim) return
  bookMenu.splice(bookPageStart).forEach((obj) => obj.destroy())
  k.setCursor(CURSOR_DEFAULT)
  const anim = k.add([k.sprite(direction === 'next' ? 'pageNext' : 'pagePrev'), k.pos(BOOK_OPEN_POS[0], BOOK_OPEN_POS[1] + PAGE_TURN_DROP), k.z(9)])
  pageAnim = anim
  anim.play('run', {
    onEnd: () => {
      if (pageAnim !== anim) return // the book was closed meanwhile
      stopPageTurn()
      if (bookState === 'open' && bookSection === section.id) showBookPage(section)
    },
  })
}

function stopPageTurn() {
  pageAnim?.destroy()
  pageAnim = null
}

// Rebuilt on the next frame: new controls appear under the cursor and would otherwise receive the very click
// that is still being dispatched, rebuilding forever.
function rebuildBookPage(direction = null) {
  k.wait(0, () => {
    if (bookState !== 'open' || !bookSection || pageAnim) return
    if (direction) turnToPage(SECTIONS_BY_ID[bookSection], direction)
    else showBookPage(SECTIONS_BY_ID[bookSection])
  })
}

// ───────────── text fields and steppers ─────────────

const TEXT_FIELD = { width: 170, height: 40 }
let focusedField = null // { page, form, key, max, allow } while a field has the keyboard

function setField(form, key, value) {
  form[key] = value
  focusedField = null
  rebuildBookPage()
}

// A box you type in: click it, type, Backspace deletes, Enter or touching any other control lets go. The label is
// printed inside the box ahead of the value, and long values scroll so the end stays visible. `side` = page.
function addTextField(side, y, label, form, key, { max = 24, allow = null } = {}) {
  const { width, height } = TEXT_FIELD
  const focused = focusedField?.form === form && focusedField.key === key
  const typed = String(form[key])
  const field = addBookObj(BOOK_PAGES_X[side], y, [k.area({ shape: new k.Rect(k.vec2(0, 0), width, height) }), k.z(12)])
  // BGbox_01A has a 12px transparent margin, so the visible frame is the field's rectangle.
  field.add([k.sprite('foodCard', { width: width + 24, height: height + 24 }), k.pos(-12, -12), k.z(11)])
  const room = Math.max(1, BOX_CHARS - label.length - 1)
  const shown = typed || focused ? `${label} ${typed.slice(-room)}${focused ? '_' : ''}` : label
  field.add([
    k.text(shown, { size: 17, font: FONT.rpgTitle, letterSpacing: -2 }),
    k.pos(16, height / 2),
    k.anchor('left'),
    k.color(...(typed || focused ? PAGE_BODY : PAGE_SUB)),
    k.z(13),
  ])
  field.onHover(() => k.setCursor(CURSOR_CLICKABLE))
  field.onHoverEnd(() => k.setCursor(CURSOR_DEFAULT))
  field.onClick(() => {
    focusedField = { page: bookSection, form, key, max, allow }
    rebuildBookPage()
  })
}

// Keyboard for the focused field (registered once, with the book).
function listenForTyping() {
  const typing = () => focusedField && focusedField.page === bookSection && bookState === 'open' && !pageAnim
  const edit = (change) => {
    if (!typing()) return
    const { form, key } = focusedField
    form[key] = change(String(form[key]))
    rebuildBookPage()
  }
  const append = (ch) => (value) => (value.length < focusedField.max && (!focusedField.allow || focusedField.allow.test(ch)) ? value + ch : value)
  k.onCharInput((ch) => edit(append(ch)))
  k.onKeyPressRepeat('backspace', () => edit((value) => value.slice(0, -1)))
  k.onKeyPress('enter', () => {
    if (!typing()) return
    focusedField = null
    rebuildBookPage()
  })
}

const STEPPER_X = [
  [82, 152, 222], // left page: previous hand, value, next hand
  [306, 376, 446], // right page
]

// Steps through a fixed list of words, wrapping around at both ends. `side` = page (0 left, 1 right).
function addChoiceStepper(side, label, labelY, options, current, onChange) {
  const [prevX, valueX, nextX] = STEPPER_X[side]
  const y = labelY + 32
  const step = (delta) => onChange(options[(options.indexOf(current) + delta + options.length) % options.length])
  addBookText(BOOK_PAGES_X[side], labelY, label, 17, PAGE_HEADING, FONT.rpgTitle)
  addPageArrow(prevX, y, 'Left', () => step(-1))
  addBookObj(valueX, y, [k.text(current, { size: 17, font: FONT.rpgTitle, letterSpacing: -2 }), k.anchor('center'), k.color(...PAGE_BODY), k.z(13)])
  addPageArrow(nextX, y, 'Right', () => step(1))
}

// ───────────── pages ─────────────

const DIMENSIONS = ['SALARIA', 'BOUCANIA', 'HYLEE', 'NIMBE', 'NOCTAMBULIE', 'TESSELLE']
const LANES = ['PORTAL', 'CURRENT', 'CONVOY']
const money = (amount) => Number(amount ?? 0).toFixed(2)
const idLine = (id) => `#${String(id).slice(0, BOX_CHARS - 1)}`

// Opening page: where the consulate stands.
function showStatus() {
  if (props.errors.status) return addPageNote(props.errors.status)
  if (!props.status) return addPageNote(props.isLoading ? 'Loading...' : 'No news yet.')
  const x = PAGE_CONTENT_X[0]
  const top = PAGE_TOP[0]
  addTextBox(x, top + 36, [`Hearing ${props.status.currentHearing}`])
  addTextBox(x, top + 82, [`Received ${props.status.lastReceivedNight}`])
  addTextBox(x, top + 128, [`Read ${props.status.lastReadNight}`])
}

// One spread per crossing of the last hearing (a dimension's lane): quota and fee on the left, who boarded and what
// each paid on the right. A lane that nobody boarded has no per-unit fee or collected amount.
const MAX_BOARDED_LINES = 4
const FEE_UNIT_LABEL = { PER_KG: 'Per kg', PER_TRAVELLER: 'Each' }
const quotaLine = (c) => `Quota ${c.quotaUsed}/${c.entryQuota}`
function showHearing() {
  if (props.errors.hearing) return addPageNote(props.errors.hearing)
  const report = props.lastHearing
  if (!report) return addPageNote(props.isLoading ? 'Loading...' : 'No hearing held yet.')
  if (!report.crossings.length) return addPageNote(`Hearing ${report.number}: nobody crossed.`)
  showRecordSpreads(
    report.crossings,
    (x, top, crossing) => {
      addBookText(x + 14, top + 14, crossing.dimension, 17, TITLE_GOLD, FONT.rpgTitle)
      addTextBox(x, top + 36, [laneName(crossing.lane), quotaLine(crossing), `Lost ${crossing.quotaLost}`])
      addTextBox(x, top + 120, [`Fee ${money(crossing.crossingFee)}`, `Got ${money(crossing.collected)}`])
    },
    (x, top, crossing) => {
      addBookText(x + 14, top + 14, `Boarded (hearing ${report.number})`, 17, TITLE_GOLD, FONT.rpgTitle)
      const ids = crossing.boardedTravellers.map(idLine)
      const shown = ids.length > MAX_BOARDED_LINES ? [...ids.slice(0, MAX_BOARDED_LINES - 1), `+${ids.length - MAX_BOARDED_LINES + 1} more`] : ids
      const lines = shown.length ? shown : ['Nobody']
      addTextBox(x, top + 36, lines)
      const unit = FEE_UNIT_LABEL[crossing.feeUnit] ?? 'Each'
      addTextBox(x, top + 36 + textBoxHeight(lines) + 6, [`${unit} ${crossing.feePerUnit == null ? '-' : money(crossing.feePerUnit)}`, `Total ${money(report.totalCollected)}`])
    },
  )
}

const laneOf = (dimension, name) => dimension.lanes.find((l) => String(l.lane).toUpperCase() === name)
const laneName = (name) => String(name)[0] + String(name).slice(1).toLowerCase()

// One spread per dimension: lane statuses and the queue on the left, the rules in force on the right.
function showDimensions() {
  if (props.errors.dimensions) return addPageNote(props.errors.dimensions)
  if (!props.dimensions.length) return addPageNote(props.isLoading ? 'Loading...' : 'No dimensions.')
  showRecordSpreads(
    props.dimensions,
    (x, top, dimension) => {
      addBookText(x + 14, top + 14, dimension.dimension, 17, TITLE_GOLD, FONT.rpgTitle)
      addTextBox(x, top + 36, LANES.map((name) => `${name} ${laneOf(dimension, name)?.status ?? '-'}`))
      const waiting = dimension.lanes.reduce((n, l) => n + l.waitingTravellers, 0)
      const threshold = laneOf(dimension, 'CONVOY')?.departureThreshold // travellers a convoy needs before it leaves; 0 while the lane has no rules
      addTextBox(x, top + 120, [`Waiting ${waiting}`, `Convoy min ${threshold > 0 ? threshold : '-'}`])
    },
    (x, top, dimension) => {
      addBookText(x + 14, top + 14, 'Rules', 17, TITLE_GOLD, FONT.rpgTitle)
      const rule = (name, pick) => `${laneName(name)} ${pick(laneOf(dimension, name)) ?? '-'}`
      addTextBox(x, top + 36, LANES.map((name) => rule(name, (l) => l?.entryQuota)))
      addTextBox(x, top + 36 + 78 + 6, LANES.map((name) => rule(name, (l) => (l?.crossingFee == null ? null : money(l.crossingFee)))))
    },
  )
}

// Edit rules: pick a dimension and a lane on the left, type the quota and fee on the right. The consulate closes
// every lane a submission leaves out, so the lanes already open are sent along with the edited one.
const ROOM_FIELD_Y = [222, 276, 330]
const RULES_BUTTON_POS = [376, 394]
const RULES_STATUS_Y = 336
const rulesForm = { dimension: DIMENSIONS[0], lane: LANES[0], entryQuota: '', crossingFee: '' }
let rulesPending = false
let rulesMessage = null // { text, error } shown under the fields

// Fills the fields with the rules currently in force for the chosen lane (empty when the lane is closed).
function loadRulesForm() {
  const lane = laneOf(props.dimensions.find((d) => d.dimension === rulesForm.dimension) ?? { lanes: [] }, rulesForm.lane)
  rulesForm.entryQuota = lane?.entryQuota != null && lane.status !== 'CLOSED' ? String(lane.entryQuota) : ''
  rulesForm.crossingFee = lane?.crossingFee != null && lane.status !== 'CLOSED' ? String(lane.crossingFee) : ''
}

function chooseRules(field, value) {
  rulesForm[field] = value
  rulesMessage = null
  loadRulesForm()
  setField(rulesForm, field, value)
}

function sendRules() {
  focusedField = null
  const quota = rulesForm.entryQuota
  const fee = rulesForm.crossingFee
  const problem = quota === '' || fee === '' || Number.isNaN(Number(fee)) ? 'Type a quota and a fee.' : null
  if (problem) {
    rulesMessage = { text: problem, error: true }
    return rebuildBookPage()
  }
  const dimension = props.dimensions.find((d) => d.dimension === rulesForm.dimension)
  const open = (dimension?.lanes ?? [])
    .filter((l) => String(l.lane).toUpperCase() !== rulesForm.lane && l.status !== 'CLOSED' && l.entryQuota != null)
    .map((l) => ({ lane: l.lane, entryQuota: l.entryQuota, crossingFee: l.crossingFee }))
  const edited = { lane: laneOf(dimension ?? { lanes: [] }, rulesForm.lane)?.lane ?? rulesForm.lane, entryQuota: Number(quota), crossingFee: Number(fee) }
  rulesPending = true
  rulesMessage = { text: 'Sending...' }
  emit('submit-rules', { dimension: rulesForm.dimension, lanes: [...open, edited] })
  rebuildBookPage()
}

function showRulesForm() {
  addChoiceStepper(0, 'Dimension', ROOM_FIELD_Y[0], DIMENSIONS, rulesForm.dimension, (v) => chooseRules('dimension', v))
  addChoiceStepper(0, 'Lane', ROOM_FIELD_Y[1] + 20, LANES, rulesForm.lane, (v) => chooseRules('lane', v))
  addTextField(1, ROOM_FIELD_Y[0] + 2, 'Quota', rulesForm, 'entryQuota', { max: 5, allow: /\d/ })
  addTextField(1, ROOM_FIELD_Y[1], 'Fee', rulesForm, 'crossingFee', { max: 7, allow: /[\d.]/ })
  if (rulesMessage) addStatusText(BOOK_PAGES_X[1], RULES_STATUS_Y, rulesMessage)
  addBookButton(...RULES_BUTTON_POS, 'Submit', sendRules, () => props.isBusy)
}

// Passage files: type an existence number (and a visit, or none for the current one) on the left, read the file on the right.
const fileForm = { existenceNumber: '', visit: '' }
const FILE_FIELD_Y = [218, 262]
const FILE_BUTTON_POS = [BOOK_PAGES_X[0] + TEXT_FIELD.width / 2, 330]
const FILE_STATUS_Y = 360

function sendLookUp() {
  focusedField = null
  const id = fileForm.existenceNumber.trim()
  if (id) emit('look-up', { existenceNumber: id, visit: fileForm.visit === '' ? null : Number(fileForm.visit) })
  rebuildBookPage()
}

function showFiles() {
  addTextField(0, FILE_FIELD_Y[0], 'ID', fileForm, 'existenceNumber')
  addTextField(0, FILE_FIELD_Y[1], 'Visit', fileForm, 'visit', { max: 3, allow: /\d/ })
  addBookButton(...FILE_BUTTON_POS, 'Look up', sendLookUp)
  const file = props.passageFile
  const note = props.errors.file ?? (props.hasLookedUp && !file ? 'No such file.' : null)
  if (note && !file) addStatusText(BOOK_PAGES_X[0], FILE_STATUS_Y, { text: note, error: Boolean(props.errors.file) })
  if (!file) return
  const x = PAGE_CONTENT_X[1]
  const top = PAGE_TOP[1]
  addTextBox(BOOK_PAGES_X[0], FILE_STATUS_Y + 4, [file.dimension.slice(0, BOX_CHARS)]) // under the button
  addTextBox(x, top, [idLine(file.existenceNumber).slice(0, FACE_BOX_CHARS), file.species.slice(0, FACE_BOX_CHARS), laneName(file.lane), `V${file.visit} ${file.massKg}kg`], file.species)
  addTextBox(x, top + 104, [file.status, `Opened ${file.openedAtHearing}`, `Boarded ${file.boardedAtHearing ?? '-'}`, `Fee ${money(file.feePaid)}`])
}

// ───────────── showing pages ─────────────

function showBookPage(section) {
  bookMenu.splice(bookPageStart).forEach((obj) => obj.destroy())
  k.setCursor(CURSOR_DEFAULT)
  addBookTitle(147, 200, section.title ?? section.label)
  const group = PAGE_GROUP[section.id] ?? null
  if (group !== bottomGroup) {
    removeBottomTabs()
    if (group) addBottomTabs(group)
  }
  refreshBookTabs()
  if (section.id === 'status') return showStatus()
  if (section.id === 'hearing') return showHearing()
  if (section.id === 'dimensions') return showDimensions()
  if (section.id === 'rules') return showRulesForm()
  showFiles()
}

// A bookmark turns the page on its own side: left of the spine flips back, the right-edge ones and those right of it flip forward.
const turnDirectionOf = (section) => (section.pos && section.pos[0] < BOOK_CENTER_X ? 'prev' : 'next')

function selectBookSection(section) {
  if (bookState !== 'open' || pageAnim) return
  if (section.id === 'close') return closeBook()
  const sameSection = bookSection === section.id
  const direction = turnDirectionOf(section)
  focusedField = null
  bookSection = section.id
  spread = 0
  if (section.id === 'hearing' || section.id === 'dimensions') emit('refresh') // ask the app for fresh figures
  if (section.id === 'rules') {
    rulesMessage = null
    loadRulesForm()
  }
  refreshBookTabs()
  if (sameSection) showBookPage(section)
  else turnToPage(section, direction)
}

function showBookMenu() {
  bookTabs = []
  BOOK_SECTIONS.forEach((section, i) => addBookTab(section, BOOK_TAB_Y[i]))
  bookMenu.push(addBottomTab(CLOSE_TAB))
  bookPageStart = bookMenu.length
  bookSection = STATUS_SECTION.id
  spread = 0
  emit('refresh')
  showBookPage(STATUS_SECTION)
}

function clearBookMenu() {
  stopPageTurn()
  removeBottomTabs()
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
  book = k.add([k.sprite('bookOpening', { frame: 0 }), k.pos(...BOOK_CLOSED_POS), k.scale(BOOK_CLOSED_SCALE), k.area({ shape: new k.Rect(k.vec2(bx, by), bw, bh) }), k.z(8)])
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
  bookLabel = k.add([k.text('Consulate\nBook', { size: 17, font: FONT.rpgTitle, align: 'center' }), k.pos(labelX, labelY), k.anchor('center'), k.color(...NIGHT_TEXT), k.z(9)])
  k.onKeyPress('escape', closeBook)
  listenForTyping()
}

// ───────────── the canvas around the book ─────────────

function updateHearingText() {
  if (hearingText) hearingText.text = props.status ? `Hearing ${props.status.currentHearing}` : '...'
}

function buildScene() {
  const width = k.width()
  const height = k.height()
  const [bannerW, bannerH] = BUTTON_SIZE // the banner is the same size as a button

  const panel = k.add([k.sprite('banner'), k.pos(width - MARGIN, MARGIN), k.anchor('topright'), k.z(9)])
  hearingText = panel.add([
    k.text('', { size: 17, font: FONT.rpgTitle, align: 'center', width: bannerW - 36 }),
    k.pos(-bannerW / 2, bannerH / 2),
    k.anchor('center'),
    k.color(...NIGHT_TEXT),
    k.z(10),
  ])
  updateHearingText()

  makeButton(width - MARGIN - bannerW - MARGIN - BUTTON_SIZE[0], MARGIN, 'Leave', () => emit('leave'))

  actionErrorText = k.add([
    k.text('', { size: 24, font: FONT.rpg, align: 'center', width: 760 }),
    k.pos(width / 2, height - 36),
    k.anchor('center'),
    k.color(...ERROR_TEXT),
    k.z(10),
  ])

  makeBook()
  holdBtn = makeButton(width - MARGIN - BUTTON_SIZE[0], height - MARGIN - BUTTON_SIZE[1], 'Hold hearing', () => {
    holdPending = true
    emit('hold-hearing')
  })
  setDisabled(holdBtn, props.isBusy)
}

onMounted(async () => {
  // Kaplay wraps the font URL in an unquoted css url(), which breaks on the pack's "(size 12)" filename.
  const blobUrl = async (url) => URL.createObjectURL(await (await fetch(url)).blob())
  const [fontBlobUrl, titleBlobUrl] = await Promise.all([blobUrl(rpgFont), blobUrl(rpgTitleFont)])
  if (!container.value) return // unmounted while loading
  k = kaplay({
    width: 960,
    height: 540,
    stretch: true,
    letterbox: true,
    crisp: true,
    pixelDensity: 1,
    background: [0, 0, 0, 0], // transparent: the scene's canvas draws the consulate underneath
    loadingScreen: false,
    root: container.value,
    global: false,
  })
  k.setCursor(CURSOR_DEFAULT)
  k.loadSprite('buttonNormal', buttonNormal)
  k.loadSprite('buttonSelected', buttonSelected)
  k.loadSprite('buttonPressed', buttonPressed)
  k.loadSprite('banner', banner)
  Object.entries(packTabs).forEach(([path, url]) => k.loadSprite(path.split('/').pop().replace('.png', ''), url))
  Object.entries(pageArrows).forEach(([path, url]) => k.loadSprite(path.split('/').pop().replace('.png', ''), url))
  k.loadSprite('closeIcon', closeIcon)
  Object.entries(speciesSheets).forEach(([path, url]) => k.loadSprite(path.split('/').pop().replace('_sheet.png', 'Sheet'), url))
  k.loadSprite('foodCard', foodCard, { slice9: { left: 28, right: 28, top: 28, bottom: 28 } })
  k.loadFont(FONT.rpg, fontBlobUrl, { filter: 'nearest' })
  k.loadFont(FONT.rpgTitle, titleBlobUrl, { filter: 'nearest' })
  const bookStrip = (from, to) => ({ sliceX: 8, sliceY: 1, anims: { run: { from, to, speed: 16 } } })
  k.loadSprite('bookOpening', bookOpening, bookStrip(0, 7))
  k.loadSprite('bookClosing', bookClosing, bookStrip(0, 7))
  const pageStrip = { sliceX: 8, sliceY: 1, anims: { run: { from: 0, to: 7, speed: PAGE_TURN_FPS } } }
  k.loadSprite('pageNext', pageNextAnim, pageStrip)
  k.loadSprite('pagePrev', pagePrevAnim, pageStrip)
  buildScene()
})

// Redraws the open page when the data behind it changes.
function refreshPage() {
  if (bookState === 'open' && bookSection && !pageAnim) showBookPage(SECTIONS_BY_ID[bookSection])
}

watch(() => props.status, () => {
  updateHearingText()
  refreshPage()
})
watch(() => [props.dimensions, props.lastHearing, props.passageFile, props.hasLookedUp, props.errors.file, props.errors.hearing, props.errors.dimensions, props.isLoading], refreshPage)

let holdPending = false
watch(
  () => props.isBusy,
  (isBusy) => {
    if (holdBtn) setDisabled(holdBtn, isBusy)
    if (isBusy) return
    if (holdPending) {
      holdPending = false
      if (actionErrorText) actionErrorText.text = props.errors.action ?? ''
    }
    if (rulesPending) {
      rulesPending = false
      rulesMessage = props.errors.action ? { text: props.errors.action, error: true } : { text: 'Rules submitted!' }
      refreshPage()
    }
  },
)

onBeforeUnmount(() => {
  if (k) k.quit()
})
</script>

<template>
  <div ref="container" class="consulate-game"></div>
</template>

<style scoped>
.consulate-game {
  position: fixed;
  inset: 0;
  width: 100vw;
  height: 100vh;
}
.consulate-game :deep(canvas) {
  position: absolute;
  inset: 0;
  display: block;
  width: 100%;
  height: 100%;
}
</style>
