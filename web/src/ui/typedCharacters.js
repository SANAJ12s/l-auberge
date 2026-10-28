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
