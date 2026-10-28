export class PassageFile {
  constructor(existenceNumber, visit, dimension, species, lane, massKg, status, openedAtHearing, boardedAtHearing, feePaid) {
    this.existenceNumber = existenceNumber
    this.visit = visit
    this.dimension = dimension
    this.species = species
    this.lane = lane // PORTAL, CURRENT or CONVOY: where the species queues
    this.massKg = massKg
    this.status = status
    this.openedAtHearing = openedAtHearing
    this.boardedAtHearing = boardedAtHearing // null until the traveller has boarded
    this.feePaid = feePaid
  }
}
