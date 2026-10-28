// Kaplay draws its loading bar on its very first frame whatever `loadingScreen` is set to (its render loop is
// `!loaded && loadingScreen !== false || firstFrame`). That one frame flashed a bar over the "Entering..." card.
// The canvas is kept invisible until two frames have gone by, so the bar is never seen.
export function hideLoadingBar(k) {
  k.canvas.style.visibility = 'hidden'
  requestAnimationFrame(() => requestAnimationFrame(() => (k.canvas.style.visibility = '')))
}
