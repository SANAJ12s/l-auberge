const STORAGE_KEY = 'known-travellers'

// The travellers this browser has booked or seen at the inn, with their species. The consulate never lists the files
// waiting to board, so this is how the UI knows whom to ask about. Kept in the browser so it survives a reload.
// Rendering only: it just lets the consulate scene draw each waiting traveller as themselves. It validates nothing and
// is never sent to the backend; without it the scene shows generic figures from the lanes' waiting counts.
export class KnownTravellers {
  constructor(storage = globalThis.localStorage) {
    this.storage = storage
    this.species = this.load()
    this.closed = new Set() // files seen closed: they never change again, so they are not asked about twice
  }

  load() {
    try {
      return JSON.parse(this.storage?.getItem(STORAGE_KEY) ?? '{}')
    } catch {
      return {}
    }
  }

  // The species may be unknown (a number seen in the inn's night summary): the consulate's file will tell it.
  remember(existenceNumber, species = '') {
    this.closed.delete(existenceNumber) // a new stay may open a new file
    if (existenceNumber in this.species && (this.species[existenceNumber] === species || !species)) return
    this.species[existenceNumber] = species || this.species[existenceNumber] || ''
    try {
      this.storage?.setItem(STORAGE_KEY, JSON.stringify(this.species))
    } catch {
      // Storage may be blocked: the registry then lives as long as the page.
    }
  }

  markClosed(existenceNumber) {
    this.closed.add(existenceNumber)
  }

  // The existence numbers whose file may still be waiting.
  toCheck() {
    return Object.keys(this.species).filter((id) => !this.closed.has(id))
  }
}
