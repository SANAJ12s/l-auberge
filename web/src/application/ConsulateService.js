export class ConsulateService {
  constructor(consulateGateway, knownTravellers) {
    this.consulateGateway = consulateGateway
    this.knownTravellers = knownTravellers
  }

  // The files still waiting to board among the travellers this browser knows: the consulate lists none itself.
  // Rendering only: the result just picks the sprites the consulate scene draws in each lane.
  async getWaitingFiles() {
    const files = await Promise.all(
      this.knownTravellers.toCheck().map(async (id) => {
        try {
          return await this.consulateGateway.getCurrentPassageFile(id)
        } catch {
          return null
        }
      }),
    )
    files.forEach((file) => file?.status === 'CLOSED' && this.knownTravellers.markClosed(file.existenceNumber))
    return files.filter((file) => file?.status === 'TO_BOARD')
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
