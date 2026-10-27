export class PassageFile {
  constructor(existenceNumber, visit, dimension, massKg, status, openedAtHearing, boardedAtHearing, feePaid) {
    this.existenceNumber = existenceNumber
    this.visit = visit
    this.dimension = dimension
    this.massKg = massKg
    this.status = status
    this.openedAtHearing = openedAtHearing
    this.boardedAtHearing = boardedAtHearing // null until the traveller has boarded
    this.feePaid = feePaid
  }
}
