export class ConsulateService {
  constructor(consulateGateway) {
    this.consulateGateway = consulateGateway
  }

  async getStatus() {
    return this.consulateGateway.getStatus()
  }

  async getDimensions() {
    return this.consulateGateway.getDimensions()
  }

  // lanes: [{ lane, entryQuota, crossingFee }]
  async submitEntryRules(dimension, lanes) {
    await this.consulateGateway.submitEntryRules(dimension, lanes)
  }

  async executeHearing() {
    return this.consulateGateway.executeHearing()
  }

  // Null while no hearing has been held yet.
  async getLastHearing() {
    return this.consulateGateway.getLastHearing()
  }

  // The current file when no visit is given; null when the consulate has no such file.
  async getPassageFile(existenceNumber, visit = null) {
    return visit === null
      ? this.consulateGateway.getCurrentPassageFile(existenceNumber)
      : this.consulateGateway.getPassageFile(existenceNumber, visit)
  }
}
