export class HearingReport {
  constructor(number, nightsRead, crossings, totalCollected) {
    this.number = number
    this.nightsRead = nightsRead
    this.crossings = crossings // one per dimension and lane: [{ dimension, lane, entryQuota, quotaUsed, quotaLost, boardedTravellers, crossingFee, feeUnit, feePerUnit, collected }]
    // feeUnit is PER_TRAVELLER or PER_KG (current lane); feePerUnit and collected are null when nobody boarded
    this.totalCollected = totalCollected
  }
}
