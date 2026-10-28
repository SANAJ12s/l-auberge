// Kaplay lowercases every key it reports, so its onCharInput never delivers a capital: typing "NM1" gave "nm1", and
// since the book's font draws lowercase letters as capitals, nothing on screen showed it. This listens to the browser's
// own keydown instead and hands over the character as it was typed. It returns a function that removes the listener.
export function onTypedCharacter(handler) {
  const listener = (e) => {
    if (e.key.length !== 1) return // Backspace, Enter, arrows...: the game handles those itself
    if ((e.ctrlKey || e.metaKey) && !e.getModifierState('AltGraph')) return // shortcuts, not text
    handler(e.key)
  }
  window.addEventListener('keydown', listener)
  return () => window.removeEventListener('keydown', listener)
}

// The fields are drawn on a canvas, so the browser has no text box to paste into: Ctrl+V / Cmd+V / the context menu
// only reach us as a "paste" event. The handler gets the clipboard text on a single line. Returns a remover.
export function onPastedText(handler) {
  const listener = (e) => {
    const text = e.clipboardData?.getData('text/plain')
    if (!text) return
    e.preventDefault()
    handler(text.replace(/\s+/g, ' ').trim())
  }
  window.addEventListener('paste', listener)
  return () => window.removeEventListener('paste', listener)
}

// Ctrl+A / Cmd+A. The handler returns true when a field took it (selected its text); otherwise the browser's own
// "select everything on the page" is left alone. Returns a remover.
export function onSelectAll(handler) {
  const listener = (e) => {
    if (!(e.ctrlKey || e.metaKey) || e.key.toLowerCase() !== 'a') return
    if (handler()) e.preventDefault()
  }
  window.addEventListener('keydown', listener)
  return () => window.removeEventListener('keydown', listener)
}

// Likewise for copying: `currentText` returns what the focused field holds, or null when no field has the keyboard
// (then the browser's own copy, e.g. of a selection on the page, is left alone). Returns a remover.
export function onCopiedText(currentText) {
  const listener = (e) => {
    const text = currentText()
    if (!text) return
    e.clipboardData.setData('text/plain', text)
    e.preventDefault()
  }
  window.addEventListener('copy', listener)
  return () => window.removeEventListener('copy', listener)
}
