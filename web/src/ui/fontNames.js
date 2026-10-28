// Kaplay caches every font's glyph atlas by family name for the whole page, but the atlas texture belongs to the
// Kaplay instance that first drew with it. A later instance (leaving the consulate for the inn, or Vue remounting a
// component after an edit) would reuse that dead texture and draw its text as black boxes. Each instance therefore
// registers its fonts under names of its own.
let instances = 0

export function freshFontNames(...names) {
  instances++
  return Object.fromEntries(names.map((name) => [name, `${name}-${instances}`]))
}
