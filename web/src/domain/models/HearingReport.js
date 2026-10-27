export class HearingReport {
  constructor(number, nightsRead, crossings, totalCollected) {
    this.number = number
    this.nightsRead = nightsRead
    this.crossings = crossings // [{ dimension, entryQuota, quotaUsed, quotaLost, boardedTravellers, crossingFee, feePerTraveller, collected }]
    this.totalCollected = totalCollected
  }
}
