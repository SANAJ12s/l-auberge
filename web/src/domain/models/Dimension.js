export class Dimension {
  constructor(dimension, lanes) {
    this.dimension = dimension
    this.lanes = lanes // [{ lane, status, entryQuota, crossingFee, waitingTravellers, departureThreshold }]; the threshold is only set on the convoy lane
  }
}
