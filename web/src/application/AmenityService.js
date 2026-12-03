export class AmenityService {
  constructor(innGateway) {
    this.innGateway = innGateway
  }

  // Queued by the inn: it only takes effect (or is rejected) when the next night runs.
  async subscribe(existenceNumber, amenity, diet = null) {
    await this.innGateway.subscribeAmenity(existenceNumber, { amenity, diet: amenity === 'CHOSEN_DIET' ? diet : null })
  }

  async getRejectedAmenities() {
    return this.innGateway.getRejectedAmenities()
  }

  // Null when the traveller has no ongoing stay.
  async getStayBreakdown(existenceNumber) {
    return this.innGateway.getStayBreakdown(existenceNumber)
  }
}
