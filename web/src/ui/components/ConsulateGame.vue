<script setup>
// The consulate's UI: the same Kaplay book as the inn's (see InnGame.vue), drawn over the consulate scene.
import { onMounted, onBeforeUnmount, ref, watch } from 'vue'
import kaplay from 'kaplay'
import { freshFontNames } from '../fontNames.js'
import { onCopiedText, onPastedText, onSelectAll, onTypedCharacter } from '../typedCharacters.js'
import { addFieldTextWithSelection, createFieldSelection, editSelected, isDoubleClick, textWidth, visibleRange } from '../fieldSelection.js'
import { hideLoadingBar } from '../hideLoadingBar.js'
import { addTextLayer, OWN_SELECTION } from '../textLayer.js'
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
// One animated strip per dimension (32 frames side by side), named after it: Hylee.png, Salaria.png...
const islandStrips = import.meta.glob('../../assets/islands/*.png', { eager: true, query: '?url', import: 'default' })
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
let stopTextLayer = null // removes the selectable text layer over the canvas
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

// Breaks a sentence into lines a text box can hold, cutting words that are too long on their own.
function wrapLines(text, chars = BOX_CHARS) {
  const lines = []
  let line = ''
  text.split(/\s+/).forEach((word) => {
    for (let rest = word; rest; rest = rest.slice(chars)) {
      const chunk = rest.slice(0, chars)
      if (line && line.length + 1 + chunk.length <= chars) line += ` ${chunk}`
      else {
        if (line) lines.push(line)
        line = chunk
      }
    }
  })
  if (line) lines.push(line)
  return lines
}
const textBoxHeight = (lines) => Math.max(40, 18 + lines.length * 20) // the frame's 9-slice breaks below this

// Headshots: the first idle frame of each species' sprite sheet (6 x 2 frames of 32 x 32), cropped to the head.
// `span` is the x-range the sprite really covers inside the 16 x 16 crop, used to centre it.
const SPECIES_HEADS = {
  quidam: { head: [7, 2], span: [2, 16] },
  pyrophore: { head: [9, 0], span: [2, 14] },
  plantagenet: { head: [7, 1], span: [1, 16] },
  merfolk: { head: [8, 2], span: [1, 16] },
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
let focusedField = null // { page, form, key } while a field has the keyboard
const selection = createFieldSelection() // the selected text of the focused field
const stopTyping = [] // removes the keyboard listeners when the book goes away

function setField(form, key, value) {
  form[key] = value
  focusedField = null
  rebuildBookPage()
}

// A box you type in: click it, type, Backspace deletes, Enter or touching any other control lets go. The label is
// printed inside the box ahead of the value, and long values scroll so the end stays visible. `side` = page.
function addTextField(side, y, label, form, key) {
  const { width, height } = TEXT_FIELD
  const focused = focusedField?.form === form && focusedField.key === key
  const typed = String(form[key])
  const field = addBookObj(BOOK_PAGES_X[side], y, [k.area({ shape: new k.Rect(k.vec2(0, 0), width, height) }), k.z(12)])
  // BGbox_01A has a 12px transparent margin, so the visible frame is the field's rectangle.
  field.add([k.sprite('foodCard', { width: width + 24, height: height + 24 }), k.pos(-12, -12), k.z(11)])
  const room = Math.max(1, BOX_CHARS - label.length - 1)
  const visible = typed.slice(-room)
  const shown = typed || focused ? `${label} ${visible}${focused ? '_' : ''}` : label
  const textStyle = { size: 17, font: FONT.rpgTitle, letterSpacing: -2 }
  const selected = focused ? visibleRange(selection.range(), typed.length, visible.length) : null
  if (selected) {
    addFieldTextWithSelection(k, field, { prefix: `${label} `, visible, from: selected[0], to: selected[1], color: PAGE_BODY, textStyle, x: 16, y: height / 2, cursor: true })
  } else {
    field.add([
      k.text(shown, textStyle),
      OWN_SELECTION,
      k.pos(16, height / 2),
      k.anchor('left'),
      k.color(...(typed || focused ? PAGE_BODY : PAGE_SUB)),
      k.z(13),
    ])
  }
  field.onHover(() => k.setCursor(CURSOR_CLICKABLE))
  field.onHoverEnd(() => k.setCursor(CURSOR_DEFAULT))
  field.onClick(() => {
    // A double-click selects the whole value; pressing and dragging selects part of it.
    if (isDoubleClick() && focused && typed) selection.selectAll(typed)
    else selection.startDrag(k, { left: field.pos.x + 16 + textWidth(k, `${label} `, textStyle), offset: typed.length - visible.length, visible, textStyle })
    focusedField = { page: bookSection, form, key }
    rebuildBookPage()
  })
}

// Keyboard for the focused field (registered once, with the book).
function listenForTyping() {
  const typing = () => focusedField && focusedField.page === bookSection && bookState === 'open' && !pageAnim
  const edit = (change, deleting = false) => {
    if (!typing()) return
    const { form, key } = focusedField
    const value = String(form[key])
    const range = selection.range()
    form[key] = range ? editSelected(value, range, change, { deleting }) : change(value)
    selection.clear()
    rebuildBookPage()
  }
  const append = (ch) => (value) => value + ch
  stopTyping.push(onTypedCharacter((ch) => edit(append(ch))))
  stopTyping.push(onPastedText((text) => edit((value) => [...text].reduce((v, ch) => append(ch)(v), value))))
  stopTyping.push(
    onCopiedText(() => {
      if (!typing()) return null
      const value = String(focusedField.form[focusedField.key])
      const range = selection.range()
      return range ? value.slice(...range) : value
    }),
  )
  stopTyping.push(
    onSelectAll(() => {
      if (!typing()) return false
      selection.selectAll(String(focusedField.form[focusedField.key]))
      rebuildBookPage()
      return true
    }),
  )
  k.onMouseMove(() => {
    if (selection.isDragging() && selection.dragMove(k)) rebuildBookPage()
  })
  k.onMouseRelease(() => selection.endDrag())
  k.onKeyPressRepeat('backspace', () => edit((value) => value.slice(0, -1), true))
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

// ───────────── dimension islands ─────────────

const ISLAND_FRAMES = 32
const ISLAND_FPS = 8
const ISLAND_BADGE_X = 150 // a heading's badge sits to the right of its dimension name, from the page's content edge
const ISLAND_BADGE_DY = 12
const ISLAND_BADGE_HEIGHT = 40 // a badge is at most this tall: about a heading's height, whatever the island
const ISLAND_BADGE_MAX_SCALE = 0.5
// The frames' heights in the strips, so every island fits the same height (Hylee's is the tallest)
const ISLAND_FRAME_HEIGHT = { Boucania: 81, Hylee: 95, Nimbe: 63, Noctambulie: 70, Salaria: 65, Tesselle: 60 }
const loadedIslands = new Set()

// "NOCTAMBULIE" -> "Noctambulie", the strip's file name; the accent of Hylée is dropped like the file's
const islandName = (dimension) => {
  const name = String(dimension).normalize('NFD').replace(/[\u0300-\u036f]/g, '')
  return name[0].toUpperCase() + name.slice(1).toLowerCase()
}

function loadIslands() {
  Object.entries(islandStrips).forEach(([path, url]) => {
    const name = path.split('/').pop().replace('.png', '')
    k.loadSprite(`island${name}`, url, { sliceX: ISLAND_FRAMES, sliceY: 1, anims: { run: { from: 0, to: ISLAND_FRAMES - 1, loop: true, speed: ISLAND_FPS } } })
    loadedIslands.add(name)
  })
}

// The dimension's island, animated, centred on (x, y) in book coordinates. Nothing for a dimension with no strip.
function addDimensionBadge(x, y, dimension) {
  const name = islandName(dimension)
  if (!loadedIslands.has(name)) return
  addBookObj(x, y, [k.sprite(`island${name}`, { anim: 'run' }), k.anchor('center'), k.scale(Math.min(ISLAND_BADGE_MAX_SCALE, ISLAND_BADGE_HEIGHT / (ISLAND_FRAME_HEIGHT[name] ?? 80))), k.z(14)])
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

// The last hearing, as the consulate reports it. The first spread is the hearing itself: its number, the nights it
// read and the total it collected. Then one spread per crossing (a dimension's lane): quota and fee on the left,
// who boarded and what each paid on the right. A lane that nobody boarded has no per-unit fee or collected amount.
// A long list (nights read, boarded travellers) goes on over further spreads so that nothing is cut off.
const BOARDED_PER_SPREAD = 4
const NIGHT_LINES_PER_SPREAD = 5
const FEE_UNIT_LABEL = { PER_KG: 'Per kg', PER_TRAVELLER: 'Each' }
const quotaLine = (c) => `Quota ${c.quotaUsed}/${c.entryQuota}`
const indented = (text) => ` ${text}` // a leading space = sub-line, in the page's second colour
const chunks = (list, size) => Array.from({ length: Math.max(1, Math.ceil(list.length / size)) }, (_, i) => list.slice(i * size, (i + 1) * size))

function hearingRecords(report) {
  const nightLines = report.nightsRead.length ? wrapLines(report.nightsRead.join(', '), BOX_CHARS - 1) : ['None']
  const summaries = chunks(nightLines, NIGHT_LINES_PER_SPREAD).map((lines, part, all) => ({ summary: true, lines, part, parts: all.length }))
  const crossings = report.crossings.flatMap((crossing) =>
    chunks(crossing.boardedTravellers, BOARDED_PER_SPREAD).map((ids, part, all) => ({ crossing, ids, part, parts: all.length })),
  )
  return [...summaries, ...crossings]
}

function showHearing() {
  if (props.errors.hearing) return addPageNote(props.errors.hearing)
  const report = props.lastHearing
  if (!report) return addPageNote(props.isLoading ? 'Loading...' : 'No hearing held yet.')
  showRecordSpreads(
    hearingRecords(report),
    (x, top, record) => {
      if (record.summary) {
        addBookText(x + 14, top + 14, record.parts > 1 ? `Hearing ${report.number} (${record.part + 1}/${record.parts})` : `Hearing ${report.number}`, 17, TITLE_GOLD, FONT.rpgTitle)
        addTextBox(x, top + 36, ['Nights read', ...record.lines.map(indented)])
        return
      }
      const { crossing } = record
      addBookText(x + 14, top + 14, crossing.dimension, 17, TITLE_GOLD, FONT.rpgTitle)
      addDimensionBadge(x + ISLAND_BADGE_X, top + ISLAND_BADGE_DY, crossing.dimension)
      addTextBox(x, top + 36, [laneName(crossing.lane), quotaLine(crossing), `Lost ${crossing.quotaLost}`])
      addTextBox(x, top + 120, [`Fee ${money(crossing.crossingFee)}`, `Got ${crossing.collected == null ? '-' : money(crossing.collected)}`])
    },
    (x, top, record) => {
      if (record.summary) {
        addBookText(x + 14, top + 14, 'Collected', 17, TITLE_GOLD, FONT.rpgTitle)
        addTextBox(x, top + 36, ['Total', indented(money(report.totalCollected))])
        addTextBox(x, top + 36 + 58 + 6, ['Crossings', indented(report.crossings.length)])
        return
      }
      const { crossing } = record
      addBookText(x + 14, top + 14, record.parts > 1 ? `Boarded ${record.part + 1}/${record.parts}` : 'Boarded', 17, TITLE_GOLD, FONT.rpgTitle)
      const lines = record.ids.length ? record.ids.map(idLine) : ['Nobody']
      addTextBox(x, top + 36, lines)
      const unit = FEE_UNIT_LABEL[crossing.feeUnit] ?? 'Each'
      addTextBox(x, top + 36 + textBoxHeight(lines) + 6, [`${unit} ${crossing.feePerUnit == null ? '-' : money(crossing.feePerUnit)}`, `Total ${money(report.totalCollected)}`])
    },
  )
}

const laneOf = (dimension, name) => dimension.lanes.find((l) => String(l.lane).toUpperCase() === name)
const laneName = (name) => String(name)[0] + String(name).slice(1).toLowerCase()

// One spread per dimension: on the left each lane's status and how many wait for it (and, for the convoy, how many it
// needs before it leaves); on the right the rules in force, a box per kind: the quotas (kg on the current lane,
// travellers elsewhere), then the fees.
function laneLines(dimension, name) {
  const lane = laneOf(dimension, name)
  const waiting = lane ? `Wait ${lane.waitingTravellers}` : 'Wait -'
  const threshold = lane?.departureThreshold // the travellers a convoy needs before it leaves: only set on that lane
  return [`${laneName(name)} ${lane?.status ?? '-'}`, indented(threshold == null ? waiting : `${waiting} min ${threshold}`)]
}

function showDimensions() {
  if (props.errors.dimensions) return addPageNote(props.errors.dimensions)
  if (!props.dimensions.length) return addPageNote(props.isLoading ? 'Loading...' : 'No dimensions.')
  showRecordSpreads(
    props.dimensions,
    (x, top, dimension) => {
      addBookText(x + 14, top + 14, dimension.dimension, 17, TITLE_GOLD, FONT.rpgTitle)
      addDimensionBadge(x + ISLAND_BADGE_X, top + ISLAND_BADGE_DY, dimension.dimension)
      addTextBox(x, top + 36, LANES.flatMap((name) => laneLines(dimension, name)))
    },
    (x, top, dimension) => {
      const rule = (name, pick) => `${laneName(name)} ${pick(laneOf(dimension, name)) ?? '-'}`
      addRulesHeading(x + 14, top + 10, 'Quota')
      addTextBox(x, top + 26, LANES.map((name) => rule(name, (l) => l?.entryQuota)))
      addRulesHeading(x + 14, top + 116, 'Fee')
      addTextBox(x, top + 130, LANES.map((name) => rule(name, (l) => (l?.crossingFee == null ? null : money(l.crossingFee)))))
    },
  )
}

// Edit rules: one dimension at a time, with the rules of all three lanes on the page: the quotas on the left, the
// fees on the right. A lane whose two fields are both empty is left out of the deposit, so the consulate closes it.
// Every field can be cleared at any time (click it, Backspace). The deposit replaces the dimension's whole set of rules.
const DIMENSION_ROW_Y = 206 // the stepper's label line; its row sits 32 below
const QUOTA_HEADING_Y = 263
const QUOTA_FIELD_Y = [276, 320, 364]
const FEE_FIELD_Y = [236, 280, 324]
const RULES_BUTTON_POS = [376, 394]
const rulesForm = { dimension: DIMENSIONS[0] }
let rulesPending = false // a deposit is awaiting the app's answer
let rulesMessage = null // { text, error } shown under the "Fee" heading

// What is typed for each dimension, kept while you move around the book, so a cleared field stays cleared. A draft
// starts as the rules in force. A deposit only takes effect at the next hearing and the consulate keeps reporting the
// old rules until then, so a submitted draft stays on screen; all drafts are dropped when a hearing has been held.
const drafts = {}

function draftFor(dimensionName) {
  if (drafts[dimensionName]) return drafts[dimensionName]
  const dimension = props.dimensions.find((d) => d.dimension === dimensionName)
  const draft = Object.fromEntries(
    LANES.map((name) => {
      const lane = dimension && laneOf(dimension, name)
      const served = lane && lane.status !== 'CLOSED'
      return [
        name,
        { entryQuota: served && lane.entryQuota != null ? String(lane.entryQuota) : '', crossingFee: served && lane.crossingFee != null ? String(lane.crossingFee) : '' },
      ]
    }),
  )
  if (dimension) drafts[dimensionName] = draft // before the consulate answers, there is nothing to keep yet
  return draft
}

function chooseDimension(value) {
  rulesMessage = null
  setField(rulesForm, 'dimension', value)
}

// The lanes to deposit: the ones not left empty (an empty lane closes). The consulate judges the values.
function rulesToSend() {
  const dimension = props.dimensions.find((d) => d.dimension === rulesForm.dimension) ?? { lanes: [] }
  const draft = draftFor(rulesForm.dimension)
  const lanes = []
  for (const name of LANES) {
    const { entryQuota, crossingFee } = draft[name]
    if (entryQuota === '' && crossingFee === '') continue // left empty: the lane closes
    lanes.push({ lane: laneOf(dimension, name)?.lane ?? name, entryQuota: Number(entryQuota), crossingFee: Number(crossingFee) })
  }
  return { lanes }
}

function sendRules() {
  focusedField = null
  const { lanes } = rulesToSend()
  rulesPending = true
  rulesMessage = { text: 'Sending...' }
  emit('submit-rules', { dimension: rulesForm.dimension, lanes })
  rebuildBookPage()
}

// A column heading with a dark shadow so it stays readable on the page.
function addRulesHeading(x, y, label) {
  addBookText(x + 1, y + 1, label, 17, INK, FONT.rpgTitle)
  addBookText(x, y, label, 17, TITLE_GOLD, FONT.rpgTitle)
}

function showRulesForm() {
  addChoiceStepper(0, '', DIMENSION_ROW_Y, DIMENSIONS, rulesForm.dimension, chooseDimension)
  addRulesHeading(PAGE_CONTENT_X[0] + 14, QUOTA_HEADING_Y, 'Quota')
  const draft = draftFor(rulesForm.dimension)
  LANES.forEach((name, i) => {
    addTextField(0, QUOTA_FIELD_Y[i], laneName(name), draft[name], 'entryQuota')
    addTextField(1, FEE_FIELD_Y[i], laneName(name), draft[name], 'crossingFee')
  })
  addRulesHeading(PAGE_CONTENT_X[1] + 14, PAGE_TOP[1] + 14, 'Fee')
  addDimensionBadge(PAGE_CONTENT_X[1] + 160, PAGE_TOP[1] + ISLAND_BADGE_DY, rulesForm.dimension) // the dimension being edited
  if (rulesMessage) {
    const [line] = wrapLines(rulesMessage.text) // one line: the fields start right under it
    addBookText(PAGE_CONTENT_X[1] + 14, PAGE_TOP[1] + 34, line, 17, rulesMessage.error ? PAGE_SUB : PAGE_BODY, FONT.rpgTitle)
  }
  addBookButton(...RULES_BUTTON_POS, 'Submit', sendRules, () => props.isBusy)
}

// Passage files: type an existence number (and a visit, or none for the current one) on the left, read the file on the right.
const fileForm = { existenceNumber: '', visit: '' }
const FILE_FIELD_Y = [218, 262]
const FILE_BUTTON_POS = [BOOK_PAGES_X[0] + TEXT_FIELD.width / 2, 330]
const FILE_STATUS_Y = 360

function sendLookUp() {
  focusedField = null
  emit('look-up', { existenceNumber: fileForm.existenceNumber, visit: fileForm.visit === '' ? null : Number(fileForm.visit) })
  rebuildBookPage()
}

function showFiles() {
  addTextField(0, FILE_FIELD_Y[0], 'ID', fileForm, 'existenceNumber')
  addTextField(0, FILE_FIELD_Y[1], 'Visit', fileForm, 'visit')
  addBookButton(...FILE_BUTTON_POS, 'Look up', sendLookUp)
  const file = props.passageFile
  const note = props.errors.file ?? (props.hasLookedUp && !file ? 'No such file.' : null)
  if (note && !file) addStatusText(BOOK_PAGES_X[0], FILE_STATUS_Y, { text: note, error: Boolean(props.errors.file) })
  if (!file) return
  const x = PAGE_CONTENT_X[1]
  const top = PAGE_TOP[1]
  addTextBox(BOOK_PAGES_X[0], FILE_STATUS_Y + 4, [file.dimension.slice(0, BOX_CHARS)]) // under the button
  addDimensionBadge(BOOK_PAGES_X[0] + TEXT_BOX_WIDTH - 30, FILE_STATUS_Y + 4 + 20, file.dimension)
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
  hideLoadingBar(k)
  stopTextLayer = addTextLayer(k, container.value)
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
  loadIslands()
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

let knownHearing = null
watch(() => props.status, (status) => {
  if (status && knownHearing !== null && status.currentHearing !== knownHearing) {
    Object.keys(drafts).forEach((name) => delete drafts[name]) // the deposits are in force now: show them
    rulesMessage = null
  }
  knownHearing = status?.currentHearing ?? knownHearing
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
      rulesMessage = props.errors.action ? { text: props.errors.action, error: true } : { text: 'Queued!' }
      refreshPage()
    }
  },
)

onBeforeUnmount(() => {
  stopTyping.forEach((stop) => stop())
  if (stopTextLayer) stopTextLayer()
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
