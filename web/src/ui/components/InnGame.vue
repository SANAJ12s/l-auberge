<script setup>
import { onMounted, onBeforeUnmount, ref, watch } from 'vue'
import kaplay from 'kaplay'
import { freshFontNames } from '../fontNames.js'
import { onCopiedText, onPastedText, onSelectAll, onTypedCharacter } from '../typedCharacters.js'
import { addFieldTextWithSelection, createFieldSelection, editSelected, isDoubleClick, textWidth, visibleRange } from '../fieldSelection.js'
import { hideLoadingBar } from '../hideLoadingBar.js'
import { addTextLayer, OWN_SELECTION } from '../textLayer.js'
import InnScene from './InnScene.vue'
import gauntletCursor from '../../assets/RPG UI pack (by Franuka)/Individual files/2x/Cursors/Gauntlet.png'
import gauntletMagicCursor from '../../assets/RPG UI pack (by Franuka)/Individual files/2x/Cursors/Gauntlet_Magic.png'

import nextNightNormal from '../../assets/RPG UI pack (by Franuka)/Individual files/3x/Buttons/Button_03A_Normal.png'
import nextNightSelected from '../../assets/RPG UI pack (by Franuka)/Individual files/3x/Buttons/Button_03A_Selected.png'
import nextNightPressed from '../../assets/RPG UI pack (by Franuka)/Individual files/3x/Buttons/Button_03A_Pressed.png'
import nightBanner from '../../assets/RPG UI pack (by Franuka)/Individual files/3x/Title banners/BannerSmall_01A.png'
import scroll from '../../assets/pngaaa-2624905-795x1012.png'
import clipboard from '../../assets/clipboard.png' // minecraft-clipboard-document-interface-79b7.png with its checkerboard made transparent
import scrollFont from '../../assets/fonts/Almendra-Bold.ttf' // smooth serif: the pixel fonts are hard to read at this size
// Species sprite sheets, keyed by file name, e.g. quidam_sheet; the scroll crops each one's head.
const speciesSheets = import.meta.glob('../../assets/carrefour_sprites/*_sheet.png', { eager: true, query: '?url', import: 'default' })

import bookOpening from '../../assets/RPG UI pack (by Franuka)/Individual files/2x/Spellbook & Tabs/Spellbook_Opening.png'
import bookClosing from '../../assets/RPG UI pack (by Franuka)/Individual files/2x/Spellbook & Tabs/Spellbook_Closing.png'
import pageNextAnim from '../../assets/RPG UI pack (by Franuka)/Individual files/2x/Spellbook & Tabs/Spellbook_NextPage.png'
import pagePrevAnim from '../../assets/RPG UI pack (by Franuka)/Individual files/2x/Spellbook & Tabs/Spellbook_PreviousPage.png'
import foodCard from '../../assets/RPG UI pack (by Franuka)/Individual files/2x/Background boxes/BGbox_01A.png'
import closeIcon from '../../assets/RPG UI pack (by Franuka)/Individual files/2x/Mini icons/Icon_32.png'
import divider from '../../assets/RPG UI pack (by Franuka)/Individual files/2x/Dividers/Divider_01.png'
// Pantry layout pieces (2x): stock bar frame + fills, and food icons.
const pantryParts = import.meta.glob(
  [
    '../../assets/RPG UI pack */Individual files/2x/Sliders & Bars/Slider01_{Box,Bar01,Bar02,Bar03,Bar04}.png',
    '../../assets/RPG UI pack */Individual files/2x/Mini icons/Icon_{03,05,10,16}.png',
    '../../assets/RPG UI pack */Individual files/2x/Checkboxes/Checkbox_01A_{On,Off}.png',
  ],
  { eager: true, query: '?url', import: 'default' },
)
// 2x pack bookmarks (64x64): 01 red, 02 magenta, 03 green, 04 orange, 05 blue. Keyed by file name, e.g. Tab01_Right_Normal / Tab01_Bottom_Normal.
const packButtons = import.meta.glob(
  '../../assets/RPG UI pack */Individual files/2x/Spellbook & Tabs/Tab0[1-5]_{Right,Bottom}_*.png',
  { eager: true, query: '?url', import: 'default' },
)
// 2x sign buttons for the clipboard: 02A (96x32) switches views, 02D (32x32) closes it.
const clipButtons = import.meta.glob(
  '../../assets/RPG UI pack */Individual files/2x/Buttons/Button_02{A,D}_*.png',
  { eager: true, query: '?url', import: 'default' },
)
// 2x pointing hands (32x32) used as the page-turn arrows: 02 blue = idle, 03 gold = hovered.
const pageArrows = import.meta.glob(
  '../../assets/RPG UI pack */Individual files/2x/Cursors/Hand0[23]_{Left,Right}.png',
  { eager: true, query: '?url', import: 'default' },
)
import rpgFont from '../../assets/RPG UI pack (by Franuka)/Fonts/FantasyRPGtext (size 12).ttf'
import rpgTitleFont from '../../assets/RPG UI pack (by Franuka)/Fonts/FantasyRPGtitle (size 17).ttf'

const FONT = freshFontNames('rpg', 'rpgTitle', 'scroll')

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
  orders: { type: Array, default: () => [] },
  isOrdering: { type: Boolean, default: false },
  orderError: { type: String, default: null },
  rooms: { type: Array, default: () => [] },
  isRoomsLoading: { type: Boolean, default: false },
  isRoomSubmitting: { type: Boolean, default: false },
  roomsError: { type: String, default: null },
  rejectedRooms: { type: Array, default: () => [] },
  isRejectedRoomsLoading: { type: Boolean, default: false },
  rejectedRoomsError: { type: String, default: null },
  subscriptions: { type: Array, default: () => [] },
  isSubscriptionsLoading: { type: Boolean, default: false },
  isSubscriptionSubmitting: { type: Boolean, default: false },
  subscriptionsError: { type: String, default: null },
  subscriptionSubmitError: { type: String, default: null },
  lastNight: { type: Object, default: null },
  isLastNightLoading: { type: Boolean, default: false },
  lastNightError: { type: String, default: null },
  travellersInInn: { type: Array, default: () => [] }, // the guests the scene shows walking around
  presentTravellers: { type: Array, default: () => [] }, // everyone the Stays page lists
  isPresentLoading: { type: Boolean, default: false },
  presentError: { type: String, default: null },
  traveller: { type: Object, default: null },
  breakdown: { type: Object, default: null }, // the looked-up traveller's ongoing stay bill, null when none
  hasLookedUp: { type: Boolean, default: false },
  isTravellerLoading: { type: Boolean, default: false },
  travellerError: { type: String, default: null },
  isBooking: { type: Boolean, default: false },
  bookError: { type: String, default: null },
  staff: { type: Array, default: () => [] },
  isStaffLoading: { type: Boolean, default: false },
  staffError: { type: String, default: null },
  isHiring: { type: Boolean, default: false },
  hireError: { type: String, default: null },
  rejectedAmenities: { type: Array, default: () => [] },
  isRejectedAmenitiesLoading: { type: Boolean, default: false },
  rejectedAmenitiesError: { type: String, default: null },
  isAmenitySubmitting: { type: Boolean, default: false },
  amenityError: { type: String, default: null },
})
const emit = defineEmits([
  'view-orders',
  'place-order',
  'next-night',
  'pantry',
  'room-plan',
  'rejected-rooms',
  'configure-room',
  'reconfigure-room',
  'subscriptions',
  'subscribe',
  'cancel-subscription',
  'last-night',
  'look-up',
  'book-stay',
  'stays',
  'staff',
  'hire',
  'leave',
  'subscribe-amenity',
  'rejected-amenities',
])

const container = ref(null)
let k = null
let stopTextLayer = null // removes the selectable text layer over the canvas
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

// Button labels use the title font at its native size, like the other in-game labels,
// so the glyphs stay crisp instead of being smudged by a stamped fake bold.
function addButtonText(parent, label, w, color = BUTTON_TEXT, origin = [0, 0], z = 6) {
  return parent.add([
    k.text(label, { size: 17, font: FONT.rpgTitle, align: 'center', width: w - 24 }),
    k.pos(...origin),
    k.anchor('center'),
    k.color(...color),
    k.z(z),
  ])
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

// A pack sign button whose bottom-right corner sits at `corner`.
function makeSignButton(label, corner) {
  const [w, h] = NEXT_NIGHT_SIZE
  const btn = k.add([
    k.sprite('nextNightNormal'),
    k.pos(...corner),
    k.anchor('botright'),
    k.area(),
    k.z(5),
  ])
  btn.isSpriteButton = true
  btn.disabled = false
  const labelOrigin = [-w / 2, -h / 2]
  const labelText = addButtonText(btn, label, w, NEXT_NIGHT_LABEL_COLOR, labelOrigin)
  const nudgeLabel = (dy) => (labelText.pos.y = labelOrigin[1] + dy)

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

// The page helpers (addBookObj, addBookText, addTextBox, addBookButton, addPageArrow) draw inside the open book.
// While the clipboard is drawn they put their objects on the canvas itself, into the clipboard's page list.
let drawOrigin = BOOK_OPEN_POS
let drawList = null
const trackDrawn = (obj) => (drawList ?? bookMenu).push(obj)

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
const BOOK_TITLE_MAX_WIDTH = 170 // what fits a page with a margin on both sides
function addBookTitle(x, y, label) {
  // A long title ("Travellers") tightens its letters, in whole pixels, until it fits the page.
  const style = { size: 34, font: FONT.rpgTitle }
  const width = k.formatText({ text: label, ...style }).width
  if (width > BOOK_TITLE_MAX_WIDTH) style.letterSpacing = -Math.ceil((width - BOOK_TITLE_MAX_WIDTH) / label.length)
  ;[1, 0].forEach((o) =>
    addBookObj(x + o, y + o, [
      k.text(label, style),
      k.anchor('center'),
      k.color(...(o ? INK : TITLE_GOLD)),
      k.z(o ? 12 : 13),
    ]),
  )
}

// Real-book layout: five bookmarks stick out of the right edge. Orders opens the order form, Rooms the room
// plan, Pantry lists the stock, Subs the standing orders, Travellers the guests at the inn. Everything is shown
// inside the book. Orders, Rooms, Subs and Stays also hang bookmarks from the foot of the book (like the food
// ones) for their other pages: view orders; rejected rooms, add room and reconfigure room; subscribe;
// traveller look-up, book stay, add amenity and refused amenities. All of them hang from the bottom right; only the X that shuts the book hangs at the bottom left, and it is always there.
// Coordinates are local to the open-book frame.
const BOOK_SECTIONS = [
  { id: 'orders', tab: 'Tab01', label: 'Orders' }, // red
  { id: 'pantry', tab: 'Tab03', label: 'Pantry' }, // green
  { id: 'rooms', tab: 'Tab05', label: 'Rooms' }, // blue
  { id: 'subscriptions', tab: 'Tab04', label: 'Subs' }, // orange
  { id: 'stays', tab: 'Tab02', label: 'Travellers' }, // purple: everyone at the inn
]
const CLOSE_TAB = { id: 'close', tab: 'Tab01', label: 'Close', pos: [72, 456], bottom: true, keep: true, icon: true } // red
// Bottom bookmarks, by the group of pages they belong to. `pos` is the ribbon centre; `title` heads the page.
const BOTTOM_TABS = {
  orders: [{ id: 'view-orders', tab: 'Tab02', label: 'View orders', title: 'Orders', pos: [300, 456], bottom: true }], // purple
  rooms: [
    { id: 'rejected-rooms', tab: 'Tab01', label: 'Rejected', title: 'Rejected', pos: [300, 456], bottom: true }, // red
    { id: 'configure-room', tab: 'Tab03', label: 'Add room', title: 'Add room', pos: [354, 456], bottom: true }, // green
    { id: 'reconfigure-room', tab: 'Tab04', label: 'Reconfigure', title: 'Reconfigure', pos: [408, 456], bottom: true }, // orange
  ],
  stays: [
    { id: 'traveller', tab: 'Tab01', label: 'Look up', title: 'Traveller', pos: [300, 456], bottom: true }, // red
    { id: 'book-stay', tab: 'Tab03', label: 'Add stay', title: 'Book stay', pos: [354, 456], bottom: true }, // green
    { id: 'amenity', tab: 'Tab04', label: 'Amenity', title: 'Amenity', pos: [408, 456], bottom: true }, // orange
    { id: 'rejected-amenities', tab: 'Tab02', label: 'Refused', title: 'Refused', pos: [462, 456], bottom: true }, // purple
  ],
  subscriptions: [{ id: 'subscribe', tab: 'Tab05', label: 'Subscribe', title: 'New sub', pos: [300, 456], bottom: true }], // blue
}
const PAGE_GROUP = {
  stays: 'stays',
  traveller: 'stays',
  'book-stay': 'stays',
  amenity: 'stays',
  'rejected-amenities': 'stays',
  subscriptions: 'subscriptions',
  subscribe: 'subscriptions',
  orders: 'orders',
  'view-orders': 'orders',
  rooms: 'rooms',
  'rejected-rooms': 'rooms',
  'configure-room': 'rooms',
  'reconfigure-room': 'rooms',
}
// The page the book opens on: no bookmark, titled with the night it summarises.
const LAST_NIGHT_SECTION = {
  id: 'last-night',
  get title() {
    return props.lastNight ? `Night ${props.lastNight.night}` : 'Last night'
  },
}
const SECTIONS_BY_ID = Object.fromEntries(
  [LAST_NIGHT_SECTION, ...BOOK_SECTIONS, CLOSE_TAB, ...Object.values(BOTTOM_TABS).flat()].map((sec) => [sec.id, sec]),
)
const BOOK_TAB_X = 492 // flag center, over the book's right edge
const BOOK_TAB_Y = [196, 246, 296, 346, 396]
const BOOK_TAB_HITBOX = [44, 28]
const PAGE_HEADING = WOOD_FRAME
const PAGE_BODY = WOOD_FRAME_DARK
const PAGE_SUB = [110, 39, 39]
const BOOK_PAGES_X = [62, 284] // left / right page text start

let bookSection = null
let bookTabs = []
let bookPageStart = 0

function refreshBookTabs() {
  bookTabs.forEach((t) => {
    const lit = t.hovered || (t.section.bottom && bookSection === t.section.id)
    t.flag.sprite = `${t.section.tab}_${t.section.bottom ? 'Bottom' : 'Right'}_${lit ? 'Selected' : 'Normal'}`
  })
}

// Bottom bookmarks are created once per group and kept outside bookMenu while the group is open:
// rebuilding them with the page would put new ones under the cursor, where they would receive the very
// click being dispatched and loop forever.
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

function addBottomTab(section) {
  const [w, h] = FOOD_TAB_HITBOX
  const obj = k.add([
    k.pos(BOOK_OPEN_POS[0] + section.pos[0], BOOK_OPEN_POS[1] + section.pos[1]),
    k.area({ shape: new k.Rect(k.vec2(-w / 2, -h / 2 + 5), w, h) }),
    k.z(12),
  ])
  const ribbon = obj.add([k.sprite(`${section.tab}_Bottom_Normal`), k.pos(0, 0), k.anchor('center'), k.z(12)])
  if (section.icon) ribbon.add([k.sprite('closeIcon'), k.pos(0, -4), k.anchor('center'), k.z(13)])
  const hint = [1, 0].map((o) =>
    obj.add([
      k.text(section.label, { size: 34, font: FONT.rpgTitle }),
      k.pos(o, 44 + o),
      k.anchor('top'),
      k.color(...(o ? INK : NIGHT_TEXT)),
      k.z(o ? 13 : 14),
      k.opacity(0),
    ]),
  )
  const tab = { section, flag: ribbon, hovered: false }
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
  bookTabs.push(tab)
  return obj
}

function addBookTab(section, y) {
  const [w, h] = BOOK_TAB_HITBOX
  const obj = k.add([
    k.pos(BOOK_OPEN_POS[0] + BOOK_TAB_X, BOOK_OPEN_POS[1] + y),
    k.area({ shape: new k.Rect(k.vec2(-w / 2, -h / 2), w, h) }),
    k.z(12),
  ])
  const flag = obj.add([k.sprite(`${section.tab}_Right_Normal`), k.pos(0, 0), k.anchor('center'), k.z(12)])
  // Bookmarks carry no text, so the name appears beside the flag on hover.
  const hint = [1, 0].map((o) =>
    obj.add([
      k.text(section.label, { size: 34, font: FONT.rpgTitle }),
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

// Page-turn arrow: a pointing hand (dir = 'Left' | 'Right') centred on (x, y) in book coordinates.
function addPageArrow(x, y, dir, onPick) {
  const arrow = k.add([
    k.sprite(`Hand02_${dir}`),
    k.pos(drawOrigin[0] + x, drawOrigin[1] + y),
    k.anchor('center'),
    k.area(),
    k.z(12),
  ])
  arrow.onHover(() => {
    arrow.sprite = `Hand03_${dir}`
    k.setCursor(CURSOR_CLICKABLE)
  })
  arrow.onHoverEnd(() => {
    arrow.sprite = `Hand02_${dir}`
    k.setCursor(CURSOR_DEFAULT)
  })
  arrow.onClick(() => onPick())
  trackDrawn(arrow)
}

function addBookText(x, y, label, size, color, font = FONT.rpg, letterSpacing = 0) {
  const obj = k.add([
    k.text(label, { size, font, letterSpacing }),
    k.pos(drawOrigin[0] + x, drawOrigin[1] + y),
    k.anchor('left'),
    k.color(...color),
    k.z(13),
  ])
  trackDrawn(obj)
}

// Pantry pages: every food type with its stock, losses and shipments, flowed over the pages
// of the book (left page, right page, next spread...), with left/right arrows to turn the spread.
const PANTRY_PAGE_TOP = [218, 192] // top of the content (left page has the banner above it)
const PANTRY_PAGE_HEIGHT = [110, 210] // left page: one card (the book's curl cuts a second one off); right: two
// Left edge of the content on each page; the paper spans about x 49-245 (left) and 265-469 (right).
const PANTRY_CONTENT_X = [60, 284]
const PANTRY_NAV_Y = 412
const PANTRY_ARROW_X = [76, 440] // centres of the prev / next arrows, at the outer foot of each page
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
      k.text(item.foodType, { size: 34, font: FONT.rpgTitle }),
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
    rebuildBookPage('next')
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
  const obj = k.add([k.pos(drawOrigin[0] + x, drawOrigin[1] + y), ...comps])
  trackDrawn(obj)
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
  addBookText(x + 42, y + 18, item.foodType, 17, PAGE_HEADING, FONT.rpgTitle)
  addStockBar(x + 6, y + 22, item)
  addBookText(x + 104, y + 39, `${item.stockedQuantity}/${item.maxCapacity}`, 17, PAGE_BODY, FONT.rpgTitle)
  addBookText(x + 18, y + 58, `Discarded ${item.totalDiscarded}`, 17, PAGE_BODY, FONT.rpgTitle)
  addBookText(x + 18, y + 78, `Overflowed ${item.totalOverflowed}`, 17, PAGE_BODY, FONT.rpgTitle)
}

// Framed text box used on the one-food pages. `lines` is a list of strings (a leading space = sub-line).
const TEXT_BOX_WIDTH = 170
const textBoxHeight = (lines) => Math.max(40, 18 + lines.length * 20) // the frame's 9-slice breaks below this

// A species' headshot: the sprite sheet key and the crop of its first idle frame (see SPECIES, which is defined later).
function speciesHead(species) {
  return SPECIES.find((sp) => sp.key === String(species).toLowerCase()) ?? null
}

// `face` is a species name: when it has a headshot, the box shows it on the left with the text beside it.
function addTextBox(x, y, lines, face = null, width = TEXT_BOX_WIDTH) {
  const h = textBoxHeight(lines)
  const head = face && speciesHead(face)
  const textIndent = head ? HEAD_CROP * HEAD_SCALE + 20 : 22 // with a headshot, the text starts to its right
  addBookObj(x - 12, y - 12, [k.sprite('foodCard', { width: width + 24, height: h + 24 }), k.z(11)])
  if (head) {
    const size = HEAD_CROP * HEAD_SCALE
    const quad = k.quad(head.head[0] / SPECIES_SHEET[0], head.head[1] / SPECIES_SHEET[1], HEAD_CROP / SPECIES_SHEET[0], HEAD_CROP / SPECIES_SHEET[1])
    addBookObj(x + 8, y + (h - size) / 2, [k.sprite(`${head.key}Sheet`, { quad }), k.scale(HEAD_SCALE), k.z(12)])
  }
  lines.forEach((text, i) => {
    const textY = y + (h - lines.length * 20) / 2 + 10 + i * 20
    addBookText(x + textIndent, textY, text, 17, text.startsWith(' ') ? PAGE_SUB : PAGE_BODY, FONT.rpgTitle, -2)
  })
}

const FOOD_NAME_WIDTH = 140 // room for the name between the icon and the book's spine

// Detail view of one food. Left page: icon, name, stock bar, then Stocked / Discarded / Overflowed in boxes.
function drawFoodStats(item, x, top) {
  const y = top - 10 // start a little higher so the last box stays clear of the page curl
  addBookObj(x - 6, y - 2, [k.sprite(foodStyle(item).icon), k.scale(2), k.z(12)])
  // The name sits beside the icon: shrink long ones (rpgTitle is ~0.86 * size wide per character) so they stay on the page.
  const nameSize = Math.min(34, Math.floor(FOOD_NAME_WIDTH / (item.foodType.length * 0.86)))
  addBookText(x + 66, y + 30, item.foodType, nameSize, PAGE_HEADING, FONT.rpgTitle)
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
        addBookText(x + 14, top + 14, title, 17, TITLE_GOLD, FONT.rpgTitle)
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
  addBookText(x + 14, y + 6, 'Total', 17, TITLE_GOLD, FONT.rpgTitle)
  const lines = [
    `Stock ${sum('stockedQuantity')}/${sum('maxCapacity')}`,
    `Discarded ${sum('totalDiscarded')}`,
    `Overflowed ${sum('totalOverflowed')}`,
  ]
  lines.forEach((text, i) => addBookText(x + 18, y + 26 + i * 19, text, 17, PAGE_BODY, FONT.rpgTitle))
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
  if (props.isPantryLoading) return addBookText(BOOK_PAGES_X[0], PANTRY_PAGE_TOP[0] + 12, 'Loading...', 17, PAGE_BODY, FONT.rpgTitle)
  if (props.pantryError) return addBookText(BOOK_PAGES_X[0], PANTRY_PAGE_TOP[0] + 12, props.pantryError, 17, PAGE_BODY, FONT.rpgTitle)
  if (!props.pantryItems.length) return addBookText(BOOK_PAGES_X[0], PANTRY_PAGE_TOP[0] + 12, 'No pantry data.', 17, PAGE_BODY, FONT.rpgTitle)

  props.pantryItems.forEach(addFoodTab)
  const chosen = props.pantryItems.find((item) => item.foodType === pantryFood)
  if (!chosen) pantryFood = null
  const pages = chosen ? foodDetailPages(chosen) : pantryOverviewPages()

  const spreads = Math.ceil(pages.length / 2)
  pantrySpread = Math.min(pantrySpread, spreads - 1)
  ;[0, 1].forEach((side) => {
    ;(pages[pantrySpread * 2 + side] ?? []).forEach(({ y, draw }) => draw(PANTRY_CONTENT_X[side], PANTRY_PAGE_TOP[side] + y))
  })
  addSpreadArrows(pantrySpread, spreads, turnPantry)
}

// Prev / next arrows at the foot of the book, only where there is a spread to turn to.
function addSpreadArrows(spread, spreads, turn) {
  if (spread > 0) addPageArrow(PANTRY_ARROW_X[0], PANTRY_NAV_Y, 'Left', () => turn(-1))
  if (spread < spreads - 1) addPageArrow(PANTRY_ARROW_X[1], PANTRY_NAV_Y, 'Right', () => turn(1))
}

// Page-turn animation (2x pack strips): the old page is cleared, the book's own page-turn plays over it,
// then the new page is drawn. Frames are 512x352 with the book's bottom 128px higher than in the opening
// strip, hence the drop. While it plays, other page changes are ignored.
const PAGE_TURN_FPS = 24
const PAGE_TURN_DROP = 128
let pageAnim = null

const turnDirection = (delta) => (delta > 0 ? 'next' : 'prev')

function turnToPage(section, direction) {
  if (bookState !== 'open' || pageAnim) return
  bookMenu.splice(bookPageStart).forEach((obj) => obj.destroy())
  k.setCursor(CURSOR_DEFAULT)
  const anim = k.add([
    k.sprite(direction === 'next' ? 'pageNext' : 'pagePrev'),
    k.pos(BOOK_OPEN_POS[0], BOOK_OPEN_POS[1] + PAGE_TURN_DROP),
    k.z(9), // over the book, under the bookmarks and page content
  ])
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

// Rebuilt on the next frame: the new bookmarks/links appear under the cursor and would otherwise
// receive the very click that is still being dispatched, rebuilding forever. Pass a direction when
// the rebuild is a page change, to play the page turn.
function rebuildBookPage(direction = null) {
  k.wait(0, () => {
    if (bookState !== 'open' || !bookSection || pageAnim) return
    if (direction) turnToPage(SECTIONS_BY_ID[bookSection], direction)
    else showBookPage(SECTIONS_BY_ID[bookSection])
  })
}

function turnPantry(delta) {
  pantrySpread += delta
  rebuildBookPage(turnDirection(delta))
}

// Order form: pick a food on the left page, set quantity and delivery delay with the hand arrows on
// the right page, then press the button. The canvas has no text input, hence the steppers.
const ORDER_FOODS = ['PLANT', 'MEAT', 'MINERAL']
const ORDER_FOOD_TOP = 232
const ORDER_FOOD_STEP = 46
const ORDER_FOOD_SIZE = [170, 40]
const STEPPER_X = [
  [82, 152, 222], // left page: previous hand, value, next hand
  [306, 376, 446], // right page
]
const ORDER_QUANTITY_Y = 222 // stepper label; the stepper itself sits 32 below
const ORDER_DELAY_Y = 298
const ORDER_BUTTON_POS = [376, 384]
const ORDER_STATUS_Y = 372
let orderFood = ORDER_FOODS[0]
let orderQuantity = 1
let orderDelay = 0
let orderPending = false // an order we sent is still awaiting the app's answer
let orderMessage = null // { text, error } shown under the food list

function addFoodChoice(type, y) {
  const [w, h] = ORDER_FOOD_SIZE
  const style = PANTRY_FOOD_STYLE[type.toLowerCase()] ?? PANTRY_FOOD_STYLE_FALLBACK
  const row = addBookObj(BOOK_PAGES_X[0], y, [k.area({ shape: new k.Rect(k.vec2(0, 0), w, h) }), k.z(12)])
  // BGbox_01A has a 12px transparent margin, so the visible frame is the row's rectangle.
  row.add([k.sprite('foodCard', { width: w + 24, height: h + 24 }), k.pos(-12, -12), k.z(11)])
  row.add([k.sprite(`Checkbox_01A_${orderFood === type ? 'On' : 'Off'}`), k.pos(6, 4), k.z(12)])
  row.add([k.sprite(style.icon), k.pos(32, 4), k.z(12)])
  row.add([
    k.text(type, { size: 17, font: FONT.rpgTitle }),
    k.pos(64, h / 2), // MINERAL has to end before the frame's right-hand ornament
    k.anchor('left'),
    k.color(...(orderFood === type ? PAGE_HEADING : PAGE_BODY)),
    k.z(13),
  ])
  row.onHover(() => k.setCursor(CURSOR_CLICKABLE))
  row.onHoverEnd(() => k.setCursor(CURSOR_DEFAULT))
  row.onClick(() => {
    orderFood = type
    rebuildBookPage()
  })
}

// Label with a hand arrow on each side of the value. `side` is the page (0 left, 1 right).
function addStepper(side, label, labelY, shown, onPrev, onNext, size = 34, gap = 32) {
  const [prevX, valueX, nextX] = STEPPER_X[side]
  const y = labelY + gap
  addBookText(BOOK_PAGES_X[side], labelY, label, 17, PAGE_HEADING, FONT.rpgTitle)
  addPageArrow(prevX, y, 'Left', onPrev)
  addBookObj(valueX, y, [
    k.text(String(shown), { size, font: FONT.rpgTitle, letterSpacing: size < 34 ? -2 : 0 }),
    k.anchor('center'),
    k.color(...PAGE_BODY),
    k.z(13),
  ])
  addPageArrow(nextX, y, 'Right', onNext)
}

function addNumberStepper(side, label, labelY, value, onChange, gap) {
  addStepper(
    side,
    label,
    labelY,
    value,
    () => onChange(value - 1),
    () => onChange(value + 1),
    34,
    gap,
  )
}

// Steps through a fixed list of words, wrapping around at both ends.
function addChoiceStepper(side, label, labelY, options, current, onChange, gap) {
  const step = (delta) => onChange(options[(options.indexOf(current) + delta + options.length) % options.length])
  addStepper(side, label, labelY, current, () => step(-1), () => step(1), 17, gap)
}

// Sign-style button from the pack (same sprites as Next Night). (x, y) = centre. `busy` greys it out.
function addBookButton(x, y, label, onPick, busy = () => false) {
  const [w, h] = NEXT_NIGHT_SIZE
  const btn = addBookObj(x, y, [
    k.sprite(busy() ? 'nextNightPressed' : 'nextNightNormal'),
    k.anchor('center'),
    k.area(),
    k.z(12),
  ])
  addButtonText(btn, label, w, NEXT_NIGHT_LABEL_COLOR, [0, busy() ? PRESSED_LABEL_NUDGE : 0], 13)
  btn.onHover(() => {
    if (!busy()) btn.sprite = 'nextNightSelected'
    k.setCursor(CURSOR_CLICKABLE)
  })
  btn.onHoverEnd(() => {
    if (!busy()) btn.sprite = 'nextNightNormal'
    k.setCursor(CURSOR_DEFAULT)
  })
  btn.onMousePress(() => {
    if (!busy() && btn.isHovering()) btn.sprite = 'nextNightPressed'
  })
  btn.onMouseRelease(() => {
    if (!busy()) btn.sprite = btn.isHovering() ? 'nextNightSelected' : 'nextNightNormal'
  })
  btn.onClick(() => {
    if (!busy()) onPick()
  })
}

function placeOrder() {
  orderPending = true
  orderMessage = { text: 'Placing order...' }
  emit('place-order', { foodType: orderFood, quantity: orderQuantity, deliveryDelay: orderDelay })
  rebuildBookPage()
}

function showOrderPage() {
  ORDER_FOODS.forEach((type, i) => addFoodChoice(type, ORDER_FOOD_TOP + i * ORDER_FOOD_STEP))
  if (orderMessage) {
    addBookObj(BOOK_PAGES_X[0], ORDER_STATUS_Y, [
      k.text(orderMessage.text, { size: 17, font: FONT.rpgTitle, width: ORDER_FOOD_SIZE[0], letterSpacing: -2 }),
      k.color(...(orderMessage.error ? PAGE_SUB : PAGE_BODY)),
      k.z(13),
    ])
  }
  addNumberStepper(1, 'Quantity', ORDER_QUANTITY_Y, orderQuantity, (v) => {
    orderQuantity = v
    rebuildBookPage()
  })
  addNumberStepper(1, 'Delay (nights)', ORDER_DELAY_Y, orderDelay, (v) => {
    orderDelay = v
    rebuildBookPage()
  })
  addBookButton(...ORDER_BUTTON_POS, 'Place order', placeOrder, () => props.isOrdering)
}

// Orders placed so far, laid out like the shipments: two boxes per page, flowing over the left and
// right pages of each spread, each page titled "Orders n/N" when there is more than one.
const ORDERS_PER_PAGE = 2
let ordersSpread = 0

function orderLines(order) {
  // Short lines: a box holds about 14 characters of this font.
  return [`${order.quantity} ${order.foodType}`, `Night ${order.orderedAtNight} to ${order.deliveryNight}`]
}

function showOrdersList() {
  if (props.orderError) return addBookText(BOOK_PAGES_X[0], PANTRY_PAGE_TOP[0] + 12, props.orderError, 17, PAGE_BODY, FONT.rpgTitle)
  if (!props.orders.length) return addBookText(BOOK_PAGES_X[0], PANTRY_PAGE_TOP[0] + 12, 'No orders yet.', 17, PAGE_BODY, FONT.rpgTitle)

  const pageCount = Math.ceil(props.orders.length / ORDERS_PER_PAGE)
  const spreads = Math.ceil(pageCount / 2)
  ordersSpread = Math.min(ordersSpread, spreads - 1)
  ;[0, 1].forEach((side) => {
    const page = ordersSpread * 2 + side
    if (page >= pageCount) return
    const x = PANTRY_CONTENT_X[side]
    const top = PANTRY_PAGE_TOP[side]
    addBookText(x + 14, top + 14, pageCount > 1 ? `Orders ${page + 1}/${pageCount}` : 'Orders', 17, TITLE_GOLD, FONT.rpgTitle)
    let boxTop = top + 36
    props.orders.slice(page * ORDERS_PER_PAGE, (page + 1) * ORDERS_PER_PAGE).forEach((order) => {
      const lines = orderLines(order)
      addTextBox(x, boxTop, lines)
      boxTop += textBoxHeight(lines) + 6
    })
  })
  addSpreadArrows(ordersSpread, spreads, (delta) => {
    ordersSpread += delta
    rebuildBookPage(turnDirection(delta))
  })
}

// Rooms: one room per spread (settings and free places on the left, occupants on the right), and the
// rejected rooms the same way (what was refused on the left, the reason on the right).
const OCCUPANTS_PER_SPREAD = 2 // a room with more occupants gets one spread per pair of them
const MAX_REASON_LINES = 8
const BOX_CHARS = 14 // a text box holds about this many characters of the page font
const FACE_BOX_CHARS = 11 // the headshot takes some of the box's width
let recordSpread = 0

// Shows one record per spread and the arrows to turn between them.
function showRecordSpreads(records, drawLeft, drawRight) {
  recordSpread = Math.min(recordSpread, records.length - 1)
  const record = records[recordSpread]
  drawLeft(PANTRY_CONTENT_X[0], PANTRY_PAGE_TOP[0], record)
  drawRight(PANTRY_CONTENT_X[1], PANTRY_PAGE_TOP[1], record)
  addSpreadArrows(recordSpread, records.length, (delta) => {
    recordSpread += delta
    rebuildBookPage(turnDirection(delta))
  })
}

function addPageNote(text) {
  addBookText(BOOK_PAGES_X[0], PANTRY_PAGE_TOP[0] + 12, text, 17, PAGE_BODY, FONT.rpgTitle)
}

const cleanedLine = (cleaned) => (cleaned == null ? 'Cleaning unknown' : cleaned ? 'Cleaned' : 'Not cleaned')

function showRoomPlan() {
  if (props.isRoomsLoading) return addPageNote('Loading...')
  if (props.roomsError) return addPageNote(props.roomsError)
  if (!props.rooms.length) return addPageNote('No rooms yet.')
  const spreads = props.rooms.flatMap((room) => {
    const pages = Math.max(1, Math.ceil(room.occupants.length / OCCUPANTS_PER_SPREAD))
    return Array.from({ length: pages }, (_, page) => ({
      room,
      page,
      pages,
      occupants: room.occupants.slice(page * OCCUPANTS_PER_SPREAD, (page + 1) * OCCUPANTS_PER_SPREAD),
    }))
  })
  showRecordSpreads(
    spreads,
    (x, top, { room }) => {
      addBookText(x + 14, top + 14, `Room ${room.roomNumber}`, 17, TITLE_GOLD, FONT.rpgTitle)
      addTextBox(x, top + 36, [room.atmosphere, room.gravity, room.temperature])
      addTextBox(x, top + 120, [`Free ${room.freePlaces}/${room.capacity}`, cleanedLine(room.cleanedLastNight)])
    },
    (x, top, { occupants, page, pages }) => {
      addBookText(x + 14, top + 14, pages > 1 ? `Occupants ${page + 1}/${pages}` : 'Occupants', 17, TITLE_GOLD, FONT.rpgTitle)
      if (!occupants.length) return addTextBox(x, top + 36, ['Nobody'])
      // Every attribute of the occupant, on a card with their species' headshot.
      // The room plan only names its occupants: the rest of their card comes from the inn's list of present travellers.
      occupants.forEach((o, i) => {
        const card = { ...o, ...props.presentTravellers.find((t) => t.existenceNumber === o.existenceNumber) }
        addTextBox(x, top + 36 + i * STAYS_BOX_STEP, travellerCardLines(card), travellerFace(card))
      })
    },
  )
}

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

function showRejectedRooms() {
  if (props.isRejectedRoomsLoading) return addPageNote('Loading...')
  if (props.rejectedRoomsError) return addPageNote(props.rejectedRoomsError)
  if (!props.rejectedRooms.length) return addPageNote('No rejections yet.')
  showRecordSpreads(
    props.rejectedRooms,
    (x, top, rejection) => {
      addBookText(x + 14, top + 14, `Room ${rejection.roomNumber}`, 17, TITLE_GOLD, FONT.rpgTitle)
      addTextBox(x, top + 36, [rejection.operation, `Night ${rejection.rejectedNight}`])
    },
    (x, top, rejection) => {
      addBookText(x + 14, top + 14, 'Reason', 17, TITLE_GOLD, FONT.rpgTitle)
      const lines = wrapLines(rejection.reason)
      const shown = lines.length > MAX_REASON_LINES ? [...lines.slice(0, MAX_REASON_LINES - 1), '...'] : lines
      addTextBox(x, top + 36, shown)
    },
  )
}

// Room forms (add / reconfigure) share one layout and the values being edited. Left page: number and the
// first two settings; right page: temperature and capacity, then the button.
const ROOM_CHOICES = {
  atmosphere: ['STANDARD', 'HUMID'],
  gravity: ['LIGHT', 'NORMAL', 'HEAVY'],
  temperature: ['COLD', 'TEMPERATE', 'HOT'],
}
const ROOM_FIELD_Y = [222, 276, 330]
const ROOM_STATUS_Y = 332
const ROOM_BUTTON_POS = [376, 394]
const ROOM_FORMS = {
  'configure-room': { button: 'Add room', done: 'Room added!' },
  'reconfigure-room': { button: 'Update', done: 'Room updated!' },
}
const roomForm = { roomNumber: 1, atmosphere: 'STANDARD', gravity: 'NORMAL', temperature: 'TEMPERATE', capacity: 1 }
let roomPendingForm = null // id of the form whose request is still awaiting the app's answer
let roomMessage = null // { text, error } shown under the fields

function setRoomField(field, value) {
  roomForm[field] = value
  rebuildBookPage()
}

function sendRoomForm(formId) {
  roomPendingForm = formId
  roomMessage = { text: 'Sending...' }
  emit(formId, { ...roomForm })
  rebuildBookPage()
}

function showRoomForm(formId) {
  const [numberY, atmosphereY, gravityY] = ROOM_FIELD_Y
  addNumberStepper(0, 'Room number', numberY, roomForm.roomNumber, (v) => setRoomField('roomNumber', v))
  ;[['atmosphere', 'Atmosphere', atmosphereY, 0], ['gravity', 'Gravity', gravityY, 0], ['temperature', 'Temperature', numberY, 1]].forEach(
    ([field, label, y, side]) =>
      addChoiceStepper(side, label, y, ROOM_CHOICES[field], roomForm[field], (v) => setRoomField(field, v)),
  )
  addNumberStepper(1, 'Capacity', atmosphereY, roomForm.capacity, (v) => setRoomField('capacity', v))
  if (roomMessage) {
    addBookObj(BOOK_PAGES_X[1], ROOM_STATUS_Y, [
      k.text(roomMessage.text, { size: 17, font: FONT.rpgTitle, width: ORDER_FOOD_SIZE[0], letterSpacing: -2 }),
      k.color(...(roomMessage.error ? PAGE_SUB : PAGE_BODY)),
      k.z(13),
    ])
  }
  addBookButton(...ROOM_BUTTON_POS, ROOM_FORMS[formId].button, () => sendRoomForm(formId), () => props.isRoomSubmitting)
}

// Last night's summary, shown when the book opens. Its pages flow over the book, two to a spread: who was served what,
// who left and why, the shift (who staffs first, the kitchen plan, who rested or is exhausted), each housekeeping post
// and each food reserve with its cooks and freshness keeper. Boxes fill a page up to its room, then go on the next one.
const EMPTY_SHIFT = { staffingPolicy: null, freshnessPolicy: null, housekeeping: [], reserves: [], resting: [], exhausted: [] }
const SUMMARY_ROOM = [150, 170] // height under a page's heading; the left page is shorter, the book's curl cuts its foot
const SUMMARY_BOX_GAP = 6
const SUMMARY_SERVING_LINES = (s) => [`#${s.existenceNumber.slice(0, BOX_CHARS - 1)}`, `${s.foodType} ${s.received}/${s.required}`]
const SUMMARY_DEPARTURE_LINES = (d) => [`#${d.existenceNumber.slice(0, BOX_CHARS - 1)}`, d.cause]
const titleCase = (word) => word.charAt(0) + word.slice(1).toLowerCase()
const indented = (text) => wrapLines(String(text), BOX_CHARS - 1).map((line) => ` ${line}`) // a leading space = sub-line
const namesOrNone = (names) => indented(names.length ? names.join(', ') : 'None')

const housekeepingLines = (h) => [
  ...wrapLines(`Rooms ${h.roomNumbers.join(', ')}`),
  `${h.occupants} guest${h.occupants === 1 ? '' : 's'}`,
  ...wrapLines(h.staffName ? `Cleaned by ${h.staffName}` : 'Nobody cleaned'),
  ...wrapLines(`Needs ${h.staffSpeciesRequired.map(titleCase).join(' or ')}`),
]
const reserveLines = (r) => [
  r.foodType,
  `Need ${r.demand}, cap ${r.capacity}`,
  `Stock ${r.stockAtServiceTime}`,
  ...wrapLines(`Cooks: ${r.cooks.length ? r.cooks.join(', ') : 'none'}`),
  ...wrapLines(`Fresh: ${r.freshnessKeeper ?? 'none'}`),
]

// A metamorph's night: who it is, what happened, which form it left for which, whose form that is and where it slept.
// BLOCKED ones are listed too: staff need them to explain why a guest kept its form and room.
const transformationLines = (t) => [
  ...wrapLines(`#${t.existenceNumber}`),
  titleCase(t.outcome),
  ...wrapLines(`${titleCase(t.previousForm)} > ${titleCase(t.targetForm)}`),
  ...wrapLines(t.copiedFrom ? `Copied #${t.copiedFrom}` : 'Natural form'),
  t.newRoom === t.previousRoom ? `Room ${t.newRoom}` : `Room ${t.previousRoom} > ${t.newRoom}`,
]

function summarySections({ servings, departures, shift, transformations }) {
  const none = [['None']]
  const orNone = (boxes) => (boxes.length ? boxes : none)
  return [
    { title: 'Servings', boxes: orNone(servings.map(SUMMARY_SERVING_LINES)) },
    { title: 'Departures', boxes: orNone(departures.map(SUMMARY_DEPARTURE_LINES)) },
    { title: 'Transformations', boxes: orNone(transformations.map(transformationLines)) },
    {
      title: 'Shift',
      boxes: [
        ['Staff first', ...indented(POLICY_NAMES[shift.staffingPolicy] ?? 'None')],
        ['Kitchen plan', ...indented(FRESHNESS_NAMES[shift.freshnessPolicy] ?? 'None')],
        ['Resting', ...namesOrNone(shift.resting)],
        ['Exhausted', ...namesOrNone(shift.exhausted)],
      ],
    },
    { title: 'Housekeeping', boxes: orNone(shift.housekeeping.map(housekeepingLines)) },
    { title: 'Reserves', boxes: orNone(shift.reserves.map(reserveLines)) },
  ]
}

// Pages of boxes, each section starting on a fresh page and titled "Name n/N" when it takes several.
function summaryPages(summary) {
  const pages = []
  summarySections(summary).forEach(({ title, boxes }) => {
    const first = pages.length
    let page = null
    let used = 0
    boxes.forEach((lines) => {
      const height = textBoxHeight(lines) + SUMMARY_BOX_GAP
      if (!page || (used > 0 && used + height > SUMMARY_ROOM[(pages.length - 1) % 2])) {
        page = { title, boxes: [] }
        pages.push(page)
        used = 0
      }
      page.boxes.push(lines)
      used += height
    })
    const count = pages.length - first
    if (count > 1) pages.slice(first).forEach((p, i) => (p.title = `${title} ${i + 1}/${count}`))
  })
  return pages
}

function showLastNight() {
  if (props.isLastNightLoading) return addPageNote('Loading...')
  if (props.lastNightError) return addPageNote(props.lastNightError)
  if (!props.lastNight) return addPageNote('No night yet.')

  const pages = summaryPages({
    ...props.lastNight,
    shift: props.lastNight.shift ?? EMPTY_SHIFT,
    transformations: props.lastNight.transformations ?? [],
  })
  const spreads = Math.ceil(pages.length / 2)
  recordSpread = Math.min(recordSpread, spreads - 1)
  ;[0, 1].forEach((side) => {
    const page = pages[recordSpread * 2 + side]
    if (!page) return
    const x = PANTRY_CONTENT_X[side]
    const top = PANTRY_PAGE_TOP[side]
    addBookText(x + 14, top + 14, page.title, 17, TITLE_GOLD, FONT.rpgTitle)
    let boxTop = top + 36
    page.boxes.forEach((lines) => {
      addTextBox(x, boxTop, lines)
      boxTop += textBoxHeight(lines) + SUMMARY_BOX_GAP
    })
  })
  addSpreadArrows(recordSpread, spreads, (delta) => {
    recordSpread += delta
    rebuildBookPage(turnDirection(delta))
  })
}

// Subscriptions: one per spread (what and how often on the left, status on the right, with a Cancel button
// while it is active), and the "Subscribe" bookmark for a new one. Like orders, both requests are queued by
// the inn and only take effect when the night runs.
const SUB_FOODS = ['PLANT', 'MEAT', 'MINERAL']
const SUB_BUTTON_POS = [376, 394]
const SUB_STATUS_Y = 332
const SUB_DONE = { subscribe: 'Subscription queued!', cancel: 'Cancellation queued!' }
const subForm = { subscriptionName: '', foodType: SUB_FOODS[0], quantity: 1, period: 1 }
let subPending = null // { kind: 'subscribe' | 'cancel', page } of the request awaiting the app's answer
let subMessage = null // { text, error } shown under the controls

function addStatusText(x, y, message) {
  addBookObj(x, y, [
    k.text(message.text, { size: 17, font: FONT.rpgTitle, width: ORDER_FOOD_SIZE[0], letterSpacing: -2 }),
    k.color(...(message.error ? PAGE_SUB : PAGE_BODY)),
    k.z(13),
  ])
}

function showSubscriptions() {
  if (props.isSubscriptionsLoading) return addPageNote('Loading...')
  if (props.subscriptionsError) return addPageNote(props.subscriptionsError)
  if (!props.subscriptions.length) return addPageNote('No subscriptions yet.')
  showRecordSpreads(
    props.subscriptions,
    (x, top, sub) => {
      addBookText(x + 14, top + 14, 'Subscription', 17, TITLE_GOLD, FONT.rpgTitle)
      const nameLines = wrapLines(sub.subscriptionName)
      const shownName = nameLines.length > 3 ? [...nameLines.slice(0, 2), '...'] : nameLines
      addTextBox(x, top + 36, shownName)
      addTextBox(x, top + 36 + textBoxHeight(shownName) + 6, [`${sub.quantity} ${sub.foodType}`, `Period ${sub.period}`])
    },
    (x, top, sub) => {
      addBookText(x + 14, top + 14, 'Status', 17, TITLE_GOLD, FONT.rpgTitle)
      const detail = sub.status === 'ACTIVE' ? [`Next night ${sub.nextDeliveryNight}`] : wrapLines(sub.refusalReason ?? '')
      const lines = [sub.status, ...detail].slice(0, MAX_REASON_LINES)
      addTextBox(x, top + 36, lines)
      if (sub.status !== 'ACTIVE') return
      const buttonY = top + 36 + textBoxHeight(lines) + 36
      addBookButton(376, buttonY, 'Cancel', () => sendCancelSubscription(sub.subscriptionName), () => props.isSubscriptionSubmitting)
      if (subMessage) addStatusText(x, buttonY + 34, subMessage)
    },
  )
}

function sendCancelSubscription(name) {
  subPending = { kind: 'cancel', page: 'subscriptions' }
  subMessage = { text: 'Sending...' }
  emit('cancel-subscription', name)
  rebuildBookPage()
}

function sendSubscribe() {
  focusedField = null
  subPending = { kind: 'subscribe', page: 'subscribe' }
  subMessage = { text: 'Sending...' }
  emit('subscribe', { ...subForm })
  rebuildBookPage()
}

// Typed fields. The canvas has no text input, so a clicked field takes the keyboard: characters append,
// Backspace deletes, Enter or touching any other control lets go. Fields sit on left pages; the label is
// printed inside the box ahead of the value, and long values scroll so the end stays visible.
const TEXT_FIELD = { width: 170, height: 40 }
let focusedField = null // { page, form, key } while a field has the keyboard
const selection = createFieldSelection() // the selected text of the focused field
const stopTyping = [] // removes the keyboard listeners when the book goes away

function setField(form, key, value) {
  form[key] = value
  focusedField = null
  rebuildBookPage()
}

function addTextField(y, label, form, key) {
  const { width, height } = TEXT_FIELD
  const focused = focusedField?.form === form && focusedField.key === key
  const typed = String(form[key])
  const field = addBookObj(BOOK_PAGES_X[0], y, [k.area({ shape: new k.Rect(k.vec2(0, 0), width, height) }), k.z(12)])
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

function showSubscribeForm() {
  addTextField(236, 'Name', subForm, 'subscriptionName')
  addChoiceStepper(0, 'Food', 296, SUB_FOODS, subForm.foodType, (v) => setField(subForm, 'foodType', v))
  addNumberStepper(1, 'Quantity', ROOM_FIELD_Y[0], subForm.quantity, (v) => setField(subForm, 'quantity', v))
  addNumberStepper(1, 'Period (nights)', ROOM_FIELD_Y[1], subForm.period, (v) => setField(subForm, 'period', v))
  if (subMessage) addStatusText(BOOK_PAGES_X[1], SUB_STATUS_Y, subMessage)
  addBookButton(...SUB_BUTTON_POS, 'Subscribe', sendSubscribe, () => props.isSubscriptionSubmitting)
}

// Travellers. "Travellers" lists everyone the inn has present, three guests per spread, each with their species' headshot.
// "Traveller" looks a traveller up by existence number and pages through their stays. "Add stay" asks for
// a new one; like orders and subscriptions, it is queued by the inn until the night runs.
const METAMORPH = 'METAMORPH'
const STAY_SPECIES = ['QUIDAM', 'PYROPHORE', 'PLANTAGENET', 'MERFOLK', 'MENHIR', METAMORPH]
const STAY_DIMENSIONS = ['SALARIA', 'BOUCANIA', 'HYLEE', 'NIMBE', 'NOCTAMBULIE', 'TESSELLE']
const STAY_PACKAGES = ['MODEST', 'COMFORT', 'ROYAL']
const STAY_GAP = 26 // label to stepper, tighter than usual so the whole form fits the page
const STAY_PRIVATE_ROOM_Y = 335
const STAY_PRIVATE_ROOM_SIZE = [144, 24]
const STAY_STATUS_Y = 362
const STAY_BUTTON_POS = [376, 405]
const stayForm = {
  existenceNumber: '',
  travellerName: '',
  massKg: '',
  species: STAY_SPECIES[0],
  homeDimension: STAY_DIMENSIONS[0],
  roomPackage: 'COMFORT',
  nights: 1,
  privateRoom: false,
}
const lookupForm = { existenceNumber: '' }
let stayPending = false // a booking is still awaiting the app's answer
let stayMessage = null // { text, error } shown under the booking form

function sendLookUp() {
  focusedField = null
  recordSpread = 0
  emit('look-up', lookupForm.existenceNumber)
  rebuildBookPage()
}

// Every field of the stay, one line each; fields the stay doesn't have yet (a booked or refused stay has no
// room, nights or bill) are left out.
function stayLines(stay) {
  const lines = [stay.status, `${stay.roomPackage} ${stay.nights}n`, `Booked night ${stay.reservedAtNight}`]
  if (stay.roomNumber != null) lines.push(`Room ${stay.roomNumber}`)
  if (stay.firstNight != null) lines.push(`Night ${stay.firstNight}-${stay.lastNight}`)
  if (stay.totalBilledAmount != null) lines.push(`Billed ${+Number(stay.totalBilledAmount).toFixed(2)}`)
  if (stay.refusalReason) lines.push(...wrapLines(stay.refusalReason.replaceAll('_', ' ')))
  return lines
}

function addLookUpControls() {
  addTextField(224, 'ID', lookupForm, 'existenceNumber')
  addBookButton(BOOK_PAGES_X[0] + TEXT_FIELD.width / 2, 300, 'Look up', sendLookUp, () => props.isTravellerLoading)
}

function showTravellerPage() {
  const note = props.isTravellerLoading ? 'Looking up...' : props.travellerError ?? (props.hasLookedUp && !props.traveller ? 'Not found.' : null)
  if (!props.traveller || props.isTravellerLoading || props.travellerError) {
    addLookUpControls()
    if (note) addStatusText(BOOK_PAGES_X[0], 336, { text: note, error: Boolean(props.travellerError) })
    return
  }
  const { travellerName, species, massKg, homeDimension, stays } = props.traveller
  // The traveller look-up doesn't carry forms: a metamorph's comes from the inn's list of present travellers.
  const present = props.presentTravellers.find((t) => t.existenceNumber === props.traveller.existenceNumber)
  // The right page flips through the ongoing stay's bill first (when there is one), then every stay.
  const stayPages = stays.length
    ? stays.map((stay, i) => ({ title: `Stay ${i + 1}/${stays.length}`, boxes: [[...stayLines(stay), homeDimension]] }))
    : [{ title: 'Stays', boxes: [['No stays yet']] }]
  const form = formPage(species, present)
  const pages = [form, ...(props.breakdown ? billPages(props.breakdown) : []), ...stayPages]
  // The first spread is the look-up and the traveller's card on the left, the first record on the right; after
  // that, records fill both pages, like the last-night book. A null slot stands for the look-up page.
  const slots = [null, ...pages]
  const spreads = Math.ceil(slots.length / 2)
  recordSpread = Math.min(recordSpread, spreads - 1)
  ;[0, 1].forEach((side) => {
    const slot = recordSpread * 2 + side
    if (slot >= slots.length) return
    if (slots[slot] === null) {
      addLookUpControls()
      const face = travellerFace({ species, currentForm: present?.currentForm ?? null })
      addTextBox(BOOK_PAGES_X[0], 336, [travellerName.slice(0, FACE_BOX_CHARS), species, `${massKg} kg`], face)
      return
    }
    const page = slots[slot]
    const x = PANTRY_CONTENT_X[side]
    const top = PANTRY_PAGE_TOP[side]
    addBookText(x + 14, top + 14, page.title, 17, TITLE_GOLD, FONT.rpgTitle)
    let boxTop = top + 36
    page.boxes.forEach((lines) => {
      addTextBox(x, boxTop, lines)
      boxTop += textBoxHeight(lines) + SUMMARY_BOX_GAP
    })
  })
  addSpreadArrows(recordSpread, spreads, (delta) => {
    recordSpread += delta
    rebuildBookPage(turnDirection(delta))
  })
}

// The ongoing stay's bill, as right-hand pages: [{ title, boxes: [[line, ...], ...] }].
// A page holds about 170px under its title: a box is 18 + 20px per line, plus a 6px gap (so ~7 lines in all).
// A line holds BOX_CHARS characters; wrapLines() and indented() help long text fit.
// breakdown: { privateRoom, baseAppetite, baseRate, amenities: ['SET_MENU', ...], finalAppetite, finalRate,
//              servings: [{ foodType, portions }] }
const BILL_AMENITIES_PER_PAGE = 5 // numbered lines under the room line, so the page never overflows
const BILL_SERVINGS_PER_PAGE = 6
const billNumber = (value) => (value == null ? '-' : String(+Number(value).toFixed(2)))
const appetiteAndRate = (label, appetite, rate) => [label, ` Appetite ${billNumber(appetite)}`, ` Rate ${billNumber(rate)}`]

// What answers a traveller contesting their bill: whether the room is private, the amenities stacked in the
// order the inn applied them, then the appetite and nightly rate before and after that stack.
function billPages(breakdown) {
  const { privateRoom, baseAppetite, baseRate, finalAppetite, finalRate } = breakdown
  const amenities = breakdown.amenities ?? []
  const servings = breakdown.servings ?? []
  const pages = []

  const roomLine = privateRoom ? 'Private room' : 'Shared room'
  if (!privateRoom) {
    pages.push({ title: 'Amenities', boxes: [[roomLine, ...wrapLines('No amenities without a private room')]] })
  } else if (!amenities.length) {
    pages.push({ title: 'Amenities', boxes: [[roomLine, 'No amenities']] })
  } else {
    const stack = amenities.map((amenity, i) => `${i + 1}. ${amenity.replaceAll('_', ' ')}`.slice(0, BOX_CHARS))
    const chunks = Math.ceil(stack.length / BILL_AMENITIES_PER_PAGE)
    for (let c = 0; c < chunks; c++) {
      pages.push({
        title: chunks > 1 ? `Amenities ${c + 1}/${chunks}` : 'Amenities',
        boxes: [[roomLine], stack.slice(c * BILL_AMENITIES_PER_PAGE, (c + 1) * BILL_AMENITIES_PER_PAGE)],
      })
    }
  }

  pages.push({
    title: 'Bill',
    boxes: [appetiteAndRate('Before', baseAppetite, baseRate), appetiteAndRate('After', finalAppetite, finalRate)],
  })

  for (let c = 0; c < servings.length; c += BILL_SERVINGS_PER_PAGE) {
    const lines = servings
      .slice(c, c + BILL_SERVINGS_PER_PAGE)
      .map(({ foodType, portions }) => `${foodType.replaceAll('_', ' ')} x${portions}`.slice(0, BOX_CHARS))
    pages.push({ title: 'Servings', boxes: [lines] })
  }
  return pages
}

// Add amenity: whose stay (by existence number) and which amenity; a chosen diet also needs the diet.
// Like a stay, the inn queues it and only applies (or refuses) it when the night runs.
const AMENITY_TYPES = ['SET_MENU', 'HALF_BOARD', 'CHOSEN_DIET']
// The inn names a chosen diet by the food it eats (DietFactory.createDiet(String)), not by the diet's own name.
const AMENITY_DIETS = ['MEAT', 'PLANT', 'MINERAL', 'OMNIVORE']
const amenityForm = { existenceNumber: '', amenity: AMENITY_TYPES[0], diet: AMENITY_DIETS[0] }
let amenityPending = false // a request is still awaiting the app's answer
let amenityMessage = null // { text, error } shown under the controls

function sendAmenity() {
  focusedField = null
  amenityPending = true
  amenityMessage = { text: 'Sending...' }
  emit('subscribe-amenity', { ...amenityForm })
  rebuildBookPage()
}

// Everything sits on the left page, the button under the controls; only the status note goes on the right.
const AMENITY_FIELD_Y = 224
const AMENITY_TYPE_Y = 280
const AMENITY_DIET_Y = 330
const AMENITY_BUTTON_POS = [BOOK_PAGES_X[0] + TEXT_FIELD.width / 2, 396]

function showAmenityForm() {
  addTextField(AMENITY_FIELD_Y, 'ID', amenityForm, 'existenceNumber')
  addChoiceStepper(0, 'Amenity', AMENITY_TYPE_Y, AMENITY_TYPES, amenityForm.amenity, (v) => setField(amenityForm, 'amenity', v), STAY_GAP)
  if (amenityForm.amenity === 'CHOSEN_DIET') {
    addChoiceStepper(0, 'Diet', AMENITY_DIET_Y, AMENITY_DIETS, amenityForm.diet, (v) => setField(amenityForm, 'diet', v), STAY_GAP)
  }
  if (amenityMessage) addStatusText(BOOK_PAGES_X[1], SUB_STATUS_Y, amenityMessage)
  addBookButton(...AMENITY_BUTTON_POS, 'Subscribe', sendAmenity, () => props.isAmenitySubmitting)
}

// Amenities the night refused, one per spread: whose and which on the left, the reason on the right.
function showRejectedAmenities() {
  if (props.isRejectedAmenitiesLoading) return addPageNote('Loading...')
  if (props.rejectedAmenitiesError) return addPageNote(props.rejectedAmenitiesError)
  if (!props.rejectedAmenities.length) return addPageNote('No refusals yet.')
  showRecordSpreads(
    props.rejectedAmenities,
    (x, top, rejection) => {
      addBookText(x + 14, top + 14, 'Amenity', 17, TITLE_GOLD, FONT.rpgTitle)
      addTextBox(x, top + 36, [
        `#${rejection.existenceNumber}`.slice(0, BOX_CHARS),
        rejection.amenity.replaceAll('_', ' '),
        `Night ${rejection.rejectedAtNight}`,
      ])
    },
    (x, top, rejection) => {
      addBookText(x + 14, top + 14, 'Reason', 17, TITLE_GOLD, FONT.rpgTitle)
      addTextBox(x, top + 36, wrapLines(rejection.reason.replaceAll('_', ' ')).slice(0, MAX_REASON_LINES))
    },
  )
}

function sendBookStay() {
  focusedField = null
  const { existenceNumber, travellerName, massKg } = stayForm
  stayPending = true
  stayMessage = { text: 'Sending...' }
  emit('book-stay', {
    ...stayForm,
    existenceNumber,
    travellerName,
    massKg: Number(massKg),
  })
  rebuildBookPage()
}

// Four-line cards: the left page only has room for one (the page curl and the arrow), the right page for two.
const STAYS_SLOTS = [[0, 0], [1, 0], [1, 1]] // [side, row] of each card in a spread
const STAYS_BOX_STEP = 102
const mealLine = (satisfied) => (satisfied == null ? 'No meal yet' : satisfied ? 'Well fed' : 'Still hungry')

// The inn only gives metamorphs a current form. A metamorph has no face of its own: like its walker in the inn
// scene, it wears the headshot of the form it copied, or a Quidam's in its natural form (also before its first night).
function travellerFace(t) {
  const look = t.currentForm ?? t.species
  return look === METAMORPH ? 'QUIDAM' : look
}

// Name, species, existence number and room, and the last meal. The headshot shows a metamorph's current form.
function travellerCardLines(t) {
  return [
    String(t.travellerName ?? '').slice(0, FACE_BOX_CHARS),
    String(t.species ?? '').slice(0, FACE_BOX_CHARS),
    `#${t.existenceNumber} R${t.roomNumber ?? '-'}`.slice(0, FACE_BOX_CHARS),
    mealLine(t.lastMealSatisfied),
  ]
}

// A metamorph's form since last night and whose form it is: what staff need to explain why it changed rooms.
// The inn only knows a form for a traveller who is present and has spent a night there: a metamorph that is booked
// but has not lived a night yet is still in its natural form, and someone who has left has no form in the inn.
function formLabelOf(species, present) {
  if (!present) return 'Not in the inn'
  if (present.currentForm === METAMORPH) return 'Natural form'
  if (present.currentForm) return present.currentForm
  return species === METAMORPH ? 'Natural form' : 'None'
}

function formPage(species, present) {
  const formLabel = formLabelOf(species, present)
  const copiedFrom = present?.copiedFrom ?? null
  return {
    title: 'Form',
    boxes: [
      ['Current form', ` ${formLabel}`],
      ['Copied from', copiedFrom ? ` #${copiedFrom}` : ' Nobody'],
    ],
  }
}

function showStaysList() {
  if (props.isPresentLoading) return addPageNote('Loading...')
  if (props.presentError) return addPageNote(props.presentError)
  if (!props.presentTravellers.length) return addPageNote('Nobody here.')
  const perSpread = STAYS_SLOTS.length
  const spreads = Math.ceil(props.presentTravellers.length / perSpread)
  recordSpread = Math.min(recordSpread, spreads - 1)
  props.presentTravellers.slice(recordSpread * perSpread, (recordSpread + 1) * perSpread).forEach((t, i) => {
    const [side, row] = STAYS_SLOTS[i]
    addTextBox(PANTRY_CONTENT_X[side], PANTRY_PAGE_TOP[side] + 8 + row * STAYS_BOX_STEP, travellerCardLines(t), travellerFace(t))
  })
  addSpreadArrows(recordSpread, spreads, (delta) => {
    recordSpread += delta
    rebuildBookPage(turnDirection(delta))
  })
}

function addPrivateRoomOption() {
  const [width, height] = STAY_PRIVATE_ROOM_SIZE
  const row = addBookObj(BOOK_PAGES_X[1], STAY_PRIVATE_ROOM_Y, [
    k.area({ shape: new k.Rect(k.vec2(0, 0), width, height) }),
    k.z(12),
  ])
  row.add([k.sprite(stayForm.privateRoom ? 'Checkbox_01A_On' : 'Checkbox_01A_Off'), k.z(12)])
  row.add([
    k.text('Private room', { size: 17, font: FONT.rpgTitle }),
    k.pos(30, height / 2),
    k.anchor('left'),
    k.color(...PAGE_HEADING),
    k.z(13),
  ])
  row.onHover(() => k.setCursor(CURSOR_CLICKABLE))
  row.onHoverEnd(() => k.setCursor(CURSOR_DEFAULT))
  row.onClick(() => setField(stayForm, 'privateRoom', !stayForm.privateRoom))
}

function showBookStayForm() {
  addTextField(224, 'ID', stayForm, 'existenceNumber')
  addTextField(270, 'Name', stayForm, 'travellerName')
  addTextField(316, 'Mass', stayForm, 'massKg')
  addChoiceStepper(0, 'Species', 364, STAY_SPECIES, stayForm.species, (v) => setField(stayForm, 'species', v), STAY_GAP)
  addChoiceStepper(1, 'Home dimension', 196, STAY_DIMENSIONS, stayForm.homeDimension, (v) => setField(stayForm, 'homeDimension', v), STAY_GAP)
  addChoiceStepper(1, 'Package', 242, STAY_PACKAGES, stayForm.roomPackage, (v) => setField(stayForm, 'roomPackage', v), STAY_GAP)
  addNumberStepper(1, 'Nights', 288, stayForm.nights, (v) => setField(stayForm, 'nights', v), STAY_GAP)
  addPrivateRoomOption()
  if (stayMessage) addStatusText(BOOK_PAGES_X[1], STAY_STATUS_Y, stayMessage)
  addBookButton(...STAY_BUTTON_POS, 'Book', sendBookStay, () => props.isBooking)
}

function showBookPage(section) {
  bookMenu.splice(bookPageStart).forEach((obj) => obj.destroy())
  k.setCursor(CURSOR_DEFAULT)
  addBookTitle(147, 200, section.title ?? section.label) // plain golden title, no banner
  const group = PAGE_GROUP[section.id] ?? null
  if (group !== bottomGroup) {
    removeBottomTabs()
    if (group) addBottomTabs(group)
  }
  refreshBookTabs()
  if (section.id === 'last-night') return showLastNight()
  if (section.id === 'pantry') return showPantryPages()
  if (section.id === 'orders') return showOrderPage()
  if (section.id === 'view-orders') return showOrdersList()
  if (section.id === 'subscriptions') return showSubscriptions()
  if (section.id === 'subscribe') return showSubscribeForm()
  if (section.id === 'stays') return showStaysList()
  if (section.id === 'book-stay') return showBookStayForm()
  if (section.id === 'traveller') return showTravellerPage()
  if (section.id === 'amenity') return showAmenityForm()
  if (section.id === 'rejected-amenities') return showRejectedAmenities()
  if (section.id === 'rooms') return showRoomPlan()
  if (section.id === 'rejected-rooms') return showRejectedRooms()
  showRoomForm(section.id)
}

const BOOK_CENTER_X = 256 // the spine, in book coordinates

// A bookmark turns the page on its own side: left of the spine flips back, the right-edge ones and
// those right of the spine flip forward.
const turnDirectionOf = (section) => (section.pos && section.pos[0] < BOOK_CENTER_X ? 'prev' : 'next')

function selectBookSection(section) {
  if (bookState !== 'open' || pageAnim) return
  if (section.id === 'close') return closeBook()
  const sameSection = bookSection === section.id
  const direction = turnDirectionOf(section)
  focusedField = null
  bookSection = section.id
  if (section.id === 'pantry') {
    pantrySpread = 0
    pantryFood = null
    emit('pantry') // ask the app to refresh the stock
  }
  if (section.id === 'orders') orderMessage = null
  if (section.id === 'view-orders') {
    ordersSpread = 0
    emit('view-orders') // ask the app to refresh the orders
  }
  if (section.id === 'rooms') {
    recordSpread = 0
    emit('room-plan')
  }
  if (section.id === 'rejected-rooms') {
    recordSpread = 0
    emit('rejected-rooms')
  }
  if (ROOM_FORMS[section.id]) roomMessage = null
  if (section.id === 'subscriptions') {
    recordSpread = 0
    subMessage = null
    emit('subscriptions') // ask the app to refresh the subscriptions
  }
  if (section.id === 'subscribe') subMessage = null
  if (section.id === 'stays') {
    recordSpread = 0
    emit('stays') // ask the app to refresh who is present
  }
  if (section.id === 'book-stay') stayMessage = null
  if (section.id === 'traveller') recordSpread = 0
  if (section.id === 'amenity') amenityMessage = null
  if (section.id === 'rejected-amenities') {
    recordSpread = 0
    emit('rejected-amenities') // ask the app to refresh the refusals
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
  bookSection = LAST_NIGHT_SECTION.id // the book opens on last night's summary until a bookmark is clicked
  recordSpread = 0
  emit('last-night') // ask the app to refresh it
  showBookPage(LAST_NIGHT_SECTION)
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
  closeScroll()
  closeClipboard()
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
    k.text("Innkeeper's\nBook", { size: 17, font: FONT.rpgTitle, align: 'center' }),
    k.pos(labelX, labelY),
    k.anchor('center'),
    k.color(...NIGHT_TEXT),
    k.z(9),
  ])
  k.onKeyPress('escape', () => scrollState === 'closed' && closeBook()) // with the scroll up, Escape only puts the scroll away
  listenForTyping()
}

// Species scroll: a parchment scroll in the top-left corner that grows to the centre of the canvas when
// clicked, like the book. It is tall and narrow, so each species gets a block: headshot, name, two lines of traits.
const SPECIES = [
  { key: 'quidam', name: 'Quidam', atmosphere: 'Standard', gravity: 'Normal', temperature: 'Temperate', diet: 'Omnivore', head: [7, 2], span: [2, 16] },
  { key: 'pyrophore', name: 'Pyrophore', atmosphere: 'Standard', gravity: 'Normal', temperature: 'Hot', diet: 'Meat', head: [9, 0], span: [2, 14] },
  { key: 'plantagenet', name: 'Plantagenêt', atmosphere: 'Humid', gravity: 'Normal', temperature: 'Hot', diet: 'Plant', head: [7, 1], span: [1, 16] },
  { key: 'merfolk', name: 'Merfolk', atmosphere: 'Humid', gravity: 'Light', temperature: 'Cold', diet: 'Plant', head: [8, 2], span: [1, 16] },
  { key: 'menhir', name: 'Menhir', atmosphere: 'Standard', gravity: 'Heavy', temperature: 'Cold', diet: 'Mineral', head: [10, 1], span: [0, 13] },
]
// `span` is the x-range the sprite really covers inside the headshot crop, used to centre it in its column.
const SPECIES_SHEET = [192, 64] // sprite sheets: 6 x 2 frames of 32 x 32; the headshot is a 16 x 16 crop of the first idle frame
const HEAD_CROP = 16
const HEAD_SCALE = 3
const SCROLL_IMAGE_SIZE = [795, 1012]
const SCROLL_CLOSED_SCALE = 0.1
const SCROLL_OPEN_SCALE = 0.5 // 397 x 506: fits the 540 high canvas
const SCROLL_ANIM_SECONDS = 0.4
// The scroll's flat parchment, measured from its left edge: its border curves inward near the bottom-left
// and the curls take the right side, so everything stays inside this box.
const SCROLL_BODY_LEFT = 46
const SCROLL_BODY_WIDTH = 284
const SCROLL_TITLE_Y = 52
const SCROLL_CLOSE_INSET = 20 // the X's centre, from the parchment's right edge
const SCROLL_CLOSE_Y = 24
const SCROLL_LEGEND_Y = 98
const SCROLL_FIRST_BLOCK_Y = 146
const SCROLL_BLOCK_STEP = 64
const SCROLL_TEXT_X = HEAD_CROP * HEAD_SCALE + 14 // text column, right of the headshots
const SCROLL_HEAD_X = 10 // headshot column, pushed in from the parchment's curved edge (the menhir sits low, where it bends in)
const SCROLL_TEXT_DARK = INK

let scrollIcon = null
let scrollLabels = []
const SCROLL_PAPER_CENTRE_X = 345 // in image pixels, trimmed a little for the letter spacing after the last glyph
let scrollPanel = null
let scrollState = 'closed' // closed | opening | open | closing
let scrollObjs = []

function scrollIconCentre() {
  const [w, h] = SCROLL_IMAGE_SIZE
  return k.vec2(NEXT_NIGHT_MARGIN + (w * SCROLL_CLOSED_SCALE) / 2, NEXT_NIGHT_MARGIN + (h * SCROLL_CLOSED_SCALE) / 2)
}

function placeScroll(t) {
  const from = scrollIconCentre()
  const to = k.vec2(k.width() / 2, k.height() / 2)
  const s = SCROLL_CLOSED_SCALE + (SCROLL_OPEN_SCALE - SCROLL_CLOSED_SCALE) * t
  scrollPanel.scale = k.vec2(s, s)
  scrollPanel.pos = k.vec2(from.x + (to.x - from.x) * t, from.y + (to.y - from.y) * t)
}

// Everything on the open scroll is a separate object, not a child of the panel, so it keeps its own size
// instead of inheriting the panel's scale.
function addScrollObj(comps) {
  scrollObjs.push(k.add([...comps, k.z(15)]))
}

function addScrollText(x, y, label, size, color, anchor = 'left') {
  addScrollObj([k.text(label, { size, font: FONT.scroll }), k.pos(x, y), k.anchor(anchor), k.color(...color)])
}

// The book's red ribbon with the close icon, hanging from (x, y). Used by the scroll and the clipboard.
function addCloseRibbon(x, y, onPick) {
  const [w, h] = FOOD_TAB_HITBOX
  const obj = k.add([
    k.pos(x, y),
    k.area({ shape: new k.Rect(k.vec2(-w / 2, -h / 2 + 5), w, h) }),
    k.z(15),
  ])
  const ribbon = obj.add([k.sprite('Tab01_Bottom_Normal'), k.anchor('center'), k.z(1)])
  ribbon.add([k.sprite('closeIcon'), k.pos(0, -4), k.anchor('center'), k.z(1)])
  obj.onHover(() => {
    ribbon.sprite = 'Tab01_Bottom_Selected'
    k.setCursor(CURSOR_CLICKABLE)
  })
  obj.onHoverEnd(() => {
    ribbon.sprite = 'Tab01_Bottom_Normal'
    k.setCursor(CURSOR_DEFAULT)
  })
  obj.onClick(onPick)
  return obj
}

function addSpeciesBlocks() {
  const [w, h] = SCROLL_IMAGE_SIZE
  const left = k.width() / 2 - (w * SCROLL_OPEN_SCALE) / 2 + SCROLL_BODY_LEFT
  const top = k.height() / 2 - (h * SCROLL_OPEN_SCALE) / 2
  const textX = left + SCROLL_TEXT_X
  const headSize = HEAD_CROP * HEAD_SCALE

  // The X that shuts the scroll, hanging from the top-right.
  scrollObjs.push(addCloseRibbon(left + SCROLL_BODY_WIDTH - SCROLL_CLOSE_INSET, top + SCROLL_CLOSE_Y, closeScroll))

  ;[1, 0].forEach((o) =>
    addScrollText(left + SCROLL_BODY_WIDTH / 2 + o, top + SCROLL_TITLE_Y + o, 'Species', 40, o ? SCROLL_TEXT_DARK : NIGHT_TEXT, 'center'),
  )
  addScrollText(textX, top + SCROLL_LEGEND_Y, 'Atmosphere, Gravity', 18, PAGE_HEADING)
  addScrollText(textX, top + SCROLL_LEGEND_Y + 20, 'Temperature, Diet', 18, PAGE_HEADING)

  SPECIES.forEach((sp, i) => {
    const y = top + SCROLL_FIRST_BLOCK_Y + i * SCROLL_BLOCK_STEP
    const [cropX, cropY] = sp.head
    const quad = k.quad(cropX / SPECIES_SHEET[0], cropY / SPECIES_SHEET[1], HEAD_CROP / SPECIES_SHEET[0], HEAD_CROP / SPECIES_SHEET[1])
    addScrollObj([k.sprite(`${sp.key}Sheet`, { quad }), k.pos(left + SCROLL_HEAD_X + (HEAD_CROP - sp.span[0] - sp.span[1]) * HEAD_SCALE / 2, y + (SCROLL_BLOCK_STEP - headSize) / 2 - 6), k.scale(HEAD_SCALE)])
    addScrollText(textX, y + 2, sp.name, 24, SCROLL_TEXT_DARK)
    addScrollText(textX, y + 24, `${sp.atmosphere}, ${sp.gravity}`, 18, WOOD_FRAME_DARK)
    addScrollText(textX, y + 42, `${sp.temperature}, ${sp.diet}`, 18, WOOD_FRAME_DARK)
  })
}

// The book and the clipboard stay open under the scroll, but the scroll is on top: what is behind it must not
// react to clicks meant for the scroll. Kaplay hands a click to every clickable under the pointer whatever is drawn
// over it, so everything clickable is paused while the scroll is up.
let blockedBehindScroll = []

function blockBehindScroll() {
  blockedBehindScroll = k.get('*', { recursive: true }).filter((obj) => obj.has('area') && !obj.paused)
  blockedBehindScroll.forEach((obj) => (obj.paused = true))
  k.setCursor(CURSOR_DEFAULT)
}

function unblockBehindScroll() {
  blockedBehindScroll.forEach((obj) => (obj.paused = false))
  blockedBehindScroll = []
}

// True for text hidden behind the open scroll, so the selectable text layer leaves it out.
function coveredByScroll(obj, point) {
  if (scrollState === 'closed' || scrollObjs.includes(obj)) return false
  const [w, h] = SCROLL_IMAGE_SIZE
  return Math.abs(point.x - k.width() / 2) < (w * SCROLL_OPEN_SCALE) / 2 && Math.abs(point.y - k.height() / 2) < (h * SCROLL_OPEN_SCALE) / 2
}

function openScroll() {
  if (scrollState !== 'closed') return
  blockBehindScroll()
  scrollState = 'opening'
  scrollIcon.hidden = true
  scrollLabels.forEach((t) => (t.hidden = true))
  scrollPanel = k.add([
    k.sprite('scroll'),
    k.pos(scrollIconCentre()),
    k.anchor('center'),
    k.scale(SCROLL_CLOSED_SCALE),
    k.area(),
    k.z(14),
  ])
  scrollPanel.onClick(() => closeScroll())
  scrollPanel.onHover(() => scrollState === 'open' && k.setCursor(CURSOR_CLICKABLE))
  scrollPanel.onHoverEnd(() => k.setCursor(CURSOR_DEFAULT))
  k.tween(0, 1, SCROLL_ANIM_SECONDS, placeScroll, k.easings.easeInOutQuad).onEnd(() => {
    scrollState = 'open'
    addSpeciesBlocks()
  })
}

function closeScroll() {
  if (scrollState !== 'open') return
  scrollState = 'closing'
  scrollObjs.forEach((obj) => obj.destroy())
  scrollObjs = []
  k.setCursor(CURSOR_DEFAULT)
  k.tween(1, 0, SCROLL_ANIM_SECONDS, placeScroll, k.easings.easeInOutQuad).onEnd(() => {
    scrollPanel.destroy()
    scrollPanel = null
    scrollIcon.hidden = false
    scrollLabels.forEach((t) => (t.hidden = false))
    scrollState = 'closed'
    unblockBehindScroll()
  })
}

function makeScroll() {
  scrollIcon = k.add([
    k.sprite('scroll'),
    k.pos(NEXT_NIGHT_MARGIN, NEXT_NIGHT_MARGIN),
    k.scale(SCROLL_CLOSED_SCALE),
    k.area(),
    k.z(9),
  ])
  // Dark ink at the font's native size. The parchment sits left of the image's centre (it spans x 10-694 of
  // 795 at mid-height), so the label is centred on the paper, not on the image.
  const paperCentre = k.vec2(NEXT_NIGHT_MARGIN + SCROLL_PAPER_CENTRE_X * SCROLL_CLOSED_SCALE, scrollIconCentre().y)
  scrollLabels = [
    k.add([k.text('Species', { size: 17, font: FONT.rpgTitle }), k.pos(paperCentre), k.anchor('center'), k.color(...INK), k.z(10)]),
  ]
  scrollIcon.onHover(() => k.setCursor(CURSOR_CLICKABLE))
  scrollIcon.onHoverEnd(() => k.setCursor(CURSOR_DEFAULT))
  scrollIcon.onClick(openScroll)
  k.onKeyPress('escape', closeScroll)
}

// Clipboard: sits beside the scroll and grows to the centre of the canvas when clicked, like the scroll. It is where
// the staff is run: "Staff" lists the employees, "Hire" takes one on, "Policy" picks which post the next night
// staffs first (last night's shift is on the book's first page). A row of sign buttons across the top of the paper switches views;
// a square X on the frame's top bar closes it.
// The picture is 256 x 320 with transparent margins: CLIP_VISIBLE is its opaque part, CLIP_PAPER the writable paper.
const CLIP_IMAGE_SIZE = [256, 320]
const CLIP_VISIBLE = [30, 18, 224, 297]
const CLIP_PAPER = [47, 82, 206, 272]
const CLIP_CLOSED_SCALE = 0.4
const CLIP_OPEN_SCALE = 1.7 // the opaque part is then 330 x 474 on the 540 high canvas
const CLIP_ANIM_SECONDS = 0.4
const CLIP_CLOSED_LEFT = NEXT_NIGHT_MARGIN + SCROLL_IMAGE_SIZE[0] * SCROLL_CLOSED_SCALE + 12 // right of the closed scroll
const CLIP_PAPER_INSET = 8
const CLIP_CLOSE_AT = [190, 51] // the X's centre, in picture pixels: the frame's top bar, right of the clip
const CLIP_TAB_SIZE = [89, 42] // the pack's 96 x 32 button (its frame is 92 x 30 of it), stretched a little: three of them fill the paper's width
const CLIP_TAB_GAP = 1
const CLIP_TAB_Y = 22 // the row's centre, from the top of the paper
const CLIP_CONTENT_TOP = 52 // below the title, from the top of the paper
const CLIP_ARROW_FOOT = 24 // page arrows' centre, from the bottom of the paper
const CLIP_BOX_CHARS = 18 // a full-width text box holds about this many characters
const CLIP_FACE_CHARS = 14
const CLIP_NAME_MAX = 14
const CLIP_PER_PAGE = 2
const CLIP_VIEWS = [
  { id: 'staff', label: 'Staff' },
  { id: 'hire', label: 'Hire' },
  { id: 'policy', label: 'Policy' },
]
const STAFF_SPECIES = ['QUIDAM', 'PYROPHORE', 'PLANTAGENET', 'MERFOLK', 'MENHIR']
const STAFFING_POLICIES = ['HOUSEKEEPING_FIRST', 'KITCHEN_FIRST']
const POLICY_NAMES = { HOUSEKEEPING_FIRST: 'Housekeeping', KITCHEN_FIRST: 'Kitchen' }
const FRESHNESS_NAMES = { FRESHNESS_FIRST: 'Freshness first', SERVICE_FIRST: 'Service first' }
const POST_LINES = { KITCHEN: 'Cooks', FRESHNESS: 'Fresh' }

let clipIcon = null
let clipLabel = null
let clipPanel = null
let clipState = 'closed' // closed | opening | open | closing
let clipView = 'staff'
let clipObjs = [] // the view buttons and the X: kept while the clipboard is open
let clipPageObjs = [] // the current view: redrawn on every change
let clipTabs = []
let clipFocused = false // the Hire form's name field has the keyboard
const clipSelection = createFieldSelection() // ...and the selected part of its value
let clipSpread = 0
let staffingPolicy = STAFFING_POLICIES[0] // what the next night staffs first; Next Night sends it
const hireForm = { staffName: '', species: STAFF_SPECIES[0] }
let hirePending = null // the name of the hiring still awaiting the app's answer
let hireMessage = null // { text, error } shown under the form

// Where picture pixel (ix, iy) lands when the clipboard's centre is at `centre`, at `scale`.
const clipPoint = (ix, iy, centre, scale) =>
  k.vec2(centre.x + (ix - CLIP_IMAGE_SIZE[0] / 2) * scale, centre.y + (iy - CLIP_IMAGE_SIZE[1] / 2) * scale)

function clipClosedCentre() {
  const s = CLIP_CLOSED_SCALE
  return k.vec2(
    CLIP_CLOSED_LEFT - (CLIP_VISIBLE[0] - CLIP_IMAGE_SIZE[0] / 2) * s,
    NEXT_NIGHT_MARGIN - (CLIP_VISIBLE[1] - CLIP_IMAGE_SIZE[1] / 2) * s,
  )
}

const clipOpenCentre = () => k.vec2(k.width() / 2, k.height() / 2)

// The open clipboard's paper, in canvas pixels.
function clipPaper() {
  const topLeft = clipPoint(CLIP_PAPER[0], CLIP_PAPER[1], clipOpenCentre(), CLIP_OPEN_SCALE)
  const bottomRight = clipPoint(CLIP_PAPER[2], CLIP_PAPER[3], clipOpenCentre(), CLIP_OPEN_SCALE)
  return {
    left: topLeft.x + CLIP_PAPER_INSET,
    top: topLeft.y,
    right: bottomRight.x - CLIP_PAPER_INSET,
    bottom: bottomRight.y,
    centreX: (topLeft.x + bottomRight.x) / 2,
  }
}

function placeClip(t) {
  const from = clipClosedCentre()
  const to = clipOpenCentre()
  const s = CLIP_CLOSED_SCALE + (CLIP_OPEN_SCALE - CLIP_CLOSED_SCALE) * t
  clipPanel.scale = k.vec2(s, s)
  clipPanel.pos = k.vec2(from.x + (to.x - from.x) * t, from.y + (to.y - from.y) * t)
}

function drawOnClipboard(draw) {
  drawOrigin = [0, 0]
  drawList = clipPageObjs
  try {
    draw()
  } finally {
    drawOrigin = BOOK_OPEN_POS
    drawList = null
  }
}

// Same reason as rebuildBookPage: redrawn on the next frame, so new controls under the cursor don't get the click being dispatched.
function rebuildClip() {
  k.wait(0, () => {
    if (clipState === 'open') showClipView()
  })
}

// The active view's button stays pressed in; the others light up under the cursor.
function refreshClipTabs() {
  clipTabs.forEach((t) => {
    const state = clipView === t.view.id ? 'Pressed' : t.hovered ? 'Selected' : 'Normal'
    t.button.sprite = `Button_02A_${state}`
  })
}

function addClipTab(view, x, y) {
  const [w, h] = CLIP_TAB_SIZE
  const button = k.add([
    k.sprite('Button_02A_Normal', { width: w, height: h }),
    k.pos(x, y),
    k.anchor('center'),
    k.area(),
    k.z(12),
  ])
  button.add([
    k.text(view.label, { size: 17, font: FONT.rpgTitle, align: 'center', letterSpacing: -2 }), // the title font, like the other buttons
    k.anchor('center'),
    k.color(...BUTTON_TEXT),
    k.z(1),
  ])
  const tab = { view, button, hovered: false }
  button.onHover(() => {
    tab.hovered = true
    refreshClipTabs()
    k.setCursor(CURSOR_CLICKABLE)
  })
  button.onHoverEnd(() => {
    tab.hovered = false
    refreshClipTabs()
    k.setCursor(CURSOR_DEFAULT)
  })
  button.onClick(() => selectClipView(view.id))
  clipObjs.push(button)
  clipTabs.push(tab)
}

// Square button with the close icon, like the one on the book's bottom bookmark.
function addClipClose(x, y) {
  const button = k.add([k.sprite('Button_02D_Normal'), k.pos(x, y), k.anchor('center'), k.scale(1.5), k.area(), k.z(12)])
  button.add([k.sprite('closeIcon'), k.anchor('center'), k.scale(0.6), k.z(1)])
  button.onHover(() => {
    button.sprite = 'Button_02D_Selected'
    k.setCursor(CURSOR_CLICKABLE)
  })
  button.onHoverEnd(() => {
    button.sprite = 'Button_02D_Normal'
    k.setCursor(CURSOR_DEFAULT)
  })
  button.onClick(closeClipboard)
  clipObjs.push(button)
}

function selectClipView(id) {
  if (clipState !== 'open') return
  clipFocused = false
  clipSpread = 0
  clipView = id
  if (id === 'staff') emit('staff') // ask the app to refresh the employees
  if (id === 'hire') hireMessage = null
  refreshClipTabs()
  rebuildClip()
}

function addClipNote(paper, text, y) {
  wrapLines(text, CLIP_BOX_CHARS).forEach((line, i) => addBookText(paper.left + 4, y + i * 20, line, 17, PAGE_BODY, FONT.rpgTitle))
}

// Prev / next arrows at the foot of the paper, only where there is a page to turn to.
function addClipArrows(paper, page, pages) {
  const y = paper.bottom - CLIP_ARROW_FOOT
  const turn = (delta) => {
    clipSpread += delta
    rebuildClip()
  }
  if (page > 0) addPageArrow(paper.left + 18, y, 'Left', () => turn(-1))
  if (page < pages - 1) addPageArrow(paper.right - 18, y, 'Right', () => turn(1))
}

// Staff: every employee, two cards a page: their headshot, name, species, post last night and fatigue.
function staffCardLines(e) {
  const post = POST_LINES[e.currentPost] ? `${POST_LINES[e.currentPost]} ${e.currentFoodType}` : e.currentPost ? 'Housekeeping' : 'Resting'
  const nights = e.exhausted ? `Exhausted ${e.consecutiveNights}n` : `Worked ${e.consecutiveNights}n`
  return [e.staffName.slice(0, CLIP_FACE_CHARS), e.species.slice(0, CLIP_FACE_CHARS), post.slice(0, CLIP_FACE_CHARS), nights]
}

function showStaffView(paper) {
  const top = paper.top + CLIP_CONTENT_TOP
  if (props.isStaffLoading) return addClipNote(paper, 'Loading...', top)
  if (props.staffError) return addClipNote(paper, props.staffError, top)
  if (!props.staff.length) return addClipNote(paper, 'Nobody works here yet. Hire someone!', top)
  const pages = Math.ceil(props.staff.length / CLIP_PER_PAGE)
  clipSpread = Math.min(clipSpread, pages - 1)
  const width = paper.right - paper.left - 18
  props.staff.slice(clipSpread * CLIP_PER_PAGE, (clipSpread + 1) * CLIP_PER_PAGE).forEach((e, i) => {
    const lines = staffCardLines(e)
    addTextBox(paper.left + 9, top + 10 + i * (textBoxHeight(lines) + 10), lines, e.species, width)
  })
  addClipArrows(paper, clipSpread, pages)
}

// Hire: a name and a species. Like orders, the hiring is queued by the inn and only takes effect when the night runs.
function addClipField(x, y, width) {
  const height = 40
  const focused = clipFocused
  const typed = hireForm.staffName
  const field = addBookObj(x, y, [k.area({ shape: new k.Rect(k.vec2(0, 0), width, height) }), k.z(12)])
  field.add([k.sprite('foodCard', { width: width + 24, height: height + 24 }), k.pos(-12, -12), k.z(11)])
  const room = CLIP_NAME_MAX - 'Name'.length
  const visible = typed.slice(-room)
  const shown = typed || focused ? `Name ${visible}${focused ? '_' : ''}` : 'Name'
  const textStyle = { size: 17, font: FONT.rpgTitle, letterSpacing: -2 }
  const selected = focused ? visibleRange(clipSelection.range(), typed.length, visible.length) : null
  if (selected) {
    addFieldTextWithSelection(k, field, { prefix: 'Name ', visible, from: selected[0], to: selected[1], color: PAGE_BODY, textStyle, x: 16, y: height / 2, cursor: true })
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
    // A double-click selects the whole name; pressing and dragging selects part of it.
    if (isDoubleClick() && focused && typed) clipSelection.selectAll(typed)
    else clipSelection.startDrag(k, { left: field.pos.x + 16 + textWidth(k, 'Name ', textStyle), offset: typed.length - visible.length, visible, textStyle })
    clipFocused = true
    rebuildClip()
  })
}

function sendHire() {
  clipFocused = false
  const staffName = hireForm.staffName
  hirePending = staffName
  hireMessage = { text: 'Sending...' }
  emit('hire', { staffName, species: hireForm.species })
  rebuildClip()
}

function showHireView(paper) {
  const width = paper.right - paper.left - 18
  const x = paper.left + 9
  const top = paper.top + CLIP_CONTENT_TOP
  addClipField(x, top, width)

  const stepSpecies = (delta) => {
    const at = STAFF_SPECIES.indexOf(hireForm.species)
    hireForm.species = STAFF_SPECIES[(at + delta + STAFF_SPECIES.length) % STAFF_SPECIES.length]
    clipFocused = false
    rebuildClip()
  }
  addBookText(x, top + 50, 'Species', 17, PAGE_HEADING, FONT.rpgTitle)
  addPageArrow(paper.left + 22, top + 76, 'Left', () => stepSpecies(-1))
  addBookObj(paper.centreX, top + 76, [
    k.text(hireForm.species, { size: 17, font: FONT.rpgTitle, letterSpacing: -2 }),
    k.anchor('center'),
    k.color(...PAGE_BODY),
    k.z(13),
  ])
  addPageArrow(paper.right - 22, top + 76, 'Right', () => stepSpecies(1))

  const sp = speciesHead(hireForm.species)
  const preview = [hireForm.staffName.trim().slice(0, CLIP_FACE_CHARS) || 'New hire', sp.name.slice(0, CLIP_FACE_CHARS), `Eats ${sp.diet}`.slice(0, CLIP_FACE_CHARS)]
  addTextBox(x, top + 98, preview, hireForm.species, width)
  if (hireMessage) {
    wrapLines(hireMessage.text, CLIP_BOX_CHARS).forEach((line, i) =>
      addBookText(x, top + 180 + i * 20, line, 17, hireMessage.error ? PAGE_SUB : PAGE_BODY, FONT.rpgTitle, -2),
    )
  }
  addBookButton(paper.centreX, paper.bottom - 30, 'Hire', sendHire, () => props.isHiring)
}

// Policy: what the next night staffs first, housekeeping or the kitchen. Next Night sends it to the inn.
function showPolicyView(paper) {
  const x = paper.left + 9
  const width = paper.right - paper.left - 18
  const top = paper.top + CLIP_CONTENT_TOP
  const stepPolicy = (delta) => {
    const at = STAFFING_POLICIES.indexOf(staffingPolicy)
    staffingPolicy = STAFFING_POLICIES[(at + delta + STAFFING_POLICIES.length) % STAFFING_POLICIES.length]
    rebuildClip()
  }
  addBookText(x, top, 'Next night first', 17, PAGE_HEADING, FONT.rpgTitle)
  addPageArrow(paper.left + 22, top + 28, 'Left', () => stepPolicy(-1))
  addBookObj(paper.centreX, top + 28, [
    k.text(POLICY_NAMES[staffingPolicy], { size: 17, font: FONT.rpgTitle, letterSpacing: -2 }),
    k.anchor('center'),
    k.color(...PAGE_BODY),
    k.z(13),
  ])
  addPageArrow(paper.right - 22, top + 28, 'Right', () => stepPolicy(1))
  addTextBox(x, top + 72, wrapLines("Whoever is first gets the pick of the staff. Last night's shift is on the book's first page.", CLIP_BOX_CHARS), null, width)
}

const CLIP_VIEW_DRAW = { staff: showStaffView, hire: showHireView, policy: showPolicyView }

function showClipView() {
  clipPageObjs.splice(0).forEach((obj) => obj.destroy())
  k.setCursor(CURSOR_DEFAULT)
  refreshClipTabs()
  const paper = clipPaper()
  drawOnClipboard(() => {
    CLIP_VIEW_DRAW[clipView](paper)
  })
}

function openClipboard() {
  if (clipState !== 'closed') return
  closeScroll()
  if (bookState === 'open') closeBook()
  clipState = 'opening'
  clipIcon.hidden = true
  clipLabel.hidden = true
  clipPanel = k.add([
    k.sprite('clipboard'),
    k.pos(clipClosedCentre()),
    k.anchor('center'),
    k.scale(CLIP_CLOSED_SCALE),
    k.z(10.5), // over the scene, under the clipboard's own content
  ])
  k.tween(0, 1, CLIP_ANIM_SECONDS, placeClip, k.easings.easeInOutQuad).onEnd(() => {
    clipState = 'open'
    clipView = CLIP_VIEWS[0].id
    clipSpread = 0
    const paper = clipPaper()
    const [tabW] = CLIP_TAB_SIZE
    CLIP_VIEWS.forEach((view, i) =>
      addClipTab(view, paper.centreX + (i - 1) * (tabW + CLIP_TAB_GAP), paper.top + CLIP_TAB_Y),
    )
    const close = clipPoint(...CLIP_CLOSE_AT, clipOpenCentre(), CLIP_OPEN_SCALE)
    addClipClose(close.x, close.y)
    emit('staff')
    showClipView()
  })
}

function closeClipboard() {
  if (clipState !== 'open') return
  clipState = 'closing'
  clipFocused = false
  clipObjs.splice(0).forEach((obj) => obj.destroy())
  clipPageObjs.splice(0).forEach((obj) => obj.destroy())
  clipTabs = []
  k.setCursor(CURSOR_DEFAULT)
  k.tween(1, 0, CLIP_ANIM_SECONDS, placeClip, k.easings.easeInOutQuad).onEnd(() => {
    clipPanel.destroy()
    clipPanel = null
    clipIcon.hidden = false
    clipLabel.hidden = false
    clipState = 'closed'
  })
}

// Keyboard for the Hire form's name field (registered once).
function listenForStaffTyping() {
  const typing = () => clipFocused && clipState === 'open' && clipView === 'hire'
  const edit = (change, deleting = false) => {
    if (!typing()) return
    const range = clipSelection.range()
    hireForm.staffName = range ? editSelected(hireForm.staffName, range, change, { deleting }) : change(hireForm.staffName)
    clipSelection.clear()
    rebuildClip()
  }
  const append = (ch) => (value) => value + ch
  stopTyping.push(onTypedCharacter((ch) => edit(append(ch))))
  stopTyping.push(onPastedText((text) => edit((value) => [...text].reduce((v, ch) => append(ch)(v), value))))
  stopTyping.push(
    onCopiedText(() => {
      if (!typing()) return null
      const range = clipSelection.range()
      return range ? hireForm.staffName.slice(...range) : hireForm.staffName
    }),
  )
  stopTyping.push(
    onSelectAll(() => {
      if (!typing()) return false
      clipSelection.selectAll(hireForm.staffName)
      rebuildClip()
      return true
    }),
  )
  k.onMouseMove(() => {
    if (clipSelection.isDragging() && clipSelection.dragMove(k)) rebuildClip()
  })
  k.onMouseRelease(() => clipSelection.endDrag())
  k.onKeyPressRepeat('backspace', () => edit((value) => value.slice(0, -1), true))
  k.onKeyPress('enter', () => {
    if (!typing()) return
    clipFocused = false
    rebuildClip()
  })
}

function makeClipboard() {
  const s = CLIP_CLOSED_SCALE
  const [vx, vy, vx2, vy2] = CLIP_VISIBLE
  const [cx, cy] = [CLIP_IMAGE_SIZE[0] / 2, CLIP_IMAGE_SIZE[1] / 2]
  clipIcon = k.add([
    k.sprite('clipboard'),
    k.pos(clipClosedCentre().sub(k.vec2(cx * s, cy * s))),
    k.scale(s),
    k.area({ shape: new k.Rect(k.vec2(vx, vy), vx2 - vx, vy2 - vy) }), // only the opaque part is clickable
    k.z(9),
  ])
  // Dark ink at the font's native size, on the middle of the paper.
  const paperCentre = clipPoint((CLIP_PAPER[0] + CLIP_PAPER[2]) / 2, (CLIP_PAPER[1] + CLIP_PAPER[3]) / 2, clipClosedCentre(), s)
  clipLabel = k.add([k.text('Staff', { size: 17, font: FONT.rpgTitle, letterSpacing: -2 }), k.pos(paperCentre), k.anchor('center'), k.color(...INK), k.z(10)])
  clipIcon.onHover(() => k.setCursor(CURSOR_CLICKABLE))
  clipIcon.onHoverEnd(() => k.setCursor(CURSOR_DEFAULT))
  clipIcon.onClick(openClipboard)
  k.onKeyPress('escape', () => scrollState === 'closed' && closeClipboard())
  listenForStaffTyping()
}

function buildScene() {
  const width = k.width()
  const height = k.height()
  const wallHeight = height * 0.6

  const [bannerW, bannerH] = NIGHT_BANNER_SIZE
  const nightPanel = k.add([
    k.sprite('nightBanner'),
    k.pos(width - NEXT_NIGHT_MARGIN, NEXT_NIGHT_MARGIN),
    k.anchor('topright'),
    k.z(9),
  ])
  nightText = nightPanel.add([
    k.text('', { size: 17, font: FONT.rpgTitle, align: 'center', width: bannerW - 36 }),
    k.pos(-bannerW / 2, bannerH / 2),
    k.anchor('center'),
    k.color(...NIGHT_TEXT),
    k.z(10),
  ])
  updateNightText()

  nightErrorText = k.add([
    k.text('', { size: 24, font: FONT.rpg, align: 'center', width: 760 }),
    k.pos(width / 2, wallHeight + 100),
    k.anchor('center'),
    k.color(...ERROR_TEXT),
    k.z(10),
  ])

  makeBook()
  makeScroll()
  makeClipboard()
  nextNightBtn = makeSignButton('Next Night', [width - NEXT_NIGHT_MARGIN, height - NEXT_NIGHT_MARGIN])
  // Leave sits left of the night banner, like the consulate's.
  const leaveBtn = makeSignButton('Leave', [width - NEXT_NIGHT_MARGIN - bannerW - NEXT_NIGHT_MARGIN, NEXT_NIGHT_MARGIN + bannerH])
  leaveBtn.onClick(() => emit('leave'))

  nextNightBtn.onClick(() => {
    if (nextNightBtn.disabled) return
    if (bookState === 'open') closeBook()
    closeClipboard()
    emit('next-night', staffingPolicy)
  })
}

function updateNightText() {
  if (!nightText) return
  if (props.innStateError) {
    nightText.text = props.innStateError
  } else {
    nightText.text = `Night ${props.currentNight ?? '?'}` // "Night No: 13" is too wide for the banner and wraps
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
    background: [0, 0, 0, 0], // transparent: InnScene's canvas draws the inn underneath
    loadingScreen: false, // no progress bar while the sprites load
    root: container.value,
    global: false,
  })
  hideLoadingBar(k)
  stopTextLayer = addTextLayer(k, container.value, { isCovered: coveredByScroll })
  k.setCursor(CURSOR_DEFAULT)
  k.loadSprite('nextNightNormal', nextNightNormal)
  k.loadSprite('nextNightSelected', nextNightSelected)
  k.loadSprite('nextNightPressed', nextNightPressed)
  k.loadSprite('nightBanner', nightBanner)
  k.loadSprite('scroll', scroll)
  k.loadSprite('clipboard', clipboard)
  Object.entries(speciesSheets).forEach(([path, url]) => k.loadSprite(path.split('/').pop().replace('_sheet.png', 'Sheet'), url))
  Object.entries(packButtons).forEach(([path, url]) => k.loadSprite(path.split('/').pop().replace('.png', ''), url))
  Object.entries(clipButtons).forEach(([path, url]) => k.loadSprite(path.split('/').pop().replace('.png', ''), url))
  Object.entries(pageArrows).forEach(([path, url]) => k.loadSprite(path.split('/').pop().replace('.png', ''), url))
  k.loadSprite('closeIcon', closeIcon)
  k.loadSprite('foodCard', foodCard, { slice9: { left: 28, right: 28, top: 28, bottom: 28 } })
  Object.entries(pantryParts).forEach(([path, url]) => k.loadSprite(path.split('/').pop().replace('.png', ''), url))
  k.loadSprite('divider', divider)
  k.loadFont(FONT.rpg, fontBlobUrl, { filter: 'nearest' })
  k.loadFont(FONT.scroll, scrollFont)
  k.loadFont(FONT.rpgTitle, titleBlobUrl, { filter: 'nearest' })
  const bookStrip = (from, to) => ({ sliceX: 8, sliceY: 1, anims: { run: { from, to, speed: 16 } } })
  k.loadSprite('bookOpening', bookOpening, bookStrip(0, 7))
  k.loadSprite('bookClosing', bookClosing, bookStrip(0, 7))
  const pageStrip = { sliceX: 8, sliceY: 1, anims: { run: { from: 0, to: 7, speed: PAGE_TURN_FPS } } }
  k.loadSprite('pageNext', pageNextAnim, pageStrip)
  k.loadSprite('pagePrev', pagePrevAnim, pageStrip)
  buildScene()
})

watch(() => [props.currentNight, props.innStateError], updateNightText)
// Redraws the open page when the data behind it changes.
function refreshPageOf(sectionId) {
  // During a page turn the new page is drawn at its end, from the data as it is by then.
  if (bookState === 'open' && bookSection === sectionId && !pageAnim) showBookPage(SECTIONS_BY_ID[sectionId])
}

watch(() => [props.pantryItems, props.isPantryLoading, props.pantryError], () => refreshPageOf('pantry'))
watch(() => [props.orders, props.orderError], () => refreshPageOf('view-orders'))
watch(() => [props.rooms, props.isRoomsLoading, props.roomsError, props.presentTravellers], () => refreshPageOf('rooms'))
watch(() => [props.rejectedRooms, props.isRejectedRoomsLoading, props.rejectedRoomsError], () => refreshPageOf('rejected-rooms'))
watch(
  () => props.isOrdering,
  (isOrdering) => {
    if (isOrdering || !orderPending) return
    orderPending = false
    orderMessage = props.orderError ? { text: props.orderError, error: true } : { text: 'Order placed!' }
    refreshPageOf('orders')
  },
)
watch(() => [props.lastNight, props.isLastNightLoading, props.lastNightError], () => refreshPageOf('last-night'))
watch(
  () => [props.traveller, props.breakdown, props.hasLookedUp, props.isTravellerLoading, props.travellerError, props.presentTravellers],
  () => refreshPageOf('traveller'),
)
watch(() => [props.rejectedAmenities, props.isRejectedAmenitiesLoading, props.rejectedAmenitiesError], () => refreshPageOf('rejected-amenities'))
watch(
  () => props.isAmenitySubmitting,
  (isSubmitting) => {
    if (isSubmitting || !amenityPending) return
    amenityPending = false
    amenityMessage = props.amenityError ? { text: props.amenityError, error: true } : { text: 'Amenity queued!' }
    refreshPageOf('amenity')
  },
)
watch(
  () => props.isBooking,
  (isBooking) => {
    if (isBooking || !stayPending) return
    stayPending = false
    stayMessage = props.bookError ? { text: props.bookError, error: true } : { text: 'Stay queued!' }
    refreshPageOf('book-stay')
  },
)
watch(() => [props.presentTravellers, props.isPresentLoading, props.presentError], () => refreshPageOf('stays'))
// The clipboard redraws its open view when the data behind it changes.
function refreshClipView(viewId) {
  if (clipState === 'open' && clipView === viewId) showClipView()
}
watch(() => [props.staff, props.isStaffLoading, props.staffError], () => refreshClipView('staff'))
watch(
  () => props.isHiring,
  (isHiring) => {
    if (isHiring || !hirePending) return
    const staffName = hirePending
    hirePending = null
    if (props.hireError) hireMessage = { text: props.hireError, error: true }
    else {
      hireMessage = { text: `${staffName} starts next night!` }
      hireForm.staffName = ''
    }
    refreshClipView('hire')
  },
)
watch(() => [props.subscriptions, props.isSubscriptionsLoading, props.subscriptionsError], () => refreshPageOf('subscriptions'))
watch(
  () => props.isSubscriptionSubmitting,
  (isSubmitting) => {
    if (isSubmitting || !subPending) return
    const { kind, page } = subPending
    subPending = null
    subMessage = props.subscriptionSubmitError ? { text: props.subscriptionSubmitError, error: true } : { text: SUB_DONE[kind] }
    refreshPageOf(page)
  },
)
watch(
  () => props.isRoomSubmitting,
  (isSubmitting) => {
    if (isSubmitting || !roomPendingForm) return
    const formId = roomPendingForm
    roomPendingForm = null
    roomMessage = props.roomsError ? { text: props.roomsError, error: true } : { text: ROOM_FORMS[formId].done }
    refreshPageOf(formId)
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
  stopTyping.forEach((stop) => stop())
  if (stopTextLayer) stopTextLayer()
  if (k) k.quit()
})
</script>

<template>
  <div ref="container" class="inn-game">
    <InnScene :travellers="travellersInInn" />
  </div>
</template>

<style scoped>
.inn-game {
  position: fixed;
  inset: 0;
  width: 100vw;
  height: 100vh;
  background: #2e222f;
}
/* InnScene's canvas comes first, so Kaplay's canvas (appended after it) stacks on top. */
.inn-game :deep(canvas) {
  position: absolute;
  inset: 0;
  display: block;
  width: 100%;
  height: 100%;
}
</style>
