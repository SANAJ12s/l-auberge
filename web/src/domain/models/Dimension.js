export class Dimension {
  constructor(dimension, lanes) {
    this.dimension = dimension
    this.lanes = lanes // [{ lane, status, entryQuota, crossingFee, waitingTravellers, departureThreshold }]
  }
}
