export class Stay {
  constructor(status, reservedAtNight, roomPackage, nights, roomNumber, firstNight, lastNight, refusalReason, totalBilledAmount) {
    this.status = status
    this.reservedAtNight = reservedAtNight
    this.roomPackage = roomPackage
    this.nights = nights
    this.roomNumber = roomNumber
    this.firstNight = firstNight
    this.lastNight = lastNight
    this.refusalReason = refusalReason
    this.totalBilledAmount = totalBilledAmount
  }
}
